package com.sdds.compose.uikit.fixtures.stories.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.sdds.compose.sandbox.ComposeBaseStory
import com.sdds.compose.sandbox.styles.bottomsheet.Default
import com.sdds.compose.sandbox.styles.bottomsheet.ModalBottomSheet
import com.sdds.compose.sandbox.theme.SddsSandboxTheme
import com.sdds.compose.uikit.Calendar
import com.sdds.compose.uikit.CalendarSelectionMode
import com.sdds.compose.uikit.CalendarStyle
import com.sdds.compose.uikit.CalendarType
import com.sdds.compose.uikit.ModalBottomSheet
import com.sdds.compose.uikit.Text
import com.sdds.compose.uikit.calendar.CalendarCellScope
import com.sdds.compose.uikit.calendar.CalendarMonth
import com.sdds.compose.uikit.calendar.DayDate
import com.sdds.compose.uikit.calendar.DayOfWeek
import com.sdds.compose.uikit.calendar.DaySelection
import com.sdds.compose.uikit.calendar.DefaultCellContent
import com.sdds.compose.uikit.calendar.calendarEventIndicators
import com.sdds.compose.uikit.calendar.rememberCalendarState
import com.sdds.compose.uikit.fixtures.stories.CalendarUiStatePropertiesProducer
import com.sdds.compose.uikit.fixtures.stories.CalendarUiStateTransformer
import com.sdds.compose.uikit.internal.modal.BottomSheetState
import com.sdds.compose.uikit.internal.modal.BottomSheetValue
import com.sdds.compose.uikit.internal.modal.rememberModalBottomSheetState
import com.sdds.compose.uikit.style.modify
import com.sdds.compose.uikit.style.style
import com.sdds.sandbox.ComponentKey
import com.sdds.sandbox.Story
import com.sdds.sandbox.StoryUiState
import com.sdds.sandbox.UiState
import kotlinx.coroutines.launch

/**
 * Составной календарь: заголовок месяца, строка дней недели и листание месяцев.
 *
 * «Сегодня» и диапазон листания задаются настройками стори, чтобы сценарии были
 * воспроизводимыми: компонент сознательно не читает системные часы.
 *
 * Точки-индикаторы и метки-бейджи — демонстрация контент-слота ячейки (design.md, Decision 20):
 * календарь про них не знает, стори само держит набор событий по датам и набор меток по датам и
 * рисует их в содержимом ячейки. Настройки независимы и складываются в одной ячейке.
 *
 * Тап по дню в режиме выбора `None` открывает шторку с событиями этого дня — демонстрация
 * наблюдателя `onCellClick` (design.md, Decision 25): выбор в `None` не двигается, так что без этого
 * канала показать день было нечем. В режимах с выбором тап остаётся занят выбором. Цвет кружка в
 * шторке и точки в ячейке — одно поле события, поэтому они не разъезжаются. Шторка живёт в отдельном
 * окне, поэтому в карточке компонента и скриншотах её не видно: сценарий смотрят в песочнице.
 *
 * Настройка `sizeCustom` — проверка того, как размер компонента соотносится с `modifier` вызывающего
 * кода при том, что значения ширины и высоты приходят стилем ([CalendarDemoSize]). Имя не `size`:
 * такое поле совпало бы с одноимённой служебной настройкой песочницы и перекрывалось бы ею, из-за чего
 * настройка выглядела бы неработающей.
 *
 * Настройка `seedSelection` задаёт выбор до первого тапа ([CalendarDemoSeedSelection]): без неё нельзя
 * увидеть, что [CalendarSelectionMode.None] запрещает только переходы по тапу и не отнимает заданный
 * снаружи выбор — переключение режима пересоздаёт состояние, и свой выбор к этому моменту уже потерян.
 *
 * Настройка `blockedDays` включает и выключает недоступные дни (`BLOCKED_DAYS_OF_MONTH` — 14-е и 15-е
 * число). Она намеренно НЕ входит в `key(...)`: состояние остаётся прежним, поэтому доступность
 * меняется на показанной странице и с сохранённым выбором — ровно тот сценарий, где предикат обязан
 * быть наблюдаемым (design.md, Decision 23).
 */
