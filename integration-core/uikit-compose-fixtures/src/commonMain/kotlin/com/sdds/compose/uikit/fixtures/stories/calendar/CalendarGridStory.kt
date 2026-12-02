package com.sdds.compose.uikit.fixtures.stories.calendar

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.sdds.compose.sandbox.ComposeBaseStory
import com.sdds.compose.uikit.CalendarGrid
import com.sdds.compose.uikit.CalendarGridStyle
import com.sdds.compose.uikit.CalendarMonth
import com.sdds.compose.uikit.DayDate
import com.sdds.compose.uikit.DayOfWeek
import com.sdds.compose.uikit.DaySelection
import com.sdds.compose.uikit.fixtures.stories.CalendarGridUiStatePropertiesProducer
import com.sdds.compose.uikit.fixtures.stories.CalendarGridUiStateTransformer
import com.sdds.sandbox.ComponentKey
import com.sdds.sandbox.Story
import com.sdds.sandbox.StoryUiState
import com.sdds.sandbox.UiState

/**
 * Изолированная сетка одного месяца: проверяется только рендер ячеек и их состояний,
 * без заголовка и без листания.
 */
@StoryUiState
data class CalendarGridUiState(
    override val variant: String = "",
    override val appearance: String = "",
    val month: CalendarGridDemoMonth = CalendarGridDemoMonth.NOVEMBER_2026,
    val weekStartDay: DayOfWeek = DayOfWeek.MONDAY,
    val withToday: Boolean = true,
) : UiState {

    override fun updateVariant(appearance: String, variant: String): UiState {
        return copy(appearance = appearance, variant = variant)
    }
}

/**
 * Месяцы, на которых видно разную геометрию сетки: всегда 6 рядов, но разное число
 * «своих» дней и разный добор соседними месяцами.
 */
enum class CalendarGridDemoMonth(val year: Int, val month: Int) {
    NOVEMBER_2026(2026, 11),
    FEBRUARY_2026(2026, 2),
    FEBRUARY_2028_LEAP(2028, 2),
    JANUARY_2027(2027, 1),
}

@Story(componentId = "CalendarGrid")
object CalendarGridStory : ComposeBaseStory<CalendarGridUiState, CalendarGridStyle>(
    ComponentKey.CalendarGrid,
    CalendarGridUiState(),
    CalendarGridUiStatePropertiesProducer,
    CalendarGridUiStateTransformer,
) {

    @Composable
    override fun BoxScope.Content(
        style: CalendarGridStyle,
        state: CalendarGridUiState,
    ) {
        var selection by remember(state.month, state.weekStartDay) {
            mutableStateOf<DayDate?>(null)
        }
        val month = CalendarMonth.of(state.month.year, state.month.month, state.weekStartDay)
        CalendarGrid(
            month = month,
            selection = selection?.let { DaySelection.Single(it) },
            onDayClick = { day -> selection = day.date },
            modifier = Modifier.fillMaxWidth(),
            today = TODAY.takeIf { state.withToday },
            style = style,
        )
    }

    @Composable
    override fun Preview(
        style: CalendarGridStyle,
        key: ComponentKey,
    ) {
        CalendarGrid(
            month = CalendarMonth.of(TODAY.year, TODAY.month),
            selection = DaySelection.Single(TODAY),
            onDayClick = {},
            modifier = Modifier.fillMaxWidth(),
            today = TODAY,
            style = style,
        )
    }
}

private val TODAY = DayDate(2026, 11, 19)
