package com.sdds.compose.uikit

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.sdds.compose.uikit.graphics.backgroundBrush
import com.sdds.compose.uikit.motion.Motion
import com.sdds.compose.uikit.motion.components.overlay.OverlayMotionStyle
import com.sdds.compose.uikit.motion.components.overlay.rememberOverlayMotion
import com.sdds.compose.uikit.motion.getBrushAsState
import com.sdds.compose.uikit.motion.rememberMotionContext

/**
 * Компонент Overlay.
 * Представляет собой стилизованный контейнер.
 *
 * @param modifier модификатор
 * @param style стиль компонента
 * @param interactionSource источник взаимодействий
 * @param content контент
 */
@Composable
fun Overlay(
    modifier: Modifier = Modifier,
    style: OverlayStyle = LocalOverlayStyle.current,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    alpha: () -> Float = { 1f },
    content: @Composable BoxScope.() -> Unit = {},
) {
    Overlay(
        motion = rememberOverlayMotion(motionContext = rememberMotionContext(interactionSource)),
        modifier = modifier,
        style = style,
        alpha = alpha,
        content = content,
    )
}

/**
 * Компонент Overlay.
 * Представляет собой стилизованный контейнер.
 *
 * @param motion объект анимаций
 * @param modifier модификатор
 * @param style стиль компонента
 * @param alpha непрозрачность
 * @param content контент
 */
@Composable
fun Overlay(
    motion: Motion<OverlayMotionStyle>,
    modifier: Modifier = Modifier,
    style: OverlayStyle = LocalOverlayStyle.current,
    alpha: () -> Float = { 1f },
    content: @Composable BoxScope.() -> Unit = {},
) {
    val bg = style.colors.backgroundColor.getBrushAsState(motion.context, motion.style.backgroundColor)
    Box(
        modifier = modifier
            .backgroundBrush({ bg.value }, alphaProducer = alpha),
        content = content,
    )
}