@StoryUiState
data class CalendarUiState(
    override val variant: String = "",
    override val appearance: String = "",
    val withToday: Boolean = true,
    val limitedRange: Boolean = false,
    val blockedDays: Boolean = true,
    val weekStartDay: DayOfWeek = DayOfWeek.MONDAY,
    val selectionMode: CalendarSelectionMode = CalendarSelectionMode.Single,
    val seedSelection: CalendarDemoSeedSelection = CalendarDemoSeedSelection.None,
    val calendarType: CalendarType = CalendarType.Days,
    val events: CalendarDemoEvents = CalendarDemoEvents.None,
    val badge: CalendarDemoBadge = CalendarDemoBadge.None,
    val sizeCustom: CalendarDemoSize = CalendarDemoSize.Style,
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
        // недели, диапазона, режима выбора, предзаполненного выбора и типа периодов подхватываем
        // пересозданием подобласти.
        key(
            state.weekStartDay,
            state.limitedRange,
            state.selectionMode,
            state.seedSelection,
            state.calendarType,
        ) {
            val currentMonth = CalendarMonth.of(TODAY.year, TODAY.month, state.weekStartDay)
            val calendarState = rememberCalendarState(
                initialMonth = currentMonth,
                monthRange = state.monthRange(currentMonth),
                type = state.calendarType,
                mode = state.selectionMode,
                initialSelection = state.seedSelection.selectionOf(currentMonth),
                // Недоступные дни заданы числом месяца, а не полной датой: события и метки тоже
                // привязаны к числу, иначе вне ноябрьской страницы недоступных дней не видно.
                // Настройка переключается без пересоздания состояния — предикат обязан обновить
                // приглушение и кликабельность дней на уже показанной странице.
                isDayEnabled = { day ->
                    !state.blockedDays || day.dayOfMonth !in BLOCKED_DAYS_OF_MONTH
                },
            )
            val eventsByDay = state.events.eventsByDay(currentMonth)
            val badgesByDay = state.badge.badgesByDay(currentMonth)
            // Тап по дню показывает его события там, где выбирать нечего: в режимах с выбором тап уже
            // занят выбором, а в None выбор не двигается, поэтому показанный день держим здесь.
            var eventsOfDay by remember { mutableStateOf<DayDate?>(null) }
            val sheetState = rememberModalBottomSheetState(
                initialValue = BottomSheetValue.Hidden,
                skipHalfExpanded = true,
            )
            val sheetScope = rememberCoroutineScope()
            Calendar(
                state = calendarState,
                modifier = state.sizeCustom.demoModifier(),
                today = if (state.withToday) TODAY else null,
                onCellClick = { cell ->
                    // Периоды и «хвост» соседнего месяца отсечены: период — не день, а чужой день ещё
                    // и перелистывает страницу, показывать на нём нечего.
                    if (calendarState.mode == CalendarSelectionMode.None &&
                        cell.type == CalendarType.Days &&
                        !cell.isOutOfPeriod
                    ) {
                        eventsOfDay = cell.date
                        sheetScope.launch { sheetState.show() }
                    }
                },
                cellContentDescription = { cell ->
                    demoCellDescription(
                        cell = cell,
                        eventsCount = eventsByDay[cell.date]?.size ?: 0,
                        badge = cell.badgeOf(badgesByDay),
                        type = state.calendarType,
                    )
                },
                style = style,
                cellContent = { cell ->
                    // События и метки привязаны к дню, поэтому на уровнях периодов остаётся
                    // подпись по умолчанию: `cell.type` говорит, для какой сетки рисуют содержимое.
                    val days = cell.type == CalendarType.Days
                    val events = if (days) eventsByDay[cell.date].orEmpty() else emptyList()
                    val badge = cell.badgeOf(badgesByDay)
                    if (events.isEmpty() && badge == null) {
                        cell.DefaultCellContent()
                    } else {
                        DayWithDemoContent(cell, events, badge)
                    }
                },
            )
            EventsSheet(
                day = eventsOfDay,
                events = eventsOfDay?.let(eventsByDay::get).orEmpty(),
                sheetState = sheetState,
            )
        }
    }

    @Composable
    override fun Preview(
        style: CalendarStyle,
        key: ComponentKey,
    ) {
        val currentMonth = CalendarMonth.of(TODAY.year, TODAY.month)
        val calendarState = rememberCalendarState(
            initialMonth = currentMonth,
        )
        val eventsByDay = CalendarDemoEvents.Few.eventsByDay(currentMonth)
        val badgesByDay = CalendarDemoBadge.Few.badgesByDay(currentMonth)
        Calendar(
            state = calendarState,
            modifier = Modifier.fillMaxWidth(),
            today = TODAY,
            cellContentDescription = { cell ->
                demoCellDescription(
                    cell = cell,
                    eventsCount = eventsByDay[cell.date]?.size ?: 0,
                    badge = cell.badgeOf(badgesByDay),
                    type = CalendarType.Days,
                )
            },
            style = style,
            cellContent = { cell ->
                val events = eventsByDay[cell.date].orEmpty()
                DayWithDemoContent(cell, events, null)
            },
        )
    }
}

