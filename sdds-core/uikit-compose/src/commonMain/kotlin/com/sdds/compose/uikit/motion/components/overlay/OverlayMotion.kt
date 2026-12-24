package com.sdds.compose.uikit.motion.components.overlay

import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import com.sdds.compose.uikit.motion.Motion
import com.sdds.compose.uikit.motion.MotionContext
import com.sdds.compose.uikit.motion.rememberMotion
import com.sdds.compose.uikit.motion.rememberMotionContext

/**
 * Создает [Motion] для [Overlay]
 * @param motionContext контекст анимации
 * @param style стиль анимации [Overlay]
 */
@Composable
@NonRestartableComposable
fun rememberOverlayMotion(
    style: OverlayMotionStyle = LocalOverlayMotionStyle.current,
    motionContext: MotionContext = rememberMotionContext(),
): Motion<OverlayMotionStyle> {
    return rememberMotion(style, motionContext)
}
