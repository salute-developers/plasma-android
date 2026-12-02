// AUTO-GENERATED. DO NOT MODIFY this file.
@file:Suppress(
    "UndocumentedPublicClass",
    "UndocumentedPublicProperty",
    "ktlint:standard:max-line-length",
)

package com.sdds.plasma.homeds.styles.calendargrid

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.sdds.compose.uikit.CalendarGridStyle
import com.sdds.compose.uikit.CalendarGridStyleBuilder
import com.sdds.compose.uikit.GridItemExtraState
import com.sdds.compose.uikit.adjustBy
import com.sdds.compose.uikit.interactions.asStatefulValue
import com.sdds.compose.uikit.`internal`.grid.GridItemRole
import com.sdds.compose.uikit.style.BuilderWrapper
import com.sdds.compose.uikit.style.wrap
import com.sdds.plasma.homeds.theme.PlasmaHomeDsTheme
import kotlin.Suppress
import kotlin.jvm.JvmInline
import kotlin.jvm.JvmName

/**
 * Базовый интерфейс для всех оберток этого стиля
 */
public interface WrapperCalendarGrid : BuilderWrapper<CalendarGridStyle, CalendarGridStyleBuilder>

/**
 * Обертка для вариации L
 */
@JvmInline
public value class WrapperCalendarGridL(
    public override val builder: CalendarGridStyleBuilder,
) : WrapperCalendarGrid

/**
 * Обертка для вариации M
 */
@JvmInline
public value class WrapperCalendarGridM(
    public override val builder: CalendarGridStyleBuilder,
) : WrapperCalendarGrid

/**
 * Обертка для вариации S
 */
@JvmInline
public value class WrapperCalendarGridS(
    public override val builder: CalendarGridStyleBuilder,
) : WrapperCalendarGrid

/**
 * Обертка для вариации Xs
 */
@JvmInline
public value class WrapperCalendarGridXs(
    public override val builder: CalendarGridStyleBuilder,
) : WrapperCalendarGrid

private val CalendarGridStyleBuilder.invariantProps: CalendarGridStyleBuilder
    @Composable
    get() = this
        .cellInternalShape(PlasmaHomeDsTheme.shapes.roundXxs.adjustBy(all = -2.0.dp))
        .colors {
            cellBackground(
                SolidColor(PlasmaHomeDsTheme.colors.surfaceDefaultClear).asStatefulValue(
                    setOf(GridItemRole.Single)
                        to SolidColor(PlasmaHomeDsTheme.colors.surfaceDefaultSolidDefault),
                    setOf(GridItemRole.RangeStart) to
                        SolidColor(PlasmaHomeDsTheme.colors.surfaceDefaultSolidDefault),
                    setOf(GridItemRole.RangeEnd) to
                        SolidColor(PlasmaHomeDsTheme.colors.surfaceDefaultSolidDefault),
                    setOf(GridItemRole.RangeMiddle) to
                        SolidColor(PlasmaHomeDsTheme.colors.surfaceDefaultTransparentSecondary),
                ),
            )
            cellTextColor(
                SolidColor(PlasmaHomeDsTheme.colors.textDefaultPrimary).asStatefulValue(
                    setOf(GridItemRole.Single)
                        to SolidColor(PlasmaHomeDsTheme.colors.textInversePrimary),
                    setOf(GridItemRole.RangeStart) to
                        SolidColor(PlasmaHomeDsTheme.colors.textInversePrimary),
                    setOf(GridItemRole.RangeEnd) to
                        SolidColor(PlasmaHomeDsTheme.colors.textInversePrimary),
                ),
            )
            cellStrokeColor(
                SolidColor(PlasmaHomeDsTheme.colors.surfaceDefaultClear).asStatefulValue(
                    setOf(GridItemExtraState.Current)
                        to SolidColor(PlasmaHomeDsTheme.colors.surfaceDefaultSolidDefault),
                    setOf(GridItemRole.Single) to
                        SolidColor(PlasmaHomeDsTheme.colors.surfaceDefaultSolidPrimary),
                    setOf(GridItemRole.RangeStart) to
                        SolidColor(PlasmaHomeDsTheme.colors.surfaceDefaultSolidPrimary),
                    setOf(GridItemRole.RangeEnd) to
                        SolidColor(PlasmaHomeDsTheme.colors.surfaceDefaultSolidPrimary),
                    setOf(GridItemRole.RangeMiddle) to
                        SolidColor(PlasmaHomeDsTheme.colors.surfaceDefaultSolidDefault),
                ),
            )
        }
        .dimensions {
            cellStrokeWidth(1.0.dp)
        }

public val CalendarGrid.L: WrapperCalendarGridL
    @Composable
    @JvmName("WrapperCalendarGridL")
    get() = CalendarGridStyle.builder(this)
        .invariantProps
        .cellTextStyle(PlasmaHomeDsTheme.typography.bodyLNormal)
        .cellExternalShape(PlasmaHomeDsTheme.shapes.roundM)
        .dimensions {
            cellHeight(48.0.dp)
        }
        .wrap(::WrapperCalendarGridL)

public val CalendarGrid.M: WrapperCalendarGridM
    @Composable
    @JvmName("WrapperCalendarGridM")
    get() = CalendarGridStyle.builder(this)
        .invariantProps
        .cellTextStyle(PlasmaHomeDsTheme.typography.bodyMNormal)
        .cellExternalShape(PlasmaHomeDsTheme.shapes.roundM.adjustBy(all = -2.0.dp))
        .dimensions {
            cellHeight(40.0.dp)
        }
        .wrap(::WrapperCalendarGridM)

public val CalendarGrid.S: WrapperCalendarGridS
    @Composable
    @JvmName("WrapperCalendarGridS")
    get() = CalendarGridStyle.builder(this)
        .invariantProps
        .cellTextStyle(PlasmaHomeDsTheme.typography.bodySNormal)
        .cellExternalShape(PlasmaHomeDsTheme.shapes.roundS)
        .dimensions {
            cellHeight(32.0.dp)
        }
        .wrap(::WrapperCalendarGridS)

public val CalendarGrid.Xs: WrapperCalendarGridXs
    @Composable
    @JvmName("WrapperCalendarGridXs")
    get() = CalendarGridStyle.builder(this)
        .invariantProps
        .cellTextStyle(PlasmaHomeDsTheme.typography.bodyXsNormal)
        .cellExternalShape(PlasmaHomeDsTheme.shapes.roundXs)
        .dimensions {
            cellHeight(30.0.dp)
        }
        .wrap(::WrapperCalendarGridXs)
