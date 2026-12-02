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
import com.sdds.compose.uikit.CalendarStyle
import com.sdds.compose.uikit.style.style
import com.sdds.plasma.homeds.styles.calendar.Calendar
import com.sdds.plasma.homeds.styles.calendar.CalendarSize
import com.sdds.plasma.homeds.styles.calendar.CalendarStyles
import com.sdds.plasma.homeds.styles.calendar.L
import com.sdds.plasma.homeds.styles.calendar.M
import com.sdds.plasma.homeds.styles.calendar.S
import com.sdds.plasma.homeds.styles.calendar.Xs
import com.sdds.plasma.homeds.styles.calendar.resolve
import com.sdds.sandbox.Property

internal object PlasmaHomedsCalendarVariationsCompose : ComposeStyleProvider<CalendarStyle>() {
    override val bindings: Set<Property<*>> =
        setOf(
            Property.SingleChoiceProperty(name = "size", value = "M", variants = listOf("L", "M", "S", "Xs")),
        )

    override val variations: Map<String, ComposeStyleReference<CalendarStyle>> =
        mapOf(
            "Calendar.L" to ComposeStyleReference { Calendar.L.style() },
            "Calendar.M" to ComposeStyleReference { Calendar.M.style() },
            "Calendar.S" to ComposeStyleReference { Calendar.S.style() },
            "Calendar.Xs" to ComposeStyleReference { Calendar.Xs.style() },
        )

    override fun resolveStyleKey(bindings: Map<String, Any?>): String {
        return CalendarStyles.resolve(
            size = when (bindings["size"]?.toString()) {
                "L" -> CalendarSize.L
                "M" -> CalendarSize.M
                "S" -> CalendarSize.S
                "Xs" -> CalendarSize.Xs
                else -> CalendarSize.M
            },
        ).key
    }
}
