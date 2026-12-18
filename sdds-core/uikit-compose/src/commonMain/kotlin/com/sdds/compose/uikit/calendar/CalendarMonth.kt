package com.sdds.compose.uikit.calendar

import androidx.compose.runtime.Immutable

/**
 * Календарный месяц как готовые данные для сетки [com.sdds.compose.uikit.CalendarGrid].
 *
 * Месяц всегда содержит ровно [CELL_COUNT] ячеек (6 рядов по [COLUMN_COUNT]), независимо
 * от числа дней в нём: недобор в начале и в конце добирается днями соседних месяцев с
 * [CalendarDay.isOutOfMonth] = `true`. Благодаря этому все страницы календаря имеют
 * одинаковую высоту, а раскладке не нужно знать о количестве дней (design.md, Decision 4).
 *
 * Арифметика календаря — общий Kotlin без `java.time`/`kotlinx-datetime`: тип работает
 * на всех целях модуля. Дату «сегодня» месяц не вычисляет — её передаёт вызывающий код
 * (компонент остаётся предсказуемым, в том числе для скриншотных тестов).
 *
 * @property year Год.
 * @property month Месяц: 1 (январь) — 12 (декабрь).
 * @property weekStartDay День, с которого начинается неделя (по умолчанию понедельник).
 * @property days Ровно [CELL_COUNT] ячеек в порядке обхода: слева направо, сверху вниз.
 */
@Immutable
class CalendarMonth private constructor(
    val year: Int,
    val month: Int,
    val weekStartDay: DayOfWeek,
    val days: List<CalendarDay>,
) : Comparable<CalendarMonth> {

    /** Первый день этого месяца. */
    val firstDay: DayDate = DayDate.firstOfMonth(year, month)

    /** Число дней в этом месяце (28/29/30/31). */
    val monthLength: Int = days.count { !it.isOutOfMonth }

    /** Число ячеек-«хвостов» предыдущего месяца перед первым днём. */
    val leadingDaysCount: Int = days.takeWhile(CalendarDay::isOutOfMonth).size

    /** Число ячеек-«хвостов» следующего месяца после последнего дня. */
    val trailingDaysCount: Int = days.reversed().takeWhile(CalendarDay::isOutOfMonth).size

    /**
     * Порядковый номер месяца в непрерывной нумерации (январь 0 года = 0).
     * Нужен, чтобы сопоставлять страницу листания с месяцем: `range.first + page`.
     */
    val ordinal: Int = year * MONTHS_IN_YEAR + (month - 1)

    /** Дни недели в порядке колонок сетки, начиная с [weekStartDay]. */
    val weekDays: List<DayOfWeek> = List(WEEK_DAYS) { index ->
        DayOfWeek.entries[(weekStartDay.ordinal + index) % WEEK_DAYS]
    }

    /** Месяц через [delta] месяцев (отрицательное значение — в прошлое), с тем же [weekStartDay]. */
    fun plusMonths(delta: Int): CalendarMonth {
        val target = ordinal + delta
        val targetYear = target.floorDividing(MONTHS_IN_YEAR)
        return of(
            year = targetYear,
            month = target - targetYear * MONTHS_IN_YEAR + 1,
            weekStartDay = weekStartDay,
        )
    }

    /** Следующий месяц. */
    fun nextMonth(): CalendarMonth = plusMonths(1)

    /** Предыдущий месяц. */
    fun previousMonth(): CalendarMonth = plusMonths(-1)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is CalendarMonth) return false
        return year == other.year && month == other.month && weekStartDay == other.weekStartDay
    }

    override fun hashCode(): Int {
        var result = year
        result = 31 * result + month
        result = 31 * result + weekStartDay.hashCode()
        return result
    }

    /**
     * Порядок месяцев во времени по [ordinal]; [weekStartDay] в сравнении не участвует —
     * он настраивает сетку, а не период (это позволяет строить `ClosedRange<CalendarMonth>`
     * для диапазона листания).
     */
    override fun compareTo(other: CalendarMonth): Int = ordinal.compareTo(other.ordinal)

    override fun toString(): String = "CalendarMonth($year-$month, weekStart=$weekStartDay)"

    companion object {

        /** Число колонок сетки (дней в неделе). */
        const val COLUMN_COUNT: Int = 7

        /** Число рядов сетки — фиксировано, чтобы высота страницы не менялась. */
        const val ROW_COUNT: Int = 6

        /** Число ячеек в месяце: [ROW_COUNT] × [COLUMN_COUNT]. */
        const val CELL_COUNT: Int = ROW_COUNT * COLUMN_COUNT

        /**
         * Собирает месяц [year]/[month] из [CELL_COUNT] ячеек.
         *
         * @param year Год (1..9999).
         * @param month Месяц: 1 — 12.
         * @param weekStartDay День начала недели; по умолчанию понедельник.
         */
        fun of(
            year: Int,
            month: Int,
            weekStartDay: DayOfWeek = DayOfWeek.MONDAY,
        ): CalendarMonth {
            val firstDay = DayDate.firstOfMonth(year, month)
            val leadingDays = firstDay.dayOfWeek.columnFrom(weekStartDay)

            val days = ArrayList<CalendarDay>(CELL_COUNT)
            var date = firstDay.plusDays(-leadingDays)
            repeat(CELL_COUNT) {
                days += CalendarDay(
                    date = date,
                    isOutOfMonth = date.year != year || date.month != month,
                )
                date = date.nextDay()
            }
            return CalendarMonth(
                year = year,
                month = month,
                weekStartDay = weekStartDay,
                days = days.toList(),
            )
        }

        /**
         * Месяц по порядковому номеру [CalendarMonth.ordinal] из непрерывной нумерации
         * (`год * 12 + (месяц - 1)`). Обратная операция к [of].
         */
        fun fromOrdinal(
            ordinal: Int,
            weekStartDay: DayOfWeek = DayOfWeek.MONDAY,
        ): CalendarMonth = of(
            year = ordinal.floorDividing(MONTHS_IN_YEAR),
            month = ordinal - ordinal.floorDividing(MONTHS_IN_YEAR) * MONTHS_IN_YEAR + 1,
            weekStartDay = weekStartDay,
        )
    }
}

private const val MONTHS_IN_YEAR = 12
private const val WEEK_DAYS = 7

/** Номер колонки, в которую попадает этот день недели при неделе, начинающейся с [weekStartDay]. */
internal fun DayOfWeek.columnFrom(weekStartDay: DayOfWeek): Int =
    (ordinal - weekStartDay.ordinal + WEEK_DAYS) % WEEK_DAYS

/** Деление с округлением вниз (делитель положителен), чтобы арифметика месяцев работала и в прошлое. */
private fun Int.floorDividing(divisor: Int): Int {
    val quotient = this / divisor
    return if (this % divisor != 0 && this < 0) quotient - 1 else quotient
}
