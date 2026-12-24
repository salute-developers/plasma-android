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
import com.sdds.compose.uikit.annotations.DrawableRes
import com.sdds.compose.uikit.graphics.brush.asStatefulBrush
import com.sdds.compose.uikit.interactions.InteractiveColor
import com.sdds.compose.uikit.interactions.StatefulValue
import com.sdds.compose.uikit.interactions.asInteractive
import com.sdds.compose.uikit.interactions.asStatefulBrush
import com.sdds.compose.uikit.interactions.asStatefulValue
import com.sdds.compose.uikit.style.Style
import com.sdds.compose.uikit.style.StyleBuilder

/**
 * CompositionLocal c [NotificationContentStyle] для компонента [NotificationContent]
 */
val LocalNotificationContentStyle: ProvidableCompositionLocal<NotificationContentStyle> =
    compositionLocalOf(structuralEqualityPolicy()) { NotificationContentStyle.builder().style() }

/**
 * Стиль компонента [NotificationContent]
 */
@Immutable
interface NotificationContentStyle : Style {

    /**
     * Cтиль группы кнопок [ButtonGroup]
     */
    val buttonGroupStyle: ButtonGroupStyle

    /**
     * Режим размещения кнопок [NotificationContentButtonLayout]
     */
    val buttonLayout: NotificationContentButtonLayout

    /**
     * Ресурс иконки
     */
    @Deprecated("Use iconSource", replaceWith = ReplaceWith("iconSource"))
    @get:DrawableRes
    val icon: Int?
        get() = null

    /**
     * Источник изображения иконки
     */
    val iconSource: ImageSource?
        get() = null

    /**
     * Расположение иконки
     */
    val iconPlacement: NotificationContentIconPlacement

    /**
     * Стиль заголовка
     */
    @Deprecated("Use titleStyles", replaceWith = ReplaceWith("titleStyles"))
    val titleStyle: TextStyle

    /**
     * Стиль заголовка
     */
    val titleStyles: StatefulValue<TextStyle>

    /**
     * Стиль текста
     */
    @Deprecated("Use textStyles", replaceWith = ReplaceWith("textStyles"))
    val textStyle: TextStyle

    /**
     * Стиль текста
     */
    val textStyles: StatefulValue<TextStyle>

    /**
     * Цвета компонента
     */
    val colors: NotificationContentColors

    /**
     * Размеры и отступы компонента
     */
    val dimensions: NotificationContentDimensions

    companion object {
        /**
         * Возвращает экземпляр [NotificationContentStyleBuilder]
         */
        fun builder(receiver: Any? = null): NotificationContentStyleBuilder =
            DefaultNotificationContentStyle.Builder()
    }
}

/**
 * Билдер стиля компонента [NotificationContent]
 */
@ApiInfo
interface NotificationContentStyleBuilder : StyleBuilder<NotificationContentStyle> {

    /**
     * Устанавливает стиль группы кнопок [buttonGroupStyle]
     */
    fun buttonGroupStyle(buttonGroupStyle: ButtonGroupStyle): NotificationContentStyleBuilder

    /**
     * Устанавливает режим размещения кнопок [buttonLayout]
     */
    fun buttonLayout(buttonLayout: NotificationContentButtonLayout): NotificationContentStyleBuilder

    /**
     * Устанавливает расположение иконки [iconPlacement]
     */
    fun iconPlacement(iconPlacement: NotificationContentIconPlacement): NotificationContentStyleBuilder

    /**
     * Устанавливает источник изображения иконки [icon]
     */
    fun icon(icon: ImageSource): NotificationContentStyleBuilder

    /**
     * Устанавливает ресурс иконки [icon]
     */
    @Deprecated(
        "Use icon with ImageSource",
        replaceWith = ReplaceWith("icon(icon)"),
        level = DeprecationLevel.ERROR,
    )
    fun icon(@DrawableRes icon: Int): NotificationContentStyleBuilder = this

    /**
     * Устанавливает стиль заголовка [titleStyle]
     */
    fun titleStyle(titleStyle: TextStyle): NotificationContentStyleBuilder =
        titleStyle(titleStyle.asStatefulValue())

    /**
     * Устанавливает стиль заголовка [titleStyle]
     */
    fun titleStyle(titleStyle: StatefulValue<TextStyle>): NotificationContentStyleBuilder

    /**
     * Устанавливает стиль текста [textStyle]
     */
    fun textStyle(textStyle: TextStyle): NotificationContentStyleBuilder =
        textStyle(textStyle.asStatefulValue())

