package com.sdds.compose.uikit.fixtures.stories.calendargrid

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sdds.compose.sandbox.ComposeBaseStory
import com.sdds.compose.uikit.CalendarGrid
import com.sdds.compose.uikit.CalendarGridStyle
import com.sdds.compose.uikit.CalendarSelectionMode
import com.sdds.compose.uikit.calendar.CalendarMonth
import com.sdds.compose.uikit.calendar.DayDate
import com.sdds.compose.uikit.calendar.DayOfWeek
import com.sdds.compose.uikit.calendar.DaySelection
import com.sdds.compose.uikit.fixtures.stories.CalendarGridUiStatePropertiesProducer
import com.sdds.compose.uikit.fixtures.stories.CalendarGridUiStateTransformer
import com.sdds.sandbox.ComponentKey
import com.sdds.sandbox.StateValueTransformer
import com.sdds.sandbox.Story
import com.sdds.sandbox.StoryProperty
import com.sdds.sandbox.StoryUiState
import com.sdds.sandbox.UiState

/**
 * Сетка одного месяца без обвязки календаря: проверка форм по ролям выбора, приглушения чужих
 * дней и геометрии, которая у сетки своя.
 *
 * Сетке нужна собственная история, хотя самостоятельного компонента она не образует: её стиль
 * аннотирован `@ApiInfo`, поэтому `CalendarGrid` попадает в api-мету `uikit-compose` как отдельный
 * компонент, а плагин превью требует историю на каждую запись меты
 * (`preview-compose-plugin/StyleFactoryCoverageTest`). Тот же приём у других несамостоятельных
 * компонентов со своим стилем — `SegmentItem`, `AccordionItem`, `ListItem`.
 *
 * Выбор здесь свой, выдуманный стори: правила перехода выбора живут внутри календаря
 * (`internal/calendar/`) и наружу не отдаются, сетка их не знает.
 */
@StoryUiState
data class CalendarGridUiState(
    override val variant: String = "",
    override val appearance: String = "",
    @StoryProperty(transformedBy = CalendarGridYearTransformer::class)
    val year: Int = 2026,
    @StoryProperty(transformedBy = CalendarGridMonthTransformer::class)
    val month: Int = 11,
    val weekStartDay: DayOfWeek = DayOfWeek.MONDAY,
    val withToday: Boolean = true,
    val selectionMode: CalendarSelectionMode = CalendarSelectionMode.Single,
) : UiState {

    override fun updateVariant(appearance: String, variant: String): UiState {
        return copy(appearance = appearance, variant = variant)
    }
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
        // Дата месяца строится из настроек, а выбор живёт локально: при смене месяца, года,
        // начала недели или режима выбора подобласть пересоздаётся вместе с выбором.
        key(state.year, state.month, state.weekStartDay, state.selectionMode) {
            val month = CalendarMonth.of(state.year, state.month, state.weekStartDay)
            var selection by remember { mutableStateOf<DaySelection?>(DaySelection.Single(TODAY)) }
            CalendarGrid(
                month = month,
                selection = selection,
                onDayClick = { day ->
                    selection = nextDemoSelection(state.selectionMode, selection, day.date)
                },
                today = if (state.withToday) TODAY else null,
                style = style,
                modifier = Modifier
                    .width(GRID_WIDTH)
                    .height(GRID_HEIGHT),
            )
        }
    }

    @Composable
    override fun Preview(
        style: CalendarGridStyle,
        key: ComponentKey,
    ) {
        CalendarGrid(
            month = CalendarMonth.of(TODAY.year, TODAY.month),
            selection = PREVIEW_RANGE,
            onDayClick = {},
            today = TODAY,
            style = style,
            modifier = Modifier
                .width(GRID_WIDTH)
                .height(GRID_HEIGHT),
        )
    }
}

/**
 * Следующий выбор по тапу — упрощённая версия для демонстрации: одиночный выбор снимается
 * повторным тапом, диапазон собирается двумя тапами независимо от порядка. Настоящие правила
 * перехода принадлежат календарю, а не сетке.
 */
private fun nextDemoSelection(
    mode: CalendarSelectionMode,
    current: DaySelection?,
    date: DayDate,
): DaySelection? = when (mode) {
    CalendarSelectionMode.None -> null

    CalendarSelectionMode.Single ->
        if (current is DaySelection.Single && current.date == date) null else DaySelection.Single(date)

    CalendarSelectionMode.Range -> when (current) {
        is DaySelection.PendingRange -> DaySelection.Range(minOf(current.start, date), maxOf(current.start, date))
        else -> DaySelection.PendingRange(date)
    }
}

/**
 * Ограничивает год, введённый в панели настроек.
 *
 * Границы уже, чем диапазон [DayDate] (1..9999), ровно на год с каждого края: сетка всегда
 * 6×7 и добирает ряды днями соседей, поэтому январю 1-го года при неделе не с понедельника
 * нужен нулевой год, а декабрю 9999-го — 10000-й, которые [DayDate] отвергает. Внутри
 * 2..9998 произвольный месяц построим при любом начале недели.
 */
internal object CalendarGridYearTransformer : StateValueTransformer<Int, Int> {
    override fun transform(input: Int): Int = input.coerceIn(MIN_SAFE_YEAR, MAX_SAFE_YEAR)
}

/** Ограничивает месяц, введённый в панели настроек: [CalendarMonth.of] принимает только 1..12. */
internal object CalendarGridMonthTransformer : StateValueTransformer<Int, Int> {
    override fun transform(input: Int): Int = input.coerceIn(MIN_MONTH, MAX_MONTH)
}

// Высота должна быть ограничена: строки сетки делят предложенное пространство шестью равными
// долями, а токена размера ячейки в стиле нет. Значения ширины — как стилевой токен календаря.
private val GRID_WIDTH = 336.dp
private val GRID_HEIGHT = 288.dp

private val TODAY = DayDate(2026, 11, 19)

// Диапазон для карточки компонента: в кадре остаются начало, середина и конец пояса.
private val PREVIEW_RANGE = DaySelection.Range(DayDate(2026, 11, 19), DayDate(2026, 11, 25))

// Годы, внутри которых любой месяц построим при любом начале недели (см. CalendarGridYearTransformer).
private const val MIN_SAFE_YEAR = 2
private const val MAX_SAFE_YEAR = 9998
private const val MIN_MONTH = 1
private const val MAX_MONTH = 12
