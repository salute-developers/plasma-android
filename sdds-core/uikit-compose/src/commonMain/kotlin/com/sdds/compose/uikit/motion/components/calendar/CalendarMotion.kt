package com.sdds.compose.uikit.motion.components.calendar

import androidx.compose.runtime.Composable
import com.sdds.compose.uikit.motion.Motion
import com.sdds.compose.uikit.motion.MotionContext
import com.sdds.compose.uikit.motion.rememberMotion
import com.sdds.compose.uikit.motion.rememberMotionContext

/**
 * Создает [Motion] для составного [com.sdds.compose.uikit.Calendar]
 * @param style стиль анимации [com.sdds.compose.uikit.Calendar]
 * @param motionContext контекст анимации
 */
@Composable
fun rememberCalendarMotion(
    style: CalendarMotionStyle = LocalCalendarMotionStyle.current,
    motionContext: MotionContext = rememberMotionContext(),
): Motion<CalendarMotionStyle> {
    return rememberMotion(style, motionContext)
}
