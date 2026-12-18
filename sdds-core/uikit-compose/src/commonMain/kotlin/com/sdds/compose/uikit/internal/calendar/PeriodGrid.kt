package com.sdds.compose.uikit.internal.calendar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.sdds.compose.uikit.CalendarGridStyle
import com.sdds.compose.uikit.CalendarType
import com.sdds.compose.uikit.GridItemRole
import com.sdds.compose.uikit.LocalCalendarGridStyle
import com.sdds.compose.uikit.calendar.CalendarCellScope
import com.sdds.compose.uikit.calendar.DayDate
import com.sdds.compose.uikit.calendar.DaySelection
import com.sdds.compose.uikit.calendar.DefaultCellContent
import com.sdds.compose.uikit.interactions.getValueAsState
import com.sdds.compose.uikit.internal.grid.BaseGridCell
import com.sdds.compose.uikit.internal.grid.GridCellShapes
import com.sdds.compose.uikit.internal.grid.GridCellsLayout
import com.sdds.compose.uikit.internal.grid.GridItemVisualState
import com.sdds.compose.uikit.internal.grid.GridRowsHeight
import com.sdds.compose.uikit.internal.grid.gridCellShapes
import com.sdds.compose.uikit.motion.Motion
import com.sdds.compose.uikit.motion.components.calendar.CalendarCellMotionStyle
import com.sdds.compose.uikit.motion.components.calendar.rememberCalendarCellMotion

/**
 * Сетка периодов одного уровня: месяцы года, четверти года или окно годов.
 *
 * Внутренняя: наружу выходит только составной календарь, публичных `MonthGrid`/`YearGrid` не
 * заводим (design.md, Decision 1). Оформление ячейки общее с днём ([CalendarGridStyle]) — период
 * рисуется той же плашкой с подписью, поэтому и стиль у него тот же.
 *
 * От [com.sdds.compose.uikit.CalendarGrid] отличается тем, что ряды и колонки задаёт вызывающий
 * код, а высота рядов делится из предложенного пространства
 * ([com.sdds.compose.uikit.internal.grid.GridRowsHeight.Stretched]):
 * уровни периодов различаются размером ячейки именно числом рядов, а не новым токеном
 * (design.md, Decision 16). Как и всякая растянутая сетка, требует области с ограниченной
 * высотой.
 *
 * Период, который не пересекается с [allowedDays], приглушается состоянием
 * [com.sdds.compose.uikit.GridItemExtraState.OutOfPeriod] и не кликается: за границами листания
 * выбирать нечего. Роли выбора те же, что у дней, — считается пересечением периода с выбором
 * ([roleForPeriod]).
 *
 * @param periods Ячейки страницы (см. `periodCellsOfPage`).
 * @param rows Число рядов, на которое делить высоту: короткая страница сохраняет полные ряды.
 * @param columns Число колонок сетки.
 * @param selection Текущий выбор или `null`, по нему рисуются роли периодов.
 * @param allowedDays Разрешённый интервал дней — границы листания.
 * @param type Показанный уровень: он попадает в [CalendarCellScope], чтобы содержимое ячейки
 * понимало, для какого уровня его рисуют.
 * @param label Подпись периода; тексты наружу, локализации в сетке нет (design.md, Decision 13).
 * @param onPeriodClick Вызывается по тапу по доступному периоду.
 * @param modifier Модификатор сетки.
 * @param onCellClick Сообщение о тапе по ячейке: тот же канал, что у дней, и тот же порядок —
 * ровно один вызов и раньше [onPeriodClick], поэтому роль в [CalendarCellScope] соответствует
 * выбору ДО тапа. Недоступный период ([allowedDays]) сообщения не получает (design.md, Decision 25).
 * @param cellContentDescription Описание ячейки для доступности по тому же каналу, что и у дней
 * ([com.sdds.compose.uikit.CalendarGrid]): вызывается для каждого периода с его датой
 * (начало периода), нарисованной подписью и недоступностью за границами листания
 * (design.md, Decision 18). Пустое или `null` — ячейка озвучивает свою подпись.
 * @param style Стиль ячейки; по умолчанию из [LocalCalendarGridStyle].
 * @param motion Объект анимаций ячейки.
 * @param cellContent Содержимое ячейки по тому же каналу, что у дней, — с подписью периода по
 * умолчанию (design.md, Decision 20).
 */
