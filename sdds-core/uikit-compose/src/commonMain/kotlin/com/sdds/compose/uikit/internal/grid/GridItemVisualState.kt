package com.sdds.compose.uikit.internal.grid

import com.sdds.compose.uikit.GridItemRole

/**
 * Логическое состояние ячейки сетки для [BaseGridCell].
 *
 * Описывает только роль ячейки и ничего не знает о её содержимом
 * (день, месяц, год и т.п.) — содержимое определяет публичный компонент.
 *
 * @property role Роль ячейки относительно текущего выбора.
 * @property isOutOfPeriod `true`, если значение ячейки принадлежит соседнему периоду
 * (например, день соседнего месяца в календаре). Публикуется как
 * [com.sdds.compose.uikit.GridItemExtraState.OutOfPeriod].
 * @property isCurrent `true`, если значение ячейки совпадает с текущим в своей
 * гранулярности (сегодняшний день / текущий месяц / текущий год). Публикуется как
 * [com.sdds.compose.uikit.GridItemExtraState.Current].
 */
internal data class GridItemVisualState(
    val role: GridItemRole = GridItemRole.None,
    val isOutOfPeriod: Boolean = false,
    val isCurrent: Boolean = false,
) {

    /** Ячейка участвует в выборе (одиночном или диапазоне). */
    val selected: Boolean
        get() = role != GridItemRole.None
}
