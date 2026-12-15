package com.sdds.compose.uikit

import com.sdds.compose.uikit.calendar.CalendarDay
import com.sdds.compose.uikit.calendar.CalendarMonth
import com.sdds.compose.uikit.calendar.DayDate
import com.sdds.compose.uikit.calendar.DayOfWeek
import com.sdds.compose.uikit.calendar.DaySelection
import com.sdds.compose.uikit.internal.calendar.SelectionChange
import com.sdds.compose.uikit.internal.calendar.forMode
import com.sdds.compose.uikit.internal.calendar.resolveDayClick
import com.sdds.compose.uikit.internal.calendar.resultingSelection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Чистая логика выбора составного [Calendar] (без Compose): исход тапа по дню и правило
 * «чужой день = перелистнуть» для любого режима выбора. Перелистывание не зависит от исхода
 * тапа и от режима: тап по чужому дню листает и когда выбирает, и когда снимает выбор, и в
 * [CalendarSelectionMode.None], где выбора нет вовсе. Не листает только недоступный день и день,
 * чей месяц лежит за границами листания.
 */
class CalendarClickLogicTest {

    // Листаем октябрь–декабрь 2026: страницы 0=окт, 1=ноя, 2=дек.
    private val pageBase = CalendarMonth.of(2026, 10).ordinal
    private val pageCount = 3