    /**
     * Устанавливает стиль текста [textStyle]
     */
    fun textStyle(textStyle: StatefulValue<TextStyle>): NotificationContentStyleBuilder

    /**
     * Устанавливает цвета с помощью [builder]
     */
    @Composable
    fun colors(builder: @Composable NotificationContentColorsBuilder.() -> Unit): NotificationContentStyleBuilder

    /**
     * Устанавливает размеры и отступы с помощью [builder]
     */
    @Composable
    fun dimensions(
        builder: @Composable NotificationContentDimensionsBuilder.() -> Unit,
    ): NotificationContentStyleBuilder
}

private data class DefaultNotificationContentStyle(
    override val colors: NotificationContentColors,
    override val dimensions: NotificationContentDimensions,
    override val buttonGroupStyle: ButtonGroupStyle,
    override val iconPlacement: NotificationContentIconPlacement,
    override val buttonLayout: NotificationContentButtonLayout,
    override val iconSource: ImageSource?,
    override val titleStyles: StatefulValue<TextStyle>,
    override val textStyles: StatefulValue<TextStyle>,
) : NotificationContentStyle {

    @Deprecated("Use iconSource", replaceWith = ReplaceWith("iconSource"))
    override val icon: Int? = null

    @Deprecated("Use titleStyles", replaceWith = ReplaceWith("titleStyles"))
    override val titleStyle: TextStyle = titleStyles.getDefaultValue()

    @Deprecated("Use textStyles", replaceWith = ReplaceWith("textStyles"))
    override val textStyle: TextStyle = textStyles.getDefaultValue()

    class Builder : NotificationContentStyleBuilder {
        private var buttonGroupStyle: ButtonGroupStyle? = null
        private var buttonLayout: NotificationContentButtonLayout? = null
        private var iconPlacement: NotificationContentIconPlacement? = null
        private var iconSource: ImageSource? = null
        private var titleStyle: StatefulValue<TextStyle>? = null
        private var textStyle: StatefulValue<TextStyle>? = null

        private val colorsBuilder: NotificationContentColorsBuilder =
            NotificationContentColors.builder()

        private val dimensionsBuilder: NotificationContentDimensionsBuilder =
            NotificationContentDimensions.builder()

        override fun buttonGroupStyle(buttonGroupStyle: ButtonGroupStyle) = apply {
            this.buttonGroupStyle = buttonGroupStyle
        }

        override fun buttonLayout(buttonLayout: NotificationContentButtonLayout) = apply {
            this.buttonLayout = buttonLayout
        }

        override fun iconPlacement(iconPlacement: NotificationContentIconPlacement) = apply {
            this.iconPlacement = iconPlacement
        }

        override fun icon(icon: ImageSource) = apply {
            this.iconSource = icon
        }

        override fun titleStyle(titleStyle: StatefulValue<TextStyle>): NotificationContentStyleBuilder = apply {
            this.titleStyle = titleStyle
        }

        override fun textStyle(textStyle: StatefulValue<TextStyle>): NotificationContentStyleBuilder = apply {
            this.textStyle = textStyle
        }

        @Composable
        override fun colors(builder: @Composable NotificationContentColorsBuilder.() -> Unit):
            NotificationContentStyleBuilder = apply { this.colorsBuilder.builder() }

        @Composable
        override fun dimensions(
            builder: @Composable NotificationContentDimensionsBuilder.() ->
            Unit,
        ): NotificationContentStyleBuilder = apply { this.dimensionsBuilder.builder() }

        override fun style(): NotificationContentStyle =
            DefaultNotificationContentStyle(
                titleStyles = titleStyle ?: TextStyle.Default.asStatefulValue(),
                textStyles = textStyle ?: TextStyle.Default.asStatefulValue(),
                colors = colorsBuilder.build(),
                dimensions = dimensionsBuilder.build(),
                buttonGroupStyle = buttonGroupStyle ?: ButtonGroupStyle.builder().style(),
                buttonLayout = buttonLayout ?: NotificationContentButtonLayout.Normal,
                iconPlacement = iconPlacement ?: NotificationContentIconPlacement.None,
                iconSource = iconSource,
            )
    }
}

/**
 * Цвета компонента [NotificationContent]
 */
@Immutable
interface NotificationContentColors {
    /**
     * Цвет заголовка
     */
    @Deprecated("Use titleBrush", replaceWith = ReplaceWith("titleBrush"))
    val titleColor: InteractiveColor

    /**
     * Цвет заголовка
     */
    val titleBrush: StatefulValue<Brush>

    /**
     * Цвет текста
     */
    @Deprecated("Use textBrush", replaceWith = ReplaceWith("textBrush"))
    val textColor: InteractiveColor

