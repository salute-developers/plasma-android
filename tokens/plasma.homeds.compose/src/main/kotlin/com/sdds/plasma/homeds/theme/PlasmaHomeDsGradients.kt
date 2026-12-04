// AUTO-GENERATED. DO NOT MODIFY this file.
@file:Suppress("UndocumentedPublicProperty")

package com.sdds.plasma.homeds.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import com.sdds.compose.uikit.graphics.Gradients
import com.sdds.plasma.homeds.tokens.DarkGradientTokens
import com.sdds.plasma.homeds.tokens.LightGradientTokens
import kotlin.Float
import kotlin.FloatArray
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableMap

/**
 * Градиенты PlasmaHomeDs
 */
@Immutable
public class PlasmaHomeDsGradients(
    private val gradients: Map<String, List<ShaderBrush>>,
) {
    /**
     * Акцентный цвет обводки с градиентом
     */
    public val outlineDefaultAccentGradient: List<ShaderBrush> by gradients

    /**
     * Акцентный цвет обводки с градиентом
     */
    public val outlineDefaultAccentGradientActive: List<ShaderBrush> by gradients

    /**
     * Акцентный цвет обводки с градиентом
     */
    public val outlineDefaultAccentGradientHover: List<ShaderBrush> by gradients

    /**
     * Инвертированный акцентный цвет обводки с градиентом
     */
    public val outlineInverseAccentGradient: List<ShaderBrush> by gradients

    /**
     * Инвертированный акцентный цвет обводки с градиентом
     */
    public val outlineInverseAccentGradientActive: List<ShaderBrush> by gradients

    /**
     * Инвертированный акцентный цвет обводки с градиентом
     */
    public val outlineInverseAccentGradientHover: List<ShaderBrush> by gradients

    /**
     * Акцентный цвет обводки с градиентом на темном фоне
     */
    public val outlineOnDarkAccentGradient: List<ShaderBrush> by gradients

    /**
     * Акцентный цвет обводки с градиентом на темном фоне
     */
    public val outlineOnDarkAccentGradientActive: List<ShaderBrush> by gradients

    /**
     * Акцентный цвет обводки с градиентом на темном фоне
     */
    public val outlineOnDarkAccentGradientHover: List<ShaderBrush> by gradients

    /**
     * Акцентный цвет обводки с градиентом на светлом фоне
     */
    public val outlineOnLightAccentGradient: List<ShaderBrush> by gradients

    /**
     * Акцентный цвет обводки с градиентом на светлом фоне
     */
    public val outlineOnLightAccentGradientActive: List<ShaderBrush> by gradients

    /**
     * Акцентный цвет обводки с градиентом на светлом фоне
     */
    public val outlineOnLightAccentGradientHover: List<ShaderBrush> by gradients

    /**
     * dark overlay default overlayGradientDown
     */
    public val overlayDefaultGradientDown: List<ShaderBrush> by gradients

    /**
     * dark overlay default overlayGradientUp
     */
    public val overlayDefaultGradientUp: List<ShaderBrush> by gradients

    /**
     * dark overlay inverse overlayGradientDown
     */
    public val overlayInverseGradientDown: List<ShaderBrush> by gradients

    /**
     * dark overlay inverse overlayGradientUp
     */
    public val overlayInverseGradientUp: List<ShaderBrush> by gradients

    /**
     * dark overlay onDark overlayGradientDown
     */
    public val overlayOnDarkGradientDown: List<ShaderBrush> by gradients

    /**
     * dark overlay onDark overlayGradientUp
     */
    public val overlayOnDarkGradientUp: List<ShaderBrush> by gradients

    /**
     * dark overlay onLight overlayGradientDown
     */
    public val overlayOnLightGradientDown: List<ShaderBrush> by gradients

    /**
     * dark overlay onLight overlayGradientUp
     */
    public val overlayOnLightGradientUp: List<ShaderBrush> by gradients

    /**
     * Акцентный фон поверхности/контрола с градиентом
     */
    public val surfaceDefaultAccentGradient: List<ShaderBrush> by gradients

    /**
     * Акцентный фон поверхности/контрола с градиентом
     */
    public val surfaceDefaultAccentGradientActive: List<ShaderBrush> by gradients

    /**
     * Акцентный фон поверхности/контрола с градиентом
     */
    public val surfaceDefaultAccentGradientHover: List<ShaderBrush> by gradients

    /**
     * Яркий фон для скелетона
     */
    public val surfaceDefaultSkeletonDeepGradient: List<ShaderBrush> by gradients

    /**
     * Яркий фон для скелетона
     */
    public val surfaceDefaultSkeletonDeepGradientActive: List<ShaderBrush> by gradients

    /**
     * Яркий фон для скелетона
     */
    public val surfaceDefaultSkeletonDeepGradientHover: List<ShaderBrush> by gradients

    /**
     * Фон для скелетона
     */
    public val surfaceDefaultSkeletonGradient: List<ShaderBrush> by gradients

    /**
     * Фон для скелетона
     */
    public val surfaceDefaultSkeletonGradientActive: List<ShaderBrush> by gradients

    /**
     * Фон для скелетона
     */
    public val surfaceDefaultSkeletonGradientHover: List<ShaderBrush> by gradients

    /**
     * Инвертированный акцентный фон поверхности/контрола с градиентом
     */
    public val surfaceInverseAccentGradient: List<ShaderBrush> by gradients

    /**
     * Инвертированный акцентный фон поверхности/контрола с градиентом
     */
    public val surfaceInverseAccentGradientActive: List<ShaderBrush> by gradients

    /**
     * Инвертированный акцентный фон поверхности/контрола с градиентом
     */
    public val surfaceInverseAccentGradientHover: List<ShaderBrush> by gradients

    /**
     * Яркий фон для скелетона
     */
    public val surfaceInverseSkeletonDeepGradient: List<ShaderBrush> by gradients

    /**
     * Яркий фон для скелетона
     */
    public val surfaceInverseSkeletonDeepGradientActive: List<ShaderBrush> by gradients

    /**
     * Яркий фон для скелетона
     */
    public val surfaceInverseSkeletonDeepGradientHover: List<ShaderBrush> by gradients

    /**
     * Фон для скелетона
     */
    public val surfaceInverseSkeletonGradient: List<ShaderBrush> by gradients

    /**
     * Фон для скелетона
     */
    public val surfaceInverseSkeletonGradientActive: List<ShaderBrush> by gradients

    /**
     * Фон для скелетона
     */
    public val surfaceInverseSkeletonGradientHover: List<ShaderBrush> by gradients

    /**
     * Акцентный фон поверхности/контрола с градиентом на темном фоне
     */
    public val surfaceOnDarkAccentGradient: List<ShaderBrush> by gradients

    /**
     * Акцентный фон поверхности/контрола с градиентом на темном фоне
     */
    public val surfaceOnDarkAccentGradientActive: List<ShaderBrush> by gradients

    /**
     * Акцентный фон поверхности/контрола с градиентом на темном фоне
     */
    public val surfaceOnDarkAccentGradientHover: List<ShaderBrush> by gradients

    /**
     * Яркий фон для скелетона
     */
    public val surfaceOnDarkSkeletonDeepGradient: List<ShaderBrush> by gradients

    /**
     * Яркий фон для скелетона
     */
    public val surfaceOnDarkSkeletonDeepGradientActive: List<ShaderBrush> by gradients

    /**
     * Яркий фон для скелетона
     */
    public val surfaceOnDarkSkeletonDeepGradientHover: List<ShaderBrush> by gradients

    /**
     * Фон для скелетона
     */
    public val surfaceOnDarkSkeletonGradient: List<ShaderBrush> by gradients

    /**
     * Фон для скелетона
     */
    public val surfaceOnDarkSkeletonGradientActive: List<ShaderBrush> by gradients

    /**
     * Фон для скелетона
     */
    public val surfaceOnDarkSkeletonGradientHover: List<ShaderBrush> by gradients

    /**
     * Акцентный фон поверхности/контрола с градиентом на светлом фоне
     */
    public val surfaceOnLightAccentGradient: List<ShaderBrush> by gradients

    /**
     * Акцентный фон поверхности/контрола с градиентом на светлом фоне
     */
    public val surfaceOnLightAccentGradientActive: List<ShaderBrush> by gradients

    /**
     * Акцентный фон поверхности/контрола с градиентом на светлом фоне
     */
    public val surfaceOnLightAccentGradientHover: List<ShaderBrush> by gradients

    /**
     * Яркий фон для скелетона
     */
    public val surfaceOnLightSkeletonDeepGradient: List<ShaderBrush> by gradients

    /**
     * Яркий фон для скелетона
     */
    public val surfaceOnLightSkeletonDeepGradientActive: List<ShaderBrush> by gradients

    /**
     * Яркий фон для скелетона
     */
    public val surfaceOnLightSkeletonDeepGradientHover: List<ShaderBrush> by gradients

    /**
     * Фон для скелетона
     */
    public val surfaceOnLightSkeletonGradient: List<ShaderBrush> by gradients

    /**
     * Фон для скелетона
     */
    public val surfaceOnLightSkeletonGradientActive: List<ShaderBrush> by gradients

    /**
     * Фон для скелетона
     */
    public val surfaceOnLightSkeletonGradientHover: List<ShaderBrush> by gradients

    /**
     * Акцентный цвет с градиентом
     */
    public val textDefaultAccentGradient: List<ShaderBrush> by gradients

    /**
     * Акцентный цвет с градиентом
     */
    public val textDefaultAccentGradientActive: List<ShaderBrush> by gradients

    /**
     * Акцентный цвет с градиентом
     */
    public val textDefaultAccentGradientHover: List<ShaderBrush> by gradients

    /**
     * Инвертированный акцентный цвет с градиентом
     */
    public val textInverseAccentGradient: List<ShaderBrush> by gradients

    /**
     * Инвертированный акцентный цвет с градиентом
     */
    public val textInverseAccentGradientActive: List<ShaderBrush> by gradients

    /**
     * Инвертированный акцентный цвет с градиентом
     */
    public val textInverseAccentGradientHover: List<ShaderBrush> by gradients

    /**
     * Акцентный цвет с градиентом на темном фоне
     */
    public val textOnDarkAccentGradient: List<ShaderBrush> by gradients

    /**
     * Акцентный цвет с градиентом на темном фоне
     */
    public val textOnDarkAccentGradientActive: List<ShaderBrush> by gradients

    /**
     * Акцентный цвет с градиентом на темном фоне
     */
    public val textOnDarkAccentGradientHover: List<ShaderBrush> by gradients

    /**
     * Акцентный цвет с градиентом на светлом фоне
     */
    public val textOnLightAccentGradient: List<ShaderBrush> by gradients

    /**
     * Акцентный цвет с градиентом на светлом фоне
     */
    public val textOnLightAccentGradientActive: List<ShaderBrush> by gradients

    /**
     * Акцентный цвет с градиентом на светлом фоне
     */
    public val textOnLightAccentGradientHover: List<ShaderBrush> by gradients

    /**
     * Возвращает копию [PlasmaHomeDsGradients]. Предоставляет возможность переопределять градиенты.
     */
    public fun copy(overrideGradients: GradientOverrideScope.() -> Unit = {}): PlasmaHomeDsGradients {
        val gradientOverrideScope = GradientOverrideScope()
        overrideGradients.invoke(gradientOverrideScope)
        val overrideMap = gradientOverrideScope.overrideMap
        return PlasmaHomeDsGradients(gradients.mapValues { overrideMap[it.key] ?: it.value })
    }

    /**
     * Возвращает копию [PlasmaHomeDsGradients]. Предоставляет возможность переопределять цвета.
     */
    internal fun copyAttrs(overrideGradients: GradientAttrOverrideScope.() -> Unit = {}): PlasmaHomeDsGradients {
        val gradientOverrideScope = GradientAttrOverrideScope()
        overrideGradients.invoke(gradientOverrideScope)
        val overrideMap = gradientOverrideScope.overrideMap
        return PlasmaHomeDsGradients(
            gradients.mapValues {
                gradients[overrideMap[it.key]]
                    ?: it.value
            },
        )
    }
}

