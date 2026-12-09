package com.sdds.icons.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

public val SddsIcons.VideoRecordOffOutline36: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    ImageVector.Builder(
        name = "VideoRecordOffOutline36",
        defaultWidth = 36.dp,
        defaultHeight = 36.dp,
        viewportWidth = 36f,
        viewportHeight = 36f
    ).apply {
        addPath(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.EvenOdd,
            pathData = addPathNodes("M 18.0 3.0 C 9.716 3.0 3.0 9.716 3.0 18.0 c 0.0 3.783 1.403 7.235 3.713 9.873 l -1.82 1.82 C 4.705 29.881 4.6 30.135 4.6 30.4 c 0.0 0.266 0.105 0.52 0.293 0.707 C 5.08 31.295 5.334 31.4 5.6 31.4 c 0.265 0.0 0.52 -0.105 0.707 -0.293 l 24.8 -24.8 C 31.295 6.119 31.4 5.865 31.4 5.6 c 0.0 -0.266 -0.105 -0.52 -0.293 -0.707 C 30.92 4.705 30.666 4.6 30.4 4.6 c -0.265 0.0 -0.52 0.105 -0.707 0.293 l -1.82 1.82 C 25.235 4.403 21.783 3.0 18.0 3.0 Z m 0.0 2.0 c 3.23 0.0 6.182 1.18 8.455 3.13 l -4.402 4.403 C 20.919 11.692 19.52 11.19 18.0 11.19 c -3.761 0.0 -6.81 3.049 -6.81 6.81 c 0.0 1.52 0.503 2.918 1.345 4.05 l -4.404 4.405 C 6.18 24.182 5.0 21.23 5.0 18.0 c 0.0 -7.18 5.82 -13.0 13.0 -13.0 Z m 12.512 4.73 l -1.448 1.448 c 1.226 1.983 1.934 4.32 1.934 6.822 c 0.0 7.18 -5.819 12.998 -12.998 12.998 c -2.502 0.0 -4.84 -0.708 -6.822 -1.934 L 9.73 30.512 c 2.371 1.57 5.213 2.486 8.27 2.486 c 8.284 0.0 14.998 -6.714 14.998 -14.998 c 0.0 -3.057 -0.916 -5.899 -2.486 -8.27 Z m -6.07 6.07 L 15.8 24.442 c 0.69 0.236 1.429 0.37 2.199 0.37 c 3.761 0.0 6.81 -3.05 6.81 -6.811 c 0.0 -0.77 -0.133 -1.509 -0.369 -2.2 Z")
        )
    }.build()
}
