package com.sdds.compose.uikit

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sdds.api.info.compose.ApiInfo
import com.sdds.compose.uikit.graphics.brush.asStatefulBrush
import com.sdds.compose.uikit.interactions.InteractiveColor
import com.sdds.compose.uikit.interactions.StatefulValue
import com.sdds.compose.uikit.interactions.asInteractive
import com.sdds.compose.uikit.interactions.asStatefulBrush
import com.sdds.compose.uikit.interactions.asStatefulValue
import com.sdds.compose.uikit.shadow.ShadowAppearance
import com.sdds.compose.uikit.style.Style
import com.sdds.compose.uikit.style.StyleBuilder

/**
 * CompositionLocal c [ModalStyle] для компонента [Modal]
 */
val LocalModalStyle = compositionLocalOf { ModalStyle.builder().style() }

/**
 * Стиль компонента Modal
 */
@Immutable
interface ModalStyle : Style {

    /**
     * Форма компонента
     */
    @Deprecated("Use shapes", replaceWith = ReplaceWith("shapes"))
    val shape: CornerBasedShape

    /**
     * Формы компонента
     */
    val shapes: StatefulValue<CornerBasedShape>

    /**
     * Тень компонента
     */
    val shadow: ShadowAppearance

    /**
     * Размеры и отступы компонента
     */
    val dimensions: ModalDimensions

    /**
     * Цвета компонента
     */
    val colors: ModalColors

    /**
     * Стиль [Overlay]
     */
    val overlayStyle: OverlayStyle

    companion object {
        /**
         * Возвращает экземпляр [ModalStyleBuilder]
         */
        fun builder(receiver: Any? = null): ModalStyleBuilder = DefaultModalStyle.Builder()
    }
}

/**
 * Билдер стиля [ModalStyle]
 */
@ApiInfo
interface ModalStyleBuilder : StyleBuilder<ModalStyle> {

    /**
     * Устанавливает форму [shape] компонента
     */
    fun shape(shape: CornerBasedShape): ModalStyleBuilder =
        shape(shape.asStatefulValue())

    /**
     * Устанавливает формы [shape] компонента
     */
    fun shape(shape: StatefulValue<CornerBasedShape>): ModalStyleBuilder

    /**
     * Устанавливает тень [shadow] компонента
     */
    fun shadow(shadow: ShadowAppearance): ModalStyleBuilder

    /**
     * Устанавливает цвета компонента при помощи [builder].
     */
    @Composable
    fun colors(builder: @Composable ModalColorsBuilder.() -> Unit): ModalStyleBuilder

    /**
     * Устанавливает размеры и отступы компонента при помощи [builder].
     */
    @Composable
    fun dimensions(builder: @Composable ModalDimensionsBuilder.() -> Unit): ModalStyleBuilder

    /**
     * Устанавливает стиль [overlayStyle]
     */
    fun overlayStyle(overlayStyle: OverlayStyle): ModalStyleBuilder
}

private class DefaultModalStyle(
    override val shapes: StatefulValue<CornerBasedShape>,
    override val shadow: ShadowAppearance,
    override val dimensions: ModalDimensions,
    override val colors: ModalColors,
    override val overlayStyle: OverlayStyle,
) : ModalStyle {

    @Deprecated("Use shapes", replaceWith = ReplaceWith("shapes"))
    override val shape: CornerBasedShape = shapes.getDefaultValue()
    class Builder : ModalStyleBuilder {
        private var shapes: StatefulValue<CornerBasedShape>? = null
        private var shadow: ShadowAppearance? = null
        private val colorsBuilder = ModalColors.builder()
        private val dimensionsBuilder = ModalDimensions.builder()

        private var overlayStyle: OverlayStyle? = null

        override fun shape(shape: StatefulValue<CornerBasedShape>) = apply {
            this.shapes = shape
        }

        override fun shadow(shadow: ShadowAppearance) = apply {
            this.shadow = shadow
        }

        @Composable
        override fun colors(builder: @Composable (ModalColorsBuilder.() -> Unit)) = apply {
            this.colorsBuilder.builder()
        }

        @Composable
        override fun dimensions(builder: @Composable (ModalDimensionsBuilder.() -> Unit)) =
            apply {
                this.dimensionsBuilder.builder()
            }

        override fun overlayStyle(overlayStyle: OverlayStyle) = apply {
            this.overlayStyle = overlayStyle
        }

        override fun style(): ModalStyle {
            return DefaultModalStyle(
                shapes = shapes ?: RoundedCornerShape(15).asStatefulValue(),
                shadow = shadow ?: ShadowAppearance(),
                colors = colorsBuilder.build(),
                dimensions = dimensionsBuilder.build(),
                overlayStyle = overlayStyle ?: OverlayStyle
                    .builder()
                    .style(),
            )
        }
    }
}