    /**
     * Цвет текста
     */
    val textBrush: StatefulValue<Brush>

    /**
     * Цвет иконки
     */
    @Deprecated("Use iconBrush", replaceWith = ReplaceWith("iconBrush"))
    val iconColor: InteractiveColor

    /**
     * Цвет иконки
     */
    val iconBrush: StatefulValue<Brush>

    companion object {
        /**
         * Возвращает экземпляр [NotificationContentColorsBuilder]
         */
        fun builder(): NotificationContentColorsBuilder =
            DefaultNotificationContentColors.Builder()
    }
}

/**
 * Билдер для [NotificationContentColors]
 */
interface NotificationContentColorsBuilder {
    /**
     * Устанавливает цвет заголовка [titleColor]
     */
    fun titleColor(titleColor: InteractiveColor): NotificationContentColorsBuilder =
        titleColor(titleColor.asStatefulBrush())

    /**
     * Устанавливает цвет заголовка [titleColor]
     */
    fun titleColor(titleColor: Color): NotificationContentColorsBuilder =
        titleColor(titleColor.asStatefulBrush())

    /**
     * Устанавливает цвет заголовка [titleColor]
     */
    fun titleColor(titleColor: Brush): NotificationContentColorsBuilder =
        titleColor(titleColor.asStatefulValue())

    /**
     * Устанавливает цвет заголовка [titleColor]
     */
    fun titleColor(titleColor: StatefulValue<Brush>): NotificationContentColorsBuilder

    /**
     * Устанавливает цвет текста [textColor]
     */
    fun textColor(textColor: InteractiveColor): NotificationContentColorsBuilder =
        textColor(textColor.asStatefulBrush())

    /**
     * Устанавливает цвет текста [textColor]
     */
    fun textColor(textColor: Color): NotificationContentColorsBuilder =
        textColor(textColor.asStatefulBrush())

    /**
     * Устанавливает цвет текста [textColor]
     */
    fun textColor(textColor: Brush): NotificationContentColorsBuilder =
        textColor(textColor.asStatefulValue())

    /**
     * Устанавливает цвет текста [textColor]
     */
    fun textColor(textColor: StatefulValue<Brush>): NotificationContentColorsBuilder

    /**
     * Устанавливает цвет иконки [iconColor]
     */
    fun iconColor(iconColor: InteractiveColor): NotificationContentColorsBuilder =
        iconColor(iconColor.asStatefulBrush())

    /**
     * Устанавливает цвет иконки [iconColor]
     */
    fun iconColor(iconColor: Color): NotificationContentColorsBuilder =
        iconColor(iconColor.asStatefulBrush())

    /**
     * Устанавливает цвет иконки [iconColor]
     */
    fun iconColor(iconColor: Brush): NotificationContentColorsBuilder =
        iconColor(iconColor.asStatefulValue())

    /**
     * Устанавливает цвет иконки [iconColor]
     */
    fun iconColor(iconColor: StatefulValue<Brush>): NotificationContentColorsBuilder

    /**
     * Вернёт [NotificationContentColors]
     */
    fun build(): NotificationContentColors
}

private data class DefaultNotificationContentColors(
    override val titleBrush: StatefulValue<Brush>,
    override val textBrush: StatefulValue<Brush>,
    override val iconBrush: StatefulValue<Brush>,
) : NotificationContentColors {
    @Deprecated("Use titleBrush", replaceWith = ReplaceWith("titleBrush"))
    override val titleColor: InteractiveColor = Color.Transparent.asInteractive()

    @Deprecated("Use textBrush", replaceWith = ReplaceWith("textBrush"))
    override val textColor: InteractiveColor = Color.Transparent.asInteractive()

    @Deprecated("Use iconBrush", replaceWith = ReplaceWith("iconBrush"))
    override val iconColor: InteractiveColor = Color.Transparent.asInteractive()
    class Builder : NotificationContentColorsBuilder {
        private var titleColor: StatefulValue<Brush>? = null
        private var textColor: StatefulValue<Brush>? = null
        private var iconColor: StatefulValue<Brush>? = null

        override fun titleColor(titleColor: StatefulValue<Brush>): NotificationContentColorsBuilder =
            apply { this.titleColor = titleColor }

        override fun textColor(textColor: StatefulValue<Brush>): NotificationContentColorsBuilder =
            apply { this.textColor = textColor }

        override fun iconColor(iconColor: StatefulValue<Brush>): NotificationContentColorsBuilder =
            apply { this.iconColor = iconColor }

        override fun build(): NotificationContentColors =
            DefaultNotificationContentColors(
                titleBrush = titleColor ?: Color.Black.asStatefulBrush(),
                textBrush = textColor ?: Color.Black.asStatefulBrush(),
                iconBrush = iconColor ?: Color.Black.asStatefulBrush(),
            )
    }
}

