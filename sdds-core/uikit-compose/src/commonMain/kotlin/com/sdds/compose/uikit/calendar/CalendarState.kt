package com.sdds.compose.uikit.calendar

import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.sdds.compose.uikit.CalendarSelectionMode
import com.sdds.compose.uikit.CalendarType
import com.sdds.compose.uikit.internal.calendar.CalendarPeriod
import com.sdds.compose.uikit.internal.calendar.FIRST_BUILDABLE_MONTH_ORDINAL
import com.sdds.compose.uikit.internal.calendar.LAST_BUILDABLE_MONTH_ORDINAL
import com.sdds.compose.uikit.internal.calendar.displayChain
import com.sdds.compose.uikit.internal.calendar.forMode
import com.sdds.compose.uikit.internal.calendar.levelSwitchAnchor
import com.sdds.compose.uikit.internal.calendar.monthOf
import com.sdds.compose.uikit.internal.calendar.monthOrdinalOf
import com.sdds.compose.uikit.internal.calendar.monthPeriod
import com.sdds.compose.uikit.internal.calendar.periodCellsOfPage
import com.sdds.compose.uikit.internal.calendar.periodPageCount
import com.sdds.compose.uikit.internal.calendar.periodPageKey
import com.sdds.compose.uikit.internal.calendar.periodPageStart
import com.sdds.compose.uikit.internal.calendar.yearOf

/**
 * Состояние календаря: страница листания периодов + выбор (день или диапазон).
 *
 * Создаётся через [rememberCalendarState]. Обёртка над [PagerState]: страницами считаются
 * периоды показанного уровня ([displayedType], а он по умолчанию равен собственному [type]) —
 * месяцы для [com.sdds.compose.uikit.CalendarType.Days],
 * годы для [com.sdds.compose.uikit.CalendarType.Months] и [com.sdds.compose.uikit.CalendarType.Quarters],
 * окна из 12 лет для [com.sdds.compose.uikit.CalendarType.Years] (design.md, Decision 16). Поднявшись
 * на уровень выше, тот же пейджер пересчитывает число страниц уже по нему (design.md, Decision 17).
 * Границей листания при любом типе остаётся диапазон месяцев: он говорит, какие *дни*
 * разрешены, а страницы лишь накрывают этот диапазон окнами своего типа.
 *
 * Selection живёт **выше** пейджера (design.md, Decision 6): при клике по дню соседнего месяца
 * страница перелистывается, а выбор сохраняется — он привязан к [DayDate] и «переезжает» вместе
 * со свайпом.
 *
 * [currentMonth] — производная от текущей страницы, отдельного «месяца в состоянии» нет:
 * единственный источник правды о показываемом месяце — это сам пейджер.
 *
 * Через пересоздание (поворот экрана, гибель процесса) переживают только наши навигационные
 * данные: страница — её сохраняет сам [PagerState], уровень и якорь возврата — мы рядом с ней,
 * потому что индекс без уровня ничего не значит (design.md, Decision 17 и 27). Выбор не
 * сохраняется намеренно: это данные вызывающего кода — он хранит их сам и возвращает при создании
 * через `initialSelection` или присваиванием в [selection] (design.md, Decision 27).
 */
