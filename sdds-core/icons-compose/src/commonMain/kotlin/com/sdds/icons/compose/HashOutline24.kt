package com.sdds.icons.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

public val SddsIcons.HashOutline24: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    ImageVector.Builder(
        name = "HashOutline24",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        addPath(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.EvenOdd,
            pathData = addPathNodes("M 15.456 2.629 c 0.412 0.045 0.71 0.415 0.665 0.827 L 15.6 8.25 h 4.275 c 0.414 0.0 0.75 0.336 0.75 0.75 s -0.336 0.75 -0.75 0.75 h -4.438 l -0.489 4.5 h 4.927 c 0.414 0.0 0.75 0.336 0.75 0.75 s -0.336 0.75 -0.75 0.75 h -5.09 l -0.539 4.956 c -0.045 0.412 -0.415 0.71 -0.827 0.665 c -0.412 -0.045 -0.71 -0.415 -0.665 -0.827 l 0.521 -4.794 H 9.91 l -0.539 4.956 c -0.045 0.412 -0.415 0.71 -0.827 0.665 c -0.412 -0.045 -0.71 -0.415 -0.665 -0.827 L 8.4 15.75 H 4.125 c -0.414 0.0 -0.75 -0.336 -0.75 -0.75 s 0.336 -0.75 0.75 -0.75 h 4.438 l 0.489 -4.5 H 4.125 c -0.414 0.0 -0.75 -0.336 -0.75 -0.75 s 0.336 -0.75 0.75 -0.75 h 5.09 l 0.539 -4.956 c 0.045 -0.412 0.415 -0.71 0.827 -0.665 c 0.412 0.045 0.71 0.415 0.665 0.827 L 10.725 8.25 h 3.365 l 0.539 -4.956 c 0.045 -0.412 0.415 -0.71 0.827 -0.665 Z M 10.562 9.75 l -0.489 4.5 h 3.365 l 0.489 -4.5 h -3.365 Z")
        )
    }.build()
}
