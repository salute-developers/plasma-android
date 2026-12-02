package com.sdds.compose.uikit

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
import com.sdds.compose.uikit.interactions.StatefulValue
import com.sdds.compose.uikit.interactions.asStatefulBrush
import com.sdds.compose.uikit.interactions.asStatefulValue
import com.sdds.compose.uikit.style.Style
import com.sdds.compose.uikit.style.StyleBuilder

/**
 * CompositionLocal с [CalendarStyle] для компонента [Calendar].
 */
val LocalCalendarStyle: ProvidableCompositionLocal<CalendarStyle> =
    compositionLocalOf(structuralEqualityPolicy()) { CalendarStyle.builder().style() }

/**
 * Стиль составного компонента календаря: заголовок месяца, строка сокращённых названий
 * дней недели, отступы и стиль вложенной сетки дней.
 *
 * Оформление самого дня живёт в [gridStyle] ([CalendarGridStyle]) — календарь не дублирует
 * его, а встраивает [CalendarGrid].
 *
 * Значения по умолчанию — fallback-плейсхолдеры: фирменные токены подключает
 * `theme-converter` в модулях брендов (`tokens/`).
 *
 * @see CalendarGridStyle
 * @see CalendarDimensions
 */
@Immutable
interface CalendarStyle : Style {

    /**
     * Стиль вложенной сетки дней.
     */
    val gridStyle: CalendarGridStyle

    /**
     * Стиль текста заголовка месяца.
     */
    val headerTextStyle: StatefulValue<TextStyle>

    /**
     * Стиль текста названий дней недели.
     */
    val weekDaysTextStyle: StatefulValue<TextStyle>

    /**
     * Источник изображения иконки переключения типа периода
     */
    val periodSelectorIcon: ImageSource?
        get() = null

    /**
     * Источник изображения иконки переключения следующего периода
     */
    val nextPeriodIcon: ImageSource?
        get() = null

    /**
     * Источник изображения иконки переключения предыдущего периода
     */
    val prevPeriodIcon: ImageSource?
        get() = null

    /**
     * Расположение заголовка и стрелок листания в хедере.
     */
    val periodSelectorAlign: PeriodSelectorAlign
        get() = PeriodSelectorAlign.Start

    /**
     * Отступы компонента.
     */
    val dimensions: CalendarDimensions

    /**
     * Цвета компонента.
     */
    val colors: CalendarColors

    companion object {

        /**
         * Возвращает билдер [CalendarStyleBuilder] для создания стиля.
         */
        fun builder(receiver: Any? = null): CalendarStyleBuilder =
            DefaultCalendarStyle.Builder()
    }
}

/**
 * Билдер для создания [CalendarStyle].
 */
@ApiInfo
interface CalendarStyleBuilder : StyleBuilder<CalendarStyle> {

    /**
     * Устанавливает стиль вложенной сетки дней.
     */
    fun gridStyle(gridStyle: CalendarGridStyle): CalendarStyleBuilder

    /**
     * Устанавливает стиль текста заголовка месяца.
     */
    fun headerTextStyle(textStyle: TextStyle): CalendarStyleBuilder =
        headerTextStyle(textStyle.asStatefulValue())

    /**
     * Устанавливает стиль текста заголовка месяца.
     */
    fun headerTextStyle(textStyle: StatefulValue<TextStyle>): CalendarStyleBuilder

    /**
     * Устанавливает стиль текста названий дней недели.
     */
    fun weekDaysTextStyle(textStyle: TextStyle): CalendarStyleBuilder =
        weekDaysTextStyle(textStyle.asStatefulValue())

    /**
     * Устанавливает стиль текста названий дней недели.
     */
    fun weekDaysTextStyle(textStyle: StatefulValue<TextStyle>): CalendarStyleBuilder

    /**
     * Устанавливает источник изображения иконки переключения отображаемого периода [imageSource]
     */
    fun periodSelectorIcon(imageSource: ImageSource): CalendarStyleBuilder

    /**
     * Устанавливает источник изображения иконки переключения следующего периода [imageSource]
     */
    fun nextPeriodIcon(imageSource: ImageSource): CalendarStyleBuilder

    /**
     * Устанавливает источник изображения иконки переключения предыдущего периода [imageSource]
     */
    fun prevPeriodIcon(imageSource: ImageSource): CalendarStyleBuilder

    /**
     * Устанавливает расположение заголовка и стрелок листания в хедере [align]
     */
    fun periodSelectorAlign(align: PeriodSelectorAlign): CalendarStyleBuilder

    /**
     * Конфигурирует отступы и размеры компонента.
     */
    @Composable
    fun dimensions(builder: @Composable CalendarDimensionsBuilder.() -> Unit): CalendarStyleBuilder

