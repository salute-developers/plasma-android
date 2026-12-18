package com.sdds.compose.uikit.internal.calendar

import com.sdds.compose.uikit.CalendarSelectionMode
import com.sdds.compose.uikit.CalendarType
import com.sdds.compose.uikit.GridItemRole
import com.sdds.compose.uikit.calendar.DayDate
import com.sdds.compose.uikit.calendar.DaySelection

/**
 * Период сетки календаря — непрерывный интервал дней от [start] до [endInclusive] включительно:
 * день, месяц, четверть или год в зависимости от [com.sdds.compose.uikit.CalendarType].
 *
 * Периоды выровнены по своим границам: месяц начинается первым числом, четверть — первым числом
 * своего первого месяца, год — первым января. Благодаря этому тап даёт выбор, стоящий ровно на
 * границе периода ([nextSelection]), а чужой (программный) выбор необязательно приводить к
 * границам — достаточно пересечь период с ним ([roleForPeriod]).
 *
 * Страницы периодов конечны так же, как и даты: за границы поддерживаемых годов периоды не
 * строятся, иначе [DayDate] отклонил бы дату.
 *
 * @property start Первый день периода.
 * @property endInclusive Последний день периода включительно.
 */
internal data class CalendarPeriod(
    val start: DayDate,
    val endInclusive: DayDate,
) {

    /** Год, в котором начинается период. */
    val year: Int get() = start.year

    /** Номер месяца (1..12), с которого начинается период. */
    val month: Int get() = start.month

    /** Номер четверти (1..4) года [year]; осмыслен только для периода, выровненного по четверти. */
    val quarter: Int get() = (start.month - 1) / MONTHS_IN_QUARTER + 1

    /** Содержит ли период дату [date]. */
    operator fun contains(date: DayDate): Boolean = start <= date && date <= endInclusive

    /** Пересекается ли период с интервалом [range] — то есть доступен ли он при таком ограничении. */
    fun intersects(range: ClosedRange<DayDate>): Boolean =
        start <= range.endInclusive && endInclusive >= range.start

    /**
     * Есть ли в периоде день, недоступный по [isDayEnabled]; перебор от [start] до
     * [endInclusive] включительно, выход на первом попадании.
     *
     * Нужен только закрытию диапазона: длина периода здесь — расстояние между двумя тапами, а не
     * размер месяца или года, поэтому день перебирается днём. Предикат на этом пути вызывается на
     * каждый день кандидата, за что в KDoc `rememberCalendarState` он назван дешёвым.
     */
    fun containsDisabledDay(isDayEnabled: (DayDate) -> Boolean): Boolean {
        var date = start
        while (date < endInclusive) {
            if (!isDayEnabled(date)) return true
            date = date.nextDay()
        }
        // Последний день проверяется отдельно: шаг за него сделал бы дату за пределами
        // поддерживаемых годов (31 декабря 9999-го — крайний период листания).
        return date == endInclusive && !isDayEnabled(endInclusive)
    }
}

/** Период типа [type], содержащий дату [date]. */
internal fun periodOf(date: DayDate, type: CalendarType): CalendarPeriod = when (type) {
    CalendarType.Days -> CalendarPeriod(date, date)
    CalendarType.Months -> monthPeriod(date.year, date.month)
    CalendarType.Quarters -> quarterPeriod(date.year, (date.month - 1) / MONTHS_IN_QUARTER + 1)
    CalendarType.Years -> yearPeriod(date.year)
}

/** Период месяца [month] года [year]. */
internal fun monthPeriod(year: Int, month: Int): CalendarPeriod = CalendarPeriod(
    start = DayDate.firstOfMonth(year, month),
    endInclusive = lastDayOfMonth(year, month),
)

/** Период четверти [quarter] (1..4) года [year]. */
internal fun quarterPeriod(year: Int, quarter: Int): CalendarPeriod {
    require(quarter in 1..QUARTERS_IN_YEAR) {
        "quarter=$quarter должен быть в диапазоне 1..$QUARTERS_IN_YEAR"
    }
    val firstMonth = (quarter - 1) * MONTHS_IN_QUARTER + 1
    return CalendarPeriod(
        start = DayDate.firstOfMonth(year, firstMonth),
        endInclusive = lastDayOfMonth(year, firstMonth + MONTHS_IN_QUARTER - 1),
    )
}

/** Период года [year]. */
internal fun yearPeriod(year: Int): CalendarPeriod = CalendarPeriod(
    start = DayDate.firstOfMonth(year, 1),
    endInclusive = lastDayOfMonth(year, MONTHS_IN_YEAR),
)

/**
 * Абсолютный номер страницы типа [type], на которую попадает месяц с порядковым номером
 * [monthOrdinal] ([com.sdds.compose.uikit.calendar.CalendarMonth.ordinal]): сам месяц для [CalendarType.Days],
 * год дляь[CalendarType.Months] и [CalendarType.Quarters], номер окна для [CalendarType.Years].
 *
 * Номера возрастают вместе со временем и идут подряд — по разности номеров считаются и число
 * страниц, и смещение начальной страницы относительно границы листания.
 *
 * Расчёт идёт по номеру месяца, а не по [com.sdds.compose.uikit.calendar.CalendarMonth]: тот строит все 42 ячейки,
 * а страницы считают и по краям диапазона, где соседние дни выходят за поддерживаемые даты.
 */