@Stable
class CalendarState internal constructor(
    /** Источник страниц; доступен для программной прокрутки (`animateScrollToPage`). */
    val pagerState: PagerState,
    /**
     * Порядковый номер ([CalendarMonth.ordinal]) первого разрешённого месяца — левая граница
     * листания; из неё считаются базы страниц всех уровней цепочки.
     */
    internal val firstOrdinal: Int,
    /** Порядковый номер последнего разрешённого месяца — правая граница листания. */
    internal val lastOrdinal: Int,
    internal val weekStartDay: DayOfWeek,
    /** Режим выбора; задается при создании и не меняется. */
    val mode: CalendarSelectionMode,
    /** Тип отображаемых и выбираемых периодов; как и [mode], фиксируется при создании. */
    val type: CalendarType,
    /**
     * Разрешённый интервал дней — границы листания в датах. Нужен сеткам периодов: у ячейки
     * месяца или года нет своего признака чужого периода, есть пересечение с этим интервалом.
     */
    internal val allowedDays: ClosedRange<DayDate>,
    /**
     * Показанный уровень листания. Живёт вне состояния: `pageCount` пейджера читает его прямо в
     * своей лямбде, поэтому pager перестраивается на смену уровня сам.
     */
    private val displayedHolder: MutableState<CalendarType>,
    /**
     * Память якоря возврата, день в кодировке [encodeAnchorDay]. Holder'ы уровня и якоря приходят
     * извне потому, что оба переживают пересоздание Activity: индекс страницы сохраняет сам
     * `PagerState`, так что без сохранённого уровня этот индекс читался бы против другого уровня,
     * а без сохранённого якоря возврат с окна годов открыл бы начало окна вместо месяца, с которого
     * поднимались (design.md, Decision 17).
     */
    private val returnAnchorHolder: MutableState<Int>,
) {

    private var selectionState by mutableStateOf<DaySelection?>(null)

    private val levels = type.displayChain()

    init {
        // Уровень пришёл из снимка восстановления и мог остаться от другой цепочки (собственный
        // `type` между сессиями другой): вне своей цепочки он сломал бы и арифметику подъёма
        // (`levels.indexOf` дал бы −1), и число страниц в лямбде пейджера. Страницу не трогаем:
        // перелистывание из конструктора — это механизм, способный сбросить показанное.
        if (displayedHolder.value !in levels) displayedHolder.value = type
    }

    /**
     * Самая точная дата показанной страницы на момент подъёма — якорь возврата к собственному
     * уровню (design.md, Decision 17). Хранится в наблюдаемом состоянии, а не обычным полем:
     * только так он попадает в снимок восстановления, куда обычное поле вернулось бы пустым.
     */
    private var returnAnchor: DayDate?
        get() = decodeAnchorDay(returnAnchorHolder.value)
        set(value) {
            returnAnchorHolder.value = encodeAnchorDay(value)
        }

    /**
     * Текущий выбор или `null`. Присваивание допустимо извне (программный сброс/выбор).
     *
     * Значение приводится к [mode]: режим и выбор образуют один инвариант, поэтому
     * «диапазон в режиме одиночного выбора» выразить нельзя, а не противоречащее режиму
     * значение молча приводится к ближайшему осмысленному (см. `forMode`).
     * [CalendarSelectionMode.None] приводить не к чему — выбор сохраняется как есть.
     */
    var selection: DaySelection?
        get() = selectionState
        set(value) {
            selectionState = value.forMode(mode)
        }

    /**
     * Доступность дня по данным вызывающего кода — см. `isDayEnabled` у `rememberCalendarState`.
     *
     * Значение обновляется на месте, а не пересозданием состояния: ради новой лямбды сбрасывать
     * показанную страницу и выбор нельзя. Держится оно в snapshot-состоянии, потому что предикат
     * читают не только обработчики тапа, но и раскладка: `CalendarGrid` берёт из него приглушение
     * дня и `clickable(enabled = …)`. Чтение идёт внутри `Calendar`, а его группа может быть
     * пропущена при неизменных аргументах — без наблюдения свежее значение предиката до сетки не
     * дошло бы, и ранее запрещённый день остался бы приглушённым и глухим до перерисовки по
     * другой причине.
     */
    internal var isDayEnabled: (DayDate) -> Boolean
        get() = isDayEnabledHolder.value
        set(value) {
            isDayEnabledHolder.value = value
        }

    private val isDayEnabledHolder: MutableState<(DayDate) -> Boolean> = mutableStateOf(ALL_DAYS_ENABLED)

    /**
     * Что показано сейчас: собственный тип [type] или уровень выше него по цепочке
     * `displayChain`. Выбор по-прежнему относится к [type]: на чужом уровне его показывают,
     * но не меняют (design.md, Decision 17).
     */
    val displayedType: CalendarType
        get() = displayedHolder.value

    /** Число страниц уровня [CalendarType.Days] — он же уровень месяцев, база для клика по дню. */
    internal val monthPageCount: Int
        get() = periodPageCount(CalendarType.Days, firstOrdinal, lastOrdinal)

    /**
     * Подъём на уровень вверх; наверху — возврат к собственному типу. Один и тот же жест должен
     * и поднимать, и опускать: иначе на окне годов заголовок молчал бы, и было бы непонятно,
     * жив ли ещё переключатель.
     *
     * Якорь считается через [levelSwitchAnchor] и передаётся явно: страница окна годов исходный
     * месяц не помнит, и дефолтное «начало показанного периода» вернуло бы начало окна вместо
     * месяца, с которого поднимались (спецификация — «Возврат с уровня возвращается к той же
     * дате»). Сохранённая дата отбрасывается сама, как только перестаёт попадать в показанную
     * страницу, поэтому свайп между подъёмами якорь не обманывает.
     */
    fun expandUp() {
        val index = levels.indexOf(displayedType)
        val anchor = levelSwitchAnchor(displayedType, currentPageKey, returnAnchor)
        returnAnchor = anchor
        switchTo(levels[if (index == levels.lastIndex) 0 else index + 1], anchor = anchor)
    }

    /**
     * Спуск с чужого уровня в [period]: показывается период уровнем ниже, содержащий его начало.
     * Выбор не трогается — тап чужого уровня не выбирает (design.md, Decision 16). На
     * собственном уровне вызывающий код выбирает сам, поэтому здесь это no-op.
     */
    internal fun descendTo(period: CalendarPeriod) {
        val index = levels.indexOf(displayedType)
        if (index > 0) switchTo(levels[index - 1], anchor = period.start)
    }

    /** Есть ли смысл поднимать: всегда, кроме случая, когда цепочка из одного уровня. */
    val canExpandUp: Boolean
        get() = levels.size > 1

    /**
     * Показ уровня [target] с прокруткой к странице, на которой лежит дата [anchor]. Якорь всегда
     * приходит извне: начало показанного периода — плохой кандидат по умолчанию, оно теряет ту
     * точность, которую вызывающий код ещё помнит ([expandUp] держит её в [returnAnchor]).
     */
    private fun switchTo(
        target: CalendarType,
        anchor: DayDate,
    ) {
        displayedHolder.value = target
        // Индекс старого уровня с числом страниц нового не согласуется, поэтому страницу
        // пересчитываем по якорю. requestScrollToPage ставит её без анимации (смена уровня
        // мгновенная) и не приводит индекс к pageCount: разрешится он уже по новому числу страниц.
        pagerState.requestScrollToPage(pageFor(anchor, target))
    }

    private fun pageFor(
        anchor: DayDate,
        target: CalendarType,
    ): Int = (periodPageKey(monthOrdinalOf(anchor), target) - baseKey(target))
        .coerceIn(0, pageCount(target) - 1)

    /**
     * Абсолютный номер текущей страницы показанного уровня. Индекс приводим к числу страниц
     * уровня: после смены уровня `currentPage` обновляется только на следующем измерении, а до
     * него в нём лежит индекс старого уровня.
     */
    internal val currentPageKey: Int
        get() = keyAt(pagerState.currentPage, displayedType)

    /**
     * Месяц начала показанной страницы: на уровне дней это и есть показанный месяц, на уровне
     * месяцев и лет — первый месяц показанного периода. Частично доступное окно начинается
     * раньше разрешения листания, поэтому индекс приводится к границам: месяцу за ними нечего
     * строить сетку (design.md, Decision 19).
     */
    val currentMonth: CalendarMonth
        get() = CalendarMonth.fromOrdinal(
            monthOrdinalOf(periodPageStart(currentPageKey, displayedType))
                .coerceIn(firstOrdinal, lastOrdinal),
            weekStartDay,
        )

    /** Страница уровня дней, на которой находится [month] (может выходить за границы листания). */
    internal fun pageOf(month: CalendarMonth): Int = month.ordinal - firstOrdinal

    /** Месяц на странице [page] уровня дней. */
    internal fun monthAt(page: Int): CalendarMonth =
        CalendarMonth.fromOrdinal(keyAt(page, CalendarType.Days), weekStartDay)

    /** Ячейки страницы [page] показанного уровня; на уровне дней их отдаёт [CalendarMonth.days]. */
    internal fun periodsAt(page: Int): List<CalendarPeriod> =
        periodCellsOfPage(displayedType, keyAt(page, displayedType))

    private fun keyAt(
        page: Int,
        type: CalendarType,
    ): Int = baseKey(type) + page.coerceIn(0, pageCount(type) - 1)

    private fun baseKey(type: CalendarType): Int = periodPageKey(firstOrdinal, type)

    private fun pageCount(type: CalendarType): Int =
        periodPageCount(type, firstOrdinal, lastOrdinal)
}

