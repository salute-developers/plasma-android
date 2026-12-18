package com.sdds.compose.uikit

import com.sdds.compose.uikit.calendar.CalendarMonth
import com.sdds.compose.uikit.calendar.DayDate
import com.sdds.compose.uikit.calendar.DaySelection
import com.sdds.compose.uikit.internal.calendar.CalendarPeriod
import com.sdds.compose.uikit.internal.calendar.SelectionChange
import com.sdds.compose.uikit.internal.calendar.columnCount
import com.sdds.compose.uikit.internal.calendar.displayChain
import com.sdds.compose.uikit.internal.calendar.monthOrdinalOf
import com.sdds.compose.uikit.internal.calendar.monthPeriod
import com.sdds.compose.uikit.internal.calendar.nextSelection
import com.sdds.compose.uikit.internal.calendar.periodCellsOfPage
import com.sdds.compose.uikit.internal.calendar.periodOf
import com.sdds.compose.uikit.internal.calendar.periodPageCount
import com.sdds.compose.uikit.internal.calendar.periodPageKey
import com.sdds.compose.uikit.internal.calendar.periodPageStart
import com.sdds.compose.uikit.internal.calendar.quarterPeriod
import com.sdds.compose.uikit.internal.calendar.roleFor
import com.sdds.compose.uikit.internal.calendar.roleForPeriod
import com.sdds.compose.uikit.internal.calendar.rowCount
import com.sdds.compose.uikit.internal.calendar.yearPeriod
import com.sdds.compose.uikit.internal.calendar.yearWindowOf
import com.sdds.compose.uikit.internal.calendar.yearWindowStart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Арифметика периодов (чистая, без Compose): границы периода по типу, страницы типа поверх
 * месячного диапазона листания, доступность периода через пересечение с разрешением, роль
 * периода в выборе и переходы выбора по тапу в период.
 */
class CalendarPeriodTest {

    private val jan26 = DayDate(2026, 1, 15)
    private val feb26 = DayDate(2026, 2, 10)
    private val mar26 = DayDate(2026, 3, 20)
    private val dec26 = DayDate(2026, 12, 31)

    // Разрешение листания октябрь 2026 — февраль 2027: три месяца до границы и два за ней.
    private val allowed = DayDate(2026, 10, 1)..DayDate(2027, 2, 28)

    // region геометрия сеток

    @Test
    fun `each type knows its grid`() {
        assertEquals(6, CalendarType.Days.rowCount)
        assertEquals(7, CalendarType.Days.columnCount)
        assertEquals(4, CalendarType.Months.rowCount)
        assertEquals(3, CalendarType.Months.columnCount)
        assertEquals(2, CalendarType.Quarters.rowCount)
        assertEquals(2, CalendarType.Quarters.columnCount)
        assertEquals(4, CalendarType.Years.rowCount)
        assertEquals(3, CalendarType.Years.columnCount)
    }

    // endregion

    // region границы периода

    @Test
    fun `day period is the day itself`() {
        assertEquals(CalendarPeriod(jan26, jan26), periodOf(jan26, CalendarType.Days))
    }

    @Test
    fun `month period spans the whole month`() {
        val period = periodOf(feb26, CalendarType.Months)
        assertEquals(DayDate(2026, 2, 1), period.start)
        assertEquals(DayDate(2026, 2, 28), period.endInclusive)
    }

    @Test
    fun `february of a leap year ends on the 29th`() {
        assertEquals(DayDate(2024, 2, 29), monthPeriod(2024, 2).endInclusive)
        assertEquals(DayDate(2026, 2, 28), monthPeriod(2026, 2).endInclusive)
    }

