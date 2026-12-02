package com.sdds.compose.uikit

import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * Режим выбора календаря. Определяет и достигимые варианты [DaySelection], и переходы между
 * ними по тапу.
 */
enum class CalendarSelectionMode {

    /** Одна дата: каждый тап заменяет выбор. */
    Single,

    /**
     * Диапазон из двух тапов: первый задаёт начало ([DaySelection.PendingRange]), второй
     * закрывает диапазон ([DaySelection.Range]). Тап раньше начала начинает новый диапазон
     * заново, тап при закрытом диапазоне — тоже.
     */
    Range,
}

/**
 * Состояние календаря: страница листания месяцев + выбор (день или диапазон).
 *
 * Создаётся через [rememberCalendarState]. Обёртка над [PagerState] (pageCount = число
 * месяцев диапазона). Selection живёт **выше** пейджера (design.md, Decision 6):
 * при клике по дню соседнего месяца страница перелистывается, а выбор сохраняется —
 * он привязан к [DayDate] и «переезжает» вместе со свайпом.
 *
 * [currentMonth] — производная от текущей страницы, отдельного «месяца в состоянии» нет:
 * единственный источник правды о показываемом месяце — это сам пейджер.
 */
@Stable
class CalendarState internal constructor(
    /** Источник страниц; доступен для программной прокрутки (`animateScrollToPage`). */
    val pagerState: PagerState,
    internal val pageBase: Int,
    internal val pageCount: Int,
    internal val weekStartDay: DayOfWeek,
    /** Режим выбора; задается при создании и не меняется. */
    val mode: CalendarSelectionMode,
) {

    private var selectionState by mutableStateOf<DaySelection?>(null)

    /**
     * Текущий выбор или `null`. Присваивание допустимо извне (программный сброс/выбор).
     *
     * Значение приводится к [mode]: режим и выбор образуют один инвариант, поэтому
     * «диапазон в режиме одиночного выбора» выразить нельзя, а не противоречащее режиму
     * значение молча приводится к ближайшему осмысленному (см. [DaySelection.forMode]).
     */
    var selection: DaySelection?
        get() = selectionState
        set(value) {
            selectionState = value.forMode(mode)
        }

    /** Месяц текущей страницы листания. */
    val currentMonth: CalendarMonth
        get() = CalendarMonth.fromOrdinal(pageBase + pagerState.currentPage, weekStartDay)

    /** Страница, на которой находится [month] (может выходить за [0, pageCount)). */
    internal fun pageOf(month: CalendarMonth): Int = month.ordinal - pageBase

    /** Месяц на странице [page] в границах диапазона листания. */
    internal fun monthAt(page: Int): CalendarMonth =
        CalendarMonth.fromOrdinal(pageBase + page.coerceIn(0, pageCount - 1), weekStartDay)
}

/**
 * Создаёт и запоминает [CalendarState].
 *
 * @param initialMonth Первоначально показываемый месяц (и его [CalendarMonth.weekStartDay]).
 * @param monthRange Ограничение листания, например
 * `CalendarMonth.of(2026, 10)..CalendarMonth.of(2026, 12)`. По умолчанию — весь
 * поддерживаемый диапазон лет (1..9999): практически без ограничений, но с конечным
 * числом страниц.
 * @param mode Режим выбора (см. [CalendarSelectionMode]).
 * @param initialSelection Изначальный выбор или `null`; приводится к [mode].
 */
@Composable
fun rememberCalendarState(
    initialMonth: CalendarMonth,
    monthRange: ClosedRange<CalendarMonth>? = null,
    mode: CalendarSelectionMode = CalendarSelectionMode.Single,
    initialSelection: DaySelection? = null,
): CalendarState {
    val base = monthRange?.start?.ordinal ?: MIN_MONTH_ORDINAL
    val count = ((monthRange?.endInclusive?.ordinal ?: MAX_MONTH_ORDINAL) - base + 1)
        .coerceAtLeast(1)
    val initialPage = (initialMonth.ordinal - base).coerceIn(0, count - 1)

    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { count })
    return remember(pagerState) {
        CalendarState(pagerState, base, count, initialMonth.weekStartDay, mode).apply {
            selection = initialSelection
        }
    }
}

