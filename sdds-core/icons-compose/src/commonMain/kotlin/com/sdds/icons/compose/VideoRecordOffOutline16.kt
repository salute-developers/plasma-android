package com.sdds.icons.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

public val SddsIcons.VideoRecordOffOutline16: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    ImageVector.Builder(
        name = "VideoRecordOffOutline16",
        defaultWidth = 16.dp,
        defaultHeight = 16.dp,
        viewportWidth = 16f,
        viewportHeight = 16f
    ).apply {
        addPath(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.EvenOdd,
            pathData = addPathNodes("M 7.998 1.0 C 4.133 1.0 1.0 4.133 1.0 7.998 c 0.0 1.753 0.646 3.356 1.71 4.584 l -0.663 0.664 C 1.953 13.34 1.9 13.467 1.9 13.6 c 0.0 0.132 0.053 0.26 0.147 0.353 C 2.14 14.047 2.267 14.1 2.4 14.1 c 0.133 0.0 0.26 -0.053 0.354 -0.147 l 11.2 -11.2 C 14.046 2.66 14.1 2.534 14.1 2.4 c 0.0 -0.132 -0.053 -0.26 -0.147 -0.353 C 13.86 1.953 13.733 1.9 13.6 1.9 c -0.133 0.0 -0.26 0.053 -0.354 0.147 L 12.582 2.71 C 11.354 1.646 9.752 1.0 7.998 1.0 Z m 0.0 1.0 c 1.477 0.0 2.828 0.537 3.873 1.422 l -2.02 2.02 C 9.332 5.063 8.694 4.837 8.0 4.837 c -1.746 0.0 -3.162 1.414 -3.162 3.16 c 0.0 0.693 0.225 1.332 0.603 1.854 l -2.02 2.02 C 2.538 10.825 2.0 9.474 2.0 7.997 C 2.0 4.685 4.685 2.0 7.998 2.0 Z m 5.897 2.227 l -0.729 0.728 c 0.527 0.893 0.832 1.932 0.832 3.043 c 0.0 3.313 -2.687 5.998 -6.0 5.998 c -1.111 0.0 -2.15 -0.303 -3.043 -0.83 L 4.23 13.893 c 1.088 0.697 2.38 1.103 3.769 1.103 c 3.865 0.0 7.0 -3.133 7.0 -6.998 c 0.0 -1.39 -0.405 -2.683 -1.103 -3.771 Z m -2.866 2.865 l -3.935 3.935 C 7.38 11.113 7.685 11.16 8.0 11.16 c 1.746 0.0 3.162 -1.416 3.162 -3.162 c 0.0 -0.315 -0.047 -0.619 -0.133 -0.906 Z")
        )
    }.build()
}
