package com.sdds.preview.compose

import androidx.compose.runtime.compositionLocalOf
import com.sdds.sandbox.Property
import kotlinx.serialization.json.JsonPrimitive

/** Получатель изменений аргументов примера при действиях пользователя в Compose. */
public val LocalPreviewExampleChange = compositionLocalOf<(Map<String, JsonPrimitive>) -> Unit> { {} }

/** Сериализует поддержанные аргументы примера для инспектора, не передавая выбор вариаций. */
internal fun List<Property<*>>.exampleValues(): Map<String, JsonPrimitive> =
    filter { it.enabled && it.name != "variant" && it.name != "appearance" }.associate { property ->
        property.name to when (property) {
            is Property.StringProperty -> JsonPrimitive(property.value)
            is Property.BooleanProperty -> JsonPrimitive(property.value)
            is Property.IntProperty -> JsonPrimitive(property.value)
            is Property.FloatProperty -> JsonPrimitive(property.value)
            is Property.SingleChoiceProperty -> JsonPrimitive(property.value)
        }
    }
