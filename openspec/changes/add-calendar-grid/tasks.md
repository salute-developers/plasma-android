Реализация поэтапная; каждая группа — самодостаточный вливаемый шаг. Порядок: модель → внутренняя сетка/ячейка → `CalendarGrid` → `Calendar` → обвязка. Группа 8 — вторая очередь (отложённые состояния), выполнять после того, как 1–6 влиты и приняты.

## 1. Модель даты (`sdds-core:uikit-compose`, commonMain)

- [x] 1.1 Реализовать публичные типы `DayDate(year, month, dayOfMonth)`, `CalendarDay = DayDate + isOutOfMonth` и `CalendarMonth(year, month, weekStartDay)` с фабрикой `CalendarMonth.of(...)`, выдающей ровно 42 ячейки (6×7) с добором соседними месяцами (design.md, Decision 2/4/5/11)
- [x] 1.2 Реализовать календарную арифметику на чистом Kotlin (смещение первого дня, длина месяца, переход через границы года, `plusMonths`/`ordinal` для будущего пейджера); **`PlatformClock` НЕ используем** — «сегодня» будет приходить параметром от вызывающего кода (design.md, Decision 2)
- [x] 1.3 `weekStartDay` — параметр с дефолтом `MONDAY` (тип — новый публичный enum `DayOfWeek`; Open Question «параметр vs токен» не блокирует: начать с параметра)
- [x] 1.4 KDoc на публичные типы и фабрику (русский, по стилю модуля)
- [x] 1.5 Юнит-тесты модели: високосный февраль, месяцы в 4/5/6 рядов, границы года (дек→янв), корректность `isOutOfMonth`-добора, сдвиг при разных `weekStartDay`, валидация дат (24 теста)
- [x] 1.6 Прогнать `./gradlew :sdds-core:uikit-compose:test`
- [x] 1.7 Прогнать `./gradlew :sdds-core:uikit-compose:detekt` и `./gradlew :sdds-core:uikit-compose:spotlessApply`
- [ ] 1.8 **BLOCKED (вне нашего change):** дамп переснимается целиком по модулю и вместе с нашими типами узаконивает чужие незапечатлённые правки (478 добавленных и **7 удалённых** строк в каждом из `api/jvm|android/uikit-compose.api`: убраны перегрузки `Avatar(...)`, `avatar(...)`, `File(...)`, `AvatarColorsBuilder.backgroundColor(StatefulValue)`). `apiCheck` красный уже в HEAD. **Решение (2026-11-19): дампы не трогаем**, владельцу модуля отправлен отчёт; пересъёмка — после того, как команда приведёт дампы в соответствие (либо на группе 3 отдельным коммитом)

## 2. Внутренняя примитивная сетка (`sdds-core:uikit-compose`, `internal/grid/`)

- [x] 2.1 Создать пакет `com.sdds.compose.uikit.internal.grid`: `GridItemRole : ValueState` (None/Single/RangeStart/RangeMiddle/RangeEnd/RangeSingle), `GridItemExtraState : ValueState` (OutOfPeriod/Current) и `GridItemVisualState(role, isOutOfPeriod, isCurrent)`
- [x] 2.2 Реализовать `BaseGridCell` (design.md, Decision 9): `StatefulValue<Brush>`/`StatefulValue<Shape>` + `MotionContext`, выбранность через `Modifier.selection`, фон через `graphics.backgroundBrush`, индикация через `graphics.LocalIndication`; контент и ВСЕ визуальные значения — параметрами, своего Style нет
- [x] 2.3 Реализовать `GridCellsLayout(cols, rows, gap)` — геометрия равных ячеек (`Modifier.layout{}` либо `Column/Rows + weight + aspectRatio` — финальный выбор по факту вёрстки, Open Question)
- [x] 2.4 Юнит/layout-тесты внутреннего слоя (хотя бы переиспользование одной ячейкой двух разных «сеток» с разными параметрами)
- [x] 2.5 Прогнать `./gradlew :sdds-core:uikit-compose:test :sdds-core:uikit-compose:detekt`

