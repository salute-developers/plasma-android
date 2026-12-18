package com.sdds.compose.uikit.fixtures.samples.calendar

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.sdds.compose.uikit.ButtonStyle
import com.sdds.compose.uikit.Calendar
import com.sdds.compose.uikit.CalendarGridStyle
import com.sdds.compose.uikit.CalendarSelectionMode
import com.sdds.compose.uikit.CalendarStyle
import com.sdds.compose.uikit.CalendarType
import com.sdds.compose.uikit.PeriodSelectorAlign
import com.sdds.compose.uikit.calendar.CalendarMonth
import com.sdds.compose.uikit.calendar.DayDate
import com.sdds.compose.uikit.calendar.DayOfWeek
import com.sdds.compose.uikit.calendar.DaySelection
import com.sdds.compose.uikit.calendar.DefaultCellContent
import com.sdds.compose.uikit.calendar.calendarEventIndicators
import com.sdds.compose.uikit.calendar.rememberCalendarState
import com.sdds.compose.uikit.iconButtonBuilder
import com.sdds.compose.uikit.resourceImageSource
import com.sdds.docs.DocSample
import com.sdds.docs.composableCodeSnippet

@Composable
@DocSample(needScreenshot = true)
fun Calendar_Simple() {
    composableCodeSnippet {
        val state = rememberCalendarState(
            initialMonth = CalendarMonth.of(2026, 11),
            monthRange = CalendarMonth.of(2026, 1)..CalendarMonth.of(2026, 12),
        )
        Calendar(
            state = state,
            today = DayDate(2026, 11, 19),
        )
    }
}

@Composable
@DocSample(needScreenshot = false)
fun Calendar_SelectionMode() {
    composableCodeSnippet {
        val state = rememberCalendarState(
            initialMonth = CalendarMonth.of(2026, 11),
            mode = CalendarSelectionMode.Range,
            initialSelection = DaySelection.Range(
                start = DayDate(2026, 11, 19),
                end = DayDate(2026, 11, 25),
            ),
        )
        Calendar(state = state)
    }
}

@Composable
@DocSample(needScreenshot = false)
fun Calendar_UnavailableDays() {
    composableCodeSnippet {
        val unavailable = remember {
            setOf(DayDate(2026, 11, 5), DayDate(2026, 11, 6), DayDate(2026, 11, 20))
        }
        val state = rememberCalendarState(
            initialMonth = CalendarMonth.of(2026, 11),
            mode = CalendarSelectionMode.Range,
            isDayEnabled = { it !in unavailable },
        )
        Calendar(
            state = state,
            today = DayDate(2026, 11, 19),
            cellContentDescription = { cell ->
                when {
                    cell.type != CalendarType.Days -> cell.label
                    cell.date in unavailable -> "${cell.label}, недоступна"
                    else -> cell.label
                }
            },
        )
    }
}

@Composable
@DocSample(needScreenshot = false)
fun Calendar_UnavailableRule() {
    composableCodeSnippet {
        val today = DayDate(2026, 11, 19)
        val state = rememberCalendarState(
            initialMonth = CalendarMonth.of(2026, 11),
            monthRange = CalendarMonth.of(2026, 10)..CalendarMonth.of(2026, 12),
            isDayEnabled = { day ->
                day >= today &&
                    day.dayOfWeek != DayOfWeek.SATURDAY &&
                    day.dayOfWeek != DayOfWeek.SUNDAY
            },
        )
        Calendar(state = state, today = today)
    }
}

@Composable
@DocSample(needScreenshot = false)
fun Calendar_PeriodLevel() {
    composableCodeSnippet {
        val state = rememberCalendarState(
            initialMonth = CalendarMonth.of(2026, 11),
            type = CalendarType.Months,
            initialSelection = DaySelection.Single(DayDate(2026, 11, 19)),
        )
        Calendar(state = state)
    }
}

