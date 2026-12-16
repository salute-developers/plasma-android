# Compose Preview Plugin

Self-contained Wasm-плагин для отображения SDDS Compose-компонентов из полного
`PreviewPayload`. Плагин поддерживает все компоненты `uikit-compose` (79 компонентов api-меты); список лежит
в `components` manifest.

## Сборка

Из корня репозитория:

```bash
./gradlew -p integration-core :preview-compose-plugin:previewPluginArtifact
```

Готовый архив:

```text
integration-core/preview-compose-plugin/build/distributions/preview-compose-plugin.zip
```

Архив содержит:

- `index.html` — browser entrypoint;
- `preview-plugin.json` — manifest (собирается при сборке, см. «Как добавить компонент»);
- `api-meta.json` — api-мета `uikit-compose`, по которой сгенерированы фабрики плагина; её импортирует бэкенд DSB;
- `preview-compose-plugin.js` — загрузчик приложения;
- Kotlin/Wasm и Skiko Wasm binaries;
- `composeResources/` — Compose-ресурсы историй (иллюстрации и т.п.); без них истории, использующие ресурсы,
  падают при отрисовке.

## Публикация

CI отправляет ZIP вместе с `api-meta.json` в DS Builder через CLI. Бэкенд регистрирует Core и записывает связанное превью за одну операцию.

| Источник | Запуск | DS Builder |
|---|---|---|
| `develop` | Релевантный push | dev, канал Core `dev` |
| PR из этого репозитория | Ручной запуск `Publish Compose preview plugin` по номеру открытого PR | dev, канал `dev`, явный выбор версии `<UIKit>-pr.<номер>.<SHA>` |
| Тег Compose UIKit | Central Portal подтвердил `PUBLISHED` для точных координат пакета из этого SHA | dev и prod, канал `stable` |

После подтверждения Central Portal релиз передаёт тег, SHA и версию в `Build and publish Compose preview plugin`. Этот запуск собирает один ZIP. Задачи отправки проверяют его SHA-256 и выполняются независимо. Изменения только в превью попадают в `stable` со следующим выпуском Compose UIKit.

Для каждого стенда отправки выполняются по очереди. Перед публикацией из `develop` workflow проверяет номер последнего запуска по push в эту ветку с учётом фильтра путей. Если уже есть более новый запуск, старый пропускает отправку, даже при ручном перезапуске. Если новый запуск завершился ошибкой, повторите его. Публикации из PR и релизов проходят через ту же очередь своего стенда без этой проверки.

### Выкат

