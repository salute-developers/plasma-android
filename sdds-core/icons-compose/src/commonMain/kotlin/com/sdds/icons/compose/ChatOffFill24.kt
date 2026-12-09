package com.sdds.icons.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

public val SddsIcons.ChatOffFill24: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    ImageVector.Builder(
        name = "ChatOffFill24",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        addPath(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.EvenOdd,
            pathData = addPathNodes("M 20.291 2.794 c -0.127 0.033 -0.242 0.099 -0.336 0.19 l -3.828 3.828 c -1.225 -2.268 -3.618 -3.813 -6.377 -3.813 C 5.746 3.0 2.5 6.245 2.5 10.25 c 0.0 0.673 0.092 1.325 0.264 1.944 c 0.172 0.62 0.228 1.186 0.097 1.684 l -0.51 1.939 c -0.292 1.11 0.722 2.124 1.833 1.832 l 1.502 -0.395 l -2.702 2.702 c -0.137 0.14 -0.213 0.33 -0.212 0.528 c 0.002 0.197 0.08 0.385 0.22 0.524 c 0.14 0.14 0.328 0.219 0.525 0.22 c 0.197 0.002 0.387 -0.075 0.528 -0.212 l 16.97 -16.97 c 0.115 -0.118 0.188 -0.27 0.208 -0.432 c 0.02 -0.162 -0.013 -0.327 -0.095 -0.469 c -0.082 -0.141 -0.209 -0.252 -0.36 -0.315 c -0.15 -0.064 -0.318 -0.076 -0.477 -0.035 Z m -1.078 5.174 L 18.148 9.22 c 0.11 0.131 0.194 0.276 0.254 0.436 c 0.06 0.16 0.092 0.325 0.096 0.495 l 0.002 0.098 c 0.0 2.417 -0.854 4.48 -2.563 6.188 c -1.689 1.689 -3.724 2.543 -6.105 2.562 c 1.223 0.941 2.756 1.5 4.418 1.5 c 0.672 0.0 1.324 -0.091 1.943 -0.263 c 0.62 -0.172 1.187 -0.229 1.684 -0.098 l 1.94 0.51 c 1.11 0.292 2.124 -0.721 1.831 -1.832 l -0.511 -1.94 c -0.131 -0.497 -0.073 -1.063 0.1 -1.683 c 0.171 -0.62 0.263 -1.271 0.263 -1.944 c 0.0 -2.082 -0.88 -3.958 -2.287 -5.28 Z m -2.215 2.215 l -7.314 7.315 L 9.75 17.5 c 4.004 0.0 7.25 -3.246 7.25 -7.25 l -0.002 -0.067 Z")
        )
    }.build()
}