@Composable
@DocSample(needScreenshot = false)
fun Calendar_Labels() {
    composableCodeSnippet {
        val months = listOf(
            "янв", "фев", "мар", "апр", "май", "июн",
            "июл", "авг", "сен", "окт", "ноя", "дек",
        )
        val weekDays = listOf("пн", "вт", "ср", "чт", "пт", "сб", "вс")
        val state = rememberCalendarState(initialMonth = CalendarMonth.of(2026, 11))
        Calendar(
            state = state,
            monthTitle = { month -> "${months[month.month - 1]} ${month.year}" },
            weekDayLabel = { day -> weekDays[day.ordinal] },
            monthLabel = { number -> months[number - 1] },
            quarterLabel = { number -> "$number кв." },
            yearLabel = { year -> year.toString() },
        )
    }
}

@Composable
@DocSample(needScreenshot = false)
fun Calendar_CellContent() {
    composableCodeSnippet {
        val eventsByDay = remember {
            mapOf(
                DayDate(2026, 11, 5) to listOf(SolidColor(Color.Red)),
                DayDate(2026, 11, 19) to listOf(
                    SolidColor(Color.Red),
                    SolidColor(Color.Green),
                    SolidColor(Color.Blue),
                    SolidColor(Color.Black),
                ),
            )
        }
        val state = rememberCalendarState(initialMonth = CalendarMonth.of(2026, 11))
        Calendar(
            state = state,
            today = DayDate(2026, 11, 19),
            cellContent = { cell ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .calendarEventIndicators(brushes = eventsByDay[cell.date].orEmpty()),
                    contentAlignment = Alignment.Center,
                ) {
                    cell.DefaultCellContent()
                }
            },
        )
    }
}

@Composable
@DocSample(needScreenshot = false)
fun Calendar_CellContentDescription() {
    composableCodeSnippet {
        val state = rememberCalendarState(initialMonth = CalendarMonth.of(2026, 11))
        Calendar(
            state = state,
            cellContentDescription = { cell ->
                if (cell.type == CalendarType.Days) {
                    "${cell.date.dayOfMonth}.${cell.date.month}.${cell.date.year}"
                } else {
                    cell.label
                }
            },
        )
    }
}

@Composable
@DocSample(needScreenshot = false)
fun Calendar_Dimensions() {
    composableCodeSnippet {
        val state = rememberCalendarState(initialMonth = CalendarMonth.of(2026, 11))
        Calendar(
            state = state,
            modifier = Modifier
                .width(280.dp)
                .height(320.dp),
        )
    }
}

@Composable
@DocSample(needScreenshot = false)
fun Calendar_Style() {
    composableCodeSnippet {
        CalendarStyle.builder()
            .gridStyle(placeholder(CalendarGridStyle.builder().style(), "/** Стиль компонента CalendarGrid */"))
            .periodButtonStyle(placeholder(ButtonStyle.iconButtonBuilder().style(), "/** Стиль кнопки листания */"))
            .headerTextStyle(placeholder(TextStyle.Default, "/** Токен типографики */"))
            .weekDaysTextStyle(placeholder(TextStyle.Default, "/** Токен типографики */"))
            .periodSelectorIcon(resourceImageSource(com.sdds.icons.R.drawable.ic_chevron_down_24))
            .nextPeriodIcon(resourceImageSource(com.sdds.icons.R.drawable.ic_arrow_right_24))
            .prevPeriodIcon(resourceImageSource(com.sdds.icons.R.drawable.ic_arrow_left_24))
            .periodSelectorAlign(PeriodSelectorAlign.Start)
            .colors {
                headerTextColor(placeholder(Color.Black, "/** Токен цвета */"))
                weekDaysTextColor(placeholder(Color.DarkGray, "/** Токен цвета */"))
                periodSelectorIconColor(placeholder(Color.DarkGray, "/** Токен цвета */"))
            }
            .dimensions {
                width(336.dp)
                height(336.dp)
                headerBottomGap(8.dp)
                weekDaysHeight(20.dp)
                weekDaysBottomGap(4.dp)
            }
            .style()
    }
}