/**
 * Создаёт и запоминает [CalendarState].
 *
 * @param initialMonth Первоначально показываемый месяц (и его [CalendarMonth.weekStartDay]).
 * @param monthRange Ограничение листания, например
 * `CalendarMonth.of(2026, 10)..CalendarMonth.of(2026, 12)`. По умолчанию — весь
 * поддерживаемый диапазон лет (1..9999): практически без ограничений, но с конечным
 * числом страниц. Ограничивает он *дни* при любом [type], а страницы лишь накрывают этот
 * диапазон окнами своего типа — оттуда частично доступные первое и последнее окна годов.
 * Границы обрезаются до месяцев, чья сетка строится целиком (февраль 1-го года — ноябрь
 * 9999-го), поэтому январь первого года и декабрь 9999-го не листаются даже если запрошены
 * явно (design.md, Decision 19). Фиксируются при создании, как [mode] и [type]: смена аргумента
 * состояние не пересоздаёт и листание не меняет — для нового диапазона состояние нужно создать
 * заново (например, обернув подобласть в `key(monthRange)`).
 * @param type Тип отображаемых и выбираемых периодов (см. [CalendarType]). Фиксируется при
 * создании, как и [mode]: смена аргумента состояние не пересоздаст.
 * @param mode Режим выбора (см. [CalendarSelectionMode]). Фиксируется при создании: смена
 * аргумента состояние не пересоздаст, для смены режима состояние нужно создать заново
 * (например, обернув подобласть в `key(mode)`).
 * @param initialSelection Изначальный выбор или `null`; приводится к [mode].
 * @param isDayEnabled Доступность дня по данным вызывающего кода: `false` — день недоступен,
 * тап по нему не меняет выбор и не листает страницу, а диапазон не может покрыть такой день
 * (design.md, Decision 23). По умолчанию доступны все дни. Работает только на уровне дней:
 * на уровнях месяцев, четвертей и лет период целиком недоступен через [monthRange].
 * Значение обновляется каждой рекомпозицией, состояние ради новой лямбды не пересоздаётся —
 * новый предикат перекрашивает дни и открывает по ним тап сразу, перелистывать страницу не
 * нужно; сам предикат должен быть дешёвым — при закрытии диапазона он вызывается для каждого дня
 * между началом и концом. [initialSelection] им не проверяется: переданный выбор остаётся как есть.
 */
