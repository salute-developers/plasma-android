package com.sdds.plasma.homeds

import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.sdds.compose.uikit.fixtures.RoborazziConfigCompose
import com.sdds.compose.uikit.fixtures.SDK_NUMBER
import com.sdds.compose.uikit.fixtures.testcases.CalendarDaysRangeSelection
import com.sdds.compose.uikit.fixtures.testcases.CalendarDaysSingleSelection
import com.sdds.compose.uikit.fixtures.testcases.CalendarMonthRangeAtStartEdge
import com.sdds.compose.uikit.fixtures.testcases.CalendarMonthsLevel
import com.sdds.compose.uikit.fixtures.testcases.CalendarQuartersLevel
import com.sdds.compose.uikit.fixtures.testcases.CalendarYearsLevel
import com.sdds.compose.uikit.style.style
import com.sdds.plasma.homeds.styles.calendar.Calendar
import com.sdds.plasma.homeds.styles.calendar.L
import com.sdds.plasma.homeds.styles.calendar.M
import com.sdds.plasma.homeds.styles.calendar.S
import com.sdds.plasma.homeds.styles.calendar.Xs
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [SDK_NUMBER], qualifiers = RobolectricDeviceQualifiers.Pixel6)
class ComposeCalendarScreenshotTest(
    theme: String,
) : RoborazziConfigCompose(theme) {

    @Test
    fun testCalendarSizeLDaysSingleSelection() {
        composeTestRule.content {
            CalendarDaysSingleSelection(style = Calendar.L.style())
        }
    }

    @Test
    fun testCalendarSizeSDaysSingleSelection() {
        composeTestRule.content {
            CalendarDaysSingleSelection(style = Calendar.S.style())
        }
    }

    @Test
    fun testCalendarSizeXsDaysSingleSelection() {
        composeTestRule.content {
            CalendarDaysSingleSelection(style = Calendar.Xs.style())
        }
    }

    @Test
    fun testCalendarSizeMDaysRangeSelection() {
        composeTestRule.content {
            CalendarDaysRangeSelection(style = Calendar.M.style())
        }
    }

    @Test
    fun testCalendarSizeMMonthsLevel() {
        composeTestRule.content {
            CalendarMonthsLevel(style = Calendar.M.style())
        }
    }

    @Test
    fun testCalendarSizeMQuartersLevel() {
        composeTestRule.content {
            CalendarQuartersLevel(style = Calendar.M.style())
        }
    }

    @Test
    fun testCalendarSizeMYearsLevel() {
        composeTestRule.content {
            CalendarYearsLevel(style = Calendar.M.style())
        }
    }

    @Test
    fun testCalendarSizeMMonthRangeAtStartEdge() {
        composeTestRule.content {
            CalendarMonthRangeAtStartEdge(style = Calendar.M.style())
        }
    }
}
