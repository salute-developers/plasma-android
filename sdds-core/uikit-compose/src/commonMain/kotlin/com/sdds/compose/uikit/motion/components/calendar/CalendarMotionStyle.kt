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
 * CompositionLocal, предоставляющий текущий [CalendarMotionStyle].
 * Используется для доступа к анимационным свойствам Calendar внутри Compose-иерархии.
 */
val LocalCalendarMotionStyle = compositionLocalOf { CalendarMotionStyle.builder().style() }

/**
 * Описывает анимационные (motion) свойства составного календаря.
 *
 * Здесь только то, что резолвится по состояниям самого календаря как контейнера. Вложенные
 * части со своими интеракциями описываются своими стилями: [cellMotionStyle] — для ячеек
 * сетки, цвета стрелок листания появятся вместе с их собственными источниками интеракций.
 */
@Stable
interface CalendarMotionStyle : MotionStyle {

    /**
     * Анимационное свойство цвета заголовка периода.
     */
    val headerTextColor: MotionProperty<Brush>

    /**
     * Анимационное свойство стиля заголовка периода.
     */
    val headerTextStyle: MotionProperty<TextStyle>

    /**
     * Анимационное свойство цвета текста названий дней недели.
     */
    val weekDaysTextColor: MotionProperty<Brush>

    /**
     * Анимационное свойство стиля текста названий дней недели.
     */
    val weekDaysTextStyle: MotionProperty<TextStyle>

    /**
     * Анимационный стиль ячеек сетки, вложенный в стиль календаря.
     *
     * `null` — стиль ячеек не переопределяется и берётся из
     * [com.sdds.compose.uikit.motion.components.calendar.LocalCalendarCellMotionStyle],
     * как у отдельно вызванного
     * [com.sdds.compose.uikit.CalendarGrid].
     */
    val cellMotionStyle: CalendarCellMotionStyle?

    companion object {
        /**
         * Создает билдер для построения [CalendarMotionStyle].
         */
        fun builder(): CalendarMotionStyleBuilder = CalendarMotionStyleImpl.Builder()
    }
}

/**
 * Билдер для поэтапной конфигурации [CalendarMotionStyle].
 */
@Stable
interface CalendarMotionStyleBuilder : MotionStyleBuilder<CalendarMotionStyle> {

    /**
     * Устанавливает анимационное свойство цвета заголовка периода.
     */
    fun headerTextColor(color: MotionProperty<Brush>): CalendarMotionStyleBuilder

    /**
     * Устанавливает анимационное свойство цвета названий дней недели.
     */
    fun weekDaysTextColor(color: MotionProperty<Brush>): CalendarMotionStyleBuilder

    /**
     * Устанавливает анимационное свойство стиля текста заголовка периода.
     */
    fun headerTextStyle(color: MotionProperty<TextStyle>): CalendarMotionStyleBuilder

    /**
     * Устанавливает анимационное свойство стиля текста названий дней недели.
     */
    fun weekDaysTextStyle(color: MotionProperty<TextStyle>): CalendarMotionStyleBuilder

    /**
     * Устанавливает анимационный стиль ячеек сетки.
     */
    fun cellMotionStyle(style: CalendarCellMotionStyle): CalendarMotionStyleBuilder
}

@Immutable
private class CalendarMotionStyleImpl(
    override val headerTextColor: MotionProperty<Brush>,
    override val weekDaysTextColor: MotionProperty<Brush>,
    override val headerTextStyle: MotionProperty<TextStyle>,
    override val weekDaysTextStyle: MotionProperty<TextStyle>,
    override val cellMotionStyle: CalendarCellMotionStyle?,
) : CalendarMotionStyle {

    class Builder : CalendarMotionStyleBuilder {
        private var headerTextColor: MotionProperty<Brush>? = null
        private var weekDaysTextColor: MotionProperty<Brush>? = null
        private var headerTextStyle: MotionProperty<TextStyle>? = null
        private var weekDaysTextStyle: MotionProperty<TextStyle>? = null
        private var cellMotionStyle: CalendarCellMotionStyle? = null

        override fun headerTextColor(color: MotionProperty<Brush>) = apply {
            this.headerTextColor = color
        }

        override fun weekDaysTextColor(color: MotionProperty<Brush>) = apply {
            this.weekDaysTextColor = color
        }

        override fun headerTextStyle(color: MotionProperty<TextStyle>) = apply {
            this.headerTextStyle = color
        }

        override fun weekDaysTextStyle(color: MotionProperty<TextStyle>) = apply {
            this.weekDaysTextStyle = color
        }

        override fun cellMotionStyle(style: CalendarCellMotionStyle) = apply {
            this.cellMotionStyle = style
        }

        override fun style(): CalendarMotionStyle {
            return CalendarMotionStyleImpl(
                headerTextColor = headerTextColor ?: noMotion(),
                weekDaysTextColor = weekDaysTextColor ?: noMotion(),
                headerTextStyle = headerTextStyle ?: noMotion(),
                weekDaysTextStyle = weekDaysTextStyle ?: noMotion(),
                cellMotionStyle = cellMotionStyle,
            )
        }
    }
}
