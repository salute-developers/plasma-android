package com.sdds.compose.uikit

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.sdds.compose.uikit.internal.grid.GridItemRole
import com.sdds.compose.uikit.internal.grid.gridCellShapes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

/**
 * Формы ячеек по роли выбора: какие углы крайних ячеек диапазона берутся из внешней формы,
 * какие из внутренней, и что середина диапазона скруглений не имеет.
 */
class GridCellShapesTest {

    // Внутренняя форма заведомо не нулевая: иначе «взяли внутреннюю форму» неотличимо от
    // «обнулили углы».
    private val external = RoundedCornerShape(16.dp)
    private val internal = RoundedCornerShape(4.dp)
    private val shapes = gridCellShapes(external, internal)

    private val size = Size(100f, 100f)
    private val density = Density(1f)

    @Test
    fun `single cell keeps every external corner`() {
        assertEquals(listOf(16f, 16f, 16f, 16f), cornerRadii(shapes.single))
    }

    @Test
    fun `range start keeps external left corners and takes right corners from internal`() {
        assertEquals(listOf(16f, 4f, 16f, 4f), cornerRadii(shapes.start))
    }

    @Test
    fun `range end mirrors its start`() {
        assertEquals(listOf(4f, 16f, 4f, 16f), cornerRadii(shapes.end))
    }

    @Test
    fun `range middle has no rounding whatever internal shape is`() {
        assertEquals(listOf(0f, 0f, 0f, 0f), cornerRadii(shapes.middle))
    }

    @Test
    fun `role picks matching shape from the set`() {
        assertSame(shapes.single, shapes.forRole(GridItemRole.None))
        assertSame(shapes.single, shapes.forRole(GridItemRole.Single))
        assertSame(shapes.start, shapes.forRole(GridItemRole.RangeStart))
        assertSame(shapes.middle, shapes.forRole(GridItemRole.RangeMiddle))
        assertSame(shapes.end, shapes.forRole(GridItemRole.RangeEnd))
    }

    /** Радиусы углов формы в пикселях: `[topStart, topEnd, bottomStart, bottomEnd]`. */
    private fun cornerRadii(shape: Shape): List<Float> {
        val corners = (shape as CornerBasedShape).let {
            listOf(it.topStart, it.topEnd, it.bottomStart, it.bottomEnd)
        }
        return corners.map { it.toPx(size, density) }
    }
}
