package com.sdds.preview.compose

import com.sdds.compose.uikit.FormTitlePlacement
import com.sdds.compose.uikit.TextFieldType
import com.sdds.preview.contract.PreviewPropertySource
import com.sdds.preview.contract.PreviewPropertyValue
import kotlinx.serialization.json.JsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PreviewEnumTest {
    private fun value(name: String) = PreviewPropertyValue(PreviewPropertySource.Literal(JsonPrimitive(name)))

    @Test
    fun `authored enum aliases use the same suffix rule as Theme Builder`() {
        val titles = FormTitlePlacement.entries.associateBy { it.name }
        assertEquals(FormTitlePlacement.None, value("title-none").enumValue(titles))
        assertEquals(FormTitlePlacement.Start, value("title-start").enumValue(titles))
        val fields = TextFieldType.entries.associateBy { it.name }
        assertEquals(TextFieldType.RequiredStart, value("required-start").enumValue(fields))
        assertNull(value("missing").enumValue(fields))
    }
}
