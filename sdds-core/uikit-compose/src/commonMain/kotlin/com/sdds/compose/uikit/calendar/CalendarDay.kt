package com.sdds.compose.uikit.calendar

import androidx.compose.runtime.Immutable

/**
 * Контент ячейки календарной сетки: дата плюс признак того, что день принадлежит
 * соседнему месяцу («хвост», которым добирается сетка до фиксированных 6 рядов).
 *
 * В отличие от [DayDate] это не идентичность дня, а его показ на конкретной странице:
 * выбор и события привязываются к [date], а [isOutOfMonth] зависит от того, какую
 * страницу сейчас показывают.
 *
 * @property date Дата дня.
 * @property isOutOfMonth `true`, если день из предыдущего или следующего месяца
 * относительно месяца сетки.
 */
@Immutable
data class CalendarDay(
    val date: DayDate,
    val isOutOfMonth: Boolean,
) {

    /** Номер дня в месяце — удобно для контента ячейки. */
    val dayOfMonth: Int
        get() = date.dayOfMonth

    /** День принадлежит месяцу сетки. */
    val isInMonth: Boolean
        get() = !isOutOfMonth
}