@Composable
internal fun PeriodGrid(
    periods: List<CalendarPeriod>,
    rows: Int,
    columns: Int,
    selection: DaySelection?,
    allowedDays: ClosedRange<DayDate>,
    type: CalendarType,
    label: (CalendarPeriod) -> String,
    onPeriodClick: (CalendarPeriod) -> Unit,
    modifier: Modifier = Modifier,
    onCellClick: ((CalendarCellScope) -> Unit)? = null,
    cellContentDescription: (CalendarCellScope) -> String? = { null },
    style: CalendarGridStyle = LocalCalendarGridStyle.current,
    motion: Motion<CalendarCellMotionStyle> = rememberCalendarCellMotion(),
    cellContent: @Composable (CalendarCellScope) -> Unit = { it.DefaultCellContent() },
) {
    val horizontalGap by style.dimensions.horizontalGap.getValueAsState(motion.context)
    val verticalGap by style.dimensions.verticalGap.getValueAsState(motion.context)
    val externalCellShape by style.cellExternalShape.getValueAsState(motion.context)
    val internalCellShape by style.cellInternalShape.getValueAsState(motion.context)
    val cellShapes = remember(externalCellShape, internalCellShape) {
        gridCellShapes(externalCellShape, internalCellShape)
    }

    // Тот же порядок, что у сетки дней: содержимое ячейки берёт геометрию из стиля, которым
    // залита сама ячейка.
    CompositionLocalProvider(LocalCalendarGridStyle provides style) {
        GridCellsLayout(
            columns = columns,
            modifier = modifier,
            horizontalGap = horizontalGap,
            verticalGap = verticalGap,
            rowsHeight = GridRowsHeight.Stretched(rows),
        ) {
            periods.forEach { period ->
                val isAvailable = period.intersects(allowedDays)
                val scope = period.calendarCellScope(
                    label = label(period),
                    role = roleForPeriod(period, selection),
                    isOutOfPeriod = !isAvailable,
                    type = type,
                )
                PeriodCell(
                    scope = scope,
                    isAvailable = isAvailable,
                    cellShapes = cellShapes,
                    contentDescription = cellContentDescription(scope),
                    style = style,
                    onClick = {
                        onCellClick?.invoke(scope)
                        onPeriodClick(period)
                    },
                    cellContent = cellContent,
                )
            }
        }
    }
}

/**
 * Ячейка периода: подпись и всё оформление [com.sdds.compose.uikit.internal.grid.BaseGridCell].
 *
 * Точек-событий у периода по умолчанию нет — они привязаны к дате. Подсветка «сегодня» тоже не
 * используется: сегодняшний день — понятие сетки дней, а не месяца или года.
 */
@Composable
private fun PeriodCell(
    scope: CalendarCellScope,
    isAvailable: Boolean,
    cellShapes: GridCellShapes,
    contentDescription: String?,
    style: CalendarGridStyle,
    onClick: () -> Unit,
    cellContent: @Composable (CalendarCellScope) -> Unit,
    motion: Motion<CalendarCellMotionStyle> = rememberCalendarCellMotion(),
) {
    val role = scope.role
    val visualState = GridItemVisualState(
        role = role,
        isOutOfPeriod = !isAvailable,
        isCurrent = false,
    )
    val shape = cellShapes.forRole(role)
    BaseGridCell(
        visualState = visualState,
        style = style,
        shape = shape,
        strokeShape = if (role == GridItemRole.RangeMiddle) cellShapes.single else shape,
        onClick = onClick,
        enabled = isAvailable,
        contentDescription = contentDescription,
        motion = motion,
    ) {
        cellContent(scope)
    }
}
