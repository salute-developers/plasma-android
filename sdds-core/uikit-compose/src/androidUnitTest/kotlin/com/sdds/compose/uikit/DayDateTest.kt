package com.sdds.compose.uikit

import com.sdds.compose.uikit.calendar.DayDate
import com.sdds.compose.uikit.calendar.DayOfWeek
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DayDateTest {

    @Test
    fun `day of week matches known anchors`() {
        assertEquals(DayOfWeek.THURSDAY, DayDate(1970, 1, 1).dayOfWeek)
        assertEquals(DayOfWeek.SATURDAY, DayDate(2000, 1, 1).dayOfWeek)
        assertEquals(DayOfWeek.THURSDAY, DayDate(2026, 11, 19).dayOfWeek)
        assertEquals(DayOfWeek.THURSDAY, DayDate(2026, 10, 1).dayOfWeek)
        assertEquals(DayOfWeek.SUNDAY, DayDate(2026, 11, 1).dayOfWeek)
    }

    @Test
    fun `leap years follow gregorian rules`() {
        assertTrue(DayDate.isLeapYear(2024))
        assertFalse(DayDate.isLeapYear(2023))
        assertFalse(DayDate.isLeapYear(1900))
        assertTrue(DayDate.isLeapYear(2000))
    }

    @Test
    fun `days in month`() {
        assertEquals(29, DayDate.daysInMonth(2024, 2))
        assertEquals(28, DayDate.daysInMonth(2023, 2))
        assertEquals(30, DayDate.daysInMonth(2026, 4))
        assertEquals(31, DayDate.daysInMonth(2026, 12))
    }

    @Test
    fun `lengthOfMonth uses the date own month`() {
        assertEquals(29, DayDate(2024, 2, 1).lengthOfMonth)
        assertEquals(28, DayDate(2023, 2, 28).lengthOfMonth)
    }

    @Test
    fun `plus days crosses month and year borders`() {
        assertEquals(DayDate(2026, 12, 1), DayDate(2026, 11, 30).plusDays(1))
        assertEquals(DayDate(2027, 1, 1), DayDate(2026, 12, 31).plusDays(1))
        assertEquals(DayDate(2026, 12, 31), DayDate(2027, 1, 1).plusDays(-1))
        assertEquals(DayDate(2026, 2, 28), DayDate(2026, 3, 1).plusDays(-1))
        assertEquals(DayDate(2024, 2, 29), DayDate(2024, 2, 28).plusDays(1))
        assertEquals(DayDate(2026, 3, 1), DayDate(2026, 2, 28).plusDays(1))
    }

    @Test
    fun `plus days over long range stays consistent`() {
        val start = DayDate(2026, 1, 1)
        assertEquals(DayDate(2026, 12, 31), start.plusDays(364))
        assertEquals(start, start.plusDays(365).plusDays(-365))
    }

    @Test
    fun `dates compare chronologically`() {
        assertTrue(DayDate(2026, 11, 1) < DayDate(2026, 11, 2))
        assertTrue(DayDate(2026, 12, 31) < DayDate(2027, 1, 1))
        assertTrue(DayDate(2027, 1, 1) > DayDate(2026, 12, 31))
        assertEquals(0, DayDate(2026, 11, 1).compareTo(DayDate(2026, 11, 1)))
    }

    @Test
    fun `firstOfMonth is the first day`() {
        assertEquals(DayDate(2026, 11, 1), DayDate.firstOfMonth(2026, 11))
    }

    @Test
    fun `toString is iso like with leading zeros`() {
        assertEquals("2026-11-03", DayDate(2026, 11, 3).toString())
        assertEquals("2026-01-09", DayDate(2026, 1, 9).toString())
    }

    @Test(expected = IllegalArgumentException::class)
    fun `february 29 is rejected in non leap year`() {
        DayDate(2023, 2, 29)
    }

    @Test
    fun `february 29 is accepted in leap year`() {
        assertEquals(29, DayDate(2024, 2, 29).dayOfMonth)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `april 31 is rejected`() {
        DayDate(2026, 4, 31)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `month out of range is rejected`() {
        DayDate(2026, 13, 1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `year out of range is rejected`() {
        DayDate(0, 1, 1)
    }
}
