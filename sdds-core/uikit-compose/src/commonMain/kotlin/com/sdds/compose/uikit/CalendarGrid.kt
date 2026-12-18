package com.sdds.compose.uikit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.sdds.api.info.compose.ApiName
import com.sdds.api.info.compose.ApiStateSet
import com.sdds.compose.uikit.calendar.CalendarCellScope
import com.sdds.compose.uikit.calendar.CalendarDay
import com.sdds.compose.uikit.calendar.CalendarMonth
import com.sdds.compose.uikit.calendar.DayDate
import com.sdds.compose.uikit.calendar.DaySelection
import com.sdds.compose.uikit.calendar.DefaultCellContent
import com.sdds.compose.uikit.interactions.ValueState
import com.sdds.compose.uikit.interactions.getValueAsState
import com.sdds.compose.uikit.internal.calendar.calendarCellScope
import com.sdds.compose.uikit.internal.calendar.roleFor
import com.sdds.compose.uikit.internal.grid.BaseGridCell
import com.sdds.compose.uikit.internal.grid.GridCellShapes
import com.sdds.compose.uikit.internal.grid.GridCellsLayout
import com.sdds.compose.uikit.internal.grid.GridItemVisualState
import com.sdds.compose.uikit.internal.grid.GridRowsHeight
import com.sdds.compose.uikit.internal.grid.gridCellShapes
import com.sdds.compose.uikit.motion.Motion
import com.sdds.compose.uikit.motion.components.calendar.CalendarCellMotionStyle
import com.sdds.compose.uikit.motion.components.calendar.rememberCalendarCellMotion

/**
 * Сетка одного месяца календаря: `7 × 6` равных ячеек,
 * показывающих [com.sdds.compose.uikit.calendar.CalendarMonth.days].
 *
 * Чисто презентационный компонент — «глупый» рендер (design.md, Decision 7): не хранит
 * состояние, не считает календарную арифметику, не листает месяцы и не решает, что
 * считать выбранным. Канал наружу по клику — [onDayClick], вызываемый с полной моделью
 * дня, включая [com.sdds.compose.uikit.calendar.CalendarDay.isOutOfMonth]. Всю логику держит вызывающий код
 * (например, составной [Calendar]). Рядом с ним наблюдатель [onCellClick]: он только сообщает о тапе
 * и ничего не решает (design.md, Decision 25).
 *
 * Рядов всегда [com.sdds.compose.uikit.calendar.CalendarMonth.ROW_COUNT]:
 * [com.sdds.compose.uikit.calendar.CalendarMonth] отдаёт ровно
 * [com.sdds.compose.uikit.calendar.CalendarMonth.CELL_COUNT] ячеек, поэтому страницы листания одинаковы по высоте.
 * Высота же делится из предложенного пространства ([GridRowsHeight.Stretched]) — у ячейки дня больше нет
 * собственного токена, размер дня производен от размеров календаря (design.md, Decision 16).
 * Отсюда требование: **сетке нужна область с ограниченной высотой**. В контейнере без высоты
 * (колонка карточки, вертикальный скролл без `Modifier.height`) делить нечего и ряды сожмутся до
 * высоты контента ячеек.
 *
 * Дни соседнего месяца ([com.sdds.compose.uikit.calendar.CalendarDay.isOutOfMonth])
 * показываются приглушённо и остаются кликабельными — состояние [GridItemExtraState.OutOfPeriod] в стиле.
 *
 * Недоступные дни ([isDayEnabled] вернул `false`) приглушаются тем же [CalendarGridStyle.disabledAlpha]
 * и не реагируют на тап: ни не выбирают, ни не листают страницу (design.md, Decision 23).
 * Приглушённость у них общая с чужими днями, а кликабельность — разная: чужой день листает
 * страницу, недоступный — нет.
 *
 * Оформление ячейки — фон, форма, индикация, кольцо «сегодня», семантика выбранности — всегда
 * принадлежит сетке: [cellContent] рисует только внутри её области (design.md, Decision 20).
 *
 * @param month Данные месяца из [com.sdds.compose.uikit.calendar.CalendarMonth.of].
 * @param selection Текущий выбор или `null`: одиночный день, незакрытый или закрытый
 * диапазон (см. [com.sdds.compose.uikit.calendar.DaySelection]). По нему считается роль каждой ячейки — [roleFor].
 * @param onDayClick Вызывается при клике по любому дню, включая дни соседних месяцев.
 * @param modifier Модификатор сетки.
 * @param today Сегодняшняя дата для подсветки [GridItemExtraState.Current] или `null`.
 * Приходит извне: компонент не читает системные часы, чтобы оставаться детерминированным
 * (в том числе в скриншотных тестах).
 * @param isDayEnabled Доступность дня: `false` — день приглушён, тап по нему игнорируется.
 * По умолчанию доступны все дни. Проверка лежит здесь, а не в [onDayClick], чтобы недоступный
 * день не получил ни нажатия, ни индикации; правила выбора при этом считает вызывающий код
 * (см. [Calendar] и `resolveDayClick`).
 * @param onCellClick Сообщение о тапе по ячейке для вызывающего кода: вызывается ровно один раз
 * и раньше [onDayClick], поэтому роль в переданном [CalendarCellScope] — та, что была ДО тапа,
 * а его итог наблюдателю неизвестен. Права вето нет ([Unit]): выбор и листание остаются на том,
 * что решил обработчик [onDayClick]. Недоступный день сообщения не получает — он и тапа не получает.
 * Канал нужен сценарию «тап → показать события дня», в том числе когда выбирать нечего и выбор
 * наружу не меняется никогда ([CalendarSelectionMode.None]) (design.md, Decision 25).
 * @param cellContentDescription Описание ячейки для доступности; вызывается для каждой ячейки
 * сетки с [com.sdds.compose.uikit.calendar.CalendarCellScope] — дата, нарисованная подпись, роль,
 * «сегодня», признак «хвоста» соседнего месяца. Возвращённая строка при озвучивании **заменяет** номер дня
 * поэтому дату нужно включать в неё самой; `null` или пустая строка оставляют ячейке её номер. Роль в выборе
 * передавать не нужно — выбранность озвучивает семантика самой ячейки.
 * @param style Стиль сетки; по умолчанию берётся из [LocalCalendarGridStyle].
 * @param motion Объект анимаций тех значений, что сетка разрешает сама: зазоры и формы ячеек.
 * В ячейки он НЕ передаётся — каждая строит свой: наведение, нажатие и выбранность у ячеек
 * независимые, а один `MotionContext` на все 42 ячейки публиковал бы их состояния в один
 * источник, и анимировались бы все ячейки по состоянию последней.
 * @param cellContent Содержимое ячейки: вызывается для каждой ячейки с её
 * [com.sdds.compose.uikit.calendar.CalendarCellScope] и рисуется ВНУТРИ области, которую занимает ячейка
 * вместе со своим оформлением. По умолчанию — [DefaultCellContent], то есть номер дня.
 * Контент-слот, а не параметр с данными, — чтобы форма чужих данных не входила в API сетки (design.md, Decision 20);
 * свои события держатся в замыкании лямбды и читаются из неё по `cell.date`.
 * Ограничения контента: ряд имеет жёсткую высоту (деление высоты ряда даёт `min = max`), поэтому
 * контент обязан в неё помещаться; контейнер центрирован, а подпись уже получила
 * [CalendarGridStyle.cellTextStyle] и кисть цвета ячейки — свой текст можно создавать без цвета.
 * Вылезшее за границу ячейки рисуется поверх соседей и рвёт пояс диапазона, поэтому режут контент
 * только целиком, если это нужно ему самому.
 */
