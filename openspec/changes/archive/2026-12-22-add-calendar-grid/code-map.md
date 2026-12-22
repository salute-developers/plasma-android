# Карта кода компонента `Calendar`

Назначение: по новичку провести первый вечер в коде календаря — где что лежит и как читать поток управления.
Документ **не** пересказывает решения: «почему сделано так» — в `design.md` (27 решений), «что обязано работать» —
в `specs/calendar/spec.md` и `specs/calendar-grid/spec.md`, «что уже сделано и чем подтверждено» — в `tasks.md`.
Граница публичного API — там же, `design.md`, Decision 26.

Актуально на 2026-12-22 (задачи 10.15–10.27). Номера строк сознательно не ставим — они гниют после первого
же редактирования файла; ищем по имени символа.

## 1. Одна фраза, после которой всё расставляется

**Ровно один источник правды о том, «что сейчас показано» — `PagerState.currentPage`. Всё остальное — функции от него.**

`currentMonth`, заголовок, строка дней недели, ячейки страницы — ничего из этого не хранится. `CalendarState` хранит
только *выбор* (`selection`, он живёт **выше** пейджера), *показанный уровень* (`displayedType`) и предикат
доступности дня (`isDayEnabled` — в `mutableStateOf`: его читает и раскладка, поэтому обычное поле оставило бы
дни приглушёнными после смены предиката, Decision 23). Собственные уровни и режим (`type`, `mode`) неизменяемы — созданы один раз.

Пересоздание (поворот экрана, гибель процесса) переживают только навигационные значения: страницу сохраняет сам
`PagerState`, а показанный уровень и якорь возврата лежат рядом в `rememberSaveable` — индекс страницы без уровня ничего
не значит (Decision 27). Выбор не сохраняется намеренно: это данные вызывающего кода, он возвращает их через
`initialSelection` или `selection`.

## 2. Три слоя и где они лежат

Корень: `sdds-core/uikit-compose/src/commonMain/kotlin/com/sdds/compose/uikit/`

```
СЛОЙ 1. МОДЕЛЬ — чистый Kotlin, ни одного @Composable
   пакет calendar/:  DayDate (+ enum DayOfWeek) · CalendarDay · CalendarMonth · DaySelection
   internal/calendar/CalendarPeriod.kt          — интервал дней периода (internal)

СЛОЙ 2. СОСТОЯНИЕ И ПРАВИЛА — тестируются без UI
   calendar/CalendarState.kt                    — обёртка над PagerState + выбор + уровень
   internal/calendar/CalendarSelectionRules.kt  — resolveDayClick · nextSelection · SelectionChange · roleFor
   internal/calendar/CalendarPeriod.kt          — арифметика страниц и окон годов, roleForPeriod
   internal/calendar/CalendarUtils.kt           — displayChain · rowCount · columnCount · levelSwitchAnchor · фабрики CalendarCellScope · границы дат

СЛОЙ 3. РЕНДЕР
   публично:  Calendar.kt ──┬── CalendarGrid.kt        (дни, 6 × 7)
                             ├── internal/calendar/PeriodGrid.kt   (месяцы / четверти / годы)
                             └── internal/calendar/PeriodPager.kt  → PeriodHeader.kt + HorizontalPager
   internal/grid/:  GridCellsLayout (геометрия рядов и колонок) → BaseGridCell (тело ячейки)
                    GridCellShapes (формы по ролям) · GridItemVisualState (набор состояний)
```

