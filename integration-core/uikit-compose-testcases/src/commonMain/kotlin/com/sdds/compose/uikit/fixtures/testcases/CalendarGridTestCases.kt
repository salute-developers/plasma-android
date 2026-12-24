package com.sdds.compose.uikit.fixtures.testcases

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.sdds.compose.uikit.CalendarGrid
import com.sdds.compose.uikit.CalendarGridStyle
import com.sdds.compose.uikit.calendar.CalendarCellScope
import com.sdds.compose.uikit.calendar.CalendarMonth
import com.sdds.compose.uikit.calendar.DayDate
import com.sdds.compose.uikit.calendar.DayOfWeek
import com.sdds.compose.uikit.calendar.DaySelection
import com.sdds.compose.uikit.calendar.DefaultCellContent
import com.sdds.compose.uikit.calendar.calendarEventIndicators

/**
 * Тест-кейсы для [CalendarGrid]
 *
 * Дата во всех кейсах фиксированная, «сегодня» приходит параметром: сетка не читает системные
 * часы, и кадр остаётся одинаковым от прогона к прогону.
 */

/**
 * Одиночный выбор вместе с текущим днём: форма выбранной ячейки, кольцо «сегодня» и приглушение
 * дней соседних месяцев в одном кадре.
 */
@Composable
fun CalendarGridSingleSelectionWithToday(
    style: CalendarGridStyle,
) {
    CalendarGridCommon(style = style)
}

/**
 * Законченный диапазон: проверяются крайние ячейки пояса и его середина, у которой скругления
 * внутренние, а не внешние.
 */
@Composable
fun CalendarGridRangeSelection(
    style: CalendarGridStyle,
) {
    CalendarGridCommon(
        style = style,
        selection = DaySelection.Range(RANGE_START, RANGE_END),
    )
}

/**
 * Начало диапазона ещё без конца: одна выбранная ячейка должна выглядеть выбранной, а не
 * серединой пояса.
 */
@Composable
fun CalendarGridPendingRangeSelection(
    style: CalendarGridStyle,
) {
    CalendarGridCommon(
        style = style,
        selection = DaySelection.PendingRange(RANGE_START),
    )
}

/**
 * Пустая сетка без «сегодня»: ничего не выбрано и не подсвечено, остаются только приглушённые
 * дни соседних месяцев.
 */
@Composable
fun CalendarGridNoSelectionWithoutToday(
    style: CalendarGridStyle,
) {
    CalendarGridCommon(
        style = style,
        selection = null,
        today = null,
    )
}

/**
 * Та же дата месяца при начале недели с воскресенья: колонки уезжают, поэтому формы пояса и
 * разбивка «хвоста» проверяются на другом раскладе.
 */
@Composable
fun CalendarGridWeekStartSunday(
    style: CalendarGridStyle,
) {
    CalendarGridCommon(
        style = style,
        weekStartDay = DayOfWeek.SUNDAY,
        selection = DaySelection.Range(RANGE_START, RANGE_END),
    )
}

/**
 * Содержимое ячейки с индикаторами событий: один день с одной точкой, другой с четырьмя — четвёртая
 * не рисуется, лимит три.
 */
@Composable
fun CalendarGridCellContentWithEventIndicators(
    style: CalendarGridStyle,
) {
    CalendarGridCommon(
        style = style,
        cellContent = { cell ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .calendarEventIndicators(brushes = EVENTS_BY_DAY[cell.date].orEmpty()),
                contentAlignment = Alignment.Center,
            ) {
                cell.DefaultCellContent()
            }
        },
    )
}

/**
 * Общий метод для всех тест-кейсов.
 *
 * Размер задан явно: токена размера ячейки в стиле сетки нет, а ряды делят шестью равными долями
 * именно предложенное пространство.
 */
@Composable
fun CalendarGridCommon(
    style: CalendarGridStyle,
    weekStartDay: DayOfWeek = DayOfWeek.MONDAY,
    selection: DaySelection? = DaySelection.Single(TODAY),
    today: DayDate? = TODAY,
    cellContent: @Composable (CalendarCellScope) -> Unit = {
        it.DefaultCellContent()
    },
) {
    CalendarGrid(
        month = CalendarMonth.of(TODAY.year, TODAY.month, weekStartDay),
        selection = selection,
        onDayClick = {},
        modifier = Modifier
            .testTag("calendarGrid")
            .width(GRID_WIDTH)
            .height(GRID_HEIGHT),
        today = today,
        style = style,
        cellContent = cellContent,
    )
}

private const val GRID_YEAR = 2026
private const val GRID_MONTH = 11

private val TODAY = DayDate(GRID_YEAR, GRID_MONTH, 19)

// Диапазон внутри месяца: начинается в «сегодня», в кадре остаются обе границы и середина пояса.
private val RANGE_START = TODAY
private val RANGE_END = DayDate(GRID_YEAR, GRID_MONTH, 25)

// События для контент-слота: у второй даты их четыре, чтобы проверить обрезку по лимиту.
private val EVENTS_BY_DAY: Map<DayDate, List<Brush>> = mapOf(
    DayDate(GRID_YEAR, GRID_MONTH, 5) to listOf(SolidColor(Color.Red)),
    DayDate(GRID_YEAR, GRID_MONTH, 19) to listOf(
        SolidColor(Color.Red),
        SolidColor(Color.Green),
        SolidColor(Color.Blue),
        SolidColor(Color.Black),
    ),
)

private val GRID_WIDTH = 336.dp
private val GRID_HEIGHT = 288.dp
