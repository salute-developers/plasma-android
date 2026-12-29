package com.sdds.icons.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

public val SddsIcons.HashOutline36: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    ImageVector.Builder(
        name = "HashOutline36",
        defaultWidth = 36.dp,
        defaultHeight = 36.dp,
        viewportWidth = 36f,
        viewportHeight = 36f
    ).apply {
        addPath(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.EvenOdd,
            pathData = addPathNodes("M 23.17 4.068 c 0.55 0.06 0.946 0.554 0.887 1.103 l -0.797 7.33 h 6.552 c 0.553 0.0 1.0 0.447 1.0 1.0 c 0.0 0.551 -0.447 1.0 -1.0 1.0 h -6.769 l -0.762 7.0 h 7.532 c 0.552 0.0 1.0 0.447 1.0 1.0 c 0.0 0.551 -0.448 1.0 -1.0 1.0 h -7.748 l -0.82 7.545 c -0.06 0.549 -0.555 0.945 -1.103 0.886 c -0.55 -0.06 -0.946 -0.554 -0.886 -1.103 l 0.797 -7.329 h -5.301 l -0.82 7.546 c -0.06 0.549 -0.554 0.945 -1.103 0.886 c -0.549 -0.06 -0.945 -0.554 -0.886 -1.103 L 12.74 23.5 H 6.187 c -0.552 0.0 -1.0 -0.448 -1.0 -1.0 s 0.448 -1.0 1.0 -1.0 h 6.77 l 0.762 -7.0 H 6.188 c -0.553 0.0 -1.0 -0.448 -1.0 -1.0 s 0.447 -1.0 1.0 -1.0 h 7.747 l 0.82 -7.546 c 0.06 -0.549 0.554 -0.945 1.103 -0.886 c 0.55 0.06 0.946 0.554 0.886 1.103 l -0.797 7.33 h 5.301 l 0.82 -7.547 c 0.06 -0.549 0.554 -0.945 1.103 -0.886 Z M 15.73 14.5 l -0.761 7.0 h 5.3 l 0.762 -7.0 h -5.3 Z")
        )
    }.build()
}
