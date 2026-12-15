// AUTO-GENERATED. DO NOT MODIFY this file.
@file:Suppress(
    "UndocumentedPublicClass",
    "UndocumentedPublicProperty",
    "ktlint:standard:max-line-length",
)

package com.sdds.plasma.homeds.styles.calendar

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.sdds.compose.uikit.CalendarStyle
import com.sdds.compose.uikit.CalendarStyleBuilder
import com.sdds.compose.uikit.interactions.asStatefulValue
import com.sdds.compose.uikit.resourceImageSource
import com.sdds.compose.uikit.style.BuilderWrapper
import com.sdds.compose.uikit.style.style
import com.sdds.compose.uikit.style.wrap
import com.sdds.plasma.homeds.styles.calendargrid.CalendarGrid
import com.sdds.plasma.homeds.styles.calendargrid.L
import com.sdds.plasma.homeds.styles.calendargrid.M
import com.sdds.plasma.homeds.styles.calendargrid.S
import com.sdds.plasma.homeds.styles.calendargrid.Xs
import com.sdds.plasma.homeds.styles.iconbutton.Clear
import com.sdds.plasma.homeds.styles.iconbutton.IconButton
import com.sdds.plasma.homeds.styles.iconbutton.L
import com.sdds.plasma.homeds.styles.iconbutton.M
import com.sdds.plasma.homeds.styles.iconbutton.S
import com.sdds.plasma.homeds.styles.iconbutton.Xs
import com.sdds.plasma.homeds.theme.PlasmaHomeDsTheme
import kotlin.Suppress
import kotlin.jvm.JvmInline
import kotlin.jvm.JvmName

/**
 * Базовый интерфейс для всех оберток этого стиля
 */
public interface WrapperCalendar : BuilderWrapper<CalendarStyle, CalendarStyleBuilder>

/**
 * Обертка для вариации L
 */
@JvmInline
public value class WrapperCalendarL(
    public override val builder: CalendarStyleBuilder,
) : WrapperCalendar

/**
 * Обертка для вариации M
 */
@JvmInline
public value class WrapperCalendarM(
    public override val builder: CalendarStyleBuilder,
) : WrapperCalendar

/**
 * Обертка для вариации S
 */
@JvmInline
public value class WrapperCalendarS(
    public override val builder: CalendarStyleBuilder,
) : WrapperCalendar

/**
 * Обертка для вариации Xs
 */
@JvmInline
public value class WrapperCalendarXs(
    public override val builder: CalendarStyleBuilder,
) : WrapperCalendar

private val CalendarStyleBuilder.invariantProps: CalendarStyleBuilder
    @Composable
    get() = this
        .periodSelectorIcon(resourceImageSource(com.sdds.icons.R.drawable.ic_disclosure_down_fill_24))
        .nextPeriodIcon(resourceImageSource(com.sdds.icons.R.drawable.ic_disclosure_right_outline_24))
        .prevPeriodIcon(resourceImageSource(com.sdds.icons.R.drawable.ic_disclosure_left_outline_24))
        .colors {
            headerTextColor(SolidColor(PlasmaHomeDsTheme.colors.textDefaultPrimary).asStatefulValue())
            weekDaysTextColor(SolidColor(PlasmaHomeDsTheme.colors.textDefaultPrimary).asStatefulValue())
            periodSelectorIconColor(SolidColor(PlasmaHomeDsTheme.colors.textDefaultPrimary).asStatefulValue())
        }

public val Calendar.L: WrapperCalendarL
    @Composable
    @JvmName("WrapperCalendarL")
    get() = CalendarStyle.builder(this)
        .invariantProps
        .gridStyle(CalendarGrid.L.style())
        .periodButtonStyle(IconButton.L.Clear.style())
        .headerTextStyle(PlasmaHomeDsTheme.typography.headerH3Bold)
        .weekDaysTextStyle(PlasmaHomeDsTheme.typography.bodyLNormal)
        .dimensions {
            height(400.0.dp)
            width(392.0.dp)
            headerBottomGap(8.0.dp)
            weekDaysHeight(48.0.dp)
        }
        .wrap(::WrapperCalendarL)

public val Calendar.M: WrapperCalendarM
    @Composable
    @JvmName("WrapperCalendarM")
    get() = CalendarStyle.builder(this)
        .invariantProps
        .gridStyle(CalendarGrid.M.style())
        .periodButtonStyle(IconButton.M.Clear.style())
        .headerTextStyle(PlasmaHomeDsTheme.typography.headerH4Bold)
        .weekDaysTextStyle(PlasmaHomeDsTheme.typography.bodyMNormal)
        .dimensions {
            height(336.0.dp)
            width(336.0.dp)
            headerBottomGap(6.0.dp)
            weekDaysHeight(40.0.dp)
        }
        .wrap(::WrapperCalendarM)

public val Calendar.S: WrapperCalendarS
    @Composable
    @JvmName("WrapperCalendarS")
    get() = CalendarStyle.builder(this)
        .invariantProps
        .gridStyle(CalendarGrid.S.style())
        .periodButtonStyle(IconButton.S.Clear.style())
        .headerTextStyle(PlasmaHomeDsTheme.typography.headerH4Bold)
        .weekDaysTextStyle(PlasmaHomeDsTheme.typography.bodySNormal)
        .dimensions {
            height(272.0.dp)
            width(280.0.dp)
            headerBottomGap(6.0.dp)
            weekDaysHeight(32.0.dp)
        }
        .wrap(::WrapperCalendarS)

public val Calendar.Xs: WrapperCalendarXs
    @Composable
    @JvmName("WrapperCalendarXs")
    get() = CalendarStyle.builder(this)
        .invariantProps
        .gridStyle(CalendarGrid.Xs.style())
        .periodButtonStyle(IconButton.Xs.Clear.style())
        .headerTextStyle(PlasmaHomeDsTheme.typography.headerH5Bold)
        .weekDaysTextStyle(PlasmaHomeDsTheme.typography.bodyXsNormal)
        .nextPeriodIcon(resourceImageSource(com.sdds.icons.R.drawable.ic_disclosure_right_outline_16))
        .prevPeriodIcon(resourceImageSource(com.sdds.icons.R.drawable.ic_disclosure_left_outline_16))
        .dimensions {
            height(248.0.dp)
            width(280.0.dp)
            headerBottomGap(6.0.dp)
            weekDaysHeight(30.0.dp)
        }
        .wrap(::WrapperCalendarXs)