/**
 * Цвета компонента Modal
 */
@Immutable
interface ModalColors {

    /**
     * Цвет фона
     */
    val backgroundColor: StatefulValue<Brush>

    /**
     * Цвет кнопки закрытия
     */
    @Deprecated("Use closeBrush", replaceWith = ReplaceWith("closeBrush"))
    val closeColor: InteractiveColor

    /**
     * Цвет кнопки закрытия
     */
    val closeBrush: StatefulValue<Brush>

    companion object {

        /**
         * Создает экземпляр [ModalColorsBuilder]
         */
        fun builder(): ModalColorsBuilder = DefaultModalColors.Builder()
    }
}

/**
 * Builder для [ModalColors]
 */
interface ModalColorsBuilder {
    /**
     * Устанавливает фон [backgroundColor] компонента.
     */
    fun backgroundColor(backgroundColor: Color): ModalColorsBuilder =
        backgroundColor(backgroundColor.asStatefulBrush())

    /**
     * Устанавливает фон [backgroundColor] компонента.
     */
    fun backgroundColor(backgroundColor: InteractiveColor): ModalColorsBuilder =
        backgroundColor(backgroundColor.asStatefulBrush())

    /**
     * Устанавливает фон [backgroundColor] компонента.
     */
    fun backgroundColor(backgroundColor: Brush): ModalColorsBuilder =
        backgroundColor(backgroundColor.asStatefulValue())

    /**
     * Устанавливает фон [backgroundColor] компонента.
     */
    fun backgroundColor(backgroundColor: StatefulValue<Brush>): ModalColorsBuilder

    /**
     * Устанавливает цвет кнопки закрытия [closeColor].
     */
    fun closeColor(closeColor: Color): ModalColorsBuilder =
        closeColor(closeColor.asStatefulBrush())

    /**
     * Устанавливает цвет кнопки закрытия [closeColor].
     */
    fun closeColor(closeColor: InteractiveColor): ModalColorsBuilder =
        closeColor(closeColor.asStatefulBrush())

    /**
     * Устанавливает цвет кнопки закрытия [closeColor].
     */
    fun closeColor(closeColor: Brush): ModalColorsBuilder =
        closeColor(closeColor.asStatefulValue())

    /**
     * Устанавливает цвет кнопки закрытия [closeColor].
     */
    fun closeColor(closeColor: StatefulValue<Brush>): ModalColorsBuilder

    /**
     * Создает экземпляр [ModalColors]
     */
    fun build(): ModalColors
}

@Immutable
private data class DefaultModalColors(
    override val backgroundColor: StatefulValue<Brush>,
    override val closeBrush: StatefulValue<Brush>,

) : ModalColors {

    @Deprecated("Use closeBrush", replaceWith = ReplaceWith("closeBrush"))
    override val closeColor: InteractiveColor = Color.Transparent.asInteractive()

    class Builder : ModalColorsBuilder {
        private var backgroundColor: StatefulValue<Brush>? = null
        private var closeColor: StatefulValue<Brush>? = null

        override fun backgroundColor(backgroundColor: StatefulValue<Brush>) = apply {
            this.backgroundColor = backgroundColor
        }

        override fun closeColor(closeColor: StatefulValue<Brush>) = apply {
            this.closeColor = closeColor
        }

        override fun build(): ModalColors {
            return DefaultModalColors(
                backgroundColor = backgroundColor ?: Color.White.asStatefulBrush(),
                closeBrush = closeColor ?: Color.DarkGray.asStatefulBrush(),
            )
        }
    }
}

