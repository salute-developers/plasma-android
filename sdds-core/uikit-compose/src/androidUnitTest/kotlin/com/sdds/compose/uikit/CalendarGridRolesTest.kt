package com.sdds.compose.uikit

import com.sdds.compose.uikit.calendar.DayDate
import com.sdds.compose.uikit.calendar.DaySelection
import com.sdds.compose.uikit.internal.calendar.roleFor
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Роли ячеек сетки по выбору: какие ячейки становятся началом, серединой и концом диапазона.
 * Роль определяет форму фона ячейки, поэтому важна и для однодневных случаев.
 */
class CalendarGridRolesTest {

    private val nov10 = DayDate(2026, 11, 10)
    private val nov15 = DayDate(2026, 11, 15)
    private val nov19 = DayDate(2026, 11, 19)
    private val nov20 = DayDate(2026, 11, 20)
    private val nov25 = DayDate(2026, 11, 25)
    private val nov30 = DayDate(2026, 11, 30)
    private val oct30 = DayDate(2026, 10, 30)
    private val dec1 = DayDate(2026, 12, 1)

    @Test
    fun `no selection gives no role`() {
        assertEquals(GridItemRole.None, roleFor(nov19, null))
    }

    @Test
    fun `single selection gives single role only to that day`() {
        val selection = DaySelection.Single(nov19)
        assertEquals(GridItemRole.Single, roleFor(nov19, selection))
        assertEquals(GridItemRole.None, roleFor(nov25, selection))
    }

    @Test
    fun `pending range shows its start as single day`() {
        val selection = DaySelection.PendingRange(nov19)
        assertEquals(GridItemRole.Single, roleFor(nov19, selection))
        assertEquals(GridItemRole.None, roleFor(nov25, selection))
    }

    @Test
    fun `closed range gives start middle and end roles`() {
        val selection = DaySelection.Range(nov10, nov25)
        assertEquals(GridItemRole.RangeStart, roleFor(nov10, selection))
        assertEquals(GridItemRole.RangeMiddle, roleFor(nov15, selection))
        assertEquals(GridItemRole.RangeMiddle, roleFor(nov19, selection))
        assertEquals(GridItemRole.RangeEnd, roleFor(nov25, selection))
    }

    @Test
    fun `days outside closed range have no role`() {
        val selection = DaySelection.Range(nov10, nov25)
        assertEquals(GridItemRole.None, roleFor(oct30, selection))
        assertEquals(GridItemRole.None, roleFor(dec1, selection))
    }

    @Test
    fun `range spanning months marks middle in every month`() {
        // Диапазон через границу месяца: середина есть и в ноябре, и в декабре.
        val selection = DaySelection.Range(nov25, dec1)
        assertEquals(GridItemRole.RangeStart, roleFor(nov25, selection))
        assertEquals(GridItemRole.RangeMiddle, roleFor(nov30, selection))
        assertEquals(GridItemRole.RangeEnd, roleFor(dec1, selection))
        assertEquals(GridItemRole.None, roleFor(nov19, selection))
    }

    @Test
    fun `adjacent days range has no middle`() {
        val selection = DaySelection.Range(nov19, nov20)
        assertEquals(GridItemRole.RangeStart, roleFor(nov19, selection))
        assertEquals(GridItemRole.RangeEnd, roleFor(nov20, selection))
    }

    @Test
    fun `single day closed range stays single role`() {
        val selection = DaySelection.Range(nov19, nov19)
        assertEquals(GridItemRole.Single, roleFor(nov19, selection))
        assertEquals(GridItemRole.None, roleFor(nov25, selection))
    }
}
