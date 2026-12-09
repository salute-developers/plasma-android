package com.sdds.icons.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

public val SddsIcons.MAppOutline24: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    ImageVector.Builder(
        name = "MAppOutline24",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        addPath(
            fill = SolidColor(Color.White),
            pathData = addPathNodes("M 5.75 6.875 v 10.75 l 2.5 -2.5 V 10.25 l 3.125 5.0 h 1.375 l 3.0 -5.0 v 4.875 l 2.5 2.5 V 6.875 H 15.0 l -3.0 5.0 l -2.875 -5.0 H 5.75 Z")
        )
    }.build()
}
