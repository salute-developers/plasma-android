package com.sdds.compose.uikit

import androidx.compose.ui.graphics.Color
import com.sdds.compose.uikit.graphics.brush.asStatefulBrush
import com.sdds.compose.uikit.interactions.InteractiveState
import com.sdds.compose.uikit.interactions.ValueState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/**
 * Проверяет, что цвета ячейки разрешаются по состояниям согласно правилу специфичности,
 * включая ловушку равных по длине наборов: выбранный день не должен проиграть
 * «сегодняшнему» или «вне месяца» (см. design.md, Decision 9).
 *
 * Значения собираются здесь же, а не берутся из `CalendarGridColors.builder().build()`:
 * значения по умолчанию — fallback-плейсхолдеры без карты состояний (фирменные токены
 * подключает `theme-converter`), так что различие состояний на них непроверяемо — любой
 * набор вернул бы один и тот же шейдер. Разрешение задаёт `StatefulValue.indexOfStateSet`:
 * подходит только поднабор переданного набора, побеждает самый длинный, при равной длине —
 * первый объявленный. Отсюда порядок объявления ниже: `{Selected}` раньше `{Current}`
 * и `{OutOfPeriod}`.
 */
class CalendarGridColorsTest {

    private val colors: CalendarGridColors = CalendarGridColors.builder()
        .cellBackground(
            Color.Transparent.asStatefulBrush(
                setOf(InteractiveState.Selected) to Color.Blue,
                setOf(GridItemExtraState.Current) to Color.Green,
                setOf(GridItemExtraState.OutOfPeriod) to Color.Gray,
            ),
        )
        .cellTextColor(
            Color.Black.asStatefulBrush(
                setOf(InteractiveState.Selected) to Color.White,
                setOf(GridItemExtraState.Current) to Color.DarkGray,
                setOf(GridItemExtraState.OutOfPeriod) to Color.LightGray,
            ),
        )
        .build()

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
