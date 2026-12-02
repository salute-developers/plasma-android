package com.sdds.compose.uikit.internal.grid

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Формы ячейки сетки для каждой роли выбора ([GridItemRole]).
 *
 * Считаются один раз на сетку ([gridCellShapes]) и передаются ячейкам ссылкой: роль знает
 * вызывающий код, а внутренний слой форму не выбирает — она приходит в [BaseGridCell]
 * готовой. Тот же набор переиспользуется там, где фон ячейки нужно обвести: обводка обязана
 * повторять форму фона, иначе вокруг середины диапазона окажется скруглённый прямоугольник.
 */
internal data class GridCellShapes(

    /**
     * Одиночный выбор — и заодно невыбранная ячейка: фон у неё прозрачен, но ripple и
     * обводка текущего дня следуют этой же форме.
     */
    val single: Shape,

    /** Начало диапазона: левые углы внешние, правые внутренние. */
    val start: Shape,

    /** Середина диапазона: без скруглений. */
    val middle: Shape,

    /** Конец диапазона: левые углы внутренние, правые внешние. */
    val end: Shape,
) {

    /** Форма ячейки с ролью [role]. */
    fun forRole(role: GridItemRole): Shape = when (role) {
        GridItemRole.None,
        GridItemRole.Single,
        -> single

        GridItemRole.RangeStart -> start
        GridItemRole.RangeMiddle -> middle
        GridItemRole.RangeEnd -> end
    }
}

/**
 * Собирает формы ячеек из внешней [externalShape] и внутренней [internalShape] форм стиля.
 *
 * Ячейки внутри диапазона скруглений не имеют вовсе: соседние ячейки должны сливаться в
 * сплошную плашку, а стык с ней у начала и конца остаётся прямым — поэтому внутренние углы
 * крайних ячеек берутся из [internalShape], которая в теме задаётся нулевой.
 */
internal fun gridCellShapes(
    externalShape: CornerBasedShape,
    internalShape: CornerBasedShape,
): GridCellShapes = GridCellShapes(
    single = externalShape,
    start = RoundedCornerShape(
        topStart = externalShape.topStart,
        topEnd = internalShape.topEnd,
        bottomStart = externalShape.bottomStart,
        bottomEnd = internalShape.bottomEnd,
    ),
    middle = RoundedCornerShape(0.dp),
    end = RoundedCornerShape(
        topStart = internalShape.topStart,
        topEnd = externalShape.topEnd,
        bottomStart = internalShape.bottomStart,
        bottomEnd = externalShape.bottomEnd,
    ),
)
