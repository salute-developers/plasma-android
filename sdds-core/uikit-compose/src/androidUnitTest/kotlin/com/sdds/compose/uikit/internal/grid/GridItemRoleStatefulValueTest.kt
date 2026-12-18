package com.sdds.compose.uikit.internal.grid

import com.sdds.compose.uikit.GridItemExtraState
import com.sdds.compose.uikit.GridItemRole
import com.sdds.compose.uikit.interactions.InteractiveState
import com.sdds.compose.uikit.interactions.ValueState
import com.sdds.compose.uikit.interactions.asStatefulValue
import org.junit.Assert.assertEquals
import org.junit.Test

class GridItemRoleStatefulValueTest {

    private val normal = "normal"
    private val single = "single"
    private val selected = "selected"
    private val rangeMiddle = "rangeMiddle"
    private val rangeMiddleOutOfPeriod = "rangeMiddleOutOfPeriod"
    private val hovered = "hovered"
    private val singleHovered = "singleHovered"

    private val value = normal.asStatefulValue(
        setOf(GridItemRole.Single) to single,
        setOf(GridItemRole.RangeMiddle) to rangeMiddle,
        setOf(GridItemRole.RangeMiddle, GridItemExtraState.OutOfPeriod) to rangeMiddleOutOfPeriod,
        setOf(GridItemExtraState.Current) to hovered,
        setOf(GridItemRole.Single, GridItemExtraState.Current) to singleHovered,
    )

    @Test
    fun `role None resolves to default value`() {
        assertEquals(normal, value.getValue(setOf(GridItemRole.None)))
    }

    @Test
    fun `role resolves to its value`() {
        assertEquals(single, value.getValue(setOf(GridItemRole.Single)))
        assertEquals(rangeMiddle, value.getValue(setOf(GridItemRole.RangeMiddle)))
    }

    @Test
    fun `combined state set wins over shorter one`() {
        val states = setOf(GridItemRole.RangeMiddle, GridItemExtraState.OutOfPeriod)
        assertEquals(rangeMiddleOutOfPeriod, value.getValue(states))
    }

    @Test
    fun `longest matching set wins`() {
        val states = setOf(GridItemRole.Single, GridItemExtraState.Current)
        assertEquals(singleHovered, value.getValue(states))
    }

    @Test
    fun `Selected published via Modifier selection is resolvable as a state key`() {
        val stateful = normal.asStatefulValue(
            setOf(InteractiveState.Selected) to selected,
            setOf(GridItemRole.RangeMiddle, InteractiveState.Selected) to rangeMiddle,
        )
        // одиночный выбор: роль не из диапазона, совпадает только {Selected}
        val singleCell = setOf<ValueState>(GridItemRole.Single, InteractiveState.Selected)
        assertEquals(selected, stateful.getValue(singleCell))

        // середина диапазона: набор из двух состояний приоритетнее {Selected}
        val rangeCell = setOf<ValueState>(GridItemRole.RangeMiddle, InteractiveState.Selected)
        assertEquals(rangeMiddle, stateful.getValue(rangeCell))
    }

    @Test
    fun `equally sized state sets resolve to the first declared`() {
        val stateful = normal.asStatefulValue(
            setOf(InteractiveState.Selected) to selected,
            setOf(GridItemRole.RangeMiddle) to rangeMiddle,
        )
        // Оба набора совпадают по одному элементу и равны по размеру → берётся объявленный
        // первым. Любую роль диапазона в стиле нужно объявлять вместе с Selected
        // ({RangeMiddle, Selected}), иначе она проигрывает generic {Selected}.
        val rangeCell = setOf<ValueState>(GridItemRole.RangeMiddle, InteractiveState.Selected)
        assertEquals(selected, stateful.getValue(rangeCell))
    }
}
