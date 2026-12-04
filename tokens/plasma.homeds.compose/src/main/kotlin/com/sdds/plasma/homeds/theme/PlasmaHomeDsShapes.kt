// AUTO-GENERATED. DO NOT MODIFY this file.
@file:Suppress("UndocumentedPublicProperty")

package com.sdds.plasma.homeds.theme

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import com.sdds.plasma.homeds.tokens.RoundShapeTokens
import kotlin.Suppress

/**
 * Формы PlasmaHomeDs
 */
@Immutable
public data class PlasmaHomeDsShapes(
    public val roundCircle: CornerBasedShape = RoundedCornerShape(0),
    /**
     * borderRadius l
     */
    public val roundL: CornerBasedShape = RoundedCornerShape(0),
    /**
     * borderRadius m
     */
    public val roundM: CornerBasedShape = RoundedCornerShape(0),
    /**
     * borderRadius s
     */
    public val roundS: CornerBasedShape = RoundedCornerShape(0),
    /**
     * borderRadius xl
     */
    public val roundXl: CornerBasedShape = RoundedCornerShape(0),
    /**
     * borderRadius xs
     */
    public val roundXs: CornerBasedShape = RoundedCornerShape(0),
    /**
     * borderRadius xxl
     */
    public val roundXxl: CornerBasedShape = RoundedCornerShape(0),
    /**
     * borderRadius xxs
     */
    public val roundXxs: CornerBasedShape = RoundedCornerShape(0),
)

internal val LocalPlasmaHomeDsShapes: ProvidableCompositionLocal<PlasmaHomeDsShapes> =
    staticCompositionLocalOf {
        PlasmaHomeDsShapes()
    }

/**
 * Возвращает [PlasmaHomeDsShapes]
 */
public fun defaultPlasmaHomeDsShapes(): PlasmaHomeDsShapes = PlasmaHomeDsShapes(
    roundCircle = RoundShapeTokens.RoundCircle,
    roundL = RoundShapeTokens.RoundL,
    roundM = RoundShapeTokens.RoundM,
    roundS = RoundShapeTokens.RoundS,
    roundXl = RoundShapeTokens.RoundXl,
    roundXs = RoundShapeTokens.RoundXs,
    roundXxl = RoundShapeTokens.RoundXxl,
    roundXxs = RoundShapeTokens.RoundXxs,
)
