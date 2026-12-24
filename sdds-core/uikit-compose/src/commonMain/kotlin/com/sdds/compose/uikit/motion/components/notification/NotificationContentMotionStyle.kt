package com.sdds.compose.uikit.motion.components.notification

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.TextStyle
import com.sdds.compose.uikit.motion.MotionProperty
import com.sdds.compose.uikit.motion.MotionStyle
import com.sdds.compose.uikit.motion.MotionStyleBuilder
import com.sdds.compose.uikit.motion.noMotion

/**
 * CompositionLocal, предоставляющий текущий [NotificationContentMotionStyle].
 * Используется для доступа к анимационным свойствам NotificationContent внутри Compose-иерархии.
 */
val LocalNotificationContentMotionStyle = compositionLocalOf { NotificationContentMotionStyle.builder().style() }

/**
 * Описывает анимационные (motion) свойства для элемента NotificationContent.
 * Содержит набор [MotionProperty], определяющих поведение цветов и вложенных компонентов
 * при различных состояниях (например, выбран, нажат и т.д.).
 */
@Stable
interface NotificationContentMotionStyle : MotionStyle {

    /**
     * Анимационное свойство цвета заголовка NotificationContent.
     */
    val titleColor: MotionProperty<Brush>

    /**
     * Анимационное свойство стиля заголовка NotificationContent.
     */
    val titleStyle: MotionProperty<TextStyle>

    /**
     * Анимационное свойство цвета основного текста NotificationContent.
     */
    val textColor: MotionProperty<Brush>

    /**
     * Анимационное свойство стиля основного текста NotificationContent.
     */
    val textStyle: MotionProperty<TextStyle>

    /**
     * Анимационное свойство иконки NotificationContent.
     */
    val iconColor: MotionProperty<Brush>

    companion object {
        /**
         * Создает билдер для построения [NotificationContentMotionStyle].
         */
        fun builder(): NotificationContentMotionStyleBuilder = NotificationContentMotionStyleImpl.Builder()
    }
}

/**
 * Билдер для поэтапной конфигурации [NotificationContentMotionStyle].
 */
@Stable
interface NotificationContentMotionStyleBuilder : MotionStyleBuilder<NotificationContentMotionStyle> {

    /**
     * Устанавливает анимационное свойство цвета title.
     */
    fun titleColor(color: MotionProperty<Brush>): NotificationContentMotionStyleBuilder

    /**
     * Устанавливает анимационное свойство стиля title.
     */
    fun titleStyle(style: MotionProperty<TextStyle>): NotificationContentMotionStyleBuilder

    /**
     * Устанавливает анимационное свойство цвета text.
     */
    fun textColor(color: MotionProperty<Brush>): NotificationContentMotionStyleBuilder

    /**
     * Устанавливает анимационное свойство стиля text.
     */
    fun textStyle(style: MotionProperty<TextStyle>): NotificationContentMotionStyleBuilder

    /**
     * Устанавливает анимационное свойство цвета иконки.
     */
    fun iconColor(color: MotionProperty<Brush>): NotificationContentMotionStyleBuilder
}

@Immutable
private class NotificationContentMotionStyleImpl(
    override val titleColor: MotionProperty<Brush>,
    override val titleStyle: MotionProperty<TextStyle>,
    override val textColor: MotionProperty<Brush>,
    override val textStyle: MotionProperty<TextStyle>,
    override val iconColor: MotionProperty<Brush>,
) : NotificationContentMotionStyle {

    class Builder : NotificationContentMotionStyleBuilder {
        private var textColor: MotionProperty<Brush>? = null
        private var titleColor: MotionProperty<Brush>? = null
        private var iconColor: MotionProperty<Brush>? = null
        private var textStyle: MotionProperty<TextStyle>? = null
        private var titleStyle: MotionProperty<TextStyle>? = null

        override fun titleColor(color: MotionProperty<Brush>): NotificationContentMotionStyleBuilder = apply {
            this.titleColor = color
        }

        override fun titleStyle(style: MotionProperty<TextStyle>): NotificationContentMotionStyleBuilder = apply {
            this.titleStyle = style
        }

        override fun textColor(color: MotionProperty<Brush>) = apply {
            this.textColor = color
        }

        override fun textStyle(style: MotionProperty<TextStyle>) = apply {
            this.textStyle = style
        }

        override fun iconColor(color: MotionProperty<Brush>): NotificationContentMotionStyleBuilder = apply {
            this.iconColor = color
        }

        override fun style(): NotificationContentMotionStyle {
            return NotificationContentMotionStyleImpl(
                textColor = textColor ?: noMotion(),
                textStyle = textStyle ?: noMotion(),
                titleColor = titleColor ?: noMotion(),
                titleStyle = titleStyle ?: noMotion(),
                iconColor = iconColor ?: noMotion(),
            )
        }
    }
}
