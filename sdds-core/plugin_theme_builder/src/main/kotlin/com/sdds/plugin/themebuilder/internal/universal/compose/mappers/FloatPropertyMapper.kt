package com.sdds.plugin.themebuilder.internal.universal.compose.mappers

import com.sdds.plugin.themebuilder.internal.universal.FloatState
import com.sdds.plugin.themebuilder.internal.universal.FloatValue
import com.sdds.plugin.themebuilder.internal.universal.compose.ComposeFloatPropertyMeta
import com.sdds.plugin.themebuilder.internal.universal.compose.ComposeStateEnum

internal class FloatPropertyMapper(
    stateEnums: List<ComposeStateEnum>?,
) : PropertyMapper<Float, ComposeFloatPropertyMeta, FloatState, FloatValue>(stateEnums) {

    override fun getTokenRef(
        value: Float,
        token: FloatValue,
        meta: ComposeFloatPropertyMeta,
        resSuffix: String,
    ): String {
        return "${value}f"
    }
}
