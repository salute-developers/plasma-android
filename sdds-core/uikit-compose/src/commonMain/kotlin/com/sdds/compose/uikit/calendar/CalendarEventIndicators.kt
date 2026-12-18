package com.sdds.compose.uikit.calendar

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import com.sdds.compose.uikit.LocalCalendarGridStyle

/**
 * Сколько точек-индикаторов рисуется, если лимит не задан явно: **это решение дизайна**, а не
 * вместимость ячейки (design.md, Decision 11).
 */
const val DEFAULT_CALENDAR_INDICATOR_LIMIT = 3

/**
 * Кисти, которые попадут на экран: не больше [limit], порядок сохраняется.
 */
internal fun visibleIndicators(
    brushes: List<Brush>,
    limit: Int = DEFAULT_CALENDAR_INDICATOR_LIMIT,
): List<Brush> = brushes.take(limit)

/**
 * Рисует полосу точек-индикаторов у нижнего края ячейки календаря: по точке на кисть, не больше
 * [limit].
 *
 * Помощник для содержимого ячейки (design.md, Decision 20): календарь про события не знает, он
 * отдаёт вызывающему коду область внутри ячейки, а этот модификатор рисует в ней точки — ровно
 * так же, как их рисовал компонент до появления контент-слота. Вешать его нужно на контейнер
 * самого контента и этот контейнер обязан занимать ячейку целиком (`Modifier.fillMaxSize()`),
 * иначе полоса встанет по краю контента, а не по краю ячейки.
 *
 * Рисуется одним draw-вызовом за содержимым того же узла (`drawBehind`), без вложенных
 * композиблов и без отдельного слоя: ячеек в сетке 42, и отдельные узлы на точки умножили бы
 * дерево там, где достаточно одного draw-вызова. Полоса центрирована по ширине, поэтому про
 * колонку и RTL ничего не знает — зеркалит их раскладка. Приглушение чужого периода не местное:
 * ячейка гасит себя целиком через `alpha`, и точки наследуют это.
 *
 * Геометрия по умолчанию берётся из [com.sdds.compose.uikit.LocalCalendarGridStyle] — из стиля, которым залита сама
 * ячейка, если сетка провайдит его вниз (так делают [com.sdds.compose.uikit.CalendarGrid] и календарь). Значения
 * разрешаются для пустого набора состояний: размеры точек от состояния ячейки не зависят.
 *
 * @param brushes Кисти точек; пустой список ничего не рисует.
 * @param dotSize Диаметр точки.
 * @param gap Зазор между соседними точками.
 * @param bottomPadding Отступ полосы от нижнего края ячейки.
 * @param limit Сколько точек нарисовать максимум; лишние отбрасываются.
 */
@Composable
fun Modifier.calendarEventIndicators(
    brushes: List<Brush>,
    dotSize: Dp = LocalCalendarGridStyle.current.dimensions.indicatorSize.getValue(emptySet()),
    gap: Dp = LocalCalendarGridStyle.current.dimensions.indicatorGap.getValue(emptySet()),
    bottomPadding: Dp = LocalCalendarGridStyle.current.dimensions.indicatorBottomPadding
        .getValue(emptySet()),
    limit: Int = DEFAULT_CALENDAR_INDICATOR_LIMIT,
): Modifier {
    val visible = visibleIndicators(brushes, limit)
    if (visible.isEmpty()) return this
    return drawBehind {
        val diameter = dotSize.toPx()
        val radius = diameter / 2f
        val gapPx = gap.toPx()
        val rowWidth = diameter * visible.size + gapPx * (visible.size - 1)
        val firstCenterX = (this.size.width - rowWidth) / 2f + radius
        val centerY = this.size.height - bottomPadding.toPx() - radius
        visible.forEachIndexed { index, brush ->
            drawCircle(
                brush = brush,
                radius = radius,
                center = Offset(firstCenterX + index * (diameter + gapPx), centerY),
            )
        }
    }
}
