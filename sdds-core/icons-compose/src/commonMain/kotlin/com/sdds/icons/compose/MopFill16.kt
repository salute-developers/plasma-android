package com.sdds.icons.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

public val SddsIcons.MopFill16: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    ImageVector.Builder(
        name = "MopFill16",
        defaultWidth = 16.dp,
        defaultHeight = 16.dp,
        viewportWidth = 16f,
        viewportHeight = 16f
    ).apply {
        addPath(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.EvenOdd,
            pathData = addPathNodes("M 14.146 1.147 C 14.24 1.052 14.367 1.0 14.5 1.0 c 0.133 0.0 0.26 0.053 0.354 0.147 C 14.947 1.24 15.0 1.367 15.0 1.5 c 0.0 0.133 -0.053 0.26 -0.146 0.353 L 9.03 7.674 l 0.393 0.392 c 0.12 0.119 0.214 0.261 0.28 0.417 C 9.767 8.638 9.8 8.805 9.8 8.975 c 0.0 0.169 -0.033 0.336 -0.098 0.492 c -0.065 0.156 -0.16 0.298 -0.28 0.418 L 8.43 10.877 c 0.046 0.038 0.09 0.074 0.138 0.107 C 8.925 11.238 9.325 11.4 9.95 11.4 c 0.133 0.0 0.26 0.053 0.354 0.147 c 0.093 0.094 0.146 0.22 0.146 0.353 c 0.0 1.775 -1.739 3.1 -3.75 3.1 H 4.426 c -0.45 0.0 -0.895 -0.088 -1.31 -0.26 v -0.002 c -0.416 -0.172 -0.796 -0.422 -1.114 -0.74 c -0.318 -0.318 -0.568 -0.698 -0.74 -1.113 C 1.09 12.469 1.0 12.024 1.0 11.575 c 0.0 -0.45 0.09 -0.894 0.262 -1.31 c 0.172 -0.415 0.422 -0.795 0.74 -1.113 C 2.32 8.834 2.7 8.584 3.115 8.412 V 8.41 c 0.416 -0.172 0.861 -0.26 1.31 -0.26 c 0.04 0.0 0.076 0.003 0.114 0.004 l 1.576 -1.576 c 0.241 -0.24 0.57 -0.377 0.91 -0.377 c 0.341 0.0 0.667 0.136 0.909 0.377 l 0.392 0.39 l 5.82 -5.822 Z m -6.92 6.138 c -0.053 -0.054 -0.125 -0.084 -0.2 -0.084 c -0.077 0.0 -0.15 0.03 -0.204 0.084 L 5.72 8.39 c 0.246 0.098 0.47 0.22 0.668 0.361 c 0.5 0.356 0.856 0.803 1.187 1.209 c 0.055 0.068 0.11 0.132 0.164 0.197 l 0.979 -0.978 C 8.743 9.15 8.763 9.12 8.777 9.086 C 8.792 9.05 8.8 9.012 8.8 8.975 c 0.0 -0.037 -0.008 -0.075 -0.022 -0.11 c -0.014 -0.035 -0.034 -0.067 -0.06 -0.094 L 7.973 8.027 L 7.227 7.285 Z")
        )
    }.build()
}
