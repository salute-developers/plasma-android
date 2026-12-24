package com.sdds.compose.uikit.motion.components.calendar

import androidx.compose.runtime.Composable
import com.sdds.compose.uikit.motion.Motion
import com.sdds.compose.uikit.motion.MotionContext
import com.sdds.compose.uikit.motion.rememberMotion
import com.sdds.compose.uikit.motion.rememberMotionContext

/**
 * Создает [Motion] для [CalendarCell]
 * @param style стиль анимации [CalendarCell]
 * @param motionContext контекст анимации
 */
@Composable
fun rememberCalendarCellMotion(
    style: CalendarCellMotionStyle = LocalCalendarCellMotionStyle.current,
    motionContext: MotionContext = rememberMotionContext(),
): Motion<CalendarCellMotionStyle> {
    return rememberMotion(style, motionContext)
}