    @Test
    fun `quarter period spans three months`() {
        val first = periodOf(mar26, CalendarType.Quarters)
        assertEquals(DayDate(2026, 1, 1), first.start)
        assertEquals(DayDate(2026, 3, 31), first.endInclusive)
        assertEquals(1, first.quarter)

        val fourth = quarterPeriod(2026, 4)
        assertEquals(DayDate(2026, 10, 1), fourth.start)
        assertEquals(DayDate(2026, 12, 31), fourth.endInclusive)
        assertEquals(4, fourth.quarter)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `quarter below one is rejected`() {
        quarterPeriod(2026, 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `quarter above four is rejected`() {
        quarterPeriod(2026, 5)
    }

    @Test
    fun `year period spans twelve months and stays inside supported dates`() {
        assertEquals(DayDate(2026, 1, 1), yearPeriod(2026).start)
        assertEquals(dec26, yearPeriod(2026).endInclusive)
        assertEquals(DayDate(9999, 12, 31), yearPeriod(9999).endInclusive)
    }

    @Test
    fun `day period belongs to every coarser period of its date`() {
        val date = DayDate(2026, 11, 19)
        assertTrue(periodOf(date, CalendarType.Months).contains(date))
        assertTrue(periodOf(date, CalendarType.Quarters).contains(date))
        assertTrue(periodOf(date, CalendarType.Years).contains(date))
    }

    // endregion

    // region страницы

    @Test
    fun `page keys grow with time and are dense`() {
        val oct = CalendarMonth.of(2026, 10).ordinal
        val feb = CalendarMonth.of(2027, 2).ordinal

        // Дни листают месяцами, месяцы и четверти — годами, годы — окнами.
        assertEquals(oct, periodPageKey(oct, CalendarType.Days))
        assertEquals(2026, periodPageKey(oct, CalendarType.Months))
        assertEquals(2026, periodPageKey(oct, CalendarType.Quarters))
        assertEquals(yearWindowOf(2026), periodPageKey(oct, CalendarType.Years))

        assertEquals(5, periodPageCount(CalendarType.Days, oct, feb))
        assertEquals(2, periodPageCount(CalendarType.Months, oct, feb))
        assertEquals(2, periodPageCount(CalendarType.Quarters, oct, feb))
    }

    @Test
    fun `a year window is aligned to twelve years from year one`() {
        assertEquals(2017, yearWindowStart(yearWindowOf(2026)))
        assertEquals(2017, yearWindowStart(yearWindowOf(2017)))
        assertEquals(2017, yearWindowStart(yearWindowOf(2028)))
        assertEquals(2029, yearWindowStart(yearWindowOf(2029)))
    }

    @Test
    fun `years page count ignores where the range is cut`() {
        // 2026 и 2027 лежат в одном окне 2017—2028, поэтому оно одно и то же при любом разрезе.
        val from2026 = CalendarMonth.of(2026, 10).ordinal
        val to2027 = CalendarMonth.of(2027, 2).ordinal
        val to2028 = CalendarMonth.of(2028, 12).ordinal
        val to2029 = CalendarMonth.of(2029, 1).ordinal

        assertEquals(1, periodPageCount(CalendarType.Years, from2026, to2027))
        assertEquals(1, periodPageCount(CalendarType.Years, from2026, to2028))
        assertEquals(2, periodPageCount(CalendarType.Years, from2026, to2029))
    }

    @Test
    fun `page of months covers the whole year regardless of the range`() {
        val cells = periodCellsOfPage(CalendarType.Months, 2026)
        assertEquals(12, cells.size)
        assertEquals(DayDate(2026, 1, 1), cells.first().start)
        assertEquals(DayDate(2026, 12, 31), cells.last().endInclusive)
    }

    @Test
    fun `page of quarters covers the whole year`() {
        val cells = periodCellsOfPage(CalendarType.Quarters, 2026)
        assertEquals(4, cells.size)
        assertEquals(listOf(1, 2, 3, 4), cells.map { it.quarter })
        assertEquals(DayDate(2026, 1, 1), cells.first().start)
        assertEquals(DayDate(2026, 12, 31), cells.last().endInclusive)
    }

    @Test
    fun `page of years holds twelve years`() {
        val cells = periodCellsOfPage(CalendarType.Years, yearWindowOf(2026))
        assertEquals(12, cells.size)
        assertEquals(2017, cells.first().year)
        assertEquals(2028, cells.last().year)
    }

    @Test
    fun `last years page stops at the supported dates instead of overflowing`() {
        val cells = periodCellsOfPage(CalendarType.Years, yearWindowOf(9999))
        assertEquals(listOf(9997, 9998, 9999), cells.map { it.year })
        assertEquals(DayDate(9999, 12, 31), cells.last().endInclusive)
    }

    @Test(expected = IllegalStateException::class)
    fun `days are not periods`() {
        periodCellsOfPage(CalendarType.Days, CalendarMonth.of(2026, 11).ordinal)
    }

    // endregion

    // region доступность периода

    @Test
    fun `period is available when it touches the allowed interval`() {
        assertTrue(monthPeriod(2026, 10).intersects(allowed))
        // Сентябрь 2026 — последний месяц перед разрешением: пересечения нет.
        assertFalse(monthPeriod(2026, 9).intersects(allowed))
        assertTrue(monthPeriod(2027, 2).intersects(allowed))
        assertFalse(monthPeriod(2027, 3).intersects(allowed))
    }

    @Test
    fun `a coarse period is available if any of its days is`() {
        // Разрешение начинается с середины месяца: сам месяц доступен целиком.
        val middleOfMonth = DayDate(2026, 10, 15)..DayDate(2026, 11, 2)
        assertTrue(monthPeriod(2026, 10).intersects(middleOfMonth))
        assertTrue(yearPeriod(2026).intersects(middleOfMonth))
        assertTrue(quarterPeriod(2026, 4).intersects(middleOfMonth))
    }

    @Test
    fun `a disabled day is found inside the period bounds`() {
        val february = monthPeriod(2026, 2)
        // Предикат — доступность: недоступный день это `false`. Границы включительны:
        // недоступные первый и последний день периода тоже находятся.
        assertTrue(february.containsDisabledDay { it != DayDate(2026, 2, 1) })
        assertTrue(february.containsDisabledDay { it != DayDate(2026, 2, 28) })
        assertTrue(february.containsDisabledDay { it != DayDate(2026, 2, 14) })
        // Недоступен только день за границами периода — внутри недоступных нет.
        assertFalse(february.containsDisabledDay { it != DayDate(2026, 1, 31) })
        assertFalse(february.containsDisabledDay { it != DayDate(2026, 3, 1) })
        assertFalse(february.containsDisabledDay { true })
    }

    @Test
    fun `a one-day period finds its own disabled day`() {
        assertTrue(periodOf(mar26, CalendarType.Days).containsDisabledDay { it != mar26 })
        // Тот же период, где единственный день доступен, недоступных дней не содержит.
        assertFalse(periodOf(mar26, CalendarType.Days).containsDisabledDay { it == mar26 })
    }

    // endregion

    // region роль периода в выборе

    @Test
    fun `no selection gives no role`() {
        assertEquals(GridItemRole.None, roleForPeriod(yearPeriod(2026), null))
    }

    @Test
    fun `single selection highlights exactly the period containing it`() {
        assertEquals(GridItemRole.Single, roleForPeriod(monthPeriod(2026, 3), DaySelection.Single(mar26)))
        assertEquals(GridItemRole.None, roleForPeriod(monthPeriod(2026, 2), DaySelection.Single(mar26)))
        assertEquals(GridItemRole.Single, roleForPeriod(yearPeriod(2026), DaySelection.Single(mar26)))
    }

    @Test
    fun `pending range shows its start as a single period`() {
        val pending = DaySelection.PendingRange(mar26)
        assertEquals(GridItemRole.Single, roleForPeriod(monthPeriod(2026, 3), pending))
        assertEquals(GridItemRole.None, roleForPeriod(monthPeriod(2026, 4), pending))
    }

    @Test
    fun `a range wholly inside one period stays single`() {
        val range = DaySelection.Range(DayDate(2026, 3, 5), DayDate(2026, 3, 20))
        assertEquals(GridItemRole.Single, roleForPeriod(monthPeriod(2026, 3), range))
        assertEquals(GridItemRole.None, roleForPeriod(monthPeriod(2026, 4), range))
    }

    @Test
    fun `a range paints start, middle and end over coarse periods`() {
        // Невыровненный выбор: границы интервала попадают внутрь месяцев, роли всё равно собираются.
        val range = DaySelection.Range(DayDate(2026, 1, 15), DayDate(2026, 4, 10))

        assertEquals(GridItemRole.RangeStart, roleForPeriod(monthPeriod(2026, 1), range))
        assertEquals(GridItemRole.RangeMiddle, roleForPeriod(monthPeriod(2026, 2), range))
        assertEquals(GridItemRole.RangeMiddle, roleForPeriod(monthPeriod(2026, 3), range))
        assertEquals(GridItemRole.RangeEnd, roleForPeriod(monthPeriod(2026, 4), range))
        assertEquals(GridItemRole.None, roleForPeriod(monthPeriod(2026, 5), range))
    }

    @Test
    fun `a range over quarters paints one quarter as middle`() {
        val range = DaySelection.Range(DayDate(2026, 1, 1), DayDate(2026, 12, 31))
        assertEquals(GridItemRole.RangeStart, roleForPeriod(quarterPeriod(2026, 1), range))
        assertEquals(GridItemRole.RangeMiddle, roleForPeriod(quarterPeriod(2026, 2), range))
        assertEquals(GridItemRole.RangeMiddle, roleForPeriod(quarterPeriod(2026, 3), range))
        assertEquals(GridItemRole.RangeEnd, roleForPeriod(quarterPeriod(2026, 4), range))
    }

    @Test
    fun `a range over years paints years between as middle`() {
        val range = DaySelection.Range(DayDate(2025, 6, 1), DayDate(2028, 3, 1))
        assertEquals(GridItemRole.RangeStart, roleForPeriod(yearPeriod(2025), range))
        assertEquals(GridItemRole.RangeMiddle, roleForPeriod(yearPeriod(2026), range))
        assertEquals(GridItemRole.RangeEnd, roleForPeriod(yearPeriod(2028), range))
        assertEquals(GridItemRole.None, roleForPeriod(yearPeriod(2029), range))
    }

    @Test
    fun `day roles keep matching the general rule`() {
        val range = DaySelection.Range(DayDate(2026, 3, 1), DayDate(2026, 3, 3))
        assertEquals(GridItemRole.RangeStart, roleFor(DayDate(2026, 3, 1), range))
        assertEquals(GridItemRole.RangeMiddle, roleFor(DayDate(2026, 3, 2), range))
        assertEquals(GridItemRole.RangeEnd, roleFor(DayDate(2026, 3, 3), range))
        assertEquals(GridItemRole.None, roleFor(DayDate(2026, 3, 4), range))
    }

    // endregion

    // region переходы выбора по тапу в период

    @Test
    fun `tap on a period selects its first day`() {
        val march = monthPeriod(2026, 3)
        assertEquals(
            SelectionChange.To(DaySelection.Single(DayDate(2026, 3, 1))),
            nextSelection(march, CalendarSelectionMode.Single, null),
        )
    }

    @Test
    fun `tap in none mode changes nothing`() {
        val march = monthPeriod(2026, 3)
        assertEquals(SelectionChange.Keep, nextSelection(march, CalendarSelectionMode.None, null))
        assertEquals(
            SelectionChange.Keep,
            nextSelection(march, CalendarSelectionMode.None, DaySelection.Single(mar26)),
        )
    }

    @Test
    fun `tap on the period holding the single selection clears it`() {
        // Выбрана середина марта: для сетки месяцев это тот же период, что март.
        val selected = DaySelection.Single(DayDate(2026, 3, 17))
        assertEquals(
            SelectionChange.Clear,
            nextSelection(monthPeriod(2026, 3), CalendarSelectionMode.Single, selected),
        )
    }

    @Test
    fun `tap on another period moves the single selection`() {
        val selected = DaySelection.Single(DayDate(2026, 3, 17))
        assertEquals(
            SelectionChange.To(DaySelection.Single(DayDate(2026, 4, 1))),
            nextSelection(monthPeriod(2026, 4), CalendarSelectionMode.Single, selected),
        )
    }

    @Test
    fun `tap on the quarter holding the single selection clears it`() {
        // Снятие привязано к попаданию дня в период, поэтому работает и на более крупном шаге.
        val selected = DaySelection.Single(DayDate(2026, 3, 17))
        assertEquals(
            SelectionChange.Clear,
            nextSelection(quarterPeriod(2026, 1), CalendarSelectionMode.Single, selected),
        )
    }

    @Test
    fun `second tap closes the range on the last day of the tapped period`() {
        val march = monthPeriod(2026, 3)
        val pending = DaySelection.PendingRange(DayDate(2026, 1, 1))
        assertEquals(
            SelectionChange.To(DaySelection.Range(DayDate(2026, 1, 1), DayDate(2026, 3, 31))),
            nextSelection(march, CalendarSelectionMode.Range, pending),
        )
    }

    @Test
    fun `tapping the same period twice gives a one-period range`() {
        val march = monthPeriod(2026, 3)
        val pending = DaySelection.PendingRange(DayDate(2026, 3, 1))
        assertEquals(SelectionChange.To(pending), nextSelection(march, CalendarSelectionMode.Range, null))
        assertEquals(
            SelectionChange.To(DaySelection.Range(DayDate(2026, 3, 1), DayDate(2026, 3, 31))),
            nextSelection(march, CalendarSelectionMode.Range, pending),
        )
    }

    @Test
    fun `tap before the pending start restarts the range`() {
        val january = monthPeriod(2026, 1)
        val pending = DaySelection.PendingRange(DayDate(2026, 3, 1))
        assertEquals(
            SelectionChange.To(DaySelection.PendingRange(DayDate(2026, 1, 1))),
            nextSelection(january, CalendarSelectionMode.Range, pending),
        )
    }

    @Test
    fun `single selection in range mode starts a new range`() {
        val april = monthPeriod(2026, 4)
        assertEquals(
            SelectionChange.To(DaySelection.PendingRange(DayDate(2026, 4, 1))),
            nextSelection(april, CalendarSelectionMode.Range, DaySelection.Single(mar26)),
        )
    }

    // endregion

    // region смена уровня

    @Test
    fun `a date maps to its month ordinal`() {
        // Тот же порядок, что у CalendarMonth.ordinal: год умножается на число месяцев в нём.
        assertEquals(2026 * MONTHS_PER_YEAR, monthOrdinalOf(DayDate(2026, 1, 1)))
        assertEquals(2026 * MONTHS_PER_YEAR + 10, monthOrdinalOf(DayDate(2026, 11, 19)))
        assertEquals(2026 * MONTHS_PER_YEAR + 11, monthOrdinalOf(dec26))
    }

    @Test
    fun `the page start is the inverse of the page key`() {
        val date = DayDate(2026, 11, 19)
        for (type in CalendarType.entries) {
            // Якорь смены уровня должен попадать ровно на ту страницу, что была показана.
            val key = periodPageKey(monthOrdinalOf(date), type)
            assertEquals(key, periodPageKey(monthOrdinalOf(periodPageStart(key, type)), type))
        }
    }

    @Test
    fun `a level page starts at its first period`() {
        val november = DayDate(2026, 11, 19)
        assertEquals(DayDate(2026, 1, 1), periodPageStart(2026, CalendarType.Months))
        assertEquals(DayDate(2026, 1, 1), periodPageStart(2026, CalendarType.Quarters))
        // Окно годов начинается не с кратного года: окна отсчитываются от года 1.
        assertEquals(DayDate(2017, 1, 1), periodPageStart(yearWindowOf(2026), CalendarType.Years))
        assertEquals(DayDate(2026, 11, 1), periodPageStart(monthOrdinalOf(november), CalendarType.Days))
    }

    @Test
    fun `the display chain ends at the window of years`() {
        assertEquals(
            listOf(CalendarType.Days, CalendarType.Months, CalendarType.Years),
            CalendarType.Days.displayChain(),
        )
        assertEquals(listOf(CalendarType.Months, CalendarType.Years), CalendarType.Months.displayChain())
        // Четверти доступны только как собственный тип — в путь из дней они не входят.
        assertEquals(listOf(CalendarType.Quarters, CalendarType.Years), CalendarType.Quarters.displayChain())
        assertEquals(listOf(CalendarType.Years), CalendarType.Years.displayChain())
    }

    // endregion
}

private const val MONTHS_PER_YEAR = 12
