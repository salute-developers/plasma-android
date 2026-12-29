package com.sdds.icons.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

public val SddsIcons.HashOutline16: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    ImageVector.Builder(
        name = "HashOutline16",
        defaultWidth = 16.dp,
        defaultHeight = 16.dp,
        viewportWidth = 16f,
        viewportHeight = 16f
    ).apply {
        addPath(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.EvenOdd,
            pathData = addPathNodes("M 10.304 1.753 c 0.274 0.03 0.473 0.276 0.443 0.55 L 10.4 5.5 h 2.851 c 0.276 0.0 0.5 0.224 0.5 0.5 s -0.224 0.5 -0.5 0.5 h -2.959 l -0.326 3.0 h 3.285 c 0.276 0.0 0.5 0.224 0.5 0.5 s -0.224 0.5 -0.5 0.5 H 9.856 l -0.359 3.304 c -0.03 0.274 -0.276 0.473 -0.55 0.443 c -0.275 -0.03 -0.474 -0.276 -0.444 -0.55 L 8.85 10.5 H 6.606 l -0.359 3.304 c -0.03 0.274 -0.276 0.473 -0.55 0.443 c -0.275 -0.03 -0.474 -0.276 -0.444 -0.55 L 5.6 10.5 H 2.75 c -0.276 0.0 -0.5 -0.224 -0.5 -0.5 s 0.224 -0.5 0.5 -0.5 h 2.959 l 0.326 -3.0 H 2.75 c -0.276 0.0 -0.5 -0.224 -0.5 -0.5 s 0.224 -0.5 0.5 -0.5 h 3.394 l 0.359 -3.304 c 0.03 -0.274 0.276 -0.473 0.55 -0.443 c 0.275 0.03 0.474 0.276 0.444 0.55 L 7.15 5.5 h 2.245 l 0.359 -3.304 c 0.03 -0.274 0.276 -0.473 0.55 -0.443 Z M 7.04 6.5 l -0.326 3.0 h 2.244 l 0.326 -3.0 H 7.041 Z")
        )
    }.build()
}
