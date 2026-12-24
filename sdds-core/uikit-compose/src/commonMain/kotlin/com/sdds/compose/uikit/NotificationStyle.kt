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
 * CompositionLocal c [NotificationStyle] для компонента [Notification]
 */
val LocalNotificationStyle = compositionLocalOf { NotificationStyle.builder().style() }

/**
 * Стиль компонента Notification
 */
@Immutable
interface NotificationStyle : Style {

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
     * Тень компонента
     */
    val shadow: ShadowAppearance

    /**
     * Размеры и отступы компонента
     */
    val dimensions: NotificationDimensions

    /**
     * Цвета компонента
     */
    val colors: NotificationColors

    /**
     * Выравнивание иконки закрытия
     */
    val closeAlignment: NotificationCloseAlignment

    /**
     * Стиль контента [NotificationContentStyle]
     */
    val notificationContentStyle: NotificationContentStyle

    companion object {
        /**
         * Возвращает экземпляр [NotificationStyleBuilder]
         */
        fun builder(receiver: Any? = null): NotificationStyleBuilder = DefaultNotificationStyle.Builder()
    }
}

/**
 * Билдер стиля [NotificationStyle]
 */
@ApiInfo
interface NotificationStyleBuilder : StyleBuilder<NotificationStyle> {

    /**
     * Устанавливает форму [shape] компонента
     */
    fun shape(shape: CornerBasedShape): NotificationStyleBuilder =
        shape(shape.asStatefulValue())

    /**
     * Устанавливает форму [shape] компонента
     */
    fun shape(shape: StatefulValue<CornerBasedShape>): NotificationStyleBuilder

    /**
     * Устанавливает тень [shadow] компонента
     */
    fun shadow(shadow: ShadowAppearance): NotificationStyleBuilder

    /**
     * Устанавливает стиль контента [notificationContentStyle]
     */
    fun notificationContentStyle(notificationContentStyle: NotificationContentStyle): NotificationStyleBuilder

    /**
     * Устанавливает выравнивание [closeAlignment] иконки закрытия
     */
    fun closeAlignment(closeAlignment: NotificationCloseAlignment): NotificationStyleBuilder

    /**
     * Устанавливает цвета компонента при помощи [builder].
     */
    @Composable
    fun colors(builder: @Composable NotificationColorsBuilder.() -> Unit): NotificationStyleBuilder

    /**
     * Устанавливает размеры и отступы компонента при помощи [builder].
     */
    @Composable
    fun dimensions(builder: @Composable NotificationDimensionsBuilder.() -> Unit): NotificationStyleBuilder
}

private class DefaultNotificationStyle(
    override val shadow: ShadowAppearance,
    override val dimensions: NotificationDimensions,
    override val colors: NotificationColors,
    override val closeAlignment: NotificationCloseAlignment,
    override val notificationContentStyle: NotificationContentStyle,
    override val shapes: StatefulValue<CornerBasedShape>,
) : NotificationStyle {

    @Deprecated("Use shapes", replaceWith = ReplaceWith("shapes"))
    override val shape: CornerBasedShape = shapes.getDefaultValue()
    class Builder : NotificationStyleBuilder {
        private var shapes: StatefulValue<CornerBasedShape>? = null
        private var shadow: ShadowAppearance? = null
        private var closeAlignment: NotificationCloseAlignment? = null
        private val colorsBuilder = NotificationColors.builder()
        private val dimensionsBuilder = NotificationDimensions.builder()
        private var notificationContentStyle: NotificationContentStyle? = null

        override fun shape(shape: StatefulValue<CornerBasedShape>) = apply {
            this.shapes = shape
        }

        override fun shadow(shadow: ShadowAppearance) = apply {
            this.shadow = shadow
        }

        override fun notificationContentStyle(notificationContentStyle: NotificationContentStyle) = apply {
            this.notificationContentStyle = notificationContentStyle
        }

        override fun closeAlignment(closeAlignment: NotificationCloseAlignment) = apply {
            this.closeAlignment = closeAlignment
        }

        @Composable
        override fun colors(builder: @Composable (NotificationColorsBuilder.() -> Unit)) = apply {
            this.colorsBuilder.builder()
        }

        @Composable
        override fun dimensions(builder: @Composable (NotificationDimensionsBuilder.() -> Unit)) =
            apply {
                this.dimensionsBuilder.builder()
            }

        override fun style(): NotificationStyle {
            return DefaultNotificationStyle(
                shapes = shapes ?: RoundedCornerShape(15).asStatefulValue(),
                shadow = shadow ?: ShadowAppearance(),
                colors = colorsBuilder.build(),
                dimensions = dimensionsBuilder.build(),
                closeAlignment = NotificationCloseAlignment.TopEnd,
                notificationContentStyle = notificationContentStyle ?: NotificationContentStyle.builder().style(),
            )
        }
    }
}

