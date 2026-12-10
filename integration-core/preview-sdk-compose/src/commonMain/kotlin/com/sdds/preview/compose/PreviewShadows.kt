package com.sdds.preview.compose

import androidx.compose.ui.unit.DpOffset
import com.sdds.compose.uikit.shadow.ShadowAppearance
import com.sdds.compose.uikit.shadow.ShadowLayer
import com.sdds.preview.contract.PreviewPropertySource
import com.sdds.preview.contract.PreviewPropertyValue

/** Преобразует все слои токена тени в модель UIKit, сохраняя смещение, размытие и распространение. */
public fun PreviewPropertyValue.shadowValue(theme: PreparedComposeTheme): ShadowAppearance? {
    val source = base as? PreviewPropertySource.TokenReference ?: return null
    val layers = theme.shadow(source.tokenId) ?: return null
    return ShadowAppearance(
        layers.map { layer ->
            ShadowLayer(
                color = layer.color,
                offset = DpOffset(layer.offsetX, layer.offsetY),
                spreadRadius = layer.spreadRadius,
                blurRadius = layer.blurRadius,
            )
        },
    )
}