/**
 * Скоуп переопределения градиентов
 */
public class GradientOverrideScope {
    private val _overrideMap: MutableMap<String, List<ShaderBrush>> = mutableMapOf()

    internal val overrideMap: Map<String, List<ShaderBrush>>
        get() = _overrideMap.toMap()

    /**
     * Акцентный цвет обводки с градиентом
     */
    public val outlineDefaultAccentGradient: String = "outlineDefaultAccentGradient"

    /**
     * Акцентный цвет обводки с градиентом
     */
    public val outlineDefaultAccentGradientActive: String = "outlineDefaultAccentGradientActive"

    /**
     * Акцентный цвет обводки с градиентом
     */
    public val outlineDefaultAccentGradientHover: String = "outlineDefaultAccentGradientHover"

    /**
     * Инвертированный акцентный цвет обводки с градиентом
     */
    public val outlineInverseAccentGradient: String = "outlineInverseAccentGradient"

    /**
     * Инвертированный акцентный цвет обводки с градиентом
     */
    public val outlineInverseAccentGradientActive: String = "outlineInverseAccentGradientActive"

    /**
     * Инвертированный акцентный цвет обводки с градиентом
     */
    public val outlineInverseAccentGradientHover: String = "outlineInverseAccentGradientHover"

    /**
     * Акцентный цвет обводки с градиентом на темном фоне
     */
    public val outlineOnDarkAccentGradient: String = "outlineOnDarkAccentGradient"

    /**
     * Акцентный цвет обводки с градиентом на темном фоне
     */
    public val outlineOnDarkAccentGradientActive: String = "outlineOnDarkAccentGradientActive"

    /**
     * Акцентный цвет обводки с градиентом на темном фоне
     */
    public val outlineOnDarkAccentGradientHover: String = "outlineOnDarkAccentGradientHover"

    /**
     * Акцентный цвет обводки с градиентом на светлом фоне
     */
    public val outlineOnLightAccentGradient: String = "outlineOnLightAccentGradient"

    /**
     * Акцентный цвет обводки с градиентом на светлом фоне
     */
    public val outlineOnLightAccentGradientActive: String = "outlineOnLightAccentGradientActive"

    /**
     * Акцентный цвет обводки с градиентом на светлом фоне
     */
    public val outlineOnLightAccentGradientHover: String = "outlineOnLightAccentGradientHover"

    /**
     * dark overlay default overlayGradientDown
     */
    public val overlayDefaultGradientDown: String = "overlayDefaultGradientDown"

    /**
     * dark overlay default overlayGradientUp
     */
    public val overlayDefaultGradientUp: String = "overlayDefaultGradientUp"

    /**
     * dark overlay inverse overlayGradientDown
     */
    public val overlayInverseGradientDown: String = "overlayInverseGradientDown"

    /**
     * dark overlay inverse overlayGradientUp
     */
    public val overlayInverseGradientUp: String = "overlayInverseGradientUp"

    /**
     * dark overlay onDark overlayGradientDown
     */
    public val overlayOnDarkGradientDown: String = "overlayOnDarkGradientDown"

    /**
     * dark overlay onDark overlayGradientUp
     */
    public val overlayOnDarkGradientUp: String = "overlayOnDarkGradientUp"

    /**
     * dark overlay onLight overlayGradientDown
     */
    public val overlayOnLightGradientDown: String = "overlayOnLightGradientDown"

    /**
     * dark overlay onLight overlayGradientUp
     */
    public val overlayOnLightGradientUp: String = "overlayOnLightGradientUp"

    /**
     * Акцентный фон поверхности/контрола с градиентом
     */
    public val surfaceDefaultAccentGradient: String = "surfaceDefaultAccentGradient"

    /**
     * Акцентный фон поверхности/контрола с градиентом
     */
    public val surfaceDefaultAccentGradientActive: String = "surfaceDefaultAccentGradientActive"

    /**
     * Акцентный фон поверхности/контрола с градиентом
     */
    public val surfaceDefaultAccentGradientHover: String = "surfaceDefaultAccentGradientHover"

    /**
     * Яркий фон для скелетона
     */
    public val surfaceDefaultSkeletonDeepGradient: String = "surfaceDefaultSkeletonDeepGradient"

    /**
     * Яркий фон для скелетона
     */
    public val surfaceDefaultSkeletonDeepGradientActive: String =
        "surfaceDefaultSkeletonDeepGradientActive"

    /**
     * Яркий фон для скелетона
     */
    public val surfaceDefaultSkeletonDeepGradientHover: String =
        "surfaceDefaultSkeletonDeepGradientHover"

    /**
     * Фон для скелетона
     */
    public val surfaceDefaultSkeletonGradient: String = "surfaceDefaultSkeletonGradient"

    /**
     * Фон для скелетона
     */
    public val surfaceDefaultSkeletonGradientActive: String = "surfaceDefaultSkeletonGradientActive"

    /**
     * Фон для скелетона
     */
    public val surfaceDefaultSkeletonGradientHover: String = "surfaceDefaultSkeletonGradientHover"

    /**
     * Инвертированный акцентный фон поверхности/контрола с градиентом
     */
    public val surfaceInverseAccentGradient: String = "surfaceInverseAccentGradient"

    /**
     * Инвертированный акцентный фон поверхности/контрола с градиентом
     */
    public val surfaceInverseAccentGradientActive: String = "surfaceInverseAccentGradientActive"

