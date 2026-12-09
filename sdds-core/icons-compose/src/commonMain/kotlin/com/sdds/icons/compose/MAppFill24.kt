package com.sdds.icons.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

public val SddsIcons.MAppFill24: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    ImageVector.Builder(
        name = "MAppFill24",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        addPath(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.EvenOdd,
            pathData = addPathNodes("M 18.4 2.0 C 20.388 2.0 22.0 3.612 22.0 5.6 v 12.8 c 0.0 1.988 -1.612 3.6 -3.6 3.6 H 5.6 C 3.612 22.0 2.0 20.388 2.0 18.4 V 5.6 C 2.0 3.612 3.612 2.0 5.6 2.0 h 12.8 Z M 5.75 6.875 v 10.75 l 2.5 -2.5 V 10.25 l 3.125 5.0 h 1.375 l 3.0 -5.0 v 4.875 l 2.5 2.5 V 6.875 H 15.0 l -3.0 5.0 l -2.875 -5.0 H 5.75 Z")
        )
    }.build()
}
