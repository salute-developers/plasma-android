package com.sdds.compose.uikit.motion.components.toast

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.TextStyle
import com.sdds.compose.uikit.motion.MotionProperty
import com.sdds.compose.uikit.motion.components.common.IconTextMotionStyle
import com.sdds.compose.uikit.motion.components.common.IconTextMotionStyleBuilder
import com.sdds.compose.uikit.motion.noMotion

/**
 * CompositionLocal для стиля [ToastMotionStyle]
 */
val LocalToastMotionStyle = compositionLocalOf { ToastMotionStyle.builder().style() }

/**
 * Стиль анимаций [Toast]
 */
@Stable
interface ToastMotionStyle : IconTextMotionStyle {

    /**
     * Анимация изменения кисти фона
     */
    val backgroundColor: MotionProperty<Brush>

    companion object {

        /**
         * Возвращает [ToastMotionStyleBuilder] для построения стиля анимаций
         */
        fun builder(): ToastMotionStyleBuilder = ToastMotionStyleImpl.Builder()
    }
}

/**
 * Builder стиля анимации [Toast]
 */
@Stable
interface ToastMotionStyleBuilder : IconTextMotionStyleBuilder {

    /**
     * Устанавливает анимацию изменения цвета фона
     */
    fun backgroundColor(backgroundColor: MotionProperty<Brush>): ToastMotionStyleBuilder

    /**
     * Устанавливает анимацию изменения цвета текста
     */
    override fun labelColor(label: MotionProperty<Brush>): ToastMotionStyleBuilder

    /**
     * Устанавливает анимацию изменения стиля текста
     */
    override fun labelStyle(label: MotionProperty<TextStyle>): ToastMotionStyleBuilder

    /**
     * Устанавливает анимационное свойство цвета начального и конечного контента.
     */
    override fun contentColor(content: MotionProperty<Brush>): ToastMotionStyleBuilder

    /**
     * Устанавливает анимацию изменения цвета контента в начале
     */
    override fun startContentColor(startContent: MotionProperty<Brush>): ToastMotionStyleBuilder

    /**
     * Устанавливает анимацию изменения цвета контента в конце
     */
    override fun endContentColor(endContent: MotionProperty<Brush>): ToastMotionStyleBuilder

    override fun style(): ToastMotionStyle
}

@Immutable
private class ToastMotionStyleImpl(
    override val backgroundColor: MotionProperty<Brush>,
    override val labelColor: MotionProperty<Brush>,
    override val labelStyle: MotionProperty<TextStyle>,
    override val contentColor: MotionProperty<Brush>,
    override val startContentColor: MotionProperty<Brush>,
    override val endContentColor: MotionProperty<Brush>,
) : ToastMotionStyle {

    class Builder : ToastMotionStyleBuilder {
        private var labelColor: MotionProperty<Brush>? = null
        private var labelStyle: MotionProperty<TextStyle>? = null
        private var backgroundColor: MotionProperty<Brush>? = null
        private var startContentColor: MotionProperty<Brush>? = null
        private var endContentColor: MotionProperty<Brush>? = null

        private var contentColor: MotionProperty<Brush>? = null

        override fun backgroundColor(backgroundColor: MotionProperty<Brush>) = apply {
            this.backgroundColor = backgroundColor
        }

        override fun labelColor(label: MotionProperty<Brush>) = apply {
            this.labelColor = label
        }

        override fun labelStyle(label: MotionProperty<TextStyle>) = apply {
            this.labelStyle = label
        }

        override fun startContentColor(startContent: MotionProperty<Brush>) = apply {
            this.startContentColor = startContent
        }

        override fun endContentColor(endContent: MotionProperty<Brush>) = apply {
            this.endContentColor = endContent
        }

        override fun contentColor(content: MotionProperty<Brush>) = apply {
            this.contentColor = content
        }

        override fun style(): ToastMotionStyle {
            return ToastMotionStyleImpl(
                backgroundColor = backgroundColor ?: noMotion(),
                labelColor = labelColor ?: noMotion(),
                labelStyle = labelStyle ?: noMotion(),
                contentColor = contentColor ?: noMotion(),
                startContentColor = startContentColor ?: contentColor ?: noMotion(),
                endContentColor = endContentColor ?: contentColor ?: noMotion(),
            )
        }
    }
}