До слияния в `develop` выставьте `DSB_PUBLISH_DEV_ENABLED=false`. До готовности prod оставьте `DSB_PUBLISH_PROM_ENABLED=false`. Разверните совместимый backend DS Builder и выпустите JVM CLI с флагами `--source`, `--pull-request` и `--source-commit` из [DS Builder #246](https://github.com/salute-developers/design-system-builder/pull/246).

В GitHub Actions закрепите опубликованный релиз DS Builder CLI в `DSB_CORE_RELEASE_CLI_VERSION`. Задайте секреты `DSB_API_URL`, `DSB_CLIENT_ID` и `DSB_CLIENT_SECRET` отдельно в окружениях `preview-dev` и `preview-prom`. Имена в обоих окружениях одинаковые, значения берутся от соответствующего стенда и его отдельной учётки. После проверки тестового PR публикации из `develop` и релизная отправка на dev включаются `DSB_PUBLISH_DEV_ENABLED=true`, релизная отправка на prod включается `DSB_PUBLISH_PROM_ENABLED=true`.

В настройках GitHub Environments разрешите публикации в `preview-dev` из `main` и `develop`, в `preview-prom` из `main`. Храните учётные данные только в этих окружениях. Если секреты уже созданы с суффиксами `_DEV` или `_PROM`, задайте их в соответствующем окружении под именами выше. Удалите дубликаты с уровня репозитория.

Перед первой ручной публикацией или выпуском UIKit доставьте оба workflow публикации в `main`. GitHub запускает `workflow_run` по конфигурации основной ветки.

### Проверка PR

Запускать публикацию следует участнику с правом записи после проверки изменений в PR из этого репозитория. Сборка исполняет код PR. Сверка SHA-256 и manifest подтверждает целостность переданного ZIP и соответствие ожидаемым координатам. Она не доказывает безопасность кода внутри архива. Для PR доступен только dev-стенд.

Для PR откройте `Publish Compose preview plugin`, выберите `Run workflow` на `main` или `develop`, введите номер PR и включите `apply` для записи. Ручной запуск фиксирует SHA PR. После его завершения `Build and publish Compose preview plugin` проверяет, что PR открыт в этом репозитории, затем собирает ZIP из зафиксированного коммита, даже если ветка PR обновилась. Сборка выполняется без секретов DS Builder и доступа к кешу GitHub Actions. Задача публикации сверяет контрольную сумму и метаданные ZIP, выполняет пробную отправку и при `apply=true` записывает сборку. SHA, версия Core, build ID и хеш меты указаны в итогах второго запуска. Выберите эту версию явно в тестовой ДС. Режим «Последняя» продолжает использовать обычный Core.

### Повторная отправка после сбоя

- Если `publish-uikit` уже передал архив в Central и сохранил deployment ID, а `confirm-central` завершился ошибкой, в `Publish UIKit Compose Release` выберите `Re-run failed jobs`. Сначала проверьте статус deployment. При `Re-run all jobs` повторится загрузка той же версии, которую Central может отклонить.
- Если подтверждение прошло, а отправка превью на один из стендов упала, повторите только неудачную задачу в `Build and publish Compose preview plugin`. Она использует исходный ZIP. Выпуск UIKit повторять не нужно.

### Идентификация билда

Manifest содержит поля, которые бэкенд сверяет с архивом:

| Поле | Значение |
|---|---|
| `commit` | полный sha коммита сборки |
| `version` | первые 12 hex SHA-256 от commit и координат Core, идентификатор билда |
| `uikitComposeVersion` | эффективная `coreVersion` либо dev-версия на базе HEAD |
| `apiMetaSha256` | sha256 файла `api-meta.json` из архива |

Версия `uikit-compose` — метка: плагин собирается из локальных исходников коммита, на `develop` они могут
опережать последний релиз. Точная привязка к мете — `apiMetaSha256`. Коммит определяется `git rev-parse HEAD`,
значение можно задать явно: `-PpreviewCommit=<sha>`.

### Локальная проверка публикации

Из корня репозитория:

```bash
./gradlew -p integration-core :preview-compose-plugin:previewPluginArtifact
```

Поднимите локальный контур DSB (`./setup-local.sh` в репозитории design-system-builder), затем отправьте архив.
Пробная отправка ничего не записывает; запись выполняется с `--apply`. Служебная учётка локального контура
задана в realm (`dsbuilder-preview-publisher`):

```bash
export DSBUILDER_CLIENT_ID=dsbuilder-preview-publisher
export DSBUILDER_CLIENT_SECRET=dev-preview-publisher-secret
dsbuilder preview-plugin publish --platform compose --channel dev \
  --from integration-core/preview-compose-plugin/build/distributions/preview-compose-plugin.zip \
  --api-url http://localhost:8080 --apply
```

Файлы плагина попадают в MinIO контура (бакет `compose-preview`), а клиент DSB берёт адрес активного билда у
бэкенда. Для проверки плагина без бэкенда используйте раздачу архива и `VITE_COMPOSE_PREVIEW_PLUGIN_URL` клиента
(см. README клиента DSB).

## Размещение вручную

Для локальной отладки без бэкенда архив можно раздать любым статическим сервером. Распакуйте его в отдельный
каталог и публикуйте содержимое из одного URL:

```text
https://preview.example.com/compose/
├── index.html
├── preview-plugin.json
├── api-meta.json
├── preview-compose-plugin.js
├── composeResources/
└── *.wasm
```

Плагин необходимо открывать по HTTP/HTTPS. Запуск `index.html` через `file://` не поддерживается,
поскольку браузеру требуется загружать Wasm-файлы и font assets.

Для локальной проверки можно распаковать архив и запустить любой статический HTTP-сервер:

```bash
unzip integration-core/preview-compose-plugin/build/distributions/preview-compose-plugin.zip \
  -d /tmp/preview-compose-plugin
python3 -m http.server 8080 --directory /tmp/preview-compose-plugin
```

После этого плагин доступен по адресу `http://localhost:8080/`.

## Как добавить компонент

Компонент попадает в preview без кода в плагине: достаточно истории и записи в api-мете.

1. Компонент должен быть в `uikit-compose-api-meta.json` (его строит `uikit-compose`). Для каждой записи меты при сборке
   плагина генерируется фабрика стиля (задача `generateComposePreview` плагина Design System Builder, блок `dsBuilder.preview`):
   метод билдера выбирается по тем же правилам, что и в Theme Builder (общий файл `OverloadRules.kt`), вызовы порождаются
   как обычный код. Набор компонентов можно ограничить свойством `-PpreviewComponents=A,B`.
2. В `uikit-compose-fixtures` для компонента должна быть история `@Story(componentId = "<componentName из меты>")`.
   `componentId` совпадает с именем компонента в мете и может отличаться от `ComponentKey.value`
   (`CheckBox` и `Checkbox`). История без `componentId` остаётся в демо, но в preview не участвует.
3. `previewComponentsFrom` собирает компоненты плагина из записей `StoryRegistry.previewEntries()` и сгенерированных
   фабрик; `components` в `preview-plugin.json` генерируется из списка фабрик (шаблон в `src/manifest`).

Проверки: `StyleFactoryCoverageTest` сверяет мету, фабрики и истории (исключения перечислены в тесте с причиной),
браузерный тест рисует каждый компонент (галерея) и сверяет manifest с описаниями компонентов.

## Передача payload

Плагин принимает полный `PreviewPayload`, а не patch. Поддерживаются два способа подключения.

### Прямой вызов

Если host и плагин работают в одном window:

```javascript
const result = await window.submitPreviewPayload(payload);
if (result.type === "failure") {
  console.error(result.code, result.message);
}
```

`payload` может быть JavaScript-объектом или сериализованной JSON-строкой:

```javascript
await window.submitPreviewPayload(JSON.stringify(payload));
```

Функция становится доступна после загрузки `index.html`, самостоятельно ожидает Wasm runtime и
завершает Promise только после подготовки payload и применения актуального Compose state.
Результат — существующий `PreviewResult.Success` или `PreviewResult.Failure` с тем же
`requestId`.

Описание controls зарегистрированной story доступно независимо от render state:

```javascript
const result = await window.describePreviewComponent("BasicButton");
if (result.type === "success") {
  console.log(result.description.properties);
}
```

### iframe и postMessage

Host может загрузить плагин в iframe:

```html
<iframe
  id="compose-preview"
  src="https://preview.example.com/compose/index.html"
></iframe>
```

Полный payload передаётся сообщением типа `sdds.preview.payload`:

```javascript
const iframe = document.getElementById("compose-preview");

iframe.contentWindow.postMessage(
  {
    type: "sdds.preview.payload",
    payload,
  },
  "https://preview.example.com",
);
```

Событие iframe `load` не означает готовность Wasm. Host должен дождаться lifecycle message:

```javascript
window.addEventListener("message", (event) => {
  if (
    event.source === iframe.contentWindow &&
    event.data?.type === "sdds.preview.ready" &&
    event.data.protocolVersion === 1
  ) {
    // Plugin готов принять первый полный payload.
  }
});
```

После обработки plugin отправляет результат в исходный `event.source`, используя исходный
`event.origin` как `targetOrigin`:

```javascript
window.addEventListener("message", (event) => {
  if (event.source !== iframe.contentWindow) return;
  if (event.data?.type !== "sdds.preview.result") return;
  const result = event.data.result;
  console.log(result.requestId, result.type);
});
```

Для получения description через iframe host отправляет отдельный коррелированный request:

```javascript
iframe.contentWindow.postMessage(
  {
    type: "sdds.preview.describe",
    requestId: "describe-1",
    componentId: "BasicButton",
  },
  "https://preview.example.com",
);

window.addEventListener("message", (event) => {
  if (event.source !== iframe.contentWindow) return;
  if (event.data?.type !== "sdds.preview.description") return;
  console.log(event.data.result.requestId, event.data.result);
});
```

Describe requests имеют собственный lifecycle и не отменяют render requests.

Каждый host request должен иметь уникальный непустой `requestId`. Следующий полный payload
заменяет предыдущие theme, component properties и example state без перезапуска Wasm application.
Если более старый запрос заканчивает подготовку после нового, он получает failure с code
`superseded` и не заменяет актуальный render.

## Font assets

Font-family tokens могут ссылаться на TTF/OTF assets из payload:

```json
{
  "assets": [
    {
      "id": "font.body.regular",
      "type": "TTF",
      "url": "https://assets.example.com/fonts/body-regular.ttf",
      "digest": "sha256:..."
    }
  ]
}
```

URL загружается браузером через `fetch`. Сервер assets должен:

- разрешать CORS для origin плагина;
- возвращать успешный HTTP status;
- отдавать непустое содержимое TTF/OTF.

Если обязательный font недоступен и `allowFallback=false`, подготовка payload завершается ошибкой.
При `allowFallback=true` используется `FontFamily.Default`.

## Manifest

`preview-plugin.json` описывает entrypoint, protocol version, bridge и поддержанные компоненты.
Перед подключением host может прочитать manifest:

```javascript
const manifest = await fetch(
  "https://preview.example.com/compose/preview-plugin.json",
).then((response) => response.json());
```

Текущий идентификатор plugin: `sdds.compose.preview`, версия Preview Protocol: `1`.
Список `components` формируется при сборке из сгенерированных фабрик, вручную его править не нужно.
`payloadBridge` объявляет direct render/describe API и transport message types:
`sdds.preview.payload`, `sdds.preview.ready`, `sdds.preview.result`,
`sdds.preview.describe` и `sdds.preview.description`.

## Проверка production artifact

Focused JVM tests, artifact и browser lifecycle запускаются из корня репозитория:

```bash
./gradlew -p integration-core \
  :preview-compose-plugin:jvmTest \
  :preview-compose-plugin:previewPluginArtifact \
  :preview-compose-plugin:previewPluginBrowserTest
```

Browser test использует headless Chrome (с программным WebGL) и настоящий OTF asset. Путь к Chrome можно
переопределить через `-PpreviewChromePath=/path/to/chrome`.

Кроме функциональных проверок тест запускает галерею: каждый компонент из manifest отрисовывается с пробными
значениями свойств из api-меты, проверяются успех, отсутствие предупреждений и непустой кадр, ошибки страницы
и застывший рендер. Скриншоты и страница `index.html` для просмотра лежат в
`integration-core/preview-compose-plugin/build/browser-test/gallery/`. Тест падает со списком всех проблемных компонентов.

## Ограничения

- Иконки (`ImageSource`) и тени (`ShadowAppearance`) в preview пока не поддерживаются: такие свойства
  пропускаются с предупреждением `unsupported_property`.
- Исключение при композиции компонента (например, нехватка ресурса) останавливает рендер до перезагрузки
  страницы: результат `success` отправляется после применения состояния, до отрисовки.
- Каждый update передаёт полный payload.
- WOFF/WOFF2 и variable-font axes не поддерживаются.
- Проверка доверенного origin, подпись artifact и publication pipeline пока не реализованы.
- Ready message временно отправляется parent с `targetOrigin="*"`, поскольку production origin
  allowlist относится к отдельному trust-policy change. Payload results всегда направляются
  только исходному sender/origin.
- Host отвечает за sandbox/CSP iframe, проверку `event.source`, `event.origin` и совместимости
  manifest.

## Поставка Core в DS Builder

Канал задаётся при загрузке обязательным `--channel stable|dev`, независимо от ZIP и URL сервера.
Сборка не выбирает канал. `-PcoreVersion` задаёт одинаковую версию в
`uikitComposeVersion` и `coreRelease.version`; без параметра используется
`<baseVersion>-dev.<полный HEAD>`. Для новой меты без коммита задайте новую версию:

```bash
./gradlew -p integration-core :preview-compose-plugin:previewPluginArtifact \
  -PcoreVersion=0.57.0-dev.local.2
dsbuilder preview-plugin publish --platform compose --channel dev \
  --from integration-core/preview-compose-plugin/build/distributions/preview-compose-plugin.zip \
  --api-url http://localhost:8080 --apply
```

Build ID детерминированно зависит от базового HEAD и координат Core; новая версия
получает отдельный ID без коммита. Повтор сборки той же комбинации сохраняет ID.
`previewCommit` указывает на настоящий HEAD, но не доказывает отсутствие локальных
изменений. Gradle и CLI не требуют чистого Git-дерева. Версии Maven не меняются.
Проверка релизного источника stable принадлежит CI. Сборка сама ничего не загружает.
Сервер сохраняет неизменяемость Core-координат, меты и зарегистрированного канала.

`api-meta.json` остаётся исходным массивом из JVM-ресурса UIKit; его байты и SHA-256 не нормализуются.
Поле `components` описывает рендеримые истории и не фильтрует мету.
Новая версия Core добавляется в каталог DS Builder. Для каждой платформы любой ДС
в настройках выбираются канал stable/dev и конкретная версия (pinned) либо latest —
«Последняя (номер версии)» в списке. Новый импорт обновляет только latest-черновики
соответствующего канала; pinned и опубликованные версии сохраняют свой Core.
Повторный импорт и preview B2 не продвигают Core. Producer всегда передаёт
конкретные координаты: latest не используется в manifest, Gradle-версии или мете.
Следующий черновик наследует политику выбора; локальные сохранённые снимки
продолжают работать с конкретным Core без разрешения latest на сервере.

Проверки контракта без Wasm: `node --test src/browserTest/core-release-*.test.mjs`
из каталога модуля либо `./gradlew -p integration-core :preview-compose-plugin:verifyCoreReleasePolicy`.
Эти модульные фикстуры проверяют validator и не являются реальными A/B-артефактами.
Полная проверка требует настоящих `previewPluginArtifact`, `verifyPreviewPluginArtifact`
и `previewPluginBrowserTest` из тех же исходников.

Смена Core-версии меняет ZIP и build ID. Канал загрузки не меняет архив.
Старые ZIP с Core-координатами поддерживаются; их поле channel игнорируется.
Для архивов без Core-координат нужна пересборка.
CI не отправляет артефакты, пока переменная `DSB_CORE_RELEASE_CLI_VERSION` не указывает
на выпущенный CLI с поддержкой этого контракта. Старый `cli-v0.1.0` не подставляется.

### Когда задавать coreVersion

`-PcoreVersion` — версия Core, которому принадлежат мета и preview, а не отдельная
версия плагина. Параметр не публикует Maven-библиотеку и не меняет её версию.

- Для обычной локальной сборки параметр можно опустить: используется
  `<baseVersion>-dev.<полный HEAD>`.
- Если изменилась мета без нового коммита, задайте новую `coreVersion` явно:
  мета уже зарегистрированного Core неизменяема.
- Если изменился только preview, используйте прежнюю `coreVersion`. Для
  незакреплённой dev-сборки обычная загрузка заменит файлы под тем же build ID.
- Для stable или preview, закреплённого опубликованной ДС, замена запрещена:
  новая preview-сборка требует нового build ID. Новый commit при той же
  `coreVersion` даёт новый ID; опубликованные ДС сохраняют прежнюю сборку,
  черновики используют последнюю совместимую сборку того же Core.

Канал выбирается только при загрузке: обязательным `--channel dev|stable`.

### Замена локальной dev-сборки

Если изменился только preview, а Core и исходная мета остались прежними, незакреплённая
сборка заменяется обычной загрузкой под тем же build ID:

```bash
dsbuilder preview-plugin publish --platform compose --channel dev \
  --from integration-core/preview-compose-plugin/build/distributions/preview-compose-plugin.zip \
  --api-url http://localhost:8080 --apply
```

Без `--apply` выполняется только проверка. Замена разрешена только для dev; опубликованная ДС закрепляет
сборку и запрещает её замену. Для изменённого API/меты нужна новая версия Core.
При успешной замене сервер возвращает `outcome=replaced` и новый URL при прежнем build ID.
Новый каталог файлов становится доступным целиком, затем прежний удаляется; браузер
получает новую редакцию после перезагрузки страницы. Редакции не накапливаются как
постоянные сборки S3. Ошибки очистки подбираются последующими загрузками.
Gradle сам ничего не загружает; загрузка CLI выполняется явно.