/**
 * Размеры и отступы компонента
 */
@Immutable
interface ModalDimensions {

    /**
     * Размер иконки закрытия
     */
    @Deprecated("Use closeSizeValues", replaceWith = ReplaceWith("closeSizeValues"))
    val closeSize: Dp

    /**
     * Размер иконки закрытия
     */
    val closeSizeValues: StatefulValue<Dp>

    /**
     * Отступ в начале
     */
    @Deprecated("Use paddingStartValues", replaceWith = ReplaceWith("paddingStartValues"))
    val paddingStart: Dp

    /**
     * Отступ в начале
     */
    val paddingStartValues: StatefulValue<Dp>

    /**
     * Отступ в конце
     */
    @Deprecated("Use paddingEndValues", replaceWith = ReplaceWith("paddingEndValues"))
    val paddingEnd: Dp

    /**
     * Отступ в конце
     */
    val paddingEndValues: StatefulValue<Dp>

    /**
     * Отступ сверху
     */
    @Deprecated("Use paddingTopValues", replaceWith = ReplaceWith("paddingTopValues"))
    val paddingTop: Dp

    /**
     * Отступ сверху
     */
    val paddingTopValues: StatefulValue<Dp>

    /**
     * Отступ снизу
     */
    @Deprecated("Use paddingBottomValues", replaceWith = ReplaceWith("paddingBottomValues"))
    val paddingBottom: Dp

    /**
     * Отступ снизу
     */
    val paddingBottomValues: StatefulValue<Dp>

    /**
     * Радиус эффекта размытия для фона окна
     */
    @Deprecated("Use backgroundBlurRadiusValues", replaceWith = ReplaceWith("backgroundBlurRadiusValues"))
    val backgroundBlurRadius: Dp

    /**
     * Радиус эффекта размытия для фона окна
     */
    val backgroundBlurRadiusValues: StatefulValue<Dp>

    companion object {
        /**
         * Создает экземпляр [ModalDimensionsBuilder]
         */
        fun builder(): ModalDimensionsBuilder = DefaultModalDimensions.Builder()
    }
}

/**
 * Builder для [ModalDimensions]
 */
interface ModalDimensionsBuilder {
    /**
     * Устанавливает размер иконки закрытия [closeSize]
     */
    fun closeSize(closeSize: Dp): ModalDimensionsBuilder =
        closeSize(closeSize.asStatefulValue())

    /**
     * Устанавливает размер иконки закрытия [closeSize]
     */
    fun closeSize(closeSize: StatefulValue<Dp>): ModalDimensionsBuilder

    /**
     * Устанавливает отступ в начале [paddingStart]
     */
    fun paddingStart(paddingStart: Dp): ModalDimensionsBuilder =
        paddingStart(paddingStart.asStatefulValue())

    /**
     * Устанавливает отступ в начале [paddingStart]
     */
    fun paddingStart(paddingStart: StatefulValue<Dp>): ModalDimensionsBuilder

    /**
     * Устанавливает отступ в конце [paddingEnd]
     */
    fun paddingEnd(paddingEnd: Dp): ModalDimensionsBuilder =
        paddingEnd(paddingEnd.asStatefulValue())

    /**
     * Устанавливает отступ в конце [paddingEnd]
     */
    fun paddingEnd(paddingEnd: StatefulValue<Dp>): ModalDimensionsBuilder

    /**
     * Устанавливает отступ сверху [paddingTop]
     */
    fun paddingTop(paddingTop: Dp): ModalDimensionsBuilder =
        paddingTop(paddingTop.asStatefulValue())

    /**
     * Устанавливает отступ сверху [paddingTop]
     */
    fun paddingTop(paddingTop: StatefulValue<Dp>): ModalDimensionsBuilder

    /**
     * Устанавливает отступ снизу [paddingBottom]
     */
    fun paddingBottom(paddingBottom: Dp): ModalDimensionsBuilder =
        paddingBottom(paddingBottom.asStatefulValue())

    /**
     * Устанавливает отступ снизу [paddingBottom]
     */
    fun paddingBottom(paddingBottom: StatefulValue<Dp>): ModalDimensionsBuilder