    /**
     * Конфигурирует цвета компонента.
     */
    @Composable
    fun colors(builder: @Composable CalendarColorsBuilder.() -> Unit): CalendarStyleBuilder
}

/**
 * Отступы составного календаря.
 */
@Immutable
interface CalendarDimensions {

    /** Отступ между заголовком и контентом ниже. */
    val headerBottomGap: StatefulValue<Dp>

    /** Отступ между строкой дней недели и сеткой. */
    val weekDaysBottomGap: StatefulValue<Dp>

    /** Высота ячееек с названиями дней недели. */
    val weekDaysHeight: StatefulValue<Dp>

    companion object {

        /**
         * Возвращает билдер [CalendarDimensionsBuilder].
         */
        fun builder(): CalendarDimensionsBuilder = DefaultCalendarDimensions.Builder()
    }
}

/**
 * Билдер для настройки [CalendarDimensions].
 */
interface CalendarDimensionsBuilder {

    /** Устанавливает отступ между заголовком и строкой дней недели. */
    fun headerBottomGap(gap: Dp): CalendarDimensionsBuilder =
        headerBottomGap(gap.asStatefulValue())

    /** Устанавливает отступ между заголовком и строкой дней недели. */
    fun headerBottomGap(gap: StatefulValue<Dp>): CalendarDimensionsBuilder

    /** Устанавливает отступ между строкой дней недели и сеткой. */
    fun weekDaysBottomGap(gap: Dp): CalendarDimensionsBuilder =
        weekDaysBottomGap(gap.asStatefulValue())

    /** Устанавливает отступ между строкой дней недели и сеткой. */
    fun weekDaysBottomGap(gap: StatefulValue<Dp>): CalendarDimensionsBuilder

    /** Устанавливает высоту ячееек с названиями дней недели */
    fun weekDaysHeight(height: Dp): CalendarDimensionsBuilder =
        weekDaysHeight(height.asStatefulValue())

    /** Устанавливает высоту ячееек с названиями дней недели. */
    fun weekDaysHeight(height: StatefulValue<Dp>): CalendarDimensionsBuilder

    /**
     * Создаёт [CalendarDimensions] с настроенными значениями.
     */
    fun build(): CalendarDimensions
}

/**
 * Цветовая схема календаря.
 */
@Immutable
interface CalendarColors {

    /**
     * Цвет текста в header.
     */
    val headerTextColor: StatefulValue<Brush>

    /**
     * Цвет текста названий дней недели.
     */
    val weekDaysTextColor: StatefulValue<Brush>

    /**
     * Цвет иконки переключения следующего периода.
     */
    val nextPeriodIconColor: StatefulValue<Brush>

    /**
     * Цвет иконки переключения предыдущего периода.
     */
    val prevPeriodIconColor: StatefulValue<Brush>

    /**
     * Цвет иконки переключения типа периода.
     */
    val periodSelectorIconColor: StatefulValue<Brush>

    companion object {

        /**
         * Возвращает билдер [CalendarColorsBuilder] для настройки цветов.
         */
        fun builder(): CalendarColorsBuilder = DefaultCalendarColors.Builder()
    }
}

/**
 * Билдер для настройки [CalendarColors].
 */
interface CalendarColorsBuilder {

    /** Устанавливает цвет [color] текста в header. */
    fun headerTextColor(color: Color): CalendarColorsBuilder =
        headerTextColor(color.asStatefulBrush())

    /** Устанавливает цвет [color] текста в header. */
    fun headerTextColor(color: InteractiveColor): CalendarColorsBuilder =
        headerTextColor(color.asStatefulBrush())

    /** Устанавливает цвет [color] текста в header. */
    fun headerTextColor(color: Brush): CalendarColorsBuilder =
        headerTextColor(color.asStatefulValue())

    /** Устанавливает цвет [color] текста в header. */
    fun headerTextColor(color: StatefulValue<Brush>): CalendarColorsBuilder

    /** Устанавливает цвет [color] текста названий дней недели. */
    fun weekDaysTextColor(color: Color): CalendarColorsBuilder =
        weekDaysTextColor(color.asStatefulBrush())

    /** Устанавливает цвет [color] текста названий дней недели. */
    fun weekDaysTextColor(color: InteractiveColor): CalendarColorsBuilder =
        weekDaysTextColor(color.asStatefulBrush())

    /** Устанавливает цвет [color] текста названий дней недели. */
    fun weekDaysTextColor(color: Brush): CalendarColorsBuilder =
        weekDaysTextColor(color.asStatefulValue())

    /** Устанавливает цвет [color] текста названий дней недели. */
    fun weekDaysTextColor(color: StatefulValue<Brush>): CalendarColorsBuilder

