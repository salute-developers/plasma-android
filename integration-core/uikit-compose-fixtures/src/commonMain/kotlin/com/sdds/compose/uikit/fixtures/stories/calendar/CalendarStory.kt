package com.sdds.compose.uikit.fixtures.stories.calendar

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import com.sdds.compose.sandbox.ComposeBaseStory
import com.sdds.compose.uikit.Calendar
import com.sdds.compose.uikit.CalendarMonth
import com.sdds.compose.uikit.CalendarSelectionMode
import com.sdds.compose.uikit.CalendarStyle
import com.sdds.compose.uikit.DayDate
import com.sdds.compose.uikit.DayOfWeek
import com.sdds.compose.uikit.fixtures.stories.CalendarUiStatePropertiesProducer
import com.sdds.compose.uikit.fixtures.stories.CalendarUiStateTransformer
import com.sdds.compose.uikit.rememberCalendarState
import com.sdds.sandbox.ComponentKey
import com.sdds.sandbox.Story
import com.sdds.sandbox.StoryUiState
import com.sdds.sandbox.UiState

/**
 * Составной календарь: заголовок месяца, строка дней недели и листание месяцев.
 *
 * «Сегодня» и диапазон листания задаются настройками стори, чтобы сценарии были
 * воспроизводимыми: компонент сознательно не читает системные часы.
 */
@StoryUiState
data class CalendarUiState(
    override val variant: String = "",
    override val appearance: String = "",
    val withToday: Boolean = true,
    val limitedRange: Boolean = false,
    val weekStartDay: DayOfWeek = DayOfWeek.MONDAY,
    val selectionMode: CalendarSelectionMode = CalendarSelectionMode.Single,
) : UiState {

    override fun updateVariant(appearance: String, variant: String): UiState {
        return copy(appearance = appearance, variant = variant)
    }
}

@Story(componentId = "Calendar")
object CalendarStory : ComposeBaseStory<CalendarUiState, CalendarStyle>(
    ComponentKey.Calendar,
    CalendarUiState(),
    CalendarUiStatePropertiesProducer,
    CalendarUiStateTransformer,
) {

    @Composable
    override fun BoxScope.Content(
        style: CalendarStyle,
        state: CalendarUiState,
    ) {
        // rememberCalendarState запоминается один раз на композицию, поэтому смену начала
        // недели, диапазона и режима выбора подхватываем пересозданием подобласти.
        key(state.weekStartDay, state.limitedRange, state.selectionMode) {
            val currentMonth = CalendarMonth.of(TODAY.year, TODAY.month, state.weekStartDay)
            val calendarState = rememberCalendarState(
                initialMonth = currentMonth,
                monthRange = state.monthRange(currentMonth),
                mode = state.selectionMode,
            )
            Calendar(
                state = calendarState,
                modifier = Modifier.fillMaxWidth(),
                today = if (state.withToday) TODAY else null,
                style = style,
            )
        }
    }

    @Composable
    override fun Preview(
        style: CalendarStyle,
        key: ComponentKey,
    ) {
        val calendarState = rememberCalendarState(
            initialMonth = CalendarMonth.of(TODAY.year, TODAY.month),
        )
        Calendar(
            state = calendarState,
            modifier = Modifier.fillMaxWidth(),
            today = TODAY,
            style = style,
        )
    }
}

/**
 * Ограничение листания для сценария «календарь с диапазоном»: три месяца вокруг текущего.
 * Клик по дню соседнего месяца за этой границей не должен ни выбирать, ни листать.
 */
private fun CalendarUiState.monthRange(currentMonth: CalendarMonth): ClosedRange<CalendarMonth>? {
    return if (limitedRange) {
        currentMonth.previousMonth()..currentMonth.nextMonth()
    } else {
        null
    }
}

// Фиксированная «сегодняшняя» дата: детерминированные сценарии вместо системных часов.
private val TODAY = DayDate(2026, 11, 19)
