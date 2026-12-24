package com.sdds.compose.uikit.calendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Кодирование якоря возврата в снимок — [encodeAnchorDay] и [decodeAnchorDay].
 *
 * Якорь лежит в снимке одним числом, и возврат с уровня перечитывает его при каждом подъёме,
 * поэтому неверно выделенный разряд не остаётся единичной ошибкой: испорченная дата сохраняется
 * обратно и смещается ещё раз на следующем чтении. Ошибка при этом выглядит как годная дата, так
 * что ни падение, ни проверка нескольких дат её не дают — перебором закрыт весь поддерживаемый
 * диапазон. Первое и последнее число месяца берут все месяцы всех годов (сдвиг разряда зависит от
 * года и месяца) и все варианты длины месяца, включая `29.02` високосного года.
 */
class AnchorDayCodeTest {

    @Test
    fun `every month of every supported year survives the round trip`() {
        val lost = mutableListOf<String>()
        for (year in MIN_YEAR..MAX_YEAR) {
            for (month in 1..MONTHS_IN_YEAR) {
                keepOrFail(DayDate(year, month, 1), lost)
                keepOrFail(DayDate(year, month, DayDate.daysInMonth(year, month)), lost)
            }
        }

        assertTrue(
            "Кодирование потеряло ${lost.size} дат из $TOTAL_CASES, первые $REPORT_LIMIT: ${lost.take(REPORT_LIMIT)}",
            lost.isEmpty(),
        )
    }

    @Test
    fun `the extracted month does not drift with the year`() {
        // Прежняя формула брала `% 12` от `ГГГГММ`, то есть от числа, куда входит год: ноябрь
        // 2026-го читался мартом, а декабрь года кратного трём давал месяц 0 — якорь терялся целиком.
        assertEquals(DayDate(2026, 11, 19), roundTrip(DayDate(2026, 11, 19)))
        assertEquals(DayDate(2025, 12, 31), roundTrip(DayDate(2025, 12, 31)))
        assertEquals(DayDate(2024, 12, 1), roundTrip(DayDate(2024, 12, 1)))
        assertEquals(DayDate(MIN_YEAR, 12, 31), roundTrip(DayDate(MIN_YEAR, 12, 31)))
        assertEquals(DayDate(MAX_YEAR, 12, 31), roundTrip(DayDate(MAX_YEAR, 12, 31)))
    }

    @Test
    fun `no anchor comes back as no anchor`() {
        assertNull(decodeAnchorDay(encodeAnchorDay(null)))
        assertNull(decodeAnchorDay(NO_ANCHOR_CODE))
    }

    @Test
    fun `a corrupted snapshot never becomes a date`() {
        // Снимок — граница доверия: значение могло остаться от прежней кодировки или испортиться.
        val codes = listOf(
            NO_ANCHOR_CODE,
            -1,
            YEAR_BEYOND_INT_OF_SUPPORT,
            Int.MAX_VALUE,
            2026_00_19, // месяц 0
            2026_11_00, // день 0
            2026_02_30, // такого дня в месяце нет
            2025_02_29, // год не високосный
        )

        codes.forEach { code -> assertNull("$code вернулся датой", decodeAnchorDay(code)) }
    }

    private fun roundTrip(date: DayDate): DayDate? = decodeAnchorDay(encodeAnchorDay(date))

    /** Годная дата обязана вернуться собой; промахи собираются, чтобы отчёт назвал конкретные. */
    private fun keepOrFail(
        date: DayDate,
        lost: MutableList<String>,
    ) {
        if (roundTrip(date) != date) {
            lost += date.toString()
        }
    }

    private companion object {
        /** Зеркалит `MIN_SUPPORTED_YEAR`/`MAX_SUPPORTED_YEAR` состояния — те приватные. */
        const val MIN_YEAR = 1
        const val MAX_YEAR = 9_999
        const val MONTHS_IN_YEAR = 12

        /** «Якоря нет»: настоящее значение заведомо больше нуля, см. `NO_ANCHOR_DAY`. */
        const val NO_ANCHOR_CODE = 0

        /** Год далеко за границами поддержки, но ещё помещается в `Int` при весе года 10⁴. */
        const val YEAR_BEYOND_INT_OF_SUPPORT = 1_000_001_231

        const val TOTAL_CASES = 2 * MAX_YEAR * MONTHS_IN_YEAR
        const val REPORT_LIMIT = 12
    }
}