internal fun periodPageKey(monthOrdinal: Int, type: CalendarType): Int = when (type) {
    CalendarType.Days -> monthOrdinal
    CalendarType.Months, CalendarType.Quarters -> yearOf(monthOrdinal)
    CalendarType.Years -> yearWindowOf(yearOf(monthOrdinal))
}

/**
 * Число страниц типа [type], на которые помещаются месяцы от [firstMonthOrdinal] до
 * [lastMonthOrdinal] включительно ([com.sdds.compose.uikit.calendar.CalendarMonth.ordinal]).
 *
 * Границы листания — месячные при любом типе: они говорят, какие *дни* разрешены, а страницы
 * просто накрывают этот диапазон окнами своего типа. Отсюда «первое окно может быть частично
 * недоступно»: ячейки за диапазоном остаются в сетке, но оказываются вне разрешения.
 */
internal fun periodPageCount(
    type: CalendarType,
    firstMonthOrdinal: Int,
    lastMonthOrdinal: Int,
): Int = (periodPageKey(lastMonthOrdinal, type) - periodPageKey(firstMonthOrdinal, type) + 1)
    .coerceAtLeast(1)

/** Год месяца с порядковым номером [monthOrdinal]. */
internal fun yearOf(monthOrdinal: Int): Int = monthOrdinal.floorDiv(MONTHS_IN_YEAR)

/** Номер месяца (1..12) месяца с порядковым номером [monthOrdinal]. */
internal fun monthOf(monthOrdinal: Int): Int = monthOrdinal.mod(MONTHS_IN_YEAR) + 1

/**
 * Порядковый номер месяца ([com.sdds.compose.uikit.calendar.CalendarMonth.ordinal]),
 * в который попадает дата [date].
 */
internal fun monthOrdinalOf(date: DayDate): Int = date.year * MONTHS_IN_YEAR + date.month - 1

/**
 * Первая дата страницы типа [type] с абсолютным номером [pageKey] — обратная к [periodPageKey].
 * Она же якорь смены уровня: поднявшись или спустившись, листание ставится на страницу,
 * содержащую ту же дату, и экран не уезжает в начало диапазона (design.md, Decision 17).
 */
internal fun periodPageStart(
    pageKey: Int,
    type: CalendarType,
): DayDate = when (type) {
    CalendarType.Days -> monthPeriod(yearOf(pageKey), monthOf(pageKey)).start
    CalendarType.Months -> monthPeriod(pageKey, 1).start
    CalendarType.Quarters -> quarterPeriod(pageKey, 1).start
    CalendarType.Years -> yearPeriod(yearWindowStart(pageKey)).start
}

/** Номер окна годов, содержащего [year]: окна начинаются от года 1 и содержат по 12 лет. */
internal fun yearWindowOf(year: Int): Int = (year - FIRST_SUPPORTED_YEAR) / YEARS_IN_WINDOW

/** Первый год окна [window]. */
internal fun yearWindowStart(window: Int): Int = window * YEARS_IN_WINDOW + FIRST_SUPPORTED_YEAR

/**
 * Ячейки страницы типа [type] с абсолютным номером [pageKey]: 12 месяцев, 4 четверти или 12 лет.
 *
 * Дни здесь не отдаются: их рисует [com.sdds.compose.uikit.CalendarGrid] по модели
 * [com.sdds.compose.uikit.calendar.CalendarMonth], где у ячейки есть
 * [com.sdds.compose.uikit.calendar.CalendarDay.isOutOfMonth] — права ли она в этой сетке, периоду неизвестно.
 *
 * Последнее окно годов бывает короче: годы за пределами поддерживаемых дат не создаются. Рядов
 * при этом всё равно [com.sdds.compose.uikit.rowCount] — сетке надо сообщить ряды явно, иначе короткая
 * страница получила бы более крупные ячейки.
 */
internal fun periodCellsOfPage(type: CalendarType, pageKey: Int): List<CalendarPeriod> = when (type) {
    CalendarType.Days -> error("Дни отдаёт CalendarMonth.days, а не периоды")

    CalendarType.Months -> (1..MONTHS_IN_YEAR).map { monthPeriod(pageKey, it) }

    CalendarType.Quarters -> (1..QUARTERS_IN_YEAR).map { quarterPeriod(pageKey, it) }

    CalendarType.Years -> {
        val start = yearWindowStart(pageKey)
        (start until start + YEARS_IN_WINDOW)
            .takeWhile { it <= LAST_SUPPORTED_YEAR }
            .map { yearPeriod(it) }
    }
}

/**
 * Роль периода [period] в выборе [selection] — обобщение `roleFor` на произвольный период.
 *
 * Период попадает в выбор одним из четырёх способов: содержит весь выбор (одиночная ячейка
 * диапазона), содержит его начало, содержит его конец, лежит внутри целиком. Иного не дано:
 * периоды одной сетки не перекрываются и заполняют линию времени без дыр.
 *
 * Одиночный выбор и незакрытый диапазон показываются как [com.sdds.compose.uikit.GridItemRole.Single]:
 * у незакрытого диапазона конца ещё нет, и скруглять не к чему.
 */
