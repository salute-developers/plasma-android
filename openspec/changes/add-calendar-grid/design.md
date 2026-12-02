## Context

`CalendarGrid`/`Calendar` проектируются для Compose- стака `sdds-core/uikit-compose` — это настоящий Compose Multiplatform (`convention.cmp-lib`, цели: `jvm`, `android`, `ios*`, `macos*`, `js`, `wasmJs`). Следствия, задающие почти все решения ниже:

1. **Модуль темо-агностичен.** В `commonMain` нет `LocalXxxTheme` — компонент получает визуальные значения только через `LocalXxxStyle` (`val LocalXxxStyle = compositionLocalOf(structuralEqualityPolicy()) { … }`, `@Immutable interface XxxStyle : Style`, `@ApiInfo interface XxxStyleBuilder`, `XxxDimensions`). Реальные темы и цвета живут в `tokens/*` и **генерируются** Theme Builder'ом по `@ApiInfo`/`@ApiStateSet`. В ядре — только fallback-плейсхолдеры (как `Color.Green`/`Color.Red` в `CheckBoxStyle`).
2. **`java.time` недоступен** в общем коде; `kotlinx-datetime` в `libs.versions.toml` нет. Дата/время в модуле доступны только через `expect/actual` `internal/platform/PlatformClock.kt`.
3. **Идиома раскладки модуля — кастомный `Layout {}`/`Modifier.layout{}`** (~23 файла: `internal/wheel/BaseWheel.kt`, `internal/textfield/TextFieldLayout.kt`, `internal/navigationbar/NavigationBarLayout.kt`, `internal/tabs/*MeasurePolicy`). Сеточных примитивов в модуле **нет** (единственный `LazyVerticalGrid` в `Icon.kt:48` — по `git log` мусорный leftover).
4. **Состояние поднимают наружу**: `Carousel(state: PagerState, …)` обёртывает `HorizontalPager` (`Carousel.kt:144`) и принимает внешний `PagerState`; интеракции — через `interactions/InteractiveColor`/`StatefulValue`; «безстилевые» базы уносят в `internal/<name>/Base<Name>.kt`.
5. Референс поведения — web/React-реализация команды: составной календарь (заголовок поверх сетки), фиксированная высота, серые кликабельные дни соседнего месяца с перелистыванием+выбором.
6. В Figma у ячейки есть состояния hover/selected/focus-обводка/out-of-month/точки-индикаторы и **роли диапазона** (скруглённый внешний угол у первого/последнего дня диапазона, прямоугольные фоны у середины) — range рисуется пер-ячеечно, не общим слоем.

## Goals / Non-Goals

**Goals:**
- `CalendarGrid` — чистый презентационный месяц `7×6`; `Calendar` — составной компонент с листанием месяцев и статичным заголовком.
- Внутренний переиспользуемый слой `internal/grid/`: геометрия, ячейка, роли диапазона, оболочка листания — чтобы будущие `MonthGrid`/`QuarterGrid`/`YearGrid` и `DatePicker` не переизобретали сетку.
- Компактная своя модель даты в публичном API без новых зависимостей.
- Стилевой контракт, готовый к генерации Theme Builder'ом.
- Поэтапная реализуемость: от модели → ячейки → сетки → составного календаря, каждая ступень вливается независимо (см. `tasks.md`).

**Non-Goals:**
- View-система (`sdds-core/uikit`) — не трогается.
- Генерируемые per-brand стили `tokens/*/styles/{calendargrid,calendar}/*` — **вне скоупа, не трогаются** (AUTO-GENERATED через `theme-converter`); в ядре — только fallback-цвета.
- Режимы «месяцы/четверти/годы» (`MonthGrid`/`QuarterGrid`/`YearGrid`) и `DatePicker`/`TimePicker` как компоненты — **отдельные будущие изменения**; здесь закладывается только переиспользуемый внутренний слой и аддитивность API.
- Range-реализация, hover/focus-обводка, точки-индикаторы — **API готовим сразу, реализация отложена** (вторая очередь задач).
- View-паритет и `TimePicker`-на-сетке (у `TimePicker`, вероятно, будет `Wheel`) — не проектируем.
- Keyboard/DPAD навигация по сетке — отложена (семантику закладываем сейчас).

## Architecture (two-layer skeleton)

