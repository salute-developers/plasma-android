// AUTO-GENERATED. DO NOT MODIFY this file.
@file:Suppress(
    "UndocumentedPublicClass",
    "UndocumentedPublicProperty",
    "UndocumentedPublicFunction",
    "CyclomaticComplexMethod",
    "ktlint:standard:max-line-length",
)

package com.sdds.plasma.homeds.integration

import com.sdds.compose.sandbox.ComposeStyleProvider
import com.sdds.compose.sandbox.ComposeStyleReference
import com.sdds.compose.uikit.CalendarGridStyle
import com.sdds.compose.uikit.style.style
import com.sdds.plasma.homeds.styles.calendargrid.CalendarGrid
import com.sdds.plasma.homeds.styles.calendargrid.CalendarGridSize
import com.sdds.plasma.homeds.styles.calendargrid.CalendarGridStyles
import com.sdds.plasma.homeds.styles.calendargrid.L
import com.sdds.plasma.homeds.styles.calendargrid.M
import com.sdds.plasma.homeds.styles.calendargrid.S
import com.sdds.plasma.homeds.styles.calendargrid.Xs
import com.sdds.plasma.homeds.styles.calendargrid.resolve
import com.sdds.sandbox.Property

internal object PlasmaHomedsCalendarGridVariationsCompose : ComposeStyleProvider<CalendarGridStyle>() {
    override val bindings: Set<Property<*>> =
        setOf(
            Property.SingleChoiceProperty(name = "size", value = "M", variants = listOf("L", "M", "S", "Xs")),
        )

    override val variations: Map<String, ComposeStyleReference<CalendarGridStyle>> =
        mapOf(
            "CalendarGrid.L" to ComposeStyleReference { CalendarGrid.L.style() },
            "CalendarGrid.M" to ComposeStyleReference { CalendarGrid.M.style() },
            "CalendarGrid.S" to ComposeStyleReference { CalendarGrid.S.style() },
            "CalendarGrid.Xs" to ComposeStyleReference { CalendarGrid.Xs.style() },
        )

    override fun resolveStyleKey(bindings: Map<String, Any?>): String {
        return CalendarGridStyles.resolve(
            size = when (bindings["size"]?.toString()) {
                "L" -> CalendarGridSize.L
                "M" -> CalendarGridSize.M
                "S" -> CalendarGridSize.S
                "Xs" -> CalendarGridSize.Xs
                else -> CalendarGridSize.M
            },
        ).key
    }
}
