package com.sdds.compose.uikit.calendar

import androidx.compose.runtime.Immutable
import com.sdds.compose.uikit.internal.calendar.dayOfWeekOf
import com.sdds.compose.uikit.internal.calendar.daysInMonthOf
import com.sdds.compose.uikit.internal.calendar.isLeapYear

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
        require(year in MIN_YEAR..MAX_YEAR) {
            "year=$year должен быть в диапазоне $MIN_YEAR..$MAX_YEAR"
        }
        require(month in MONTHS_IN_YEAR_RANGE) {
            "month=$month должен быть в диапазоне ${MONTHS_IN_YEAR_RANGE.first}..${MONTHS_IN_YEAR_RANGE.last}"
        }
        val length = daysInMonth(year, month)
        require(dayOfMonth in 1..length) {
            "dayOfMonth=$dayOfMonth недопустим для $year-$month: в месяце $length дн."
        }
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

/**
 * День недели григорианского календаря.
 *
 * Порядок значений — от понедельника (ISO 8601), он же порядок колонок календаря
 * по умолчанию. Используется и как свойство даты ([DayDate.dayOfWeek]), и как
 * настройка сдвига сетки ([CalendarMonth.weekStartDay]).
 */
enum class DayOfWeek {
    MONDAY,
    TUESDAY,
    WEDNESDAY,
    THURSDAY,
    FRIDAY,
    SATURDAY,
    SUNDAY,
}

private const val MIN_YEAR = 1
private const val MAX_YEAR = 9999
private const val MONTHS_IN_YEAR = 12
private val MONTHS_IN_YEAR_RANGE = 1..MONTHS_IN_YEAR
private const val FIRST_DAY_OF_MONTH = 1
private const val TWO_DIGITS = 2
private const val FOUR_DIGITS = 4
private const val ZERO = '0'
