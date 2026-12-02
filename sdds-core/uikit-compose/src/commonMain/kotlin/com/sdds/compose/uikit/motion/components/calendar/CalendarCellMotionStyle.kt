package com.sdds.compose.uikit.motion.components.calendar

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
 * CompositionLocal, предоставляющий текущий [CalendarCellMotionStyle].
 * Используется для доступа к анимационным свойствам CalendarCell внутри Compose-иерархии.
 */
val LocalCalendarCellMotionStyle = compositionLocalOf { CalendarCellMotionStyle.builder().style() }

/**
 * Описывает анимационные (motion) свойства для элемента CalendarCell.
 * Содержит набор [MotionProperty], определяющих поведение цветов и вложенных компонентов
 * при различных состояниях (например, выбран, нажат и т.д.).
 */
@Stable
interface CalendarCellMotionStyle : MotionStyle {

    /**
     * Анимационное свойство цвета фона CalendarCell.
     */
    val backgroundColor: MotionProperty<Brush>

    /**
     * Анимационное свойство цвета основного текста CalendarCell.
     */
    val textColor: MotionProperty<Brush>

    /**
     * Анимационное свойство цвета бордера CalendarCell.
     */
    val strokeColor: MotionProperty<Brush>

    /**
     * Анимационное свойство стиля основного текста CalendarCell.
     */
    val textStyle: MotionProperty<TextStyle>

    companion object {
        /**
         * Создает билдер для построения [CalendarCellMotionStyle].
         */
        fun builder(): CalendarCellMotionStyleBuilder = CalendarCellMotionStyleImpl.Builder()
    }
}

/**
 * Билдер для поэтапной конфигурации [CalendarCellMotionStyle].
 */
@Stable
interface CalendarCellMotionStyleBuilder : MotionStyleBuilder<CalendarCellMotionStyle> {

    /**
     * Устанавливает анимационное свойство цвета фона.
     */
    fun backgroundColor(color: MotionProperty<Brush>): CalendarCellMotionStyleBuilder

    /**
     * Устанавливает анимационное свойство цвета текста.
     */
    fun textColor(color: MotionProperty<Brush>): CalendarCellMotionStyleBuilder

    /**
     * Устанавливает анимационное свойство цвета бордера CalendarCell.
     */
    fun strokeColor(color: MotionProperty<Brush>): CalendarCellMotionStyleBuilder

    /**
     * Устанавливает анимационное свойство стиля текста.
     */
    fun textStyle(style: MotionProperty<TextStyle>): CalendarCellMotionStyleBuilder
}

@Immutable
private class CalendarCellMotionStyleImpl(
    override val backgroundColor: MotionProperty<Brush>,
    override val textColor: MotionProperty<Brush>,
    override val strokeColor: MotionProperty<Brush>,
    override val textStyle: MotionProperty<TextStyle>,
) : CalendarCellMotionStyle {

    class Builder : CalendarCellMotionStyleBuilder {
        private var background: MotionProperty<Brush>? = null
        private var textColor: MotionProperty<Brush>? = null
        private var strokeColor: MotionProperty<Brush>? = null
        private var textStyle: MotionProperty<TextStyle>? = null

        override fun backgroundColor(color: MotionProperty<Brush>) = apply {
            this.background = color
        }

        override fun textColor(color: MotionProperty<Brush>) = apply {
            this.textColor = color
        }

        override fun strokeColor(color: MotionProperty<Brush>) = apply {
            this.strokeColor = color
        }

        override fun textStyle(style: MotionProperty<TextStyle>) = apply {
            this.textStyle = style
        }

        override fun style(): CalendarCellMotionStyle {
            return CalendarCellMotionStyleImpl(
                backgroundColor = background ?: noMotion(),
                textColor = textColor ?: noMotion(),
                textStyle = textStyle ?: noMotion(),
                strokeColor = strokeColor ?: noMotion(),
            )
        }
    }
}