## 3. Публичный `CalendarGrid` (`sdds-core:uikit-compose`)

- [x] 3.1 `CalendarGridStyle.kt`: `LocalCalendarGridStyle` + `@Immutable interface CalendarGridStyle : Style` + `@ApiInfo`-билдер + `CalendarGridColors`/`CalendarGridDimensions`; значения v1: `dayBackground`/`dayShape`/`dayTextColor` (все `StatefulValue`) + `disabledAlpha`, размеры `cellHeight`/`horizontalGap=0`/`verticalGap=0`; fallback-плейсхолдеры в дефолтах (per-brand токены — НЕ трогаем, они в `theme-converter`). Состояния v1: `InteractiveState.Selected` + `GridItemExtraState.{Current, OutOfPeriod}`; наборы диапазона (`GridItemRole.*`) в стиль добавим во 2-й очереди парно с `Selected` (design.md, Decision 9/12). Тест `CalendarGridColorsTest` фиксирует приоритет Selected над Current/OutOfPeriod
- [x] 3.2 `CalendarGrid.kt`: публичный API `(month, selection: DaySelection?, onDayClick: (CalendarDay) -> Unit, modifier, today: DayDate?, eventsByDay: Map<DayDate, List<Brush>> = emptyMap(), style)` — «глупый» рендер через `internal/grid/`, своего состояния нет. `today` и `eventsByDay` — параметры снаружи (часы не читаем, events-параметр заводим заранее ради аддитивности; точки — группа 8)
- [x] 3.3 `DaySelection` — суммарный `sealed interface` с `Single(date: DayDate)` (Range — на 2-ю очередь); ключ селекции — `DayDate` (design.md, Decision 11)
- [x] 3.4 Минимальные visuals v1: номер дня, selected-подсветка, приглушённый out-of-month, today; hover/focus-обводка/точки/roles-скругления — НЕ здесь (группа 8)
- [x] 3.5 KDoc на компонент и стиль (русский)
- [ ] 3.6 Обновить API-дампы — **BLOCKED тем же, что 1.8** (пересъёмка дампа узаконивает чужие правки; ждём, пока команда приведёт `api/*.api` в соответствие)
- [ ] 3.7 Временная демо-проверка в сэндбоксе — перенесена в группу 5 (нужен реестр компонентов `sandbox-core`, задачи 5.1–5.3)
- [x] 3.8 Прогнано `test` (24 модели + 17 сетки + 5 стиля = 46 зелёные) + `detekt` + `spotlessApply` — BUILD SUCCESSFUL

## 4. Составной `Calendar` (`sdds-core:uikit-compose`)

- [x] 4.1 `CalendarState` + `rememberCalendarState(initialMonth, monthRange, initialSelection)`: обёртка над `PagerState` (pageCount = месяцы диапазона, без range — годы 1..9999) + `selection: DayDate?` + производный `currentMonth` (design.md, Decision 8); `CalendarMonth` дополнен `Comparable` (по period) и `fromOrdinal`
- [x] 4.2 Внутренний `PeriodPager` в `internal/grid/`: статичный header-слот + `HorizontalPager`; переиспользуется будущими режимами
- [x] 4.3 `CalendarStyle.kt` по шаблону (`LocalCalendarStyle` + `@ApiInfo`): `gridStyle` (вложенный `CalendarGridStyle`), `titleTextStyle`, `weekDaysTextStyle`, `CalendarDimensions` (отступы); fallback-плейсхолдеры
- [x] 4.4 `Calendar.kt`: заголовок (текст = производная от страницы) + строка дней недели (через тот же `GridCellsLayout`, колонки ровно над числами) + страницы-`CalendarGrid`; клик: `resolveDayClick` (чистая функция) → select + `animateScrollToPage(±1)`
- [x] 4.5 Ограничение `monthRange: ClosedRange<CalendarMonth>?`: листание за границы невозможно; клик по out-of-month за границей — no-op (`resolveDayClick` возвращает пустое действие)
- [x] 4.6 KDoc на `Calendar`/`CalendarState` (русский, с примером); названия месяцев/дней — параметры `monthTitle`/`weekDayLabel` с ru-плейсхолдерами (design.md, Decision 13)
- [x] 4.7 Юнит-тесты чистой логики: `CalendarClickLogicTest` (6) — свой/чужой/за-границей/через год/weekStart; `CalendarMonthTest` +2 (fromOrdinal, ranges)
- [ ] 4.8 API-дампы — **BLOCKED тем же, что 1.8/3.6**
- [x] Прогнано `test` (всего 54 зелёные) + `detekt` + `spotlessApply` — BUILD SUCCESSFUL

