package com.sdds.icons.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

public val SddsIcons.MAppOutline16: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    ImageVector.Builder(
        name = "MAppOutline16",
        defaultWidth = 16.dp,
        defaultHeight = 16.dp,
        viewportWidth = 16f,
        viewportHeight = 16f
    ).apply {
        addPath(
            fill = SolidColor(Color.White),
            pathData = addPathNodes("M 3.625 4.412 v 7.526 l 1.75 -1.75 V 6.775 l 2.187 3.5 h 0.963 l 2.1 -3.5 v 3.413 l 1.75 1.75 V 4.412 H 10.1 L 8.0 7.912 l -2.013 -3.5 H 3.625 Z")
        )
    }.build()
}
