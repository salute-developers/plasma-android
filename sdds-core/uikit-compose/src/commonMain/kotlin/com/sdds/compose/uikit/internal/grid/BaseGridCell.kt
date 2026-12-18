package com.sdds.compose.uikit.internal.grid

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sdds.compose.uikit.CalendarGridStyle
import com.sdds.compose.uikit.GridItemExtraState
import com.sdds.compose.uikit.GridItemRole
import com.sdds.compose.uikit.ProvideTextStyle
import com.sdds.compose.uikit.fs.LocalFocusSelectorSettings
import com.sdds.compose.uikit.fs.focusSelector
import com.sdds.compose.uikit.graphics.LocalIndication
import com.sdds.compose.uikit.graphics.backgroundBrush
import com.sdds.compose.uikit.graphics.maybeShapeable
import com.sdds.compose.uikit.interactions.InteractiveState
import com.sdds.compose.uikit.interactions.getValueAsState
import com.sdds.compose.uikit.interactions.selection
import com.sdds.compose.uikit.interactions.setExclusiveEnum
import com.sdds.compose.uikit.internal.focusselector.drawInnerBorder
import com.sdds.compose.uikit.motion.Motion
import com.sdds.compose.uikit.motion.MotionContext
import com.sdds.compose.uikit.motion.components.calendar.CalendarCellMotionStyle
import com.sdds.compose.uikit.motion.getBrushAsState
import com.sdds.compose.uikit.motion.getTextStyleAsState

/**
 * Базовая ячейка сетки — общее «тело» для календаря и будущих селекторов периодов
 * (месяцы/четверти/годы).
 *
 * Знает только про кликабельность, разрешение фона/формы по состояниям и выбранность.
 * Про содержимое (день, месяц, точки-события и т.п.) не знает ничего: контент и все
 * визуальные значения приходят параметрами сверху — у внутреннего слоя нет собственного
 * стиля (см. design.md, Decision 9).
 *
 * Единственное число, зашитое внутри, — отступ обводки текущего дня: для целых ролей выбора
 * (`Single`, `RangeStart`, `RangeEnd`) кольцо врезается в ячейку на фиксированные 2.dp, а не на
 * толщину обводки, как в остальных случаях. Токена под этот отступ в стиле нет.
 *
 * Состояния ячейки публикуются в [MotionContext.semanticStateSource] и вместе с
 * интеракциями (hover/press/focus из [MotionContext.interactionSource]) участвуют в
 * разрешении параметров стиля:
 * - [GridItemRole] роли выбора (взаимоисключающие);
 * - [GridItemExtraState] — [GridItemExtraState.OutOfPeriod], [GridItemExtraState.Current];
 * - [InteractiveState.Selected] — через [selection], как в остальных компонентах UIKit,
 *   поэтому стиль может задать значение одним `{Selected}` вместо перечисления всех ролей.
 * За счёт правила «наиболее длинного совпавшего набора» стиль может описать, например,
 * фон для `{RangeMiddle, OutOfPeriod}` отдельно от `{RangeMiddle}`.
 *
 * Анимированные переходы (Motion) не входят в ответственность ячейки: публичный
 * компонент, которому они понадобятся, построит и передаст свой
 * [motion] — разрешение значений останется тем же. Motion передаётся на каждую ячейку свой:
 * состояния наведения и выбранности у ячеек независимые, а общий `MotionContext` на всю сетку
 * публиковал бы их в один источник.
 *
 * @param visualState Логическое состояние ячейки: роль в выборе, вне периода, текущее значение.
 * @param style стиль содержащий параметры ячейки календаря
 * @param shape Форма ячейки: ею рисуются фон и indication. Ячейка форму не выбирает — роль
 * знает вызывающий код, он и собирает формы (см. [GridCellShapes]).
 * @param strokeShape Форма обводки текущего дня: рисунок бордера происходит только когда
 * значение текущее, и берётся эта форма. Обычно совпадает с [shape] и отличается для середины
 * диапазона, у которой фон без скруглений, а кольцу нужна внешняя форма.
 * @param onClick Обработчик клика по ячейке.
 * @param modifier Модификатор ячейки (размер/позицию задаёт вызывающий код).
 * @param contentDescription Описание для accessibility (например, полная дата вместо
 * «3»); если `null` или пустое — не задаётся, ячейка озвучивает своё содержимое.
 * @param enabled Доступна ли ячейка для клика; `false` приглушает её так же, как чужой период.
 * @param role Роль ячейки для accessibility.
 * @param motion Объект анимаций этой ячейки; у каждой ячейки он свой.
 * @param content Контент ячейки (номер дня, точки-события и т.д.).
 */
