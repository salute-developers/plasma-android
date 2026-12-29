package com.sdds.icons.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

public val SddsIcons.OneHalfOutline36: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    ImageVector.Builder(
        name = "OneHalfOutline36",
        defaultWidth = 36.dp,
        defaultHeight = 36.dp,
        viewportWidth = 36f,
        viewportHeight = 36f
    ).apply {
        addPath(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.EvenOdd,
            pathData = addPathNodes("M 5.614 8.297 l 2.722 -2.175 v 9.608 H 5.614 v 1.875 h 6.592 V 15.73 H 10.23 V 3.543 H 8.335 L 5.614 5.85 v 2.447 Z")
        )
        addPath(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.EvenOdd,
            pathData = addPathNodes("M 23.045 32.456 h 7.91 v -2.281 h -4.942 l 0.68 -0.695 c 2.935 -2.955 3.947 -4.76 3.947 -7.04 c 0.0 -2.44 -1.31 -4.027 -3.748 -4.047 c -1.642 -0.02 -2.918 0.714 -3.482 1.389 v 2.638 c 0.763 -1.052 1.857 -1.627 3.184 -1.607 c 1.243 0.0 2.006 0.774 2.006 2.142 c 0.0 1.428 -0.746 2.896 -5.555 7.795 v 1.706 Z")
        )
        addPath(
            fill = SolidColor(Color.White),
            pathData = addPathNodes("M 24.442 4.57 c 0.272 -0.481 0.882 -0.65 1.363 -0.379 c 0.48 0.272 0.65 0.882 0.377 1.363 L 11.557 31.429 c -0.271 0.48 -0.881 0.65 -1.362 0.378 c -0.48 -0.272 -0.65 -0.882 -0.378 -1.363 L 24.442 4.57 Z")
        )
    }.build()
}