/**
 * Размеры и отступы компонента
 */
@Immutable
interface NotificationContentDimensions {
    /**
     * Размер иконки
     */
    @Deprecated("Use iconSizeValues", replaceWith = ReplaceWith("iconSizeValues"))
    val iconSize: Dp

    /**
     * Размер иконки
     */
    val iconSizeValues: StatefulValue<Dp>

    /**
     * Отступ иконки
     */
    @Deprecated("Use iconMarginValues", replaceWith = ReplaceWith("iconMarginValues"))
    val iconMargin: Dp

    /**
     * Отступ иконки
     */
    val iconMarginValues: StatefulValue<Dp>

    /**
     * Отступ текста
     */
    @Deprecated("Use textPaddingValues", replaceWith = ReplaceWith("textPaddingValues"))
    val textPadding: Dp

    /**
     * Отступ текста
     */
    val textPaddingValues: StatefulValue<Dp>

    /**
     * Отступ контента в начале
     */
    @Deprecated("Use contentStartPaddingValues", replaceWith = ReplaceWith("contentStartPaddingValues"))
    val contentStartPadding: Dp

    /**
     * Отступ контента в начале
     */
    val contentStartPaddingValues: StatefulValue<Dp>

    /**
     * Отступ контента в конце
     */
    @Deprecated("Use contentEndPaddingValues", replaceWith = ReplaceWith("contentEndPaddingValues"))
    val contentEndPadding: Dp

    /**
     * Отступ контента в конце
     */
    val contentEndPaddingValues: StatefulValue<Dp>

    /**
     * Отступ контента сверху
     */
    @Deprecated("Use contentTopPaddingValues", replaceWith = ReplaceWith("contentTopPaddingValues"))
    val contentTopPadding: Dp

    /**
     * Отступ контента сверху
     */
    val contentTopPaddingValues: StatefulValue<Dp>

    /**
     * Отступ контента снизу
     */
    @Deprecated("Use contentBottomPaddingValues", replaceWith = ReplaceWith("contentBottomPaddingValues"))
    val contentBottomPadding: Dp

    /**
     * Отступ контента снизу
     */
    val contentBottomPaddingValues: StatefulValue<Dp>

    /**
     * Отступ текстового контейнера в начале
     */
    @Deprecated("Use textBoxStartPaddingValues", replaceWith = ReplaceWith("textBoxStartPaddingValues"))
    val textBoxStartPadding: Dp

    /**
     * Отступ текстового контейнера в начале
     */
    val textBoxStartPaddingValues: StatefulValue<Dp>

    /**
     * Отступ текстового контейнера в конце
     */
    @Deprecated("Use textBoxEndPaddingValues", replaceWith = ReplaceWith("textBoxEndPaddingValues"))
    val textBoxEndPadding: Dp

    /**
     * Отступ текстового контейнера в конце
     */
    val textBoxEndPaddingValues: StatefulValue<Dp>

    /**
     * Отступ текстового контейнера сверху
     */
    @Deprecated("Use textBoxTopPaddingValues", replaceWith = ReplaceWith("textBoxTopPaddingValues"))
    val textBoxTopPadding: Dp

    /**
     * Отступ текстового контейнера сверху
     */
    val textBoxTopPaddingValues: StatefulValue<Dp>

    /**
     * Отступ текстового контейнера снизу
     */
    @Deprecated("Use textBoxBottomPaddingValues", replaceWith = ReplaceWith("textBoxBottomPaddingValues"))
    val textBoxBottomPadding: Dp

    /**
     * Отступ текстового контейнера снизу
     */
    val textBoxBottomPaddingValues: StatefulValue<Dp>

    /**
     * Отступ группы кнопок в начале
     */
    @Deprecated("Use buttonGroupStartPaddingValues", replaceWith = ReplaceWith("buttonGroupStartPaddingValues"))
    val buttonGroupStartPadding: Dp

    /**
     * Отступ группы кнопок в начале
     */
    val buttonGroupStartPaddingValues: StatefulValue<Dp>

    /**
     * Отступ группы кнопок в конце
     */
    @Deprecated("Use buttonGroupEndPaddingValues", replaceWith = ReplaceWith("buttonGroupEndPaddingValues"))
    val buttonGroupEndPadding: Dp

