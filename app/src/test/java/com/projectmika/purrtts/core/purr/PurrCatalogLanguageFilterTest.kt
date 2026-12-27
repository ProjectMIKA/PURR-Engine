package com.projectmika.purrtts.core.purr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * ✨ BAY LANGUAGE FILTER TESTS (v2.13.02) — pure derivation + filter predicate.
 * Runs against the REAL built-in catalog so a new voice pack that forgets its
 * languageCode tag fails here, not on a user's phone.
 */
class PurrCatalogLanguageFilterTest {

    private val catalog = PurrDefaultPresets.modelCatalog()
    private val voices = PurrDefaultPresets.builtInVoices()

    @Test
    fun `languagePrefix extracts ISO 639 base`() {
        assertEquals("en", languagePrefix("en-US"))
        assertEquals("zh", languagePrefix("zh-CN"))
        assertEquals("ru", languagePrefix("ru-RU"))
        assertEquals("en", languagePrefix("en_GB"))
        assertEquals("en", languagePrefix("EN-us"))
        assertEquals(null, languagePrefix(""))
        assertEquals(null, languagePrefix("42"))
    }

    @Test
    fun `international piper sub-cartridges derive their language`() {
        val ru = catalog.first { it.id == "sub_piper_irina" }
        assertEquals(setOf("ru"), specLanguages(ru, catalog, voices))
        val ar = catalog.first { it.id == "sub_piper_kareem" }
        assertEquals(setOf("ar"), specLanguages(ar, catalog, voices))
        val vi = catalog.first { it.id == "sub_piper_vais1000" }
        assertEquals(setOf("vi"), specLanguages(vi, catalog, voices))
        val hi = catalog.first { it.id == "sub_piper_pratham" }
        assertEquals(setOf("hi"), specLanguages(hi, catalog, voices))
    }

    @Test
    fun `piper hub inherits every sub-cartridge language`() {
        val piper = catalog.first { it.id == "rom_piper" }
        val langs = specLanguages(piper, catalog, voices)
        // English legacy voices + the Piper World first wave must all surface.
        assertTrue("en" in langs)
        for (code in listOf("ru", "ar", "uk", "pl", "nl", "tr", "fa", "pt", "vi", "hi")) {
            assertTrue("piper hub missing $code", code in langs)
        }
    }

    @Test
    fun `every non-system spec with voices yields a non-empty language set`() {
        val empty = catalog.filter { spec ->
            spec.id != "rom_core_os" &&
                specLanguages(spec, catalog, voices).isEmpty()
        }
        // Cartridges without static voice entries are allowed (clone-engine hubs etc.),
        // but anything the voice catalog actually references must tag its language.
        val referenced = empty.filter { spec ->
            voices.any { it.cartridgeId == spec.id || it.requiredSubCartridgeId == spec.id }
        }
        assertTrue(
            "voice-referenced specs without languages: ${referenced.map { it.id }}",
            referenced.isEmpty()
        )
    }

    @Test
    fun `filter semantics - ALL passes everything, universal core_os always passes`() {
        val spec = catalog.first { it.id == "rom_piper" }
        assertTrue(matchesLanguageFilter(spec, setOf("en", "ru"), "ALL"))
        assertTrue(matchesLanguageFilter(spec, setOf("en", "ru"), "ru"))
        assertFalse(matchesLanguageFilter(spec, setOf("en"), "ru"))
        val coreOs = catalog.first { it.id == "rom_core_os" }
        assertTrue(matchesLanguageFilter(coreOs, emptySet(), "ALL"))
        assertTrue(matchesLanguageFilter(coreOs, emptySet(), "ru"))
        assertTrue(matchesLanguageFilter(coreOs, emptySet(), "sw"))
    }

    @Test
    fun `endonyms are non-blank and self-translating`() {
        for (code in specLanguageCodesPresent()) {
            assertTrue("blank endonym for $code", languageEndonym(code).isNotBlank())
            assertTrue("endonym leaked a code: $code", languageEndonym(code) != code || code !in LANGUAGE_ENDONYMS)
        }
    }

    private fun specLanguageCodesPresent(): Set<String> =
        catalog.flatMap { specLanguages(it, catalog, voices) }.toSet()
}