@Composable
fun CalendarGrid(
    month: CalendarMonth,
    selection: DaySelection?,
    onDayClick: (CalendarDay) -> Unit,
    modifier: Modifier = Modifier,
    today: DayDate? = null,
    isDayEnabled: (DayDate) -> Boolean = { true },
    onCellClick: ((CalendarCellScope) -> Unit)? = null,
    cellContentDescription: (CalendarCellScope) -> String? = { null },
    style: CalendarGridStyle = LocalCalendarGridStyle.current,
    motion: Motion<CalendarCellMotionStyle> = rememberCalendarCellMotion(),
    cellContent: @Composable (CalendarCellScope) -> Unit = { it.DefaultCellContent() },
) {
    val horizontalGap by style.dimensions.horizontalGap.getValueAsState(motion.context)
    val verticalGap by style.dimensions.verticalGap.getValueAsState(motion.context)
    val externalCellShape by style.cellExternalShape.getValueAsState(motion.context)
    val internalCellShape by style.cellInternalShape.getValueAsState(motion.context)
    // Формы считаются один раз на сетку и уходят ячейкам ссылкой: форма зависит от роли ячейки,
    // а тот же набор нужен вызывающему коду для обводки текущего дня.
    val cellShapes = remember(externalCellShape, internalCellShape) {
        gridCellShapes(externalCellShape, internalCellShape)
    }
    // Стиль провайдится вниз, чтобы содержимое ячейки брало геометрию из того же стиля, которым
    // залита сама ячейка, а не из ambient-значения Local (см. Modifier.calendarEventIndicators).
    CompositionLocalProvider(LocalCalendarGridStyle provides style) {
        GridCellsLayout(
            columns = CalendarMonth.COLUMN_COUNT,
            modifier = modifier,
            horizontalGap = horizontalGap,
            verticalGap = verticalGap,
            rowsHeight = GridRowsHeight.Stretched(CalendarMonth.ROW_COUNT),
        ) {
            month.days.forEach { day ->
                val role = roleFor(day.date, selection)
                val scope = day.calendarCellScope(role = role, isToday = today == day.date)
                CalendarDayCell(
                    scope = scope,
                    cellShapes = cellShapes,
                    contentDescription = cellContentDescription(scope),
                    style = style,
                    enabled = isDayEnabled(day.date),
                    onClick = {
                        // Порядок по контракту: наблюдатель узнаёт о тапе раньше правил выбора (Decision 25).
                        onCellClick?.invoke(scope)
                        onDayClick(day)
                    },
                    cellContent = cellContent,
                )
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    scope: CalendarCellScope,
    cellShapes: GridCellShapes,
    contentDescription: String?,
    style: CalendarGridStyle,
    enabled: Boolean = true,
    onClick: () -> Unit,
    cellContent: @Composable (CalendarCellScope) -> Unit,
    motion: Motion<CalendarCellMotionStyle> = rememberCalendarCellMotion(),
) {
    val role = scope.role
    val visualState = GridItemVisualState(
        role = role,
        isOutOfPeriod = scope.isOutOfPeriod,
        isCurrent = scope.isToday,
    )
    val currentShape = cellShapes.forRole(role)
    BaseGridCell(
        visualState = visualState,
        style = style,
        shape = currentShape,
        strokeShape = if (role == GridItemRole.RangeMiddle) cellShapes.single else currentShape,
        onClick = onClick,
        contentDescription = contentDescription,
        enabled = enabled,
        motion = motion,
    ) {
        cellContent(scope)
    }
}

/**
 * Состояния ячейки сетки, независимые от её выбора.
 *
 * [ValueState] для разрешения [com.sdds.compose.uikit.interactions.StatefulValue] в стилях:
 * бренд может задать отдельное значение, например, для дня из соседнего месяца
 * (`{OutOfPeriod}`) или для сегодняшнего дня (`{Current}`), комбинируя их с выбором
 * (`{Current, Selected}`).
 *
 * Значения не взаимоисключающие и могут учитываться одновременно: сегодняшний день,
 * попавший в «хвост» соседнего месяца, — это `{Current, OutOfPeriod}`.
 *
 * Размечен отдельно от ролей выбора ([GridItemRole]): роли выбираются одна из нескольких,
 * а эти состояния добавочные — учитываются и с ролью, и друг с другом, поэтому это два разных
 * набора состояний, а не один enum. Оба публикуются: без них бренд не адресует ячейку стилем.
 */
@ApiStateSet(components = ["CalendarGrid"])
enum class GridItemExtraState : ValueState {

    /**
     * Значение ячейки принадлежит соседнему периоду — например, день соседнего месяца,
     * которым добирается сетка до фиксированного числа рядов.
     */
    OutOfPeriod,

    /**
     * Значение ячейки совпадает с текущим — сегодняшний день на сетке дней.
     *
     * Признак выставляется только дням: «сегодня» приходит параметром [CalendarGrid.today] и
     * сверяется с датой ячейки. Сетка периодов его пока не вычисляет (текущие месяц или год
     * стилем не адресуются), так что на уровнях периодов состояние всегда выключено.
     */
    Current,
}

/**
 * Роль ячейки сетки относительно текущего выбора.
 *
 * [ValueState], чтобы участвовать в разрешении [com.sdds.compose.uikit.interactions.StatefulValue]:
 * значение для набора `{RangeMiddle, OutOfPeriod}` приоритетнее, чем для `{RangeMiddle}`
 * или `{OutOfPeriod}`, по общему правилу `StatefulValue`.
 *
 * Роли диапазона соответствуют [DaySelection.Range]: начало и конец
 * скругляются со своей стороны, середина — нет, поэтому стиль описывает их отдельно. Набор
 * `{Selected}` при этом покрывает все роли сразу (выбранность публикует [BaseGridCell]), так
 * что нерольные темы продолжают работать без изменений.
 *
 * @see GridItemExtraState
 * @see GridItemVisualState
 */
@ApiStateSet(components = ["CalendarGrid"])
enum class GridItemRole : ValueState {

    /** Ячейка не участвует в выборе. */
    None,

    /** Одиночная выбранная ячейка. */
    Single,

    /** Первая ячейка выбранного диапазона. */
    @ApiName(name = "range-start")
    RangeStart,

    /** Ячейка внутри выбранного диапазона (не первая и не последняя). */
    @ApiName(name = "range-middle")
    RangeMiddle,

    /** Последняя ячейка выбранного диапазона. */
    @ApiName(name = "range-end")
    RangeEnd,
}