/**
 * Набор событий дня для стори календаря.
 *
 * Случаи подобраны так, чтобы в одной сетке были видны все ветки отрисовки точек: отсутствие
 * событий, 1–3 точки и заведомый перебор, который должен обрезаться до трёх. Тот же набор — источник
 * списка в шторке, которая открывается тапом по дню в режиме выбора `None`.
 */
enum class CalendarDemoEvents {

    /** Событий нет — точки не рисуются вовсе. */
    None,

    /** По одной-три точки на разных днях, включая ячейку соседнего месяца и 19-е число. */
    Few,

    /** Семь событий в одном дне: на экране ровно три точки. */
    Overflow,
}

/**
 * Метки-бейджи в ячейках — вторая демонстрация контент-слота (design.md, Decision 20): содержимое
 * не дорисовывается к подписи, а занимает свой угол ячейки.
 */
enum class CalendarDemoBadge {

    /** Меток нет. */
    None,

    /** Короткие метки разной длины: на «сегодняшнем» дне и на двух обычных. */
    Few,

    /** Три метки: короткая, длинная в границах ячейки и заведомо шире её. */
    Wide,
}

/**
 * Размер компонента из `modifier` вызывающего кода поверх значений стиля. Ширина и высота по
 * умолчанию приходят стилем (`CalendarDimensions.width`/`height` — при дефолтах 336×336) и накладываются
 * через `Modifier.width`/`height`, которому вызывающий код подчиняется: точный запрос перебивает стиль
 * в любую сторону. Настройки показывают и цену такого переопределения (design.md, Decision 22).
 */
enum class CalendarDemoSize {

    /** Без размера в модификаторе — только значения стиля: 336×336. */
    Style,

    /** `size(400 × 460)`: больше стиля — сетка растёт, ячейки становятся выше. */
    Bigger,

    /** `width(280)`: уже стиля — колонки делятся честно, подпись влезает. */
    Narrow,

    /** `height(160)`: ниже стиля — ряды режутся равными долями и содержимое ячеек обрезается. */
    Squeeze,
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

/**
 * Предзаполненный выбор для показанного месяца [month]: даты берутся внутри месяца, поэтому
 * значение видно на любой странице. К режиму его приводит само состояние (`initialSelection`
 * проходит через тот же сеттер, что и `selection`), здесь от настройки зависит только форма.
 */
private fun CalendarDemoSeedSelection.selectionOf(month: CalendarMonth): DaySelection? = when (this) {
    CalendarDemoSeedSelection.None -> null

    CalendarDemoSeedSelection.Single -> DaySelection.Single(dayOf(month, SEED_DAY))

    CalendarDemoSeedSelection.Range -> DaySelection.Range(
        start = dayOf(month, SEED_DAY),
        end = dayOf(month, SEED_LAST_DAY),
    )
}

/**
 * Выбор до первого тапа — уходит в `initialSelection` при создании состояния.
 *
 * Смысл настройки — показать, что [CalendarSelectionMode.None] запрещает только переходы по тапу:
 * заданный снаружи выбор он сохраняет и рисует так же, как режимы с выбором. Заодно видно
 * приведение значения к режиму: пояс в одиночном режиме сворачивается в один день, одиночный
 * выбор в режиме диапазона становится однодневным поясом.
 */
enum class CalendarDemoSeedSelection {

    /** Выбора нет — сетка без подсветки. */
    None,

    /** Один день: 19-е число показанного месяца, оно же «сегодня» стори. */
    Single,

