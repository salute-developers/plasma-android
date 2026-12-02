## Why

В дизайн-системе SDDS (Compose-стек, `sdds-core/uikit-compose`) нет ни одного компонента выбора даты/времени — во всём репозитории отсутствуют `Calendar`/`CalendarGrid`/`DatePicker` (есть только иконки `SddsIcons.Calendar*` и колесо `Wheel`). Продукту нужен календарь: по макетам и реализации web-команды (React) это составной компонент «статичный заголовок месяца + листание месяцев», где одна страница — это сетка дней одного месяца.

Компонент должен быть темо-агностичным (как всё в `uikit-compose`, без `LocalXxxTheme`), multiplatform-совместимым (общий код `commonMain`: JVM/Android/iOS/macOS/js/wasmJs — `java.time` недоступен) и раскладываться на внутренний примитив сетки, переиспользуемый в будущих `MonthGrid`/`QuarterGrid`/`YearGrid` и, возможно, `DatePicker`.

## What Changes

- Вводится **`CalendarGrid`** — «глупый» презентационный компонент одного месяца: сетка `7 × 6` (всегда 6 рядов, фиксированная высота страницы), принимает готовую модель месяца и текущую селекцию, наружу отдаёт только событие `onDayClick(day)`. Никакой внутренней логики выбора/листания.
- Вводится **`Calendar`** — составной компонент: статичный заголовок (текст = производная от состояния листания) + строка дней недели + `HorizontalPager`, где одна страница = один месяц (`CalendarGrid`). Селекция и состояние листания подняты в `CalendarState`.
- Ключевое поведение: **клик по дню соседнего месяца** (серая ячейка out-of-month) = **перелистнуть на нужный месяц и выбрать этот день**. Отсюда — селекция живёт выше пейджера и «переезжает» вместе с пользователем.
- Вводится **внутренний слой** `internal/grid/` (не публичный, без своего Style): геометрия `GridCellsLayout`, роли диапазона `GridItemRole`, флаги ячейки `GridItemVisualState`, переиспользуемая ячейка `BaseGridCell`, оболочка листания `PeriodPager`.
- Вводится **публичная модель даты** (`CalendarDay`, `CalendarMonth`) без новых зависимостей (компактная, своя, поверх уже имеющегося `expect/actual` `PlatformClock`) — вместо тяги `kotlinx-datetime` в публичный API `uikit-compose`.
- Стилевой слой: `CalendarGridStyle`/`CalendarStyle` по стандартному шаблону (`LocalXxxStyle` + `@Immutable interface : Style` + `@ApiInfo`-билдер), чтобы Theme Builder генерировал per-brand стили в `tokens/*`.
- Скоуп этого изменения — **только Compose, ядро `sdds-core/uikit-compose`** + фикстуры/тест-кейсы/сэндбокс. View-система (`sdds-core/uikit`) **не затрагивается**. Range-селекция, hover/focus/индикаторы-точки и остальные режимы (`MonthGrid`/`QuarterGrid`/`YearGrid`) проектируются в API заранее, но реализуются поэтапно (см. `tasks.md`); генерируемые per-brand стили `tokens/*/styles/*` — вне скоупа (AUTO-GENERATED через `theme-converter`).

## Capabilities

### New Capabilities
- `calendar-grid`: сетка дней одного месяца `CalendarGrid` + внутренняя примитивная сетка `internal/grid/` (`GridCellsLayout`, `BaseGridCell`, роли/флаги ячейки) + публичная модель даты (`CalendarDay`/`CalendarMonth`) + стилевой контракт `CalendarGridStyle`.
- `calendar`: составной `Calendar` — статичный заголовок, строка дней недели, листание месяцев (`HorizontalPager`), поднятое состояние `CalendarState`, поведение клика по дню соседнего месяца.

### Modified Capabilities
*(нет — в `openspec/specs/` нет ранее задокументированной capability для календаря/датапикера; новых требований переносить неоткуда)*

## Impact

- **Публичный API** (`sdds-core/uikit-compose`, `commonMain`): новые файлы `CalendarGrid.kt` + `CalendarGridStyle.kt`, `Calendar.kt` + `CalendarStyle.kt`, модель `CalendarDay`/`CalendarMonth`. Всё — **additive-only**, существующие компоненты не меняются. Требует обновления binary-compatibility дампов `api/jvm/uikit-compose.api` и `api/android/uikit-compose.api` (`metalava`/BCV).
- **Внутренний слой**: новая директория `sdds-core/uikit-compose/src/commonMain/kotlin/com/sdds/compose/uikit/internal/grid/` — не публичный API.
- **Multiplatform-риски**: код в `commonMain`, нельзя Android-only API; вся календарная арифметика — общий Kotlin либо через существующий `PlatformClock` (`expect/actual`). Опасность просачивания `java.time`/`kotlinx-datetime` в публичный тип — устраняется решением своей модели даты.
- **Кодогенерация**: `@ApiInfo` на билдерах стилей + `@ApiStateSet` на enum-состояниях участвуют в api-info/themebuilder-генерации — после реализации прогнать генератор и сверить вывод.
- **Sandbox/demo** (`integration-core/sandbox-core`, `integration-core/uikit-compose-fixtures`): регистрация `CalendarGrid`/`Calendar` в `Component.kt` (`ComponentKey`, `CoreComponentName`, группа), Story + DocSamples.
- **Тест-кейсы** (`integration-core/uikit-compose-testcases`): общие тест-кейсы для скриншотов; раннеры скриншотов в `tokens/*` — на этапе подключения тем.
- **Валидация** (из корня): `./gradlew :sdds-core:uikit-compose:test`, `:sdds-core:uikit-compose:detekt`, `:sdds-core:uikit-compose:spotlessApply`, регенерация api-дампов; `./gradlew testAll`/`detektAll` — перед мёржем.