```
        ПУБЛИЧНЫЙ СЛОЙ (у каждого свой Style + @ApiInfo + токены в tokens/*)
 ┌──────────────┐  ┌──────────────┐  ┌────────────┐  ┌────────────┐
 │ CalendarGrid │  │  MonthGrid   │  │QuarterGrid │  │  YearGrid  │  ← этот change:
 │   (дни)      │  │ (будущее)    │  │ (будущее)  │  │ (будущее)  │    только CalendarGrid
 └──────┬───────┘  └──────┬───────┘  └─────┬──────┘  └─────┬──────┘
        └─────────────────┴────────┬────────┴───────────────┘
   ВНУТРЕННИЙ СЛОЙ  internal/grid/  (НЕ публичный, своих стилей нет)
   ┌────────────────────────────────────────────────────────┐
   │ GridCellsLayout(cols, rows, gap…)      — геометрия      │
   │ GridItemRole / GridItemVisualState     — флаги ячейки   │
   │ BaseGridCell(role, colors, shapes, …)  — тело ячейки    │
   │ PeriodPager(unit, header, pagerState)  — заголовок+лист │
   └────────────────────────────────────────────────────────┘
```

## Component tree (Calendar, режим «дни»)

```
Calendar (state: CalendarState)
├── Header: «Ноябрь 2026»   ← СТАТИЧЕН, текст = state.currentMonth производная от pagerState
├── WeekDaysRow: пн вт ср чт пт сб вс
└── HorizontalPager(state = pagerState, pageCount = months in range)
      page(i) → CalendarGrid(
                    month = monthAt(i),           // 42 ячейки, готовая модель
                    selection = state.selection,  //Single|Range(a..b)
                    onDayClick = state::onDayClick,
                 )
```

## Decisions

### 1. Двухслойная архитектура: внутренний `internal/grid/` + публичные компоненты
Базовая «сетка» — **внутренний** слой (геометрия + ячейка + оболочка листания), НЕ публичный компонент дизайн-системы. Публичные компоненты (`CalendarGrid`, будущие `MonthGrid`/`QuarterGrid`/`YearGrid`) имеют каждый **свой** Style/`@ApiInfo`/токены.

*Обоснование*: у абстрактного публичного `Grid` нечего стилизовать, кроме gap'ов → в дизайн-системе это балласт (каждый публичный компонент = Style + Theme Builder + токены + API-дампы + скриншоты). Общего по факту три вещи: геометрия `cols×rows`, оболочка «заголовок+листание», модель селекции/ролей — всё это живёт в `internal`. Разный визуал ячейки остаётся в публичном слое.
*Анти-паттерн, от которого удерживаемся*: один сверх-обобщённый `CalendarGrid(mode = DAYS|MONTHS|…)` — превратил бы `CalendarGridStyle` в простыню вложенных `when`, и это унаследовал бы Theme Builder.

### 2. Модель даты — своя компактная, не `kotlinx-datetime`
Публичные типы: `CalendarDay(year: Int, month: Int, dayOfMonth: Int, isOutOfMonth: Boolean)` и `CalendarMonth(year, month, weekStartDay)` c фабрикой `CalendarMonth.of(...)`, выдающей ровно **42 ячейки** (6 рядов × 7). Арифметика (сколько рядов, смещение первого дня, дни соседних месяцев) — чистый Kotlin; текущая дата — через существующий `PlatformClock` (`expect/actual`).

*Обоснование*: `java.time` нет в CMP-общем коде; просачивание `kotlinx-datetime` в **публичный** API `uikit-compose` навязало бы consumers библиотеку-зависимость ради типа даты. Своя модель — маленький публичный контракт, темо-агностичен, без новых зависимостей.
*Альтернатива (отклонена)*: зависимости `kotlinx-datetime` — дороже по API-поверхности.
*Цена*: свой календарный расчёт требует юнит-тестов на edges (високосные годы, месяцы в 4/5/6 рядов, границы месяцев, `weekStartDay`) — вынесено в отдельную группу задач M0.

**«Сегодня» определяет вызывающий код, а не компонент (уточнено при реализации 2026-11-19).** Изначальный план «взять текущую дату через `PlatformClock`» отклонён по двум причинам:
1. `platformCurrentTimeMillis()` **не единообразен по целям**: на iOS/macOS/Android это настоящие часы (`NSDate`/`System.currentTimeMillis`), а на **JVM и JS — монотонное время с запуска процесса** (`TimeSource.Monotonic`), из которого дату не восстановить; «today» молча превратился бы в мусор на двух целях. Заводить новый `expect/actual` под дату — 6 реализаций ради того, что можно передать параметром.
2. Компонент, читающий реальные часы, **недетерминирован в скриншотных тестах** — сегодня подсветка today есть, завтра нет.

