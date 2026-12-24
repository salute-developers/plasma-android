package com.sdds.compose.uikit

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.structuralEqualityPolicy
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sdds.api.info.compose.ApiInfo
import com.sdds.compose.uikit.graphics.brush.asStatefulBrush
import com.sdds.compose.uikit.interactions.InteractiveColor
import com.sdds.compose.uikit.interactions.InteractiveState
import com.sdds.compose.uikit.interactions.StatefulValue
import com.sdds.compose.uikit.interactions.asStatefulBrush
import com.sdds.compose.uikit.interactions.asStatefulValue
import com.sdds.compose.uikit.style.Style
import com.sdds.compose.uikit.style.StyleBuilder

/**
 * CompositionLocal с [CalendarGridStyle] для компонента [CalendarGrid].
 */
val LocalCalendarGridStyle: ProvidableCompositionLocal<CalendarGridStyle> =
    compositionLocalOf(structuralEqualityPolicy()) { CalendarGridStyle.builder().style() }

/**
 * Стиль компонента сетки календаря.
 *
 * Определяет оформление дня (фон, форму и цвет номера) и геометрию сетки. Значения дня
 * заданы как [StatefulValue] и разрешаются по состояниям ячейки:
 * - [InteractiveState.Selected] — выбранный день (одиночная селекция);
 * - [GridItemExtraState.OutOfPeriod] — день соседнего месяца;
 * - [GridItemExtraState.Current] — сегодняшний день.
 *
 * Значения по умолчанию — fallback-плейсхолдеры: фирменные токены подключает
 * `theme-converter` в модулях брендов (`tokens/`), здесь их настраивать не нужно.
 *
 * @see CalendarGridColors
 * @see CalendarGridDimensions
 */
@Immutable
interface CalendarGridStyle : Style {

    /**
     * Основная форма ячейки.
     * Используется для определения всех скруглений одиночно выбранной ячейки и
     * внешних скруглений крайних ячеек диапазона.
     */
    val cellExternalShape: StatefulValue<CornerBasedShape>

    /**
     * Второстепенная форма ячейки.
     * Используется для определения внутренних скруглений ячеек внутри диапазона.
     */
    val cellInternalShape: StatefulValue<CornerBasedShape>

    /**
     * Стиль текста ячейки
     */
    val cellTextStyle: StatefulValue<TextStyle>

    /**
     * Цвета и форма дня в различных состояниях.
     */
    val colors: CalendarGridColors

    /**
     * Геометрия сетки: толщина обводки ячейки, зазоры между колонками и рядами, размеры
     * полосы точек-индикаторов.
     *
     * Размера ячейки здесь нет намеренно: он производен от размеров календаря — ряды делят
     * остаток высоты, а ширина делится между колонками равными долями (design.md, Decision 16).
     */
    val dimensions: CalendarGridDimensions

    /**
     * Прозрачность недоступной ячейки (0.0–1.0).
     */
    val disabledAlpha: Float

    companion object {

        /**
         * Возвращает билдер [CalendarGridStyleBuilder] для создания стиля.
         */
        fun builder(receiver: Any? = null): CalendarGridStyleBuilder =
            DefaultCalendarGridStyle.Builder()
    }
}

/**
 * Билдер для создания [CalendarGridStyle].
 */
@ApiInfo
interface CalendarGridStyleBuilder : StyleBuilder<CalendarGridStyle> {

    /**
     * Конфигурирует цвета и форму дня.
     * @param builder лямбда для настройки [CalendarGridColorsBuilder]
     */
    @Composable
    fun colors(builder: @Composable CalendarGridColorsBuilder.() -> Unit): CalendarGridStyleBuilder

    /**
     * Конфигурирует геометрию сетки.
     * @param builder лямбда для настройки [CalendarGridDimensionsBuilder]
     */
    @Composable
    fun dimensions(builder: @Composable CalendarGridDimensionsBuilder.() -> Unit): CalendarGridStyleBuilder

    /**
     * Устанавливает стиль текста ячейки
     */
    fun cellTextStyle(textStyle: TextStyle): CalendarGridStyleBuilder =
        cellTextStyle(textStyle.asStatefulValue())

    /**
     * Устанавливает стиль текста ячейки
     */
    fun cellTextStyle(textStyle: StatefulValue<TextStyle>): CalendarGridStyleBuilder

    /**
     * Устанавливает основную форму ячейки.
     */
    fun cellExternalShape(shape: CornerBasedShape): CalendarGridStyleBuilder =
        cellExternalShape(shape.asStatefulValue())

    /**
     * Устанавливает основную форму ячейки.
     */
    fun cellExternalShape(shape: StatefulValue<CornerBasedShape>): CalendarGridStyleBuilder

