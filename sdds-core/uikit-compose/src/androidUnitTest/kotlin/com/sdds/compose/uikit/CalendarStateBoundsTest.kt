package com.sdds.compose.uikit

import com.sdds.compose.uikit.calendar.CalendarMonth
import com.sdds.compose.uikit.calendar.DayOfWeek
import com.sdds.compose.uikit.internal.calendar.FIRST_BUILDABLE_MONTH_ORDINAL
import com.sdds.compose.uikit.internal.calendar.LAST_BUILDABLE_MONTH_ORDINAL
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Границы листания по умолчанию: только те месяцы, чья сетка `6 × 7` строится целиком, не
 * выходя соседними днями за поддерживаемые даты (design.md, Decision 19).
 *
 * Проверено на реальных падениях: [com.sdds.compose.uikit.calendar.DayDate] отвергает даты
 * нулевого года и года 10000-го. Какое именно падение ловит крайний месяц, зависит от начала
 * недели: январь 1-го года — при неделе не с понедельника, декабрь 9999-го — при неделе с
 * понедельника. Границы одни на все начала недели, поэтому срезан консервативный запас.
 */
class CalendarStateBoundsTest {

    @Test
    fun `first allowed month is built for every week start`() {
        for (weekStartDay in DayOfWeek.entries) {
            val month = CalendarMonth.fromOrdinal(FIRST_BUILDABLE_MONTH_ORDINAL, weekStartDay)
            assertEquals(1, month.year)
            assertEquals(FEBRUARY, month.month)
            assertEquals(CalendarMonth.CELL_COUNT, month.days.size)
        }
    }

    @Test
    fun `last allowed month is built for every week start`() {
        for (weekStartDay in DayOfWeek.entries) {
            val month = CalendarMonth.fromOrdinal(LAST_BUILDABLE_MONTH_ORDINAL, weekStartDay)
            assertEquals(LAST_SUPPORTED_YEAR, month.year)
            assertEquals(NOVEMBER, month.month)
            assertEquals(CalendarMonth.CELL_COUNT, month.days.size)
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun `january of the first year reaches into year zero`() {
        // 1 января 1-го года — понедельник, поэтому при неделе с воскресенья головой нужен
        // декабрь нулевого года.
        CalendarMonth.of(year = FIRST_SUPPORTED_YEAR, month = JANUARY, weekStartDay = DayOfWeek.SUNDAY)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `december of the last supported year reaches into the year ten thousand`() {
        CalendarMonth.of(year = LAST_SUPPORTED_YEAR, month = DECEMBER)
    }
}

private const val FIRST_SUPPORTED_YEAR = 1
private const val JANUARY = 1
private const val FEBRUARY = 2
private const val NOVEMBER = 11
private const val DECEMBER = 12
private const val LAST_SUPPORTED_YEAR = 9999
