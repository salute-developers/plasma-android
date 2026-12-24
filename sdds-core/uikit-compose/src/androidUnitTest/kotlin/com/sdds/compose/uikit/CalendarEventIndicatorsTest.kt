package com.sdds.compose.uikit

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import com.sdds.compose.uikit.calendar.DEFAULT_CALENDAR_INDICATOR_LIMIT
import com.sdds.compose.uikit.calendar.visibleIndicators
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Сколько точек-индикаторов попадает на экран: лимит и порядок кистей. Лимит по умолчанию —
 * решение дизайна, а не вместимость ячейки (design.md, Decision 11/20).
 */
class CalendarEventIndicatorsTest {

    private val red = brush(Color.Red)
    private val green = brush(Color.Green)
    private val blue = brush(Color.Blue)
    private val yellow = brush(Color.Yellow)
    private val magenta = brush(Color.Magenta)

    @Test
    fun `day without events has no dots`() {
        assertEquals(emptyList<Color>(), colorsOf(visibleIndicators(emptyList())))
    }

    @Test
    fun `up to the limit brushes keep their order`() {
        assertEquals(listOf(Color.Red), colorsOf(visibleIndicators(listOf(red))))
        assertEquals(
            listOf(Color.Red, Color.Green),
            colorsOf(visibleIndicators(listOf(red, green))),
        )
        assertEquals(
            listOf(Color.Red, Color.Green, Color.Blue),
            colorsOf(visibleIndicators(listOf(red, green, blue))),
        )
    }

    @Test
    fun `brushes beyond the limit are dropped and first ones stay`() {
        val many = listOf(red, green, blue, yellow, magenta)
        assertEquals(
            listOf(Color.Red, Color.Green, Color.Blue),
            colorsOf(visibleIndicators(many)),
        )
    }

    @Test
    fun `limit is three dots`() {
        assertEquals(3, DEFAULT_CALENDAR_INDICATOR_LIMIT)
    }

    @Test
    fun `explicit limit overrides the design one`() {
        val many = listOf(red, green, blue, yellow, magenta)
        assertEquals(
            listOf(Color.Red, Color.Green, Color.Blue, Color.Yellow),
            colorsOf(visibleIndicators(many, limit = 4)),
        )
    }

    /**
     * Кисть рисует сама себя: две одинаковые кисти — две одинаковые точки, ни добавить, ни убрать
     * точку содержимому нечем.
     */
    @Test
    fun `equal brushes draw equal dots`() {
        val sameBrush = listOf(brush(Color.Red), brush(Color.Red))
        assertEquals(listOf(Color.Red, Color.Red), colorsOf(visibleIndicators(sameBrush)))
    }

    /** Цвета кистей: у точек сравниваем содержимое, а не экземпляры кистей. */
    private fun colorsOf(brushes: List<Brush>): List<Color> =
        brushes.map { (it as SolidColor).value }

    private fun brush(color: Color) = SolidColor(color)
}