/**
 * Цвета компонента Notification
 */
@Immutable
interface NotificationColors {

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
     * Кисти кнопки закрытия
     */
    val closeBrush: StatefulValue<Brush>

    companion object {

        /**
         * Создает экземпляр [NotificationColorsBuilder]
         */
        fun builder(): NotificationColorsBuilder = DefaultNotificationColors.Builder()
    }
}

/**
 * Builder для [NotificationColors]
 */
interface NotificationColorsBuilder {

    /**
     * Устанавливает фон [backgroundColor] компонента.
     */
    fun backgroundColor(backgroundColor: Color): NotificationColorsBuilder =
        backgroundColor(backgroundColor.asStatefulBrush())

    /**
     * Устанавливает фон [backgroundColor] компонента.
     */
    fun backgroundColor(backgroundColor: InteractiveColor): NotificationColorsBuilder =
        backgroundColor(backgroundColor.asStatefulBrush())

    /**
     * Устанавливает фон [backgroundColor] компонента.
     */
    fun backgroundColor(backgroundColor: Brush): NotificationColorsBuilder =
        backgroundColor(backgroundColor.asStatefulValue())

    /**
     * Устанавливает фон [backgroundColor] компонента.
     */
    fun backgroundColor(backgroundColor: StatefulValue<Brush>): NotificationColorsBuilder

    /**
     * Устанавливает цвет кнопки закрытия [closeColor].
     */
    fun closeColor(closeColor: Color): NotificationColorsBuilder =
        closeColor(closeColor.asStatefulBrush())

    /**
     * Устанавливает цвет кнопки закрытия [closeColor].
     */
    fun closeColor(closeColor: InteractiveColor): NotificationColorsBuilder =
        closeColor(closeColor.asStatefulBrush())

    /**
     * Устанавливает цвет кнопки закрытия [closeColor].
     */
    fun closeColor(closeColor: Brush): NotificationColorsBuilder =
        closeColor(closeColor.asStatefulValue())

    /**
     * Устанавливает цвет кнопки закрытия [closeColor].
     */
    fun closeColor(closeColor: StatefulValue<Brush>): NotificationColorsBuilder

    /**
     * Создает экземпляр [NotificationColors]
     */
    fun build(): NotificationColors
}

@Immutable
private data class DefaultNotificationColors(
    override val backgroundColor: StatefulValue<Brush>,
    override val closeBrush: StatefulValue<Brush>,
) : NotificationColors {

    @Deprecated("Use closeBrush", replaceWith = ReplaceWith("closeBrush"))
    override val closeColor: InteractiveColor = Color.Transparent.asInteractive()

    class Builder : NotificationColorsBuilder {
        private var backgroundColor: StatefulValue<Brush>? = null
        private var closeBrush: StatefulValue<Brush>? = null

        override fun backgroundColor(backgroundColor: StatefulValue<Brush>) = apply {
            this.backgroundColor = backgroundColor
        }

        override fun closeColor(closeColor: StatefulValue<Brush>) = apply {
            this.closeBrush = closeColor
        }

        override fun build(): NotificationColors {
            return DefaultNotificationColors(
                backgroundColor = backgroundColor ?: Color.White.asStatefulBrush(),
                closeBrush = closeBrush ?: Color.DarkGray.asStatefulBrush(),
            )
        }
    }
}

