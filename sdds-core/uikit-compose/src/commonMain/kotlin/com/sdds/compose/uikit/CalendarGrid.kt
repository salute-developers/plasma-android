package com.sdds.compose.uikit

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import com.sdds.compose.uikit.interactions.getValueAsState
import com.sdds.compose.uikit.internal.grid.BaseGridCell
import com.sdds.compose.uikit.internal.grid.GridCellShapes
import com.sdds.compose.uikit.internal.grid.GridCellsLayout
import com.sdds.compose.uikit.internal.grid.GridItemRole
import com.sdds.compose.uikit.internal.grid.GridItemVisualState
import com.sdds.compose.uikit.internal.grid.gridCellShapes
import com.sdds.compose.uikit.motion.Motion
import com.sdds.compose.uikit.motion.components.calendar.CalendarCellMotionStyle
import com.sdds.compose.uikit.motion.components.calendar.rememberCalendarCellMotion

/**
 * Сетка одного месяца календаря: `7 × 6` равных ячеек, показывающих [CalendarMonth.days].
 *
 * Чисто презентационный компонент — «глупый» рендер (design.md, Decision 7): не хранит
 * состояние, не считает календарную арифметику, не листает месяцы и не решает, что
 * считать выбранным. Единственный канал наружу — [onDayClick], вызываемый с полной моделью
 * дня, включая [CalendarDay.isOutOfMonth]. Всю логику держит вызывающий код
 * (например, составной [Calendar]).
 *
 * Высота фиксирована (6 рядов) для любого месяца: [CalendarMonth] всегда отдаёт ровно
 * [CalendarMonth.CELL_COUNT] ячеек, поэтому страницы листания одинаковы по высоте.
 *
 * Дни соседнего месяца ([CalendarDay.isOutOfMonth]) показываются приглушённо и остаются
 * кликабельными — состояние [GridItemExtraState.OutOfPeriod] в стиле.
 *
 * @param month Данные месяца из [CalendarMonth.of].
 * @param selection Текущий выбор или `null`: одиночный день, незакрытый или закрытый
 * диапазон (см. [DaySelection]). По нему считается роль каждой ячейки — [roleFor].
 * @param onDayClick Вызывается при клике по любому дню, включая дни соседних месяцев.
 * @param modifier Модификатор сетки.
 * @param today Сегодняшняя дата для подсветки [GridItemExtraState.Current] или `null`.
 * Приходит извне: компонент не читает системные часы, чтобы оставаться детерминированным
 * (в том числе в скриншотных тестах).
 * @param eventsByDay События дня для точек-индикаторов, ключ — [DayDate]. Параметр
 * введён заранее ради аддитивности API; отрисовка точек — вторая очередь (см. design.md,
 * Decision 11).
 * @param style Стиль сетки; по умолчанию берётся из [LocalCalendarGridStyle].
 */
@Composable
fun CalendarGrid(
    month: CalendarMonth,
    selection: DaySelection?,
    onDayClick: (CalendarDay) -> Unit,
    modifier: Modifier = Modifier,
    today: DayDate? = null,
    eventsByDay: Map<DayDate, List<Brush>> = emptyMap(),
    style: CalendarGridStyle = LocalCalendarGridStyle.current,
    motion: Motion<CalendarCellMotionStyle> = rememberCalendarCellMotion(),
) {
    val horizontalGap by style.dimensions.horizontalGap.getValueAsState(motion.context)
    val verticalGap by style.dimensions.verticalGap.getValueAsState(motion.context)
    val cellHeight by style.dimensions.cellHeight.getValueAsState(motion.context)
    val externalCellShape by style.cellExternalShape.getValueAsState(motion.context)
    val internalCellShape by style.cellInternalShape.getValueAsState(motion.context)
    // Формы считаются один раз на сетку и уходят ячейкам ссылкой: форма зависит от роли ячейки,
    // а тот же набор нужен вызывающему коду для обводки текущего дня.
    val cellShapes = remember(externalCellShape, internalCellShape) {
        gridCellShapes(externalCellShape, internalCellShape)
    }
    GridCellsLayout(
        columns = CalendarMonth.COLUMN_COUNT,
        modifier = modifier,
        horizontalGap = horizontalGap,
        verticalGap = verticalGap,
    ) {
        month.days.forEach { day ->
            CalendarDayCell(
                day = day,
                role = roleFor(day.date, selection),
                cellShapes = cellShapes,
                isCurrent = today != null && day.date == today,
                style = style,
                cellHeight = cellHeight,
                onClick = { onDayClick(day) },
            )
        }
    }
}

/**
 * Роль дня [date] в сетке для выбора [selection].
 *
 * Незакрытый диапазон ([DaySelection.PendingRange]) показывает начало как одиночный день:
 * конец ещё не выбран, и «хвост» скруглять не к чему. В закрытом диапазоне однодневный
 * выбор так же остаётся одиночным днём — у него нет середины, которой нужны роли конца.
 *
 * Роль определяет и цвет ячейки — его адресуют наборы стиля (design.md, Decision 9), и её
 * форму: формы крайних ячеек диапазона собирает [GridCellShapes] ниже.
 */
internal fun roleFor(date: DayDate, selection: DaySelection?): GridItemRole = when (selection) {
    null -> GridItemRole.None

    is DaySelection.Single -> singleRole(selection.date == date)

    is DaySelection.PendingRange -> singleRole(selection.start == date)

    is DaySelection.Range -> when {
        date == selection.start && date == selection.end -> GridItemRole.Single
        date == selection.start -> GridItemRole.RangeStart
        date == selection.end -> GridItemRole.RangeEnd
        date > selection.start && date < selection.end -> GridItemRole.RangeMiddle
        else -> GridItemRole.None
    }
}

private fun singleRole(selected: Boolean): GridItemRole =
    if (selected) GridItemRole.Single else GridItemRole.None

@Composable
private fun CalendarDayCell(
    day: CalendarDay,
    role: GridItemRole,
    cellShapes: GridCellShapes,
    isCurrent: Boolean,
    style: CalendarGridStyle,
    cellHeight: Dp,
    onClick: () -> Unit,
    motion: Motion<CalendarCellMotionStyle> = rememberCalendarCellMotion(),
) {
    val visualState = GridItemVisualState(
        role = role,
        isOutOfPeriod = day.isOutOfMonth,
        isCurrent = isCurrent,
    )
    val currentShape = cellShapes.forRole(role)
    BaseGridCell(
        visualState = visualState,
        style = style,
        shape = currentShape,
        strokeShape = (if (role == GridItemRole.RangeMiddle) cellShapes.single else currentShape),
        onClick = onClick,
        modifier = Modifier.height(cellHeight),
        motion = motion,
    ) {
        Text(
            text = day.dayOfMonth.toString(),
            maxLines = 1,
        )
    }
}