@Composable
fun rememberCalendarState(
    initialMonth: CalendarMonth,
    monthRange: ClosedRange<CalendarMonth>? = null,
    type: CalendarType = CalendarType.Days,
    mode: CalendarSelectionMode = CalendarSelectionMode.Single,
    initialSelection: DaySelection? = null,
    isDayEnabled: (DayDate) -> Boolean = { true },
): CalendarState {
    // Показанный уровень живёт отдельно от состояния: лямбда pageCount читает его и перестраивает
    // листание на подъём и спуск, а сам объект состояния остаётся прежним. Уровень и якорь — наши
    // навигационные данные, и сохраняются они вместе: индекс страницы `PagerState` бережёт сам.
    val displayedHolder = rememberSaveable(stateSaver = DisplayedTypeSaver) { mutableStateOf(type) }
    val returnAnchorHolder = rememberSaveable { mutableStateOf(NO_ANCHOR_DAY) }
    // Границы листания фиксируются при создании — как `mode` и `type` (design.md, Decision 19).
    // Одни числа на обе стороны обязательно: `rememberPagerState` каждый прогон забирает новую
    // лямбду `pageCount`, а состояние закреплено `remember(pagerState)`, поэтому свежий `monthRange`
    // достался бы только пейджеру. Он разрешил бы лишние страницы, а состояние привело бы их индекс
    // к своему краю — на новой странице повтор показанного месяца, тап по чужому дню без
    // перелистывания, а при сужении диапазона ещё и прыжок на первые страницы старого.
    val bounds = remember {
        // Границы срезаются до месяцев, чью сетку вообще можно построить: страница за ними
        // добивается днями вне годов 1..9999. Правый край идёт первым, чтобы перевёрнутый диапазон
        // не дал firstOrdinal больше lastOrdinal.
        val last = (monthRange?.endInclusive?.ordinal ?: LAST_BUILDABLE_MONTH_ORDINAL)
            .coerceIn(FIRST_BUILDABLE_MONTH_ORDINAL, LAST_BUILDABLE_MONTH_ORDINAL)
        val first = (monthRange?.start?.ordinal ?: FIRST_BUILDABLE_MONTH_ORDINAL)
            .coerceIn(FIRST_BUILDABLE_MONTH_ORDINAL, last)
        first..last
    }
    val base = periodPageKey(bounds.first, type)
    val count = periodPageCount(type, bounds.first, bounds.last)
    val initialPage = (periodPageKey(initialMonth.ordinal, type) - base).coerceIn(0, count - 1)
    // Границы листания в датах: доступность месяца или года — это пересечение периода с ними.
    // Крайние месяцы берутся арифметически: CalendarMonth.of добрал бы их соседними днями за
    // пределами поддерживаемых дат, а диапазон по умолчанию доходит до 9999 года.
    val firstPeriod = monthPeriod(yearOf(bounds.first), monthOf(bounds.first))
    val lastPeriod = monthPeriod(yearOf(bounds.last), monthOf(bounds.last))
    val allowedDays = firstPeriod.start..lastPeriod.endInclusive

    val pagerState = rememberPagerState(initialPage = initialPage) {
        periodPageCount(displayedHolder.value, bounds.first, bounds.last)
    }
    val state = remember(pagerState) {
        CalendarState(
            pagerState = pagerState,
            firstOrdinal = bounds.first,
            lastOrdinal = bounds.last,
            weekStartDay = initialMonth.weekStartDay,
            mode = mode,
            type = type,
            allowedDays = allowedDays,
            displayedHolder = displayedHolder,
            returnAnchorHolder = returnAnchorHolder,
        ).apply {
            selection = initialSelection
        }
    }
    // Предикат присваивается вне `remember`: набор недоступных дат у продукта может измениться,
    // а пересоздание состояния ради новой лямбды сбросило бы показанную страницу и выбор.
    // Присваивание попадает в наблюдаемое состояние, поэтому сетка перекрашивается сразу.
    state.isDayEnabled = isDayEnabled
    return state
}