| Файл | Публичный? | За что отвечает |
|---|---|---|
| `calendar/DayDate.kt` | да | идентичность дня + enum `DayOfWeek` (колонка недели живёт здесь же) |
| `calendar/CalendarDay.kt` | да | контент одной ячейки: дата плюс `isOutOfMonth` |
| `calendar/CalendarMonth.kt` | да | готовые **42 ячейки** месяца; конструктор `private`, наружу — `of`/`fromOrdinal` |
| `calendar/DaySelection.kt` | да | `Single` / `PendingRange` / `Range` одним значением |
| `calendar/CalendarState.kt` | да | обёртка над `PagerState`: выбор, уровень, границы, доступность |
| `calendar/CalendarCellScope.kt` | да | область видимости ячейки для `cellContent`/`onCellClick`/`cellContentDescription` + `DefaultCellContent()` |
| `calendar/CalendarEventIndicators.kt` | да | `Modifier.calendarEventIndicators(brushes…)` и публичный лимит точек |
| `Calendar.kt` | да | составной компонент: хедер, строка дней недели, листание, правила выбора |
| `CalendarGrid.kt` | да | «глупый» рендер месяца; здесь же публичные `GridItemRole` и `GridItemExtraState` |
| `CalendarStyle.kt`, `CalendarGridStyle.kt` | да | оформление (см. §8); генерируется per-brand через Theme Builder |
| `internal/calendar/*`, `internal/grid/*` | нет | правила, арифметика, оболочка листания, геометрия, ячейка |

Правило слоёв (Decision 1 и 7): `CalendarGrid` ничего не решает — получил готовый месяц, отдал клик. Если внутри
`CalendarGrid` появился `if` про выбор или про уровень — это ошибка слоя, а не фича.

## 3. Типы модели отвечают на разные вопросы

| Тип | Вопрос | Ключевое свойство |
|---|---|---|
| `DayDate(2026, 11, 19)` | «какой день?» | **ключ** выбора; одинаков на всех страницах, где день виден |
| `CalendarDay(date, isOutOfMonth)` | «как день выглядит в ЭТОЙ сетке?» | `isOutOfMonth` зависит от страницы |
| `CalendarMonth.of(y, m, weekStartDay)` | «что рисовать на странице уровня дней?» | всегда ровно 42 ячейки |
| `CalendarPeriod(start, endInclusive)` | «какой интервал покрывает ячейка уровня выше дней?» | выровнен по границам периода; тип `internal` |
| `DaySelection` | «что выбрано сейчас?» | привязан к `DayDate`, не к ячейке |
| `CalendarCellScope` | «что знает про себя контент ячейки и наблюдатель тапа?» | `date` · `label` · `role` · `isToday` · `isOutOfPeriod` · `type` |

Инварианты, которые нельзя нарушать:

1. `CalendarMonth` — всегда 42 ячейки, отсюда одинаковая высота всех страниц (Decision 4).
2. Выбор ключуется `DayDate`: 26 января живёт и своим днём в январе, и хвостом в декабре — выбрано одинаково везде.
3. `isOutOfMonth ≠ недоступно`: хвост приглушён `disabledAlpha`, но кликабелен и перелистывает страницу; недоступный
   по `isDayEnabled` день — нет (Decision 23). Уровни периодов предикат не видят: там период целиком вне `monthRange`.
4. Правил выбора нет ни в `CalendarGrid`, ни в `PeriodGrid` — они в `CalendarSelectionRules`, и вызывает их `Calendar`.

## 4. Две независимые оси (главный источник путаницы)

### Ось A: `type` против `displayedType`

- `type` — собственный уровень: что компонент **выбирает**. Фиксируется при создании состояния, как `mode`.
- `displayedType` — что **на экране**. Меняется тапом в заголовок (`expandUp()`) и тапом в чужую ячейку (`descendTo()`).

Цепочка фиксирована — `CalendarType.displayChain()` в `internal/calendar/CalendarUtils.kt`:

```
Days      → Days → Months → Years        (четвертей в пути из дней нет)
Months    → Months → Years
Quarters  → Quarters → Years             (четверти только как собственный type)
Years     → Years                        (canExpandUp = false, заголовок не переключатель)
```

Правило на все тапы: **на собственном уровне тап выбирает, на чужом — спускает вниз.** Уровни выше собственного
показывают, в каком периоде лежит выбор (роль — пересечением периода с выбором, `roleForPeriod`), но не выбирают.

### Ось B: роль против состояния ячейки

- `GridItemRole`: `None` / `Single` / `RangeStart` / `RangeMiddle` / `RangeEnd` — позиция относительно выбора. Задаёт
  и цвет, и форму (`GridCellShapes`: старт скруглён снаружи, середина — прямоугольник, концы снаружи; так пояс
  диапазона смыкается). Отдельной роли для однодневного выбора нет — он рисуется как `Single`.