    /** Устанавливает цвет [color] иконки переключения следующего периода. */
    fun nextPeriodIconColor(color: Color): CalendarColorsBuilder =
        nextPeriodIconColor(color.asStatefulBrush())

    /** Устанавливает цвет [color] иконки переключения следующего периода. */
    fun nextPeriodIconColor(color: InteractiveColor): CalendarColorsBuilder =
        nextPeriodIconColor(color.asStatefulBrush())

    /** Устанавливает цвет [color] иконки переключения следующего периода. */
    fun nextPeriodIconColor(color: Brush): CalendarColorsBuilder =
        nextPeriodIconColor(color.asStatefulValue())

    /** Устанавливает цвет [color] иконки переключения следующего периода. */
    fun nextPeriodIconColor(color: StatefulValue<Brush>): CalendarColorsBuilder

    /** Устанавливает цвет [color] иконки переключения предыдущего периода. */
    fun prevPeriodIconColor(color: Color): CalendarColorsBuilder =
        prevPeriodIconColor(color.asStatefulBrush())

    /** Устанавливает цвет [color] иконки переключения предыдущего периода. */
    fun prevPeriodIconColor(color: InteractiveColor): CalendarColorsBuilder =
        prevPeriodIconColor(color.asStatefulBrush())

    /** Устанавливает цвет [color] иконки переключения предыдущего периода. */
    fun prevPeriodIconColor(color: Brush): CalendarColorsBuilder =
        prevPeriodIconColor(color.asStatefulValue())

    /** Устанавливает цвет [color] иконки переключения предыдущего периода. */
    fun prevPeriodIconColor(color: StatefulValue<Brush>): CalendarColorsBuilder

    /** Устанавливает цвет [color] иконки переключения типа периода. */
    fun periodSelectorIconColor(color: Color): CalendarColorsBuilder =
        periodSelectorIconColor(color.asStatefulBrush())

    /** Устанавливает цвет [color] иконки переключения типа периода. */
    fun periodSelectorIconColor(color: InteractiveColor): CalendarColorsBuilder =
        periodSelectorIconColor(color.asStatefulBrush())

    /** Устанавливает цвет [color] иконки переключения типа периода. */
    fun periodSelectorIconColor(color: Brush): CalendarColorsBuilder =
        periodSelectorIconColor(color.asStatefulValue())

    /** Устанавливает цвет [color] иконки переключения типа периода. */
    fun periodSelectorIconColor(color: StatefulValue<Brush>): CalendarColorsBuilder

    /**
     * Создаёт [CalendarColors] с настроенными значениями.
     */
    fun build(): CalendarColors
}

private data class DefaultCalendarColors(
    override val headerTextColor: StatefulValue<Brush>,
    override val weekDaysTextColor: StatefulValue<Brush>,
    override val nextPeriodIconColor: StatefulValue<Brush>,
    override val prevPeriodIconColor: StatefulValue<Brush>,
    override val periodSelectorIconColor: StatefulValue<Brush>,
) : CalendarColors {

    class Builder : CalendarColorsBuilder {
        private var headerTextColor: StatefulValue<Brush>? = null
        private var weekDaysTextColor: StatefulValue<Brush>? = null
        private var nextPeriodIconColor: StatefulValue<Brush>? = null
        private var prevPeriodIconColor: StatefulValue<Brush>? = null
        private var periodSelectorIconColor: StatefulValue<Brush>? = null

        override fun headerTextColor(color: StatefulValue<Brush>): CalendarColorsBuilder =
            apply { this.headerTextColor = color }

        override fun weekDaysTextColor(color: StatefulValue<Brush>): CalendarColorsBuilder =
            apply { this.weekDaysTextColor = color }

        override fun nextPeriodIconColor(color: StatefulValue<Brush>): CalendarColorsBuilder =
            apply { this.nextPeriodIconColor = color }

        override fun prevPeriodIconColor(color: StatefulValue<Brush>): CalendarColorsBuilder =
            apply { this.prevPeriodIconColor = color }

        override fun periodSelectorIconColor(color: StatefulValue<Brush>): CalendarColorsBuilder =
            apply { this.periodSelectorIconColor = color }

        override fun build(): CalendarColors = DefaultCalendarColors(
            headerTextColor = headerTextColor ?: Color.Black.asStatefulBrush(),
            weekDaysTextColor = headerTextColor ?: Color.Black.asStatefulBrush(),
            nextPeriodIconColor = nextPeriodIconColor ?: Color.Black.asStatefulBrush(),
            prevPeriodIconColor = prevPeriodIconColor ?: Color.Black.asStatefulBrush(),
            periodSelectorIconColor = nextPeriodIconColor ?: Color.Black.asStatefulBrush(),
        )
    }
}

