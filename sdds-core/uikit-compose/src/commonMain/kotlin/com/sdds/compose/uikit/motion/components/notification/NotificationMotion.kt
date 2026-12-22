package com.sdds.compose.uikit.motion.components.notification

import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import com.sdds.compose.uikit.motion.Motion
import com.sdds.compose.uikit.motion.MotionContext
import com.sdds.compose.uikit.motion.rememberMotion
import com.sdds.compose.uikit.motion.rememberMotionContext

/**
 * Создает [Motion] для [Notification]
 * @param motionContext контекст анимации
 * @param style стиль анимации [Notification]
 */
@Composable
@NonRestartableComposable
fun rememberNotificationMotion(
    style: NotificationMotionStyle = LocalNotificationMotionStyle.current,
    motionContext: MotionContext = rememberMotionContext(),
): Motion<NotificationMotionStyle> {
    return rememberMotion(style, motionContext)
}