## 5. Сэндбокс и документация (`integration-core`)

- [ ] 5.1 `integration-core/sandbox-core/Component.kt`: `ComponentKey.CalendarGrid`/`ComponentKey.Calendar`, `CoreComponentName.CALENDAR_GRID`/`CALENDAR`, группа компонентов
- [ ] 5.2 `integration-core/uikit-compose-fixtures`: `CalendarStory` (полный календарь с интерактивной селекцией) и `CalendarGridStory` (изолированная сетка) — `@StoryUiState` + transformer подхватит KSP
- [ ] 5.3 `integration-core/uikit-compose-fixtures` (androidMain): `CalendarSamples`/`CalendarGridSamples` с `@DocSample(needScreenshot = true)` + `composableCodeSnippet`
- [ ] 5.4 Собрать `./gradlew :integration-core:uikit-compose-fixtures:assemble` и визуально проверить сэндбокс (включая сценарии: клик по серому дню, граница monthRange)

## 6. Тест-кейсы (`integration-core/uikit-compose-testcases`)

- [ ] 6.1 `CalendarGridTestCase.kt` / `CalendarTestCase.kt` по образцу `CarouselTestCase.kt` (параметризация style/color/shape/textStyle, KDoc с id задачи)
- [ ] 6.2 Скриншотные раннеры в пилотном brand-модуле (например `tokens/sdds.serv.compose` по образцу `ComposeCarouselScreenshotTest.kt`) — остальные токены позже, по мере генерации per-brand стилей
- [ ] 6.3 Прогнать скриншотные тесты пилотного модуля

## 7. Кодогенерация (api-info / Theme Builder)

- [ ] 7.1 Прогнать генератор api-info/themebuilder для новых компонентов, сверить сгенерированный вывод (resources из KSP), убедиться что `@ApiInfo`/`@ApiStateSet` не сломали пайплайн
- [ ] 7.2 НЕ трогать `tokens/*/styles/*` (AUTO-GENERATED) — пер-бренд токены календаря настраивает владелец через `theme-converter` отдельно

## 8. Вторая очередь: состояния и range (после принятия 1–6)

- [ ] 8.1 Hover-состояние ячейки (InteractiveColor уже покрывает; проверить на desktop/js целях)
- [ ] 8.2 Focus-обводка (паттерн остальных компонентов модуля)
- [ ] 8.3 Точки-индикаторы событий: N событий → N точек, лимит 3 (clamp) — уточнено у дизайнера; решить остаток (цвет=тип? канал передачи событий, см. design.md Decision 11), реализовать нижний слот ячейки + цвета в стиле
- [ ] 8.4 Range-селекция: `DaySelection.Range`, пер-ячеечные роли (Start/Middle/End corner-shape), поведение хвоста range на чужом месяце + листание (Open Question)
- [ ] 8.5 Обновить дампы/тест-кейсы/доки под новые состояния

## 9. Финальная валидация

- [ ] 9.1 `./gradlew :sdds-core:uikit-compose:apiCheck`
- [ ] 9.2 `./gradlew detektAll` и `./gradlew spotlessApplyAll` (из корня)
- [ ] 9.3 `./gradlew testAll` перед мёржем (долгий прогон; в CI обязателен)
