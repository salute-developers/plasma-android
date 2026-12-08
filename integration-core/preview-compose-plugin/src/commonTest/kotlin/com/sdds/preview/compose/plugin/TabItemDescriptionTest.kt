package com.sdds.preview.compose.plugin

import com.sdds.compose.uikit.TabItemStyle
import com.sdds.compose.uikit.fixtures.stories.icontabitem.IconTabItemStory
import com.sdds.compose.uikit.fixtures.stories.tabitem.TabItemStory
import com.sdds.preview.compose.GeneratedStyleFactory
import com.sdds.preview.compose.generated.GeneratedPreviewStyleFactories
import com.sdds.preview.compose.previewComponent
import com.sdds.preview.contract.PreviewExamplePropertyDescription
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Проверяет доступность независимого переключателя иконки действия в свойствах примеров вкладок. */
class TabItemDescriptionTest {
    @Suppress("UNCHECKED_CAST")
    @Test
    fun `tab item exposes action independently of its start icon`() {
        val description = previewComponent(
            TabItemStory,
            GeneratedPreviewStyleFactories.all.getValue("TabItem") as GeneratedStyleFactory<TabItemStyle>,
        ).description

        assertTrue(PreviewExamplePropertyDescription.BooleanProperty("action", false) in description.properties)
        assertTrue(PreviewExamplePropertyDescription.BooleanProperty("startIcon", false) in description.properties)
        assertEquals(1, description.properties.count { it.name == "action" })
    }

    @Suppress("UNCHECKED_CAST")
    @Test
    fun `icon tab item retains its existing action control`() {
        val description = previewComponent(
            IconTabItemStory,
            GeneratedPreviewStyleFactories.all.getValue("IconTabItem") as GeneratedStyleFactory<TabItemStyle>,
        ).description

        assertTrue(PreviewExamplePropertyDescription.BooleanProperty("action", false) in description.properties)
    }
}