- `GridItemExtraState`: `OutOfPeriod` / `Current` — не про выбор, комбинируется с ролью: сегодняшний день в хвосте
  соседа даёт набор `{Current, OutOfPeriod}`.

Наборы состояний разрешаются по правилу «подходящий = целиком содержится в состояниях ячейки, при равной длине
выигрывает объявленный раньше» (Decision 9/18). Практический смысл для стиля бренда: выбранный день получает роль, и
значения выбора в сгенерированном стиле homeds адресованы именно ролями — `{Single}`, `{RangeStart}`, `{RangeMiddle}`,
`{RangeEnd}` и пары с `{Current}` (`CalendarGridStyles.kt`, `cellBackground`/`cellTextColor`/`cellStrokeColor`), без
`InteractiveState.Selected`. Если когда-нибудь появятся наборы, ключённые `Selected`, спор «роль против `Selected`»
решит не смысл, а порядок объявления: при равной длине выигрывает объявленный раньше.

## 5. Высоту не считает никто (Decision 16)

```
CalendarDimensions.width/height (токены стиля)
  → modifier.width(...).height(...)                       // Calendar.kt, modifier перебивает в обе стороны
    → PeriodPager = Column { PeriodHeader(); HorizontalPager(weight(1f)) }
      // Column измеряет невешенных детей, остаток отдаёт пейджеру жёстко (min == max)
      → GridCellsLayout(columns, rowsHeight = GridRowsHeight.Stretched(рядов уровня))
        // делит остаток на число рядов уровня — в пикселях
```

У `GridRowsHeight` два режима: `ByContent` (собственная высота ячейки) и `Stretched` (равные доли предложенного);
календарь использует `Stretched`, и именно в нём при `ByContent`-высоте делить нечего — сетка вырождается в собственную
высоту контента.

Следствие, записанное в KDoc обоих компонентов: **сетке нужна область с ограниченной высотой**. В `Column` карточки
или в скролле без `Modifier.height(...)` делить нечего, и ряды сожмутся до высоты контента. Собственного токена
высоты ячейки дня нет намеренно.

Ряды и колонки уровня — `CalendarType.rowCount`/`columnCount` в `CalendarUtils.kt`: дни `6 × 7`, месяцы и годы `4 × 3`,
четверти `2 × 2`.

## 6. Арифметика страниц — единственное место, где нужен карандаш

Всё в `internal/calendar/CalendarPeriod.kt`; границы дат — в `internal/calendar/CalendarUtils.kt`.

```
periodPageKey(monthOrdinal, type)      абсолютный номер страницы уровня
    Days     = monthOrdinal            (= year * 12 + month - 1)
    Months   = ordinal / 12            (= год)
    Quarters = ordinal / 12            (= год)
    Years    = (год - FIRST_SUPPORTED_YEAR) / YEARS_IN_WINDOW   (окно из 12 лет)

periodPageCount / periodPageStart / periodPageKey(...) - base  → индексы pager'а с нуля
```

Пример `monthRange = 2026-01 .. 2027-03` (`firstOrdinal = 24312`, `lastOrdinal = 24326`):

| Уровень | ключ страницы | pageCount | страница 0 | заголовок |
|---|---|---|---|---|
| `Days` | = ординаль месяца | 15 | январь 2026 | «Январь 2026» |
| `Months` | = год | 2 | 2026 | «2026» |
| `Years` | = номер окна | 1 | окно 2017—2028 | «2017—2028» |

Три вещи, которые иначе выглядят багами:

- **Окна годов выровнены от года 1** и не зависят от `monthRange`: у узкого диапазона окно покажет все 12 лет, а
  недопустимые погаснут, потому что `intersects(allowedDays)` не выполняется (Decision 19).
- **Индексы страниц разных уровней несопоставимы** (15 против 2 против 1), поэтому смена уровня пересчитывает
  страницу **по дате-якорю**, а прокрутка идёт без анимации (Decision 17). Без якоря экран уехал бы в 1 год.
  Якорь подъёма — первая дата покинутой страницы, **но сохранённая** в `CalendarState.returnAnchor`: страница окна
  годов несёт только интервал из 12 лет и исходный месяц не помнит, поэтому без памяти возврат с окна годов
  открывал январь 2017-го вместо ноября 2026-го, с которого поднимались. Пригодность сохранённой даты проверяет
  чистая `levelSwitchAnchor` тем же ключом страницы: свайпнул в другую — якорь сбросился сам.
