package com.sdds.compose.uikit

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sdds.api.info.compose.ApiInfo
import com.sdds.compose.uikit.graphics.brush.asStatefulBrush
import com.sdds.compose.uikit.interactions.InteractiveColor
import com.sdds.compose.uikit.interactions.StatefulValue
import com.sdds.compose.uikit.interactions.asInteractive
import com.sdds.compose.uikit.interactions.asStatefulBrush
import com.sdds.compose.uikit.interactions.asStatefulValue
import com.sdds.compose.uikit.style.Style
import com.sdds.compose.uikit.style.StyleBuilder

/**
 * CompositionLocal c [ToastStyle] для компонента [Toast]
 */
val LocalToastStyle = compositionLocalOf { ToastStyle.builder().style() }

/**
 * Стиль компонента Toast
 */
@Immutable
interface ToastStyle : Style {

    /**
     * Форма компонента
     */
    @Deprecated("Use shapes", replaceWith = ReplaceWith("shapes"))
    val shape: CornerBasedShape

    /**
     * Форма компонента
     */
    val shapes: StatefulValue<CornerBasedShape>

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
     * Размеры и отступы компонента
     */
    val dimensions: ToastDimensions

    /**
     * Цвета компонента
     */
    val colors: ToastColors

    companion object {
        /**
         * Возвращает экземпляр [ToastStyleBuilder]
         */
        fun builder(receiver: Any? = null): ToastStyleBuilder = DefaultToastStyle.Builder()
    }
}

/**
 * Билдер стиля [ToastStyle]
 */
@ApiInfo
interface ToastStyleBuilder : StyleBuilder<ToastStyle> {

    /**
     * Устанавливает форму [shape] компонента
     */
    fun shape(shape: CornerBasedShape): ToastStyleBuilder =
        shape(shape.asStatefulValue())

    /**
     * Устанавливает формы [shape] компонента
     */
    fun shape(shape: StatefulValue<CornerBasedShape>): ToastStyleBuilder

    /**
     * Устанавливает стиль текста
     */
    fun textStyle(textStyle: TextStyle): ToastStyleBuilder =
        textStyle(textStyle.asStatefulValue())

    /**
     * Устанавливает стили текста
     */
    fun textStyle(textStyle: StatefulValue<TextStyle>): ToastStyleBuilder

    /**
     * Устанавливает цвета компонента при помощи [builder].
     */
    @Composable
    fun colors(builder: @Composable ToastColorsBuilder.() -> Unit): ToastStyleBuilder

    /**
     * Устанавливает размеры и отступы компонента при помощи [builder].
     */
    @Composable
    fun dimensions(builder: @Composable ToastDimensionsBuilder.() -> Unit): ToastStyleBuilder
}

private class DefaultToastStyle(
    override val dimensions: ToastDimensions,
    override val colors: ToastColors,
    override val shapes: StatefulValue<CornerBasedShape>,
    override val textStyles: StatefulValue<TextStyle>,
) : ToastStyle {
    @Deprecated("Use shapes", replaceWith = ReplaceWith("shapes"))
    override val shape: CornerBasedShape = shapes.getDefaultValue()

    @Deprecated("Use textStyles", replaceWith = ReplaceWith("textStyles"))
    override val textStyle: TextStyle = textStyles.getDefaultValue()

    class Builder : ToastStyleBuilder {
        private var shapes: StatefulValue<CornerBasedShape>? = null
        private val colorsBuilder = ToastColors.builder()
        private val dimensionsBuilder = ToastDimensions.builder()
        private var textStyles: StatefulValue<TextStyle>? = null

        override fun shape(shape: StatefulValue<CornerBasedShape>) = apply {
            this.shapes = shape
        }

        override fun textStyle(textStyle: StatefulValue<TextStyle>) = apply {
            this.textStyles = textStyle
        }

        @Composable
        override fun colors(builder: @Composable (ToastColorsBuilder.() -> Unit)) = apply {
            this.colorsBuilder.builder()
        }

        @Composable
        override fun dimensions(builder: @Composable (ToastDimensionsBuilder.() -> Unit)) =
            apply {
                this.dimensionsBuilder.builder()
            }

        override fun style(): ToastStyle {
            return DefaultToastStyle(
                shapes = shapes ?: RoundedCornerShape(15).asStatefulValue(),
                textStyles = textStyles ?: TextStyle.Default.asStatefulValue(),
                colors = colorsBuilder.build(),
                dimensions = dimensionsBuilder.build(),
            )
        }
    }
}