Следствие для API: `CalendarGrid`/`Calendar` получают `today: DayDate? = null` (или аналог) снаружи; тесты и песочница фиксируют дату явно.

### 3. Начало недели — параметр с дефолтом
`CalendarMonth.of(..., weekStartDay = DayOfWeek.MONDAY)`. Для SDDS/РФ дефолт — понедельник; параметр оставляет путь к вс для отдельных брендов. (Точное решение «параметр vs токен темы» — Open Question.)

### 4. Фиксированная высота: всегда 6 рядов
Все страницы пейджера одинаковой высоты (42 ячейки всегда). Недобор докрывается днями соседних месяцев. Убирает анимацию/«прыжки» высоты и делает страницы гомогенными для `HorizontalPager`.
*Отклонено*: «ровно нужное число рядов 4–5–6 + анимация высоты» — дороже и заметно дёргается при листании.

### 5. Дни соседнего месяца: серые, заполняют сетку (вариант A)
Все 42 ячейки заполнены датами; чужие месяцы помечены `isOutOfMonth = true` и рисуятся приглушённо. (Не пустые заглушки — это M3-вариант B, отклонён в пользу iOS/Google-подобного A.)

### 6. Клик по дню соседнего месяца = перелистнуть + выбрать
Ключевое поведенческое решение. Из него следует **селекция живёт выше пейджера** (в `CalendarState`), а не на странице: выбранный день «переезжает» вместе со swipe'ом и на новой странице уже обычным образом подсвечен `selected`.

### 7. `CalendarGrid` — «глупый», логика вся снаружи
Сетка ничего не решает: принимает готовый `CalendarMonth` + `selection`, отдаёт `onDayClick(day: CalendarDay)`. Вся логика («out-of-month → `animateScrollToPage(±1)` + select», иначе `select`) — в `Calendar`. Это ровно паттерн `Carousel` (состояние снаружи, компонент — обёртка).
*Следствие для range*: API селекции проектируется как `DaySelection` (`Single(day) | Range(a..b)`), чтобы range добавился **аддитивно** (BCV-дампы `api/{jvm,android}` за этим следят), а не breaking-change'ем. Реализация range — вторая очередь.

### 8. Публичный API компонента — поднятое состояние
```kotlin
// Calendar (составной)
@Composable fun Calendar(
    state: CalendarState,                 // rememberCalendarState(...)
    modifier: Modifier = Modifier,
    style: CalendarStyle = LocalCalendarStyle.current,
)

// CalendarGrid (презентационный месяц)
@Composable fun CalendarGrid(
    month: CalendarMonth,
    selection: DaySelection,
    onDayClick: (CalendarDay) -> Unit,
    modifier: Modifier = Modifier,
    style: CalendarGridStyle = LocalCalendarGridStyle.current,
)
```
`CalendarState` = обёртка над `PagerState` (`rememberPagerState`) + `selection` + вычисляемый `currentMonth`. `PagerState` уже даёт листание и `currentPage`; слой `monthAt(page)` сопоставляет страницу↔месяц. `WeekDaysRow`/`Header` — производные от состояния, отдельного источника правды нет.

### 9. Внутренняя ячейка `BaseGridCell` — тело без стилей, состояния через StatefulValue
Общее для дня/месяца/года: клик, разрешение фона/формы из `StatefulValue` по состояниям, роль в диапазоне, out-of-period, семантика выбранности, центрирование контента. Про «день» не знает ничего.
Контент и **все визуальные значения** приходят **параметрами сверху**, как в `internal/cell/BaseCell.kt`/`internal/tabs/BaseTabItem.kt`. У внутреннего слоя НЕ может быть своего `Style`/`CompositionLocal` — иначе сломается модель Theme Builder'а.

