package com.sdds.compose.uikit.motion

import androidx.compose.animation.VectorConverter
import androidx.compose.animation.core.AnimationVector
import androidx.compose.animation.core.TwoWayConverter
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateValue
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.sdds.compose.uikit.interactions.StatefulValue

/**
 * Возвращает `State<Color>` для [StatefulValue] с применением [motionProperty].
 */
@Composable
fun StatefulValue<Color>.getColorAsState(
    context: MotionContext,
    motionProperty: MotionProperty<Color>,
    defaultValue: Color? = null,
): State<Color> {
    if (!isStateful()) return rememberUpdatedState(getDefaultValue())
    val stateSnapshot = context.stateSnapshotProvider.provide(getStates())
    val colorSpace = getValue(stateSnapshot.target).colorSpace
    val typeConverter = remember(colorSpace) { Color.VectorConverter(colorSpace) }
    return getValueAsState(
        context = context,
        motionProperty = motionProperty,
        converter = typeConverter,
        defaultValue = defaultValue,
        stateSnapshot = stateSnapshot,
    )
}

/**
 * Возвращает `State<Dp>` для [StatefulValue] с применением [motionProperty].
 */
@Composable
fun StatefulValue<Dp>.getDpAsState(
    context: MotionContext,
    motionProperty: MotionProperty<Dp>,
    defaultValue: Dp = getDefaultValue(),
): State<Dp> {
    return getValueAsState(
        context = context,
        motionProperty = motionProperty,
        converter = Dp.VectorConverter,
        defaultValue = defaultValue,
    )
}

/**
 * Возвращает `State<Float>` для [StatefulValue] с применением [motionProperty].
 */
@Composable
fun StatefulValue<Float>.getFloatAsState(
    context: MotionContext,
    motionProperty: MotionProperty<Float>,
    defaultValue: Float = getDefaultValue(),
): State<Float> {
    return getValueAsState(
        context = context,
        motionProperty = motionProperty,
        converter = Float.VectorConverter,
        defaultValue = defaultValue,
    )
}

/**
 * Возвращает `State<Int>` для [StatefulValue] с применением [motionProperty].
 */
@Composable
fun StatefulValue<Int>.getIntAsState(
    context: MotionContext,
    motionProperty: MotionProperty<Int>,
    defaultValue: Int = getDefaultValue(),
): State<Int> {
    return getValueAsState(
        context = context,
        motionProperty = motionProperty,
        converter = Int.VectorConverter,
        defaultValue = defaultValue,
    )
}

/**
 * Возвращает `State<Offset>` для [StatefulValue] с применением [motionProperty].
 */
@Composable
fun StatefulValue<Offset>.getOffsetAsState(
    context: MotionContext,
    motionProperty: MotionProperty<Offset>,
    defaultValue: Offset = getDefaultValue(),
): State<Offset> {
    return getValueAsState(
        context = context,
        motionProperty = motionProperty,
        converter = Offset.VectorConverter,
        defaultValue = defaultValue,
    )
}

/**
 * Возвращает `State<IntOffset>` для [StatefulValue] с применением [motionProperty].
 */
@Composable
fun StatefulValue<IntOffset>.getIntOffsetAsState(
    context: MotionContext,
    motionProperty: MotionProperty<IntOffset>,
    defaultValue: IntOffset = getDefaultValue(),
): State<IntOffset> {
    return getValueAsState(
        context = context,
        motionProperty = motionProperty,
        converter = IntOffset.VectorConverter,
        defaultValue = defaultValue,
    )
}

/**
 * Возвращает `State<Size>` для [StatefulValue] с применением [motionProperty].
 */
@Composable
fun StatefulValue<Size>.getSizeAsState(
    context: MotionContext,
    motionProperty: MotionProperty<Size>,
    defaultValue: Size = getDefaultValue(),
): State<Size> {
    return getValueAsState(
        context = context,
        motionProperty = motionProperty,
        converter = Size.VectorConverter,
        defaultValue = defaultValue,
    )
}

/**
 * Возвращает `State<IntSize>` для [StatefulValue] с применением [motionProperty].
 */
