package com.sdds.plugin.themebuilder.internal.universal.compose

import com.sdds.plugin.themebuilder.internal.universal.Shadow
import com.sdds.plugin.themebuilder.internal.universal.StringState
import com.sdds.plugin.themebuilder.internal.universal.compose.mappers.ShadowPropertyMapper
import org.junit.Assert.assertEquals
import org.junit.Test

class ShadowPropertyMapperTest {

    @Test
    fun `возвращает shadow без состояний`() {
        val underTest = ShadowPropertyMapper(
            stateEnums = emptyList(),
            themeClassName = "TestTheme",
        )

        val builderCall = underTest.map(
            meta = shadowParam("shadow"),
            tokenValue = Shadow("soft.card"),
            variationId = "",
        )

        assertEquals(
            "shadow(TestTheme.shadows.softCard)",
            builderCall,
        )
    }

    @Test
    fun `возвращает shadow с состояниями`() {
        val underTest = ShadowPropertyMapper(
            stateEnums = emptyList(),
            themeClassName = "TestTheme",
        )

        val builderCall = underTest.map(
            meta = shadowParam("shadow"),
            tokenValue = Shadow(
                value = "soft.card",
                states = listOf(
                    StringState(state = listOf("pressed"), value = "hard.card"),
                    StringState(
                        state = listOf("pressed", "hovered"),
                        value = "hard.modal",
                    ),
                ),
            ),
            variationId = "",
        )

        assertEquals(
            "shadow(TestTheme.shadows.softCard.asStatefulValue(setOf(InteractiveState.Pressed) to " +
                "TestTheme.shadows.hardCard, setOf(InteractiveState.Pressed, InteractiveState.Hovered) to " +
                "TestTheme.shadows.hardModal))",
            builderCall,
        )
    }

    @Test
    fun `возвращает shadow с кастомным stateEnum`() {
        val underTest = ShadowPropertyMapper(
            stateEnums = listOf(
                ComposeStateEnum(
                    qualifiedName = "com.test.CardState",
                    simpleName = "CardState",
                    values = listOf(ComposeEnumValueInfo(name = "Elevated", configName = "elevated")),
                ),
            ),
            themeClassName = "TestTheme",
        )

        val builderCall = underTest.map(
            meta = shadowParam("shadow"),
            tokenValue = Shadow(
                value = "soft.card",
                states = listOf(
                    StringState(state = listOf("elevated"), value = "hard.card"),
                ),
            ),
            variationId = "",
        )

        assertEquals(
            "shadow(TestTheme.shadows.softCard.asStatefulValue(" +
                "setOf(CardState.Elevated) to TestTheme.shadows.hardCard))",
            builderCall,
        )
    }

    private fun shadowParam(methodName: String) = ComposeShadowPropertyMeta(
        id = "",
        methodName = methodName,
        paramName = "",
        paramQualifiedType = "",
        paramSimpleType = "",
        group = "",
    )
}