    /** Пояс с 19-го по 25-е число показанного месяца. */
    Range,
}

/**
 * Размер для [CalendarDemoSize], идущий в `modifier` календаря перед теми `width`/`height`,
 * которые накладывает компонент. Значения подобраны вокруг стилевых 336×336: чуть больше, уже и
 * заметно ниже — чтобы видеть не только кто победил, но и что стало с сеткой.
 */
private fun CalendarDemoSize.demoModifier(): Modifier = when (this) {
    CalendarDemoSize.Style -> Modifier
    CalendarDemoSize.Bigger -> Modifier.size(width = 400.dp, height = 460.dp)
    CalendarDemoSize.Narrow -> Modifier.width(280.dp)
    CalendarDemoSize.Squeeze -> Modifier.height(160.dp)
}

private val TODAY = DayDate(2026, 11, 19)

// Недоступные дни — числа месяца, а не полные даты: тогда они видны на любой показанной
// странице, как и события с метками, которые тоже привязаны к числу.
private val BLOCKED_DAYS_OF_MONTH = setOf(14, 15)

// Дни предзаполненного выбора: 14-е и 15-е заняты недоступными днями, поэтому начало пояса —
// «сегодняшнее» 19-е, оно же остаётся видимым на любой странице.
private const val SEED_DAY = 19
private const val SEED_LAST_DAY = 25

// Цвета заданы числами, а не токенами темы: продукт передаёт произвольные кисти, а скриншоты
// не должны зависеть от бренда.
private val DEMO_COLORS = listOf(
    Color(0xFF3F8AE0),
    Color(0xFFE57373),
    Color(0xFF66BB6A),
    Color(0xFFBA68C8),
    Color(0xFFFFB300),
)

// Названия событий нужны только шторке: ячейка рисует по событию точку. Семь штук — чтобы случай
// `Overflow` (семь событий в дне) не показывал одну и ту же строку семь раз.
private val DEMO_TITLES = listOf(
    "Синк команды",
    "Релиз сборки",
    "Дизайн-ревью",
    "Дедлайн задачи",
    "Встреча с подрядчиком",
    "Чек-ап метрик",
    "Ретроспектива",
)

/**
 * Событие дня — данные стори, а не компонента: календарь про события не знает (design.md, Decision 20).
 *
 * [color] один на два места: из него выходит и кисть точки-индикатора в ячейке, и кружок в шторке,
 * поэтому оттенки не могут разойтись. [title] ячейке не нужен — в ней только точка.
 */
private class CalendarDemoEvent(
    val title: String,
    val color: Color,
)

/**
 * События показываемого месяца [month]. Дни и цвета те же, что были, когда набор был просто
 * списком кистей: к ним добавилось название, которым его рисует шторка по тапу (точки рисует ячейка).
 *
 * Дни берутся из самого месяца, а не из «сегодняшней» даты стори: набор должен попадать на
 * любую из демонстрируемых страниц. Первая ячейка — «хвост» предыдущего месяца, когда месяц
 * начинается не с начала недели, и её точки приглушаются вместе с ячейкой; в ноябре — месяце
 * по умолчанию — 19-е число совпадает с «сегодняшним», поэтому точки видны и на подсвеченном
 * дне; 26-е число есть в любом месяце, поэтому трёхточечный день виден всегда.
 */
private fun CalendarDemoEvents.eventsByDay(month: CalendarMonth): Map<DayDate, List<CalendarDemoEvent>> {
    return when (this) {
        CalendarDemoEvents.None -> emptyMap()
        CalendarDemoEvents.Few -> mapOf(
            month.days.first().date to listOf(demoEvent(0)),
            dayOf(month, 19) to listOf(demoEvent(0), demoEvent(1)),
            dayOf(month, 26) to List(3) { demoEvent(it) },
        )

        // Семь событий при пяти цветах: важен сам перебор, а не разнообразие оттенков.
        CalendarDemoEvents.Overflow -> mapOf(
            dayOf(month, 12) to List(7) { demoEvent(it) },
            dayOf(month, 5) to listOf(demoEvent(0)),
        )
    }
}

/**
 * День с демонстрационным содержимым поверх дефолтной подписи: точки-события рисует публичный
 * помощник на контейнере контента, метка занимает угол ячейки. Дефолтную подпись не заменяем —
 * [DefaultCellContent] вызывается внутри, чтобы показать приём «добавить к типовому виду», а не
 * переписать его.
 */
@Composable
private fun DayWithDemoContent(
    cell: CalendarCellScope,
    events: List<CalendarDemoEvent>,
    badge: DemoBadge?,
) {
    val brushes: List<Brush> = events.map { SolidColor(it.color) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .calendarEventIndicators(brushes = brushes),
        contentAlignment = Alignment.Center,
    ) {
        cell.DefaultCellContent()
        if (badge != null) {
            DemoBadgeMark(badge)
        }
    }
}

/**
 * Шторка с событиями дня — вторая половина сценария «тап → показать события»: день приходит из
 * `onCellClick`, список держит стори, потому что календарь про события не знает (Decision 20).
 * Кружки рисует теми же цветами, что точки в ячейке.
 *
 * Шторка живёт в отдельном окне (`EdgeToEdgeDialog`), поэтому в превью и скриншотных тестах её не
 * видно — смотреть нужно в песочнице, в режиме выбора `None`.
 */
@Composable
private fun EventsSheet(
    day: DayDate?,
    events: List<CalendarDemoEvent>,
    sheetState: BottomSheetState,
) {
    val bsStyle = ModalBottomSheet.Default.modify {
        colors {
            backgroundColor(SddsSandboxTheme.colors.surfaceDefaultSolidCard)
        }
    }.style()
    ModalBottomSheet(
        modifier = Modifier.statusBarsPadding(),
        style = bsStyle,
        sheetState = sheetState,
        fitContent = true,
        header = {
            Text(
                text = day?.let { "${it.dayOfMonth}.${it.month}.${it.year}" }.orEmpty(),
                maxLines = 1,
                modifier = Modifier.padding(
                    start = SHEET_HORIZONTAL_PADDING,
                    top = SHEET_VERTICAL_PADDING,
                    end = SHEET_HORIZONTAL_PADDING,
                ),
            )
        },
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            val color = SddsSandboxTheme.colors.textDefaultPrimary
            if (events.isEmpty()) {
                Text(
                    text = "Событий нет",
                    modifier = Modifier.padding(
                        start = SHEET_HORIZONTAL_PADDING,
                        top = SHEET_VERTICAL_PADDING,
                        end = SHEET_HORIZONTAL_PADDING,
                        bottom = SHEET_VERTICAL_PADDING,
                    ),
                    color = { color },
                )
            } else {
                events.forEach { event ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(
                            start = SHEET_HORIZONTAL_PADDING,
                            top = SHEET_ROW_VERTICAL_PADDING,
                            end = SHEET_HORIZONTAL_PADDING,
                            bottom = SHEET_ROW_VERTICAL_PADDING,
                        ),
                    ) {
                        Box(
                            Modifier
                                .size(SHEET_EVENT_DOT)
                                .background(SolidColor(event.color), CircleShape),
                        )
                        Spacer(Modifier.width(SHEET_DOT_GAP))
                        Text(
                            text = event.title,
                            maxLines = 1,
                            color = { color },
                        )
                    }
                }
            }
        }
    }
}

