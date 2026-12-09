package com.sdds.icons.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

public val SddsIcons.ChatOffFill16: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    ImageVector.Builder(
        name = "ChatOffFill16",
        defaultWidth = 16.dp,
        defaultHeight = 16.dp,
        viewportWidth = 16f,
        viewportHeight = 16f
    ).apply {
        addPath(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.EvenOdd,
            pathData = addPathNodes("M 6.65 1.75 C 3.863 1.75 1.6 4.012 1.6 6.8 c 0.0 0.469 0.064 0.923 0.183 1.354 c 0.121 0.436 0.164 0.838 0.07 1.192 l -0.357 1.357 c -0.2 0.76 0.493 1.452 1.252 1.252 l 0.8 -0.21 l -1.501 1.501 C 1.953 13.34 1.901 13.467 1.901 13.6 c 0.0 0.132 0.052 0.26 0.146 0.353 c 0.094 0.094 0.22 0.147 0.354 0.147 c 0.132 0.0 0.26 -0.053 0.353 -0.147 l 11.2 -11.2 C 14.046 2.66 14.1 2.534 14.1 2.4 c 0.0 -0.132 -0.053 -0.26 -0.147 -0.353 C 13.86 1.953 13.733 1.9 13.6 1.9 c -0.133 0.0 -0.26 0.053 -0.354 0.147 L 11.02 4.273 C 10.146 2.766 8.518 1.75 6.65 1.75 Z m 6.438 3.283 l -0.621 0.779 c 0.063 0.079 0.113 0.165 0.15 0.26 c 0.037 0.093 0.059 0.19 0.066 0.292 c 0.01 0.15 0.016 0.296 0.016 0.437 c 0.0 1.67 -0.59 3.096 -1.771 4.277 c -1.133 1.133 -2.49 1.722 -4.074 1.769 l -0.063 0.079 c 0.848 0.644 1.904 1.025 3.05 1.025 c 0.47 0.0 0.923 -0.064 1.354 -0.183 c 0.436 -0.121 0.838 -0.162 1.192 -0.069 l 1.357 0.358 c 0.76 0.2 1.452 -0.493 1.252 -1.252 l -0.357 -1.358 c -0.093 -0.354 -0.05 -0.755 0.07 -1.191 c 0.12 -0.431 0.184 -0.886 0.184 -1.354 c 0.0 -1.553 -0.702 -2.942 -1.805 -3.869 Z m -1.402 1.403 l -5.4 5.4 c 0.12 0.009 0.242 0.014 0.365 0.014 c 2.789 0.0 5.048 -2.26 5.048 -5.05 c 0.0 -0.122 -0.005 -0.244 -0.013 -0.364 Z")
        )
    }.build()
}
