package com.sdds.compose.uikit

import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.sdds.compose.uikit.interactions.getValueAsState
import com.sdds.compose.uikit.motion.Motion
import com.sdds.compose.uikit.motion.MotionStateSnapshot
import com.sdds.compose.uikit.motion.components.notification.NotificationContentMotionStyle
import com.sdds.compose.uikit.motion.components.notification.rememberNotificationContentMotion
import com.sdds.compose.uikit.motion.getBrushAsState
import com.sdds.compose.uikit.motion.getTextStyleAsState
import com.sdds.compose.uikit.motion.rememberMotionContext
import com.sdds.compose.uikit.motion.rememberStateSnapshot
import com.sdds.compose.uikit.motion.resolveStatefulPaddingValues

/**
 * Контент для компонента уведомлений [Notification]
 *
 * @param modifier модификатор
 * @param style стиль компонента
 * @param title заголовок
 * @param text текст
 * @param iconSource источник иконки
 * @param interactionSource источник взаимодействий; состояния [Notification] не наследуются —
 * для них нужен оверлоуд с [motion], построенным на контексте [Notification]
 * @param buttons кнопки уведомления
 */
@Composable
fun NotificationContent(
    modifier: Modifier = Modifier,
    style: NotificationContentStyle = LocalNotificationContentStyle.current,
    title: String = "",
    text: String = "",
    iconSource: ImageSource? = null,
    interactionSource: InteractionSource = remember { MutableInteractionSource() },
    buttons: (NotificationContentButtonsScope.() -> Unit)? = null,
) {
    NotificationContent(
        motion = rememberNotificationContentMotion(
            motionContext = rememberMotionContext(interactionSource = interactionSource),
        ),
        modifier = modifier,
        style = style,
        title = title,
        text = text,
        iconSource = iconSource,
        buttons = buttons,
    )
}

/**
 * Контент для компонента уведомлений [Notification]
 *
 * @param motion объект анимаций
 * @param modifier модификатор
 * @param style стиль компонента
 * @param title заголовок
 * @param text текст
 * @param iconSource источник иконки
 * @param buttons кнопки уведомления
 */
@Composable
fun NotificationContent(
    motion: Motion<NotificationContentMotionStyle>,
    modifier: Modifier = Modifier,
    style: NotificationContentStyle = LocalNotificationContentStyle.current,
    title: String = "",
    text: String = "",
    iconSource: ImageSource? = null,
    buttons: (NotificationContentButtonsScope.() -> Unit)? = null,
) {
    val dimensions = style.dimensions
    // Один снимок состояний на компонент: здесь перечислены все значения,
    // которые ниже читаются через stateSnapshot.target.
    val paddingValues = remember(dimensions) {
        listOf(
            dimensions.contentStartPaddingValues,
            dimensions.contentEndPaddingValues,
            dimensions.contentTopPaddingValues,
            dimensions.contentBottomPaddingValues,
            dimensions.textBoxStartPaddingValues,
            dimensions.textBoxEndPaddingValues,
            dimensions.textBoxTopPaddingValues,
            dimensions.textBoxBottomPaddingValues,
            dimensions.buttonGroupStartPaddingValues,
            dimensions.buttonGroupEndPaddingValues,
            dimensions.buttonGroupTopPaddingValues,
            dimensions.buttonGroupBottomPaddingValues,
        )
    }
    val stateSnapshot = motion.context.rememberStateSnapshot(paddingValues)
    Column(modifier = modifier) {
        Content(
            modifier = Modifier
                .padding(
                    resolveStatefulPaddingValues(
                        start = dimensions.contentStartPaddingValues,
                        end = dimensions.contentEndPaddingValues,
                        top = dimensions.contentTopPaddingValues,
                        bottom = dimensions.contentBottomPaddingValues,
                        snapshot = stateSnapshot,
                    ),
                ),
            title = title,
            text = text,
            iconSource = iconSource ?: style.iconSource,
            style = style,
            motion = motion,
            stateSnapshot = stateSnapshot,
        )

        val notificationContentActionScope = remember { NotificationContentButtonsScopeImpl() }
        buttons?.let { notificationContentActionScope.it() }
        ButtonGroup(
            style = style.buttonGroupStyle,
            modifier = Modifier
                .padding(
                    resolveStatefulPaddingValues(
                        start = dimensions.buttonGroupStartPaddingValues,
                        end = dimensions.buttonGroupEndPaddingValues,
                        top = dimensions.buttonGroupTopPaddingValues,
                        bottom = dimensions.buttonGroupBottomPaddingValues,
                        snapshot = stateSnapshot,
                    ),
                ),
        ) {
            val weight = when (style.buttonLayout) {
                NotificationContentButtonLayout.Stretch -> 1f
                NotificationContentButtonLayout.Normal -> null
            }
            notificationContentActionScope.buttons.forEach { buttonContent ->
                button(weight = weight, content = buttonContent)
            }
        }
        notificationContentActionScope.reset()
    }
}

