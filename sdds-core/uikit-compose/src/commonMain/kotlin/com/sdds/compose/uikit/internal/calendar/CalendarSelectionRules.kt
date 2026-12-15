package com.sdds.compose.uikit.internal.calendar

import com.sdds.compose.uikit.Calendar
import com.sdds.compose.uikit.CalendarSelectionMode
import com.sdds.compose.uikit.GridItemRole
import com.sdds.compose.uikit.calendar.CalendarDay
import com.sdds.compose.uikit.calendar.DayDate
import com.sdds.compose.uikit.calendar.DaySelection
import com.sdds.compose.uikit.internal.grid.GridCellShapes

/**
 * Правило клика (design.md, Decision 6): если день чужого месяца, клик **перелистывает к
 * этому месяцу** и применяет выбор; если месяц чужого дня лежит за границами листания —
 * клик no-op. Правило одинаково для любого режима выбора, поэтому отделено от перехода
 * выбора: сначала считается следующий выбор ([nextSelection]), потом — надо ли листать.
 *
 * Перелистывание — отклик на сам тап по чужому дню, а не на смену выбора: такой день листает и
 * когда выбирает, и когда снимает выбор, и когда выбора нет вовсе —
 * [CalendarSelectionMode.None] запрещает переходы выбора, но не навигацию. Листать нечего в двух
 * случаях: месяц тапаемого дня лежит за границами листания или сам день недоступен, и оба отсекаются
 * ниже до расчёта страницы.
 *
 * Недоступный по [isDayEnabled] день игнорируется целиком и тоже не листает страницу: тап по
 * такому дню не имеет исхода ни на каком уровне, включая «хвост» соседнего месяца, который сам
 * по себе перелистывает (design.md, Decision 23).
 */
internal fun resolveDayClick(
    day: CalendarDay,
    mode: CalendarSelectionMode,
    current: DaySelection?,
    pageBase: Int,
    pageCount: Int,
    isDayEnabled: (DayDate) -> Boolean = { true },
): DayClickAction {
    if (!isDayEnabled(day.date)) return DayClickAction(SelectionChange.Keep, pageToScroll = null)
    val change = nextSelection(day.date, mode, current, isDayEnabled)
    if (!day.isOutOfMonth) return DayClickAction(change, pageToScroll = null)

    // Ординаль месяца считается арифметически: от начала недели он не зависит, а построение
    // `CalendarMonth` здесь падало бы на месяце вне поддерживаемых дат — ровно на том «хвосте»
    // декабря 9999-го (или января 1-го года), который виден на крайней странице и никуда вести
    // не должен. Границы страниц уже срезаны до месяцев, чью сетку можно построить, поэтому
    // проверка страницы раньше построения месяца ничего построимого не отсекает.
    val targetPage = monthOrdinalOf(day.date) - pageBase
    return if (targetPage in 0 until pageCount) {
        DayClickAction(change, pageToScroll = targetPage)
    } else {
        DayClickAction(SelectionChange.Keep, pageToScroll = null)
    }
}

/**
 * Исход тапа для дня [date] — тот же переход, что у тапа в период из одного дня: правила
 * описаны у [nextSelection] по [CalendarPeriod].
 */
internal fun nextSelection(
    date: DayDate,
    mode: CalendarSelectionMode,
    current: DaySelection?,
    isDayEnabled: (DayDate) -> Boolean = { true },
): SelectionChange = nextSelection(
    period = CalendarPeriod(start = date, endInclusive = date),
    mode = mode,
    current = current,
    isDayEnabled = isDayEnabled,
)

/**
 * Что тап делает с выбором. Три исхода вместо `DaySelection?`, потому что «менять нечего» и
 * «снять выбор» — разные события: первое должно оставить состояние в покое (в
 * [CalendarSelectionMode.None] тап не меняет выбор — design.md, Decision 14), второе —
 * опустить его (design.md, Decision 21). Исход выбора не влияет на перелистывание: оно
 * считается отдельно, см. [resolveDayClick].
 */
internal sealed interface SelectionChange {

    /** Выбор остаётся как был. */
    data object Keep : SelectionChange

    /** Выбор снимается — становится пустым. */
    data object Clear : SelectionChange

    /** Выбор становится [selection]. */
    data class To(val selection: DaySelection) : SelectionChange
}

/**
 * Выбор, который должен получиться после тапа: [SelectionChange.Keep] оставляет [current],
 * [SelectionChange.Clear] опускает его, [SelectionChange.To] задаёт новый.
 */
internal fun SelectionChange.resultingSelection(current: DaySelection?): DaySelection? = when (this) {
    SelectionChange.Keep -> current
    SelectionChange.Clear -> null
    is SelectionChange.To -> selection
}

/**
 * Результат клика по дню (чистая логика [Calendar], без Compose — покрыта юнит-тестами).
 *
 * @property change Исход тапа для выбора: остаться, снять или перейти; днём за пределами
 * диапазона листания — [SelectionChange.Keep].
 * @property pageToScroll Страница, к которой нужно прокрутить пейджер, или `null`. Для чужого дня
 * считается независимо от [change]: тап по нему листает и тогда, когда выбор не меняется.
 */
internal class DayClickAction(
    val change: SelectionChange,
    val pageToScroll: Int?,
)

/**
 * Приводит выбор к режиму вместо отказа: [CalendarSelectionMode.Single] не хранит диапазон,
 * [CalendarSelectionMode.Range] не хранит одиночный день.
 *
 * Одиночный выбор в режиме диапазона становится закрытым однодневным диапазоном — тап по
 * такому дню позже начнёт новый диапазон, как по любому закрытому.
 *
 * [CalendarSelectionMode.None] ничего не приводит: у него нет своей формы выбора, он запрещает
 * только переходы по тапу, поэтому заданный снаружи выбор сохраняется и продолжает рисоваться.
 */
internal fun DaySelection?.forMode(mode: CalendarSelectionMode): DaySelection? = when (mode) {
    CalendarSelectionMode.None -> this

    CalendarSelectionMode.Single -> when (this) {
        null -> null
        is DaySelection.Single -> this
        is DaySelection.PendingRange -> DaySelection.Single(start)
        is DaySelection.Range -> DaySelection.Single(start)
    }

    CalendarSelectionMode.Range -> when (this) {
        null -> null
        is DaySelection.Single -> DaySelection.Range(date, date)
        is DaySelection.PendingRange -> this
        is DaySelection.Range -> this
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
internal fun roleFor(date: DayDate, selection: DaySelection?): GridItemRole =
    roleForPeriod(CalendarPeriod(start = date, endInclusive = date), selection)
