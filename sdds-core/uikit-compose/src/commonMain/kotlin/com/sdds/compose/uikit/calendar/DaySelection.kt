package com.sdds.compose.uikit.calendar

import androidx.compose.runtime.Immutable

/**
 * Выбор в календарной сетке.
 *
 * Суммарный тип, а не просто [DayDate], чтобы выбор диапазона добавился **аддитивно**:
 * новый вариант не ломает существующие вызовы и публичный API.
 *
 * Выбор привязан к дате, а не к ячейке страницы: одна и та же дата видима на нескольких
 * страницах календаря (свой день и «хвосты» соседних месяцев), и выбрана она везде одинаково.
 *
 * Какие варианты достижимы, решает [com.sdds.compose.uikit.CalendarSelectionMode]: он же определяет переходы между
 * ними (см. `resolveDayClick`). Значение, не соответствующее режиму, [CalendarState.selection]
 * приводит к режиму, а не отклоняет. [com.sdds.compose.uikit.CalendarSelectionMode.None] переходов не имеет вовсе и
 * существующую форму не меняет — такой выбор возможен, просто тапом его не создать.
 */
@Immutable
sealed interface DaySelection {

    /**
     * Одиночный выбор.
     * @property date Выбранная дата.
     */
    @Immutable
    data class Single(
        val date: DayDate,
    ) : DaySelection

    /**
     * Начало диапазона, конец ещё не выбран: первый тап в режиме
     * [com.sdds.compose.uikit.CalendarSelectionMode.Range]. От закрытого однодневного [Range] отличается тем, что
     * следующий тап **закроет** диапазон, а не начнёт новый.
     *
     * @property start Дата начала диапазона.
     */
    @Immutable
    data class PendingRange(
        val start: DayDate,
    ) : DaySelection

    /**
     * Закрытый диапазон включительно от [start] до [end]; второй тап в режиме
     * [com.sdds.compose.uikit.CalendarSelectionMode.Range].
     *
     * @property start Дата начала диапазона.
     * @property end Дата конца диапазона; не раньше [start].
     */
    @Immutable
    data class Range(
        val start: DayDate,
        val end: DayDate,
    ) : DaySelection {

        init {
            require(end >= start) { "end=$end должен быть не раньше start=$start" }
        }
    }
}