    /**
     * Отступ группы кнопок в конце
     */
    val buttonGroupEndPaddingValues: StatefulValue<Dp>

    /**
     * Отступ группы кнопок сверху
     */
    @Deprecated("Use buttonGroupTopPaddingValues", replaceWith = ReplaceWith("buttonGroupTopPaddingValues"))
    val buttonGroupTopPadding: Dp

    /**
     * Отступ группы кнопок сверху
     */
    val buttonGroupTopPaddingValues: StatefulValue<Dp>

    /**
     * Отступ группы кнопок снизу
     */
    @Deprecated("Use buttonGroupBottomPaddingValues", replaceWith = ReplaceWith("buttonGroupBottomPaddingValues"))
    val buttonGroupBottomPadding: Dp

    /**
     * Отступ группы кнопок снизу
     */
    val buttonGroupBottomPaddingValues: StatefulValue<Dp>

    companion object {
        /**
         * Возвращает экземпляр [NotificationContentDimensionsBuilder]
         */
        fun builder(): NotificationContentDimensionsBuilder =
            DefaultNotificationContentDimensions.Builder()
    }
}

/**
 * Билдер для [NotificationContentDimensions]
 */
interface NotificationContentDimensionsBuilder {
    /**
     * Устанавливает размер иконки [iconSize]
     */
    fun iconSize(iconSize: Dp): NotificationContentDimensionsBuilder =
        iconSize(iconSize.asStatefulValue())

    /**
     * Устанавливает размер иконки [iconSize]
     */
    fun iconSize(iconSize: StatefulValue<Dp>): NotificationContentDimensionsBuilder

    /**
     * Устанавливает отступ иконки [iconMargin]
     */
    fun iconMargin(iconMargin: Dp): NotificationContentDimensionsBuilder =
        iconMargin(iconMargin.asStatefulValue())

    /**
     * Устанавливает отступ иконки [iconMargin]
     */
    fun iconMargin(iconMargin: StatefulValue<Dp>): NotificationContentDimensionsBuilder

    /**
     * Устанавливает отступ текста [textPadding]
     */
    fun textPadding(textPadding: Dp): NotificationContentDimensionsBuilder =
        textPadding(textPadding.asStatefulValue())

    /**
     * Устанавливает отступ текста [textPadding]
     */
    fun textPadding(textPadding: StatefulValue<Dp>): NotificationContentDimensionsBuilder

    /**
     * Устанавливает отступ контента в начале [contentStartPadding]
     */
    fun contentStartPadding(contentStartPadding: Dp): NotificationContentDimensionsBuilder =
        contentStartPadding(contentStartPadding.asStatefulValue())

    /**
     * Устанавливает отступ контента в начале [contentStartPadding]
     */
    fun contentStartPadding(contentStartPadding: StatefulValue<Dp>): NotificationContentDimensionsBuilder

    /**
     * Устанавливает отступ контента в конце [contentEndPadding]
     */
    fun contentEndPadding(contentEndPadding: Dp): NotificationContentDimensionsBuilder =
        contentEndPadding(contentEndPadding.asStatefulValue())

    /**
     * Устанавливает отступ контента в конце [contentEndPadding]
     */
    fun contentEndPadding(contentEndPadding: StatefulValue<Dp>): NotificationContentDimensionsBuilder

    /**
     * Устанавливает отступ контента сверху [contentTopPadding]
     */
    fun contentTopPadding(contentTopPadding: Dp): NotificationContentDimensionsBuilder =
        contentTopPadding(contentTopPadding.asStatefulValue())

    /**
     * Устанавливает отступ контента сверху [contentTopPadding]
     */
    fun contentTopPadding(contentTopPadding: StatefulValue<Dp>): NotificationContentDimensionsBuilder

    /**
     * Устанавливает отступ контента снизу [contentBottomPadding]
     */
    fun contentBottomPadding(contentBottomPadding: Dp): NotificationContentDimensionsBuilder =
        contentBottomPadding(contentBottomPadding.asStatefulValue())

    /**
     * Устанавливает отступ контента снизу [contentBottomPadding]
     */
    fun contentBottomPadding(contentBottomPadding: StatefulValue<Dp>): NotificationContentDimensionsBuilder

    /**
     * Устанавливает отступ текстового контейнера в начале [textBoxStartPadding]
     */
    fun textBoxStartPadding(textBoxStartPadding: Dp): NotificationContentDimensionsBuilder =
        textBoxStartPadding(textBoxStartPadding.asStatefulValue())

