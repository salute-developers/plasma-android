package com.sdds.compose.uikit

import com.sdds.compose.uikit.calendar.DayDate
import com.sdds.compose.uikit.internal.calendar.levelSwitchAnchor
import com.sdds.compose.uikit.internal.calendar.monthOrdinalOf
import com.sdds.compose.uikit.internal.calendar.periodPageKey
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Дата-якорь при смене уровня листания (design.md, Decision 17).
 *
 * Позиция после смены уровня пересчитывается по дате, и «начало показанного периода» годится ровно
 * до верхнего уровня: страница окна годов несёт только двенадцатилетний интервал, поэтому возврат к
 * уровням дней без сохранённой даты вёл бы в январь 2017-го вместо ноября 2026-го, с которого и
 * поднимались (спецификация: «Возврат с уровня возвращается к той же дате»). Здесь проверяется
 * выбор якоря: сам [com.sdds.compose.uikit.CalendarState] требует `PagerState`, а Compose UI-test в
 * модуле нет.
 */
class CalendarLevelAnchorTest {

    @Test
    fun `a level switch without memory starts at the beginning of the shown period`() {
        assertEquals(NOVEMBER_2026_FIRST_DAY, resolve(CalendarType.Days, dayPage(NOVEMBER_2026), null))
        assertEquals(DayDate(2026, 1, 1), resolve(CalendarType.Months, YEAR_2026, null))
    }

    @Test
    fun `a remembered day inside the shown page wins over its first day`() {
        val remembered = resolve(CalendarType.Months, YEAR_2026, NOVEMBER_2026_FIRST_DAY)
        assertEquals(NOVEMBER_2026_FIRST_DAY, remembered)
    }

    @Test
    fun `without memory the top level returns the first day of its window`() {
        assertEquals(DayDate(2017, 1, 1), resolve(CalendarType.Years, YEAR_WINDOW_OF_2026, null))
    }

    @Test
    fun `climbing up to years and back keeps the month the climb started from`() {
        var anchor = resolve(CalendarType.Days, dayPage(NOVEMBER_2026), null)
        anchor = resolve(CalendarType.Months, yearPage(anchor), anchor)
        anchor = resolve(CalendarType.Years, windowPage(anchor), anchor)

        assertEquals(NOVEMBER_2026_FIRST_DAY, anchor)
        assertEquals(dayPage(NOVEMBER_2026), dayPage(anchor))
    }

    @Test
    fun `a month the user swiped away is not revived on the way back`() {
        var anchor = resolve(CalendarType.Days, dayPage(DAY_DECEMBER_2026), NOVEMBER_2026_FIRST_DAY)
        assertEquals(DAY_DECEMBER_2026, anchor)

        anchor = resolve(CalendarType.Months, yearPage(anchor), anchor)
        anchor = resolve(CalendarType.Years, windowPage(anchor), anchor)

        assertEquals(DAY_DECEMBER_2026, anchor)
        assertEquals(dayPage(DAY_DECEMBER_2026), dayPage(anchor))
    }

    @Test
    fun `a month state returns the year it climbed from`() {
        var anchor = resolve(CalendarType.Months, YEAR_2026, null)
        anchor = resolve(CalendarType.Years, windowPage(anchor), anchor)

        assertEquals(DayDate(2026, 1, 1), anchor)
        assertEquals(YEAR_2026, yearPage(anchor))
    }

    @Test
    fun `a quarter state returns the year it climbed from`() {
        var anchor = resolve(CalendarType.Quarters, YEAR_2026, null)
        anchor = resolve(CalendarType.Years, windowPage(anchor), anchor)

        assertEquals(DayDate(2026, 1, 1), anchor)
        assertEquals(YEAR_2026, periodPageKey(monthOrdinalOf(anchor), CalendarType.Quarters))
    }

    private fun resolve(type: CalendarType, pageKey: Int, stored: DayDate?): DayDate =
        levelSwitchAnchor(type, pageKey, stored)

    private fun dayPage(date: DayDate): Int = periodPageKey(monthOrdinalOf(date), CalendarType.Days)

    private fun yearPage(date: DayDate): Int = periodPageKey(monthOrdinalOf(date), CalendarType.Months)

    private fun windowPage(date: DayDate): Int = periodPageKey(monthOrdinalOf(date), CalendarType.Years)

    private companion object {
        val NOVEMBER_2026: DayDate = DayDate(2026, 11, 19)
        val NOVEMBER_2026_FIRST_DAY: DayDate = DayDate(2026, 11, 1)
        val DAY_DECEMBER_2026: DayDate = DayDate(2026, 12, 1)
        val YEAR_2026: Int = 2026

        /** Номер окна из 12 лет, в котором лежит 2026-й: окна годов выровнены от года 1. */
        val YEAR_WINDOW_OF_2026: Int = periodPageKey(monthOrdinalOf(NOVEMBER_2026), CalendarType.Years)
    }
}
