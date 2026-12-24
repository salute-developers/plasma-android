package com.sdds.compose.uikit.internal.calendar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import com.sdds.compose.uikit.ButtonStyle
import com.sdds.compose.uikit.CalendarStyle
import com.sdds.compose.uikit.Icon
import com.sdds.compose.uikit.IconButton
import com.sdds.compose.uikit.ImageSource
import com.sdds.compose.uikit.LocalIconButtonStyle
import com.sdds.compose.uikit.PeriodSelectorAlign
import com.sdds.compose.uikit.Text
import com.sdds.compose.uikit.graphics.LocalIndication
import com.sdds.compose.uikit.graphics.brush.BrushProducer
import com.sdds.compose.uikit.motion.Motion
import com.sdds.compose.uikit.motion.components.calendar.CalendarMotionStyle
import com.sdds.compose.uikit.motion.getBrushAsState
import com.sdds.compose.uikit.motion.getTextStyleAsState

/**
 * Хедер периода: заголовок, иконка переключения типа периода и стрелки листания.
 *
 * Два расположения ([PeriodSelectorAlign]):
 * - [PeriodSelectorAlign.Start] — заголовок с иконкой прижат к началу, обе стрелки — к концу;
 * - [PeriodSelectorAlign.Center] — заголовок по центру, стрелки по разные стороны от него.
 *
 * Заголовок всегда получает `weight(1f)`, а стрелки измеряются до него (невешенные дети `Row`
 * измеряются первыми): на длинной локали обрежется заголовок, а не стрелки вылетят за границу
 * компонента.
 *
 * Цвет заголовка разрешается по состояниям через [motion] — контекст календаря. Цвета стрелок
 * берутся значениями по умолчанию: состояние «неактивна» и hover появятся вместе с их кликами,
 * и тогда же у каждой стрелки будет свой источник интеракций.
 *
 * @param title Заголовок периода (например, «Ноябрь 2026»).
 * @param style Стиль календаря: типографика, иконки, их цвета и зазоры хедера.
 * @param motion Объект анимаций календаря: его контекст даёт состояния для заголовка.
 * @param modifier Модификатор хедера.
 * @param prevPeriodEnabled Доступно ли листание назад.
 * @param nextPeriodEnabled Доступно ли листание вперёд.
 * @param onNextPeriodClick Перелистывание вперёд.
 * @param onPrevPeriodClick Перелистывание назад.
 * @param periodSelectorEnabled Подъём на уровень вверх доступен; наверху вызывающий код гасит
 * переключатель или возвращает на собственный уровень.
 * @param onPeriodSelectorClick Переключение типа отображаемого периода; `null` — заголовок
 * не переключатель. Иконка переключателя от кликабельности независима: она рисуется, только
 * когда задана в стиле (см. [CalendarStyle.periodSelectorIcon]).
 */
@Composable
internal fun PeriodHeader(
    title: String,
    style: CalendarStyle,
    motion: Motion<CalendarMotionStyle>,
    modifier: Modifier = Modifier,
    prevPeriodEnabled: Boolean,
    nextPeriodEnabled: Boolean,
    onNextPeriodClick: () -> Unit,
    onPrevPeriodClick: () -> Unit,
    periodSelectorEnabled: Boolean = true,
    onPeriodSelectorClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when (style.periodSelectorAlign) {
            PeriodSelectorAlign.Start -> {
                PeriodTitle(
                    title = title,
                    style = style,
                    motion = motion,
                    centered = false,
                    modifier = Modifier.weight(1f),
                    onPeriodSelectorClick = onPeriodSelectorClick,
                    selectorEnabled = periodSelectorEnabled,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PeriodArrow(
                        source = style.prevPeriodIcon,
                        iconButtonStyle = style.periodButtonStyle,
                        onClick = onPrevPeriodClick,
                        enabled = prevPeriodEnabled,
                    )
                    PeriodArrow(
                        source = style.nextPeriodIcon,
                        iconButtonStyle = style.periodButtonStyle,
                        onClick = onNextPeriodClick,
                        enabled = nextPeriodEnabled,
                    )
                }
            }

            PeriodSelectorAlign.Center -> {
                PeriodArrow(
                    source = style.prevPeriodIcon,
                    iconButtonStyle = style.periodButtonStyle,
                    onClick = onPrevPeriodClick,
                    enabled = prevPeriodEnabled,
                )
                PeriodTitle(
                    title = title,
                    style = style,
                    motion = motion,
                    centered = true,
                    modifier = Modifier.weight(1f),
                    onPeriodSelectorClick = onPeriodSelectorClick,
                    selectorEnabled = periodSelectorEnabled,
                )
                PeriodArrow(
                    source = style.nextPeriodIcon,
                    iconButtonStyle = style.periodButtonStyle,
                    onClick = onNextPeriodClick,
                    enabled = nextPeriodEnabled,
                )
            }
        }
    }
}

/**
 * Заголовок с иконкой переключения типа периода. Иконка стоит сразу за текстом: блок
 * (текст + иконка) целиком прижимается к началу или центрируется.
 *
 * Переключателем уровня — как на вебе — является весь блок, а не иконка: зона касания подписи
 * больше картинки, и текст не съезжает относительно стрелок. Отсюда [Icon] вместо кнопки: у
 * блока нет ни своей подложки, ни размеров кнопки, только индикация нажатия.
 */
@Composable
private fun PeriodTitle(
    title: String,
    style: CalendarStyle,
    motion: Motion<CalendarMotionStyle>,
    centered: Boolean,
    modifier: Modifier = Modifier,
    onPeriodSelectorClick: (() -> Unit)? = null,
    selectorEnabled: Boolean = true,
) {
    val titleBrush = style.colors.headerTextColor.getBrushAsState(
        context = motion.context,
        motionProperty = motion.style.headerTextColor,
    )
    val periodSelectorIcon = style.periodSelectorIcon
    val periodSelectorBrush = style.colors.periodSelectorIconColor.getDefaultValue()
    val interactionSource = remember { MutableInteractionSource() }

    // Переключателем делает заголовок сам колбэк, а не иконка: тап по подписи поднимает уровень
    // и без иконки, отклик на нажатие даёт indication.
    val selectorModifier = if (onPeriodSelectorClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            enabled = selectorEnabled,
            role = Role.Button,
            onClick = onPeriodSelectorClick,
        )
    } else {
        Modifier
    }

    Row(
        modifier = modifier.then(selectorModifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (centered) Arrangement.Center else Arrangement.Start,
    ) {
        val textStyle by style.headerTextStyle
            .getTextStyleAsState(motion.context, motion.style.headerTextStyle)
        Text(
            text = title,
            modifier = Modifier.weight(weight = 1f, fill = false),
            style = textStyle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            brush = { titleBrush.value },
        )
        if (periodSelectorIcon != null) {
            Icon(
                source = periodSelectorIcon,
                contentDescription = null,
                brush = BrushProducer { periodSelectorBrush },
            )
        }
    }
}

/**
 * Стрелка листания периода. Пустой слот, если иконка в стиле не задана, — компонент умеет
 * жить без стрелок.
 */
@Composable
private fun PeriodArrow(
    source: ImageSource?,
    iconButtonStyle: ButtonStyle,
    onClick: () -> Unit,
    enabled: Boolean,
) {
    if (source != null) {
        CompositionLocalProvider(
            LocalIconButtonStyle provides iconButtonStyle,
        ) {
            IconButton(
                iconSource = source,
                onClick = onClick,
                enabled = enabled,
            )
        }
    }
}
