package com.sdds.icons.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

public val SddsIcons.OneHalfOutline16: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    ImageVector.Builder(
        name = "OneHalfOutline16",
        defaultWidth = 16.dp,
        defaultHeight = 16.dp,
        viewportWidth = 16f,
        viewportHeight = 16f
    ).apply {
        addPath(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.EvenOdd,
            pathData = addPathNodes("M 2.397 3.688 l 1.29 -0.967 v 4.27 h -1.29 v 0.834 h 3.125 V 6.992 H 4.585 V 1.575 H 3.688 L 2.398 2.6 v 1.088 Z")
        )
        addPath(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.EvenOdd,
            pathData = addPathNodes("M 10.214 14.425 h 3.572 v -1.014 h -2.231 l 0.307 -0.308 c 1.325 -1.314 1.782 -2.116 1.782 -3.13 c 0.0 -1.084 -0.592 -1.79 -1.693 -1.798 c -0.74 -0.009 -1.317 0.317 -1.572 0.617 v 1.173 c 0.345 -0.468 0.839 -0.723 1.438 -0.714 c 0.561 0.0 0.906 0.343 0.906 0.952 c 0.0 0.634 -0.337 1.287 -2.509 3.464 v 0.758 Z")
        )
        addPath(
            fill = SolidColor(Color.White),
            pathData = addPathNodes("M 10.815 2.004 c 0.136 -0.24 0.441 -0.325 0.681 -0.19 c 0.24 0.137 0.326 0.442 0.19 0.682 l -6.5 11.5 c -0.136 0.24 -0.441 0.326 -0.682 0.19 c -0.24 -0.136 -0.325 -0.441 -0.19 -0.682 l 6.5 -11.5 Z")
        )
    }.build()
}
