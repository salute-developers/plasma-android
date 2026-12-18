package com.sdds.compose.uikit.motion.components.modal

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Brush
import com.sdds.compose.uikit.motion.MotionProperty
import com.sdds.compose.uikit.motion.MotionStyle
import com.sdds.compose.uikit.motion.MotionStyleBuilder
import com.sdds.compose.uikit.motion.components.overlay.OverlayMotionStyle
import com.sdds.compose.uikit.motion.noMotion

/**
 * CompositionLocal, предоставляющий текущий [ModalMotionStyle].
 * Используется для доступа к анимационным свойствам Modal внутри Compose-иерархии.
 */
val LocalModalMotionStyle = compositionLocalOf { ModalMotionStyle.builder().style() }

/**
 * Описывает анимационные (motion) свойства элемента Modal.
 * Содержит набор [MotionProperty], определяющих поведение цветов контейнера Modal
 * при различных состояниях (например, выбран, нажат и т.д.), а также motion-стиль
 * затемняющего оверлея.
 */
@Stable
interface ModalMotionStyle : MotionStyle {

    /**
     * Анимационное свойство цвета фона контейнера Modal.
     */
    val backgroundColor: MotionProperty<Brush>

    /**
     * Анимационный стиль затемняющего оверлея Modal.
     * Может быть `null`, если для оверлея должен быть использован `LocalOverlayMotionStyle`.
     */
    val overlayMotionStyle: OverlayMotionStyle?

    companion object {
        /**
         * Создает билдер для построения [ModalMotionStyle].
         */
        fun builder(): ModalMotionStyleBuilder = ModalMotionStyleImpl.Builder()
    }
}

/**
 * Билдер для поэтапной конфигурации [ModalMotionStyle].
 */
@Stable
interface ModalMotionStyleBuilder : MotionStyleBuilder<ModalMotionStyle> {

    /**
     * Устанавливает анимационное свойство цвета фона контейнера.
     */
    fun backgroundColor(color: MotionProperty<Brush>): ModalMotionStyleBuilder

    /**
     * Устанавливает анимационный стиль затемняющего оверлея.
     */
    fun overlayMotionStyle(style: OverlayMotionStyle): ModalMotionStyleBuilder

    override fun style(): ModalMotionStyle
}

@Immutable
private class ModalMotionStyleImpl(
    override val backgroundColor: MotionProperty<Brush>,
    override val overlayMotionStyle: OverlayMotionStyle?,
) : ModalMotionStyle {

    class Builder : ModalMotionStyleBuilder {
        private var backgroundColor: MotionProperty<Brush>? = null
        private var overlayMotionStyle: OverlayMotionStyle? = null

        override fun backgroundColor(color: MotionProperty<Brush>): ModalMotionStyleBuilder = apply {
            this.backgroundColor = color
        }

        override fun overlayMotionStyle(style: OverlayMotionStyle): ModalMotionStyleBuilder = apply {
            this.overlayMotionStyle = style
        }

        override fun style(): ModalMotionStyle {
            return ModalMotionStyleImpl(
                backgroundColor = backgroundColor ?: noMotion(),
                overlayMotionStyle = overlayMotionStyle,
            )
        }
    }
}
