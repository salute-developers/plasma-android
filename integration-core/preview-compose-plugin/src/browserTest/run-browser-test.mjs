import {createServer} from "node:http";
import {mkdirSync, mkdtempSync, readFileSync, rmSync, statSync, writeFileSync} from "node:fs";
import {tmpdir} from "node:os";
import {extname, join, normalize} from "node:path";
import {spawn} from "node:child_process";
import {colourStatistics, decodePng} from "./png.mjs";

const [artifactDirectory, testResources, fontPath, chromePath, galleryDirectory, apiMetaDirectory] =
    process.argv.slice(2);
const roots = [artifactDirectory, testResources, apiMetaDirectory].filter(Boolean);
const mimeTypes = {
    ".html": "text/html; charset=utf-8",
    ".js": "text/javascript; charset=utf-8",
    ".json": "application/json; charset=utf-8",
    ".wasm": "application/wasm",
    ".otf": "font/otf",
    ".svg": "image/svg+xml",
};

function resolveFile(pathname) {
    if (pathname === "/test-assets/font.otf" || pathname === "/slow-font.otf") return fontPath;
    const relative = normalize(decodeURIComponent(pathname)).replace(/^(\.\.(\/|\\|$))+/, "").replace(/^\//, "");
    for (const root of roots) {
        const candidate = join(root, relative || "index.html");
        try {
            if (statSync(candidate).isFile()) return candidate;
        } catch (_) {
            // Continue with the next root.
        }
    }
    return null;
}

// Сколько раз скачан шрифт галереи: плагин должен переиспользовать его между payload.
let fontRequests = 0;

const server = createServer((request, response) => {
    const pathname = new URL(request.url, "http://localhost").pathname;
    if (pathname === "/test-assets/font.otf") fontRequests += 1;
    const file = resolveFile(pathname);
    if (!file) {
        response.writeHead(404);
        response.end("Not found");
        return;
    }
    const send = () => {
        response.writeHead(200, {
            "Content-Type": mimeTypes[extname(file)] || "application/octet-stream",
            "Access-Control-Allow-Origin": "*",
        });
        response.end(readFileSync(file));
    };
    if (pathname === "/slow-font.otf") setTimeout(send, 500);
    else send();
});

function listen(server) {
    return new Promise((resolve) => server.listen(0, "127.0.0.1", resolve));
}

function delay(milliseconds) {
    return new Promise((resolve) => setTimeout(resolve, milliseconds));
}

async function freePort() {
    const probe = createServer();
    await listen(probe);
    const port = probe.address().port;
    await new Promise((resolve) => probe.close(resolve));
    return port;
}

async function connectToPage(debugPort) {
    for (let attempt = 0; attempt < 120; attempt += 1) {
        try {
            const targets = await fetch(`http://127.0.0.1:${debugPort}/json`).then((response) => response.json());
            const page = targets.find((target) => target.type === "page");
            if (page) return new WebSocket(page.webSocketDebuggerUrl);
        } catch (_) {
            // Chrome is still starting.
        }
        await delay(250);
    }
    throw new Error("Chrome DevTools endpoint did not become ready");
}

function open(socket) {
    return new Promise((resolve, reject) => {
        socket.addEventListener("open", resolve, {once: true});
        socket.addEventListener("error", reject, {once: true});
    });
}

let commandId = 0;
function evaluate(socket, expression) {
    return new Promise((resolve, reject) => {
        const id = ++commandId;
        const onMessage = (event) => {
            const message = JSON.parse(event.data);
            if (message.id !== id) return;
            socket.removeEventListener("message", onMessage);
            if (message.error) reject(new Error(message.error.message));
            else resolve(message.result.result.value);
        };
        socket.addEventListener("message", onMessage);
        socket.send(JSON.stringify({
            id,
            method: "Runtime.evaluate",
            params: {expression, returnByValue: true},
        }));
    });
}

function cdp(socket, method, params = {}, awaitPromise = false) {
    return new Promise((resolve, reject) => {
        const id = ++commandId;
        const onMessage = (event) => {
            const message = JSON.parse(event.data);
            if (message.id !== id) return;
            socket.removeEventListener("message", onMessage);
            if (message.error) reject(new Error(`${method}: ${message.error.message}`));
            else resolve(message.result);
        };
        socket.addEventListener("message", onMessage);
        socket.send(JSON.stringify({id, method, params: awaitPromise ? {...params, awaitPromise: true} : params}));
    });
}

async function evaluateAsync(socket, expression) {
    const result = await cdp(socket, "Runtime.evaluate", {expression, returnByValue: true}, true);
    if (result.exceptionDetails) throw new Error(result.exceptionDetails.exception?.description || "evaluate failed");
    return result.result.value;
}

/** Истории, которые рисуют кнопку-триггер: содержимое (попап, шторка, уведомление) появляется после клика. */
const TRIGGER_COMPONENTS = new Set(["Modal", "ModalBottomSheet", "Popover", "Tooltip", "Toast", "Notification", "Overlay"]);

/** Группы компонентов с одинаковым кадром по умолчанию: общий стиль (TextArea и TextField, CheckBox и RadioBox). */
const IDENTICAL_FRAMES = [
    ["TextArea", "TextField"],
    ["CheckBox", "RadioBox"],
    // Истории Modal, Notification, Toast и Tooltip до клика показывают одну и ту же кнопку «show».
    ["Modal", "Notification", "Toast", "Tooltip"],
];

function escapeHtml(text) {
    return String(text).replace(/[&<>"]/g, (char) => ({"&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;"}[char]));
}

/**
 * Галерея: отрисовывает каждый компонент из manifest с пробными значениями свойств из api-меты, проверяет успех,
 * отсутствие предупреждений и непустой кадр, сохраняет скриншоты и страницу для просмотра.
 * Падает со списком ВСЕХ проблемных компонентов, а не только первого.
 */
async function runGallery(socket, port) {
    mkdirSync(galleryDirectory, {recursive: true});
    await cdp(socket, "Page.navigate", {url: `http://127.0.0.1:${port}/gallery.html`});
    let componentIds;
    for (let attempt = 0; attempt < 240 && !Array.isArray(componentIds); attempt += 1) {
        await delay(250);
        try {
            componentIds = await evaluateAsync(socket, "window.__galleryReady || null");
        } catch (_) {
            componentIds = undefined;
        }
        const pageState = await evaluate(socket, "document.getElementById('result')?.textContent || ''");
        if (pageState.startsWith("failed")) throw new Error(`Gallery page failed to start: ${pageState}`);
    }
    if (!Array.isArray(componentIds)) throw new Error("Gallery page did not become ready");
    // Исключение при композиции не возвращается результатом (успех отправляется после применения состояния),
    // поэтому ошибки страницы собираются отдельно и приписываются компоненту, который рисовался.
    await cdp(socket, "Runtime.enable");
    let pageErrors = [];
    socket.addEventListener("message", (event) => {
        const message = JSON.parse(event.data);
        if (message.method === "Runtime.exceptionThrown") {
            const details = message.params.exceptionDetails;
            pageErrors.push(details.exception?.description || details.text);
        } else if (message.method === "Runtime.consoleAPICalled" && message.params.type === "error") {
            pageErrors.push(message.params.args.map((arg) => arg.value ?? arg.description).join(" "));
        }
    });
    const fontRequestsBeforeGallery = fontRequests;
    const cards = [];
    const issues = [];
    let previousShot = null;
    let identicalInRow = 0;
    const shots = new Map();

    const capture = async () => {
        const shot = await cdp(socket, "Page.captureScreenshot", {
            format: "png",
            clip: {x: 0, y: 0, width: 480, height: 320, scale: 1},
        });
        return Buffer.from(shot.data, "base64");
    };
    // `success` приходит до отрисовки: ждём, пока кадр перестанет меняться (два одинаковых снимка подряд), но не дольше 6 с.
    const stableShot = async () => {
        let previous = await capture();
        for (let attempt = 0; attempt < 30; attempt += 1) {
            await delay(200);
            const next = await capture();
            if (next.equals(previous)) return next;
            previous = next;
        }
        return previous;
    };
    // Истории попап-компонентов рисуют только кнопку-триггер: содержимое появляется после клика в центр.
    const click = async (x, y) => {
        await cdp(socket, "Input.dispatchMouseEvent", {type: "mouseMoved", x, y});
        await cdp(socket, "Input.dispatchMouseEvent", {type: "mousePressed", x, y, button: "left", clickCount: 1});
        await delay(80);
        await cdp(socket, "Input.dispatchMouseEvent", {type: "mouseReleased", x, y, button: "left", clickCount: 1});
    };

    // Для отладки одной проблемы: GALLERY_ONLY=Accordion,CheckBox ограничивает галерею перечисленными компонентами.
    const only = process.env.GALLERY_ONLY?.split(",").filter(Boolean);
    for (const componentId of only ? componentIds.filter((id) => only.includes(id)) : componentIds) {
        const rendered = await evaluateAsync(socket, `window.__galleryRender(${JSON.stringify(componentId)})`);
        const problems = [];
        const {result} = rendered;
        if (result.type !== "success") {
            problems.push(`${result.code}: ${result.message}`);
        } else if (result.warnings?.length) {
            problems.push(`предупреждения: ${result.warnings.map((w) => `${w.code} ${w.path ?? ""}`).join("; ")}`);
        }
        const png = await stableShot();
        // Ошибки страницы, пришедшие с прошлой проверки, принадлежат компоненту, который рисуется сейчас.
        const errors = pageErrors.splice(0);
        if (errors.length) problems.push(`ошибки страницы: ${errors.slice(0, 2).join(" | ").slice(0, 400)}`);
        // Два соседних компонента могут выглядеть одинаково (TextField и TextArea), но три подряд означают, что рендер встал.
        identicalInRow = previousShot !== null && previousShot.equals(png) ? identicalInRow + 1 : 0;
        if (identicalInRow >= 2) problems.push("три одинаковых кадра подряд (рендер мог остановиться)");
        previousShot = png;
        writeFileSync(join(galleryDirectory, `${componentId}.png`), png);
        shots.set(componentId, png);
        const statistics = colourStatistics(decodePng(png));
        if (result.type === "success" && statistics.colours < 2) problems.push("пустой кадр (один цвет)");

        let opened = null;
        if (TRIGGER_COMPONENTS.has(componentId) && result.type === "success") {
            await click(240, 160);
            await delay(600);
            opened = await stableShot();
            const openErrors = pageErrors.splice(0);
            if (openErrors.length) problems.push(`ошибки страницы после клика: ${openErrors.slice(0, 2).join(" | ").slice(0, 400)}`);
            writeFileSync(join(galleryDirectory, `${componentId}-open.png`), opened);
            if (opened.equals(png)) problems.push("после клика по триггеру кадр не изменился (содержимое не показано)");
            const openStatistics = colourStatistics(decodePng(opened));
            if (openStatistics.colours < 3) problems.push("после клика в кадре меньше трёх цветов");
        }
        // Пользователь нажимает на компонент прямо в превью: исключение в обработчике или при перерисовке
        // останавливает Compose, и дальше плагин не рисует. Поэтому после клика плагин должен оставаться живым.
        if (result.type === "success" && !TRIGGER_COMPONENTS.has(componentId)) {
            pageErrors.splice(0);
            await click(240, 160);
            await delay(500);
            const clickErrors = pageErrors.splice(0);
            if (clickErrors.length) problems.push(`ошибки страницы после клика: ${clickErrors.slice(0, 2).join(" | ").slice(0, 400)}`);
            const again = await evaluateAsync(socket, `window.__galleryRender(${JSON.stringify(componentId)})`);
            if (again.result.type !== "success") {
                problems.push(`после клика плагин перестал отвечать: ${again.result.code}: ${again.result.message}`);
            }
            pageErrors.splice(0);
        }
        if (problems.length) issues.push(`${componentId}: ${problems.join(" | ")}`);
        cards.push({componentId, problems, statistics, opened: opened !== null, propertyCount: rendered.propertyCount, styleCount: rendered.styleCount});
    }

    // Проверяем регрессии пользовательских действий на production Wasm и сохраняем сравнимые кадры.
    const renderChanged = async (component, changes, name) => {
        const result = await evaluateAsync(socket, `window.__galleryRenderWithChanges(${JSON.stringify(component)}, ${JSON.stringify(changes)})`);
        if (result.type !== "success") throw new Error(`${component}: ${JSON.stringify(result)}`);
        const shot = await stableShot();
        writeFileSync(join(galleryDirectory, `${name}.png`), shot);
        return shot;
    };
    const literal = (value) => ({type: "literal", value});
    for (const [component, before, expected] of [["CheckBox", {state: "Off"}, {state: "On"}], ["RadioBox", {checked: false}, {checked: true}], ["Switch", {active: false}, {active: true}]]) {
        if (only && !only.includes(component)) continue;
        await renderChanged(component, {example: {label: "", description: "", ...before}}, `${component}-before-click`);
        await click(240, 160);
        await stableShot();
        const changes = await evaluate(socket, "window.__galleryExampleChanges");
        if (!changes.some((change) => Object.entries(expected).every(([key, value]) => change.props[key] === value))) {
            issues.push(`${component}: действие не передало ожидаемые аргументы ${JSON.stringify(expected)}; ${JSON.stringify(changes)}`);
        }
    }
    // Размер поперёк элементов не должен определяться fillMaxHeight/fillMaxWidth разделителя.
    const segmentBounds = (shot) => {
        const image = decodePng(shot);
        let left = image.width, top = image.height, right = -1, bottom = -1;
        for (let y = 0; y < image.height; y++) {
            for (let x = 0; x < image.width; x++) {
                const at = (y * image.width + x) * image.channels;
                if (image.pixels[at] !== 42 || image.pixels[at + 1] !== 114 || image.pixels[at + 2] !== 229) continue;
                left = Math.min(left, x); right = Math.max(right, x);
                top = Math.min(top, y); bottom = Math.max(bottom, y);
            }
        }
        if (right < left) throw new Error("Segment fixture background is not visible");
        return {width: right - left + 1, height: bottom - top + 1};
    };
    if (!only || only.includes("Segment")) {
        for (const orientation of ["Horizontal", "Vertical"]) {
            // SDDS Serv не задаёт ни стиль разделителя, ни его отступы.
            const example = {orientation, hasDivider: true, endContent: "NONE"};
            const absent = await renderChanged("Segment", {
                example, omitProperties: ["dividerPaddingStart", "dividerPaddingEnd", "dividerStyle"],
            }, `Segment-${orientation}-divider-unspecified`);
            const zero = await renderChanged("Segment", {
                example, omitProperties: ["dividerStyle"],
                properties: {dividerPaddingStart: literal(0), dividerPaddingEnd: literal(0)},
            }, `Segment-${orientation}-divider-zero`);
            if (!absent.equals(zero)) issues.push(`Segment ${orientation}: незаданные отступы отличаются от нулевых`);
            const withoutDivider = await renderChanged("Segment", {
                example: {...example, hasDivider: false, stretch: false},
                omitProperties: ["dividerPaddingStart", "dividerPaddingEnd", "dividerStyle"],
            }, `Segment-${orientation}-divider-off`);
            const before = segmentBounds(withoutDivider), after = segmentBounds(absent);
            const axis = orientation === "Horizontal" ? "height" : "width";
            if (Math.abs(after[axis] - before[axis]) > 2) issues.push(`Segment ${orientation}: divider растягивает ${axis} с ${before[axis]} до ${after[axis]}`);
            const counterBounds = [];
            for (const hasDivider of [false, true]) {
                counterBounds.push(segmentBounds(await renderChanged("Segment", {
                    example: {...example, hasDivider, endContent: "COUNTER", count: "1"},
                    omitProperties: ["dividerPaddingStart", "dividerPaddingEnd", "dividerStyle"],
                }, `Segment-${orientation}-counter-divider-${hasDivider ? "on" : "off"}`)));
            }
            if (Math.abs(counterBounds[1][axis] - counterBounds[0][axis]) > 2) issues.push(`Segment ${orientation}: divider растягивает ${axis} со счётчиком`);
            if (orientation === "Vertical") {
                const longLabel = segmentBounds(await renderChanged("Segment", {
                    example: {...example, label: "Label with several words"},
                    omitProperties: ["dividerPaddingStart", "dividerPaddingEnd", "dividerStyle"],
                }, "Segment-Vertical-long-label"));
                if (longLabel.width <= after.width + 30) issues.push("Segment: колонка сужает многословную метку");
            }
            if (orientation === "Horizontal") {
                const stretchedOff = segmentBounds(await renderChanged("Segment", {
                    example: {...example, hasDivider: false, stretch: true},
                    omitProperties: ["dividerPaddingStart", "dividerPaddingEnd", "dividerStyle"],
                }, "Segment-Horizontal-stretch-divider-off"));
                const stretchedOn = segmentBounds(await renderChanged("Segment", {
                    example: {...example, stretch: true},
                    omitProperties: ["dividerPaddingStart", "dividerPaddingEnd", "dividerStyle"],
                }, "Segment-Horizontal-stretch-divider-on"));
                if (stretchedOff.width <= before.width + 2 || Math.abs(stretchedOn.width - stretchedOff.width) > 2) {
                    issues.push("Segment: stretch не сохраняет ширину ряда при включении divider");
                }
                if (Math.abs(stretchedOn.height - stretchedOff.height) > 2) issues.push("Segment: divider растягивает высоту при stretch");
            }
            const padded = await renderChanged("Segment", {
                example, properties: {dividerPaddingStart: literal(12), dividerPaddingEnd: literal(12)},
                nested: {dividerStyle: {backgroundColor: "#202124FF", size: 2, thickness: 2}},
            }, `Segment-${orientation}-divider-padded`);
            const unpadded = await renderChanged("Segment", {
                example, properties: {dividerPaddingStart: literal(0), dividerPaddingEnd: literal(0)},
                nested: {dividerStyle: {backgroundColor: "#202124FF", size: 2, thickness: 2}},
            }, `Segment-${orientation}-divider-unpadded`);
            if (padded.equals(unpadded)) issues.push(`Segment ${orientation}: явные отступы разделителя не меняют кадр`);
        }
    }
    for (const component of ["TabItem", "IconTabItem"]) {
        if (only && !only.includes(component)) continue;
        const properties = {actionIcon: literal("disclosure.down.fill.16"), actionBrush: literal("#202124FF")};
        const off = await renderChanged(component, {properties, example: {action: false}}, `${component}-action-off`);
        const on = await renderChanged(component, {properties, example: {action: true}}, `${component}-action-on`);
        const darkPixels = (shot) => {
            const image = decodePng(shot);
            let count = 0;
            for (let at = 0; at < image.pixels.length; at += image.channels) {
                if (image.pixels[at] < 80 && image.pixels[at + 1] < 80 && image.pixels[at + 2] < 80) count++;
            }
            return count;
        };
        if (darkPixels(on) <= darkPixels(off) + 5) issues.push(`${component}: иконка действия не видна`);
        const missing = await renderChanged(component, {
            properties: {actionBrush: literal("#202124FF")}, omitProperties: ["actionIcon"], example: {action: true},
        }, `${component}-action-missing`);
        if (!off.equals(missing)) issues.push(`${component}: пример подменяет отсутствующую иконку действия`);
    }
    if (!only || only.includes("FormItem")) {
        const none = await renderChanged("FormItem", {properties: {titlePlacement: literal("title-none")}}, "FormItem-title-none");
        const top = await renderChanged("FormItem", {properties: {titlePlacement: literal("title-top")}}, "FormItem-title-top");
        if (none.equals(top)) issues.push("FormItem: title-none и title-top не меняют кадр");
    }
    if (!only || only.includes("NavigationBar")) {
        const off = await renderChanged("NavigationBar", {}, "NavigationBar-shadow-off");
        const on = await renderChanged("NavigationBar", {properties: {shadow: {type: "tokenRef", tokenId: "shadow.test"}}}, "NavigationBar-shadow-on");
        if (off.equals(on)) issues.push("NavigationBar: ненулевая тень не меняет кадр");
    }
    if (!only || only.includes("AiUserMessage")) {
        const example = {hasActions: false, hasEditableActions: false, hasUploadingContent: true, uploadingFile: false};
        const square = await renderChanged("AiUserMessage", {example, nested: {uploadingImageStyle: {ratio: 1}}}, "AiUserMessage-ratio-1");
        const wide = await renderChanged("AiUserMessage", {example, nested: {uploadingImageStyle: {ratio: 2}}}, "AiUserMessage-ratio-2");
        if (square.equals(wide)) issues.push("AiUserMessage: ratio вложенного Image не меняет кадр");
    }
    if (!only || only.includes("Select")) {
        const before = await renderChanged("Select", {example: {triggerAlignment: "Center"}}, "Select-before-open");
        await click(340, 140);
        await delay(600);
        const opened = await stableShot();
        writeFileSync(join(galleryDirectory, "Select-first-open.png"), opened);
        if (before.equals(opened)) issues.push("Select: первый клик не меняет кадр");
        const dropdown = decodePng(opened);
        if (dropdown.pixels.readUIntBE((280 * dropdown.width + 200) * dropdown.channels, 3) === 0xffffff) {
            issues.push("Select: после первого клика отсутствует dropdown под полем");
        }
        await click(20, 20);
        const dismissed = await stableShot();
        writeFileSync(join(galleryDirectory, "Select-dismissed.png"), dismissed);
        if (opened.equals(dismissed)) issues.push("Select: первый клик не открыл закрываемый dropdown");
    }

    if (!only || only.includes("Carousel")) {
        const example = {itemCount: 3, indicatorEnabled: false, withGap: false};
        const inner = await renderChanged("Carousel", {example, properties: {buttonsPlacement: literal("inner")}}, "Carousel-inner-start");
        await click(450, 160);
        await delay(1000);
        const end = await stableShot();
        writeFileSync(join(galleryDirectory, "Carousel-inner-end.png"), end);
        if (inner.equals(end)) issues.push("Carousel: кнопка не перелистывает страницы");
        const outer = await renderChanged("Carousel", {example, properties: {buttonsPlacement: literal("outer")}, nested: {nextButtonStyle: {backgroundColor: "#00000000"}, prevButtonStyle: {backgroundColor: "#00000000"}}}, "Carousel-outer-start");
        if (inner.equals(outer)) issues.push("Carousel: outer с прозрачным стилем совпадает с inner");
    }

    if (!only || only.includes("Overlay")) {
        for (const [mode, color] of [["light", "#F9F9F98F"], ["dark", "#0808088F"]]) {
            const before = await renderChanged("Overlay", {properties: {backgroundColor: literal(color)}}, `Overlay-${mode}-closed`);
            await click(240, 160);
            const opened = await stableShot();
            writeFileSync(join(galleryDirectory, `Overlay-${mode}-open.png`), opened);
            if (before.equals(opened)) issues.push(`Overlay: ${mode} scrim не меняет кадр`);
            await click(450, 30);
            await stableShot();
        }
    }

    if (!only || only.includes("Carousel")) {
        await cdp(socket, "Emulation.setDeviceMetricsOverride", {width: 1100, height: 400, deviceScaleFactor: 2, mobile: false});
        await evaluate(socket, "document.getElementById('plugin').style.width='906.5px'");
        await renderChanged("Carousel", {example: {itemCount: 10, indicatorEnabled: false}, properties: {buttonsPlacement: literal("inner"), gap: literal(8)}}, "Carousel-wide-start");
        for (let i = 0; i < 15; i++) { await click(876, 160); await delay(600); }
        const wideShot = await cdp(socket, "Page.captureScreenshot", {format:"png",clip:{x:0,y:0,width:906,height:320,scale:1}});
        const wide = Buffer.from(wideShot.data,"base64");
        writeFileSync(join(galleryDirectory, "Carousel-wide-end.png"), wide);
        const pixels = decodePng(wide);
        // Синяя кнопка в fixture исчезает: на её месте остаётся светло-голубая карточка.
        const scale = pixels.width / 906;
        const at = (Math.round(160 * scale) * pixels.width + Math.round(876 * scale)) * pixels.channels;
        if (pixels.pixels[at] < 150) issues.push("Carousel: правая кнопка остаётся на широком viewport");
        await evaluate(socket, "document.getElementById('plugin').style.width='480px'");
        await cdp(socket, "Emulation.clearDeviceMetricsOverride");
    }

    // Все payload галереи ссылаются на один и тот же шрифт: после первой загрузки его не скачивают повторно.
    const galleryFontRequests = fontRequests - fontRequestsBeforeGallery;
    if (galleryFontRequests > 1) {
        issues.push(`шрифт скачан ${galleryFontRequests} раз за ${cards.length} payload (ожидалась одна загрузка)`);
    }

    // Стили и текст по умолчанию из payload не ломают render истории со вспомогательными элементами.
    if (!only || only.includes("DropZone")) {
        const withDefaults = await evaluateAsync(socket, `window.__galleryRenderWithHostDefaults("DropZone")`);
        if (withDefaults.type !== "success" || withDefaults.warnings?.length) {
            issues.push(`DropZone со стилями по умолчанию: ожидался success без предупреждений, получено ${JSON.stringify(withDefaults)}`);
        }
    }
    // Иконка, которой нет в реестре плагина, не останавливает Compose: компонент рисуется, а результат предупреждает.
    if (!only || only.includes("AccordionItem")) {
        const unknownIcon = await evaluateAsync(
            socket,
            `window.__galleryRenderWithProperty("AccordionItem", "closedIcon", {type: "literal", value: "no.such.icon.16"})`,
        );
        if (unknownIcon.type !== "success" || !unknownIcon.warnings?.some((w) => w.code === "unknown_icon")) {
            issues.push(`AccordionItem с неизвестной иконкой: ожидались success и unknown_icon, получено ${JSON.stringify(unknownIcon)}`);
        }
    }
    // Иконки приходят SVG-ресурсами payload (`icon:<имя>`) и рисуются Skia SVG: у каждой иконки свой кадр, а иконка,
    // которую не удалось скачать или разобрать, даёт предупреждение `unknown_icon`, а не останавливает Compose.
    if (!only || only.includes("AccordionItem")) {
        const svgIcons = ["AddOutline", "SearchOutline", "CandyOutlineBold", "Brightness0Fill", "PowerWireCableOutlineBold", "DislikeFill"];
        const renderIcon = (name, file) => evaluateAsync(
            socket,
            `window.__galleryRenderWithSvgIcon("AccordionItem", "openedIcon", ${JSON.stringify(name)}, ${JSON.stringify(file)})`,
        );
        const broken = await renderIcon("test.broken.16", "broken.svg");
        const missing = await renderIcon("test.missing.16", "no-such-icon.svg");
        const withoutIcon = await stableShot();
        for (const [label, result] of [["не SVG", broken], ["нет файла", missing]]) {
            if (result.type !== "success" || !result.warnings?.some((w) => w.code === "unknown_icon")) {
                issues.push(`SVG иконка (${label}): ожидались success и unknown_icon, получено ${JSON.stringify(result)}`);
            }
        }
        const frames = new Map();
        for (const name of svgIcons) {
            const errorsBefore = pageErrors.length;
            const result = await renderIcon(`test.${name.toLowerCase()}.24`, `${name}-24.svg`);
            const shot = await stableShot();
            frames.set(name, shot);
            if (result.type !== "success" || result.warnings?.length) {
                issues.push(`SVG иконка ${name}: ожидался success без предупреждений, получено ${JSON.stringify(result)}`);
            }
            if (pageErrors.length > errorsBefore) issues.push(`SVG иконка ${name}: ошибки страницы ${JSON.stringify(pageErrors.slice(errorsBefore))}`);
            if (shot.equals(withoutIcon)) issues.push(`SVG иконка ${name} не отличается от кадра без иконки: иконка не нарисована`);
            if (process.env.SVG_ICON_SHOTS) {
                mkdirSync(process.env.SVG_ICON_SHOTS, {recursive: true});
                writeFileSync(join(process.env.SVG_ICON_SHOTS, `${name}.png`), shot);
            }
        }
        const distinct = new Set([...frames.values()].map((shot) => shot.toString("base64")));
        if (distinct.size !== frames.size) issues.push(`SVG иконки рисуются одинаково: ${distinct.size} разных кадров из ${frames.size}`);
    }
    // Конфигурация может не содержать `textStyle`: TextSkeleton всё равно должен нарисоваться, а не остановить Compose.
    if (!only || only.includes("TextSkeleton")) {
        const withoutTextStyle = await evaluateAsync(socket, `window.__galleryRenderWithout("TextSkeleton", "textStyle")`);
        if (withoutTextStyle.type !== "success") {
            issues.push(`TextSkeleton без textStyle: ${withoutTextStyle.type}/${withoutTextStyle.code ?? ""} ${withoutTextStyle.message ?? ""}`);
        }
    }

    // Остановившийся Compose не должен сообщать успех (последний шаг: после него плагин мёртв).
    const crash = await evaluateAsync(socket, "window.__galleryCrash()");
    if (crash.first.type !== "failure" || crash.first.code !== "render_crashed") {
        issues.push(`сбой layout: ожидался отказ render_crashed, получено ${crash.first.type}/${crash.first.code ?? ""} ${crash.first.message ?? ""}`);
    }
    if (crash.second.type !== "failure" || crash.second.code !== "plugin_crashed") {
        issues.push(`после сбоя: ожидался отказ plugin_crashed, получено ${crash.second.type}/${crash.second.code ?? ""}`);
    }
    // Причина сбоя доходит до хоста: stack или запись консоли, одинаковые у первого и последующих отказов.
    for (const [name, result] of [["render_crashed", crash.first], ["plugin_crashed", crash.second]]) {
        if (!result.details || (!result.details.stack && !result.details.consoleError)) {
            issues.push(`${name}: в отказе нет details.stack и details.consoleError (${result.message ?? ""})`);
        }
    }
    if (!/Constraints/.test(crash.first.message) || !/Constraints/.test(crash.first.details?.consoleError ?? "")) {
        issues.push(`render_crashed: ожидалась причина сбоя layout (Constraints), получено ${crash.first.message}`);
    }
    if (JSON.stringify(crash.first.details) !== JSON.stringify(crash.second.details)) {
        issues.push("plugin_crashed отдаёт details, отличные от первого сбоя");
    }

    // Одинаковые кадры у разных компонентов допустимы только из списка (общий стиль или общая история-триггер).
    const byContent = new Map();
    for (const [componentId, png] of shots) {
        const key = png.toString("base64");
        byContent.set(key, [...(byContent.get(key) ?? []), componentId]);
    }
    for (const group of byContent.values()) {
        if (group.length < 2) continue;
        const allowed = IDENTICAL_FRAMES.some((expected) => expected.length === group.length && expected.every((id) => group.includes(id)));
        if (!allowed) issues.push(`${group.join(", ")}: одинаковые кадры у разных компонентов вне списка допустимых`);
    }
    const html = `<!doctype html><meta charset="utf-8"><title>Compose preview gallery</title>
<style>body{font:14px sans-serif;margin:16px}.grid{display:flex;flex-wrap:wrap;gap:12px}
.card{width:240px;border:1px solid #ccc;border-radius:6px;padding:6px}.bad{border-color:#c00;background:#fff0f0}
img{width:100%;image-rendering:auto;border:1px solid #eee}small{color:#555;display:block}</style>
<h1>Compose preview: ${cards.length} компонентов, проблем: ${issues.length}</h1>
<div class="grid">${cards.map((card) => `<div class="card${card.problems.length ? " bad" : ""}">
<b>${escapeHtml(card.componentId)}</b><img src="${escapeHtml(card.componentId)}.png" alt="">
<small>свойств: ${card.propertyCount}, вложенных стилей: ${card.styleCount}, цветов в кадре: ${card.statistics.colours}</small>
${card.opened ? `<img src="${escapeHtml(card.componentId)}-open.png" alt=""><small>после клика по триггеру</small>` : ""}
${card.problems.map((problem) => `<small style="color:#c00">${escapeHtml(problem)}</small>`).join("")}</div>`).join("")}</div>`;
    writeFileSync(join(galleryDirectory, "index.html"), html);
    writeFileSync(join(galleryDirectory, "results.json"), JSON.stringify({cards, issues}, null, 2));
    console.log(JSON.stringify({gallery: {components: cards.length, issues: issues.length, directory: galleryDirectory}}));
    if (issues.length) throw new Error(`Gallery found problems in ${issues.length} components:\n${issues.join("\n")}`);
}

await listen(server);
const userDataDirectory = mkdtempSync(join(tmpdir(), "preview-browser-test-"));
let chrome;
try {
    const {port} = server.address();
    const debugPort = await freePort();
    chrome = spawn(chromePath, [
        "--headless=new",
        // Compose рисует в WebGL-холст; без программного рендерера он не попадает в скриншот.
        "--use-angle=swiftshader",
        "--enable-unsafe-swiftshader",
        "--ignore-gpu-blocklist",
        "--no-sandbox",
        `--remote-debugging-port=${debugPort}`,
        `--user-data-dir=${userDataDirectory}`,
        `http://127.0.0.1:${port}/browser-test.html`,
    ]);
    let stderr = "";
    chrome.stderr.on("data", (chunk) => stderr += chunk);

    const socket = await connectToPage(debugPort);
    await open(socket);
    let resultText = "running";
    for (let attempt = 0; attempt < 120 && resultText === "running"; attempt += 1) {
        resultText = await evaluate(
            socket,
            "document.getElementById('result')?.textContent || 'running'",
        );
        if (resultText === "running") await delay(250);
    }
    if (resultText === "running") {
        const diagnostics = await evaluate(
            socket,
            `JSON.stringify({
                iframeBody: document.getElementById("plugin")?.contentDocument?.body?.innerText,
                directApi: typeof document.getElementById("plugin")?.contentWindow?.submitPreviewPayload,
                readyCallback: typeof document.getElementById("plugin")?.contentWindow?.__sddsPreviewReady,
                kotlinApi: typeof document.getElementById("plugin")?.contentWindow?.["preview-compose-plugin"]
            })`,
        );
        socket.close();
        throw new Error(`Browser test timed out: ${diagnostics}\n${stderr}`);
    }
    const result = JSON.parse(resultText);
    console.log(JSON.stringify(result));
    if (result.status !== "passed") {
        socket.close();
        throw new Error(result.message || "Browser test failed");
    }
    try {
        if (galleryDirectory) await runGallery(socket, port);
    } finally {
        socket.close();
    }
} finally {
    if (chrome && chrome.exitCode === null) {
        const closed = new Promise((resolve) => chrome.once("close", resolve));
        chrome.kill();
        await closed;
    }
    server.closeAllConnections();
    await new Promise((resolve) => server.close(resolve));
    rmSync(userDataDirectory, {recursive: true, force: true, maxRetries: 5, retryDelay: 100});
}