    /**
     * Устанавливает второстепенную форму ячейки.
     */
    fun cellInternalShape(shape: CornerBasedShape): CalendarGridStyleBuilder =
        cellInternalShape(shape.asStatefulValue())

    /**
     * Устанавливает второстепенную форму ячейки.
     */
    fun cellInternalShape(shape: StatefulValue<CornerBasedShape>): CalendarGridStyleBuilder

    /**
     * Прозрачность недоступной ячейки (0.0–1.0).
     */
    fun disabledAlpha(disabledAlpha: Float): CalendarGridStyleBuilder
}

/**
 * Цветовая схема дня календарной сетки.
 * Определяет фон, форму и цвет номера для различных состояний ячейки.
 */
@Immutable
interface CalendarGridColors {

    /**
     * Фон ячейки.
     */
    val cellBackground: StatefulValue<Brush>

    /**
     * Цвет текста ячейки.
     */
    val cellTextColor: StatefulValue<Brush>

    /**
     * Цвет бордера ячейки.
     */
    val cellStrokeColor: StatefulValue<Brush>

    companion object {

        /**
         * Возвращает билдер [CalendarGridColorsBuilder] для настройки цветов.
         */
        fun builder(): CalendarGridColorsBuilder = DefaultCalendarGridColors.Builder()
    }
}

/**
 * Билдер для настройки [CalendarGridColors].
 */
interface CalendarGridColorsBuilder {

    /**
     * Устанавливает фон ячейки.
     */
    fun cellBackground(color: Color): CalendarGridColorsBuilder =
        cellBackground(color.asStatefulBrush())

    /**
     * Устанавливает фон ячейки.
     */
    fun cellBackground(color: InteractiveColor): CalendarGridColorsBuilder =
        cellBackground(color.asStatefulBrush())

    /**
     * Устанавливает фон ячейки.
     */
    fun cellBackground(color: Brush): CalendarGridColorsBuilder =
        cellBackground(color.asStatefulValue())

    /**
     * Устанавливает фон ячейки.
     */
    fun cellBackground(color: StatefulValue<Brush>): CalendarGridColorsBuilder

    /**
     * Устанавливает цвет текста ячейки.
     */
    fun cellTextColor(color: Color): CalendarGridColorsBuilder =
        cellTextColor(color.asStatefulBrush())

    /**
     * Устанавливает цвет текста ячейки.
     */
    fun cellTextColor(color: InteractiveColor): CalendarGridColorsBuilder =
        cellTextColor(color.asStatefulBrush())

    /**
     * Устанавливает цвет текста ячейки.
     */
    fun cellTextColor(color: Brush): CalendarGridColorsBuilder =
        cellTextColor(color.asStatefulValue())

    /**
     * Устанавливает цвет текста ячейки.
     */
    fun cellTextColor(color: StatefulValue<Brush>): CalendarGridColorsBuilder

    /**
     * Устанавливает цвет бордера ячейки.
     */
    fun cellStrokeColor(color: Color): CalendarGridColorsBuilder =
        cellStrokeColor(color.asStatefulBrush())

    /**
     * Устанавливает цвет бордера ячейки.
     */
    fun cellStrokeColor(color: InteractiveColor): CalendarGridColorsBuilder =
        cellStrokeColor(color.asStatefulBrush())

    /**
     * Устанавливает цвет бордера ячейки.
     */
    fun cellStrokeColor(color: Brush): CalendarGridColorsBuilder =
        cellStrokeColor(color.asStatefulValue())

    /**
     * Устанавливает цвет бордера ячейки.
     */
    fun cellStrokeColor(color: StatefulValue<Brush>): CalendarGridColorsBuilder

    /**
     * Создаёт [CalendarGridColors] с настроенными значениями.
     */
    fun build(): CalendarGridColors
}

/**
 * Геометрия календарной сетки.
 */
@Immutable
interface CalendarGridDimensions {

    /**
     * Толщина бордера ячейки.
     */
    val cellStrokeWidth: StatefulValue<Dp>

    /**
     * Горизонтальный зазор между ячейками. По умолчанию 0 — ячейки стоят вплотную,
     * иначе пояс выбранного диапазона разошёлся бы по щелям.
     */
    val horizontalGap: StatefulValue<Dp>

    /**
     * Вертикальный зазор между рядами. По умолчанию 0 по той же причине.
     */
    val verticalGap: StatefulValue<Dp>

    /**
     * Диаметр точки-индикатора события.
     */
    val indicatorSize: StatefulValue<Dp>

    /**
     * Зазор между соседними точками-индикаторами.
     */
    val indicatorGap: StatefulValue<Dp>

    /**
     * Отступ полосы точек от нижнего края ячейки.
     */
    val indicatorBottomPadding: StatefulValue<Dp>

