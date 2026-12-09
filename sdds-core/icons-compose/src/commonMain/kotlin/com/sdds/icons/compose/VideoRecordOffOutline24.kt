package com.sdds.icons.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

public val SddsIcons.VideoRecordOffOutline24: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    ImageVector.Builder(
        name = "VideoRecordOffOutline24",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        addPath(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.EvenOdd,
            pathData = addPathNodes("M 12.0 2.0 C 6.477 2.0 2.0 6.477 2.0 12.0 c 0.0 2.492 0.914 4.767 2.422 6.518 l -1.438 1.437 c -0.137 0.141 -0.213 0.331 -0.212 0.528 c 0.002 0.197 0.08 0.386 0.22 0.525 c 0.14 0.14 0.328 0.218 0.525 0.22 c 0.197 0.001 0.387 -0.075 0.528 -0.212 l 16.97 -16.971 c 0.138 -0.141 0.214 -0.331 0.213 -0.528 c -0.002 -0.197 -0.08 -0.386 -0.22 -0.525 c -0.14 -0.14 -0.328 -0.218 -0.525 -0.22 c -0.197 -0.001 -0.387 0.075 -0.528 0.212 l -1.437 1.438 C 16.767 2.914 14.49 2.0 12.0 2.0 Z m 0.0 1.61 c 2.047 0.0 3.922 0.733 5.379 1.95 l -2.703 2.704 C 13.922 7.724 12.998 7.402 12.0 7.402 c -2.54 0.0 -4.598 2.059 -4.598 4.598 c 0.0 0.998 0.321 1.922 0.862 2.676 L 5.56 17.379 C 4.343 15.922 3.609 14.047 3.609 12.0 c 0.0 -4.634 3.757 -8.39 8.391 -8.39 Z M 20.48 6.7 l -1.173 1.174 C 19.996 9.093 20.39 10.5 20.39 12.0 c 0.0 4.634 -3.757 8.39 -8.391 8.39 c -1.5 0.0 -2.907 -0.394 -4.125 -1.083 L 6.701 20.48 C 8.238 21.442 10.053 22.0 12.0 22.0 c 5.523 0.0 10.0 -4.477 10.0 -10.0 c 0.0 -1.947 -0.557 -3.762 -1.52 -5.299 Z m -4.056 4.057 l -5.666 5.666 c 0.395 0.11 0.81 0.174 1.242 0.174 c 2.54 0.0 4.598 -2.059 4.598 -4.598 c 0.0 -0.431 -0.063 -0.847 -0.174 -1.242 Z")
        )
    }.build()
}