internal fun roleForPeriod(
    period: CalendarPeriod,
    selection: DaySelection?,
): GridItemRole = when (selection) {
    null -> GridItemRole.None

    is DaySelection.Single -> period.contains(selection.date).singleRole()

    is DaySelection.PendingRange -> period.contains(selection.start).singleRole()

    is DaySelection.Range -> when {
        period.contains(selection.start) && period.contains(selection.end) -> GridItemRole.Single
        period.contains(selection.start) -> GridItemRole.RangeStart
        period.contains(selection.end) -> GridItemRole.RangeEnd
        period.start > selection.start && period.endInclusive < selection.end -> GridItemRole.RangeMiddle
        else -> GridItemRole.None
    }
}

/**
 * Исход тапа в период [period] (см. [SelectionChange]):
 *
 * - [com.sdds.compose.uikit.CalendarSelectionMode.None] — [SelectionChange.Keep], тап ничего не меняет;
 * - одиночный режим — [DaySelection.Single] в начало периода; тап по ячейке, в которой уже
 *   лежит этот одиночный выбор, снимает его ([SelectionChange.Clear]) — выбрать и отказаться
 *   одним и тем же тапом (design.md, Decision 21);
 * - пусто, закрытый диапазон или одиночный выбор — новое начало [DaySelection.PendingRange];
 *   одиночный выбор в этом режиме нормализован в закрытый однодневный, но функция чистая и
 *   принимает его напрямую — трактуется так же;
 * - незакрытый диапазон и период не раньше начала — закрытый [DaySelection.Range] (тап по той
 *   же ячейке даёт диапазон ровно из одного периода);
 * - незакрытый диапазон и период раньше начала — старый отбрасывается, началом становится
 *   [CalendarPeriod.start].
 *
 * Начало берётся у [CalendarPeriod.start], а конец диапазона — у [CalendarPeriod.endInclusive]:
 * выбранный месяц заканчивается последним своим числом, а не первым числом следующего. Правила
 * переходов при этом общие с однодневным периодом (см. `nextSelection` по дате) — они про
 * последовательность тапов, а не про размер шага. Снятие выбора тоже общее: оно привязано к
 * тому, попадает ли выбранный день в тапнутый период, поэтому работает на любом уровне.
 *
 * [isDayEnabled] участвует только в закрытии диапазона: если хоть один день пояса от начала до
 * конца недоступен, тап не даёт исхода ([SelectionChange.Keep]) и начало остаётся незакрытым
 * (design.md, Decision 23). Предикат передаёт только вызывающий код уровня дней: на уровнях
 * месяцев, четвертей и лет недоступность отдельного дня не проверяется (`null`), там период
 * целиком доступен или нет через границы листания. Сам тап по недоступному дню отсекается
 * раньше, в `resolveDayClick`, поэтому здесь не проверяются ни начало диапазона, ни одиночный
 * выбор.
 */
internal fun nextSelection(
    period: CalendarPeriod,
    mode: CalendarSelectionMode,
    current: DaySelection?,
    isDayEnabled: ((DayDate) -> Boolean)? = null,
): SelectionChange = when (mode) {
    CalendarSelectionMode.None -> SelectionChange.Keep

    CalendarSelectionMode.Single -> if (current is DaySelection.Single && period.contains(current.date)) {
        SelectionChange.Clear
    } else {
        SelectionChange.To(DaySelection.Single(period.start))
    }

    CalendarSelectionMode.Range -> when (current) {
        null,
        is DaySelection.Range,
        // Одиночный выбор в режиме диапазона нормализован в закрытый однодневный, но функция
        // чистая и может быть вызвана с ним напрямую — трактуем его так же.
        is DaySelection.Single,
        -> SelectionChange.To(DaySelection.PendingRange(period.start))

        is DaySelection.PendingRange -> when {
            period.start < current.start -> SelectionChange.To(DaySelection.PendingRange(period.start))

            // Пояс через недоступный день не закрывается: молчаливый тап с сохранённым началом.
            isDayEnabled != null &&
                CalendarPeriod(current.start, period.endInclusive).containsDisabledDay(isDayEnabled) ->
                SelectionChange.Keep

            else -> SelectionChange.To(DaySelection.Range(current.start, period.endInclusive))
        }
    }
}

private fun Boolean.singleRole(): GridItemRole =
    if (this) GridItemRole.Single else GridItemRole.None

private fun lastDayOfMonth(year: Int, month: Int): DayDate =
    DayDate(year, month, DayDate.daysInMonth(year, month))

private const val MONTHS_IN_YEAR = 12
private const val MONTHS_IN_QUARTER = 3
private const val QUARTERS_IN_YEAR = 4
private const val YEARS_IN_WINDOW = 12

// Границы годов, которые принимает DayDate: за них периоды не строятся.
private const val FIRST_SUPPORTED_YEAR = 1
private const val LAST_SUPPORTED_YEAR = 9999