/**
 * Приводит выбор к режиму вместо отказа: [CalendarSelectionMode.Single] не хранит диапазон,
 * [CalendarSelectionMode.Range] не хранит одиночный день.
 *
 * Одиночный выбор в режиме диапазона становится закрытым однодневным диапазоном — тап по
 * такому дню позже начнёт новый диапазон, как по любому закрытому.
 */
internal fun DaySelection?.forMode(mode: CalendarSelectionMode): DaySelection? = when {
    this == null -> null

    mode == CalendarSelectionMode.Single -> when (this) {
        is DaySelection.Single -> this
        is DaySelection.PendingRange -> DaySelection.Single(start)
        is DaySelection.Range -> DaySelection.Single(start)
    }

    else -> when (this) {
        is DaySelection.Single -> DaySelection.Range(date, date)
        else -> this
    }
}

/**
 * Результат клика по дню (чистая логика [Calendar], без Compose — покрыта юнит-тестами).
 *
 * @property selection Новый выбор или `null`, если клик не должен ничего менять
 * (например, день за пределами диапазона листания).
 * @property pageToScroll Страница, к которой нужно прокрутить пейджер, или `null`.
 */
internal class DayClickAction(
    val selection: DaySelection?,
    val pageToScroll: Int?,
)

/**
 * Правило клика (design.md, Decision 6): если день чужого месяца, клик **перелистывает к
 * этому месяцу** и применяет выбор; если месяц чужого дня лежит за границами листания —
 * клик no-op. Правило одинаково для обоих режимов, поэтому отделено от перехода выбора:
 * сначала считается следующий выбор ([nextSelection]), потом — надо ли листать.
 */
internal fun resolveDayClick(
    day: CalendarDay,
    mode: CalendarSelectionMode,
    current: DaySelection?,
    pageBase: Int,
    pageCount: Int,
    weekStartDay: DayOfWeek,
): DayClickAction {
    val next = nextSelection(day.date, mode, current)
    if (!day.isOutOfMonth) return DayClickAction(selection = next, pageToScroll = null)

    val targetPage = CalendarMonth.of(day.date.year, day.date.month, weekStartDay).ordinal - pageBase
    return if (targetPage in 0 until pageCount) {
        DayClickAction(selection = next, pageToScroll = targetPage)
    } else {
        DayClickAction(selection = null, pageToScroll = null)
    }
}

/**
 * Следующий выбор по тапу в день [date] (переходы как в `updateDateSelection` Material):
 *
 * - одиночный режим — всегда [DaySelection.Single], повторный тап по тому же дню ничего
 *   не снимает (присваивание равного значения не вызывает реконпозицию);
 * - пусто или закрытый диапазон — новое начало [DaySelection.PendingRange];
 * - незакрытый диапазон и `date >= start` — закрытый [DaySelection.Range] (при равенстве дат
 *   получается однодневный);
 * - незакрытый диапазон и `date < start` — старый отбрасывается, началом становится [date].
 */
internal fun nextSelection(
    date: DayDate,
    mode: CalendarSelectionMode,
    current: DaySelection?,
): DaySelection = if (mode == CalendarSelectionMode.Single) {
    DaySelection.Single(date)
} else {
    when (current) {
        null,
        is DaySelection.Range,
        // Одиночный выбор в режиме диапазона нормализован в закрытый однодневный, но функция
        // чистая и может быть вызвана с ним напрямую — трактуем его так же.
        is DaySelection.Single,
        -> DaySelection.PendingRange(date)

        is DaySelection.PendingRange -> if (date >= current.start) {
            DaySelection.Range(current.start, date)
        } else {
            DaySelection.PendingRange(date)
        }
    }
}

// Границы поддерживаемых дат DayDate (годы 1..9999) в нумерации CalendarMonth.ordinal.
private const val MIN_MONTH_ORDINAL = 12 * 1
private const val MAX_MONTH_ORDINAL = 12 * 9999 + 11
