package com.sdds.compose.uikit

import com.sdds.compose.uikit.calendar.CalendarMonth
import com.sdds.compose.uikit.calendar.DayDate
import com.sdds.compose.uikit.calendar.DayOfWeek
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalendarMonthTest {

    @Test
    fun `any month always has forty two cells`() {
        val wrong = mutableListOf<String>()
        for (year in 2020..2031) {
            for (month in 1..12) {
                val calendarMonth = CalendarMonth.of(year, month)
                if (calendarMonth.days.size != CalendarMonth.CELL_COUNT) {
                    wrong += "$year-$month: ${calendarMonth.days.size}"
                }
                if (calendarMonth.monthLength != DayDate.daysInMonth(year, month)) {
                    wrong += "$year-$month: monthLength=${calendarMonth.monthLength}"
                }
                if (calendarMonth.leadingDaysCount + calendarMonth.monthLength + calendarMonth.trailingDaysCount !=
                    CalendarMonth.CELL_COUNT
                ) {
                    wrong += "$year-$month: хвосты не сходятся с размером сетки"
                }
            }
        }
        assertTrue("есть отклонения: $wrong", wrong.isEmpty())
    }

    @Test
    fun `first cell falls on the week start column`() {
        DayOfWeek.values().forEach { weekStartDay ->
            for (month in 1..12) {
                val calendarMonth = CalendarMonth.of(2026, month, weekStartDay)
                assertEquals(
                    "неделя с $weekStartDay, месяц $month",
                    weekStartDay,
                    calendarMonth.days.first().date.dayOfWeek,
                )
            }
        }
    }

    @Test
    fun `november 2026 begins on sunday so it is preceded by six october days`() {
        val november = CalendarMonth.of(2026, 11)

        assertEquals(6, november.leadingDaysCount)
        assertEquals(30, november.monthLength)
        assertEquals(DayDate(2026, 10, 26), november.days.first().date)
        assertTrue(november.days.first().isOutOfMonth)

        assertEquals(DayDate(2026, 11, 1), november.days[6].date)
        assertTrue(november.days[6].isInMonth)

        // последний день ноября — понедельник, поэтому сетка продолжается декабрем
        assertEquals(DayDate(2026, 11, 30), november.days[35].date)
        assertEquals(DayDate(2026, 12, 1), november.days[36].date)
        assertTrue(november.days[36].isOutOfMonth)
        assertEquals(6, november.trailingDaysCount)
    }

    @Test
    fun `week start on sunday leaves no leading tail for november 2026`() {
        val november = CalendarMonth.of(2026, 11, DayOfWeek.SUNDAY)

        assertEquals(0, november.leadingDaysCount)
        assertEquals(DayDate(2026, 11, 1), november.days.first().date)
        assertTrue(november.days.first().isInMonth)
    }

    @Test
    fun `tails come from neighbouring months and in month days are complete and ordered`() {
        for (month in 1..12) {
            val calendarMonth = CalendarMonth.of(2026, month)
            val inMonth = calendarMonth.days.filter { it.isInMonth }

            assertEquals(DayDate.daysInMonth(2026, month), inMonth.size)
            inMonth.forEachIndexed { index, day ->
                assertEquals(DayDate(2026, month, index + 1), day.date)
            }

            calendarMonth.days.take(calendarMonth.leadingDaysCount).forEach { day ->
                assertTrue("leading $day раньше первого дня месяца", day.date < calendarMonth.firstDay)
            }
            calendarMonth.days.takeLast(calendarMonth.trailingDaysCount).forEach { day ->
                assertTrue("trailing $day позже последнего дня месяца", day.date > inMonth.last().date)
            }
        }
    }

    @Test
    fun `cells are consecutive days`() {
        val november = CalendarMonth.of(2026, 11)
        november.days.zipWithNext().forEach { (previous, next) ->
            assertEquals(previous.date.nextDay(), next.date)
        }
    }

    @Test
    fun `leap february keeps twenty nine days inside the fixed grid`() {
        val leap = CalendarMonth.of(2024, 2)
        val plain = CalendarMonth.of(2023, 2)

        assertEquals(29, leap.monthLength)
        assertEquals(28, plain.monthLength)
        assertEquals(CalendarMonth.CELL_COUNT, leap.days.size)
        assertEquals(CalendarMonth.CELL_COUNT, plain.days.size)
        assertTrue(leap.days.any { it.date == DayDate(2024, 2, 29) && it.isInMonth })
        assertTrue(plain.days.none { it.date.month == 2 && it.date.dayOfMonth == 29 })
    }

    @Test
    fun `month arithmetic crosses year borders`() {
        val december = CalendarMonth.of(2026, 12)
        val january = CalendarMonth.of(2027, 1)

        assertEquals(january, december.nextMonth())
        assertEquals(december, january.previousMonth())
        assertEquals(december.plusMonths(12), CalendarMonth.of(2027, 12))
        assertEquals(december.ordinal + 1, january.ordinal)
        assertEquals(
            CalendarMonth.CELL_COUNT,
            december.plusMonths(-1).days.size,
        )
    }

    @Test
    fun `week days row follows week start`() {
        assertEquals(
            listOf(
                DayOfWeek.MONDAY,
                DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY,
                DayOfWeek.FRIDAY,
                DayOfWeek.SATURDAY,
                DayOfWeek.SUNDAY,
            ),
            CalendarMonth.of(2026, 11).weekDays,
        )
        assertEquals(
            DayOfWeek.SUNDAY,
            CalendarMonth.of(2026, 11, DayOfWeek.SUNDAY).weekDays.first(),
        )
    }

    @Test
    fun `months are equal by their period and week start`() {
        assertEquals(CalendarMonth.of(2026, 11), CalendarMonth.of(2026, 11))
        assertEquals(CalendarMonth.of(2026, 11).hashCode(), CalendarMonth.of(2026, 11).hashCode())
        assertNotEquals(CalendarMonth.of(2026, 11), CalendarMonth.of(2026, 12))
        assertNotEquals(CalendarMonth.of(2026, 11), CalendarMonth.of(2026, 11, DayOfWeek.SUNDAY))
    }

    @Test
    fun `fromOrdinal is inverse of ordinal`() {
        for (year in listOf(2025, 2026, 2027)) {
            for (monthNumber in 1..12) {
                val original = CalendarMonth.of(year, monthNumber)
                assertEquals(original, CalendarMonth.fromOrdinal(original.ordinal))
            }
        }
        assertEquals(
            CalendarMonth.of(2026, 11, DayOfWeek.SUNDAY),
            CalendarMonth.fromOrdinal(CalendarMonth.of(2026, 11, DayOfWeek.SUNDAY).ordinal, DayOfWeek.SUNDAY),
        )
    }

    @Test
    fun `months compare chronologically and form ranges`() {
        val october = CalendarMonth.of(2026, 10)
        val november = CalendarMonth.of(2026, 11)
        val january = CalendarMonth.of(2027, 1)

        assertTrue(october < november)
        assertTrue(november < january)
        // weekStartDay на порядок не влияет: range строится по периоду
        assertTrue(CalendarMonth.of(2026, 10, DayOfWeek.SUNDAY) in october..january)
        assertTrue(november in october..january)
        assertFalse(january in october..CalendarMonth.of(2026, 12))
    }
}
