package com.sdds.compose.uikit.internal.grid

import com.sdds.api.info.compose.ApiName
import com.sdds.api.info.compose.ApiStateSet
import com.sdds.compose.uikit.interactions.ValueState

/**
 * Роль ячейки сетки относительно текущего выбора.
 *
 * [ValueState], чтобы участвовать в разрешении [com.sdds.compose.uikit.interactions.StatefulValue]:
 * значение для набора `{RangeMiddle, OutOfPeriod}` приоритетнее, чем для `{RangeMiddle}`
 * или `{OutOfPeriod}`, по общему правилу `StatefulValue`.
 *
 * Роли диапазона соответствуют [com.sdds.compose.uikit.DaySelection.Range]: начало и конец
 * скругляются со своей стороны, середина — нет, поэтому стиль описывает их отдельно. Набор
 * `{Selected}` при этом покрывает все роли сразу (выбранность публикует [BaseGridCell]), так
 * что нерольные темы продолжают работать без изменений.
 *
 * @see GridItemExtraState
 * @see GridItemVisualState
 */
@ApiStateSet(components = ["CalendarGrid"])
enum class GridItemRole : ValueState {

    /** Ячейка не участвует в выборе. */
    None,

    /** Одиночная выбранная ячейка. */
    Single,

    /** Первая ячейка выбранного диапазона. */
    @ApiName(name = "range-start")
    RangeStart,

    /** Ячейка внутри выбранного диапазона (не первая и не последняя). */
    @ApiName(name = "range-middle")
    RangeMiddle,

    /** Последняя ячейка выбранного диапазона. */
    @ApiName(name = "range-end")
    RangeEnd,
}
