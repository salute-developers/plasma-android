package com.sdds.compose.uikit.motion.components.notification

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Brush
import com.sdds.compose.uikit.motion.MotionProperty
import com.sdds.compose.uikit.motion.MotionStyle
import com.sdds.compose.uikit.motion.MotionStyleBuilder
import com.sdds.compose.uikit.motion.noMotion

/**
 * CompositionLocal, предоставляющий текущий [NotificationMotionStyle].
 * Используется для доступа к анимационным свойствам Notification внутри Compose-иерархии.
 */
val LocalNotificationMotionStyle = compositionLocalOf { NotificationMotionStyle.builder().style() }

/**
 * Описывает анимационные (motion) свойства для элемента Notification.
 * Содержит набор [MotionProperty], определяющих поведение цветов и вложенных компонентов
 * при различных состояниях (например, выбран, нажат и т.д.).
 */
@Stable
interface NotificationMotionStyle : MotionStyle {

    /**
     * Анимационное свойство цвета фона Notification.
     */
    val backgroundColor: MotionProperty<Brush>

    /**
     * Стиль движения вложенного NotificationContent.
     *
     * При `null` вложенный контент использует [LocalNotificationContentMotionStyle],
     * предоставленный выше по иерархии (например, темой), поэтому значение по умолчанию
     * обязано оставаться `null`: пустой собранный стиль затёр бы темовый.
     */
    val notificationContentMotionStyle: NotificationContentMotionStyle?

    companion object {
        /**
         * Создает билдер для построения [NotificationMotionStyle].
         */
        fun builder(): NotificationMotionStyleBuilder = NotificationMotionStyleImpl.Builder()
    }
}

/**
 * Билдер для поэтапной конфигурации [NotificationMotionStyle].
 */
@Stable
interface NotificationMotionStyleBuilder : MotionStyleBuilder<NotificationMotionStyle> {

    /**
     * Устанавливает анимационное свойство цвета фона.
     */
    fun backgroundColor(color: MotionProperty<Brush>): NotificationMotionStyleBuilder

    /**
     * Устанавливает стиль движения вложенного NotificationContent.
     */
    fun notificationContentMotionStyle(
        style: NotificationContentMotionStyle,
    ): NotificationMotionStyleBuilder
}

@Immutable
private class NotificationMotionStyleImpl(
    override val backgroundColor: MotionProperty<Brush>,
    override val notificationContentMotionStyle: NotificationContentMotionStyle?,
) : NotificationMotionStyle {

    class Builder : NotificationMotionStyleBuilder {
        private var backgroundColor: MotionProperty<Brush>? = null
        private var notificationContentMotionStyle: NotificationContentMotionStyle? = null

        override fun backgroundColor(color: MotionProperty<Brush>): NotificationMotionStyleBuilder = apply {
            this.backgroundColor = color
        }

        override fun notificationContentMotionStyle(
            style: NotificationContentMotionStyle,
        ): NotificationMotionStyleBuilder = apply {
            this.notificationContentMotionStyle = style
        }

        override fun style(): NotificationMotionStyle {
            return NotificationMotionStyleImpl(
                backgroundColor = backgroundColor ?: noMotion(),
                notificationContentMotionStyle = notificationContentMotionStyle,
            )
        }
    }
}