/**
 * Метка в углу ячейки. Цвет и форма свои: кисть цвета ячейки здесь не годится, на выбранном дне
 * метка совпала бы с её фоном.
 *
 * [DemoBadge.unbounded] задаёт ширину через `requiredWidth` — предложения раскладки игнорируются,
 * и метка лезет в соседнюю колонку: сетка содержимое не режет (design.md, Decision 20). Без него
 * такая же длина упирается в ширину ячейки и обрезается по буквам, ничего не затаптывая.
 */
@Composable
private fun BoxScope.DemoBadgeMark(badge: DemoBadge) {
    val width = if (badge.unbounded) Modifier.requiredWidth(BADGE_WIDTH) else Modifier
    Text(
        text = badge.text,
        textColor = Color.White,
        maxLines = 1,
        modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(top = BADGE_TOP_GAP, end = BADGE_SIDE_GAP)
            .then(width)
            .background(BADGE_BACKGROUND, RoundedCornerShape(BADGE_CORNER))
            .padding(horizontal = BADGE_SIDE_GAP, vertical = BADGE_VERTICAL_PADDING),
    )
}

/**
 * Метка дня: [text] и флаг [unbounded] — задать метке ширину поверх предложений раскладки, чтобы
 * она вылезла за границу ячейки.
 */
private data class DemoBadge(
    val text: String,
    val unbounded: Boolean = false,
)

/**
 * Метки показываемого месяца [month] — как и точки, данные стори, а не компонента.
 *
 * Даты берутся внутри месяца: описание ячейки чужого периода возвращает пустую строку, и метка на
 * «хвосте» осталась бы неозвученной.
 */
private fun CalendarDemoBadge.badgesByDay(month: CalendarMonth): Map<DayDate, DemoBadge> = when (this) {
    CalendarDemoBadge.None -> emptyMap()

    CalendarDemoBadge.Few -> mapOf(
        dayOf(month, 19) to DemoBadge("+3"),
        dayOf(month, 8) to DemoBadge("7"),
        dayOf(month, 26) to DemoBadge("128"),
    )

    CalendarDemoBadge.Wide -> mapOf(
        dayOf(month, 5) to DemoBadge("+7"),
        dayOf(month, 12) to DemoBadge("+12345678", unbounded = true),
        dayOf(month, 20) to DemoBadge("+12345678"),
    )
}