    /**
     * Устанавливает радиус эффекта размытия для фона окна [radius]
     */
    fun backgroundBlurRadius(radius: Dp): ModalDimensionsBuilder =
        backgroundBlurRadius(radius.asStatefulValue())

    /**
     * Устанавливает радиус эффекта размытия для фона окна [radius]
     */
    fun backgroundBlurRadius(radius: StatefulValue<Dp>): ModalDimensionsBuilder

    /**
     * Создает экземпляр [ModalDimensions]
     */
    fun build(): ModalDimensions
}

private class DefaultModalDimensions(
    override val paddingStartValues: StatefulValue<Dp>,
    override val paddingEndValues: StatefulValue<Dp>,
    override val paddingTopValues: StatefulValue<Dp>,
    override val paddingBottomValues: StatefulValue<Dp>,
    override val closeSizeValues: StatefulValue<Dp>,
    override val backgroundBlurRadiusValues: StatefulValue<Dp>,

) : ModalDimensions {

    @Deprecated("Use paddingStartValues", replaceWith = ReplaceWith("paddingStartValues"))
    override val paddingStart: Dp = paddingStartValues.getDefaultValue()

    @Deprecated("Use paddingEndValues", replaceWith = ReplaceWith("paddingEndValues"))
    override val paddingEnd: Dp = paddingEndValues.getDefaultValue()

    @Deprecated("Use paddingTopValues", replaceWith = ReplaceWith("paddingTopValues"))
    override val paddingTop: Dp = paddingTopValues.getDefaultValue()

    @Deprecated("Use paddingBottomValues", replaceWith = ReplaceWith("paddingBottomValues"))
    override val paddingBottom: Dp = paddingBottomValues.getDefaultValue()

    @Deprecated("Use closeSizeValues", replaceWith = ReplaceWith("closeSizeValues"))
    override val closeSize: Dp = closeSizeValues.getDefaultValue()

    @Deprecated("Use backgroundBlurRadiusValues", replaceWith = ReplaceWith("backgroundBlurRadiusValues"))
    override val backgroundBlurRadius: Dp = backgroundBlurRadiusValues.getDefaultValue()
    class Builder : ModalDimensionsBuilder {

        private var closeSizeValues: StatefulValue<Dp>? = null
        private var paddingStartValues: StatefulValue<Dp>? = null
        private var paddingEndValues: StatefulValue<Dp>? = null
        private var paddingTopValues: StatefulValue<Dp>? = null
        private var paddingBottomValues: StatefulValue<Dp>? = null
        private var backgroundBlurRadiusValues: StatefulValue<Dp>? = null

        override fun closeSize(closeSize: StatefulValue<Dp>) = apply {
            this.closeSizeValues = closeSize
        }

        override fun paddingStart(paddingStart: StatefulValue<Dp>) = apply {
            this.paddingStartValues = paddingStart
        }

        override fun paddingEnd(paddingEnd: StatefulValue<Dp>) = apply {
            this.paddingEndValues = paddingEnd
        }

        override fun paddingTop(paddingTop: StatefulValue<Dp>) = apply {
            this.paddingTopValues = paddingTop
        }

        override fun paddingBottom(paddingBottom: StatefulValue<Dp>) = apply {
            this.paddingBottomValues = paddingBottom
        }

        override fun backgroundBlurRadius(radius: StatefulValue<Dp>): ModalDimensionsBuilder = apply {
            this.backgroundBlurRadiusValues = radius
        }

        override fun build(): ModalDimensions {
            return DefaultModalDimensions(
                paddingStartValues = paddingStartValues ?: 32.dp.asStatefulValue(),
                paddingEndValues = paddingEndValues ?: 32.dp.asStatefulValue(),
                paddingTopValues = paddingTopValues ?: 32.dp.asStatefulValue(),
                paddingBottomValues = paddingBottomValues ?: 32.dp.asStatefulValue(),
                closeSizeValues = closeSizeValues ?: 24.dp.asStatefulValue(),
                backgroundBlurRadiusValues = backgroundBlurRadiusValues ?: Dp.Unspecified.asStatefulValue(),
            )
        }
    }
}