@Composable
fun StatefulValue<IntSize>.getIntSizeAsState(
    context: MotionContext,
    motionProperty: MotionProperty<IntSize>,
    defaultValue: IntSize = getDefaultValue(),
): State<IntSize> {
    return getValueAsState(
        context = context,
        motionProperty = motionProperty,
        converter = IntSize.VectorConverter,
        defaultValue = defaultValue,
    )
}

/**
 * Возвращает `State<Rect>` для [StatefulValue] с применением [motionProperty].
 */
@Composable
fun StatefulValue<Rect>.getRectAsState(
    context: MotionContext,
    motionProperty: MotionProperty<Rect>,
    defaultValue: Rect = getDefaultValue(),
): State<Rect> {
    return getValueAsState(
        context = context,
        motionProperty = motionProperty,
        converter = Rect.VectorConverter,
        defaultValue = defaultValue,
    )
}

/**
 * Возвращает единый снимок состояний ([MotionStateSnapshot]) для группы [values],
 * заменяя собой отдельные подписки на каждое значение.
 *
 * Из [values] собирается набор всех состояний, заявленных в их таблицах
 * ([StatefulValue.getStates]), и наблюдатели заводятся только за ними:
 * подписчик на каждый вид интеракций ([InteractiveState]) создаётся лишь если
 * этот вид присутствует в наборе; остальные сворачиваются в константу `false`.
 * Подписка на логические состояния ([SemanticStateSource]) одна и unconditional.
 *
 * Результат обновления — [MotionStateSnapshot.target] (актуальный набор состояний);
 * [MotionStateSnapshot.initial] хранит предыдущий набор и нужен для анимаций перехода.
 * Новый снимок публикуется только при реальном изменении набора состояний.
 *
 * @param values значения, состояния которых нужно наблюдать. Обязательно перечислять
 * здесь ровно те [StatefulValue], которые затем читают через [MotionStateSnapshot.target]:
 * значение, отсутствующее в [values], не защищено его наблюдателями и молча вернёт
 * базовую строку таблицы.
 */
@Composable
fun MotionContext.rememberStateSnapshot(values: List<StatefulValue<*>>): MotionStateSnapshot {
    val observedStates = remember(values) { values.flatMapTo(mutableSetOf()) { it.getStates() } }
    return stateSnapshotProvider.provide(observedStates)
}

@Composable
private fun <T : Any, V : AnimationVector> StatefulValue<T>.animateAsState(
    context: MotionContext,
    motionProperty: TransitionMotionProperty<T>,
    converter: TwoWayConverter<T, V>,
    stateSnapshot: MotionStateSnapshot,
    defaultValue: T? = null,
): State<T> {
    val channel = context.transitionChannel.provide(stateSnapshot)
    return channel.transition.animateValue(
        typeConverter = converter,
        transitionSpec = {
            val segment = motionProperty.resolve(stateSnapshot)
            segment.spec().animationSpec
        },
        label = motionProperty.label.orEmpty(),
    ) { states ->
        getValue(states, defaultValue)
    }
}

@Composable
internal fun <T> StatefulValue<T>.interpolateAsState(
    context: MotionContext,
    motionProperty: InterpolationMotionProperty<T>,
    stateSnapshot: MotionStateSnapshot,
    defaultValue: T? = null,
): State<T> {
    val segment = motionProperty.resolve(stateSnapshot)
    val channel = context.interpolationChannels[segment.channelKey]
        ?.provide(stateSnapshot)
        ?: return rememberUpdatedState(getValue(stateSnapshot.target, defaultValue))
    return remember(this, channel, segment, defaultValue, stateSnapshot) {
        derivedStateOf {
            val interpolationSpec = segment.spec()
            val fraction = channel.fractionProvider().coerceIn(0f, 1f)
            val vector = segment.vector.provide(stateSnapshot)
            val fromValue = getValue(vector.from, defaultValue)
            val toValue = getValue(vector.to, defaultValue)
            interpolationSpec.evaluator.evaluate(fromValue, toValue, fraction)
        }
    }
}