    /**
     * Устанавливает отступ текстового контейнера в начале [textBoxStartPadding]
     */
    fun textBoxStartPadding(textBoxStartPadding: StatefulValue<Dp>): NotificationContentDimensionsBuilder

    /**
     * Устанавливает отступ текстового контейнера в конце [textBoxEndPadding]
     */
    fun textBoxEndPadding(textBoxEndPadding: Dp): NotificationContentDimensionsBuilder =
        textBoxEndPadding(textBoxEndPadding.asStatefulValue())

    /**
     * Устанавливает отступ текстового контейнера в конце [textBoxEndPadding]
     */
    fun textBoxEndPadding(textBoxEndPadding: StatefulValue<Dp>): NotificationContentDimensionsBuilder

    /**
     * Устанавливает отступ текстового контейнера сверху [textBoxTopPadding]
     */
    fun textBoxTopPadding(textBoxTopPadding: Dp): NotificationContentDimensionsBuilder =
        textBoxTopPadding(textBoxTopPadding.asStatefulValue())

    /**
     * Устанавливает отступ текстового контейнера сверху [textBoxTopPadding]
     */
    fun textBoxTopPadding(textBoxTopPadding: StatefulValue<Dp>): NotificationContentDimensionsBuilder

    /**
     * Устанавливает отступ текстового контейнера снизу [textBoxBottomPadding]
     */
    fun textBoxBottomPadding(textBoxBottomPadding: Dp): NotificationContentDimensionsBuilder =
        textBoxBottomPadding(textBoxBottomPadding.asStatefulValue())

    /**
     * Устанавливает отступ текстового контейнера снизу [textBoxBottomPadding]
     */
    fun textBoxBottomPadding(textBoxBottomPadding: StatefulValue<Dp>): NotificationContentDimensionsBuilder

    /**
     * Устанавливает отступ группы кнопок в начале [buttonGroupStartPadding]
     */
    fun buttonGroupStartPadding(buttonGroupStartPadding: Dp): NotificationContentDimensionsBuilder =
        buttonGroupStartPadding(buttonGroupStartPadding.asStatefulValue())

    /**
     * Устанавливает отступ группы кнопок в начале [buttonGroupStartPadding]
     */
    fun buttonGroupStartPadding(buttonGroupStartPadding: StatefulValue<Dp>): NotificationContentDimensionsBuilder

    /**
     * Устанавливает отступ группы кнопок в конце [buttonGroupEndPadding]
     */
    fun buttonGroupEndPadding(buttonGroupEndPadding: Dp): NotificationContentDimensionsBuilder =
        buttonGroupEndPadding(buttonGroupEndPadding.asStatefulValue())

    /**
     * Устанавливает отступ группы кнопок в конце [buttonGroupEndPadding]
     */
    fun buttonGroupEndPadding(buttonGroupEndPadding: StatefulValue<Dp>): NotificationContentDimensionsBuilder

    /**
     * Устанавливает отступ группы кнопок сверху [buttonGroupTopPadding]
     */
    fun buttonGroupTopPadding(buttonGroupTopPadding: Dp): NotificationContentDimensionsBuilder =
        buttonGroupTopPadding(buttonGroupTopPadding.asStatefulValue())

    /**
     * Устанавливает отступ группы кнопок сверху [buttonGroupTopPadding]
     */
    fun buttonGroupTopPadding(buttonGroupTopPadding: StatefulValue<Dp>): NotificationContentDimensionsBuilder

    /**
     * Устанавливает отступ группы кнопок снизу [buttonGroupBottomPadding]
     */
    fun buttonGroupBottomPadding(buttonGroupBottomPadding: Dp): NotificationContentDimensionsBuilder =
        buttonGroupBottomPadding(buttonGroupBottomPadding.asStatefulValue())

    /**
     * Устанавливает отступ группы кнопок снизу [buttonGroupBottomPadding]
     */
    fun buttonGroupBottomPadding(buttonGroupBottomPadding: StatefulValue<Dp>): NotificationContentDimensionsBuilder

    /**
     * Вернёт [NotificationContentDimensions]
     */
    fun build(): NotificationContentDimensions
}

