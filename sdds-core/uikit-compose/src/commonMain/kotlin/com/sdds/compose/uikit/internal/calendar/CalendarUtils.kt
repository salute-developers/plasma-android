package com.sdds.compose.uikit.internal.calendar

import com.sdds.compose.uikit.CalendarType
import com.sdds.compose.uikit.GridItemRole
import com.sdds.compose.uikit.calendar.CalendarCellScope
import com.sdds.compose.uikit.calendar.CalendarDay
import com.sdds.compose.uikit.calendar.CalendarMonth
import com.sdds.compose.uikit.calendar.DayDate
import com.sdds.compose.uikit.calendar.DayOfWeek

/**
 * Уровни, которые может показать календарь с собственным типом [this]: от собственного до окна
 * годов. Выше собственного типа периоды существуют только затем, чтобы показать, где лежит
 * выбор, и поднимаются/спускаются по этой цепочке (design.md, Decision 17).
 *
 * Четверти в путь из дней не входят: они доступны лишь как собственный тип, поэтому из
 * [Quarters] путь один — в окно годов.
 */
internal fun CalendarType.displayChain(): List<CalendarType> = when (this) {
    CalendarType.Days -> listOf(CalendarType.Days, CalendarType.Months, CalendarType.Years)
    CalendarType.Months -> listOf(CalendarType.Months, CalendarType.Years)
    CalendarType.Quarters -> listOf(CalendarType.Quarters, CalendarType.Years)
    CalendarType.Years -> listOf(CalendarType.Years)
}

/** Число рядов сетки периодов этого типа. */
internal val CalendarType.rowCount: Int
    get() = when (this) {
        CalendarType.Days -> CalendarMonth.ROW_COUNT
        CalendarType.Months, CalendarType.Years -> PERIOD_ROWS
        CalendarType.Quarters -> QUARTER_ROWS
    }

/** Число колонок сетки периодов этого типа. */
internal val CalendarType.columnCount: Int
    get() = when (this) {
        CalendarType.Days -> CalendarMonth.COLUMN_COUNT
        CalendarType.Months, CalendarType.Years -> PERIOD_COLUMNS
        CalendarType.Quarters -> QUARTER_COLUMNS
    }

/**
 * Дата-якорь для пересчёта страницы при смене уровня: [storedAnchor], если она всё ещё лежит на
 * показанной странице [pageKey] уровня [displayedType], иначе первая дата этой страницы.
 *
 * Память нужна возврату с окна годов (design.md, Decision 17): страница окна несёт только
 * двенадцатилетний интервал и исходный месяц не помнит, поэтому без якоря из памяти возврат
 * показал бы начало окна вместо месяца, с которого поднимались. Пригодность сохранённой даты
 * проверяется тем же ключом страницы, что и вся арифметика листания: «своя» дата — это ровно та,
 * которая видна на текущей странице.
 */
internal fun levelSwitchAnchor(
    displayedType: CalendarType,
    pageKey: Int,
    storedAnchor: DayDate?,
): DayDate {
    val pageStart = periodPageStart(pageKey, displayedType)
    val remembered = storedAnchor ?: return pageStart
    val onShownPage = periodPageKey(monthOrdinalOf(remembered), displayedType) == pageKey
    return if (onShownPage) remembered else pageStart
}

/**
 * Область видимости ячейки дня: подпись — номер дня, чужеродность страницы берётся из
 * [CalendarDay.isOutOfMonth].
 */
internal fun CalendarDay.calendarCellScope(
    role: GridItemRole,
    isToday: Boolean,
): CalendarCellScope = CalendarCellScope(
    date = date,
    label = dayOfMonth.toString(),
    role = role,
    isToday = isToday,
    isOutOfPeriod = isOutOfMonth,
    type = CalendarType.Days,
)

/**
 * Область видимости ячейки периода: [label] — та же подпись, что рисуется в ячейке, дата — начало
 * периода, [isOutOfPeriod] — недоступен ли период (за границами листания).
 */
internal fun CalendarPeriod.calendarCellScope(
    label: String,
    role: GridItemRole,
    isOutOfPeriod: Boolean,
    type: CalendarType,
): CalendarCellScope = CalendarCellScope(
    date = start,
    label = label,
    role = role,
    isToday = false,
    isOutOfPeriod = isOutOfPeriod,
    type = type,
)

internal fun Int.isLeapYear(): Boolean = this % MOD_4 == 0 && (this % MOD_100 != 0 || this % MOD_400 == 0)

internal fun daysInMonthOf(
    year: Int,
    month: Int,
): Int {
    val days = DAYS_IN_MONTH[month - 1]
    return if (month == 2 && year.isLeapYear()) 29 else days
}

/**
 * День недели по алгоритму Самото (григорианский календарь, арифметика целых).
 * Проверен на известных датах: 01.01.1970 — четверг, 01.01.2000 — суббота.
 */
internal fun dayOfWeekOf(
    year: Int,
    month: Int,
    dayOfMonth: Int,
): DayOfWeek {
    val shiftedYear = if (month < 3) year - 1 else year
    val sundayBased = (
        shiftedYear + shiftedYear / MOD_4 - shiftedYear / MOD_100 + shiftedYear / MOD_400 +
            DAY_OF_WEEK_OFFSETS[month - 1] + dayOfMonth
        ) % WEEK_DAYS
    // 0 = воскресенье переводим в конец недели (ISO: пн=1 … вс=7)
    val isoDay = if (sundayBased == SUNDAY) WEEK_DAYS else sundayBased
    return DayOfWeek.entries[isoDay - 1]
}

/**
 * Первый и последний месяцы, чью сетку `6 × 7` ещё можно построить целиком, в нумерации
 * [CalendarMonth.ordinal] — границы листания по умолчанию.
 *
 * [CalendarMonth.of] добивает ряды днями соседних месяцев, поэтому построимость края зависит
 * от начала недели: 1 января 1-го года — понедельник, так что при неделе с понедельника январь
 * строится, а при любом другом начале ему нужен декабрь нулевого года; декабрю 9999-го при
 * неделе с понедельника нужен январь 10000-го. [DayDate] такие даты отвергает.
 *
 * Границы — одна пара констант на все начала недели: диапазон листания не должен зависеть от
 * того, с чего начинается неделя. Срез потому консервативный — ровно по месяцу с каждого края,
 * и там, где крайний месяц при своём начале недели построим, он всё равно остаётся недоступен.
 * Годы доступны целиком, недостижим ровно один месяц на краю (design.md, Decision 19).
 */
internal const val FIRST_BUILDABLE_MONTH_ORDINAL: Int = 12 * 1 + 1
internal const val LAST_BUILDABLE_MONTH_ORDINAL: Int = 12 * 9999 + 10

private const val PERIOD_ROWS = 4
private const val PERIOD_COLUMNS = 3
private const val QUARTER_ROWS = 2
private const val QUARTER_COLUMNS = 2

/** Число дней в каждом месяце; февраль корректируется по високосности года. */
private val DAYS_IN_MONTH = intArrayOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)

/** Смещения для алгоритма Самото по дням недели. */
private val DAY_OF_WEEK_OFFSETS = intArrayOf(0, 3, 2, 5, 0, 3, 5, 1, 4, 6, 2, 4)

private const val WEEK_DAYS = 7
private const val MOD_4 = 4
private const val MOD_100 = 100
private const val MOD_400 = 400
private const val SUNDAY = 0
