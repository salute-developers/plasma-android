package com.sdds.compose.uikit.motion.components.notification

import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import com.sdds.compose.uikit.motion.Motion
import com.sdds.compose.uikit.motion.MotionContext
import com.sdds.compose.uikit.motion.rememberMotion
import com.sdds.compose.uikit.motion.rememberMotionContext

/**
 * Создает [Motion] для [NotificationContent]
 * @param motionContext контекст анимации
 * @param style стиль анимации [NotificationContent]
 */
@Composable
@NonRestartableComposable
fun rememberNotificationContentMotion(
    style: NotificationContentMotionStyle = LocalNotificationContentMotionStyle.current,
    motionContext: MotionContext = rememberMotionContext(),
): Motion<NotificationContentMotionStyle> {
    return rememberMotion(style, motionContext)
}
