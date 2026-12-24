package com.sdds.compose.uikit

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.sdds.compose.uikit.calendar.CalendarCellScope
import com.sdds.compose.uikit.calendar.CalendarMonth
import com.sdds.compose.uikit.calendar.CalendarState
import com.sdds.compose.uikit.calendar.DayDate
import com.sdds.compose.uikit.calendar.DayOfWeek
import com.sdds.compose.uikit.calendar.DefaultCellContent
import com.sdds.compose.uikit.interactions.getValueAsState
import com.sdds.compose.uikit.internal.calendar.CalendarPeriod
import com.sdds.compose.uikit.internal.calendar.PeriodGrid
import com.sdds.compose.uikit.internal.calendar.PeriodHeader
import com.sdds.compose.uikit.internal.calendar.PeriodPager
import com.sdds.compose.uikit.internal.calendar.columnCount
import com.sdds.compose.uikit.internal.calendar.nextSelection
import com.sdds.compose.uikit.internal.calendar.resolveDayClick
import com.sdds.compose.uikit.internal.calendar.resultingSelection
import com.sdds.compose.uikit.internal.calendar.rowCount
import com.sdds.compose.uikit.internal.grid.GridCellsLayout
import com.sdds.compose.uikit.motion.Motion
import com.sdds.compose.uikit.motion.components.calendar.CalendarMotionStyle
import com.sdds.compose.uikit.motion.components.calendar.LocalCalendarCellMotionStyle
import com.sdds.compose.uikit.motion.components.calendar.rememberCalendarMotion
import com.sdds.compose.uikit.motion.getBrushAsState
import com.sdds.compose.uikit.motion.getTextStyleAsState
import com.sdds.compose.uikit.motion.tryProvide
import kotlinx.coroutines.launch

