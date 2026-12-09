package com.sdds.icons.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

public val SddsIcons.ToothbrushFill16: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    ImageVector.Builder(
        name = "ToothbrushFill16",
        defaultWidth = 16.dp,
        defaultHeight = 16.dp,
        viewportWidth = 16f,
        viewportHeight = 16f
    ).apply {
        addPath(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.EvenOdd,
            pathData = addPathNodes("M 11.845 1.0 c -0.256 0.005 -0.508 0.065 -0.74 0.176 c -0.311 0.148 -0.574 0.38 -0.758 0.671 c -0.118 0.187 -0.135 0.41 -0.18 0.624 C 9.86 2.552 9.534 2.6 9.305 2.829 c -0.238 0.238 -0.281 0.56 -0.36 0.868 c -0.227 0.047 -0.465 0.07 -0.66 0.2 c -0.3 0.2 -0.531 0.483 -0.669 0.816 c -0.138 0.332 -0.174 0.7 -0.104 1.052 c 0.07 0.353 0.244 0.676 0.498 0.93 v 0.002 l 0.863 0.862 C 8.518 7.8 8.155 7.983 7.766 8.177 c -0.648 0.324 -1.37 0.684 -2.08 1.393 l -4.532 4.533 c -0.049 0.048 -0.088 0.106 -0.114 0.17 C 1.013 14.337 1.0 14.405 1.0 14.475 c 0.0 0.069 0.013 0.137 0.04 0.2 c 0.026 0.065 0.065 0.123 0.114 0.171 c 0.049 0.05 0.107 0.088 0.17 0.115 C 1.388 14.987 1.457 15.0 1.526 15.0 s 0.137 -0.014 0.201 -0.04 c 0.064 -0.027 0.122 -0.066 0.17 -0.115 l 4.533 -4.532 C 7.016 9.728 7.588 9.44 8.236 9.116 C 8.77 8.85 9.356 8.554 9.942 8.062 c 0.038 -0.019 0.073 -0.043 0.105 -0.07 l 4.8 -4.8 c 0.048 -0.05 0.087 -0.108 0.114 -0.171 C 14.987 2.957 15.0 2.888 15.0 2.819 s -0.014 -0.137 -0.04 -0.201 c -0.027 -0.064 -0.066 -0.122 -0.115 -0.17 c -0.098 -0.1 -0.232 -0.154 -0.37 -0.154 c -0.14 0.0 -0.274 0.055 -0.372 0.153 l -0.008 0.01 l -1.023 -1.015 l -0.04 -0.035 c -0.266 -0.217 -0.589 -0.354 -0.93 -0.395 c -0.086 -0.01 -0.172 -0.014 -0.258 -0.013 Z")
        )
    }.build()
}