/**
 * Цвета компонента Toast
 */
@Immutable
interface ToastColors {

    /**
     * Цвет фона
     */
    val backgroundColor: StatefulValue<Brush>

    /**
     * Цвет текста
     */
    @Deprecated("Use textBrush", replaceWith = ReplaceWith("textBrush"))
    val textColor: InteractiveColor

    /**
     * Кисти текста
     */
    val textBrush: StatefulValue<Brush>

    /**
     * Цвет контента в начале
     */
    @Deprecated("Use contentStartBrush", replaceWith = ReplaceWith("contentStartBrush"))
    val contentStartColor: InteractiveColor

    /**
     * Кисти контента в начале
     */
    val contentStartBrush: StatefulValue<Brush>

    /**
     * Цвет контента в конце
     */
    @Deprecated("Use contentEndBrush", replaceWith = ReplaceWith("contentEndBrush"))
    val contentEndColor: InteractiveColor

    /**
     * Кисти контента в конце
     */
    val contentEndBrush: StatefulValue<Brush>

    companion object {

        /**
         * Создает экземпляр [ToastColorsBuilder]
         */
        fun builder(): ToastColorsBuilder = DefaultToastColors.Builder()
    }
}

/**
 * Builder для [ToastColors]
 */
interface ToastColorsBuilder {

    /**
     * Устанавливает фон [backgroundColor] компонента.
     */
    fun backgroundColor(backgroundColor: Color): ToastColorsBuilder =
        backgroundColor(backgroundColor.asStatefulBrush())

    /**
     * Устанавливает фон [backgroundColor] компонента.
     */
    fun backgroundColor(backgroundColor: InteractiveColor): ToastColorsBuilder =
        backgroundColor(backgroundColor.asStatefulBrush())

    /**
     * Устанавливает фон [backgroundColor] компонента.
     */
    fun backgroundColor(backgroundColor: Brush): ToastColorsBuilder =
        backgroundColor(backgroundColor.asStatefulValue())

    /**
     * Устанавливает фон [backgroundColor] компонента.
     */
    fun backgroundColor(backgroundColor: StatefulValue<Brush>): ToastColorsBuilder

    /**
     * Устанавливает цвет текста [textColor].
     */
    fun textColor(textColor: Color): ToastColorsBuilder =
        textColor(textColor.asStatefulBrush())

    /**
     * Устанавливает цвет текста [textColor].
     */
    fun textColor(textColor: InteractiveColor): ToastColorsBuilder =
        textColor(textColor.asStatefulBrush())

    /**
     * Устанавливает кисть текста [textColor].
     */
    fun textColor(textColor: Brush): ToastColorsBuilder =
        textColor(textColor.asStatefulValue())

    /**
     * Устанавливает кисти текста [textColor].
     */
    fun textColor(textColor: StatefulValue<Brush>): ToastColorsBuilder

    /**
     * Устанавливает цвет контента в начале [contentStartColor].
     */
    fun contentStartColor(contentStartColor: Color): ToastColorsBuilder =
        contentStartColor(contentStartColor.asStatefulBrush())

    /**
     * Устанавливает цвет контента в начале [contentStartColor].
     */
    fun contentStartColor(contentStartColor: InteractiveColor): ToastColorsBuilder =
        contentStartColor(contentStartColor.asStatefulBrush())

    /**
     * Устанавливает кисть контента в начале [contentStartColor].
     */
    fun contentStartColor(contentStartColor: Brush): ToastColorsBuilder =
        contentStartColor(contentStartColor.asStatefulValue())

    /**
     * Устанавливает кисти контента в начале [contentStartColor].
     */
    fun contentStartColor(contentStartColor: StatefulValue<Brush>): ToastColorsBuilder

    /**
     * Устанавливает цвет контента в конце [contentEndColor].
     */
    fun contentEndColor(contentEndColor: Color): ToastColorsBuilder =
        contentEndColor(contentEndColor.asStatefulBrush())

    /**
     * Устанавливает цвет контента в конце [contentEndColor].
     */
    fun contentEndColor(contentEndColor: InteractiveColor): ToastColorsBuilder =
        contentEndColor(contentEndColor.asStatefulBrush())

    /**
     * Устанавливает кисть контента в конце [contentEndColor].
     */
    fun contentEndColor(contentEndColor: Brush): ToastColorsBuilder =
        contentEndColor(contentEndColor.asStatefulValue())

