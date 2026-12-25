// AUTO-GENERATED. DO NOT MODIFY this file.
@file:Suppress(
    "UndocumentedPublicClass",
    "UndocumentedPublicProperty",
    "ktlint:standard:max-line-length",
)

package com.sdds.finai.styles.avatargroup

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.sdds.compose.uikit.AvatarGroupStyle
import com.sdds.compose.uikit.AvatarGroupStyleBuilder
import com.sdds.compose.uikit.style.BuilderWrapper
import com.sdds.compose.uikit.style.style
import com.sdds.compose.uikit.style.wrap
import com.sdds.finai.styles.avatar.Avatar
import com.sdds.finai.styles.avatar.L
import com.sdds.finai.styles.avatar.M
import com.sdds.finai.styles.avatar.S
import com.sdds.finai.styles.avatar.Xxl
import kotlin.Suppress
import kotlin.jvm.JvmInline
import kotlin.jvm.JvmName

/**
 * Базовый интерфейс для всех оберток этого стиля
 */
public interface WrapperAvatarGroup : BuilderWrapper<AvatarGroupStyle, AvatarGroupStyleBuilder>

/**
 * Обертка для вариации S
 */
@JvmInline
public value class WrapperAvatarGroupS(
    public override val builder: AvatarGroupStyleBuilder,
) : WrapperAvatarGroup

/**
 * Обертка для вариации M
 */
@JvmInline
public value class WrapperAvatarGroupM(
    public override val builder: AvatarGroupStyleBuilder,
) : WrapperAvatarGroup

/**
 * Обертка для вариации L
 */
@JvmInline
public value class WrapperAvatarGroupL(
    public override val builder: AvatarGroupStyleBuilder,
) : WrapperAvatarGroup

/**
 * Обертка для вариации Xxl
 */
@JvmInline
public value class WrapperAvatarGroupXxl(
    public override val builder: AvatarGroupStyleBuilder,
) : WrapperAvatarGroup

private val AvatarGroupStyleBuilder.invariantProps: AvatarGroupStyleBuilder
    @Composable
    get() = this

public val AvatarGroup.S: WrapperAvatarGroupS
    @Composable
    @JvmName("WrapperAvatarGroupS")
    get() = AvatarGroupStyle.builder(this)
        .invariantProps
        .avatarStyle(Avatar.S.style())
        .dimensionValues {
            itemOffset(16.0.dp)
            itemSpacing(2.0.dp)
        }
        .wrap(::WrapperAvatarGroupS)

public val AvatarGroup.M: WrapperAvatarGroupM
    @Composable
    @JvmName("WrapperAvatarGroupM")
    get() = AvatarGroupStyle.builder(this)
        .invariantProps
        .avatarStyle(Avatar.M.style())
        .dimensionValues {
            itemOffset(24.0.dp)
            itemSpacing(3.0.dp)
        }
        .wrap(::WrapperAvatarGroupM)

public val AvatarGroup.L: WrapperAvatarGroupL
    @Composable
    @JvmName("WrapperAvatarGroupL")
    get() = AvatarGroupStyle.builder(this)
        .invariantProps
        .avatarStyle(Avatar.L.style())
        .dimensionValues {
            itemOffset(32.0.dp)
            itemSpacing(4.0.dp)
        }
        .wrap(::WrapperAvatarGroupL)

public val AvatarGroup.Xxl: WrapperAvatarGroupXxl
    @Composable
    @JvmName("WrapperAvatarGroupXxl")
    get() = AvatarGroupStyle.builder(this)
        .invariantProps
        .avatarStyle(Avatar.Xxl.style())
        .dimensionValues {
            itemOffset(56.0.dp)
            itemSpacing(6.0.dp)
        }
        .wrap(::WrapperAvatarGroupXxl)