    private val nov19 = DayDate(2026, 11, 19)
    private val nov10 = DayDate(2026, 11, 10)
    private val nov18 = DayDate(2026, 11, 18)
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
        isDayEnabled: (DayDate) -> Boolean = { true },
    ) = resolveDayClick(
        day = CalendarDay(date, isOutOfMonth),
        mode = mode,
        current = current,
        pageBase = pageBase,
        pageCount = pageCount,
        isDayEnabled = isDayEnabled,
    )

    // region одиночный режим

    @Test
    fun `click on own-month day selects without scrolling`() {
        val action = click(nov19)
        assertEquals(SelectionChange.To(DaySelection.Single(nov19)), action.change)
        assertNull(action.pageToScroll)
    }

    @Test
    fun `click on another day moves the selection`() {
        val action = click(nov19, current = DaySelection.Single(nov10))
        assertEquals(SelectionChange.To(DaySelection.Single(nov19)), action.change)
        assertNull(action.pageToScroll)
    }

    @Test
    fun `repeated click on selected day clears the selection`() {
        val action = click(nov19, current = DaySelection.Single(nov19))
        assertEquals(SelectionChange.Clear, action.change)
        assertNull(action.pageToScroll)
    }

    @Test
    fun `click on trailing neighbour day scrolls forward and selects`() {
        // ноябрьская страница, «хвост» — 1 декабря; декабрь = страница 2
        val action = click(dec1, isOutOfMonth = true)
        assertEquals(SelectionChange.To(DaySelection.Single(dec1)), action.change)
        assertEquals(2, action.pageToScroll)
    }

    @Test
    fun `click on leading neighbour day scrolls backward and selects`() {
        // ноябрьская страница, «хвост» — 26 октября; октябрь = страница 0
        val action = click(oct26, isOutOfMonth = true)
        assertEquals(SelectionChange.To(DaySelection.Single(oct26)), action.change)
        assertEquals(0, action.pageToScroll)
    }

    @Test
    fun `click on neighbour day beyond range is no-op`() {
        val action = click(jan2, isOutOfMonth = true)
        assertEquals(SelectionChange.Keep, action.change)
        assertNull(action.pageToScroll)
    }

    @Test
    fun `repeat click on trailing neighbour day clears and scrolls`() {
        // Листание — отклик на тап по чужому дню, а не только на появление выбора.
        val action = click(dec1, isOutOfMonth = true, current = DaySelection.Single(dec1))
        assertEquals(SelectionChange.Clear, action.change)
        assertEquals(2, action.pageToScroll)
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
        assertEquals(SelectionChange.To(DaySelection.Single(DayDate(2027, 1, 3))), action.change)
        assertEquals(1, action.pageToScroll)
    }

    @Test
    fun `custom week start day does not change target month page`() {
        // Тот же день в сетке с неделей с воскресенья — другой «хвост» и другая позиция,
        // но листаться всё равно к месяцу тапаемого дня.
        val tail = CalendarMonth.of(2026, 11, DayOfWeek.SUNDAY).days.last()
        val action = click(tail.date, isOutOfMonth = tail.isOutOfMonth)
        assertEquals(2, action.pageToScroll)
    }

    @Test
    fun `tail day beyond the last page is ignored without building its month`() {
        // Последняя доступная страница — ноябрь 9999-го, её «хвост» — декабрь 9999-го.
        // Сетка декабря требует январь 10000-го года, поэтому строить её здесь нельзя:
        // клик за границами листания обязан быть no-op, а не падением.
        val action = click(
            date = DayDate(9999, 12, 1),
            isOutOfMonth = true,
            pageBase = CalendarMonth.of(9999, 11).ordinal,
            pageCount = 1,
        )
        assertEquals(SelectionChange.Keep, action.change)
        assertNull(action.pageToScroll)
    }

    @Test
    fun `leading day before the first page is ignored without building its month`() {
        // Первая доступная страница — февраль 1-го года, её «голова» — январь 1-го года:
        // при неделе не с понедельника его сетка добивается датами нулевого года.
        val action = click(
            date = DayDate(1, 1, 25),
            isOutOfMonth = true,
            pageBase = CalendarMonth.of(1, 2).ordinal,
            pageCount = 1,
        )
        assertEquals(SelectionChange.Keep, action.change)
        assertNull(action.pageToScroll)
    }

    // endregion

    // region диапазон

    @Test
    fun `empty range selection starts pending range`() {
        val action = click(nov10, mode = CalendarSelectionMode.Range)
        assertEquals(SelectionChange.To(DaySelection.PendingRange(nov10)), action.change)
        assertNull(action.pageToScroll)
    }

    @Test
    fun `second tap closes pending range`() {
        val action = click(
            date = nov25,
            mode = CalendarSelectionMode.Range,
            current = DaySelection.PendingRange(nov10),
        )
        assertEquals(SelectionChange.To(DaySelection.Range(nov10, nov25)), action.change)
    }

    @Test
    fun `tap on start day closes single-day range`() {
        val action = click(
            date = nov10,
            mode = CalendarSelectionMode.Range,
            current = DaySelection.PendingRange(nov10),
        )
        assertEquals(SelectionChange.To(DaySelection.Range(nov10, nov10)), action.change)
    }

    @Test
    fun `tap earlier than start restarts pending range`() {
        val action = click(
            date = nov10,
            mode = CalendarSelectionMode.Range,
            current = DaySelection.PendingRange(nov25),
        )
        assertEquals(SelectionChange.To(DaySelection.PendingRange(nov10)), action.change)
    }

    @Test
    fun `tap after closed range starts new pending range`() {
        val action = click(
            date = nov25,
            mode = CalendarSelectionMode.Range,
            current = DaySelection.Range(nov10, nov19),
        )
        assertEquals(SelectionChange.To(DaySelection.PendingRange(nov25)), action.change)
    }

    @Test
    fun `range mode does not clear the selection on repeated tap`() {
        // Снятие бывает только в одиночном режиме: здесь повторный тап начинает новый диапазон.
        val action = click(nov19, mode = CalendarSelectionMode.Range, current = DaySelection.Single(nov19))
        assertEquals(SelectionChange.To(DaySelection.PendingRange(nov19)), action.change)
    }

    @Test
    fun `closing range on trailing neighbour day scrolls to that month`() {
        val action = click(
            date = dec1,
            isOutOfMonth = true,
            mode = CalendarSelectionMode.Range,
            current = DaySelection.PendingRange(nov10),
        )
        assertEquals(SelectionChange.To(DaySelection.Range(nov10, dec1)), action.change)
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
        assertEquals(SelectionChange.To(DaySelection.PendingRange(oct26)), action.change)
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
        assertEquals(SelectionChange.Keep, action.change)
        assertNull(action.pageToScroll)
    }

    // endregion

    // region недоступный день

    @Test
    fun `click on disabled day is no-op`() {
        val action = click(nov19, isDayEnabled = { it != nov19 })
        assertEquals(SelectionChange.Keep, action.change)
        assertNull(action.pageToScroll)
    }

    @Test
    fun `disabled day does not clear the selection on it`() {
        val action = click(
            date = nov19,
            current = DaySelection.Single(nov19),
            isDayEnabled = { it != nov19 },
        )
        assertEquals(SelectionChange.Keep, action.change)
    }

    @Test
    fun `disabled day does not start a range`() {
        val action = click(
            date = nov19,
            mode = CalendarSelectionMode.Range,
            isDayEnabled = { it != nov19 },
        )
        assertEquals(SelectionChange.Keep, action.change)
    }

    @Test
    fun `disabled neighbour day neither selects nor scrolls`() {
        val action = click(dec1, isOutOfMonth = true, isDayEnabled = { it != dec1 })
        assertEquals(SelectionChange.Keep, action.change)
        assertNull(action.pageToScroll)
    }

    @Test
    fun `disabled neighbour day does not close a range or scroll`() {
        // Тот же тап, что закрывает пояс и листает к декабрю, только день недоступен.
        val action = click(
            date = dec1,
            isOutOfMonth = true,
            mode = CalendarSelectionMode.Range,
            current = DaySelection.PendingRange(nov10),
            isDayEnabled = { it != dec1 },
        )
        assertEquals(SelectionChange.Keep, action.change)
        assertNull(action.pageToScroll)
    }

    @Test
    fun `disabled day elsewhere does not affect the tapped day`() {
        val action = click(nov19, isDayEnabled = { it != nov18 })
        assertEquals(SelectionChange.To(DaySelection.Single(nov19)), action.change)
    }

    @Test
    fun `range cannot be closed through a disabled day`() {
        val action = click(
            date = nov25,
            mode = CalendarSelectionMode.Range,
            current = DaySelection.PendingRange(nov10),
            isDayEnabled = { it != nov18 },
        )
        assertEquals(SelectionChange.Keep, action.change)
        assertNull(action.pageToScroll)
    }

    @Test
    fun `neighbour day scrolls even when a disabled day blocks the range`() {
        // Тот же запрет закрытия пояса, но тап по чужому дню: выбор не меняется, а страница
        // перелистывается — навигация от исхода выбора не зависит.
        val action = click(
            date = dec1,
            isOutOfMonth = true,
            mode = CalendarSelectionMode.Range,
            current = DaySelection.PendingRange(nov10),
            isDayEnabled = { it != nov18 },
        )
        assertEquals(SelectionChange.Keep, action.change)
        assertEquals(2, action.pageToScroll)
    }

    @Test
    fun `disabled day at the start of the band blocks closing`() {
        // Границы пояса включительны: недоступно начало уже запрещает закрытие.
        val action = click(
            date = nov25,
            mode = CalendarSelectionMode.Range,
            current = DaySelection.PendingRange(nov10),
            isDayEnabled = { it != nov10 },
        )
        assertEquals(SelectionChange.Keep, action.change)
    }

    @Test
    fun `range closes when the disabled day lies outside its band`() {
        val action = click(
            date = nov25,
            mode = CalendarSelectionMode.Range,
            current = DaySelection.PendingRange(nov10),
            isDayEnabled = { it != dec1 },
        )
        assertEquals(SelectionChange.To(DaySelection.Range(nov10, nov25)), action.change)
    }

    @Test
    fun `tap earlier than the start restarts the range over disabled days`() {
        // Начало нового пояса — сам тапаемый день, а он доступен; старый пояс отбрасывается
        // вместе с запретом, лежащим внутри него.
        val action = click(
            date = nov10,
            mode = CalendarSelectionMode.Range,
            current = DaySelection.PendingRange(nov25),
            isDayEnabled = { it != nov18 },
        )
        assertEquals(SelectionChange.To(DaySelection.PendingRange(nov10)), action.change)
    }

    // endregion

    // region режим без выбора

    @Test
    fun `none mode ignores click on own-month day`() {
        val action = click(nov19, mode = CalendarSelectionMode.None)
        assertEquals(SelectionChange.Keep, action.change)
        assertNull(action.pageToScroll)
    }

    @Test
    fun `none mode scrolls on neighbour day without changing the selection`() {
        // Тот же день, что в одиночном режиме листает к декабрю: навигация не зависит от того,
        // есть ли режим выбора — выбор остаётся как был, страница перелистывается.
        val action = click(dec1, isOutOfMonth = true, mode = CalendarSelectionMode.None)
        assertEquals(SelectionChange.Keep, action.change)
        assertEquals(2, action.pageToScroll)
    }

    @Test
    fun `none mode keeps the given selection while scrolling`() {
        val given = DaySelection.Range(nov10, nov25)
        val action = click(
            date = dec1,
            isOutOfMonth = true,
            mode = CalendarSelectionMode.None,
            current = given,
        )
        assertEquals(SelectionChange.Keep, action.change)
        assertEquals(given, action.change.resultingSelection(given))
        assertEquals(2, action.pageToScroll)
    }

    @Test
    fun `none mode does not clear the selection it was given`() {
        val action = click(nov19, mode = CalendarSelectionMode.None, current = DaySelection.Single(nov19))
        assertEquals(SelectionChange.Keep, action.change)
    }

    @Test
    fun `none mode keeps the selection it was given`() {
        val mode = CalendarSelectionMode.None
        assertNull(null.forMode(mode))
        assertEquals(DaySelection.Single(nov10), DaySelection.Single(nov10).forMode(mode))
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

    // region применение исхода к выбору

    @Test
    fun `keep leaves the selection untouched`() {
        val current = DaySelection.Single(nov10)
        assertEquals(current, SelectionChange.Keep.resultingSelection(current))
        assertNull(SelectionChange.Keep.resultingSelection(null))
    }

    @Test
    fun `clear empties the selection`() {
        assertNull(SelectionChange.Clear.resultingSelection(DaySelection.Single(nov10)))
        assertNull(SelectionChange.Clear.resultingSelection(null))
    }

    @Test
    fun `to replaces the selection`() {
        val next = DaySelection.Single(nov19)
        assertEquals(next, SelectionChange.To(next).resultingSelection(DaySelection.Single(nov10)))
        assertEquals(next, SelectionChange.To(next).resultingSelection(null))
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