/**
 * Расположение иконки
 */
enum class NotificationContentIconPlacement {

    /**
     * Иконка расположена в начале
     */
    Start,

    /**
     * Иконка расположена сверху
     */
    Top,

    /**
     * Иконка отсутствует
     */
    None,
}

/**
 * Режим размещения кнопок
 */
enum class NotificationContentButtonLayout {

    /**
     * Кнопки занимают всю ширину компонента
     */
    Stretch,

    /**
     * Кнопки имеют ширину по своему контенту
     */
    Normal,
}

/**
 * Cкоуп [NotificationContent]
 */
interface NotificationContentButtonsScope {

    /**
     * Добавляет кнопку [content] в [NotificationContent]
     */
    fun button(content: @Composable () -> Unit)
}

private class NotificationContentButtonsScopeImpl : NotificationContentButtonsScope {
    val buttons = mutableListOf<@Composable () -> Unit>()

    override fun button(content: @Composable () -> Unit) {
        buttons.add(content)
    }

    fun reset() {
        buttons.clear()
    }
}

@Composable
private fun Content(
    modifier: Modifier,
    title: String,
    text: String,
    iconSource: ImageSource? = null,
    style: NotificationContentStyle,
    motion: Motion<NotificationContentMotionStyle>,
    stateSnapshot: MotionStateSnapshot,
) {
    Column(modifier = modifier) {
        if (style.iconPlacement == NotificationContentIconPlacement.Top && iconSource != null) {
            val iconMargin by style.dimensions.iconMarginValues.getValueAsState(motion.context)
            NotificationIcon(
                modifier = Modifier
                    .padding(bottom = iconMargin),
                iconSource = iconSource,
                style = style,
                motion = motion,
            )
        }
        Row {
            if (style.iconPlacement == NotificationContentIconPlacement.Start && iconSource != null) {
                val iconMargin by style.dimensions.iconMarginValues.getValueAsState(motion.context)
                NotificationIcon(
                    modifier = Modifier
                        .padding(end = iconMargin),
                    iconSource = iconSource,
                    style = style,
                    motion = motion,
                )
            }
            TextBox(
                modifier = Modifier.padding(
                    resolveStatefulPaddingValues(
                        start = style.dimensions.textBoxStartPaddingValues,
                        end = style.dimensions.textBoxEndPaddingValues,
                        top = style.dimensions.textBoxTopPaddingValues,
                        bottom = style.dimensions.textBoxBottomPaddingValues,
                        snapshot = stateSnapshot,
                    ),
                ),
                title = title,
                text = text,
                style = style,
                motion = motion,
            )
        }
    }
}

@Composable
private fun NotificationIcon(
    modifier: Modifier,
    iconSource: ImageSource,
    style: NotificationContentStyle,
    motion: Motion<NotificationContentMotionStyle>,
) {
    val iconColor = style.colors.iconBrush.getBrushAsState(motion.context, motion.style.iconColor)
    val iconSize by style.dimensions.iconSizeValues.getValueAsState(motion.context)
    Icon(
        source = iconSource,
        modifier = modifier
            .size(iconSize)
            .defaultMinSize(iconSize, iconSize),
        contentDescription = "",
        brush = { iconColor.value },
    )
}

@Composable
private fun TextBox(
    modifier: Modifier,
    title: String,
    text: String,
    style: NotificationContentStyle,
    motion: Motion<NotificationContentMotionStyle>,
) {
    if (title.isEmpty() && text.isEmpty()) return
    Column(
        modifier = modifier,
    ) {
        if (title.isNotEmpty()) {
            val titleColor = style.colors.titleBrush.getBrushAsState(motion.context, motion.style.titleColor)
            val titleStyle by style.titleStyles.getTextStyleAsState(motion.context, motion.style.titleStyle)
            Text(
                text = title,
                style = titleStyle,
                brush = { titleColor.value },
            )
        }
        if (text.isNotEmpty()) {
            val textColor = style.colors.textBrush.getBrushAsState(motion.context, motion.style.textColor)
            val textStyle by style.textStyles.getTextStyleAsState(motion.context, motion.style.textStyle)
            val paddingTop by style.dimensions.textPaddingValues.getValueAsState(motion.context)
            Text(
                modifier = Modifier.padding(top = paddingTop),
                text = text,
                style = textStyle,
                brush = { textColor.value },
            )
        }
    }
}
