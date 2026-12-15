package com.sdds.compose.uikit

import com.sdds.compose.uikit.calendar.CalendarCellScope
import com.sdds.compose.uikit.calendar.CalendarDay
import com.sdds.compose.uikit.calendar.DayDate
import com.sdds.compose.uikit.internal.calendar.calendarCellScope
import com.sdds.compose.uikit.internal.calendar.monthPeriod
import com.sdds.compose.uikit.internal.grid.cellContentDescription
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Нормализация описания ячейки для доступности: пустое описание не должно попадать в семантику,
 * иначе ячейка остаётся без озвучиваемого текста — описание перекрывает номер дня.
 *
 * Второе — из чего состоит [com.sdds.compose.uikit.calendar.CalendarCellScope] для дня и для периода:
 * канал один на все уровни, и тем же объектом ячейка получает контент-слот (design.md, Decision 18/20),
 * поэтому проверки одинаковы для обеих сеток.
 */
class CalendarCellScopeTest {

    @Test
    fun `absent description stays absent`() {
        assertNull(cellContentDescription(null))
    }

    @Test
    fun `empty and whitespace descriptions count as absent`() {
        assertNull(cellContentDescription(""))
        assertNull(cellContentDescription("   "))
        assertNull(cellContentDescription("\t\n"))
    }

    @Test
    fun `description with text passes through unchanged`() {
        assertEquals(
            "19 ноября 2026, 2 события",
            cellContentDescription("19 ноября 2026, 2 события"),
        )
    }

    // region из чего состоит область видимости ячейки

    @Test
    fun `day gives its own date and the drawn number`() {
        val day = CalendarDay(DayDate(2026, 11, 19), isOutOfMonth = false)
        assertEquals(
            CalendarCellScope(
                date = DayDate(2026, 11, 19),
                label = "19",
                role = GridItemRole.None,
                isToday = false,
                isOutOfPeriod = false,
                type = CalendarType.Days,
            ),
            day.calendarCellScope(role = GridItemRole.None, isToday = false),
        )
    }

    @Test
    fun `a day of the neighbouring month is foreign to the page`() {
        val tail = CalendarDay(DayDate(2026, 12, 1), isOutOfMonth = true)
        assertTrue(tail.calendarCellScope(role = GridItemRole.None, isToday = false).isOutOfPeriod)
    }

    @Test
    fun `day carries its selection role and the today flag`() {
        val day = CalendarDay(DayDate(2026, 11, 19), isOutOfMonth = false)
        val scope = day.calendarCellScope(role = GridItemRole.RangeStart, isToday = true)
        assertEquals(GridItemRole.RangeStart, scope.role)
        assertTrue(scope.isToday)
    }

    @Test
    fun `period gives its first day and the drawn label`() {
        assertEquals(
            CalendarCellScope(
                date = DayDate(2026, 11, 1),
                label = "Ноя",
                role = GridItemRole.Single,
                isToday = false,
                isOutOfPeriod = false,
                type = CalendarType.Months,
            ),
            monthPeriod(2026, 11).calendarCellScope(
                label = "Ноя",
                role = GridItemRole.Single,
                isOutOfPeriod = false,
                type = CalendarType.Months,
            ),
        )
    }

    @Test
    fun `period beyond the scroll bounds is foreign to the page`() {
        val scope = monthPeriod(2026, 11).calendarCellScope(
            label = "Ноя",
            role = GridItemRole.None,
            isOutOfPeriod = true,
            type = CalendarType.Months,
        )
        assertTrue(scope.isOutOfPeriod)
        // «Сегодня» — понятие сетки дней: уровням периодов оно неизвестно.
        assertFalse(scope.isToday)
    }

    // endregion
}
