// AUTO-GENERATED. DO NOT MODIFY this file.
@file:Suppress(
    "UndocumentedPublicClass",
    "UndocumentedPublicProperty",
    "ktlint:standard:max-line-length",
    "MatchingDeclarationName",
    "CyclomaticComplexMethod",
    "LongMethod",
)

package com.sdds.finai.styles.avatargroup

import androidx.compose.runtime.Composable
import com.sdds.compose.uikit.AvatarGroupStyle
import com.sdds.compose.uikit.AvatarGroupStyleBuilder
import com.sdds.compose.uikit.style.modify
import com.sdds.compose.uikit.style.style
import kotlin.String
import kotlin.Suppress
import kotlin.Unit

/**
 * Вспомогательный объект для описания всех стилей компонента AvatarGroup
 */
public enum class AvatarGroupStyles(
    public val key: String,
) {
    AvatarGroupS("AvatarGroup.S"),
    AvatarGroupM("AvatarGroup.M"),
    AvatarGroupL("AvatarGroup.L"),
    AvatarGroupXxl("AvatarGroup.Xxl"),
    ;

    /**
     * Typed API для подбора стиля avatar-group
     */
    public companion object
}

/**
 * Возможные значения свойства size для avatar-group
 */
public enum class AvatarGroupSize {
    Xxl,
    L,
    M,
    S,
}

/**
 * Возвращает [AvatarGroupStyle] для [AvatarGroupStyles]
 */
@Composable
public fun AvatarGroupStyles.style(modify: @Composable AvatarGroupStyleBuilder.() -> Unit = {}): AvatarGroupStyle {
    val builder = when (this) {
        AvatarGroupStyles.AvatarGroupS -> AvatarGroup.S
        AvatarGroupStyles.AvatarGroupM -> AvatarGroup.M
        AvatarGroupStyles.AvatarGroupL -> AvatarGroup.L
        AvatarGroupStyles.AvatarGroupXxl -> AvatarGroup.Xxl
    }
    return builder.modify(modify).style()
}

/**
 * Возвращает экземпляр [AvatarGroupStyles] для avatar-group
 */
public fun AvatarGroupStyles.Companion.resolve(size: AvatarGroupSize = AvatarGroupSize.S): AvatarGroupStyles = when {
    size == AvatarGroupSize.S -> AvatarGroupStyles.AvatarGroupS
    size == AvatarGroupSize.M -> AvatarGroupStyles.AvatarGroupM
    size == AvatarGroupSize.L -> AvatarGroupStyles.AvatarGroupL
    size == AvatarGroupSize.Xxl -> AvatarGroupStyles.AvatarGroupXxl
    else -> error("Unsupported avatar-group style combination")
}

/**
 * Возвращает [AvatarGroupStyle] для avatar-group
 */
@Composable
public fun AvatarGroupStyles.Companion.style(
    size: AvatarGroupSize = AvatarGroupSize.S,
    modify: @Composable AvatarGroupStyleBuilder.() -> Unit = {},
): AvatarGroupStyle =
    resolve(size).style(modify)