Реализация (пересмотрена по ревью 2026-11-18 по образцу `BaseTabItem`/`BaseCheckBox`):
- `GridItemRole : ValueState` — роли participate in StatefulValue-разрешение; правило «наиболее длинного совпавшего набора» даёт `{RangeMiddle, OutOfPeriod}` приоритет над `{RangeMiddle}`;
- `GridItemExtraState : ValueState { OutOfPeriod, Current }` — не взаимоисключающие с ролью; `isToday` переименован в **`isCurrent`** (сегодня/текущий месяц/текущий год — обобщение для будущих сеток);
- **выбранность публикуется через `Modifier.selection(selected, semanticStateSource)`** — как во всём UIKit (`BaseCheckBox`, `BaseTabItem`). Критично: `StatefulValue.getValueAsState(motionContext)` строит набор как `interactive ∪ semantic`, поэтому без `Selected` в semantic-части стиль не мог бы задать `{Selected}`/`{Selected, Hovered}` и был бы вынужден перечислять все 5 ролей;
- роль и доп. состояния публикуются в `SideEffect` (`setExclusiveEnum(role)` + `set(OutOfPeriod/Current, flag)`) — тот же сплит, что в `BaseCheckBox` (SideEffect для своих состояний + `Modifier.selection` для Selected); разрешение — `StatefulValue.getValueAsState(motionContext)`;
- фон — `graphics.backgroundBrush` (не `internal.common.background`), индикация — **`graphics.LocalIndication`** (не `foundation.LocalIndication`!) иначе вместо индикации дизайн-системы рисуется Material-рябь;
- a11y: `role = Role.Button` (параметр, переопределяется) + `semantics(mergeDescendants = true) { selected = ...; contentDescription = ... }`. **Решение принято (2026-11-18)**: семантическое свойство `Selected` оставлено, хотя в `uikit-compose` его не выставляет никто (чекбокс, табы). Обоснование: у чекбокса все выбранные элементы равноправны и «кто выбран» видно из самого множества, а в календаре различение принципиально — одиночный выбор, диапазон, границы. Полная дата в `contentDescription` вместо «3» — задача вызывающего компонента (`CalendarGrid`).
- **`Motion` (анимации) в ячейку не тащим**: параметр — `MotionContext`, публичный компонент при необходимости построит `Motion` и передаст `motion.context` (шов как в `Tabs → BaseTabItem`), сигнатура ячейки не изменится.

**Важное ограничение `StatefulValue`, обнаруженное тестами (обязательно для `CalendarGridStyle`)**: `indexOfStateSet` выбирает наибольший полностью совпавший набор, а при **равенстве размеров** выигрывает **объявленный первым** (`candidate.size > bestSize`), «более специфичный по типу» не учитывается. Поскольку `Modifier.selection` выставляет `Selected` для любой выбранной ячейки, набор `{Selected}` и набор `{RangeMiddle}` равны по размеру и конкурируют. Значит **роли диапазона в стиле надо объявлять в паре с `Selected`** — `{RangeStart, Selected}`, `{RangeMiddle, Selected}`, `{RangeMiddle, Selected, OutOfPeriod}` — иначе они молча проиграют generic `{Selected}`. Зафиксировано тестами `GridItemRoleStatefulValueTest`.

Фактическая сигнатура (v1):
```kotlin
@Composable
internal fun BaseGridCell(
    visualState: GridItemVisualState,      // role: GridItemRole, isOutOfPeriod, isCurrent
    background: StatefulValue<Brush>,
    shape: StatefulValue<Shape>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    enabled: Boolean = true,
    role: Role = Role.Button,
    motionContext: MotionContext = rememberMotionContext(),
    content: @Composable () -> Unit,
)
```

### 10. Примитив раскладки сетки — свободная внутренняя зона
Формально развилка (`Column`+`Rows`+`weight(1f)`+`aspectRatio(1f)` vs свой `Layout{}`+MeasurePolicy) — **внутреннее дело**, публичный API её не касается: внутренности можно заменить, снаружи не видно. **Реализовано (2026-11-18)**: `GridCellsLayout` на собственном `MeasurePolicy` — ширина ячейки = деление ширины контейнера на `columns` (остаток центрируется наружу, а не разыгрывается между ячейками, иначе ячейки стали бы разного размера и range-шов разойшёлся бы); высота ячейки собственная, ряд = максимум в ряду. **Равномерная высота страниц достигается не растягиванием сетки, а тем, что месяц всегда отдаёт ровно 42 ячейки** (Decision 4) + одинаковый размер ячейки из стиля. Range-«пилюля» рисуется пер-ячеечно (Decision 9), поэтому не требует ни общего DrawScope, ни знания о соседях.

