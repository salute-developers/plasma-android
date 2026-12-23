package com.sdds.icons.registry

import com.sdds.icons.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

@Suppress("DEPRECATION")
class IosIconContractTest {

    private val canonicalNames = readLines("/canonical-icon-names.txt")
    private val iosNames = readLines("/ios-icon-names.tsv")

    @Test
    fun canonicalNamesMatchIosContractExactly() {
        // SDDSIcons/Generated/Assets.swift, plasma-ios @ f3a6b3c03. Обновлять вместе со снимком.
        assertEquals(1459, canonicalNames.size)
        assertEquals(iosNames.map { it.substringBefore('\t') }, canonicalNames)
        assertEquals("Duplicate icon name", canonicalNames.size, canonicalNames.distinctBy { it.lowercase() }.size)
    }

    @Test
    fun resolvesEveryCanonicalNameToExpectedDrawableInEverySize() {
        val bases = iosNames.associate { it.substringBefore('\t') to it.substringAfter('\t') }
        val drawables = R.drawable::class.java.fields.associate { it.name to it.getInt(null) }
        for (name in canonicalNames) {
            for (size in IconSize.entries) {
                val resource = "${bases.getValue(name)}_${size.value}"
                val expected = drawables.getValue(resource)
                assertNotEquals(resource, 0, expected)
                assertEquals(
                    "resolve($name, ${size.value}) must return $resource",
                    expected,
                    SddsIconRegistry.resolve(name, size),
                )
            }
        }
    }

    private fun readLines(path: String): List<String> =
        requireNotNull(javaClass.getResourceAsStream(path)) { path }.bufferedReader().use { it.readLines() }
}
