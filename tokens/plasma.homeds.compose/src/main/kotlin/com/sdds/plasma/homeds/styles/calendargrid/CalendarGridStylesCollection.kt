// AUTO-GENERATED. DO NOT MODIFY this file.
@file:Suppress(
    "UndocumentedPublicClass",
    "UndocumentedPublicProperty",
    "ktlint:standard:max-line-length",
    "MatchingDeclarationName",
    "CyclomaticComplexMethod",
    "LongMethod",
)

package com.sdds.plasma.homeds.styles.calendargrid

import androidx.compose.runtime.Composable
import com.sdds.compose.uikit.CalendarGridStyle
import com.sdds.compose.uikit.CalendarGridStyleBuilder
import com.sdds.compose.uikit.style.modify
import com.sdds.compose.uikit.style.style
import kotlin.String
import kotlin.Suppress
import kotlin.Unit

/**
 * Вспомогательный объект для описания всех стилей компонента CalendarGrid
 */
public enum class CalendarGridStyles(
    public val key: String,
) {
    CalendarGridL("CalendarGrid.L"),
    CalendarGridM("CalendarGrid.M"),
    CalendarGridS("CalendarGrid.S"),
    CalendarGridXs("CalendarGrid.Xs"),
    ;

    /**
     * Typed API для подбора стиля calendar-grid
     */
    public companion object
}

/**
 * Возможные значения свойства size для calendar-grid
 */
public enum class CalendarGridSize {
    L,
    M,
    S,
    Xs,
}

/**
 * Возвращает [CalendarGridStyle] для [CalendarGridStyles]
 */
@Composable
public fun CalendarGridStyles.style(modify: @Composable CalendarGridStyleBuilder.() -> Unit = {}): CalendarGridStyle {
    val builder = when (this) {
        CalendarGridStyles.CalendarGridL -> CalendarGrid.L
        CalendarGridStyles.CalendarGridM -> CalendarGrid.M
        CalendarGridStyles.CalendarGridS -> CalendarGrid.S
        CalendarGridStyles.CalendarGridXs -> CalendarGrid.Xs
    }
    return builder.modify(modify).style()
}

/**
 * Возвращает экземпляр [CalendarGridStyles] для calendar-grid
 */
public fun CalendarGridStyles.Companion.resolve(size: CalendarGridSize = CalendarGridSize.M):
    CalendarGridStyles = when {
    size == CalendarGridSize.L -> CalendarGridStyles.CalendarGridL
    size == CalendarGridSize.M -> CalendarGridStyles.CalendarGridM
    size == CalendarGridSize.S -> CalendarGridStyles.CalendarGridS
    size == CalendarGridSize.Xs -> CalendarGridStyles.CalendarGridXs
    else -> error("Unsupported calendar-grid style combination")
}

/**
 * Возвращает [CalendarGridStyle] для calendar-grid
 */
@Composable
public fun CalendarGridStyles.Companion.style(
    size: CalendarGridSize = CalendarGridSize.M,
    modify: @Composable CalendarGridStyleBuilder.() -> Unit = {},
): CalendarGridStyle =
    resolve(size).style(modify)
