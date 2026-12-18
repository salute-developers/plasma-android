// AUTO-GENERATED. DO NOT MODIFY this file.
@file:Suppress(
    "UndocumentedPublicClass",
    "UndocumentedPublicProperty",
    "ktlint:standard:max-line-length",
    "MatchingDeclarationName",
    "CyclomaticComplexMethod",
    "LongMethod",
)

package com.sdds.plasma.homeds.styles.calendar

import androidx.compose.runtime.Composable
import com.sdds.compose.uikit.CalendarStyle
import com.sdds.compose.uikit.CalendarStyleBuilder
import com.sdds.compose.uikit.style.modify
import com.sdds.compose.uikit.style.style
import kotlin.String
import kotlin.Suppress
import kotlin.Unit

/**
 * Вспомогательный объект для описания всех стилей компонента Calendar
 */
public enum class CalendarStyles(
    public val key: String,
) {
    CalendarL("Calendar.L"),
    CalendarM("Calendar.M"),
    CalendarS("Calendar.S"),
    CalendarXs("Calendar.Xs"),
    ;

    /**
     * Typed API для подбора стиля calendar
     */
    public companion object
}

/**
 * Возможные значения свойства size для calendar
 */
public enum class CalendarSize {
    L,
    M,
    S,
    Xs,
}

/**
 * Возвращает [CalendarStyle] для [CalendarStyles]
 */
@Composable
public fun CalendarStyles.style(modify: @Composable CalendarStyleBuilder.() -> Unit = {}): CalendarStyle {
    val builder = when (this) {
        CalendarStyles.CalendarL -> Calendar.L
        CalendarStyles.CalendarM -> Calendar.M
        CalendarStyles.CalendarS -> Calendar.S
        CalendarStyles.CalendarXs -> Calendar.Xs
    }
    return builder.modify(modify).style()
}

/**
 * Возвращает экземпляр [CalendarStyles] для calendar
 */
public fun CalendarStyles.Companion.resolve(size: CalendarSize = CalendarSize.M): CalendarStyles =
    when {
        size == CalendarSize.L -> CalendarStyles.CalendarL
        size == CalendarSize.M -> CalendarStyles.CalendarM
        size == CalendarSize.S -> CalendarStyles.CalendarS
        size == CalendarSize.Xs -> CalendarStyles.CalendarXs
        else -> error("Unsupported calendar style combination")
    }

/**
 * Возвращает [CalendarStyle] для calendar
 */
@Composable
public fun CalendarStyles.Companion.style(
    size: CalendarSize = CalendarSize.M,
    modify: @Composable
    CalendarStyleBuilder.() -> Unit = {},
): CalendarStyle = resolve(size).style(modify)