@Composable
internal fun <T : Any, V : AnimationVector> StatefulValue<T>.getValueAsState(
    context: MotionContext,
    motionProperty: MotionProperty<T>,
    converter: TwoWayConverter<T, V>,
    stateSnapshot: MotionStateSnapshot? = null,
    defaultValue: T? = null,
): State<T> {
    if (!isStateful()) return rememberUpdatedState(getDefaultValue())
    val state = stateSnapshot ?: context.stateSnapshotProvider.provide(getStates())
    if (motionProperty.isEmpty) return rememberUpdatedState(getValue(state.target, defaultValue))
    return when (motionProperty) {
        is TransitionMotionProperty -> animateAsState(context, motionProperty, converter, state, defaultValue)
        is InterpolationMotionProperty -> interpolateAsState(context, motionProperty, state, defaultValue)
        else -> rememberUpdatedState(getValue(state.target, defaultValue))
    }
}

@Composable
internal fun <T> StatefulValue<T>.evaluateTransition(
    evaluator: MotionEvaluator<T>,
    context: MotionContext,
    motionProperty: TransitionMotionProperty<T>,
    stateSnapshot: MotionStateSnapshot,
    defaultValue: T?,
): State<T> {
    val segment = motionProperty.resolve(stateSnapshot)
    val from = getValue(stateSnapshot.initial, defaultValue)
    val to = getValue(stateSnapshot.target, defaultValue)
    val channel = context.transitionChannel.provide(stateSnapshot)
    val animatedIndex = channel.transition.animateFloat(
        label = motionProperty.label.orEmpty(),
        transitionSpec = { segment.spec().animationSpec.toFloatAnimationSpec() },
    ) { states ->
        indexOfStateSet(states).toFloat()
    }
    val fromIndex = indexOfStateSet(stateSnapshot.initial).toFloat()
    val toIndex = indexOfStateSet(stateSnapshot.target).toFloat()
    return remember(from, to, animatedIndex, fromIndex, toIndex, evaluator) {
        derivedStateOf {
            val fraction = if (fromIndex == toIndex) {
                1f
            } else {
                ((animatedIndex.value - fromIndex) / (toIndex - fromIndex)).coerceIn(0f, 1f)
            }
            evaluator.evaluate(from, to, fraction)
        }
    }
}

/**
 * Возвращает [PaddingValues], разрешённые из [start], [top], [end], [bottom] для текущего
 * снимка состояний.
 *
 * Значения читаются дискретно по [MotionStateSnapshot.target] и не анимируются. Если падинг
 * описан как [MotionProperty] в стиле движения компонента, используйте [getDpAsState].
 */
@Composable
internal fun resolveStatefulPaddingValues(
    start: StatefulValue<Dp>,
    top: StatefulValue<Dp>,
    end: StatefulValue<Dp>,
    bottom: StatefulValue<Dp>,
    motionContext: MotionContext,
): PaddingValues {
    val values = remember(start, top, end, bottom) {
        listOf(start, top, end, bottom)
    }
    val snapshot = motionContext.rememberStateSnapshot(values)
    return resolveStatefulPaddingValues(start, top, end, bottom, snapshot)
}

/**
 * Возвращает [PaddingValues], разрешённые для готового снимка [snapshot].
 *
 * Применяется, когда компонент читает несколько групп падингов: один [MotionStateSnapshot]
 * на компонент дешевле отдельной подписки на состояния для каждой группы. Все значения,
 * читаемые через [MotionStateSnapshot.target], обязаны входить в список, переданный
 * в [rememberStateSnapshot].
 */
@Composable
internal fun resolveStatefulPaddingValues(
    start: StatefulValue<Dp>,
    top: StatefulValue<Dp>,
    end: StatefulValue<Dp>,
    bottom: StatefulValue<Dp>,
    snapshot: MotionStateSnapshot,
): PaddingValues {
    return remember(snapshot, start, top, end, bottom) {
        PaddingValues(
            start = start.getValue(snapshot.target),
            end = end.getValue(snapshot.target),
            top = top.getValue(snapshot.target),
            bottom = bottom.getValue(snapshot.target),
        )
    }
}