/**
 * Метка ячейки: метки привязаны к дате, поэтому на уровнях периодов их нет — там та же дата
 * означает весь период целиком.
 */
private fun CalendarCellScope.badgeOf(badges: Map<DayDate, DemoBadge>): DemoBadge? =
    badges[date].takeIf { type == CalendarType.Days }

// Событие № [index]: цвет берётся по индексу, как было у кистей, — набор одинаков от прогона к
// прогону, поэтому точки в ячейке и список в шторке воспроизводимы.
private fun demoEvent(index: Int): CalendarDemoEvent = CalendarDemoEvent(
    title = DEMO_TITLES[index % DEMO_TITLES.size],
    color = DEMO_COLORS[index % DEMO_COLORS.size],
)

private fun dayOf(month: CalendarMonth, dayOfMonth: Int): DayDate =
    DayDate(month.year, month.month, dayOfMonth)

// Метка рисуется своими цветами и без опоры на стиль ячейки: её фон виден и на выбранном дне, и
// внутри пояса диапазона. Ширина для случая `Wide` заведомо больше колонки (~48 dp).
private val BADGE_BACKGROUND = Color(0xFFE57373)
private val BADGE_CORNER = 6.dp
private val BADGE_TOP_GAP = 2.dp
private val BADGE_SIDE_GAP = 4.dp
private val BADGE_VERTICAL_PADDING = 1.dp
private val BADGE_WIDTH = 72.dp

// Отступы шторки: у ModalBottomSheet своего внутреннего поля контента нет, их задаёт содержимое.
private val SHEET_HORIZONTAL_PADDING = 16.dp
private val SHEET_VERTICAL_PADDING = 12.dp
private val SHEET_ROW_VERTICAL_PADDING = 6.dp
private val SHEET_EVENT_DOT = 8.dp
private val SHEET_DOT_GAP = 8.dp

/**
 * Демонстрация `cellContentDescription`: строка для озвучивания собирается по уровню календаря —
 * дата дня с числом событий, месяц и год, четверть и год, просто год. Строки здесь свои:
 * компонент локализации не содержит (design.md, Decision 13).
 *
 * Число событий и текст метки приходят из наборов стори: компонент их не передаёт — содержимое
 * ячейки знает о них ровно столько, сколько в него принёс вызывающий код, и озвучивать их должен
 * тоже он сам.
 *
 * Ячейки чужого периода возвращают пустую строку: пустое описание значит «описания нет», и
 * ячейка озвучивает свою подпись.
 */
private fun demoCellDescription(
    cell: CalendarCellScope,
    eventsCount: Int,
    badge: DemoBadge?,
    type: CalendarType,
): String {
    if (cell.isOutOfPeriod) return ""
    val date = cell.date
    val label = when (type) {
        CalendarType.Days -> {
            val day = "${date.dayOfMonth} ${MONTH_NAMES_GENITIVE[date.month - 1]} ${date.year}"
            if (eventsCount == 0) day else "$day, $eventsCount ${eventsWord(eventsCount)}"
        }

        CalendarType.Months -> "${MONTH_NAMES_NOMINATIVE[date.month - 1]} ${date.year}"

        CalendarType.Quarters -> "${QUARTER_WORDS[(date.month - 1) / MONTHS_IN_QUARTER]} ${date.year}"

        CalendarType.Years -> "${date.year} год"
    }
    return if (badge == null) label else "$label, метка ${badge.text}"
}

// Именительный падеж месяцев: «ноябрь 2026» — так озвучивается ячейка уровня месяцев.
private val MONTH_NAMES_NOMINATIVE = listOf(
    "январь", "февраль", "март", "апрель", "май", "июнь",
    "июль", "август", "сентябрь", "октябрь", "ноябрь", "декабрь",
)

private val QUARTER_WORDS = listOf("1-й квартал", "2-й квартал", "3-й квартал", "4-й квартал")

private const val MONTHS_IN_QUARTER = 3

// Родительный падеж месяцев: «19 ноября 2026».
private val MONTH_NAMES_GENITIVE = listOf(
    "января", "февраля", "марта", "апреля", "мая", "июня",
    "июля", "августа", "сентября", "октября", "ноября", "декабря",
)

private fun eventsWord(count: Int): String {
    val lastTwo = count % 100
    val last = count % 10
    return when {
        lastTwo in 11..14 -> "событий"
        last == 1 -> "событие"
        last in 2..4 -> "события"
        else -> "событий"
    }
}