/**
 * Составной календарь с листанием периодов: заголовок страницы, строка названий дней недели
 * и сетка периодов.
 *
 * Состояние (текущая страница и выбор) живёт в [com.sdds.compose.uikit.calendar.CalendarState],
 * который создаётся через [com.sdds.compose.uikit.calendar.rememberCalendarState] и переживает реконпозицию:
 *
 * ```kotlin
 * val state = rememberCalendarState(initialMonth = CalendarMonth.of(2026, 11))
 * Calendar(state = state, today = DayDate(2026, 11, 19))
 * ```
 *
 * Уровень периодов задаётся состоянию типом [CalendarType] (design.md, Decision 16): [CalendarType.Days]
 * — страницы-[CalendarGrid] с месяцами, остальные типы рисуют месяцы, четверти или годы сетками
 * того же стиля. Строка дней недели есть только у дней, и выбор возможен только на уровне,
 * заданном типу: страницы выше (шаг с переключателем периодов) показывают, в каком периоде лежит
 * выбор, и тапа не принимают.
 *
 * Желаемые размеры задаёт стиль — [CalendarDimensions.width] и [CalendarDimensions.height]: они
 * попадают в `Modifier.width`/`height` после [modifier]. Это желаемый размер, а не фиксированный:
 * точный запрос вызывающего кода (`width(280.dp)`, `height(160.dp)`, `size(…)`) перебивает стиль
 * в любую сторону, потому что `width`/`height` подчиняются входящим ограничениям.
 * `requiredWidth`/`requiredHeight` этих ограничений не видят и упираются в значения стиля.
 * Нижней границы нет (design.md, Decision 22): при высоте ниже стилевой остаток после хедера делится
 * между рядами теми же долями, ряды режутся, а содержимое ячеек обрезается — компактный календарь
 * делается стилем, а не модификатором. Ограниченной высота обязана остаться в любом случае, иначе
 * раскладке нечего делить между рядами (design.md, Decision 16). Остаток после хедера даётся
 * пейджеру, а делит его между рядами сама сетка, поэтому высота ячейки нигде не задана числом.
 *
 * Поведение клика по дню (design.md, Decision 6): клик по дню текущего месяца выбирает его;
 * клик по «серому» дню соседнего месяца **перелистывает к этому месяцу и выбирает день**;
 * если месяц за пределами `monthRange` — клик игнорируется. Выбор привязан к [com.sdds.compose.uikit.calendar.DayDate]
 * и поэтому «переезжает» вместе со свайпом. Перелистывание — отклик на сам тап по чужому дню, а не
 * на смену выбора: оно работает и в [CalendarSelectionMode.None], где тап не меняет выбор, но всё
 * равно ведёт к месяцу тапаемого дня. В одиночном режиме повторный тап по выбранной ячейке снимает
 * выбор — на любом уровне, где тап выбирает (design.md, Decision 21).
 * У сеток периодов листать нечего: весь период страницы виден целиком, а недоступный период
 * за границами `monthRange` просто не кликается.
 * О самом тапе наружу сообщает [onCellClick] — он ничего не решает: ни выбор, ни листание
 * им не отменяются (design.md, Decision 25).
 *
 * Заголовок страницы статичен (не двигается при свайпе): его текст — производная от текущей
 * страницы пейджера. Названия месяцев, четвертей, лет и дней недели приходят строками сверху
 * ([monthTitle]/[monthLabel]/[quarterLabel]/[yearLabel]/[weekDayLabel]) — компонент не содержит
 * локализованных данных; значения по умолчанию — русские плейсхолдеры, продукт их переопределяет.
 *
 * @param state Состояние календаря из [com.sdds.compose.uikit.calendar.rememberCalendarState].
 * @param modifier Модификатор компонента. Свой точный размер (`width`/`height`) перебивает значения
 * стиля в любую сторону; высоту в любом случае нужно оставить ограниченной — без ограниченной высоты
 * сетка не соберётся.
 * @param today Сегодняшняя дата для подсветки [GridItemExtraState.Current] или `null`
 * (часы читает вызывающий код — см. design.md, Decision 2).
 * @param style Стиль календаря; по умолчанию из [LocalCalendarStyle].
 * @param motion Объект анимаций календаря. Его [CalendarMotionStyle.cellMotionStyle], если
 * задан, переопределяет motion-стиль ячеек сетки: он попадает в
 * [LocalCalendarCellMotionStyle] и оттуда
 * читается стилями самой сетки и её ячеек.
 * @param monthTitle Формирование текста заголовка месяца (по умолчанию — «Ноябрь 2026»).
 * @param weekDayLabel Подпись дня недели в шапке (по умолчанию — «Пн»…«Вс»).
 * @param monthLabel Подпись месяца в сетке уровня [CalendarType.Months], аргумент — номер месяца
 * 1..12 (по умолчанию короткая «Ноя»). Короткая, потому что полная не влезает в ячейку.
 * @param quarterLabel Подпись четверти в сетке уровня [CalendarType.Quarters], аргумент — номер
 * четверти 1..4 (по умолчанию римские цифры с латинской `Q`: «QI»…«QIV»). Выбор в пользу
 * короткой подписи, как у месяцев: полная («III кв.») не влезает в ячейку уровня четвертей.
 * @param yearLabel Подпись года: ячейка уровня [CalendarType.Years] и заголовок страниц, у которых
 * страница — год или окно лет (по умолчанию «2026»).
 * @param onCellClick Сообщение о тапе по доступной ячейке — дня ли, периода ли: канал один на все
 * уровни, как [cellContent] и [cellContentDescription]. Вызывается ровно один раз на тап и раньше
 * правил выбора, поэтому роль в полученной области видимости соответствует выбору ДО тапа, а его
 * итог наблюдателю неизвестен. Права вето нет ([Unit]): смена выбора, листание к чужому месяцу и
 * спуск с уровня остаются как их решили правила; недоступный день и недоступный период сообщения
 * не получают. Канал нужен прежде всего там, где выбирать нечего и за `state.selection` следить
 * бессмысленно — в [CalendarSelectionMode.None] (design.md, Decision 25).
 * @param cellContentDescription Описание ячейки для доступности — один канал на все уровни
 * ([com.sdds.compose.uikit.calendar.CalendarCellScope], design.md, Decision 18):
 * вызывается для каждой ячейки показанной сетки;
 * дни приходят со своей датой, месяцы/четверти/годы — с началом периода и признаком
 * недоступности за границами листания. Строка заменяет подпись ячейки при озвучивании, поэтому
 * дату нужно включать в неё самой; `null` или пустая строка оставляют ячейке её подпись.
 * @param cellContent Содержимое ячейки — тот же контент-слот на все уровни: вызывается для каждой ячейки,
 * показанной сетки с её [com.sdds.compose.uikit.calendar.CalendarCellScope] и рисуется внутри области,
 * которую ячейка занимает вместе со своим оформлением (design.md, Decision 20). По умолчанию — подпись ячейки:
 * номер дня, название месяца/четверти либо год окна. Свои данные (например события дня) держатся
 * в замыкании лямбды и читаются по `cell.date`, а точки-индикаторы рисует
 * `Modifier.calendarEventIndicators`; требования к содержимому описаны у `cellContent` сетки
 * [CalendarGrid].
 */