- **`coerceIn` везде не для красоты:** после смены уровня `pagerState.currentPage` держит старый индекс до следующего
  измерения, поэтому текущий ключ приводится к `pageCount` уровня.

Границы листания по умолчанию — `FIRST_BUILDABLE_MONTH_ORDINAL` … `LAST_BUILDABLE_MONTH_ORDINAL` (февраль 1 года …
ноябрь 9999): `CalendarMonth.of` добивает ряды соседями, а `DayDate` отвергает год 0 и 10000. Явный `monthRange`
приводится к этим же границам.

Фиксируются они **при создании** — одной запомненной парой ординалей, из которой считают и `pageCount` пейджера,
и всё в состоянии (`initialPage`, `allowedDays`, конструктор). Иначе аргумент был бы живым наполовину:
`rememberPagerState` каждый прогон берёт новую лямбду, а `remember(pagerState)` состояние — нет, и пейджер
разрешал бы страницы, которых состояние не знает (Decision 19). Сменить диапазон можно только пересозданием
состояния — `key(monthRange)`, как с `mode` и `type`.

**Индекс страницы сам по себе ничего не значит** — уровни считают страницы по-разному, поэтому восстановление
пересозданного состояния читает его против сохранённого уровня (`DisplayedTypeSaver`, хранит имя, а не позицию), а не против
собственного `type`: страница 1 уровня месяцев — это год, а уровня дней — второй месяц диапазона (Decision 27). Если
сохранённый уровень вне цепочки этого состояния (собственный `type` между сессиями другой), `init` состояния заменяет его
собственным; страницу при этом не перелистываем — перелистывание при создании сбрасывает показанное шире, чем лечит. Отсюда же следствие фиксации границ: согласованы индекс с уровнем ровно тогда, когда
на первой после восстановления композиции передан тот же `monthRange`.

## 7. Путь тапа

### Тап по дню соседнего месяца («хвосту»)

Правила живые, вызов — из `Calendar.kt` в `onDayClick` сетки:

```
ячейка (clickable enabled = isDayEnabled(day)):
    onCellClick?.invoke(scope)        // наблюдатель: ровно один раз, ДО правил (Decision 25)
    onDayClick(day)                   // ниже — то, что делает компонент
  → resolveDayClick(day, mode, current, pageBase, pageCount, isDayEnabled)
       шаг 1: !isDayEnabled(day) ⇒ Keep + pageToScroll = null   // недоступен целый тап, ни выбора, ни листания
       шаг 2: change = nextSelection(...)                       // SelectionChange.Keep | Clear | To(new)
       шаг 3: свой месяц ⇒ только change; чужой ⇒ targetPage = monthOrdinalOf(day) - pageBase,
              и если 0 ≤ targetPage < pageCount — change + страница, иначе Keep + null
              (ординаль считается арифметически: CalendarMonth.of на «хвосте» за краем падал бы)
  → state.selection = change.resultingSelection(state.selection)   // выбор ЖИВЕТ ВЫШЕ пейджера
  → action.pageToScroll?.let { animateScrollToPage(it) }
```

Три следствия, которые чаще всего путают:

1. Листание — отклик на сам тап по чужому дню и от исхода выбора не зависит: листает и когда выбирает, и когда снимает,
   и когда выбора нет вовсе (Decision 24).
2. В `CalendarSelectionMode.None` тап выбор не меняет никогда — но листать продолжает.
3. В `onCellClick` поле `role` показывает выбор таким, каким он был **до** тапа: наблюдатель отрабатывает раньше
   правил и права вето не имеет (Decision 25).

### Тап по заголовку («Ноябрь 2026»)

