package com.sdds.plugin.themebuilder.internal.universal.compose

import com.sdds.plugin.themebuilder.internal.serializer.Serializer
import kotlinx.serialization.decodeFromString
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Тесты контракта сериализации [ComposeComponentMeta] в части состояний.
 *
 * Мета `uikit-compose-api-meta.json` умела переносить ровно один state-enum на компонент, теперь —
 * список (`CalendarGrid` размечен ролями ячейки и её дополнительными состояниями раздельно).
 * Библиотека и плагин обновляются независимо, поэтому читаются обе формы.
 */
class ComposeComponentMetaTest {

    private val json = Serializer.componentConfig

    @Test
    fun `читает мету со списком наборов состояний`() {
        val meta = json.decodeFromString<ComposeComponentMeta>(
            """
            {
              "componentName": "CalendarGrid",
              "qualifiedName": "com.sdds.compose.uikit.CalendarGridStyleBuilder",
              "resolvedTypes": [],
              "params": [],
              "stateEnum": ${gridItemRoleJson()},
              "stateEnums": [
                ${gridItemRoleJson()},
                ${gridItemExtraStateJson()}
              ]
            }
            """.trimIndent(),
        )

        assertEquals(
            listOf("GridItemRole", "GridItemExtraState"),
            meta.allStateEnums.map { stateEnum -> stateEnum.simpleName },
        )
    }

    @Test
    fun `читает устаревшую мету с единственным набором состояний`() {
        val meta = json.decodeFromString<ComposeComponentMeta>(
            """
            {
              "componentName": "CalendarGrid",
              "qualifiedName": "com.sdds.compose.uikit.CalendarGridStyleBuilder",
              "resolvedTypes": [],
              "params": [],
              "stateEnum": ${gridItemRoleJson()}
            }
            """.trimIndent(),
        )

        assertEquals(listOf("GridItemRole"), meta.allStateEnums.map { stateEnum -> stateEnum.simpleName })
    }

    @Test
    fun `список наборов состояний важнее устаревшего поля`() {
        val meta = json.decodeFromString<ComposeComponentMeta>(
            """
            {
              "componentName": "CalendarGrid",
              "qualifiedName": "com.sdds.compose.uikit.CalendarGridStyleBuilder",
              "resolvedTypes": [],
              "params": [],
              "stateEnum": null,
              "stateEnums": [
                ${gridItemExtraStateJson()}
              ]
            }
            """.trimIndent(),
        )

        assertEquals(listOf("GridItemExtraState"), meta.allStateEnums.map { stateEnum -> stateEnum.simpleName })
    }

    @Test
    fun `мета без состояний не даёт наборов`() {
        val meta = json.decodeFromString<ComposeComponentMeta>(
            """
            {
              "componentName": "Calendar",
              "qualifiedName": "com.sdds.compose.uikit.CalendarStyleBuilder",
              "resolvedTypes": [],
              "params": [],
              "stateEnum": null
            }
            """.trimIndent(),
        )

        assertEquals(emptyList<String>(), meta.allStateEnums.map { stateEnum -> stateEnum.simpleName })
    }

    private fun gridItemRoleJson() = """
        {
          "qualifiedName": "com.sdds.compose.uikit.internal.grid.GridItemRole",
          "simpleName": "GridItemRole",
          "values": [{ "name": "Single" }, { "name": "RangeStart", "configName": "range-start" }]
        }
    """.trimIndent()

    private fun gridItemExtraStateJson() = """
        {
          "qualifiedName": "com.sdds.compose.uikit.GridItemExtraState",
          "simpleName": "GridItemExtraState",
          "values": [{ "name": "OutOfPeriod" }, { "name": "Current" }]
        }
    """.trimIndent()
}
