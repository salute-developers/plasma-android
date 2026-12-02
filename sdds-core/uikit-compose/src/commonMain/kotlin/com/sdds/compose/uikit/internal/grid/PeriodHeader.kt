package com.sdds.compose.uikit.internal.grid

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextOverflow
import com.sdds.compose.uikit.CalendarStyle
import com.sdds.compose.uikit.Icon
import com.sdds.compose.uikit.ImageSource
import com.sdds.compose.uikit.PeriodSelectorAlign
import com.sdds.compose.uikit.Text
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
 */
@Composable
internal fun PeriodHeader(
    title: String,
    style: CalendarStyle,
    motion: Motion<CalendarMotionStyle>,
    modifier: Modifier = Modifier,
) {
    val colors = style.colors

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
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PeriodArrow(
                        source = style.prevPeriodIcon,
                        brush = colors.prevPeriodIconColor.getDefaultValue(),
                    )
                    PeriodArrow(
                        source = style.nextPeriodIcon,
                        brush = colors.nextPeriodIconColor.getDefaultValue(),
                    )
                }
            }

            PeriodSelectorAlign.Center -> {
                PeriodArrow(
                    source = style.prevPeriodIcon,
                    brush = colors.prevPeriodIconColor.getDefaultValue(),
                )
                PeriodTitle(
                    title = title,
                    style = style,
                    motion = motion,
                    centered = true,
                    modifier = Modifier.weight(1f),
                )
                PeriodArrow(
                    source = style.nextPeriodIcon,
                    brush = colors.nextPeriodIconColor.getDefaultValue(),
                )
            }
        }
    }
}

/**
 * Заголовок с иконкой переключения типа периода. Иконка стоит сразу за текстом: блок
 * (текст + иконка) целиком прижимается к началу или центрируется, разрыв между ними —
 * [iconsGap].
 */
@Composable
private fun PeriodTitle(
    title: String,
    style: CalendarStyle,
    motion: Motion<CalendarMotionStyle>,
    centered: Boolean,
    modifier: Modifier = Modifier,
) {
    val titleBrush = style.colors.headerTextColor.getBrushAsState(
        context = motion.context,
        motionProperty = motion.style.headerTextColor,
    )
    val periodSelectorBrush = style.colors.periodSelectorIconColor.getDefaultValue()

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (centered) Arrangement.Center else Arrangement.Start,
    ) {
        val textStyle by style.headerTextStyle.getTextStyleAsState(motion.context, motion.style.headerTextStyle)
        Text(
            text = title,
            modifier = Modifier.weight(weight = 1f, fill = false),
            style = textStyle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            brush = { titleBrush.value },
        )
        val periodSelectorIcon = style.periodSelectorIcon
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
    brush: Brush,
    modifier: Modifier = Modifier,
) {
    if (source != null) {
        Icon(
            source = source,
            contentDescription = null,
            modifier = modifier,
            brush = BrushProducer { brush },
        )
    }
}