    /**
     * Инвертированный акцентный фон поверхности/контрола с градиентом
     */
    public val surfaceInverseAccentGradientHover: String = "surfaceInverseAccentGradientHover"

    /**
     * Яркий фон для скелетона
     */
    public val surfaceInverseSkeletonDeepGradient: String = "surfaceInverseSkeletonDeepGradient"

    /**
     * Яркий фон для скелетона
     */
    public val surfaceInverseSkeletonDeepGradientActive: String =
        "surfaceInverseSkeletonDeepGradientActive"

    /**
     * Яркий фон для скелетона
     */
    public val surfaceInverseSkeletonDeepGradientHover: String =
        "surfaceInverseSkeletonDeepGradientHover"

    /**
     * Фон для скелетона
     */
    public val surfaceInverseSkeletonGradient: String = "surfaceInverseSkeletonGradient"

    /**
     * Фон для скелетона
     */
    public val surfaceInverseSkeletonGradientActive: String = "surfaceInverseSkeletonGradientActive"

    /**
     * Фон для скелетона
     */
    public val surfaceInverseSkeletonGradientHover: String = "surfaceInverseSkeletonGradientHover"

    /**
     * Акцентный фон поверхности/контрола с градиентом на темном фоне
     */
    public val surfaceOnDarkAccentGradient: String = "surfaceOnDarkAccentGradient"

    /**
     * Акцентный фон поверхности/контрола с градиентом на темном фоне
     */
    public val surfaceOnDarkAccentGradientActive: String = "surfaceOnDarkAccentGradientActive"

    /**
     * Акцентный фон поверхности/контрола с градиентом на темном фоне
     */
    public val surfaceOnDarkAccentGradientHover: String = "surfaceOnDarkAccentGradientHover"

    /**
     * Яркий фон для скелетона
     */
    public val surfaceOnDarkSkeletonDeepGradient: String = "surfaceOnDarkSkeletonDeepGradient"

    /**
     * Яркий фон для скелетона
     */
    public val surfaceOnDarkSkeletonDeepGradientActive: String =
        "surfaceOnDarkSkeletonDeepGradientActive"

    /**
     * Яркий фон для скелетона
     */
    public val surfaceOnDarkSkeletonDeepGradientHover: String =
        "surfaceOnDarkSkeletonDeepGradientHover"

    /**
     * Фон для скелетона
     */
    public val surfaceOnDarkSkeletonGradient: String = "surfaceOnDarkSkeletonGradient"

    /**
     * Фон для скелетона
     */
    public val surfaceOnDarkSkeletonGradientActive: String = "surfaceOnDarkSkeletonGradientActive"

    /**
     * Фон для скелетона
     */
    public val surfaceOnDarkSkeletonGradientHover: String = "surfaceOnDarkSkeletonGradientHover"

    /**
     * Акцентный фон поверхности/контрола с градиентом на светлом фоне
     */
    public val surfaceOnLightAccentGradient: String = "surfaceOnLightAccentGradient"

    /**
     * Акцентный фон поверхности/контрола с градиентом на светлом фоне
     */
    public val surfaceOnLightAccentGradientActive: String = "surfaceOnLightAccentGradientActive"

    /**
     * Акцентный фон поверхности/контрола с градиентом на светлом фоне
     */
    public val surfaceOnLightAccentGradientHover: String = "surfaceOnLightAccentGradientHover"

    /**
     * Яркий фон для скелетона
     */
    public val surfaceOnLightSkeletonDeepGradient: String = "surfaceOnLightSkeletonDeepGradient"

    /**
     * Яркий фон для скелетона
     */
    public val surfaceOnLightSkeletonDeepGradientActive: String =
        "surfaceOnLightSkeletonDeepGradientActive"

    /**
     * Яркий фон для скелетона
     */
    public val surfaceOnLightSkeletonDeepGradientHover: String =
        "surfaceOnLightSkeletonDeepGradientHover"

    /**
     * Фон для скелетона
     */
    public val surfaceOnLightSkeletonGradient: String = "surfaceOnLightSkeletonGradient"

    /**
     * Фон для скелетона
     */
    public val surfaceOnLightSkeletonGradientActive: String = "surfaceOnLightSkeletonGradientActive"

    /**
     * Фон для скелетона
     */
    public val surfaceOnLightSkeletonGradientHover: String = "surfaceOnLightSkeletonGradientHover"

    /**
     * Акцентный цвет с градиентом
     */
    public val textDefaultAccentGradient: String = "textDefaultAccentGradient"

    /**
     * Акцентный цвет с градиентом
     */
    public val textDefaultAccentGradientActive: String = "textDefaultAccentGradientActive"

    /**
     * Акцентный цвет с градиентом
     */
    public val textDefaultAccentGradientHover: String = "textDefaultAccentGradientHover"

    /**
     * Инвертированный акцентный цвет с градиентом
     */
    public val textInverseAccentGradient: String = "textInverseAccentGradient"

    /**
     * Инвертированный акцентный цвет с градиентом
     */
    public val textInverseAccentGradientActive: String = "textInverseAccentGradientActive"

    /**
     * Инвертированный акцентный цвет с градиентом
     */
    public val textInverseAccentGradientHover: String = "textInverseAccentGradientHover"

    /**
     * Акцентный цвет с градиентом на темном фоне
     */
    public val textOnDarkAccentGradient: String = "textOnDarkAccentGradient"

    /**
     * Акцентный цвет с градиентом на темном фоне
     */
    public val textOnDarkAccentGradientActive: String = "textOnDarkAccentGradientActive"

    /**
     * Акцентный цвет с градиентом на темном фоне
     */
    public val textOnDarkAccentGradientHover: String = "textOnDarkAccentGradientHover"

    /**
     * Акцентный цвет с градиентом на светлом фоне
     */
    public val textOnLightAccentGradient: String = "textOnLightAccentGradient"

    /**
     * Акцентный цвет с градиентом на светлом фоне
     */
    public val textOnLightAccentGradientActive: String = "textOnLightAccentGradientActive"

    /**
     * Акцентный цвет с градиентом на светлом фоне
     */
    public val textOnLightAccentGradientHover: String = "textOnLightAccentGradientHover"

    /**
     * Переопределяет аттрибут градиента.
     */
    public infix fun String.overrideBy(gradient: List<ShaderBrush>) {
        _overrideMap[this] = gradient
    }
}

/**
 * Скоуп переопределения градиентов
 */
public class GradientAttrOverrideScope {
    private val _overrideMap: MutableMap<String, String> = mutableMapOf()

    internal val overrideMap: Map<String, String>
        get() = _overrideMap.toMap()

    /**
     * Акцентный цвет обводки с градиентом
     */
    public val outlineDefaultAccentGradient: String = "outlineDefaultAccentGradient"

    /**
     * Акцентный цвет обводки с градиентом
     */
    public val outlineDefaultAccentGradientActive: String = "outlineDefaultAccentGradientActive"

    /**
     * Акцентный цвет обводки с градиентом
     */
    public val outlineDefaultAccentGradientHover: String = "outlineDefaultAccentGradientHover"

    /**
     * Инвертированный акцентный цвет обводки с градиентом
     */
    public val outlineInverseAccentGradient: String = "outlineInverseAccentGradient"

    /**
     * Инвертированный акцентный цвет обводки с градиентом
     */
    public val outlineInverseAccentGradientActive: String = "outlineInverseAccentGradientActive"

    /**
     * Инвертированный акцентный цвет обводки с градиентом
     */
    public val outlineInverseAccentGradientHover: String = "outlineInverseAccentGradientHover"

    /**
     * Акцентный цвет обводки с градиентом на темном фоне
     */
    public val outlineOnDarkAccentGradient: String = "outlineOnDarkAccentGradient"

    /**
     * Акцентный цвет обводки с градиентом на темном фоне
     */
    public val outlineOnDarkAccentGradientActive: String = "outlineOnDarkAccentGradientActive"

    /**
     * Акцентный цвет обводки с градиентом на темном фоне
     */
    public val outlineOnDarkAccentGradientHover: String = "outlineOnDarkAccentGradientHover"

    /**
     * Акцентный цвет обводки с градиентом на светлом фоне
     */
    public val outlineOnLightAccentGradient: String = "outlineOnLightAccentGradient"

    /**
     * Акцентный цвет обводки с градиентом на светлом фоне
     */
    public val outlineOnLightAccentGradientActive: String = "outlineOnLightAccentGradientActive"

    /**
     * Акцентный цвет обводки с градиентом на светлом фоне
     */
    public val outlineOnLightAccentGradientHover: String = "outlineOnLightAccentGradientHover"

    /**
     * dark overlay default overlayGradientDown
     */
    public val overlayDefaultGradientDown: String = "overlayDefaultGradientDown"

    /**
     * dark overlay default overlayGradientUp
     */
    public val overlayDefaultGradientUp: String = "overlayDefaultGradientUp"