```
state.expandUp():
    anchor = levelSwitchAnchor(displayedType, currentPageKey, returnAnchor)   // память, если дата ещё на странице
    returnAnchor = anchor                                                     // годится и для возврата сверху
  → switchTo(следующий уровень цепочки, anchor = anchor)   // дефолта якоря у switchTo нет — точность терялась в нём
  → displayedType меняется: лямбда rememberPagerState { periodPageCount(…) } сама перестраивает pageCount,
    объект состояния цел
  → прокрутка к pageFor(anchor, целевой уровень) без анимации
  → Calendar перечитывает displayedType: исчезает строка недель, вместо CalendarGrid — PeriodGrid
```

Наверху (`Years`) тот же жест циклически возвращает на собственный `type`.

## 8. Содержимое ячейки, индикаторы, подписи

- Контент задаёт вызывающий код лямбдой `cellContent: @Composable (CalendarCellScope) -> Unit`; типовой вид рисует
  `DefaultCellContent()` — публичный именно затем, чтобы контент **добавляли** к типовому, а не переписывали его
  (Decision 20).
- Хром ячейки (фон, обводка, форма по роли, indication, кольцо текущего, приглушение чужого периода, семантика
  выбранности, унаследованные `textStyle` и цвет текста) остаётся за компонентом и в слот не отдаётся.
- Точки-индикаторы — `Modifier.calendarEventIndicators(brushes…)`: данных о событиях в API **нет**, продукт передаёт
  кисти сам; лимит по умолчанию — публичная `DEFAULT_CALENDAR_INDICATOR_LIMIT = 3`, и это решение дизайна.
- Ряд имеет жёсткую высоту, поэтому контент обязан в неё помещаться; за границу колонки вылезать можно (не обрезается).
- Локализации в ядре нет: `monthTitle` / `weekDayLabel` / `monthLabel` / `quarterLabel` / `yearLabel`, описание для
  доступности — один канал `cellContentDescription` на все уровни (Decision 13, 18).

## 9. Стили

- `CalendarStyle` — хедер и компонент: `headerTextStyle`, `weekDaysTextStyle`, `periodSelectorIcon`,
  `prevPeriodIcon`/`nextPeriodIcon`, `periodSelectorAlign`, `periodButtonStyle`, `dimensions` (`width`/`height`/
  `headerBottomGap` и т. д., см. KDoc `CalendarDimensions`), `colors`, вложенный `gridStyle`.
- `CalendarGridStyle` — только ячейка, общая для дней и периодов: `cellExternalShape`/`cellInternalShape`,
  `cellTextStyle`, `colors.cellBackground`/`cellTextColor`/`cellStrokeColor`, `dimensions` (гапы, формы точек),
  `disabledAlpha`. Гапы по макету равны нулю: ненулевые расходятся поясом диапазона.
- Значения адресуются наборами состояний (§4B). Токена размера ячейки нет: геометрия производна от размеров календаря
  (Decision 16, 22).
- `tokens/*/styles/{calendar,calendargrid}/*` — `AUTO-GENERATED`, руками не правится; настраивается токенами бренда
  через `theme-converter`.

## 10. Тесты как спецификация

`sdds-core/uikit-compose/src/androidUnitTest/kotlin/com/sdds/compose/uikit/`:

- `DayDateTest` — арифметика дат, границы годов, `DayOfWeek`;
- `CalendarMonthTest` — 42 ячейки, хвосты, `weekStartDay`;
- `CalendarPeriodTest` — периоды, ключи страниц, окна годов, роли периодов;
- `CalendarClickLogicTest` — переходы выбора и листание (самый плотный, покрывает Decision 14/21/23/24);
- `CalendarStateBoundsTest` — границы листания и приведение `monthRange`;
- `CalendarLevelAnchorTest` — дата-якорь при смене уровня: память возврата и её сброс после свайпа (Decision 17);
- `CalendarGridRolesTest`, `CalendarGridColorsTest`, `internal/grid/GridItemRoleStatefulValueTest`,
  `internal/grid/GridItemVisualStateTest` — роли и разрешение цветов по наборам состояний;
- `CalendarCellScopeTest`, `CalendarEventIndicatorsTest`, `GridCellShapesTest`, `internal/grid/GridCellsLayoutTest` —
  область видимости, точки, формы, геометрия.