private data class DefaultCalendarStyle(
    override val gridStyle: CalendarGridStyle,
    override val headerTextStyle: StatefulValue<TextStyle>,
    override val periodSelectorIcon: ImageSource?,
    override val nextPeriodIcon: ImageSource?,
    override val prevPeriodIcon: ImageSource?,
    override val periodSelectorAlign: PeriodSelectorAlign,
    override val weekDaysTextStyle: StatefulValue<TextStyle>,
    override val dimensions: CalendarDimensions,
    override val colors: CalendarColors,
) : CalendarStyle {

    class Builder : CalendarStyleBuilder {
        private var gridStyle: CalendarGridStyle? = null
        private var headerTextStyle: StatefulValue<TextStyle>? = null
        private var weekDaysTextStyle: StatefulValue<TextStyle>? = null
        private var periodSelectorIconSource: ImageSource? = null
        private var nextPeriodIconSource: ImageSource? = null
        private var prevPeriodIconSource: ImageSource? = null
        private var periodSelectorAlign: PeriodSelectorAlign = PeriodSelectorAlign.Start

        private val dimensionsBuilder: CalendarDimensionsBuilder = CalendarDimensions.builder()
        private val colorsBuilder: CalendarColorsBuilder = CalendarColors.builder()

        override fun gridStyle(gridStyle: CalendarGridStyle) = apply {
            this.gridStyle = gridStyle
        }

        override fun headerTextStyle(textStyle: StatefulValue<TextStyle>) = apply {
            this.headerTextStyle = textStyle
        }

        override fun periodSelectorIcon(imageSource: ImageSource) = apply {
            this.periodSelectorIconSource = imageSource
        }

        override fun nextPeriodIcon(imageSource: ImageSource) = apply {
            this.nextPeriodIconSource = imageSource
        }

        override fun prevPeriodIcon(imageSource: ImageSource) = apply {
            this.prevPeriodIconSource = imageSource
        }

        override fun periodSelectorAlign(align: PeriodSelectorAlign) = apply {
            this.periodSelectorAlign = align
        }

        override fun weekDaysTextStyle(textStyle: StatefulValue<TextStyle>) = apply {
            this.weekDaysTextStyle = textStyle
        }

        @Composable
        override fun dimensions(builder: @Composable CalendarDimensionsBuilder.() -> Unit):
            CalendarStyleBuilder = apply { this.dimensionsBuilder.builder() }

        @Composable
        override fun colors(builder: @Composable CalendarColorsBuilder.() -> Unit):
            CalendarStyleBuilder = apply { this.colorsBuilder.builder() }

        override fun style(): CalendarStyle = DefaultCalendarStyle(
            gridStyle = gridStyle ?: CalendarGridStyle.builder().style(),
            headerTextStyle = headerTextStyle ?: TextStyle.Default.asStatefulValue(),
            weekDaysTextStyle = weekDaysTextStyle ?: TextStyle.Default.asStatefulValue(),
            dimensions = dimensionsBuilder.build(),
            periodSelectorIcon = periodSelectorIconSource,
            nextPeriodIcon = nextPeriodIconSource,
            prevPeriodIcon = prevPeriodIconSource,
            periodSelectorAlign = periodSelectorAlign,
            colors = colorsBuilder.build(),
        )
    }
}

private data class DefaultCalendarDimensions(
    override val headerBottomGap: StatefulValue<Dp>,
    override val weekDaysBottomGap: StatefulValue<Dp>,
    override val weekDaysHeight: StatefulValue<Dp>,
) : CalendarDimensions {

    class Builder : CalendarDimensionsBuilder {
        private var headerBottomGap: StatefulValue<Dp>? = null
        private var weekDaysBottomGap: StatefulValue<Dp>? = null
        private var weekDaysHeight: StatefulValue<Dp>? = null

        override fun headerBottomGap(gap: StatefulValue<Dp>): CalendarDimensionsBuilder =
            apply { this.headerBottomGap = gap }

        override fun weekDaysBottomGap(gap: StatefulValue<Dp>): CalendarDimensionsBuilder =
            apply { this.weekDaysBottomGap = gap }

        override fun weekDaysHeight(height: StatefulValue<Dp>): CalendarDimensionsBuilder =
            apply { this.weekDaysHeight = height }

        override fun build(): CalendarDimensions = DefaultCalendarDimensions(
            headerBottomGap = headerBottomGap ?: 8.dp.asStatefulValue(),
            weekDaysBottomGap = weekDaysBottomGap ?: 0.dp.asStatefulValue(),
            weekDaysHeight = weekDaysHeight ?: 40.dp.asStatefulValue(),
        )
    }
}
