package com.sdds.compose.uikit

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Чистая логика выбора составного [Calendar] (без Compose): переходы выбора по тапу и
 * правило «чужой день = перелистнуть» для обоих режимов. За границами диапазона — no-op.
 */
class CalendarClickLogicTest {

    // Листаем октябрь–декабрь 2026: страницы 0=окт, 1=ноя, 2=дек.
    private val pageBase = CalendarMonth.of(2026, 10).ordinal
    private val pageCount = 3

    private val nov19 = DayDate(2026, 11, 19)
    private val nov10 = DayDate(2026, 11, 10)
    private val nov25 = DayDate(2026, 11, 25)
    private val dec1 = DayDate(2026, 12, 1)
    private val oct26 = DayDate(2026, 10, 26)
    private val jan2 = DayDate(2027, 1, 2)

    private fun click(
        date: DayDate,
        isOutOfMonth: Boolean = false,
        mode: CalendarSelectionMode = CalendarSelectionMode.Single,
        current: DaySelection? = null,
        pageBase: Int = this.pageBase,
        pageCount: Int = this.pageCount,
        weekStartDay: DayOfWeek = DayOfWeek.MONDAY,
    ) = resolveDayClick(
        day = CalendarDay(date, isOutOfMonth),
        mode = mode,
        current = current,
        pageBase = pageBase,
        pageCount = pageCount,
        weekStartDay = weekStartDay,
    )

    // region одиночный режим

    @Test
    fun `click on own-month day selects without scrolling`() {
        val action = click(nov19)
        assertEquals(DaySelection.Single(nov19), action.selection)
        assertNull(action.pageToScroll)
    }

    @Test
    fun `click on trailing neighbour day scrolls forward and selects`() {
        // ноябрьская страница, «хвост» — 1 декабря; декабрь = страница 2
        val action = click(dec1, isOutOfMonth = true)
        assertEquals(DaySelection.Single(dec1), action.selection)
        assertEquals(2, action.pageToScroll)
    }

    @Test
    fun `click on leading neighbour day scrolls backward and selects`() {
        // ноябрьская страница, «хвост» — 26 октября; октябрь = страница 0
        val action = click(oct26, isOutOfMonth = true)
        assertEquals(DaySelection.Single(oct26), action.selection)
        assertEquals(0, action.pageToScroll)
    }

    @Test
    fun `click on neighbour day beyond range is no-op`() {
        val action = click(jan2, isOutOfMonth = true)
        assertNull(action.selection)
        assertNull(action.pageToScroll)
    }

    @Test
    fun `neighbour day across year border resolves to correct page`() {
        // одна страница — декабрь 2026; «хвост» — январь 2027, следующая страница
        val action = click(
            date = DayDate(2027, 1, 3),
            isOutOfMonth = true,
            pageBase = CalendarMonth.of(2026, 12).ordinal,
            pageCount = 2,
        )
        assertEquals(DaySelection.Single(DayDate(2027, 1, 3)), action.selection)
        assertEquals(1, action.pageToScroll)
    }

    @Test
    fun `custom week start day does not change target month page`() {
        val action = click(dec1, isOutOfMonth = true, weekStartDay = DayOfWeek.SUNDAY)
        assertEquals(2, action.pageToScroll)
    }

    @Test
    fun `repeated click on selected day keeps it selected`() {
        val action = click(nov19, current = DaySelection.Single(nov19))
        assertEquals(DaySelection.Single(nov19), action.selection)
    }

    // endregion

    // region диапазон

    @Test
    fun `empty range selection starts pending range`() {
        val action = click(nov10, mode = CalendarSelectionMode.Range)
        assertEquals(DaySelection.PendingRange(nov10), action.selection)
        assertNull(action.pageToScroll)
    }

    @Test
    fun `second tap closes pending range`() {
        val action = click(
            date = nov25,
            mode = CalendarSelectionMode.Range,
            current = DaySelection.PendingRange(nov10),
        )
        assertEquals(DaySelection.Range(nov10, nov25), action.selection)
    }

    @Test
    fun `tap on start day closes single-day range`() {
        val action = click(
            date = nov10,
            mode = CalendarSelectionMode.Range,
            current = DaySelection.PendingRange(nov10),
        )
        assertEquals(DaySelection.Range(nov10, nov10), action.selection)
    }

    @Test
    fun `tap earlier than start restarts pending range`() {
        val action = click(
            date = nov10,
            mode = CalendarSelectionMode.Range,
            current = DaySelection.PendingRange(nov25),
        )
        assertEquals(DaySelection.PendingRange(nov10), action.selection)
    }

    @Test
    fun `tap after closed range starts new pending range`() {
        val action = click(
            date = nov25,
            mode = CalendarSelectionMode.Range,
            current = DaySelection.Range(nov10, nov19),
        )
        assertEquals(DaySelection.PendingRange(nov25), action.selection)
    }

    @Test
    fun `closing range on trailing neighbour day scrolls to that month`() {
        val action = click(
            date = dec1,
            isOutOfMonth = true,
            mode = CalendarSelectionMode.Range,
            current = DaySelection.PendingRange(nov10),
        )
        assertEquals(DaySelection.Range(nov10, dec1), action.selection)
        assertEquals(2, action.pageToScroll)
    }

    @Test
    fun `restarting range on leading neighbour day scrolls backward`() {
        val action = click(
            date = oct26,
            isOutOfMonth = true,
            mode = CalendarSelectionMode.Range,
            current = DaySelection.Range(nov10, nov25),
        )
        assertEquals(DaySelection.PendingRange(oct26), action.selection)
        assertEquals(0, action.pageToScroll)
    }

    @Test
    fun `out-of-range neighbour day is no-op for pending range too`() {
        val action = click(
            date = jan2,
            isOutOfMonth = true,
            mode = CalendarSelectionMode.Range,
            current = DaySelection.PendingRange(nov10),
        )
        assertNull(action.selection)
        assertNull(action.pageToScroll)
    }

    // endregion

    // region приведение выбора к режиму

    @Test
    fun `single mode collapses range values to single start`() {
        val mode = CalendarSelectionMode.Single
        assertNull(null.forMode(mode))
        assertEquals(DaySelection.Single(nov10), DaySelection.Single(nov10).forMode(mode))
        assertEquals(
            DaySelection.Single(nov10),
            DaySelection.PendingRange(nov10).forMode(mode),
        )
        assertEquals(
            DaySelection.Single(nov10),
            DaySelection.Range(nov10, nov25).forMode(mode),
        )
    }

    @Test
    fun `range mode turns single selection into closed single-day range`() {
        val mode = CalendarSelectionMode.Range
        assertNull(null.forMode(mode))
        assertEquals(DaySelection.Range(nov10, nov10), DaySelection.Single(nov10).forMode(mode))
        assertEquals(
            DaySelection.PendingRange(nov10),
            DaySelection.PendingRange(nov10).forMode(mode),
        )
        assertEquals(
            DaySelection.Range(nov10, nov25),
            DaySelection.Range(nov10, nov25).forMode(mode),
        )
    }

    // endregion
}