private data class DefaultNotificationContentDimensions(
    override val iconSizeValues: StatefulValue<Dp>,
    override val iconMarginValues: StatefulValue<Dp>,
    override val textPaddingValues: StatefulValue<Dp>,
    override val contentStartPaddingValues: StatefulValue<Dp>,
    override val contentEndPaddingValues: StatefulValue<Dp>,
    override val contentTopPaddingValues: StatefulValue<Dp>,
    override val contentBottomPaddingValues: StatefulValue<Dp>,
    override val textBoxStartPaddingValues: StatefulValue<Dp>,
    override val textBoxEndPaddingValues: StatefulValue<Dp>,
    override val textBoxTopPaddingValues: StatefulValue<Dp>,
    override val textBoxBottomPaddingValues: StatefulValue<Dp>,
    override val buttonGroupStartPaddingValues: StatefulValue<Dp>,
    override val buttonGroupEndPaddingValues: StatefulValue<Dp>,
    override val buttonGroupTopPaddingValues: StatefulValue<Dp>,
    override val buttonGroupBottomPaddingValues: StatefulValue<Dp>,

) : NotificationContentDimensions {
    @Deprecated("Use iconSizeValues", replaceWith = ReplaceWith("iconSizeValues"))
    override val iconSize: Dp = iconSizeValues.getDefaultValue()

    @Deprecated("Use iconMarginValues", replaceWith = ReplaceWith("iconMarginValues"))
    override val iconMargin: Dp = iconMarginValues.getDefaultValue()

    @Deprecated("Use textPaddingValues", replaceWith = ReplaceWith("textPaddingValues"))
    override val textPadding: Dp = textPaddingValues.getDefaultValue()

    @Deprecated("Use contentStartPaddingValues", replaceWith = ReplaceWith("contentStartPaddingValues"))
    override val contentStartPadding: Dp = contentStartPaddingValues.getDefaultValue()

    @Deprecated("Use contentEndPaddingValues", replaceWith = ReplaceWith("contentEndPaddingValues"))
    override val contentEndPadding: Dp = contentEndPaddingValues.getDefaultValue()

    @Deprecated("Use contentTopPaddingValues", replaceWith = ReplaceWith("contentTopPaddingValues"))
    override val contentTopPadding: Dp = contentTopPaddingValues.getDefaultValue()

    @Deprecated("Use contentBottomPaddingValues", replaceWith = ReplaceWith("contentBottomPaddingValues"))
    override val contentBottomPadding: Dp = contentBottomPaddingValues.getDefaultValue()

    @Deprecated("Use textBoxStartPaddingValues", replaceWith = ReplaceWith("textBoxStartPaddingValues"))
    override val textBoxStartPadding: Dp = textBoxStartPaddingValues.getDefaultValue()

    @Deprecated("Use textBoxEndPaddingValues", replaceWith = ReplaceWith("textBoxEndPaddingValues"))
    override val textBoxEndPadding: Dp = textBoxEndPaddingValues.getDefaultValue()

    @Deprecated("Use textBoxTopPaddingValues", replaceWith = ReplaceWith("textBoxTopPaddingValues"))
    override val textBoxTopPadding: Dp = textBoxTopPaddingValues.getDefaultValue()

    @Deprecated("Use textBoxBottomPaddingValues", replaceWith = ReplaceWith("textBoxBottomPaddingValues"))
    override val textBoxBottomPadding: Dp = textBoxBottomPaddingValues.getDefaultValue()

    @Deprecated("Use buttonGroupStartPaddingValues", replaceWith = ReplaceWith("buttonGroupStartPaddingValues"))
    override val buttonGroupStartPadding: Dp = buttonGroupStartPaddingValues.getDefaultValue()

    @Deprecated("Use buttonGroupEndPaddingValues", replaceWith = ReplaceWith("buttonGroupEndPaddingValues"))
    override val buttonGroupEndPadding: Dp = buttonGroupEndPaddingValues.getDefaultValue()

    @Deprecated("Use buttonGroupTopPaddingValues", replaceWith = ReplaceWith("buttonGroupTopPaddingValues"))
    override val buttonGroupTopPadding: Dp = buttonGroupTopPaddingValues.getDefaultValue()

    @Deprecated("Use buttonGroupBottomPaddingValues", replaceWith = ReplaceWith("buttonGroupBottomPaddingValues"))
    override val buttonGroupBottomPadding: Dp = buttonGroupBottomPaddingValues.getDefaultValue()
    class Builder : NotificationContentDimensionsBuilder {
        private var iconSize: StatefulValue<Dp>? = null
        private var iconMargin: StatefulValue<Dp>? = null
        private var textPadding: StatefulValue<Dp>? = null
        private var contentStartPadding: StatefulValue<Dp>? = null
        private var contentEndPadding: StatefulValue<Dp>? = null
        private var contentTopPadding: StatefulValue<Dp>? = null
        private var contentBottomPadding: StatefulValue<Dp>? = null
        private var textBoxStartPadding: StatefulValue<Dp>? = null
        private var textBoxEndPadding: StatefulValue<Dp>? = null
        private var textBoxTopPadding: StatefulValue<Dp>? = null
        private var textBoxBottomPadding: StatefulValue<Dp>? = null
        private var buttonGroupStartPadding: StatefulValue<Dp>? = null
        private var buttonGroupEndPadding: StatefulValue<Dp>? = null
        private var buttonGroupTopPadding: StatefulValue<Dp>? = null
        private var buttonGroupBottomPadding: StatefulValue<Dp>? = null

        override fun iconSize(iconSize: StatefulValue<Dp>): NotificationContentDimensionsBuilder = apply {
            this.iconSize = iconSize
        }

        override fun iconMargin(iconMargin: StatefulValue<Dp>) = apply {
            this.iconMargin = iconMargin
        }

        override fun textPadding(textPadding: StatefulValue<Dp>): NotificationContentDimensionsBuilder = apply {
            this.textPadding = textPadding
        }

        override fun contentStartPadding(contentStartPadding: StatefulValue<Dp>): NotificationContentDimensionsBuilder =
            apply { this.contentStartPadding = contentStartPadding }

        override fun contentEndPadding(contentEndPadding: StatefulValue<Dp>) =
            apply { this.contentEndPadding = contentEndPadding }

        override fun contentTopPadding(contentTopPadding: StatefulValue<Dp>) =
            apply { this.contentTopPadding = contentTopPadding }

        override fun contentBottomPadding(contentBottomPadding: StatefulValue<Dp>) =
            apply { this.contentBottomPadding = contentBottomPadding }

        override fun textBoxStartPadding(textBoxStartPadding: StatefulValue<Dp>) =
            apply { this.textBoxStartPadding = textBoxStartPadding }

        override fun textBoxEndPadding(textBoxEndPadding: StatefulValue<Dp>) =
            apply { this.textBoxEndPadding = textBoxEndPadding }

        override fun textBoxTopPadding(textBoxTopPadding: StatefulValue<Dp>) =
            apply { this.textBoxTopPadding = textBoxTopPadding }

        override fun textBoxBottomPadding(textBoxBottomPadding: StatefulValue<Dp>) =
            apply { this.textBoxBottomPadding = textBoxBottomPadding }

        override fun buttonGroupStartPadding(buttonGroupStartPadding: StatefulValue<Dp>) =
            apply { this.buttonGroupStartPadding = buttonGroupStartPadding }

        override fun buttonGroupEndPadding(buttonGroupEndPadding: StatefulValue<Dp>) =
            apply { this.buttonGroupEndPadding = buttonGroupEndPadding }

        override fun buttonGroupTopPadding(buttonGroupTopPadding: StatefulValue<Dp>) =
            apply { this.buttonGroupTopPadding = buttonGroupTopPadding }

        override fun buttonGroupBottomPadding(buttonGroupBottomPadding: StatefulValue<Dp>) =
            apply { this.buttonGroupBottomPadding = buttonGroupBottomPadding }

        @Suppress("CyclomaticComplexMethod")
        override fun build(): NotificationContentDimensions =
            DefaultNotificationContentDimensions(
                iconSizeValues = iconSize ?: 24.dp.asStatefulValue(),
                iconMarginValues = iconMargin ?: 0.dp.asStatefulValue(),
                textPaddingValues = textPadding ?: 0.dp.asStatefulValue(),
                contentStartPaddingValues = contentStartPadding ?: 0.dp.asStatefulValue(),
                contentEndPaddingValues = contentEndPadding ?: 0.dp.asStatefulValue(),
                contentTopPaddingValues = contentTopPadding ?: 0.dp.asStatefulValue(),
                contentBottomPaddingValues = contentBottomPadding ?: 0.dp.asStatefulValue(),
                textBoxStartPaddingValues = textBoxStartPadding ?: 0.dp.asStatefulValue(),
                textBoxEndPaddingValues = textBoxEndPadding ?: 0.dp.asStatefulValue(),
                textBoxTopPaddingValues = textBoxTopPadding ?: 0.dp.asStatefulValue(),
                textBoxBottomPaddingValues = textBoxBottomPadding ?: 0.dp.asStatefulValue(),
                buttonGroupStartPaddingValues = buttonGroupStartPadding ?: 0.dp.asStatefulValue(),
                buttonGroupEndPaddingValues = buttonGroupEndPadding ?: 0.dp.asStatefulValue(),
                buttonGroupTopPaddingValues = buttonGroupTopPadding ?: 0.dp.asStatefulValue(),
                buttonGroupBottomPaddingValues = buttonGroupBottomPadding ?: 0.dp.asStatefulValue(),
            )
    }
}
