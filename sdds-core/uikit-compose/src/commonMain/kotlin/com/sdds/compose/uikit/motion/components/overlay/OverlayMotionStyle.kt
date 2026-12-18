package com.sdds.compose.uikit.motion.components.overlay

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Brush
import com.sdds.compose.uikit.motion.MotionProperty
import com.sdds.compose.uikit.motion.MotionStyle
import com.sdds.compose.uikit.motion.MotionStyleBuilder
import com.sdds.compose.uikit.motion.noMotion

/**
 * CompositionLocal для стиля [OverlayMotionStyle]
 */
val LocalOverlayMotionStyle = compositionLocalOf { OverlayMotionStyle.builder().style() }

/**
 * Стиль анимаций [Overlay]
 */
@Stable
interface OverlayMotionStyle : MotionStyle {

    /**
     * Анимация изменения кисти фона
     */
    val backgroundColor: MotionProperty<Brush>

    companion object {

        /**
         * Возвращает [OverlayMotionStyleBuilder] для построения стиля анимаций
         */
        fun builder(): OverlayMotionStyleBuilder = OverlayMotionStyleImpl.Builder()
    }
}

/**
 * Builder стиля анимации [Overlay]
 */
@Stable
interface OverlayMotionStyleBuilder : MotionStyleBuilder<OverlayMotionStyle> {

    /**
     * Устанавливает анимацию изменения цвета фона
     */
    fun backgroundColor(color: MotionProperty<Brush>): OverlayMotionStyleBuilder
}

@Immutable
private class OverlayMotionStyleImpl(
    override val backgroundColor: MotionProperty<Brush>,
) : OverlayMotionStyle {

    class Builder : OverlayMotionStyleBuilder {
        private var backgroundColor: MotionProperty<Brush>? = null

        override fun backgroundColor(color: MotionProperty<Brush>) = apply {
            this.backgroundColor = color
        }

        override fun style(): OverlayMotionStyle {
            return OverlayMotionStyleImpl(
                backgroundColor = backgroundColor ?: noMotion(),
            )
        }
    }
}
