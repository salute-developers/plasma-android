package com.sdds.icons.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

public val SddsIcons.MAppFill36: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    ImageVector.Builder(
        name = "MAppFill36",
        defaultWidth = 36.dp,
        defaultHeight = 36.dp,
        viewportWidth = 36f,
        viewportHeight = 36f
    ).apply {
        addPath(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.EvenOdd,
            pathData = addPathNodes("M 27.6 3.0 C 30.582 3.0 33.0 5.418 33.0 8.4 v 19.2 c 0.0 2.982 -2.418 5.4 -5.4 5.4 H 8.4 C 5.418 33.0 3.0 30.582 3.0 27.6 V 8.4 C 3.0 5.418 5.418 3.0 8.4 3.0 h 19.2 Z M 8.625 10.313 v 16.126 l 3.75 -3.75 v -7.314 l 4.686 7.5 h 2.064 l 4.5 -7.5 v 7.314 l 3.75 3.75 V 10.312 H 22.5 l -4.5 7.5 l -4.312 -7.5 H 8.625 Z")
        )
    }.build()
}
