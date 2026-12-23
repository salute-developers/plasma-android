package com.sdds.icons.registry

import com.sdds.icons.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File

@Suppress("DEPRECATION")
class SddsIconRegistryTest {
    @Test
    fun resolvesIosNamesIgnoringCase() {
        assertEquals(R.drawable.ic_close_16, SddsIconRegistry.resolve("close", IconSize.SIZE_16))
        assertEquals(R.drawable.ic_arrow_back_24, SddsIconRegistry.resolve("ArrowBack", IconSize.SIZE_24))
        assertEquals(
            R.drawable.ic_eye_closed_outline_36,
            SddsIconRegistry.resolve("eyeClosedOutline", IconSize.SIZE_36),
        )
        assertEquals(R.drawable.ic_q_r_code_24, SddsIconRegistry.resolve("QRCode", IconSize.SIZE_24))
        assertEquals(R.drawable.ic_sb_boom_cast_24, SddsIconRegistry.resolve("sbBoomCast", IconSize.SIZE_24))
        assertEquals(R.drawable.ic_sb_box_top_outline_16, SddsIconRegistry.resolve("sbBoxTopOutline", IconSize.SIZE_16))
        assertEquals(R.drawable.ic_pressure2_5_24, SddsIconRegistry.resolve("pressure25", IconSize.SIZE_24))
    }

    @Test
    fun resolvesEveryDrawableIncludingCollisions() {
        val files = File("src/main/res/drawable").listFiles().orEmpty()
            .filter { it.extension == "xml" }
            .map { it.nameWithoutExtension }
            .toSet()
        val ids = R.drawable::class.java.fields.associate { it.name to it.getInt(null) }
        assertEquals("XML resources and R.drawable must match", files, ids.keys)

        val aliases = collisionAliases()
        assertEquals("Missing collision resources", emptySet<String>(), aliases.keys - files)
        for (resource in files.sorted()) {
            val parts = resource.removePrefix("ic_").split('_')
            val name = parts.dropLast(1).joinToString("") { it.replaceFirstChar(Char::uppercaseChar) }
            val size = requireNotNull(IconSize.fromValue(parts.last().toInt())) { resource }
            val expected = aliases[resource] ?: resource
            val id = ids.getValue(expected)
            for (input in listOf(name, name.replaceFirstChar(Char::lowercaseChar))) {
                assertEquals(
                    "$resource: resolve($input, $size) must return $expected",
                    id,
                    SddsIconRegistry.resolve(input, size),
                )
            }
        }
    }

    private fun collisionAliases(): Map<String, String> = buildMap {
        for (size in listOf(16, 24, 36)) {
            put("ic_sbboom_cast_$size", "ic_sb_boom_cast_$size")
            put("ic_sbboom_error_$size", "ic_sb_boom_error_$size")
            put("ic_sbboom_mini_cast_outline_$size", "ic_sb_boom_mini_cast_outline_$size")
            put("ic_sbboom_mini_error_fill_$size", "ic_sb_boom_mini_error_fill_$size")
            put("ic_sbboom_mini_error_outline_$size", "ic_sb_boom_mini_error_outline_$size")
            put("ic_sbbox_top_outline_$size", "ic_sb_box_top_outline_$size")
        }
    }

    @Test
    fun parsesOnlySupportedSizes() {
        assertEquals(IconSize.SIZE_16, IconSize.fromValue(16))
        assertEquals(IconSize.SIZE_24, IconSize.fromValue(24))
        assertEquals(IconSize.SIZE_36, IconSize.fromValue(36))
        assertNull(IconSize.fromValue(32))
    }

    @Test
    fun missingVariantReturnsNull() {
        assertNull(SddsIconRegistry.resolve("unknownIcon", IconSize.SIZE_24))
        assertNull(SddsIconRegistry.resolve("", IconSize.SIZE_24))
        assertNull(SddsIconRegistry.resolve("click", IconSize.SIZE_16))
        assertNull(SddsIconRegistry.resolve("close24", IconSize.SIZE_24))
    }
}