**Гап по Figma = 0 (уточнено 2026-11-19)**: ячейки календаря стоят вплотную и по горизонтали, и по вертикали — воздух между рядами создаётся высотой самой ячейки (в ней число + точки), а не зазором. Это обязательный ноль, а не эстетика: диапазон рисуется пер-ячеечно и должен смыкаться в непрерывный пояс, любой зазор дал бы прозрачные щели в поясе. Параметр `horizontalGap`/`verticalGap` в `GridCellsLayout` остаётся (пригодся будущим `MonthGrid`/`YearGrid` с плашками), для календаря в `CalendarGridStyle` дефолт = 0. Воздух между колонками обеспечивает сам фон/типографика, а не раскладка.

**Фон ячейки занимает её целиком, без врезки (подтверждено по Figma 2026-11-19)**: хит-зона и заливаемый фон совпадают, отдельного отступа фона (`backgroundPadding`) в стиле НЕ заводим. То, что выбранная ячейка визуально кажется «меньше колонки», — следствие формы (`dayShape`) и внутренних отступов контента, а не геометрии раскладки.

### 11. Range и состояния — API сразу, реализация позже
Figma подтверждает наличие range (роли углов) и состояний (hover/focus/точки). `DaySelection`, `GridItemRole`, `GridItemVisualState` заводятся сразу; цвета под них — в `CalendarGridStyle` с fallback'ами. Сама отрисовка range/hover/точек — вторая очередь задач.
**Точки-индикаторы (закрыто, уточнено у дизайнера и web-команды 2026-11-18)**: точка = запланированное в день событие; N событий → N точек; **жёсткий лимит 3 точки** (clamped) — гарантированная вмещаемость в ширину ячейки. Семантических типов/enum НЕТ — продукт передаёт произвольные цвета (web-реализация подтверждает). Контракт: `eventsByDay: Map<DayDate, List<Brush>>` в `CalendarGrid`/`Calendar`; `BaseGridCell` про события не знает — точки собирает `CalendarGrid` в нижнем слоте ячейки. Отклонено: slot `dayContent: @Composable (CalendarDay) -> Unit` (негарантированная вмещаемость/консистентность/скриншоты).
**Следствие для модели — DayDate**: события и селекция привязаны к дате, а не к ячейке страницы (26 января существует одновременно как свой день в январе и как серый «хвост» декабря). Поэтому модель разделяется: `DayDate(year, month, dayOfMonth)` — чистая дата (ключ `eventsByDay`, значение `DaySelection`), `CalendarDay = DayDate + isOutOfMonth` — контент ячейки.

### 12. Что из состояний ячейки выходит в публичный API (решено при группе 3, 2026-11-19)
Состояния ячейки — это словарь, которым описывается стиль; они НЕ противоречат правилу «у внутреннего слоя нет своего стиля» (Decision 1/9): стиль публичный, а состояния — лишь ключи его разрешения. Разделили по принципу «наружу только то, что нужно v1»:
- **Публично** (`com.sdds.compose.uikit`, помечено `@ApiStateSet(components = ["CalendarGrid"])`): `GridItemExtraState.{OutOfPeriod, Current}` + уже публичный `InteractiveState.Selected`. Этого хватает v1-стилю (обычный/выбранный/чужой/сегодняшний день). Прецедент — `CheckBoxStates`, `Switch`/`Splitter`/`Avatar` state-сеты.
- **Внутренне** (`internal/grid/`): `GridItemRole` (None/Single/RangeStart/…). В v1 работает только `Single`, а он для стиля адресно не нужен (выбранность уже покрыта `{Selected}`). Роли диапазона выйдем публичными вместе с range-селекцией (2-я очередь) — тогда же в стиль войдут пары `{RangeStart, Selected}` и т.п. с учётом ловушки равных наборов (Decision 9).
*Отклонено*: выводить `GridItemRole` публичным сразу (мёртвая API-поверхность до range); прятать `GridItemExtraState` и делать публичный алиас `CalendarGridStates` (дублирование + слой маппинга без выгоды).

### 13. Названия месяцев/дней недели — строки снаружи, в ядре ru-плейсхолдеры (решено при группе 4, 2026-11-19)
Заголовок месяца и шапка дней недели — **текстовые данные**, а не оформление: в `commonMain` нет `java.time`/локалей, тянуть Compose-ресурсы ради двух списков слов тяжело, а `theme-converter` генерирует токены, не строки. Решение: `Calendar` принимает `monthTitle: (CalendarMonth) -> String` и `weekDayLabel: (DayOfWeek) -> String` со значениями по умолчанию — русские плейсхолдеры («Ноябрь 2026», «Пн»…Вс»), прецедент — fallback-цвета в стилях. Продукт/бренд переопределяет своими строками; скриншотные тесты детерминированы (строки фиксированы).
*Отклонено*: жёсткие ru-строки без параметров (не локалізуемо); только параметры без дефолтов (каждый вызов обязан, демо шумное). Анимация смены текста заголовка — по-прежнему Open Question (cross-fade по `pageOffsetFraction` или резкая смена; сейчас резкая).