    /**
     * Устанавливает кисти контента в конце [contentEndColor].
     */
    fun contentEndColor(contentEndColor: StatefulValue<Brush>): ToastColorsBuilder

    /**
     * Создает экземпляр [ToastColors]
     */
    fun build(): ToastColors
}

@Immutable
private data class DefaultToastColors(
    override val backgroundColor: StatefulValue<Brush>,
    override val textBrush: StatefulValue<Brush>,
    override val contentStartBrush: StatefulValue<Brush>,
    override val contentEndBrush: StatefulValue<Brush>,

) : ToastColors {
    @Deprecated("Use textBrush", replaceWith = ReplaceWith("textBrush"))
    override val textColor: InteractiveColor = Color.Transparent.asInteractive()

    @Deprecated("Use contentStartBrush", replaceWith = ReplaceWith("contentStartBrush"))
    override val contentStartColor: InteractiveColor = Color.Transparent.asInteractive()

    @Deprecated("Use contentEndBrush", replaceWith = ReplaceWith("contentEndBrush"))
    override val contentEndColor: InteractiveColor = Color.Transparent.asInteractive()
    class Builder : ToastColorsBuilder {
        private var backgroundColor: StatefulValue<Brush>? = null
        private var textBrush: StatefulValue<Brush>? = null
        private var contentStartBrush: StatefulValue<Brush>? = null
        private var contentEndBrush: StatefulValue<Brush>? = null

        override fun backgroundColor(backgroundColor: StatefulValue<Brush>) = apply {
            this.backgroundColor = backgroundColor
        }

        override fun textColor(textColor: StatefulValue<Brush>) = apply {
            this.textBrush = textColor
        }

        override fun contentStartColor(contentStartColor: StatefulValue<Brush>) = apply {
            this.contentStartBrush = contentStartColor
        }

        override fun contentEndColor(contentEndColor: StatefulValue<Brush>) = apply {
            this.contentEndBrush = contentEndColor
        }

        override fun build(): ToastColors {
            return DefaultToastColors(
                backgroundColor = backgroundColor ?: SolidColor(Color.LightGray).asStatefulValue(),
                textBrush = textBrush ?: Color.Black.asStatefulBrush(),
                contentStartBrush = contentStartBrush ?: Color.DarkGray.asStatefulBrush(),
                contentEndBrush = contentEndBrush ?: Color.DarkGray.asStatefulBrush(),
            )
        }
    }
}

/**
 * Размеры и отступы компонента
 */
@Immutable
interface ToastDimensions {

    /**
     * Размер контента в начале
     */
    @Deprecated("Use contentStartSizeValues", replaceWith = ReplaceWith("contentStartSizeValues"))
    val contentStartSize: Dp

    /**
     * Размеры контента в начале
     */
    val contentStartSizeValues: StatefulValue<Dp>

    /**
     *  Отступ контента в начале
     */
    @Deprecated("Use contentStartPaddingValues", replaceWith = ReplaceWith("contentStartPaddingValues"))
    val contentStartPadding: Dp

    /**
     *  Отступы контента в начале
     */
    val contentStartPaddingValues: StatefulValue<Dp>

    /**
     * Размер контента в конце
     */
    @Deprecated("Use contentEndSizeValues", replaceWith = ReplaceWith("contentEndSizeValues"))
    val contentEndSize: Dp

    /**
     * Размеры контента в конце
     */
    val contentEndSizeValues: StatefulValue<Dp>

    /**
     *  Отступ контента в конце
     */
    @Deprecated("Use contentEndPaddingValues", replaceWith = ReplaceWith("contentEndPaddingValues"))
    val contentEndPadding: Dp

    /**
     *  Отступы контента в конце
     */
    val contentEndPaddingValues: StatefulValue<Dp>

    /**
     * Отступ в начале
     */
    @Deprecated("Use paddingStartValues", replaceWith = ReplaceWith("paddingStartValues"))
    val paddingStart: Dp

    /**
     * Отступы в начале
     */
    val paddingStartValues: StatefulValue<Dp>

    /**
     * Отступ в конце
     */
    @Deprecated("Use paddingEndValues", replaceWith = ReplaceWith("paddingEndValues"))
    val paddingEnd: Dp

    /**
     * Отступы в конце
     */
    val paddingEndValues: StatefulValue<Dp>