    /**
     * dark overlay inverse overlayGradientDown
     */
    public val overlayInverseGradientDown: String = "overlayInverseGradientDown"

    /**
     * dark overlay inverse overlayGradientUp
     */
    public val overlayInverseGradientUp: String = "overlayInverseGradientUp"

    /**
     * dark overlay onDark overlayGradientDown
     */
    public val overlayOnDarkGradientDown: String = "overlayOnDarkGradientDown"

    /**
     * dark overlay onDark overlayGradientUp
     */
    public val overlayOnDarkGradientUp: String = "overlayOnDarkGradientUp"

    /**
     * dark overlay onLight overlayGradientDown
     */
    public val overlayOnLightGradientDown: String = "overlayOnLightGradientDown"

    /**
     * dark overlay onLight overlayGradientUp
     */
    public val overlayOnLightGradientUp: String = "overlayOnLightGradientUp"

    /**
     * Акцентный фон поверхности/контрола с градиентом
     */
    public val surfaceDefaultAccentGradient: String = "surfaceDefaultAccentGradient"

    /**
     * Акцентный фон поверхности/контрола с градиентом
     */
    public val surfaceDefaultAccentGradientActive: String = "surfaceDefaultAccentGradientActive"

    /**
     * Акцентный фон поверхности/контрола с градиентом
     */
    public val surfaceDefaultAccentGradientHover: String = "surfaceDefaultAccentGradientHover"

    /**
     * Яркий фон для скелетона
     */
    public val surfaceDefaultSkeletonDeepGradient: String = "surfaceDefaultSkeletonDeepGradient"

    /**
     * Яркий фон для скелетона
     */
    public val surfaceDefaultSkeletonDeepGradientActive: String =
        "surfaceDefaultSkeletonDeepGradientActive"

    /**
     * Яркий фон для скелетона
     */
    public val surfaceDefaultSkeletonDeepGradientHover: String =
        "surfaceDefaultSkeletonDeepGradientHover"

    /**
     * Фон для скелетона
     */
    public val surfaceDefaultSkeletonGradient: String = "surfaceDefaultSkeletonGradient"

    /**
     * Фон для скелетона
     */
    public val surfaceDefaultSkeletonGradientActive: String = "surfaceDefaultSkeletonGradientActive"

    /**
     * Фон для скелетона
     */
    public val surfaceDefaultSkeletonGradientHover: String = "surfaceDefaultSkeletonGradientHover"

    /**
     * Инвертированный акцентный фон поверхности/контрола с градиентом
     */
    public val surfaceInverseAccentGradient: String = "surfaceInverseAccentGradient"

    /**
     * Инвертированный акцентный фон поверхности/контрола с градиентом
     */
    public val surfaceInverseAccentGradientActive: String = "surfaceInverseAccentGradientActive"

    /**
     * Инвертированный акцентный фон поверхности/контрола с градиентом
     */
    public val surfaceInverseAccentGradientHover: String = "surfaceInverseAccentGradientHover"

    /**
     * Яркий фон для скелетона
     */
    public val surfaceInverseSkeletonDeepGradient: String = "surfaceInverseSkeletonDeepGradient"

    /**
     * Яркий фон для скелетона
     */
    public val surfaceInverseSkeletonDeepGradientActive: String =
        "surfaceInverseSkeletonDeepGradientActive"

    /**
     * Яркий фон для скелетона
     */
    public val surfaceInverseSkeletonDeepGradientHover: String =
        "surfaceInverseSkeletonDeepGradientHover"

    /**
     * Фон для скелетона
     */
    public val surfaceInverseSkeletonGradient: String = "surfaceInverseSkeletonGradient"

    /**
     * Фон для скелетона
     */
    public val surfaceInverseSkeletonGradientActive: String = "surfaceInverseSkeletonGradientActive"

    /**
     * Фон для скелетона
     */
    public val surfaceInverseSkeletonGradientHover: String = "surfaceInverseSkeletonGradientHover"

    /**
     * Акцентный фон поверхности/контрола с градиентом на темном фоне
     */
    public val surfaceOnDarkAccentGradient: String = "surfaceOnDarkAccentGradient"

    /**
     * Акцентный фон поверхности/контрола с градиентом на темном фоне
     */
    public val surfaceOnDarkAccentGradientActive: String = "surfaceOnDarkAccentGradientActive"

    /**
     * Акцентный фон поверхности/контрола с градиентом на темном фоне
     */
    public val surfaceOnDarkAccentGradientHover: String = "surfaceOnDarkAccentGradientHover"

    /**
     * Яркий фон для скелетона
     */
    public val surfaceOnDarkSkeletonDeepGradient: String = "surfaceOnDarkSkeletonDeepGradient"

    /**
     * Яркий фон для скелетона
     */
    public val surfaceOnDarkSkeletonDeepGradientActive: String =
        "surfaceOnDarkSkeletonDeepGradientActive"

    /**
     * Яркий фон для скелетона
     */
    public val surfaceOnDarkSkeletonDeepGradientHover: String =
        "surfaceOnDarkSkeletonDeepGradientHover"

    /**
     * Фон для скелетона
     */
    public val surfaceOnDarkSkeletonGradient: String = "surfaceOnDarkSkeletonGradient"

    /**
     * Фон для скелетона
     */
    public val surfaceOnDarkSkeletonGradientActive: String = "surfaceOnDarkSkeletonGradientActive"

    /**
     * Фон для скелетона
     */
    public val surfaceOnDarkSkeletonGradientHover: String = "surfaceOnDarkSkeletonGradientHover"

    /**
     * Акцентный фон поверхности/контрола с градиентом на светлом фоне
     */
    public val surfaceOnLightAccentGradient: String = "surfaceOnLightAccentGradient"

    /**
     * Акцентный фон поверхности/контрола с градиентом на светлом фоне
     */
    public val surfaceOnLightAccentGradientActive: String = "surfaceOnLightAccentGradientActive"

    /**
     * Акцентный фон поверхности/контрола с градиентом на светлом фоне
     */
    public val surfaceOnLightAccentGradientHover: String = "surfaceOnLightAccentGradientHover"

    /**
     * Яркий фон для скелетона
     */
    public val surfaceOnLightSkeletonDeepGradient: String = "surfaceOnLightSkeletonDeepGradient"

    /**
     * Яркий фон для скелетона
     */
    public val surfaceOnLightSkeletonDeepGradientActive: String =
        "surfaceOnLightSkeletonDeepGradientActive"

    /**
     * Яркий фон для скелетона
     */
    public val surfaceOnLightSkeletonDeepGradientHover: String =
        "surfaceOnLightSkeletonDeepGradientHover"

    /**
     * Фон для скелетона
     */
    public val surfaceOnLightSkeletonGradient: String = "surfaceOnLightSkeletonGradient"

    /**
     * Фон для скелетона
     */
    public val surfaceOnLightSkeletonGradientActive: String = "surfaceOnLightSkeletonGradientActive"

    /**
     * Фон для скелетона
     */
    public val surfaceOnLightSkeletonGradientHover: String = "surfaceOnLightSkeletonGradientHover"

    /**
     * Акцентный цвет с градиентом
     */
    public val textDefaultAccentGradient: String = "textDefaultAccentGradient"

    /**
     * Акцентный цвет с градиентом
     */
    public val textDefaultAccentGradientActive: String = "textDefaultAccentGradientActive"

    /**
     * Акцентный цвет с градиентом
     */
    public val textDefaultAccentGradientHover: String = "textDefaultAccentGradientHover"

    /**
     * Инвертированный акцентный цвет с градиентом
     */
    public val textInverseAccentGradient: String = "textInverseAccentGradient"

    /**
     * Инвертированный акцентный цвет с градиентом
     */
    public val textInverseAccentGradientActive: String = "textInverseAccentGradientActive"

    /**
     * Инвертированный акцентный цвет с градиентом
     */
    public val textInverseAccentGradientHover: String = "textInverseAccentGradientHover"

    /**
     * Акцентный цвет с градиентом на темном фоне
     */
    public val textOnDarkAccentGradient: String = "textOnDarkAccentGradient"

    /**
     * Акцентный цвет с градиентом на темном фоне
     */
    public val textOnDarkAccentGradientActive: String = "textOnDarkAccentGradientActive"

    /**
     * Акцентный цвет с градиентом на темном фоне
     */
    public val textOnDarkAccentGradientHover: String = "textOnDarkAccentGradientHover"

    /**
     * Акцентный цвет с градиентом на светлом фоне
     */
    public val textOnLightAccentGradient: String = "textOnLightAccentGradient"

    /**
     * Акцентный цвет с градиентом на светлом фоне
     */
    public val textOnLightAccentGradientActive: String = "textOnLightAccentGradientActive"

