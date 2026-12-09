package com.sdds.icons.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

public val SddsIcons.ChatOffFill36: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    ImageVector.Builder(
        name = "ChatOffFill36",
        defaultWidth = 36.dp,
        defaultHeight = 36.dp,
        viewportWidth = 36f,
        viewportHeight = 36f
    ).apply {
        addPath(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.EvenOdd,
            pathData = addPathNodes("M 30.143 4.636 c -0.17 0.045 -0.325 0.134 -0.45 0.257 l -5.744 5.745 C 22.13 7.283 18.584 5.0 14.5 5.0 C 8.563 5.0 3.75 9.814 3.75 15.75 c 0.0 0.997 0.136 1.963 0.39 2.88 c 0.262 0.94 0.354 1.814 0.15 2.59 l -0.766 2.91 c -0.415 1.575 1.021 3.01 2.595 2.596 l 2.362 -0.62 l -3.588 3.587 C 4.705 29.882 4.6 30.136 4.6 30.401 c 0.0 0.265 0.105 0.52 0.293 0.707 c 0.187 0.188 0.442 0.293 0.707 0.293 c 0.265 0.0 0.52 -0.105 0.707 -0.293 l 24.8 -24.8 C 31.296 6.12 31.4 5.865 31.4 5.6 c 0.0 -0.265 -0.105 -0.519 -0.292 -0.707 c -0.125 -0.123 -0.28 -0.212 -0.448 -0.258 c -0.17 -0.045 -0.348 -0.045 -0.517 0.0 Z m -1.94 7.404 l -1.415 1.735 c 0.126 0.159 0.226 0.333 0.3 0.523 c 0.073 0.19 0.117 0.386 0.13 0.589 c 0.021 0.316 0.032 0.604 0.032 0.864 c 0.0 3.52 -1.245 6.526 -3.734 9.016 c -2.425 2.424 -5.338 3.668 -8.74 3.731 l -0.15 0.184 c 1.791 1.338 4.013 2.13 6.421 2.13 c 0.997 0.0 1.965 -0.136 2.883 -0.391 c 0.94 -0.261 1.813 -0.353 2.59 -0.149 l 2.908 0.766 c 1.574 0.414 3.01 -1.022 2.595 -2.596 l -0.765 -2.908 c -0.204 -0.776 -0.113 -1.65 0.148 -2.59 c 0.255 -0.918 0.391 -1.886 0.391 -2.883 c 0.0 -3.189 -1.388 -6.053 -3.594 -8.021 Z m -2.98 2.98 L 13.768 26.476 C 14.01 26.491 14.254 26.5 14.5 26.5 c 5.937 0.0 10.75 -4.813 10.75 -10.75 c 0.0 -0.246 -0.011 -0.489 -0.027 -0.73 Z")
        )
    }.build()
}
