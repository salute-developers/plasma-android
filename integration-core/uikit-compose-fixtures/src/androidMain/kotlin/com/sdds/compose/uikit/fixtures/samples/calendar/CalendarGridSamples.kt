package com.sdds.compose.uikit.fixtures.samples.calendar

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.sdds.compose.uikit.CalendarGrid
import com.sdds.compose.uikit.CalendarGridStyle
import com.sdds.compose.uikit.GridItemExtraState
import com.sdds.compose.uikit.GridItemRole
import com.sdds.compose.uikit.calendar.CalendarMonth
import com.sdds.compose.uikit.calendar.DayDate
import com.sdds.compose.uikit.calendar.DayOfWeek
import com.sdds.compose.uikit.calendar.DaySelection
import com.sdds.compose.uikit.graphics.brush.asStatefulBrush
import com.sdds.compose.uikit.interactions.InteractiveState
import com.sdds.docs.DocSample
import com.sdds.docs.composableCodeSnippet

@Composable
@DocSample(needScreenshot = true)
fun CalendarGrid_Simple() {
    composableCodeSnippet {
        val month = remember { CalendarMonth.of(2026, 11) }
        var selection by remember {
            mutableStateOf<DaySelection?>(
                DaySelection.Single(
                    DayDate(2026, 11, 19),
                ),
            )
        }
        CalendarGrid(
            month = month,
            selection = selection,
            onDayClick = { day -> selection = DaySelection.Single(day.date) },
            today = DayDate(2026, 11, 19),
            modifier = Modifier
                .width(336.dp)
                .height(288.dp),
        )
    }
}

@Composable
@DocSample(needScreenshot = false)
fun CalendarGrid_RangeSelection() {
    composableCodeSnippet {
        val month = remember { CalendarMonth.of(2026, 11, DayOfWeek.SUNDAY) }
        var selection by remember {
            mutableStateOf<DaySelection?>(
                DaySelection.Range(
                    start = DayDate(2026, 11, 19),
                    end = DayDate(2026, 11, 25),
                ),
            )
        }
        CalendarGrid(
            month = month,
            selection = selection,
            onDayClick = { day -> selection = DaySelection.Single(day.date) },
            modifier = Modifier
                .width(336.dp)
                .height(288.dp),
        )
    }
}

@Composable
@DocSample(needScreenshot = false)
fun CalendarGrid_UnavailableDays() {
    composableCodeSnippet {
        val month = remember { CalendarMonth.of(2026, 11) }
        val unavailable = remember { setOf(DayDate(2026, 11, 20), DayDate(2026, 11, 21)) }
        var selection by remember { mutableStateOf<DaySelection?>(null) }
        CalendarGrid(
            month = month,
            selection = selection,
            onDayClick = { day ->
                selection = when (val current = selection) {
                    is DaySelection.PendingRange -> DaySelection.Range(current.start, day.date)
                    null,
                    is DaySelection.Single,
                    is DaySelection.Range,
                    -> DaySelection.PendingRange(day.date)
                }
            },
            today = DayDate(2026, 11, 19),
            isDayEnabled = { it !in unavailable },
            modifier = Modifier
                .width(336.dp)
                .height(288.dp),
        )
    }
}

@Composable
@DocSample(needScreenshot = false)
fun CalendarGrid_CellContentDescription() {
    composableCodeSnippet {
        val month = remember { CalendarMonth.of(2026, 11) }
        CalendarGrid(
            month = month,
            selection = null,
            onDayClick = { /* handle */ },
            cellContentDescription = { cell ->
                if (cell.isOutOfPeriod) null else "${cell.label}.${cell.date.month}.${cell.date.year}"
            },
            modifier = Modifier
                .width(336.dp)
                .height(288.dp),
        )
    }
}

@Composable
@DocSample(needScreenshot = false)
fun CalendarGrid_Style() {
    composableCodeSnippet {
        CalendarGridStyle.builder()
            .cellExternalShape(placeholder(RoundedCornerShape(8.dp), "/** Токен формы */"))
            .cellInternalShape(placeholder(RoundedCornerShape(8.dp), "/** Токен формы */"))
            .cellTextStyle(placeholder(TextStyle.Default, "/** Токен типографики */"))
            .disabledAlpha(0.4f)
            .colors {
                cellBackground(
                    Color.Transparent.asStatefulBrush(
                        setOf(InteractiveState.Selected) to Color.LightGray,
                        setOf(GridItemRole.RangeMiddle) to Color.LightGray,
                        setOf(GridItemRole.RangeMiddle, GridItemExtraState.OutOfPeriod) to Color.DarkGray,
                    ),
                )
                cellTextColor(placeholder(Color.Black, "/** Токен цвета */"))
                cellStrokeColor(
                    Color.Transparent.asStatefulBrush(
                        setOf(GridItemExtraState.Current) to Color.Gray,
                    ),
                )
            }
            .dimensions {
                cellStrokeWidth(1.dp)
                horizontalGap(4.dp)
                verticalGap(4.dp)
                indicatorSize(4.dp)
                indicatorGap(2.dp)
                indicatorBottomPadding(4.dp)
            }
            .style()
    }
}
