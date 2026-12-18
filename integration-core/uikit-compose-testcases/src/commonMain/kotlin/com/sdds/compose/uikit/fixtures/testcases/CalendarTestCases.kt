package com.sdds.compose.uikit.fixtures.testcases

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.sdds.compose.uikit.Calendar
import com.sdds.compose.uikit.CalendarSelectionMode
import com.sdds.compose.uikit.CalendarStyle
import com.sdds.compose.uikit.CalendarType
import com.sdds.compose.uikit.calendar.CalendarMonth
import com.sdds.compose.uikit.calendar.DayDate
import com.sdds.compose.uikit.calendar.DaySelection
import com.sdds.compose.uikit.calendar.rememberCalendarState

/**
 * Тест-кейсы для [Calendar]
 *
 * Дата входа и «сегодня» фиксированные: календарь не читает системные часы, поэтому кадр
 * повторяется от прогона к прогону. Размеры берутся из стиля — бренд-модуль проверяет свои токены
 * `width`/`height`, а не подменённые снаружи.
 */

/**
 * Уровень дней с одиночным выбором: заголовок месяца, строка дней недели, выбранный день и
 * «хвост» соседних месяцев в одном кадре.
 */
@Composable
fun CalendarDaysSingleSelection(
    style: CalendarStyle,
) {
    CalendarCommon(style = style)
}

/**
 * Уровень дней с диапазоном: середина недели и пояс от начала до конца, обе границы выбранного
 * периода должны читаться в формах ячеек.
 */
@Composable
fun CalendarDaysRangeSelection(
    style: CalendarStyle,
) {
    CalendarCommon(
        style = style,
        mode = CalendarSelectionMode.Range,
        initialSelection = DaySelection.Range(RANGE_START, RANGE_END),
    )
}

/**
 * Уровень месяцев: вместо дней — двенадцать месяцев года, выбран тот, в котором лежит дата
 * выбора; строка дней недели на этом уровне исчезает.
 */
@Composable
fun CalendarMonthsLevel(
    style: CalendarStyle,
) {
    CalendarCommon(style = style, type = CalendarType.Months)
}

/**
 * Уровень четвертей: четыре периода года, выбран квартал, содержащий дату выбора.
 */
@Composable
fun CalendarQuartersLevel(
    style: CalendarStyle,
) {
    CalendarCommon(style = style, type = CalendarType.Quarters)
}

/**
 * Уровень лет: окно лет, выбран год даты выбора; заголовок показывает окно, а не один период.
 */
@Composable
fun CalendarYearsLevel(
    style: CalendarStyle,
) {
    CalendarCommon(style = style, type = CalendarType.Years)
}

/**
 * Листание ограничено тремя месяцами, кадр на левом краю диапазона: стрелка «назад» неактивна,
 * «вперёд» активна.
 */
@Composable
fun CalendarMonthRangeAtStartEdge(
    style: CalendarStyle,
) {
    CalendarCommon(
        style = style,
        initialMonth = CalendarMonth.of(YEAR, RANGE_FIRST_MONTH),
        monthRange = CalendarMonth.of(YEAR, RANGE_FIRST_MONTH)..CalendarMonth.of(YEAR, RANGE_LAST_MONTH),
        initialSelection = DaySelection.Single(DayDate(YEAR, RANGE_FIRST_MONTH, 15)),
    )
}

/**
 * Общий метод для всех тест-кейсов. Режим выбора и тип фиксируются при создании состояния, поэтому
 * каждый кейс создаёт своё состояние вместе с композицией.
 */
@Composable
fun CalendarCommon(
    style: CalendarStyle,
    initialMonth: CalendarMonth = CalendarMonth.of(TODAY.year, TODAY.month),
    monthRange: ClosedRange<CalendarMonth>? = null,
    type: CalendarType = CalendarType.Days,
    mode: CalendarSelectionMode = CalendarSelectionMode.Single,
    initialSelection: DaySelection? = DaySelection.Single(TODAY),
) {
    val state = rememberCalendarState(
        initialMonth = initialMonth,
        monthRange = monthRange,
        type = type,
        mode = mode,
        initialSelection = initialSelection,
    )
    Calendar(
        modifier = Modifier.testTag("calendar"),
        state = state,
        today = TODAY,
        style = style,
    )
}

private const val YEAR = 2026
private const val MONTH = 11
private const val RANGE_FIRST_MONTH = 10
private const val RANGE_LAST_MONTH = 12

private val TODAY = DayDate(YEAR, MONTH, 19)

// Диапазон внутри месяца: начинается в «сегодня», в кадре остаются обе границы и середина пояса.
private val RANGE_START = TODAY
private val RANGE_END = DayDate(YEAR, MONTH, 25)
