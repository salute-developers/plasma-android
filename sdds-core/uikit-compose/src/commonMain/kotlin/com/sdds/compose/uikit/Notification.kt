package com.sdds.compose.uikit

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import com.sdds.compose.uikit.graphics.LocalIndication
import com.sdds.compose.uikit.graphics.backgroundBrush
import com.sdds.compose.uikit.interactions.getValueAsState
import com.sdds.compose.uikit.motion.Motion
import com.sdds.compose.uikit.motion.components.notification.LocalNotificationContentMotionStyle
import com.sdds.compose.uikit.motion.components.notification.NotificationMotionStyle
import com.sdds.compose.uikit.motion.components.notification.rememberNotificationMotion
import com.sdds.compose.uikit.motion.getBrushAsState
import com.sdds.compose.uikit.motion.rememberMotionContext
import com.sdds.compose.uikit.motion.resolveStatefulPaddingValues
import com.sdds.compose.uikit.motion.tryProvide
import com.sdds.compose.uikit.shadow.shadow

/**
 * Компонент Notification
 *
 * @param modifier модификатор
 * @param style стиль компонента
 * @param hasClose включение иконки закрытия [closeIcon]
 * @param closeIcon иконка закрытия
 * @param onClose колбэк клика на иконку закрытия [closeIcon]
 * @param interactionSource источник взаимодействий
 * @param content контент
 */
@Composable
fun Notification(
    modifier: Modifier = Modifier,
    style: NotificationStyle = LocalNotificationStyle.current,
    hasClose: Boolean = false,
    closeIcon: Painter? = null,
    onClose: (() -> Unit)? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable BoxScope.() -> Unit,
) {
    Notification(
        modifier = modifier,
        style = style,
        hasClose = hasClose,
        closeIcon = closeIcon,
        onClose = onClose,
        interactionSource = interactionSource,
        closeContentDescription = "",
        content = content,
    )
}

/**
 * Компонент Notification
 *
 * @param closeContentDescription описание иконки закрытия [closeIcon] для accessibility
 * @param modifier модификатор
 * @param style стиль компонента
 * @param hasClose включение иконки закрытия [closeIcon]
 * @param closeIcon иконка закрытия
 * @param onClose колбэк клика на иконку закрытия [closeIcon]
 * @param interactionSource источник взаимодействий
 * @param content контент
 */
@Composable
fun Notification(
    closeContentDescription: String,
    modifier: Modifier = Modifier,
    style: NotificationStyle = LocalNotificationStyle.current,
    hasClose: Boolean = false,
    closeIcon: Painter? = null,
    onClose: (() -> Unit)? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable BoxScope.() -> Unit,
) {
    Notification(
        motion = rememberNotificationMotion(motionContext = rememberMotionContext(interactionSource)),
        closeContentDescription = closeContentDescription,
        modifier = modifier,
        style = style,
        hasClose = hasClose,
        closeIcon = closeIcon,
        onClose = onClose,
        content = content,
    )
}

/**
 * Компонент Notification
 *
 * @param motion объект анимаций; [NotificationMotionStyle.notificationContentMotionStyle]
 * предоставляется вложенному контенту как стиль движения
 * @param closeContentDescription описание иконки закрытия [closeIcon] для accessibility
 * @param modifier модификатор
 * @param style стиль компонента
 * @param hasClose включение иконки закрытия [closeIcon]
 * @param closeIcon иконка закрытия
 * @param onClose колбэк клика на иконку закрытия [closeIcon]
 * @param content контент
 */
@Composable
fun Notification(
    motion: Motion<NotificationMotionStyle>,
    closeContentDescription: String,
    modifier: Modifier = Modifier,
    style: NotificationStyle = LocalNotificationStyle.current,
    hasClose: Boolean = false,
    closeIcon: Painter? = null,
    onClose: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val backgroundColor = style.colors.backgroundColor.getBrushAsState(motion.context, motion.style.backgroundColor)
    val shape by style.shapes.getValueAsState(motion.context)
    Box(
        modifier = modifier
            .shadow(style.shadow)
            .backgroundBrush({ backgroundColor.value }, shape)
            .padding(
                resolveStatefulPaddingValues(
                    start = style.dimensions.paddingStartValues,
                    end = style.dimensions.paddingEndValues,
                    top = style.dimensions.paddingTopValues,
                    bottom = style.dimensions.paddingBottomValues,
                    motionContext = motion.context,
                ),
            ),
    ) {
        CompositionLocalProvider(
            LocalNotificationContentStyle provides style.notificationContentStyle,
            LocalNotificationContentMotionStyle tryProvide motion.style.notificationContentMotionStyle,
        ) {
            content()
        }
        if (hasClose && closeIcon != null) {
            val closeSize by style.dimensions.closeSizeValues.getValueAsState(motion.context)
            val closeInteractionSource = remember { MutableInteractionSource() }
            val closeColor = style.colors.closeBrush.getValueAsState(closeInteractionSource)
            Icon(
                modifier = Modifier
                    .size(closeSize)
                    .defaultMinSize(closeSize, closeSize)
                    .align(style.closeAlignment.alignment)
                    .clickable(
                        interactionSource = closeInteractionSource,
                        indication = LocalIndication.current,
                    ) { onClose?.invoke() },
                painter = closeIcon,
                contentDescription = closeContentDescription,
                brush = { closeColor.value },
            )
        }
    }
}

/**
 * Расположение иконки закрытия в [Notification]
 *
 * @property alignment выравнивание [Alignment]
 */
enum class NotificationCloseAlignment(internal val alignment: Alignment) {
    TopStart(Alignment.TopStart),
    TopEnd(Alignment.TopEnd),
    CenterStart(Alignment.CenterStart),
    CenterEnd(Alignment.CenterEnd),
}