    /**
     * Отступ сверху
     */
    @Deprecated("Use paddingTopValues", replaceWith = ReplaceWith("paddingTopValues"))
    val paddingTop: Dp

    /**
     * Отступы сверху
     */
    val paddingTopValues: StatefulValue<Dp>

    /**
     * Отступ снизу
     */
    @Deprecated("Use paddingBottomValues", replaceWith = ReplaceWith("paddingBottomValues"))
    val paddingBottom: Dp

    /**
     * Отступы снизу
     */
    val paddingBottomValues: StatefulValue<Dp>

    companion object {
        /**
         * Создает экземпляр [ToastDimensionsBuilder]
         */
        fun builder(): ToastDimensionsBuilder = DefaultToastDimensions.Builder()
    }
}

/**
 * Builder для [ToastDimensions]
 */
interface ToastDimensionsBuilder {
    /**
     * Устанавливает размер контента в начале [contentStartSize]
     */
    fun contentStartSize(contentStartSize: Dp): ToastDimensionsBuilder =
        contentStartSize(contentStartSize.asStatefulValue())

    /**
     * Устанавливает размеры контента в начале [contentStartSize]
     */
    fun contentStartSize(contentStartSize: StatefulValue<Dp>): ToastDimensionsBuilder

    /**
     * Устанавливает отступ контента в начале [contentStartPadding]
     */
    fun contentStartPadding(contentStartPadding: Dp): ToastDimensionsBuilder =
        contentStartPadding(contentStartPadding.asStatefulValue())

    /**
     * Устанавливает отступы контента в начале [contentStartPadding]
     */
    fun contentStartPadding(contentStartPadding: StatefulValue<Dp>): ToastDimensionsBuilder

    /**
     * Устанавливает размер контента в конце [contentEndSize]
     */
    fun contentEndSize(contentEndSize: Dp): ToastDimensionsBuilder =
        contentEndSize(contentEndSize.asStatefulValue())

    /**
     * Устанавливает размеры контента в конце [contentEndSize]
     */
    fun contentEndSize(contentEndSize: StatefulValue<Dp>): ToastDimensionsBuilder

    /**
     * Устанавливает отступ контента в конце [contentEndPadding]
     */
    fun contentEndPadding(contentEndPadding: Dp): ToastDimensionsBuilder =
        contentEndPadding(contentEndPadding.asStatefulValue())

    /**
     * Устанавливает отступы контента в конце [contentEndPadding]
     */
    fun contentEndPadding(contentEndPadding: StatefulValue<Dp>): ToastDimensionsBuilder

    /**
     * Устанавливает отступ в начале [paddingStart]
     */
    fun paddingStart(paddingStart: Dp): ToastDimensionsBuilder =
        paddingStart(paddingStart.asStatefulValue())

    /**
     * Устанавливает отступы в начале [paddingStart]
     */
    fun paddingStart(paddingStart: StatefulValue<Dp>): ToastDimensionsBuilder

    /**
     * Устанавливает отступ в конце [paddingEnd]
     */
    fun paddingEnd(paddingEnd: Dp): ToastDimensionsBuilder =
        paddingEnd(paddingEnd.asStatefulValue())

    /**
     * Устанавливает отступы в конце [paddingEnd]
     */
    fun paddingEnd(paddingEnd: StatefulValue<Dp>): ToastDimensionsBuilder

    /**
     * Устанавливает отступ сверху [paddingTop]
     */
    fun paddingTop(paddingTop: Dp): ToastDimensionsBuilder =
        paddingTop(paddingTop.asStatefulValue())

    /**
     * Устанавливает отступы сверху [paddingTop]
     */
    fun paddingTop(paddingTop: StatefulValue<Dp>): ToastDimensionsBuilder

    /**
     * Устанавливает отступ снизу [paddingBottom]
     */
    fun paddingBottom(paddingBottom: Dp): ToastDimensionsBuilder =
        paddingBottom(paddingBottom.asStatefulValue())

    /**
     * Устанавливает отступы снизу [paddingBottom]
     */
    fun paddingBottom(paddingBottom: StatefulValue<Dp>): ToastDimensionsBuilder

    /**
     * Создает экземпляр [ToastDimensions]
     */
    fun build(): ToastDimensions
}

