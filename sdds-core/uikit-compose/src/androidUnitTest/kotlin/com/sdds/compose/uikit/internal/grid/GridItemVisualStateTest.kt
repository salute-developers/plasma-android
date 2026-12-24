package com.sdds.compose.uikit.internal.grid

import com.sdds.compose.uikit.GridItemRole
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GridItemVisualStateTest {

    @Test
    fun `role None means cell is not selected`() {
        val state = GridItemVisualState(role = GridItemRole.None)
        assertFalse(state.selected)
    }

    @Test
    fun `every non-None role marks cell as selected`() {
        val selectedRoles = listOf(
            GridItemRole.Single,
            GridItemRole.RangeStart,
            GridItemRole.RangeMiddle,
            GridItemRole.RangeEnd,
        )
        selectedRoles.forEach { role ->
            assertTrue("role $role should be selected", GridItemVisualState(role = role).selected)
        }
    }

    @Test
    fun `out-of-period and current flags do not affect selection`() {
        val unselected = GridItemVisualState(
            role = GridItemRole.None,
            isOutOfPeriod = true,
            isCurrent = true,
        )
        assertFalse(unselected.selected)
    }
}
