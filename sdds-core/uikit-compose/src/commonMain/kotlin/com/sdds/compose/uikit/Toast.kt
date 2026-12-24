package com.sdds.compose.uikit

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.sdds.compose.uikit.graphics.backgroundBrush
import com.sdds.compose.uikit.interactions.getValue
import com.sdds.compose.uikit.interactions.getValueAsState
import com.sdds.compose.uikit.internal.icontext.BaseIconText
import com.sdds.compose.uikit.motion.Motion
import com.sdds.compose.uikit.motion.components.toast.ToastMotionStyle
import com.sdds.compose.uikit.motion.components.toast.rememberToastMotion
import com.sdds.compose.uikit.motion.getBrushAsState
import com.sdds.compose.uikit.motion.rememberMotionContext

/**
 * Компонент Toast
 *
 * @param modifier модификатор
 * @param style стиль компонента
 * @param text текст
 * @param contentStart контент в начале
 * @param contentEnd контент в конце
 * @param interactionSource источник взаимодействий
 */
@Composable
fun Toast(
    modifier: Modifier = Modifier,
    style: ToastStyle = LocalToastStyle.current,
    text: String = "Toast",
    contentStart: (@Composable () -> Unit)? = null,
    contentEnd: (@Composable () -> Unit)? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    if (text.isEmpty() && contentStart == null && contentEnd == null) return
    Toast(
        modifier = modifier,
        style = style,
        contentStart = contentStart,
        contentEnd = contentEnd,
        interactionSource = interactionSource,
    ) {
        Text(text, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/**
 * Компонент Toast
 * @param modifier модификатор
 * @param style стиль компонента
 * @param contentStart контент в начале
 * @param contentEnd контент в конце
 * @param interactionSource источник взаимодействий
 * @param content слот для основного контента (текста)
 */
@Composable
fun Toast(
    modifier: Modifier = Modifier,
    style: ToastStyle = LocalToastStyle.current,
    contentStart: (@Composable () -> Unit)? = null,
    contentEnd: (@Composable () -> Unit)? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable () -> Unit,
) {
    Toast(
        motion = rememberToastMotion(motionContext = rememberMotionContext(interactionSource = interactionSource)),
        modifier = modifier,
        style = style,
        contentStart = contentStart,
        contentEnd = contentEnd,
        content = content,
    )
}

/**
 * Компонент Toast
 * @param motion объект анимаций
 * @param modifier модификатор
 * @param style стиль компонента
 * @param contentStart контент в начале
 * @param contentEnd контент в конце
 * @param content слот для основного контента (текста)
 */
@Composable
fun Toast(
    motion: Motion<ToastMotionStyle>,
    modifier: Modifier = Modifier,
    style: ToastStyle = LocalToastStyle.current,
    contentStart: (@Composable () -> Unit)? = null,
    contentEnd: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val shape by style.shapes.getValueAsState(motion.context)
    val dimensions = style.dimensions
    val colors = style.colors

    val bg = colors.backgroundColor.getBrushAsState(motion.context, motion.style.backgroundColor)
    val paddingTop by dimensions.paddingTopValues.getValueAsState(motion.context)
    val paddingBottom by dimensions.paddingBottomValues.getValueAsState(motion.context)

    BaseIconText(
        modifier = modifier
            .backgroundBrush(
                brushProducer = { bg.value },
                shape = shape,
            )
            .padding(top = paddingTop, bottom = paddingBottom),
        labelContent = content,
        dimensionsSet = BaseIconText.Dimensions(
            startContentSize = dimensions.contentStartSizeValues,
            endContentSize = dimensions.contentEndSizeValues,
            startContentMargin = dimensions.contentStartPaddingValues,
            endContentMargin = dimensions.contentEndPaddingValues,
            startPadding = dimensions.paddingStartValues,
            endPadding = dimensions.paddingEndValues,
        ),
        labelStyle = style.textStyles,
        brushesSet = BaseIconText.Brushes(
            labelBrush = colors.textBrush,
            startContentBrush = colors.contentStartBrush,
            endContentBrush = colors.contentEndBrush,
        ),
        startContent = contentStart,
        endContent = contentEnd,
        motion = motion,
    )
}