    /**
     * Акцентный цвет с градиентом на светлом фоне
     */
    public val textOnLightAccentGradientHover: String = "textOnLightAccentGradientHover"

    /**
     * Переопределяет аттрибут градиента.
     */
    public infix fun String.overrideBy(gradient: String) {
        _overrideMap[this] = gradient
    }
}

internal val LocalPlasmaHomeDsGradients: ProvidableCompositionLocal<PlasmaHomeDsGradients> =
    staticCompositionLocalOf {
        lightPlasmaHomeDsGradients()
    }

private fun MutableMap<String, List<ShaderBrush>>.add(
    attribute: String,
    defaultTokenValue: List<ShaderBrush>,
    overwriteMap: Map<String, List<ShaderBrush>>,
) {
    this[attribute] = overwriteMap[attribute] ?: defaultTokenValue
}

/**
 * Градиенты [PlasmaHomeDsGradients] для светлой темы
 */
@Suppress("LongMethod")
public fun lightPlasmaHomeDsGradients(overrideGradients: GradientOverrideScope.() -> Unit = {}): PlasmaHomeDsGradients {
    val gradientOverrideScope = GradientOverrideScope()
    overrideGradients.invoke(gradientOverrideScope)
    val overwrite = gradientOverrideScope.overrideMap
    val initial = mutableMapOf<String, List<ShaderBrush>>()
    initial.add(
        "outlineDefaultAccentGradient",
        listOf(
            linearGradient(
                LightGradientTokens.OutlineDefaultAccentGradient.colors,
                LightGradientTokens.OutlineDefaultAccentGradient.positions,
                LightGradientTokens.OutlineDefaultAccentGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "outlineDefaultAccentGradientActive",
        listOf(singleColor(LightGradientTokens.OutlineDefaultAccentGradientActive.background)),
        overwrite,
    )
    initial.add(
        "outlineDefaultAccentGradientHover",
        listOf(singleColor(LightGradientTokens.OutlineDefaultAccentGradientHover.background)),
        overwrite,
    )
    initial.add(
        "outlineInverseAccentGradient",
        listOf(
            linearGradient(
                LightGradientTokens.OutlineInverseAccentGradient.colors,
                LightGradientTokens.OutlineInverseAccentGradient.positions,
                LightGradientTokens.OutlineInverseAccentGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "outlineInverseAccentGradientActive",
        listOf(singleColor(LightGradientTokens.OutlineInverseAccentGradientActive.background)),
        overwrite,
    )
    initial.add(
        "outlineInverseAccentGradientHover",
        listOf(singleColor(LightGradientTokens.OutlineInverseAccentGradientHover.background)),
        overwrite,
    )
    initial.add(
        "outlineOnDarkAccentGradient",
        listOf(
            linearGradient(
                LightGradientTokens.OutlineOnDarkAccentGradient.colors,
                LightGradientTokens.OutlineOnDarkAccentGradient.positions,
                LightGradientTokens.OutlineOnDarkAccentGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "outlineOnDarkAccentGradientActive",
        listOf(singleColor(LightGradientTokens.OutlineOnDarkAccentGradientActive.background)),
        overwrite,
    )
    initial.add(
        "outlineOnDarkAccentGradientHover",
        listOf(singleColor(LightGradientTokens.OutlineOnDarkAccentGradientHover.background)),
        overwrite,
    )
    initial.add(
        "outlineOnLightAccentGradient",
        listOf(
            linearGradient(
                LightGradientTokens.OutlineOnLightAccentGradient.colors,
                LightGradientTokens.OutlineOnLightAccentGradient.positions,
                LightGradientTokens.OutlineOnLightAccentGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "outlineOnLightAccentGradientActive",
        listOf(singleColor(LightGradientTokens.OutlineOnLightAccentGradientActive.background)),
        overwrite,
    )
    initial.add(
        "outlineOnLightAccentGradientHover",
        listOf(singleColor(LightGradientTokens.OutlineOnLightAccentGradientHover.background)),
        overwrite,
    )
    initial.add(
        "overlayDefaultGradientDown",
        listOf(
            linearGradient(
                LightGradientTokens.OverlayDefaultGradientDown.colors,
                LightGradientTokens.OverlayDefaultGradientDown.positions,
                LightGradientTokens.OverlayDefaultGradientDown.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "overlayDefaultGradientUp",
        listOf(
            linearGradient(
                LightGradientTokens.OverlayDefaultGradientUp.colors,
                LightGradientTokens.OverlayDefaultGradientUp.positions,
                LightGradientTokens.OverlayDefaultGradientUp.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "overlayInverseGradientDown",
        listOf(
            linearGradient(
                LightGradientTokens.OverlayInverseGradientDown.colors,
                LightGradientTokens.OverlayInverseGradientDown.positions,
                LightGradientTokens.OverlayInverseGradientDown.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "overlayInverseGradientUp",
        listOf(
            linearGradient(
                LightGradientTokens.OverlayInverseGradientUp.colors,
                LightGradientTokens.OverlayInverseGradientUp.positions,
                LightGradientTokens.OverlayInverseGradientUp.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "overlayOnDarkGradientDown",
        listOf(
            linearGradient(
                LightGradientTokens.OverlayOnDarkGradientDown.colors,
                LightGradientTokens.OverlayOnDarkGradientDown.positions,
                LightGradientTokens.OverlayOnDarkGradientDown.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "overlayOnDarkGradientUp",
        listOf(
            linearGradient(
                LightGradientTokens.OverlayOnDarkGradientUp.colors,
                LightGradientTokens.OverlayOnDarkGradientUp.positions,
                LightGradientTokens.OverlayOnDarkGradientUp.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "overlayOnLightGradientDown",
        listOf(
            linearGradient(
                LightGradientTokens.OverlayOnLightGradientDown.colors,
                LightGradientTokens.OverlayOnLightGradientDown.positions,
                LightGradientTokens.OverlayOnLightGradientDown.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "overlayOnLightGradientUp",
        listOf(
            linearGradient(
                LightGradientTokens.OverlayOnLightGradientUp.colors,
                LightGradientTokens.OverlayOnLightGradientUp.positions,
                LightGradientTokens.OverlayOnLightGradientUp.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "surfaceDefaultAccentGradient",
        listOf(
            linearGradient(
                LightGradientTokens.SurfaceDefaultAccentGradient.colors,
                LightGradientTokens.SurfaceDefaultAccentGradient.positions,
                LightGradientTokens.SurfaceDefaultAccentGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "surfaceDefaultAccentGradientActive",
        listOf(singleColor(LightGradientTokens.SurfaceDefaultAccentGradientActive.background)),
        overwrite,
    )
    initial.add(
        "surfaceDefaultAccentGradientHover",
        listOf(singleColor(LightGradientTokens.SurfaceDefaultAccentGradientHover.background)),
        overwrite,
    )
    initial.add(
        "surfaceDefaultSkeletonDeepGradient",
        listOf(
            linearGradient(
                LightGradientTokens.SurfaceDefaultSkeletonDeepGradient.colors,
                LightGradientTokens.SurfaceDefaultSkeletonDeepGradient.positions,
                LightGradientTokens.SurfaceDefaultSkeletonDeepGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "surfaceDefaultSkeletonDeepGradientActive",
        listOf(singleColor(LightGradientTokens.SurfaceDefaultSkeletonDeepGradientActive.background)),
        overwrite,
    )
    initial.add(
        "surfaceDefaultSkeletonDeepGradientHover",
        listOf(singleColor(LightGradientTokens.SurfaceDefaultSkeletonDeepGradientHover.background)),
        overwrite,
    )
    initial.add(
        "surfaceDefaultSkeletonGradient",
        listOf(
            linearGradient(
                LightGradientTokens.SurfaceDefaultSkeletonGradient.colors,
                LightGradientTokens.SurfaceDefaultSkeletonGradient.positions,
                LightGradientTokens.SurfaceDefaultSkeletonGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "surfaceDefaultSkeletonGradientActive",
        listOf(singleColor(LightGradientTokens.SurfaceDefaultSkeletonGradientActive.background)),
        overwrite,
    )
    initial.add(
        "surfaceDefaultSkeletonGradientHover",
        listOf(singleColor(LightGradientTokens.SurfaceDefaultSkeletonGradientHover.background)),
        overwrite,
    )
    initial.add(
        "surfaceInverseAccentGradient",
        listOf(
            linearGradient(
                LightGradientTokens.SurfaceInverseAccentGradient.colors,
                LightGradientTokens.SurfaceInverseAccentGradient.positions,
                LightGradientTokens.SurfaceInverseAccentGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "surfaceInverseAccentGradientActive",
        listOf(singleColor(LightGradientTokens.SurfaceInverseAccentGradientActive.background)),
        overwrite,
    )
    initial.add(
        "surfaceInverseAccentGradientHover",
        listOf(singleColor(LightGradientTokens.SurfaceInverseAccentGradientHover.background)),
        overwrite,
    )
    initial.add(
        "surfaceInverseSkeletonDeepGradient",
        listOf(
            linearGradient(
                LightGradientTokens.SurfaceInverseSkeletonDeepGradient.colors,
                LightGradientTokens.SurfaceInverseSkeletonDeepGradient.positions,
                LightGradientTokens.SurfaceInverseSkeletonDeepGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "surfaceInverseSkeletonDeepGradientActive",
        listOf(singleColor(LightGradientTokens.SurfaceInverseSkeletonDeepGradientActive.background)),
        overwrite,
    )
    initial.add(
        "surfaceInverseSkeletonDeepGradientHover",
        listOf(singleColor(LightGradientTokens.SurfaceInverseSkeletonDeepGradientHover.background)),
        overwrite,
    )
    initial.add(
        "surfaceInverseSkeletonGradient",
        listOf(
            linearGradient(
                LightGradientTokens.SurfaceInverseSkeletonGradient.colors,
                LightGradientTokens.SurfaceInverseSkeletonGradient.positions,
                LightGradientTokens.SurfaceInverseSkeletonGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "surfaceInverseSkeletonGradientActive",
        listOf(singleColor(LightGradientTokens.SurfaceInverseSkeletonGradientActive.background)),
        overwrite,
    )
    initial.add(
        "surfaceInverseSkeletonGradientHover",
        listOf(singleColor(LightGradientTokens.SurfaceInverseSkeletonGradientHover.background)),
        overwrite,
    )
    initial.add(
        "surfaceOnDarkAccentGradient",
        listOf(
            linearGradient(
                LightGradientTokens.SurfaceOnDarkAccentGradient.colors,
                LightGradientTokens.SurfaceOnDarkAccentGradient.positions,
                LightGradientTokens.SurfaceOnDarkAccentGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "surfaceOnDarkAccentGradientActive",
        listOf(singleColor(LightGradientTokens.SurfaceOnDarkAccentGradientActive.background)),
        overwrite,
    )
    initial.add(
        "surfaceOnDarkAccentGradientHover",
        listOf(singleColor(LightGradientTokens.SurfaceOnDarkAccentGradientHover.background)),
        overwrite,
    )
    initial.add(
        "surfaceOnDarkSkeletonDeepGradient",
        listOf(
            linearGradient(
                LightGradientTokens.SurfaceOnDarkSkeletonDeepGradient.colors,
                LightGradientTokens.SurfaceOnDarkSkeletonDeepGradient.positions,
                LightGradientTokens.SurfaceOnDarkSkeletonDeepGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "surfaceOnDarkSkeletonDeepGradientActive",
        listOf(singleColor(LightGradientTokens.SurfaceOnDarkSkeletonDeepGradientActive.background)),
        overwrite,
    )
    initial.add(
        "surfaceOnDarkSkeletonDeepGradientHover",
        listOf(singleColor(LightGradientTokens.SurfaceOnDarkSkeletonDeepGradientHover.background)),
        overwrite,
    )
    initial.add(
        "surfaceOnDarkSkeletonGradient",
        listOf(
            linearGradient(
                LightGradientTokens.SurfaceOnDarkSkeletonGradient.colors,
                LightGradientTokens.SurfaceOnDarkSkeletonGradient.positions,
                LightGradientTokens.SurfaceOnDarkSkeletonGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "surfaceOnDarkSkeletonGradientActive",
        listOf(singleColor(LightGradientTokens.SurfaceOnDarkSkeletonGradientActive.background)),
        overwrite,
    )
    initial.add(
        "surfaceOnDarkSkeletonGradientHover",
        listOf(singleColor(LightGradientTokens.SurfaceOnDarkSkeletonGradientHover.background)),
        overwrite,
    )
    initial.add(
        "surfaceOnLightAccentGradient",
        listOf(
            linearGradient(
                LightGradientTokens.SurfaceOnLightAccentGradient.colors,
                LightGradientTokens.SurfaceOnLightAccentGradient.positions,
                LightGradientTokens.SurfaceOnLightAccentGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "surfaceOnLightAccentGradientActive",
        listOf(singleColor(LightGradientTokens.SurfaceOnLightAccentGradientActive.background)),
        overwrite,
    )
    initial.add(
        "surfaceOnLightAccentGradientHover",
        listOf(singleColor(LightGradientTokens.SurfaceOnLightAccentGradientHover.background)),
        overwrite,
    )
    initial.add(
        "surfaceOnLightSkeletonDeepGradient",
        listOf(
            linearGradient(
                LightGradientTokens.SurfaceOnLightSkeletonDeepGradient.colors,
                LightGradientTokens.SurfaceOnLightSkeletonDeepGradient.positions,
                LightGradientTokens.SurfaceOnLightSkeletonDeepGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "surfaceOnLightSkeletonDeepGradientActive",
        listOf(singleColor(LightGradientTokens.SurfaceOnLightSkeletonDeepGradientActive.background)),
        overwrite,
    )
    initial.add(
        "surfaceOnLightSkeletonDeepGradientHover",
        listOf(singleColor(LightGradientTokens.SurfaceOnLightSkeletonDeepGradientHover.background)),
        overwrite,
    )
    initial.add(
        "surfaceOnLightSkeletonGradient",
        listOf(
            linearGradient(
                LightGradientTokens.SurfaceOnLightSkeletonGradient.colors,
                LightGradientTokens.SurfaceOnLightSkeletonGradient.positions,
                LightGradientTokens.SurfaceOnLightSkeletonGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "surfaceOnLightSkeletonGradientActive",
        listOf(singleColor(LightGradientTokens.SurfaceOnLightSkeletonGradientActive.background)),
        overwrite,
    )
    initial.add(
        "surfaceOnLightSkeletonGradientHover",
        listOf(singleColor(LightGradientTokens.SurfaceOnLightSkeletonGradientHover.background)),
        overwrite,
    )
    initial.add(
        "textDefaultAccentGradient",
        listOf(
            linearGradient(
                LightGradientTokens.TextDefaultAccentGradient.colors,
                LightGradientTokens.TextDefaultAccentGradient.positions,
                LightGradientTokens.TextDefaultAccentGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "textDefaultAccentGradientActive",
        listOf(singleColor(LightGradientTokens.TextDefaultAccentGradientActive.background)),
        overwrite,
    )
    initial.add(
        "textDefaultAccentGradientHover",
        listOf(singleColor(LightGradientTokens.TextDefaultAccentGradientHover.background)),
        overwrite,
    )
    initial.add(
        "textInverseAccentGradient",
        listOf(
            linearGradient(
                LightGradientTokens.TextInverseAccentGradient.colors,
                LightGradientTokens.TextInverseAccentGradient.positions,
                LightGradientTokens.TextInverseAccentGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "textInverseAccentGradientActive",
        listOf(singleColor(LightGradientTokens.TextInverseAccentGradientActive.background)),
        overwrite,
    )
    initial.add(
        "textInverseAccentGradientHover",
        listOf(singleColor(LightGradientTokens.TextInverseAccentGradientHover.background)),
        overwrite,
    )
    initial.add(
        "textOnDarkAccentGradient",
        listOf(
            linearGradient(
                LightGradientTokens.TextOnDarkAccentGradient.colors,
                LightGradientTokens.TextOnDarkAccentGradient.positions,
                LightGradientTokens.TextOnDarkAccentGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "textOnDarkAccentGradientActive",
        listOf(singleColor(LightGradientTokens.TextOnDarkAccentGradientActive.background)),
        overwrite,
    )
    initial.add(
        "textOnDarkAccentGradientHover",
        listOf(singleColor(LightGradientTokens.TextOnDarkAccentGradientHover.background)),
        overwrite,
    )
    initial.add(
        "textOnLightAccentGradient",
        listOf(
            linearGradient(
                LightGradientTokens.TextOnLightAccentGradient.colors,
                LightGradientTokens.TextOnLightAccentGradient.positions,
                LightGradientTokens.TextOnLightAccentGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "textOnLightAccentGradientActive",
        listOf(singleColor(LightGradientTokens.TextOnLightAccentGradientActive.background)),
        overwrite,
    )
    initial.add(
        "textOnLightAccentGradientHover",
        listOf(singleColor(LightGradientTokens.TextOnLightAccentGradientHover.background)),
        overwrite,
    )
    return PlasmaHomeDsGradients(initial)
}

/**
 * Градиенты [PlasmaHomeDsGradients] для темной темы
 */
@Suppress("LongMethod")
public fun darkPlasmaHomeDsGradients(overrideGradients: GradientOverrideScope.() -> Unit = {}): PlasmaHomeDsGradients {
    val gradientOverrideScope = GradientOverrideScope()
    overrideGradients.invoke(gradientOverrideScope)
    val overwrite = gradientOverrideScope.overrideMap
    val initial = mutableMapOf<String, List<ShaderBrush>>()
    initial.add(
        "outlineDefaultAccentGradient",
        listOf(
            linearGradient(
                DarkGradientTokens.OutlineDefaultAccentGradient.colors,
                DarkGradientTokens.OutlineDefaultAccentGradient.positions,
                DarkGradientTokens.OutlineDefaultAccentGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "outlineDefaultAccentGradientActive",
        listOf(singleColor(DarkGradientTokens.OutlineDefaultAccentGradientActive.background)),
        overwrite,
    )
    initial.add(
        "outlineDefaultAccentGradientHover",
        listOf(singleColor(DarkGradientTokens.OutlineDefaultAccentGradientHover.background)),
        overwrite,
    )
    initial.add(
        "outlineInverseAccentGradient",
        listOf(
            linearGradient(
                DarkGradientTokens.OutlineInverseAccentGradient.colors,
                DarkGradientTokens.OutlineInverseAccentGradient.positions,
                DarkGradientTokens.OutlineInverseAccentGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "outlineInverseAccentGradientActive",
        listOf(singleColor(DarkGradientTokens.OutlineInverseAccentGradientActive.background)),
        overwrite,
    )
    initial.add(
        "outlineInverseAccentGradientHover",
        listOf(singleColor(DarkGradientTokens.OutlineInverseAccentGradientHover.background)),
        overwrite,
    )
    initial.add(
        "outlineOnDarkAccentGradient",
        listOf(
            linearGradient(
                DarkGradientTokens.OutlineOnDarkAccentGradient.colors,
                DarkGradientTokens.OutlineOnDarkAccentGradient.positions,
                DarkGradientTokens.OutlineOnDarkAccentGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "outlineOnDarkAccentGradientActive",
        listOf(singleColor(DarkGradientTokens.OutlineOnDarkAccentGradientActive.background)),
        overwrite,
    )
    initial.add(
        "outlineOnDarkAccentGradientHover",
        listOf(singleColor(DarkGradientTokens.OutlineOnDarkAccentGradientHover.background)),
        overwrite,
    )
    initial.add(
        "outlineOnLightAccentGradient",
        listOf(
            linearGradient(
                DarkGradientTokens.OutlineOnLightAccentGradient.colors,
                DarkGradientTokens.OutlineOnLightAccentGradient.positions,
                DarkGradientTokens.OutlineOnLightAccentGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "outlineOnLightAccentGradientActive",
        listOf(singleColor(DarkGradientTokens.OutlineOnLightAccentGradientActive.background)),
        overwrite,
    )
    initial.add(
        "outlineOnLightAccentGradientHover",
        listOf(singleColor(DarkGradientTokens.OutlineOnLightAccentGradientHover.background)),
        overwrite,
    )
    initial.add(
        "overlayDefaultGradientDown",
        listOf(
            linearGradient(
                DarkGradientTokens.OverlayDefaultGradientDown.colors,
                DarkGradientTokens.OverlayDefaultGradientDown.positions,
                DarkGradientTokens.OverlayDefaultGradientDown.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "overlayDefaultGradientUp",
        listOf(
            linearGradient(
                DarkGradientTokens.OverlayDefaultGradientUp.colors,
                DarkGradientTokens.OverlayDefaultGradientUp.positions,
                DarkGradientTokens.OverlayDefaultGradientUp.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "overlayInverseGradientDown",
        listOf(
            linearGradient(
                DarkGradientTokens.OverlayInverseGradientDown.colors,
                DarkGradientTokens.OverlayInverseGradientDown.positions,
                DarkGradientTokens.OverlayInverseGradientDown.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "overlayInverseGradientUp",
        listOf(
            linearGradient(
                DarkGradientTokens.OverlayInverseGradientUp.colors,
                DarkGradientTokens.OverlayInverseGradientUp.positions,
                DarkGradientTokens.OverlayInverseGradientUp.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "overlayOnDarkGradientDown",
        listOf(
            linearGradient(
                DarkGradientTokens.OverlayOnDarkGradientDown.colors,
                DarkGradientTokens.OverlayOnDarkGradientDown.positions,
                DarkGradientTokens.OverlayOnDarkGradientDown.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "overlayOnDarkGradientUp",
        listOf(
            linearGradient(
                DarkGradientTokens.OverlayOnDarkGradientUp.colors,
                DarkGradientTokens.OverlayOnDarkGradientUp.positions,
                DarkGradientTokens.OverlayOnDarkGradientUp.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "overlayOnLightGradientDown",
        listOf(
            linearGradient(
                DarkGradientTokens.OverlayOnLightGradientDown.colors,
                DarkGradientTokens.OverlayOnLightGradientDown.positions,
                DarkGradientTokens.OverlayOnLightGradientDown.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "overlayOnLightGradientUp",
        listOf(
            linearGradient(
                DarkGradientTokens.OverlayOnLightGradientUp.colors,
                DarkGradientTokens.OverlayOnLightGradientUp.positions,
                DarkGradientTokens.OverlayOnLightGradientUp.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "surfaceDefaultAccentGradient",
        listOf(
            linearGradient(
                DarkGradientTokens.SurfaceDefaultAccentGradient.colors,
                DarkGradientTokens.SurfaceDefaultAccentGradient.positions,
                DarkGradientTokens.SurfaceDefaultAccentGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "surfaceDefaultAccentGradientActive",
        listOf(singleColor(DarkGradientTokens.SurfaceDefaultAccentGradientActive.background)),
        overwrite,
    )
    initial.add(
        "surfaceDefaultAccentGradientHover",
        listOf(singleColor(DarkGradientTokens.SurfaceDefaultAccentGradientHover.background)),
        overwrite,
    )
    initial.add(
        "surfaceDefaultSkeletonDeepGradient",
        listOf(
            linearGradient(
                DarkGradientTokens.SurfaceDefaultSkeletonDeepGradient.colors,
                DarkGradientTokens.SurfaceDefaultSkeletonDeepGradient.positions,
                DarkGradientTokens.SurfaceDefaultSkeletonDeepGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "surfaceDefaultSkeletonDeepGradientActive",
        listOf(singleColor(DarkGradientTokens.SurfaceDefaultSkeletonDeepGradientActive.background)),
        overwrite,
    )
    initial.add(
        "surfaceDefaultSkeletonDeepGradientHover",
        listOf(singleColor(DarkGradientTokens.SurfaceDefaultSkeletonDeepGradientHover.background)),
        overwrite,
    )
    initial.add(
        "surfaceDefaultSkeletonGradient",
        listOf(
            linearGradient(
                DarkGradientTokens.SurfaceDefaultSkeletonGradient.colors,
                DarkGradientTokens.SurfaceDefaultSkeletonGradient.positions,
                DarkGradientTokens.SurfaceDefaultSkeletonGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "surfaceDefaultSkeletonGradientActive",
        listOf(singleColor(DarkGradientTokens.SurfaceDefaultSkeletonGradientActive.background)),
        overwrite,
    )
    initial.add(
        "surfaceDefaultSkeletonGradientHover",
        listOf(singleColor(DarkGradientTokens.SurfaceDefaultSkeletonGradientHover.background)),
        overwrite,
    )
    initial.add(
        "surfaceInverseAccentGradient",
        listOf(
            linearGradient(
                DarkGradientTokens.SurfaceInverseAccentGradient.colors,
                DarkGradientTokens.SurfaceInverseAccentGradient.positions,
                DarkGradientTokens.SurfaceInverseAccentGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "surfaceInverseAccentGradientActive",
        listOf(singleColor(DarkGradientTokens.SurfaceInverseAccentGradientActive.background)),
        overwrite,
    )
    initial.add(
        "surfaceInverseAccentGradientHover",
        listOf(singleColor(DarkGradientTokens.SurfaceInverseAccentGradientHover.background)),
        overwrite,
    )
    initial.add(
        "surfaceInverseSkeletonDeepGradient",
        listOf(
            linearGradient(
                DarkGradientTokens.SurfaceInverseSkeletonDeepGradient.colors,
                DarkGradientTokens.SurfaceInverseSkeletonDeepGradient.positions,
                DarkGradientTokens.SurfaceInverseSkeletonDeepGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "surfaceInverseSkeletonDeepGradientActive",
        listOf(singleColor(DarkGradientTokens.SurfaceInverseSkeletonDeepGradientActive.background)),
        overwrite,
    )
    initial.add(
        "surfaceInverseSkeletonDeepGradientHover",
        listOf(singleColor(DarkGradientTokens.SurfaceInverseSkeletonDeepGradientHover.background)),
        overwrite,
    )
    initial.add(
        "surfaceInverseSkeletonGradient",
        listOf(
            linearGradient(
                DarkGradientTokens.SurfaceInverseSkeletonGradient.colors,
                DarkGradientTokens.SurfaceInverseSkeletonGradient.positions,
                DarkGradientTokens.SurfaceInverseSkeletonGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "surfaceInverseSkeletonGradientActive",
        listOf(singleColor(DarkGradientTokens.SurfaceInverseSkeletonGradientActive.background)),
        overwrite,
    )
    initial.add(
        "surfaceInverseSkeletonGradientHover",
        listOf(singleColor(DarkGradientTokens.SurfaceInverseSkeletonGradientHover.background)),
        overwrite,
    )
    initial.add(
        "surfaceOnDarkAccentGradient",
        listOf(
            linearGradient(
                DarkGradientTokens.SurfaceOnDarkAccentGradient.colors,
                DarkGradientTokens.SurfaceOnDarkAccentGradient.positions,
                DarkGradientTokens.SurfaceOnDarkAccentGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "surfaceOnDarkAccentGradientActive",
        listOf(singleColor(DarkGradientTokens.SurfaceOnDarkAccentGradientActive.background)),
        overwrite,
    )
    initial.add(
        "surfaceOnDarkAccentGradientHover",
        listOf(singleColor(DarkGradientTokens.SurfaceOnDarkAccentGradientHover.background)),
        overwrite,
    )
    initial.add(
        "surfaceOnDarkSkeletonDeepGradient",
        listOf(
            linearGradient(
                DarkGradientTokens.SurfaceOnDarkSkeletonDeepGradient.colors,
                DarkGradientTokens.SurfaceOnDarkSkeletonDeepGradient.positions,
                DarkGradientTokens.SurfaceOnDarkSkeletonDeepGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "surfaceOnDarkSkeletonDeepGradientActive",
        listOf(singleColor(DarkGradientTokens.SurfaceOnDarkSkeletonDeepGradientActive.background)),
        overwrite,
    )
    initial.add(
        "surfaceOnDarkSkeletonDeepGradientHover",
        listOf(singleColor(DarkGradientTokens.SurfaceOnDarkSkeletonDeepGradientHover.background)),
        overwrite,
    )
    initial.add(
        "surfaceOnDarkSkeletonGradient",
        listOf(
            linearGradient(
                DarkGradientTokens.SurfaceOnDarkSkeletonGradient.colors,
                DarkGradientTokens.SurfaceOnDarkSkeletonGradient.positions,
                DarkGradientTokens.SurfaceOnDarkSkeletonGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "surfaceOnDarkSkeletonGradientActive",
        listOf(singleColor(DarkGradientTokens.SurfaceOnDarkSkeletonGradientActive.background)),
        overwrite,
    )
    initial.add(
        "surfaceOnDarkSkeletonGradientHover",
        listOf(singleColor(DarkGradientTokens.SurfaceOnDarkSkeletonGradientHover.background)),
        overwrite,
    )
    initial.add(
        "surfaceOnLightAccentGradient",
        listOf(
            linearGradient(
                DarkGradientTokens.SurfaceOnLightAccentGradient.colors,
                DarkGradientTokens.SurfaceOnLightAccentGradient.positions,
                DarkGradientTokens.SurfaceOnLightAccentGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "surfaceOnLightAccentGradientActive",
        listOf(singleColor(DarkGradientTokens.SurfaceOnLightAccentGradientActive.background)),
        overwrite,
    )
    initial.add(
        "surfaceOnLightAccentGradientHover",
        listOf(singleColor(DarkGradientTokens.SurfaceOnLightAccentGradientHover.background)),
        overwrite,
    )
    initial.add(
        "surfaceOnLightSkeletonDeepGradient",
        listOf(
            linearGradient(
                DarkGradientTokens.SurfaceOnLightSkeletonDeepGradient.colors,
                DarkGradientTokens.SurfaceOnLightSkeletonDeepGradient.positions,
                DarkGradientTokens.SurfaceOnLightSkeletonDeepGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "surfaceOnLightSkeletonDeepGradientActive",
        listOf(singleColor(DarkGradientTokens.SurfaceOnLightSkeletonDeepGradientActive.background)),
        overwrite,
    )
    initial.add(
        "surfaceOnLightSkeletonDeepGradientHover",
        listOf(singleColor(DarkGradientTokens.SurfaceOnLightSkeletonDeepGradientHover.background)),
        overwrite,
    )
    initial.add(
        "surfaceOnLightSkeletonGradient",
        listOf(
            linearGradient(
                DarkGradientTokens.SurfaceOnLightSkeletonGradient.colors,
                DarkGradientTokens.SurfaceOnLightSkeletonGradient.positions,
                DarkGradientTokens.SurfaceOnLightSkeletonGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "surfaceOnLightSkeletonGradientActive",
        listOf(singleColor(DarkGradientTokens.SurfaceOnLightSkeletonGradientActive.background)),
        overwrite,
    )
    initial.add(
        "surfaceOnLightSkeletonGradientHover",
        listOf(singleColor(DarkGradientTokens.SurfaceOnLightSkeletonGradientHover.background)),
        overwrite,
    )
    initial.add(
        "textDefaultAccentGradient",
        listOf(
            linearGradient(
                DarkGradientTokens.TextDefaultAccentGradient.colors,
                DarkGradientTokens.TextDefaultAccentGradient.positions,
                DarkGradientTokens.TextDefaultAccentGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "textDefaultAccentGradientActive",
        listOf(singleColor(DarkGradientTokens.TextDefaultAccentGradientActive.background)),
        overwrite,
    )
    initial.add(
        "textDefaultAccentGradientHover",
        listOf(singleColor(DarkGradientTokens.TextDefaultAccentGradientHover.background)),
        overwrite,
    )
    initial.add(
        "textInverseAccentGradient",
        listOf(
            linearGradient(
                DarkGradientTokens.TextInverseAccentGradient.colors,
                DarkGradientTokens.TextInverseAccentGradient.positions,
                DarkGradientTokens.TextInverseAccentGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "textInverseAccentGradientActive",
        listOf(singleColor(DarkGradientTokens.TextInverseAccentGradientActive.background)),
        overwrite,
    )
    initial.add(
        "textInverseAccentGradientHover",
        listOf(singleColor(DarkGradientTokens.TextInverseAccentGradientHover.background)),
        overwrite,
    )
    initial.add(
        "textOnDarkAccentGradient",
        listOf(
            linearGradient(
                DarkGradientTokens.TextOnDarkAccentGradient.colors,
                DarkGradientTokens.TextOnDarkAccentGradient.positions,
                DarkGradientTokens.TextOnDarkAccentGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "textOnDarkAccentGradientActive",
        listOf(singleColor(DarkGradientTokens.TextOnDarkAccentGradientActive.background)),
        overwrite,
    )
    initial.add(
        "textOnDarkAccentGradientHover",
        listOf(singleColor(DarkGradientTokens.TextOnDarkAccentGradientHover.background)),
        overwrite,
    )
    initial.add(
        "textOnLightAccentGradient",
        listOf(
            linearGradient(
                DarkGradientTokens.TextOnLightAccentGradient.colors,
                DarkGradientTokens.TextOnLightAccentGradient.positions,
                DarkGradientTokens.TextOnLightAccentGradient.angle,
            ),
        ),
        overwrite,
    )
    initial.add(
        "textOnLightAccentGradientActive",
        listOf(singleColor(DarkGradientTokens.TextOnLightAccentGradientActive.background)),
        overwrite,
    )
    initial.add(
        "textOnLightAccentGradientHover",
        listOf(singleColor(DarkGradientTokens.TextOnLightAccentGradientHover.background)),
        overwrite,
    )
    return PlasmaHomeDsGradients(initial)
}

internal fun linearGradient(
    colors: List<Color>,
    positions: FloatArray,
    angle: Float = 0f,
    startPoint: Offset? = null,
    endPoint: Offset? = null,
): ShaderBrush = Gradients.Linear(colors, positions.toList(), angle, startPoint, endPoint)

internal fun radialGradient(
    colors: List<Color>,
    positions: FloatArray,
    radius: Float,
    centerX: Float,
    centerY: Float,
): ShaderBrush = Gradients.Radial(colors, positions.toList(), radius, centerX, centerY)

internal fun sweepGradient(
    colors: List<Color>,
    positions: FloatArray,
    centerX: Float,
    centerY: Float,
): ShaderBrush = Gradients.Sweep(colors, positions.toList(), centerX, centerY)

internal fun singleColor(color: Color): ShaderBrush = Gradients.Linear(
    listOf(color, color),
    listOf(0f, 1f),
)

/**
 * Модификатор, позволяющий применить композитный градиент.
 */
@Composable
public fun Modifier.compositeGradient(brushes: List<Brush>): Modifier = this then
    Modifier.drawBehind { brushes.forEach(::drawRect) }