private class DefaultToastDimensions(
    override val contentStartSizeValues: StatefulValue<Dp>,
    override val contentEndSizeValues: StatefulValue<Dp>,
    override val contentStartPaddingValues: StatefulValue<Dp>,
    override val contentEndPaddingValues: StatefulValue<Dp>,
    override val paddingStartValues: StatefulValue<Dp>,
    override val paddingEndValues: StatefulValue<Dp>,
    override val paddingTopValues: StatefulValue<Dp>,
    override val paddingBottomValues: StatefulValue<Dp>,
) : ToastDimensions {
    @Deprecated("Use contentStartSizeValues", replaceWith = ReplaceWith("contentStartSizeValues"))
    override val contentStartSize: Dp = contentStartSizeValues.getDefaultValue()

    @Deprecated("Use contentEndSizeValues", replaceWith = ReplaceWith("contentEndSizeValues"))
    override val contentEndSize: Dp = contentEndSizeValues.getDefaultValue()

    @Deprecated("Use contentStartPaddingValues", replaceWith = ReplaceWith("contentStartPaddingValues"))
    override val contentStartPadding: Dp = contentStartPaddingValues.getDefaultValue()

    @Deprecated("Use contentEndPaddingValues", replaceWith = ReplaceWith("contentEndPaddingValues"))
    override val contentEndPadding: Dp = contentEndPaddingValues.getDefaultValue()

    @Deprecated("Use paddingStartValues", replaceWith = ReplaceWith("paddingStartValues"))
    override val paddingStart: Dp = paddingStartValues.getDefaultValue()

    @Deprecated("Use paddingEndValues", replaceWith = ReplaceWith("paddingEndValues"))
    override val paddingEnd: Dp = paddingEndValues.getDefaultValue()

    @Deprecated("Use paddingTopValues", replaceWith = ReplaceWith("paddingTopValues"))
    override val paddingTop: Dp = paddingTopValues.getDefaultValue()

    @Deprecated("Use paddingBottomValues", replaceWith = ReplaceWith("paddingBottomValues"))
    override val paddingBottom: Dp = paddingBottomValues.getDefaultValue()

    class Builder : ToastDimensionsBuilder {

        private var contentStartSize: StatefulValue<Dp>? = null
        private var contentEndSize: StatefulValue<Dp>? = null
        private var contentStartPadding: StatefulValue<Dp>? = null
        private var contentEndPadding: StatefulValue<Dp>? = null
        private var paddingStart: StatefulValue<Dp>? = null
        private var paddingEnd: StatefulValue<Dp>? = null
        private var paddingTop: StatefulValue<Dp>? = null
        private var paddingBottom: StatefulValue<Dp>? = null

        override fun contentStartSize(contentStartSize: StatefulValue<Dp>) = apply {
            this.contentStartSize = contentStartSize
        }

        override fun contentStartPadding(contentStartPadding: StatefulValue<Dp>) = apply {
            this.contentStartPadding = contentStartPadding
        }

        override fun contentEndSize(contentEndSize: StatefulValue<Dp>) = apply {
            this.contentEndSize = contentEndSize
        }

        override fun contentEndPadding(contentEndPadding: StatefulValue<Dp>) = apply {
            this.contentEndPadding = contentEndPadding
        }

        override fun paddingStart(paddingStart: StatefulValue<Dp>) = apply {
            this.paddingStart = paddingStart
        }

        override fun paddingEnd(paddingEnd: StatefulValue<Dp>) = apply {
            this.paddingEnd = paddingEnd
        }

        override fun paddingTop(paddingTop: StatefulValue<Dp>) = apply {
            this.paddingTop = paddingTop
        }

        override fun paddingBottom(paddingBottom: StatefulValue<Dp>) = apply {
            this.paddingBottom = paddingBottom
        }

        override fun build(): ToastDimensions {
            return DefaultToastDimensions(
                contentStartSizeValues = contentStartSize ?: 16.dp.asStatefulValue(),
                contentEndSizeValues = contentEndSize ?: 16.dp.asStatefulValue(),
                contentStartPaddingValues = contentStartPadding ?: 4.dp.asStatefulValue(),
                contentEndPaddingValues = contentEndPadding ?: 4.dp.asStatefulValue(),
                paddingStartValues = paddingStart ?: 8.dp.asStatefulValue(),
                paddingEndValues = paddingEnd ?: 8.dp.asStatefulValue(),
                paddingTopValues = paddingTop ?: 10.dp.asStatefulValue(),
                paddingBottomValues = paddingBottom ?: 10.dp.asStatefulValue(),
            )
        }
    }
}
