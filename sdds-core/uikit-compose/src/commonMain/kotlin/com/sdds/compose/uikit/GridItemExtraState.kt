package com.sdds.compose.uikit

import com.sdds.api.info.compose.ApiStateSet
import com.sdds.compose.uikit.interactions.ValueState

/**
 * Состояния ячейки сетки, независимые от её выбора.
 *
 * [ValueState] для разрешения [com.sdds.compose.uikit.interactions.StatefulValue] в стилях:
 * бренд может задать отдельное значение, например, для дня из соседнего месяца
 * (`{OutOfPeriod}`) или для сегодняшнего дня (`{Current}`), комбинируя их с выбором
 * (`{Current, Selected}`).
 *
 * Значения не взаимоисключающие и могут учитываться одновременно: сегодняшний день,
 * попавший в «хвост» соседнего месяца, — это `{Current, OutOfPeriod}`.
 *
 * Публикуется, поскольку нужен стилям уже в v1; роли выбора (`GridItemRole`) — внутренние
 * и выйдут в публичные состояния вместе с range-селекцией.
 */
@ApiStateSet(components = ["CalendarGrid"])
enum class GridItemExtraState : ValueState {

    /**
     * Значение ячейки принадлежит соседнему периоду — например, день соседнего месяца,
     * которым добирается сетка до фиксированного числа рядов.
     */
    OutOfPeriod,

    /**
     * Значение ячейки совпадает с текущим в своей гранулярности: сегодняшний день,
     * текущий месяц, текущий год.
     */
    Current,
}
