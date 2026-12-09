package com.sdds.icons.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

public val SddsIcons.ToothbrushFill24: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    ImageVector.Builder(
        name = "ToothbrushFill24",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        addPath(
            fill = SolidColor(Color.White),
            pathData = addPathNodes("M 17.492 2.0 c -0.365 0.008 -0.726 0.094 -1.059 0.252 c -0.443 0.211 -0.82 0.543 -1.082 0.96 c -0.168 0.265 -0.193 0.584 -0.255 0.89 c -0.44 0.116 -0.908 0.184 -1.235 0.511 c -0.34 0.34 -0.401 0.802 -0.514 1.24 c -0.325 0.068 -0.664 0.1 -0.943 0.286 c -0.427 0.285 -0.758 0.69 -0.955 1.166 c -0.197 0.475 -0.249 1.0 -0.148 1.504 c 0.1 0.504 0.347 0.964 0.71 1.328 v 0.002 l 1.233 1.232 c -0.506 0.345 -1.024 0.605 -1.58 0.883 c -0.925 0.463 -1.957 0.977 -2.97 1.99 L 2.218 20.72 c -0.07 0.07 -0.126 0.152 -0.164 0.243 c -0.037 0.092 -0.057 0.19 -0.057 0.288 c 0.0 0.099 0.02 0.197 0.057 0.288 c 0.038 0.09 0.094 0.174 0.164 0.243 c 0.07 0.07 0.152 0.126 0.243 0.164 c 0.091 0.038 0.19 0.057 0.288 0.057 c 0.099 0.0 0.196 -0.02 0.288 -0.057 c 0.09 -0.038 0.173 -0.094 0.243 -0.164 l 6.475 -6.474 c 0.836 -0.837 1.655 -1.249 2.58 -1.711 c 0.763 -0.382 1.6 -0.803 2.437 -1.506 c 0.054 -0.028 0.105 -0.062 0.15 -0.102 l 6.856 -6.857 c 0.07 -0.07 0.126 -0.152 0.163 -0.244 C 21.98 4.797 22.0 4.698 22.0 4.6 c 0.0 -0.099 -0.02 -0.197 -0.058 -0.288 c -0.037 -0.091 -0.093 -0.174 -0.163 -0.244 c -0.14 -0.14 -0.331 -0.22 -0.53 -0.22 s -0.39 0.08 -0.53 0.22 l -0.012 0.014 l -1.461 -1.45 c -0.018 -0.017 -0.037 -0.034 -0.057 -0.05 c -0.381 -0.31 -0.842 -0.506 -1.33 -0.564 c -0.122 -0.015 -0.245 -0.02 -0.367 -0.018 Z")
        )
    }.build()
}
