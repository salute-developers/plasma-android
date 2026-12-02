package com.sdds.compose.uikit

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import com.sdds.compose.uikit.interactions.getValueAsState
import com.sdds.compose.uikit.internal.grid.GridCellsLayout
import com.sdds.compose.uikit.internal.grid.PeriodHeader
import com.sdds.compose.uikit.internal.grid.PeriodPager
import com.sdds.compose.uikit.internal.grid.computeGridHeight
import com.sdds.compose.uikit.motion.Motion
import com.sdds.compose.uikit.motion.components.calendar.CalendarMotionStyle
import com.sdds.compose.uikit.motion.components.calendar.LocalCalendarCellMotionStyle
import com.sdds.compose.uikit.motion.components.calendar.rememberCalendarMotion
import com.sdds.compose.uikit.motion.getBrushAsState
import com.sdds.compose.uikit.motion.getTextStyleAsState
import com.sdds.compose.uikit.motion.tryProvide
import kotlinx.coroutines.launch

/**
 * Составной календарь с листанием месяцев: заголовок месяца, строка названий дней недели
 * и страницы-[CalendarGrid].
 *
 * Состояние (текущая страница и выбор) живёт в [CalendarState], который создаётся через
 * [rememberCalendarState] и переживает реконпозицию:
 *
 * ```kotlin
 * val state = rememberCalendarState(initialMonth = CalendarMonth.of(2026, 11))
 * Calendar(state = state, today = DayDate(2026, 11, 19))
 * ```
 *
 * Поведение клика (design.md, Decision 6): клик по дню текущего месяца выбирает его;
 * клик по «серому» дню соседнего месяца **перелистывает к этому месяцу и выбирает день**;
 * если месяц за пределами `monthRange` — клик игнорируется. Выбор привязан к [DayDate]
 * и поэтому «переезжает» вместе со свайпом.
 *
 * Заголовок месяца статичен (не двигается при свайпе): его текст — производная от текущей
 * страницы пейджера. Названия месяцев и дней недели приходят строками сверху
 * ([monthTitle]/[weekDayLabel]) — компонент не содержит локализованных данных; значения
 * по умолчанию — русские плейсхолдеры, продукт их переопределяет.
 *
 * @param state Состояние календаря из [rememberCalendarState].
 * @param modifier Модификатор компонента.
 * @param today Сегодняшняя дата для подсветки [GridItemExtraState.Current] или `null`
 * (часы читает вызывающий код — см. design.md, Decision 2).
 * @param eventsByDay События дня для точек-индикаторов; отрисовка — вторая очередь
 * (см. design.md, Decision 11).
 * @param style Стиль календаря; по умолчанию из [LocalCalendarStyle].
 * @param motion Объект анимаций календаря. Его [CalendarMotionStyle.cellMotionStyle], если
 * задан, переопределяет motion-стиль ячеек сетки: он попадает в
 * [com.sdds.compose.uikit.motion.components.calendar.LocalCalendarCellMotionStyle] и оттуда
 * читается стилями самой сетки и её ячеек.
 * @param monthTitle Формирование текста заголовка месяца (по умолчанию — «Ноябрь 2026»).
 * @param weekDayLabel Подпись дня недели в шапке (по умолчанию — «Пн»…«Вс»).
 */
