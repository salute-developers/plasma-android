package com.sdds.icons.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

public val SddsIcons.MopFill24: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    ImageVector.Builder(
        name = "MopFill24",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        addPath(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.EvenOdd,
            pathData = addPathNodes("M 20.963 2.057 C 21.053 2.019 21.15 2.0 21.25 2.0 c 0.099 0.0 0.196 0.019 0.287 0.057 c 0.092 0.037 0.174 0.092 0.244 0.162 s 0.126 0.152 0.164 0.243 c 0.037 0.092 0.057 0.19 0.057 0.288 c 0.0 0.099 -0.02 0.196 -0.057 0.288 c -0.038 0.09 -0.094 0.174 -0.164 0.243 l -8.256 8.256 l 0.528 0.527 c 0.173 0.174 0.31 0.381 0.404 0.608 c 0.094 0.226 0.143 0.469 0.143 0.715 c 0.0 0.245 -0.05 0.49 -0.143 0.716 c -0.094 0.227 -0.23 0.434 -0.404 0.608 l -1.385 1.38 c 0.054 0.044 0.109 0.086 0.164 0.126 c 0.502 0.357 1.063 0.584 1.943 0.584 c 0.2 0.0 0.39 0.079 0.53 0.22 c 0.141 0.14 0.22 0.33 0.22 0.53 c 0.0 2.55 -2.497 4.449 -5.375 4.449 H 6.912 c -0.645 0.0 -1.285 -0.128 -1.88 -0.375 c -0.597 -0.247 -1.138 -0.606 -1.595 -1.063 c -0.456 -0.456 -0.815 -0.997 -1.062 -1.593 C 2.128 18.373 2.0 17.733 2.0 17.088 s 0.128 -1.285 0.375 -1.881 c 0.247 -0.596 0.606 -1.138 1.063 -1.594 c 0.456 -0.456 0.997 -0.817 1.593 -1.064 c 0.596 -0.247 1.236 -0.373 1.881 -0.373 c 0.05 0.0 0.097 0.004 0.147 0.006 L 9.29 9.949 c 0.35 -0.35 0.827 -0.547 1.322 -0.547 c 0.495 0.0 0.97 0.197 1.32 0.547 l 0.528 0.528 l 8.258 -8.258 c 0.07 -0.07 0.152 -0.125 0.244 -0.162 Z m -10.09 8.953 c -0.07 -0.07 -0.162 -0.108 -0.26 -0.108 s -0.192 0.039 -0.261 0.108 l -1.53 1.53 c 0.332 0.136 0.633 0.305 0.903 0.497 c 0.717 0.51 1.229 1.148 1.7 1.727 l 0.204 0.246 l 1.363 -1.36 c 0.035 -0.034 0.062 -0.076 0.08 -0.12 c 0.019 -0.046 0.028 -0.095 0.028 -0.143 c 0.0 -0.049 -0.009 -0.096 -0.028 -0.14 c -0.018 -0.046 -0.045 -0.088 -0.08 -0.122 l -1.055 -1.053 l -0.005 -0.004 l -0.004 -0.005 l -1.055 -1.053 Z")
        )
    }.build()
}