private val ALL_DAYS_ENABLED: (DayDate) -> Boolean = { true }

/**
 * Показанный уровень сохраняется именем, а не позицией: порядковый номер сдвинулся бы при
 * добавлении нового уровня, и восстановление открыло бы другой. Неизвестное имя — просто `null`,
 * `rememberSaveable` тогда возьмёт значение по умолчанию.
 */
private val DisplayedTypeSaver: Saver<CalendarType, String> = Saver(
    save = { it.name },
    restore = { raw -> CalendarType.entries.firstOrNull { it.name == raw } },
)

/**
 * Якорь возврата в снимке — одно число. `rememberSaveable` не принимает nullable-значения, а `Int`
 * входит в сохраняемый набор без своего сейвера, поэтому «якоря нет» кодируется нулём: настоящий код
 * начинается с `MIN_SUPPORTED_YEAR * ANCHOR_YEAR_WEIGHT`, то есть заведомо больше нуля.
 */
private const val NO_ANCHOR_DAY = 0

private const val ANCHOR_YEAR_WEIGHT = 10_000
private const val ANCHOR_MONTH_WEIGHT = 100
private const val ANCHOR_MONTHS_IN_YEAR = 12
private const val MIN_SUPPORTED_YEAR = 1
private const val MAX_SUPPORTED_YEAR = 9_999

/**
 * Якорь в снимке — одно число в кодировке `ГГГГММДД`; разряды не перекрываются, потому что год
 * ограничен [MAX_SUPPORTED_YEAR]. `encode` с [decodeAnchorDay] обязаны оставаться зеркальными:
 * возврат с уровня читает сохранённый код заново при каждом `expandUp()`, поэтому неверно
 * выделенный разряд не остаётся одиночной ошибкой, а перечитывается и смещается снова.
 *
 * `internal`, а не `private`: кодирование проверяется полным перебором диапазона
 * (`AnchorDayCodeTest`) — ошибка в выделении месяца даёт валидную дату другого месяца, поэтому ни
 * падение, ни выборочная проверка дат её не ловят.
 */
internal fun encodeAnchorDay(anchor: DayDate?): Int =
    if (anchor == null) {
        NO_ANCHOR_DAY
    } else {
        anchor.year * ANCHOR_YEAR_WEIGHT + anchor.month * ANCHOR_MONTH_WEIGHT + anchor.dayOfMonth
    }

internal fun decodeAnchorDay(code: Int): DayDate? {
    val year = code / ANCHOR_YEAR_WEIGHT
    // Остаток берётся от веса года, а не от числа месяцев: деление на вес месяца оставляет в
    // остатке год (`ГГГГММ`), и `% 12` от такого числа зависит от года.
    val month = (code % ANCHOR_YEAR_WEIGHT) / ANCHOR_MONTH_WEIGHT
    val dayOfMonth = code % ANCHOR_MONTH_WEIGHT
    // Снимок — граница доверия: код мог остаться от прежней кодировки или испортиться, а падать при
    // восстановлении хуже, чем потерять якорь возврата. Нуль («якоря нет») отсекается здесь же: год
    // получается нулевым. Условия идут слева вправо, поэтому `daysInMonth` вызывается для годного
    // месяца.
    val valid = year in MIN_SUPPORTED_YEAR..MAX_SUPPORTED_YEAR &&
        month in 1..ANCHOR_MONTHS_IN_YEAR &&
        dayOfMonth in 1..DayDate.daysInMonth(year, month)
    return if (valid) DayDate(year, month, dayOfMonth) else null
}
