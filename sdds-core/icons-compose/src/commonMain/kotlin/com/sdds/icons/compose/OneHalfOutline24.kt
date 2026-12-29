package com.sdds.icons.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

public val SddsIcons.OneHalfOutline24: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    ImageVector.Builder(
        name = "OneHalfOutline24",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        addPath(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.EvenOdd,
            pathData = addPathNodes("M 3.708 5.532 l 1.843 -1.45 v 6.405 H 3.708 v 1.25 h 4.464 v -1.25 H 6.833 V 2.362 H 5.551 L 3.708 3.9 v 1.632 Z")
        )
        addPath(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.EvenOdd,
            pathData = addPathNodes("M 15.321 21.637 h 5.357 v -1.52 h -3.346 l 0.46 -0.463 c 1.988 -1.97 2.673 -3.174 2.673 -4.694 c 0.0 -1.626 -0.887 -2.684 -2.538 -2.697 c -1.112 -0.014 -1.977 0.476 -2.359 0.925 v 1.759 c 0.517 -0.701 1.258 -1.084 2.157 -1.071 c 0.842 0.0 1.359 0.515 1.359 1.428 c 0.0 0.952 -0.506 1.93 -3.763 5.196 v 1.137 Z")
        )
        addPath(
            fill = SolidColor(Color.White),
            pathData = addPathNodes("M 16.222 3.006 c 0.204 -0.36 0.662 -0.488 1.023 -0.284 c 0.36 0.204 0.488 0.662 0.284 1.022 l -9.75 17.25 c -0.204 0.36 -0.662 0.488 -1.023 0.285 c -0.36 -0.204 -0.488 -0.662 -0.284 -1.023 l 9.75 -17.25 Z")
        )
    }.build()
}