@Composable
fun Calendar(
    state: CalendarState,
    modifier: Modifier = Modifier,
    today: DayDate? = null,
    style: CalendarStyle = LocalCalendarStyle.current,
    motion: Motion<CalendarMotionStyle> = rememberCalendarMotion(),
    monthTitle: (CalendarMonth) -> String = ::defaultMonthTitle,
    weekDayLabel: (DayOfWeek) -> String = ::defaultWeekDayLabel,
    monthLabel: (Int) -> String = ::defaultMonthLabel,
    quarterLabel: (Int) -> String = ::defaultQuarterLabel,
    yearLabel: (Int) -> String = ::defaultYearLabel,
    onCellClick: ((CalendarCellScope) -> Unit)? = null,
    cellContentDescription: (CalendarCellScope) -> String? = { null },
    cellContent: @Composable (CalendarCellScope) -> Unit = { it.DefaultCellContent() },
) {
    val coroutineScope = rememberCoroutineScope()
    val pagerState = state.pagerState
    // Показанный уровень читается здесь: поднявшись или спустившись, календарь перестраивает
    // и сетку, и заголовок, и строку дней недели.
    val displayType = state.displayedType
    val showsDays = displayType == CalendarType.Days
    val componentWidth by style.dimensions.width.getValueAsState(motion.context)
    val componentHeight by style.dimensions.height.getValueAsState(motion.context)

    // Motion-стиль ячеек задаётся стилем календаря: вложенный cellMotionStyle кладётся в
    // Local, откуда его берут rememberCalendarCellMotion() сетки и каждой её ячейки.
    CompositionLocalProvider(LocalCalendarCellMotionStyle tryProvide motion.style.cellMotionStyle) {
        PeriodPager(
            pagerState = pagerState,
            // Значения стиля идут после модификатора вызывающего кода: `width`/`height` подчиняются
            // входящим ограничениям, поэтому его точный размер перебивает стилевой (design.md,
            // Decision 22).
            modifier = modifier
                .width(componentWidth)
                .height(componentHeight),
            header = {
                PeriodHeader(
                    title = periodTitle(state, pagerState.currentPage, monthTitle, yearLabel),
                    style = style,
                    motion = motion,
                    prevPeriodEnabled = pagerState.canScrollBackward,
                    nextPeriodEnabled = pagerState.canScrollForward,
                    onPrevPeriodClick = { coroutineScope.launch { pagerState.scrollToPeriod(-1) } },
                    onNextPeriodClick = { coroutineScope.launch { pagerState.scrollToPeriod(1) } },
                    periodSelectorEnabled = state.canExpandUp,
                    onPeriodSelectorClick = { state.expandUp() },
                )
                if (showsDays) {
                    val headerGap by style.dimensions.headerBottomGap.getValueAsState(motion.context)
                    val weekDaysHeight by style.dimensions.weekDaysHeight.getValueAsState(motion.context)
                    val weekDaysGap by style.dimensions.weekDaysBottomGap.getValueAsState(motion.context)
                    // Зазор подписей берётся из стиля сетки: колонки обязаны совпадать при любом
                    // значении токена, а не только при нулевом (design.md, Decision 10).
                    val cellHorizontalGap by style.gridStyle.dimensions.horizontalGap
                        .getValueAsState(motion.context)
                    Spacer(modifier = Modifier.height(headerGap))
                    // Те же 7 колонок и тот же горизонтальный зазор, что у сетки ниже, —
                    // подписи ровно над колонками дней.
                    GridCellsLayout(
                        columns = CalendarMonth.COLUMN_COUNT,
                        horizontalGap = cellHorizontalGap,
                    ) {
                        val textStyle by style.weekDaysTextStyle.getTextStyleAsState(
                            motion.context,
                            motion.style.weekDaysTextStyle,
                        )
                        val textBrush = style.colors.weekDaysTextColor.getBrushAsState(
                            motion.context,
                            motion.style.weekDaysTextColor,
                        )
                        state.currentMonth.weekDays.forEach { weekDay ->
                            Box(
                                modifier = Modifier.height(weekDaysHeight),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = weekDayLabel(weekDay),
                                    brush = { textBrush.value },
                                    style = textStyle,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(weekDaysGap))
                }
            },
        ) { page ->
            if (showsDays) {
                val month = remember(page, state) { state.monthAt(page) }
                CalendarGrid(
                    month = month,
                    selection = state.selection,
                    onDayClick = { day ->
                        val action = resolveDayClick(
                            day = day,
                            mode = state.mode,
                            current = state.selection,
                            pageBase = state.firstOrdinal,
                            pageCount = state.monthPageCount,
                            isDayEnabled = state.isDayEnabled,
                        )
                        state.selection = action.change.resultingSelection(state.selection)
                        action.pageToScroll?.let { targetPage ->
                            coroutineScope.launch { pagerState.animateScrollToPage(targetPage) }
                        }
                    },
                    today = today,
                    isDayEnabled = state.isDayEnabled,
                    onCellClick = onCellClick,
                    cellContentDescription = cellContentDescription,
                    style = style.gridStyle,
                    cellContent = cellContent,
                )
            } else {
                val selectsOwnLevel = displayType == state.type
                PeriodGrid(
                    periods = state.periodsAt(page),
                    rows = displayType.rowCount,
                    columns = displayType.columnCount,
                    selection = state.selection,
                    allowedDays = state.allowedDays,
                    type = displayType,
                    label = { period ->
                        periodLabelText(displayType, period, monthLabel, quarterLabel, yearLabel)
                    },
                    // Тап выбирает только на собственном уровне; выше он спускает в показанный
                    // период, оставляя выбор в покое (design.md, Decision 17).
                    onPeriodClick = { period ->
                        if (selectsOwnLevel) {
                            val change = nextSelection(period, state.mode, state.selection)
                            state.selection = change.resultingSelection(state.selection)
                        } else {
                            state.descendTo(period)
                        }
                    },
                    onCellClick = onCellClick,
                    cellContentDescription = cellContentDescription,
                    style = style.gridStyle,
                    cellContent = cellContent,
                )
            }
        }
    }
}

/**
 * Расположение содержимого хедера в [Calendar].
 *
 * Определяет, где живут стрелки листания периодов относительно заголовка: вместе в конце
 * или по разные стороны от него.
 */
enum class PeriodSelectorAlign {

    /**
     * Заголовок вместе с иконкой переключения типа периода прижат к началу, обе стрелки
     * листания — к концу хедера.
     */
    Start,

    /**
     * Заголовок по центру на всю доступную ширину, стрелки листания — каждая у своего края
     * хедера.
     */
    Center,
}

/**
 * Тип периодов, которые календарь показывает и выбирает.
 *
 * Тип определяет сетку страницы и то, чем является тап по ячейке: выбор возможен только на
 * собственном уровне типа — [Days] выбирают день, [Months] месяц. Уровни выше собственного
 * (месяцы при [Days], годы при [Months]) существуют только для того, чтобы показать, в каком
 * периоде лежит выбор, и тапа не принимают (design.md, Decision 16).
 *
 * Фиксируется при создании состояния: смена аргумента состояние не пересоздаст, как и
 * [CalendarSelectionMode].
 */
enum class CalendarType {

    /** Дни месяца: страница — месяц, сетка `6 × 7`, выбор — день или диапазон дней. */
    Days,

    /** Месяцы года: страница — год, сетка `4 × 3`, выбор — месяц или диапазон месяцев. */
    Months,

    /** Четверти года: страница — год, сетка `2 × 2`, выбор — четверть или диапазон четвертей. */
    Quarters,

    /**
     * Годы: страница — окно из 12 лет, сетка `4 × 3`, выбор — год или диапазон лет.
     *
     * Окна выровнены по 12-летиям от года 1 (2017—2028, 2029—2040 и т.д.): состав окна не
     * зависит от того, где оборван диапазон листания, поэтому первое и последнее окна могут
     * быть доступны лишь частично (см. `yearWindowOf`).
     */
    Years,
}

/**
 * Режим выбора календаря. Определяет, что делает с выбором тап, а для режимов выбора — ещё и
 * достижимые варианты [com.sdds.compose.uikit.calendar.DaySelection].
 */
enum class CalendarSelectionMode {

    /**
     * Выбор недоступен: тап по дню не меняет [com.sdds.compose.uikit.calendar.DaySelection] —
     * ни нового выбора, ни снятия. За перелистывание режим не отвечает (design.md, Decision 24):
     * тап по доступному дню соседнего месяца внутри `monthRange` листает страницу и здесь, потому
     * что листание — отклик на сам тап по чужому дню, а не на исход выбора. Не листают, как и в
     * режимах с выбором, только день, недоступный по предикату, и день за границами `monthRange`
     * (design.md, Decision 19 и 23).
     *
     * На форму выбора режим не претендует: заданный снаружи выбор ([CalendarState.selection]
     * или `initialSelection`) остаётся и рисуется как обычно — запрещены только переходы по
     * тапу.
     */
    None,

    /**
     * Одна дата: тап переносит выбор, а повторный тап по ячейке, где выбор уже лежит, снимает
     * его (design.md, Decision 21).
     */
    Single,

    /**
     * Диапазон из двух тапов: первый задаёт начало ([com.sdds.compose.uikit.calendar.DaySelection.PendingRange]),
     * второй закрывает диапазон ([com.sdds.compose.uikit.calendar.DaySelection.Range]).
     * Тап раньше начала начинает новый диапазон заново, тап при закрытом диапазоне — тоже.
     */
    Range,
}

/**
 * Заголовок хедера: месяц для дней, год для страниц месяца и четверти, границы окна — для лет.
 *
 * Ветка [CalendarType.Days] — единственная, где месяц вообще нужен: на остальных уровнях его
 * нет, и собирать модель месяца незачем.
 */
private fun periodTitle(
    state: CalendarState,
    page: Int,
    monthTitle: (CalendarMonth) -> String,
    yearLabel: (Int) -> String,
): String = when (state.displayedType) {
    CalendarType.Days -> monthTitle(state.currentMonth)

    // Страница месяца и четверти — один год: заголовок говорит ровно то, что показывает сетка.
    CalendarType.Months,
    CalendarType.Quarters,
    -> yearLabel(state.currentPageKey)

    // Окно годов бывает короче из-за границ поддерживаемых дат: заголовок честнее считать по
    // фактическим ячейкам.
    CalendarType.Years -> state.periodsAt(page).let { cells ->
        "${yearLabel(cells.first().year)}—${yearLabel(cells.last().year)}"
    }
}

/** Подпись ячейки периода: тексты приходят снаружи, локализации в компоненте нет (Decision 13). */
private fun periodLabelText(
    type: CalendarType,
    period: CalendarPeriod,
    monthLabel: (Int) -> String,
    quarterLabel: (Int) -> String,
    yearLabel: (Int) -> String,
): String = when (type) {
    CalendarType.Days -> period.start.dayOfMonth.toString()
    CalendarType.Months -> monthLabel(period.month)
    CalendarType.Quarters -> quarterLabel(period.quarter)
    CalendarType.Years -> yearLabel(period.year)
}

/**
 * Прокрутка листания на [delta] периодов. Границы листания — это сам `pageCount` (он равен
 * числу периодов типа в `monthRange`), поэтому `monthRange` здесь не вспоминается; цель приводим
 * сами, чтобы не зависеть от внутреннего ограничения `animateScrollToPage`.
 */
private suspend fun PagerState.scrollToPeriod(delta: Int) {
    animateScrollToPage((currentPage + delta).coerceIn(0, pageCount - 1))
}

private val RU_MONTH_NAMES = listOf(
    "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
    "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь",
)

// Короткие названия в порядке enum DayOfWeek (понедельник — первый).
private val RU_WEEK_DAY_LABELS = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")

// Те же месяцы короткими: полная подпись не влезает в ячейку сетки месяцев.
private val RU_MONTH_SHORT_NAMES = listOf(
    "Янв", "Фев", "Мар", "Апр", "Май", "Июн",
    "Июл", "Авг", "Сен", "Окт", "Ноя", "Дек",
)

private val QUARTER_LABELS = listOf("QI", "QII", "QIII", "QIV")

private fun defaultMonthTitle(month: CalendarMonth): String =
    "${RU_MONTH_NAMES[month.month - 1]} ${month.year}"

private fun defaultWeekDayLabel(weekDay: DayOfWeek): String =
    RU_WEEK_DAY_LABELS[weekDay.ordinal]

private fun defaultMonthLabel(month: Int): String = RU_MONTH_SHORT_NAMES[month - 1]

private fun defaultQuarterLabel(quarter: Int): String = QUARTER_LABELS[quarter - 1]

private fun defaultYearLabel(year: Int): String = year.toString()