@Composable
fun Calendar(
    state: CalendarState,
    modifier: Modifier = Modifier,
    today: DayDate? = null,
    eventsByDay: Map<DayDate, List<Brush>> = emptyMap(),
    style: CalendarStyle = LocalCalendarStyle.current,
    motion: Motion<CalendarMotionStyle> = rememberCalendarMotion(),
    monthTitle: (CalendarMonth) -> String = ::defaultMonthTitle,
    weekDayLabel: (DayOfWeek) -> String = ::defaultWeekDayLabel,
) {
    val coroutineScope = rememberCoroutineScope()
    val currentMonth = state.currentMonth
    val dimensions = style.dimensions
    val gridDimensions = style.gridStyle.dimensions
    // Высота вьюпорта пейджера фиксирована и берётся из значений по умолчанию: значение,
    // зависящее от состояний ячейки, заставило бы её «прыгать» при свайпе и выборе.
    val pageHeight = computeGridHeight(
        rows = CalendarMonth.ROW_COUNT,
        cellHeight = gridDimensions.cellHeight.getDefaultValue(),
        verticalGap = gridDimensions.verticalGap.getDefaultValue(),
    )

    // Motion-стиль ячеек задаётся стилем календаря: вложенный cellMotionStyle кладётся в
    // Local, откуда его берут rememberCalendarCellMotion() сетки и каждой её ячейки.
    CompositionLocalProvider(LocalCalendarCellMotionStyle tryProvide motion.style.cellMotionStyle) {
        PeriodPager(
            pagerState = state.pagerState,
            pageHeight = pageHeight,
            header = {
                PeriodHeader(
                    title = monthTitle(currentMonth),
                    style = style,
                    motion = motion,
                )
                val headerGap by dimensions.headerBottomGap.getValueAsState(motion.context)
                val weekDaysGap by dimensions.weekDaysBottomGap.getValueAsState(motion.context)
                Spacer(modifier = Modifier.height(headerGap))
                // Те же 7 колонок, что у сетки ниже, — подписи ровно над колонками дней.
                GridCellsLayout(columns = CalendarMonth.COLUMN_COUNT) {
                    val minHeight = style.gridStyle.dimensions.cellHeight.getDefaultValue()
                    val textStyle by style.weekDaysTextStyle.getTextStyleAsState(
                        motion.context, motion.style.weekDaysTextStyle
                    )
                    val textBrush = style.colors.weekDaysTextColor.getBrushAsState(
                        motion.context, motion.style.weekDaysTextColor
                    )
                    currentMonth.weekDays.forEach { weekDay ->
                        Box(
                            modifier = Modifier.heightIn(min = minHeight),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = weekDayLabel(weekDay),
                                brush = { textBrush.value },
                                style = textStyle,
                                maxLines = 1,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(weekDaysGap))
            },
        ) { page ->
            val month = remember(page, state) { state.monthAt(page) }
            CalendarGrid(
                month = month,
                selection = state.selection,
                onDayClick = { day ->
                    val action = resolveDayClick(
                        day = day,
                        mode = state.mode,
                        current = state.selection,
                        pageBase = state.pageBase,
                        pageCount = state.pageCount,
                        weekStartDay = state.weekStartDay,
                    )
                    action.selection?.let { state.selection = it }
                    action.pageToScroll?.let { targetPage ->
                        coroutineScope.launch { state.pagerState.animateScrollToPage(targetPage) }
                    }
                },
                today = today,
                eventsByDay = eventsByDay,
                style = style.gridStyle,
            )
        }
    }
}

/**
 * Расположение содержимого хедера в [Calendar].
 *
 * Определяет, где живут стрелки листания периодов относительно заголовка: вместе в конце
 * или по разные стороны от него.
 */
enum class PeriodSelectorAlign {

    /**
     * Заголовок вместе с иконкой переключения типа периода прижат к началу, обе стрелки
     * листания — к концу хедера.
     */
    Start,

    /**
     * Заголовок по центру на всю доступную ширину, стрелки листания — каждая у своего края
     * хедера.
     */
    Center,
}

private val RU_MONTH_NAMES = listOf(
    "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
    "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь",
)

// Короткие названия в порядке enum DayOfWeek (понедельник — первый).
private val RU_WEEK_DAY_LABELS = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")

private fun defaultMonthTitle(month: CalendarMonth): String =
    "${RU_MONTH_NAMES[month.month - 1]} ${month.year}"

private fun defaultWeekDayLabel(weekDay: DayOfWeek): String =
    RU_WEEK_DAY_LABELS[weekDay.ordinal]