    companion object {

        /**
         * Возвращает билдер [CalendarGridDimensionsBuilder] для настройки геометрии.
         */
        fun builder(): CalendarGridDimensionsBuilder = DefaultCalendarGridDimensions.Builder()
    }
}

/**
 * Билдер для настройки [CalendarGridDimensions].
 */
interface CalendarGridDimensionsBuilder {

    /**
     * Устанавливает толщину бордера ячейки.
     */
    fun cellStrokeWidth(strokeWidth: Dp): CalendarGridDimensionsBuilder =
        cellStrokeWidth(strokeWidth.asStatefulValue())

    /**
     * Устанавливает толщину бордера ячейки.
     */
    fun cellStrokeWidth(strokeWidth: StatefulValue<Dp>): CalendarGridDimensionsBuilder

    /**
     * Устанавливает горизонтальный зазор между ячейками.
     */
    fun horizontalGap(horizontalGap: Dp): CalendarGridDimensionsBuilder =
        horizontalGap(horizontalGap.asStatefulValue())

    /**
     * Устанавливает горизонтальный зазор между ячейками.
     */
    fun horizontalGap(horizontalGap: StatefulValue<Dp>): CalendarGridDimensionsBuilder

    /**
     * Устанавливает вертикальный зазор между рядами.
     */
    fun verticalGap(verticalGap: Dp): CalendarGridDimensionsBuilder =
        verticalGap(verticalGap.asStatefulValue())

    /**
     * Устанавливает вертикальный зазор между рядами.
     */
    fun verticalGap(verticalGap: StatefulValue<Dp>): CalendarGridDimensionsBuilder

    /**
     * Устанавливает диаметр точки-индикатора события.
     */
    fun indicatorSize(size: Dp): CalendarGridDimensionsBuilder =
        indicatorSize(size.asStatefulValue())

    /**
     * Устанавливает диаметр точки-индикатора события.
     */
    fun indicatorSize(size: StatefulValue<Dp>): CalendarGridDimensionsBuilder

    /**
     * Устанавливает зазор между соседними точками-индикаторами.
     */
    fun indicatorGap(gap: Dp): CalendarGridDimensionsBuilder =
        indicatorGap(gap.asStatefulValue())

    /**
     * Устанавливает зазор между соседними точками-индикаторами.
     */
    fun indicatorGap(gap: StatefulValue<Dp>): CalendarGridDimensionsBuilder

    /**
     * Устанавливает отступ полосы точек от нижнего края ячейк.
     */
    fun indicatorBottomPadding(padding: Dp): CalendarGridDimensionsBuilder =
        indicatorBottomPadding(padding.asStatefulValue())

    /**
     * Устанавливает отступ полосы точек от нижнего края ячейки.
     */
    fun indicatorBottomPadding(padding: StatefulValue<Dp>): CalendarGridDimensionsBuilder

    /**
     * Создаёт [CalendarGridDimensions] с настроенными значениями.
     */
    fun build(): CalendarGridDimensions
}

private data class DefaultCalendarGridStyle(
    override val colors: CalendarGridColors,
    override val dimensions: CalendarGridDimensions,
    override val cellExternalShape: StatefulValue<CornerBasedShape>,
    override val cellInternalShape: StatefulValue<CornerBasedShape>,
    override val disabledAlpha: Float,
    override val cellTextStyle: StatefulValue<TextStyle>,
) : CalendarGridStyle {

    class Builder : CalendarGridStyleBuilder {
        private val colorsBuilder: CalendarGridColorsBuilder = CalendarGridColors.builder()
        private val dimensionsBuilder: CalendarGridDimensionsBuilder = CalendarGridDimensions.builder()
        private var cellExternalShape: StatefulValue<CornerBasedShape>? = null
        private var cellInternalShape: StatefulValue<CornerBasedShape>? = null
        private var disabledAlpha: Float? = null
        private var cellTextStyle: StatefulValue<TextStyle>? = null

        @Composable
        override fun colors(builder: @Composable CalendarGridColorsBuilder.() -> Unit):
            CalendarGridStyleBuilder = apply { this.colorsBuilder.builder() }

        @Composable
        override fun dimensions(builder: @Composable CalendarGridDimensionsBuilder.() -> Unit):
            CalendarGridStyleBuilder = apply { this.dimensionsBuilder.builder() }

        override fun cellTextStyle(textStyle: StatefulValue<TextStyle>): CalendarGridStyleBuilder =
            apply { cellTextStyle = textStyle }

        override fun cellExternalShape(shape: StatefulValue<CornerBasedShape>): CalendarGridStyleBuilder =
            apply { cellExternalShape = shape }

        override fun cellInternalShape(shape: StatefulValue<CornerBasedShape>): CalendarGridStyleBuilder =
            apply { cellInternalShape = shape }

        override fun disabledAlpha(disabledAlpha: Float): CalendarGridStyleBuilder =
            apply { this.disabledAlpha = disabledAlpha }

        override fun style(): CalendarGridStyle = DefaultCalendarGridStyle(
            colors = colorsBuilder.build(),
            dimensions = dimensionsBuilder.build(),
            cellExternalShape = cellExternalShape ?: RoundedCornerShape(0.dp).asStatefulValue(),
            cellInternalShape = cellInternalShape ?: RoundedCornerShape(0.dp).asStatefulValue(),
            disabledAlpha = disabledAlpha ?: DEFAULT_DISABLED_ALPHA,
            cellTextStyle = cellTextStyle ?: TextStyle.Default.asStatefulValue(),
        )
    }
}

