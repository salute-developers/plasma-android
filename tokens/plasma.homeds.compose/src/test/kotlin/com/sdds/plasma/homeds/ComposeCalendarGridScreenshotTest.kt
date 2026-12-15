package com.sdds.plasma.homeds

import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.sdds.compose.uikit.fixtures.RoborazziConfigCompose
import com.sdds.compose.uikit.fixtures.SDK_NUMBER
import com.sdds.compose.uikit.fixtures.testcases.CalendarGridCellContentWithEventIndicators
import com.sdds.compose.uikit.fixtures.testcases.CalendarGridNoSelectionWithoutToday
import com.sdds.compose.uikit.fixtures.testcases.CalendarGridPendingRangeSelection
import com.sdds.compose.uikit.fixtures.testcases.CalendarGridRangeSelection
import com.sdds.compose.uikit.fixtures.testcases.CalendarGridSingleSelectionWithToday
import com.sdds.compose.uikit.fixtures.testcases.CalendarGridWeekStartSunday
import com.sdds.compose.uikit.style.style
import com.sdds.plasma.homeds.styles.calendargrid.CalendarGrid
import com.sdds.plasma.homeds.styles.calendargrid.L
import com.sdds.plasma.homeds.styles.calendargrid.M
import com.sdds.plasma.homeds.styles.calendargrid.S
import com.sdds.plasma.homeds.styles.calendargrid.Xs
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [SDK_NUMBER], qualifiers = RobolectricDeviceQualifiers.Pixel6)
class ComposeCalendarGridScreenshotTest(
    theme: String,
) : RoborazziConfigCompose(theme) {

    @Test
    fun testCalendarGridSizeLSingleSelectionWithToday() {
        composeTestRule.content {
            CalendarGridSingleSelectionWithToday(style = CalendarGrid.L.style())
        }
    }

    @Test
    fun testCalendarGridSizeMSingleSelectionWithToday() {
        composeTestRule.content {
            CalendarGridSingleSelectionWithToday(style = CalendarGrid.M.style())
        }
    }

    @Test
    fun testCalendarGridSizeSSingleSelectionWithToday() {
        composeTestRule.content {
            CalendarGridSingleSelectionWithToday(style = CalendarGrid.S.style())
        }
    }

    @Test
    fun testCalendarGridSizeXsSingleSelectionWithToday() {
        composeTestRule.content {
            CalendarGridSingleSelectionWithToday(style = CalendarGrid.Xs.style())
        }
    }

    @Test
    fun testCalendarGridSizeMRangeSelection() {
        composeTestRule.content {
            CalendarGridRangeSelection(style = CalendarGrid.M.style())
        }
    }

    @Test
    fun testCalendarGridSizeMPendingRangeSelection() {
        composeTestRule.content {
            CalendarGridPendingRangeSelection(style = CalendarGrid.M.style())
        }
    }

    @Test
    fun testCalendarGridSizeMNoSelectionWithoutToday() {
        composeTestRule.content {
            CalendarGridNoSelectionWithoutToday(style = CalendarGrid.M.style())
        }
    }

    @Test
    fun testCalendarGridSizeMWeekStartSunday() {
        composeTestRule.content {
            CalendarGridWeekStartSunday(style = CalendarGrid.M.style())
        }
    }

    @Test
    fun testCalendarGridSizeMCellContentWithEventIndicators() {
        composeTestRule.content {
            CalendarGridCellContentWithEventIndicators(style = CalendarGrid.M.style())
        }
    }
}
