package com.sdds.compose.uikit.internal.grid

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Геометрия равномерной сетки `columns × N` для [BaseGridCell].
 *
 * Ширина ячейки считается делением ширины контейнера на [columns] с учётом зазоров,
 * поэтому все ячейки гарантированно равны (важно для стыковки фона диапазона).
 * Высота ячейки — собственная (её задаёт контент/модификатор ячейки), высота ряда —
 * максимальная в ряду, ячейка центрируется в ряду по вертикали.
 *
 * По высоте сетка **не** растягивается на предложенное пространство: она сообщает высоту
 * содержимого (но не меньше `constraints.minHeight`). Иначе в контейнере с ограниченной
 * высотой — например в [androidx.compose.foundation.layout.Column] карточки — первая же
 * сетка забрала бы всё свободное место у последующих детей.
 *
 * Число рядов определяется количеством вложенных composable ([content]) делением на
 * [columns] — явный параметр рядов не нужен: месяц отдаёт 42 ячейки, годовой селектор — 12
 * и т.д. Равномерная высота страниц календаря при этом обеспечивается тем, что месяц
 * всегда содержит ровно 42 ячейки (design.md, Decision 4), а не растягиванием сетки.
 *
 * Внутренний примитив: реализуемость заменяема без влияния на публичный API
 * (design.md, Decision 10).
 *
 * @param columns Число колонок (для календаря — 7).
 * @param modifier Модификатор сетки.
 * @param horizontalGap Горизонтальный зазор между колонками.
 * @param verticalGap Вертикальный зазор между рядами.
 * @param content Ячейки сетки в порядке обхода: слева направо, сверху вниз.
 */
@Composable
internal fun GridCellsLayout(
    columns: Int,
    modifier: Modifier = Modifier,
    horizontalGap: Dp = 0.dp,
    verticalGap: Dp = 0.dp,
    content: @Composable () -> Unit,
) {
    val measurePolicy = remember(columns, horizontalGap, verticalGap) {
        GridCellsMeasurePolicy(
            columns = columns,
            horizontalGap = horizontalGap,
            verticalGap = verticalGap,
        )
    }
    Layout(
        modifier = modifier,
        measurePolicy = measurePolicy,
        content = content,
    )
}

/**
 * Ширина одной ячейки при [availableWidth] контейнера, [columns] колонках и зазоре
 * [horizontalGap] (в пикселях). Округление вниз: лишние пиксели не разыгрываются между
 * ячейками, а выносятся за сетку — иначе ячейки стали бы разного размера.
 */
internal fun computeCellWidth(
    availableWidth: Int,
    columns: Int,
    horizontalGap: Int,
): Int {
    require(columns > 0) { "columns должен быть больше 0, получен $columns" }
    val gaps = horizontalGap * (columns - 1).coerceAtLeast(0)
    return (availableWidth - gaps).coerceAtLeast(0) / columns
}

/**
 * Отступ сетки слева: неиспользованный остаток ширины центрирует сетку в контейнере,
 * не нарушая равенства ячеек.
 */
internal fun computeGridStartOffset(
    availableWidth: Int,
    cellWidth: Int,
    columns: Int,
    horizontalGap: Int,
): Int {
    val gridWidth = cellWidth * columns + horizontalGap * (columns - 1).coerceAtLeast(0)
    return (availableWidth - gridWidth).coerceAtLeast(0) / 2
}

/** Индекс ряда ячейки с позицией [index] в сетке с [columns] колонками. */
internal fun rowOf(
    index: Int,
    columns: Int,
): Int = index / columns

/** Индекс колонки ячейки с позицией [index] в сетке с [columns] колонками. */
internal fun columnOf(
    index: Int,
    columns: Int,
): Int = index % columns

/**
 * Высота сетки из [rows] рядов, где каждый ряд занят ячейками высотой [cellHeight],
 * а ряды разделены зазором [verticalGap] — зеркало той высоты, которую отдаёт
 * [GridCellsLayout] при неизменной высоте ячеек.
 *
 * Нужна там, где высота сетки должна быть известна **до** измерения: вьюпорт пейджера
 * периодов ([PeriodPager]) по контенту высоту не считает.
 */
internal fun computeGridHeight(
    rows: Int,
    cellHeight: Dp,
    verticalGap: Dp,
): Dp {
    require(rows > 0) { "rows должен быть больше 0, получен $rows" }
    return cellHeight * rows + verticalGap * (rows - 1).coerceAtLeast(0)
}

private class GridCellsMeasurePolicy(
    private val columns: Int,
    private val horizontalGap: Dp,
    private val verticalGap: Dp,
) : MeasurePolicy {

    override fun MeasureScope.measure(
        measurables: List<Measurable>,
        constraints: Constraints,
    ): MeasureResult {
        if (measurables.isEmpty()) {
            return layout(width = constraints.minWidth, height = constraints.minHeight) {}
        }

        val horizontalGapPx = if (constraints.hasBoundedWidth) horizontalGap.roundToPx() else 0
        val verticalGapPx = verticalGap.roundToPx()

        val cellWidth = if (constraints.hasBoundedWidth) {
            computeCellWidth(constraints.maxWidth, columns, horizontalGapPx)
        } else {
            looseCellWidth(measurables, constraints)
        }

        val cellConstraints = constraints.copy(minWidth = cellWidth, maxWidth = cellWidth, minHeight = 0)
        val placeables = measurables.map { it.measure(cellConstraints) }

        val rowCount = (placeables.size + columns - 1) / columns
        val rowHeights = IntArray(rowCount) { row ->
            (0 until columns)
                .mapNotNull { column -> placeables.getOrNull(row * columns + column)?.height }
                .maxOrNull()
                ?: 0
        }
        val gridHeight = rowHeights.sum() + verticalGapPx * (rowCount - 1).coerceAtLeast(0)

        val width = if (constraints.hasBoundedWidth) {
            constraints.maxWidth
        } else {
            (cellWidth * columns + horizontalGapPx * (columns - 1).coerceAtLeast(0))
                .coerceAtLeast(constraints.minWidth)
        }
        // Высота берётся из содержимого, а не из constraints.maxHeight: растянувшись на всю
        // предложенную высоту, сетка забрала бы её у соседей — строка дней недели в
        // ограниченном по высоте Column не оставила бы места пейджеру периодов.
        val height = gridHeight.coerceAtLeast(constraints.minHeight)
        val startX = computeGridStartOffset(width, cellWidth, columns, horizontalGapPx)
        val rowOffsets = IntArray(rowCount)
        for (row in 1 until rowCount) {
            rowOffsets[row] = rowOffsets[row - 1] + rowHeights[row - 1] + verticalGapPx
        }
        val gridTop = (height - gridHeight).coerceAtLeast(0) / 2

        return layout(width, height) {
            placeables.forEachIndexed { index, placeable ->
                val row = rowOf(index, columns)
                val column = columnOf(index, columns)
                placeable.placeRelative(
                    x = startX + column * (cellWidth + horizontalGapPx),
                    y = gridTop + rowOffsets[row] + (rowHeights[row] - placeable.height) / 2,
                )
            }
        }
    }

    private fun MeasureScope.looseCellWidth(
        measurables: List<Measurable>,
        constraints: Constraints,
    ): Int {
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        return measurables.maxOf { it.measure(loose).width }
    }
}