private data class DefaultCalendarGridColors(
    override val cellBackground: StatefulValue<Brush>,
    override val cellTextColor: StatefulValue<Brush>,
    override val cellStrokeColor: StatefulValue<Brush>,
) : CalendarGridColors {

    class Builder : CalendarGridColorsBuilder {
        private var cellBackground: StatefulValue<Brush>? = null

        private var cellTextColor: StatefulValue<Brush>? = null
        private var cellStrokeColor: StatefulValue<Brush>? = null

        override fun cellBackground(color: StatefulValue<Brush>): CalendarGridColorsBuilder =
            apply { this.cellBackground = color }

        override fun cellStrokeColor(color: StatefulValue<Brush>): CalendarGridColorsBuilder =
            apply { this.cellStrokeColor = color }

        override fun cellTextColor(color: StatefulValue<Brush>): CalendarGridColorsBuilder =
            apply { this.cellTextColor = color }

        override fun build(): CalendarGridColors = DefaultCalendarGridColors(
            cellBackground = cellBackground ?: Color.Transparent.asStatefulBrush(),
            cellTextColor = cellTextColor ?: Color.Black.asStatefulBrush(),
            cellStrokeColor = cellStrokeColor ?: Color.Black.asStatefulBrush(),
        )
    }
}

private data class DefaultCalendarGridDimensions(
    override val horizontalGap: StatefulValue<Dp>,
    override val verticalGap: StatefulValue<Dp>,
    override val cellStrokeWidth: StatefulValue<Dp>,
    override val indicatorSize: StatefulValue<Dp>,
    override val indicatorGap: StatefulValue<Dp>,
    override val indicatorBottomPadding: StatefulValue<Dp>,
) : CalendarGridDimensions {

    class Builder : CalendarGridDimensionsBuilder {
        private var horizontalGap: StatefulValue<Dp>? = null
        private var verticalGap: StatefulValue<Dp>? = null
        private var cellStrokeWidth: StatefulValue<Dp>? = null
        private var indicatorSize: StatefulValue<Dp>? = null
        private var indicatorGap: StatefulValue<Dp>? = null
        private var indicatorBottomPadding: StatefulValue<Dp>? = null

        override fun cellStrokeWidth(strokeWidth: StatefulValue<Dp>): CalendarGridDimensionsBuilder =
            apply { this.cellStrokeWidth = strokeWidth }

        override fun horizontalGap(horizontalGap: StatefulValue<Dp>): CalendarGridDimensionsBuilder =
            apply { this.horizontalGap = horizontalGap }

        override fun verticalGap(verticalGap: StatefulValue<Dp>): CalendarGridDimensionsBuilder =
            apply { this.verticalGap = verticalGap }

        override fun indicatorSize(size: StatefulValue<Dp>): CalendarGridDimensionsBuilder =
            apply { this.indicatorSize = size }

        override fun indicatorGap(gap: StatefulValue<Dp>): CalendarGridDimensionsBuilder =
            apply { this.indicatorGap = gap }

        override fun indicatorBottomPadding(padding: StatefulValue<Dp>): CalendarGridDimensionsBuilder =
            apply { this.indicatorBottomPadding = padding }

        override fun build(): CalendarGridDimensions = DefaultCalendarGridDimensions(
            horizontalGap = horizontalGap ?: 0.dp.asStatefulValue(),
            verticalGap = verticalGap ?: 0.dp.asStatefulValue(),
            cellStrokeWidth = cellStrokeWidth ?: 1.dp.asStatefulValue(),
            indicatorSize = indicatorSize ?: 3.dp.asStatefulValue(),
            indicatorGap = indicatorGap ?: 2.dp.asStatefulValue(),
            indicatorBottomPadding = indicatorBottomPadding ?: 4.dp.asStatefulValue(),
        )
    }
}

private const val DEFAULT_DISABLED_ALPHA = 0.4f