@Composable
internal fun BaseGridCell(
    visualState: GridItemVisualState,
    style: CalendarGridStyle,
    shape: CornerBasedShape,
    strokeShape: CornerBasedShape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    enabled: Boolean = true,
    role: Role = Role.Button,
    motion: Motion<CalendarCellMotionStyle>,
    content: @Composable () -> Unit,
) {
    val semanticStateSource = motion.context.semanticStateSource
    SideEffect {
        semanticStateSource.setExclusiveEnum(visualState.role)
        semanticStateSource.set(GridItemExtraState.OutOfPeriod, visualState.isOutOfPeriod)
        semanticStateSource.set(GridItemExtraState.Current, visualState.isCurrent)
    }
    val description = cellContentDescription(contentDescription)

    val background = style.colors.cellBackground
        .getBrushAsState(motion.context, motion.style.backgroundColor)
    val strokeBrush = style.colors.cellStrokeColor
        .getBrushAsState(motion.context, motion.style.strokeColor)
    val strokeWidth = style.dimensions.cellStrokeWidth
        .getValueAsState(motion.context)
    val cellRole = visualState.role
    val isSelected = cellRole == GridItemRole.Single ||
        cellRole == GridItemRole.RangeStart ||
        cellRole == GridItemRole.RangeEnd
    val strokePadding = if (visualState.isCurrent && isSelected) (-2).dp else null
    val isFocused = motion.context.interactionSource.collectIsFocusedAsState()
    Box(
        modifier = modifier
            .focusSelector(LocalFocusSelectorSettings.current, shape) { isFocused.value }
            .selection(
                selected = visualState.selected,
                semanticStateSource = semanticStateSource,
            )
            .semantics(mergeDescendants = true) {
                this.selected = visualState.selected
                if (description != null) {
                    this.contentDescription = description
                }
            }
            .backgroundBrush(
                brushProducer = { background.value },
                shape = shape,
            )
            .clickable(
                interactionSource = motion.context.interactionSource,
                indication = LocalIndication.current.maybeShapeable(shape),
                enabled = enabled,
                role = role,
                onClick = onClick,
            )
            .drawInnerBorder(
                strokeWidth = strokeWidth,
                strokeColor = { strokeBrush.value },
                shape = strokeShape,
                strokePadding = strokePadding,
                isFocused = { visualState.isCurrent },
            )
            // Флаги разные: чужой период приглушён, но кликабелен (клик листает страницу), а
            // недоступная ячейка приглушена и не кликабельна.
            .alpha(
                if (visualState.isOutOfPeriod || !enabled) style.disabledAlpha else 1.0f,
            ),
        contentAlignment = Alignment.Center,
    ) {
        val textColor = style.colors.cellTextColor
            .getBrushAsState(motion.context, motion.style.textColor)
        val textStyle by style.cellTextStyle
            .getTextStyleAsState(motion.context, motion.style.textStyle)
        ProvideTextStyle(
            value = textStyle,
            brush = { textColor.value },
        ) {
            content()
        }
    }
}

/**
 * Описание ячейки для доступности: пустое означает то же, что и отсутствие.
 *
 * Ячейка сливает потомков, поэтому заданное описание перекрывает номер дня — пропущенная
 * пустая строка оставила бы её вовсе без озвучиваемого текста.
 */
internal fun cellContentDescription(contentDescription: String?): String? =
    contentDescription?.takeIf { it.isNotBlank() }