/**
 * Размеры и отступы компонента
 */
@Immutable
interface NotificationDimensions {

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

    companion object {
        /**
         * Создает экземпляр [NotificationDimensionsBuilder]
         */
        fun builder(): NotificationDimensionsBuilder = DefaultNotificationDimensions.Builder()
    }
}

/**
 * Builder для [NotificationDimensions]
 */
interface NotificationDimensionsBuilder {
    /**
     * Устанавливает размер иконки закрытия [closeSize]
     */
    fun closeSize(closeSize: Dp): NotificationDimensionsBuilder =
        closeSize(closeSize.asStatefulValue())

    /**
     * Устанавливает размер иконки закрытия [closeSize]
     */
    fun closeSize(closeSize: StatefulValue<Dp>): NotificationDimensionsBuilder

    /**
     * Устанавливает отступ в начале [paddingStart]
     */
    fun paddingStart(paddingStart: Dp): NotificationDimensionsBuilder =
        paddingStart(paddingStart.asStatefulValue())

    /**
     * Устанавливает отступ в начале [paddingStart]
     */
    fun paddingStart(paddingStart: StatefulValue<Dp>): NotificationDimensionsBuilder

    /**
     * Устанавливает отступ в конце [paddingEnd]
     */
    fun paddingEnd(paddingEnd: Dp): NotificationDimensionsBuilder =
        paddingEnd(paddingEnd.asStatefulValue())

    /**
     * Устанавливает отступ в конце [paddingEnd]
     */
    fun paddingEnd(paddingEnd: StatefulValue<Dp>): NotificationDimensionsBuilder

    /**
     * Устанавливает отступ сверху [paddingTop]
     */
    fun paddingTop(paddingTop: Dp): NotificationDimensionsBuilder =
        paddingTop(paddingTop.asStatefulValue())

    /**
     * Устанавливает отступ сверху [paddingTop]
     */
    fun paddingTop(paddingTop: StatefulValue<Dp>): NotificationDimensionsBuilder

    /**
     * Устанавливает отступ снизу [paddingBottom]
     */
    fun paddingBottom(paddingBottom: Dp): NotificationDimensionsBuilder =
        paddingBottom(paddingBottom.asStatefulValue())

    /**
     * Устанавливает отступ снизу [paddingBottom]
     */
    fun paddingBottom(paddingBottom: StatefulValue<Dp>): NotificationDimensionsBuilder

    /**
     * Создает экземпляр [NotificationDimensions]
     */
    fun build(): NotificationDimensions
}

private class DefaultNotificationDimensions(
    override val paddingStartValues: StatefulValue<Dp>,
    override val paddingEndValues: StatefulValue<Dp>,
    override val paddingTopValues: StatefulValue<Dp>,
    override val paddingBottomValues: StatefulValue<Dp>,
    override val closeSizeValues: StatefulValue<Dp>,
) : NotificationDimensions {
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

    class Builder : NotificationDimensionsBuilder {

        private var closeSize: StatefulValue<Dp>? = null
        private var paddingStart: StatefulValue<Dp>? = null
        private var paddingEnd: StatefulValue<Dp>? = null
        private var paddingTop: StatefulValue<Dp>? = null
        private var paddingBottom: StatefulValue<Dp>? = null

        override fun closeSize(closeSize: StatefulValue<Dp>) = apply {
            this.closeSize = closeSize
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

        override fun build(): NotificationDimensions {
            return DefaultNotificationDimensions(
                paddingStartValues = paddingStart ?: 32.dp.asStatefulValue(),
                paddingEndValues = paddingEnd ?: 32.dp.asStatefulValue(),
                paddingTopValues = paddingTop ?: 32.dp.asStatefulValue(),
                paddingBottomValues = paddingBottom ?: 32.dp.asStatefulValue(),
                closeSizeValues = closeSize ?: 24.dp.asStatefulValue(),
            )
        }
    }
}
