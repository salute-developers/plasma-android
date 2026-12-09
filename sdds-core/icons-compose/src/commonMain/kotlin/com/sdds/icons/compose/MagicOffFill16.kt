package com.sdds.icons.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

public val SddsIcons.MagicOffFill16: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    ImageVector.Builder(
        name = "MagicOffFill16",
        defaultWidth = 16.dp,
        defaultHeight = 16.dp,
        viewportWidth = 16f,
        viewportHeight = 16f
    ).apply {
        addPath(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.EvenOdd,
            pathData = addPathNodes("M 6.258 1.775 c -0.3 0.0 -0.598 0.171 -0.709 0.516 L 4.99 4.023 C 4.835 4.507 4.46 4.89 3.98 5.051 L 2.283 5.62 c -0.676 0.228 -0.676 1.185 0.0 1.412 L 3.98 7.602 C 4.46 7.763 4.835 8.145 4.99 8.629 L 5.4 9.894 l -3.352 3.352 C 1.953 13.34 1.901 13.467 1.901 13.6 c 0.0 0.132 0.052 0.26 0.146 0.353 c 0.094 0.094 0.221 0.147 0.354 0.147 c 0.132 0.0 0.26 -0.053 0.353 -0.147 l 11.2 -11.2 C 14.046 2.66 14.1 2.534 14.1 2.4 c 0.0 -0.132 -0.053 -0.26 -0.147 -0.353 C 13.86 1.953 13.733 1.9 13.6 1.9 c -0.133 0.0 -0.26 0.053 -0.354 0.147 L 9.813 5.48 L 8.537 5.05 C 8.056 4.89 7.68 4.508 7.524 4.024 L 6.967 2.291 c -0.11 -0.345 -0.41 -0.516 -0.709 -0.516 Z m 5.547 5.252 c -0.057 0.0 -0.115 0.034 -0.135 0.1 l -0.306 1.014 c -0.134 0.443 -0.477 0.79 -0.919 0.93 l -0.99 0.312 c -0.13 0.041 -0.13 0.226 0.0 0.267 l 0.99 0.313 c 0.442 0.14 0.785 0.486 0.918 0.93 l 0.307 1.013 c 0.04 0.133 0.228 0.133 0.268 0.0 l 0.306 -1.013 c 0.134 -0.444 0.479 -0.79 0.92 -0.93 l 0.989 -0.313 c 0.13 -0.04 0.13 -0.226 0.0 -0.267 L 13.163 9.07 c -0.441 -0.139 -0.786 -0.486 -0.92 -0.93 l -0.306 -1.013 c -0.02 -0.066 -0.076 -0.1 -0.133 -0.1 Z M 9.287 11.94 c 0.014 -0.045 0.052 -0.067 0.09 -0.067 s 0.077 0.022 0.09 0.067 l 0.094 0.314 c 0.089 0.295 0.319 0.528 0.613 0.621 l 0.307 0.098 c 0.087 0.027 0.087 0.15 0.0 0.177 l -0.307 0.096 C 9.88 13.34 9.65 13.572 9.561 13.867 l -0.094 0.315 c -0.027 0.088 -0.153 0.088 -0.18 0.0 l -0.095 -0.315 c -0.09 -0.295 -0.317 -0.528 -0.612 -0.62 L 8.274 13.15 c -0.087 -0.027 -0.087 -0.15 0.0 -0.177 l 0.306 -0.098 c 0.295 -0.093 0.522 -0.326 0.612 -0.621 l 0.095 -0.314 Z")
        )
    }.build()
}
