package com.sdds.compose.uikit

import com.sdds.compose.uikit.interactions.InteractiveState
import com.sdds.compose.uikit.interactions.ValueState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/**
 * Проверяет, что дефолтный [CalendarGridColors] корректно разрешает состояния ячейки,
 * включая ловушку равных по длине наборов: выбранный день не должен проиграть
 * «сегодняшнему» или «вне месяца» (см. design.md, Decision 9).
 */
class CalendarGridColorsTest {

    private val colors = CalendarGridColors.builder().build()

    @Test
    fun `selected day differs from ordinary day`() {
        val ordinary = colors.cellBackground.getValue(emptySet())
        val selected = colors.cellBackground.getValue(setOf(InteractiveState.Selected))
        assertNotEquals(ordinary, selected)
    }

    @Test
    fun `selected number color wins over current when equally specific`() {
        // {Selected} и {Current} равны по длине; Selected объявлен первым → побеждает.
        val selectedOnly = colors.cellTextColor.getValue(setOf(InteractiveState.Selected))
        val selectedAndCurrent = colors.cellTextColor.getValue(
            setOf(InteractiveState.Selected, GridItemExtraState.Current),
        )
        val currentOnly = colors.cellTextColor.getValue(setOf<GridItemExtraState>(GridItemExtraState.Current))

        assertEquals(selectedOnly, selectedAndCurrent)
        assertNotEquals(selectedOnly, currentOnly)
    }

    @Test
    fun `out of period number color differs from ordinary`() {
        val ordinary = colors.cellTextColor.getValue(emptySet())
        val outOfPeriod = colors.cellTextColor.getValue(setOf(GridItemExtraState.OutOfPeriod))
        assertNotEquals(ordinary, outOfPeriod)
    }

    @Test
    fun `selected wins over out of period for number and background`() {
        val selected = setOf<ValueState>(InteractiveState.Selected)
        val selectedAndOutOf = setOf<ValueState>(InteractiveState.Selected, GridItemExtraState.OutOfPeriod)
        assertEquals(
            colors.cellTextColor.getValue(selected),
            colors.cellTextColor.getValue(selectedAndOutOf),
        )
        assertEquals(
            colors.cellBackground.getValue(selected),
            colors.cellBackground.getValue(selectedAndOutOf),
        )
    }
}
