package com.sdds.compose.uikit

import androidx.compose.runtime.Immutable

/**
 * Календарная дата (григорианский календарь) без времени и часового пояса.
 *
 * Чистая идентичность дня: именно она, а не [CalendarDay], используется как ключ
 * выбора и событий дня — одна и та же дата попадает в несколько страниц календаря
 * (свой день в своём месяце и «хвост» на странице соседнего), а выбор и события
 * у неё одни на всех.
 *
 * Тип не зависит от `java.time`/`kotlinx-datetime` и доступен во всём общем коде.
 *
 * @property year Год (1..9999).
 * @property month Месяц: 1 (январь) — 12 (декабрь).
 * @property dayOfMonth День месяца, корректный для этого месяца и года.
 */
@Immutable
data class DayDate(
    val year: Int,
    val month: Int,
    val dayOfMonth: Int,
) : Comparable<DayDate> {

    init {
        require(year in MIN_YEAR..MAX_YEAR) { "year=$year должен быть в диапазоне $MIN_YEAR..$MAX_YEAR" }
        require(month in MONTHS_IN_YEAR_RANGE) {
            "month=$month должен быть в диапазоне ${MONTHS_IN_YEAR_RANGE.first}..${MONTHS_IN_YEAR_RANGE.last}"
        }
        val length = daysInMonth(year, month)
        require(dayOfMonth in 1..length) { "dayOfMonth=$dayOfMonth недопустим для $year-$month: в месяце $length дн." }
    }

    /** Число дней в месяце этой даты (29 в феврале високосного года). */
    val lengthOfMonth: Int
        get() = daysInMonth(year, month)

    /** День недели этой даты. */
    val dayOfWeek: DayOfWeek
        get() = dayOfWeekOf(year, month, dayOfMonth)

    /** Дата через [days] дней (отрицательное значение — в прошлое). */
    fun plusDays(days: Int): DayDate {
        var day = dayOfMonth + days
        var month = this.month
        var year = this.year
        while (day < 1) {
            month -= 1
            if (month < 1) {
                month = MONTHS_IN_YEAR
                year -= 1
            }
            day += daysInMonth(year, month)
        }
        var lengthOfMonth = daysInMonth(year, month)
        while (day > lengthOfMonth) {
            day -= lengthOfMonth
            month += 1
            if (month > MONTHS_IN_YEAR) {
                month = 1
                year += 1
            }
            lengthOfMonth = daysInMonth(year, month)
        }
        return DayDate(year, month, day)
    }

    /** Следующий день. */
    fun nextDay(): DayDate = plusDays(1)

    /** Предыдущий день. */
    fun previousDay(): DayDate = plusDays(-1)

    override fun compareTo(other: DayDate): Int = compareValuesBy(
        this,
        other,
        DayDate::year,
        DayDate::month,
        DayDate::dayOfMonth,
    )

    override fun toString(): String = buildString {
        append(year.toString().padStart(FOUR_DIGITS, ZERO))
        append('-')
        append(month.toString().padStart(TWO_DIGITS, ZERO))
        append('-')
        append(dayOfMonth.toString().padStart(TWO_DIGITS, ZERO))
    }

    companion object {
        /** Первый день месяца. */
        fun firstOfMonth(
            year: Int,
            month: Int,
        ): DayDate = DayDate(year, month, FIRST_DAY_OF_MONTH)

        /** `true`, если [year] — високосный. */
        fun isLeapYear(year: Int): Boolean = year.isLeapYear()

        /** Число дней в [month] года [year]. */
        fun daysInMonth(
            year: Int,
            month: Int,
        ): Int = daysInMonthOf(year, month)
    }
}

private const val MIN_YEAR = 1
private const val MAX_YEAR = 9999
private const val MONTHS_IN_YEAR = 12
private val MONTHS_IN_YEAR_RANGE = 1..MONTHS_IN_YEAR
private const val FIRST_DAY_OF_MONTH = 1
private const val TWO_DIGITS = 2
private const val FOUR_DIGITS = 4
private const val ZERO = '0'

/** Число дней в каждом месяце; февраль корректируется по високосности года. */
private val DAYS_IN_MONTH = intArrayOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)

/** Смещения для алгоритма Самото по дням недели. */
private val DAY_OF_WEEK_OFFSETS = intArrayOf(0, 3, 2, 5, 0, 3, 5, 1, 4, 6, 2, 4)

private const val WEEK_DAYS = 7
private const val MOD_4 = 4
private const val MOD_100 = 100
private const val MOD_400 = 400
private const val SUNDAY = 0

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
    return DayOfWeek.values()[isoDay - 1]
}