## Risks / Trade-offs

- **[Риск] Свой календарный расчёт (Decision 2) — источник subtle-багов** (високосные, конец года при переходе `monthAt(page)`, смещение первого дня при разном `weekStartDay`). → Смягчение: M0 = чистые юнит-тесты до всякого UI, границы выделены в `CalendarMonth.of`.
- **[Риск] Селекция выше пейджера (Decision 6) + range, уходящий в соседний месяц** — не до конца определённое поведение (per-ячеечная отрисовка «хвоста» на чужом месяце, листание в момент выделения). → Смягчение: в v1 только одиночная селекция; range и его edge-кейсы — 2-я очередь, API оставлен аддитивным.
- **[Риск] `@ApiInfo`/`@ApiStateSet` в api-info/themebuilder кодогенерации** — эффект новых enum-состояний на генератор предсказан не полностью (прецедент был в CheckBox). → Смягчение: после реализации прогнать генератор и сверить вывод (шаг в tasks.md).
- **[Риск] `HorizontalPager` в `commonMain` для всех целей (js/wasmJs/iOS)** — листание должно работать одинаково;Carousel уже валидировал Pager в general-коде. → Смягчение: переиспользовать проверенный подход; при проблемах — изолировать в `PeriodPager`.
- **[Trade-off] В ядре календарь будет на fallback-цветах**, пока владелец токенов не настроит `theme-converter` для брендов. → Осознанно: генерируемые per-brand стили вне скоупа (как в CheckBox).
- **[Trade-off] Фикс. 6 рядов** тратит место на месяцах в 4 ряда. → Осознанно принято ради стабильной высоты (Decision 4).
- **[Риск] Дампы публичного API (`api/{jvm,android}/uikit-compose.api`) уже в HEAD не соответствуют коду модуля** (обнаружено 2026-11-19 на группе 1): `apiDump` добавляет ~470 строк чужих изменений (`AvatarGroupDimensionValues`, `AvatarColorsBuilder.textColor`, удаляются перегрузки `Avatar(...)`, `File(...)`, `AvatarColorsBuilder.backgroundColor(StatefulValue)`) — значит `apiCheck` красный не из-за нас. → Смягчение: мы **не** коммитим переснятый дамп (он узаконил бы чужие, возможно неприкрыто-ломающие, изменения). Нужное решение принимает владелец модуля: либо отдельно привести дампы в соответствие, либо в нашем change дописать в них только типы календаря вручную. Задача 1.8 помечена BLOCKED.
- **[Trade-off] Range в API с самого начала (`DaySelection`), хотя v1 = Single.** → Осознанно: иначе переход на range стал бы breaking-change в публичном API + дампах.

## Open Questions

- **Начало недели: параметр vs токен темы** (`CalendarMonth.of` параметр сейчас; нужен ли бренд-токен).
- **Точки на out-ofmonth ячейках — позиция принята, финальное слово за дизайном**: показывать (событие привязано к дате; скрытие врёт на чужих страницах; паритет с iOS/Google), но приглушённо — через токен стиля вроде `outOfPeriodIndicatorAlpha`. На вебе не показываются — предположительно ограничение их реализации (ключ по ячейке, а не по дате), не осознанный дизайн. Смена поведения при вето дизайнера — правка рендера, не API.
- **Поведение range, уходящего в соседний месяц**, и листание в момент выделения range — подтвердить на web/макетах (гипотеза: «перелистнет»).
- **Ведение серых дней на границе диапазона** (`minDate/maxDate`): клик некуда вести — игнорировать или скрывать. (Прямо сейчас min/max в v1 нет — вопрос на будущее.)
- ~~**`GridCellsLayout` vs `Column/Rows`**~~ — закрыто: свой `MeasurePolicy` (Decision 10).
- **Анимация смены текста заголовка** при свайпе: резкая смена (проще) vs cross-fade по `pageOffsetFraction` — на этапе M2.
- **Дерево drill-down** между режимами (месяц→дни, год→?→месяц/четверть) — влияет на будущий `DatePicker`, не на этот change.
