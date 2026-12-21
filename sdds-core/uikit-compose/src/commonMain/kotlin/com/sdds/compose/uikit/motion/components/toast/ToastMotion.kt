package com.sdds.compose.uikit.motion.components.toast

import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import com.sdds.compose.uikit.motion.Motion
import com.sdds.compose.uikit.motion.MotionContext
import com.sdds.compose.uikit.motion.rememberMotion
import com.sdds.compose.uikit.motion.rememberMotionContext

/**
 * Создает [Motion] для [Toast]
 * @param motionContext контекст анимации
 * @param style стиль анимации [Toast]
 */
@Composable
@NonRestartableComposable
fun rememberToastMotion(
    style: ToastMotionStyle = LocalToastMotionStyle.current,
    motionContext: MotionContext = rememberMotionContext(),
): Motion<ToastMotionStyle> {
    return rememberMotion(style, motionContext)
}