Ловушка, на которую уже ловились: `CalendarPeriod.containsDisabledDay(isDayEnabled)` принимает предикат
**доступности** дня, а не вопроса «этот день недоступен?». Тест с `assertFalse(period.containsDisabledDay { false })`
утверждает «все дни недоступны ⇒ недоступных нет» и падает закономерно.

Живой вызов компонента — `integration-core/uikit-compose-fixtures/.../stories/calendar/CalendarStory.kt` (там же
демонстрация `onCellClick`: тап по дню в режиме `None` открывает шторку событий этого дня).

## 11. Симптом → куда смотреть

| Симптом | Причина |
|---|---|
| сетка схлопнулась в линию | нет ограниченной высоты у контейнера (§5) |
| падение `IllegalStateException: measure() may not be called multiple times on the same Measurable` | сетке предложили неограниченную ширину: натуральная ширина ячейки запрашивается `maxIntrinsicWidth`, а не пробным измерением, потому что второй `measure()` на том же `Measurable` в одном проходе запрещён (§2, задача 10.26) |
| выбранный день пропал после свайпа | его ищут внутри страницы; выбор должен жить в `state.selection` |
| цвет середины диапазона не применился | набор объявлен без `Selected` (Decision 9) |
| числа не совпадают с подписями колонок | сломан инвариант 42 ячеек или `columnFrom(weekStartDay)` |
| после подъёма на уровень экран уехал в 1 год | потерян якорь даты в пересчёте страницы (§6) |
| возврат с окна годов открыл январь 2017-го вместо ноября 2026-го | не сработала память якоря: `returnAnchor` + `levelSwitchAnchor` (§6, Decision 17) |
| тап по месяцу или году не выбирает | это чужой уровень: он спускает вниз (Decision 16) |
| смена `mode` или `type` «не работает» | они зафиксированы в состоянии → пересоздание через `key(...)` |
| после смены `monthRange` листание разошлось с состоянием (повтор месяца на новой странице, тап не листает) | границы фиксируются при создании (§6) → состояние пересоздают через `key(monthRange)`; если эффект виден без пересоздания — пара ординалей снова посчитана дважды |
| после поворота экрана показался период, которого пользователь не открывал | индекс страницы сохранён пейджером, а показанный уровень — нет, и индекс прочитался против другого уровня (§1, §6, Decision 27) |
| в песочнице после поворота не восстанавливается НИЧЕГО (всегда начальная страница и собственный тип), а при обратном повороте прежнее возвращается | поворот пересёк брейкпоинт 840 dp и каркас перестроил то же экранное дерево по-другому (`MobileScaffold` ↔ `LargeScaffold`), ключи `rememberSaveable` разошлись; это каркас `integration-core/sandbox-compose`, а не календарь (задача 10.24) — проверять восстановление надо пересозданием без смены ориентации |
| возврат с окна годов после восстановления открыл начало окна | память якоря не попала в снимок восстановления: `returnAnchor` лежит в `returnAnchorHolder`, тоже `rememberSaveable` (§6, Decision 27) |
| возврат с уровня показал чужой месяц (или снова открыл начало окна годов) | якорь в снимке — число `ГГГГММДД`, и месяц обязан выделяться остатком от веса года: `% 12` от `ГГГГММ` зависит от года и сдвигает месяц, а в декабре года кратного 3 даёт 0 → код считается испорченным и память теряется; перечитывается при каждом `expandUp()`, поэтому ошибка растёт за подъём (§6, задача 10.27) |
| после восстановления пропал выбор | это контракт, а не баг: выбор хранит вызывающий код и возвращает его через `initialSelection` либо `selection` (§1, Decision 27) |
| недоступный день всё-таки реагирует | `isDayEnabled` передан не в состояние, а только в сетку (или наоборот) |
| заменили предикат, а дни как были приглушены | предикат перестал быть наблюдаемым: он лежит в `isDayEnabledHolder` и читается через геттер (§1, Decision 23) |
| `onCellClick` показывает старый выбор | это контракт, а не баг: наблюдатель вызывается до правил (§7) |
| события дня открылись шторкой, но в скриншоте её нет | шторка живёт в отдельном окне диалога — в карточке и на эталонах её не видно |
