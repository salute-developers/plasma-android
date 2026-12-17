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
 * Ширина ячейки считается делением ширины контейнера на [columns] с учётом зазоров, поэтому
 * все ячейки гарантированно равны (важно для стыковки фона диапазона). Если ширина не
 * ограничена, делить нечего: она берётся максимальной из intrinsic-ширин содержимого ячеек
 * при предложенной высоте, а горизонтальный зазор отбрасывается — колонки встают вплотную.
 * Отсюда требование к содержимому: оно обязано отвечать на intrinsic-измерения (обёртки вроде
 * `BoxWithConstraints` intrinsic'ов не имеют).
 *
 * Тем, откуда берётся высота рядов, управляет [rowsHeight]:
 * - [GridRowsHeight.ByContent] — высота ячейки собственная, высота ряда — максимальная в ряду,
 *   вся сетка равна высоте содержимого (но не меньше `constraints.minHeight`). В этом режиме
 *   сетка не забирает предложенное пространство у последующих детей контейнера: иначе первая же
 *   сетка в ограниченном по высоте [androidx.compose.foundation.layout.Column] съела бы место
 *   соседей — строка дней недели не оставила бы высоты пейджеру периодов.
 * - [GridRowsHeight.Stretched] — предложенная высота делится между рядами поровну и сетка
 *   занимает ровно её. Это нужно уровням периодов (design.md, Decision 16): высота календаря
 *   задана токеном, а размер ячейки — производная от остатка после хедера, который знает только
 *   раскладка. Режиму нужна ограниченная по высоте область; без ограничений по высоте делить
 *   нечего и он вырождается в [GridRowsHeight.ByContent] — отсюда требование ограниченной высоты
 *   в документации публичного [com.sdds.compose.uikit.CalendarGrid].
 *
 * Ячейка центрируется в ряду по вертикали; при растянутой высоте ряд и ячейка совпадают.
 *
 * Число рядов: в [GridRowsHeight.ByContent] — количеством ячеек ([content]) делением на
 * [columns] (месяц отдаёт 42 ячейки, годовой селектор — 12), в [GridRowsHeight.Stretched] —
 * большим из явного числа и числа, которое требует содержимое: короткое последнее окно годов
 * обязано сохранить полные ряды, иначе его ячейки оказались бы выше остальных.
 *
 * Внутренний примитив: реализуемость заменяема без влияния на публичный API
 * (design.md, Decision 10).
 *
 * @param columns Число колонок (для дней — 7, для месяцев и лет — 3, для четвертей — 2).
 * @param modifier Модификатор сетки.
 * @param horizontalGap Горизонтальный зазор между колонками.
 * @param verticalGap Вертикальный зазор между рядами.
 * @param rowsHeight Откуда берётся высота рядов.
 * @param content Ячейки сетки в порядке обхода: слева направо, сверху вниз.
 */
@Composable
internal fun GridCellsLayout(
    columns: Int,
    modifier: Modifier = Modifier,
    horizontalGap: Dp = 0.dp,
    verticalGap: Dp = 0.dp,
    rowsHeight: GridRowsHeight = GridRowsHeight.ByContent,
    content: @Composable () -> Unit,
) {
    val measurePolicy = remember(columns, horizontalGap, verticalGap, rowsHeight) {
        GridCellsMeasurePolicy(
            columns = columns,
            horizontalGap = horizontalGap,
            verticalGap = verticalGap,
            rowsHeight = rowsHeight,
        )
    }
    Layout(
        modifier = modifier,
        measurePolicy = measurePolicy,
        content = content,
    )
}

/**
 * Как [GridCellsLayout] получает высоту рядов.
 */
internal sealed interface GridRowsHeight {

    /**
     * Высота ряда — максимум по ячейкам ряда, высота сетки — по содержимому. Ничего из
     * предложенного пространства сетка не занимает, поэтому может стоять рядом с другими
     * детьми контейнера.
     */
    data object ByContent : GridRowsHeight

    /**
     * Предложенная высота делится между [rows] рядами поровну, а сетка занимает ровно её.
     *
     * Годы и месяцы крупнее дней не потому, что так задано стилем, а потому что на то же
     * окно приходится меньше рядов: делитель — число рядов типа (design.md, Decision 16).
     *
     * Без ограниченной высоты делить нечего, и режим целиком уступает место
     * [ByContent] — [rows] тогда игнорируется.
     *
     * @param rows Число рядов, на которые делить высоту.
     */
    data class Stretched(val rows: Int) : GridRowsHeight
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
 * Высота каждого из [rows] рядов, когда [availableHeight] делят между ними поровну (в
 * пикселях): сначала вычитаются зазоры, затем остаток от деления по одному пикселю
 * распределяется по верхним рядам. Пока высоты хватает на зазоры, сумма рядов вместе с ними
 * равна [availableHeight] — раскладке не нужно округлять размеры в dp, и ошибка округления не
 * накапливается от страницы к странице. Если зазоры съели всю высоту, ряды схлопываются в 0
 * (в минус они не уходят), и высота сетки равна одной только сумме зазоров — то есть больше
 * предложенной. Для календаря гап обязан быть нулевым (design.md, Decision 10), поэтому случай
 * недостижим у сетки дней и касается периодных сеток с ненулевым `verticalGap`.
 */
internal fun computeRowHeights(
    availableHeight: Int,
    rows: Int,
    verticalGap: Int,
): IntArray {
    require(rows > 0) { "rows должен быть больше 0, получен $rows" }
    val free = (availableHeight - verticalGap * (rows - 1).coerceAtLeast(0))
        .coerceAtLeast(0)
    val base = free / rows
    val remainder = free % rows
    return IntArray(rows) { row -> if (row < remainder) base + 1 else base }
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

private class GridCellsMeasurePolicy(
    private val columns: Int,
    private val horizontalGap: Dp,
    private val verticalGap: Dp,
    private val rowsHeight: GridRowsHeight,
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

        val contentRowCount = (measurables.size + columns - 1) / columns
        // Без ограниченной высоты делить нечего: режим молча уступает место высоте по контенту.
        val stretchedRows = (rowsHeight as? GridRowsHeight.Stretched)
            ?.rows?.coerceAtLeast(contentRowCount)
            ?.takeIf { constraints.hasBoundedHeight }
        val rowCount = stretchedRows ?: contentRowCount
        val stretchedHeights = stretchedRows?.let {
            computeRowHeights(constraints.maxHeight, it, verticalGapPx)
        }

        val cellConstraints = constraints.copy(minWidth = cellWidth, maxWidth = cellWidth, minHeight = 0)
        val placeables = measurables.mapIndexed { index, measurable ->
            val rowHeight = stretchedHeights?.get(rowOf(index, columns))
            val constraintsForCell = if (rowHeight != null) {
                // Растянутый ряд задаётся ячейке как min = max: фон и граница обязаны залить
                // весь слот, иначе «пилюля» диапазона не сомкнулась бы по высоте.
                cellConstraints.copy(minHeight = rowHeight, maxHeight = rowHeight)
            } else {
                cellConstraints
            }
            measurable.measure(constraintsForCell)
        }

        val rowHeights = stretchedHeights ?: IntArray(rowCount) { row ->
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
        // В ByContent высота берётся из содержимого, а не из constraints.maxHeight:
        // растянувшись на всё предложенное, сетка забрала бы её у соседей.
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

    // Натуральная ширина запрашивается через intrinsic'ы, а не пробным измерением: повторный
    // вызов measure() на том же Measurable в одном проходе раскладки роняет процесс
    // (IllegalStateException в MeasurePassDelegate.trackMeasurementByParent).
    private fun MeasureScope.looseCellWidth(
        measurables: List<Measurable>,
        constraints: Constraints,
    ): Int {
        val probeHeight = if (constraints.hasBoundedHeight) constraints.maxHeight else 0
        return measurables.maxOf { it.maxIntrinsicWidth(probeHeight) }.coerceAtLeast(0)
    }
}
