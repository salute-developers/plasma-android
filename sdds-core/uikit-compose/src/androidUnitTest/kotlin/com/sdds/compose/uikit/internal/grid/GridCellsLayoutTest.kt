package com.sdds.compose.uikit.internal.grid

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GridCellsLayoutTest {

    @Test
    fun `cell width divides available width evenly`() {
        assertEquals(40, computeCellWidth(availableWidth = 280, columns = 7, horizontalGap = 0))
    }

    @Test
    fun `gaps are subtracted before dividing`() {
        // 7 колонок → 6 зазоров по 4px = 24px; (280 - 24) / 7 = 36.5 → вниз = 36
        assertEquals(36, computeCellWidth(availableWidth = 280, columns = 7, horizontalGap = 4))
    }

    @Test
    fun `leftover pixels are not played between cells`() {
        // 13px, 3 колонки, зазор 1px: (13 - 2) / 3 = 3px на ячейку, сетка занимает 11px,
        // остаток 2px центрируется (по 1px слева и справа), а не разыгрывается между ячейками
        val cellWidth = computeCellWidth(availableWidth = 13, columns = 3, horizontalGap = 1)
        assertEquals(3, cellWidth)
        assertEquals(1, computeGridStartOffset(availableWidth = 13, cellWidth = 3, columns = 3, horizontalGap = 1))
    }

    @Test
    fun `grid start offset is zero when width is used fully`() {
        assertEquals(
            0,
            computeGridStartOffset(availableWidth = 280, cellWidth = 40, columns = 7, horizontalGap = 0),
        )
    }

    @Test
    fun `cell width is never negative when container is too narrow`() {
        assertEquals(0, computeCellWidth(availableWidth = 10, columns = 7, horizontalGap = 4))
    }

    @Test
    fun `rows and columns are derived from flat index`() {
        assertEquals(0 to 0, rowOf(0, COLUMNS) to columnOf(0, COLUMNS))
        assertEquals(0 to 6, rowOf(6, COLUMNS) to columnOf(6, COLUMNS))
        assertEquals(1 to 0, rowOf(7, COLUMNS) to columnOf(7, COLUMNS))
        // последняя ячейка календарного месяца (42 ячейки, 7 колонок) — последний ряд
        assertEquals(5 to 6, rowOf(41, COLUMNS) to columnOf(41, COLUMNS))
    }

    @Test
    fun `row count for a full month grid is six`() {
        val cells = 42
        assertEquals(6, (cells + COLUMNS - 1) / COLUMNS)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `zero columns is rejected`() {
        computeCellWidth(availableWidth = 100, columns = 0, horizontalGap = 0)
    }

    @Test
    fun `stretched rows use the whole height`() {
        val heights = computeRowHeights(availableHeight = 240, rows = 6, verticalGap = 0)
        assertEquals(listOf(40, 40, 40, 40, 40, 40), heights.toList())
    }

    @Test
    fun `gaps are subtracted before the height is divided`() {
        // 4 ряда → 3 зазора по 2px = 6px; (110 - 6) / 4 = 26px на ряд, вместе ровно 110px
        val heights = computeRowHeights(availableHeight = 110, rows = 4, verticalGap = 2)
        assertEquals(listOf(26, 26, 26, 26), heights.toList())
        assertEquals(110, heights.sum() + 2 * (heights.size - 1))
    }

    @Test
    fun `leftover pixels of the height go to the topmost rows`() {
        // 242px на 5 рядов: 48px + остаток 2px по одному верхним рядам, сумма ровно 242px
        val heights = computeRowHeights(availableHeight = 242, rows = 5, verticalGap = 0)
        assertEquals(listOf(49, 49, 48, 48, 48), heights.toList())
        assertEquals(242, heights.sum())
    }

    @Test
    fun `rows collapse to zero instead of going negative`() {
        // Зазоры съели всё место: ряды обнуляются, отрицательной высоты не бывает
        val heights = computeRowHeights(availableHeight = 10, rows = 6, verticalGap = 4)
        assertEquals(6, heights.size)
        assertTrue(heights.all { it == 0 })
    }

    @Test(expected = IllegalArgumentException::class)
    fun `zero rows are rejected`() {
        computeRowHeights(availableHeight = 100, rows = 0, verticalGap = 0)
    }

    private companion object {
        const val COLUMNS = 7
    }
}
