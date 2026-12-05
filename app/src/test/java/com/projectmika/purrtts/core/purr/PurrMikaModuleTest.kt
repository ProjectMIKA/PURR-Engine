package com.projectmika.purrtts.core.purr

import java.io.File
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * MIKA'S OWN VOICE MODULE (v2.10.0) - guards the shipped voice packs, the module catalog
 * entries, the Capability-vs-Activation gating, and the letter-prefix pronunciation law.
 */
class PurrMikaModuleTest {

    private fun newRepo(): Pair<PurrProfileRepository, File> {
        val dir = Files.createTempDirectory("purr_mika_module").toFile()
        return PurrProfileRepository(dir) to dir
    }

    // -------------------- pronunciation law --------------------

    @Test
    fun `single letter stutter prefixes speak as sounds never letter names`() {
        assertEquals("wuh-wait", PurrTextProcessor.pronounceLetterHyphenPrefixes("W-wait"))
        assertEquals("buh-but", PurrTextProcessor.pronounceLetterHyphenPrefixes("B-but"))
        assertEquals("nn-no", PurrTextProcessor.pronounceLetterHyphenPrefixes("N-no"))
    }

    @Test
    fun `letter law leaves compound words intact`() {
        assertEquals("co-worker", PurrTextProcessor.pronounceLetterHyphenPrefixes("co-worker"))
        assertEquals("state-of-the-art", PurrTextProcessor.pronounceLetterHyphenPrefixes("state-of-the-art"))
    }

    @Test
    fun `letter law pronounces letter-prefixed real words correctly`() {
        // Letter-name compounds already read correctly on every engine - the law must not
        // touch them (only stutter-shaped prefixes are rescued).
        assertEquals("X-ray", PurrTextProcessor.pronounceLetterHyphenPrefixes("X-ray"))
        assertEquals("T-shirt", PurrTextProcessor.pronounceLetterHyphenPrefixes("T-shirt"))
        assertEquals("V-neck", PurrTextProcessor.pronounceLetterHyphenPrefixes("V-neck"))
    }

    @Test
    fun `letter law leaves vowel stutters for the organic stutter translator`() {
        // "O-oh" is a vowel stutter: the letter name ("oh") already IS the right sound, and
        // the organic stutter translator owns that path (-> "oh-oh" when stutters are on).
        assertEquals("O-oh", PurrTextProcessor.pronounceLetterHyphenPrefixes("O-oh"))
        assertEquals("A-ah", PurrTextProcessor.pronounceLetterHyphenPrefixes("A-ah"))
    }

    // -------------------- catalog + shipped voices --------------------

    @Test
    fun `mika module cartridge is built in and leads the tts bay`() {
        val spec = PurrDefaultPresets.modelCatalog().firstOrNull { it.id == PurrDefaultPresets.MIKA_VOICE_MODULE_ID }
        assertTrue("MIKA module spec must exist", spec != null)
        assertTrue("MIKA module must be a built-in OS cartridge", spec!!.isBuiltInOsCartridge)
        // ✨ v2.10.1: single canonical home = TTS, top of the bay, pawprint identity.
        assertEquals(CartridgeCategory.TTS, spec.category)
        assertTrue("no cross-listing: one home only", spec.additionalCategories.isEmpty())
        assertEquals("MIKA-1", spec.romCode)
        assertEquals("PAWPRINT", spec.badge)
        assertEquals("MIKA_PAWPRINT", spec.name)
        val firstTtsMain = PurrDefaultPresets.modelCatalog()
            .first { !it.isSubCartridge && it.category == CartridgeCategory.TTS }
        assertEquals("MIKA-1 must lead the TTS bay", PurrDefaultPresets.MIKA_VOICE_MODULE_ID, firstTtsMain.id)
    }

    @Test
    fun `17b base clone engine spec exists with pinned assets`() {
        val spec = PurrDefaultPresets.modelCatalog().firstOrNull { it.id == PurrDefaultPresets.MIKA_ENGINE_17B }
        assertTrue("1.7B base spec must exist", spec != null)
        assertTrue(spec!!.requiredSubCartridgeOrSelfIsSub())
        assertTrue(spec.extraAssets.isNotEmpty())
        assertEquals(64, spec.expectedSha256.length)
    }

    private fun com.projectmika.purrtts.core.purr.ModelBundleSpec.requiredSubCartridgeOrSelfIsSub(): Boolean = isSubCartridge

    @Test
    fun `shipped voice factory wires both tiers to their engines`() {
        val voices = PurrDefaultPresets.mikaShippedVoices("/x/mika_ref_06b.wav", "/x/mika_ref_17b.wav")
        assertEquals(2, voices.size)
        val prime = voices.first { it.id == PurrDefaultPresets.MIKA_PRIME_VOICE_ID }
        val max = voices.first { it.id == PurrDefaultPresets.MIKA_MAX_VOICE_ID }
        assertEquals(PurrDefaultPresets.MIKA_ENGINE_06B, prime.resolvedCloneEngineId)
        assertEquals(PurrDefaultPresets.MIKA_ENGINE_17B, max.resolvedCloneEngineId)
        assertEquals(PurrDefaultPresets.MIKA_REF_TRANSCRIPT, prime.referenceTranscript)
    }

    // -------------------- capability-vs-activation --------------------

    @Test
    fun `shipped clones register without touching bay or active profile`() {
        val (repo, dir) = newRepo()
        try {
            val before = repo.state.value
            repo.ensureShippedClones(PurrDefaultPresets.mikaShippedVoices("/x/a.wav", "/x/b.wav"))
            val after = repo.state.value
            assertTrue(after.clonedVoices.any { it.id == PurrDefaultPresets.MIKA_PRIME_VOICE_ID })
            assertEquals(before.activeProfileId, after.activeProfileId)
            assertEquals(before.slottedCartridges, after.slottedCartridges)
            assertEquals(before.enabledSubCartridges, after.enabledSubCartridges)
            // Idempotent re-registration never duplicates.
            repo.ensureShippedClones(PurrDefaultPresets.mikaShippedVoices("/x/a.wav", "/x/b.wav"))
            assertEquals(1, repo.state.value.clonedVoices.count { it.id == PurrDefaultPresets.MIKA_PRIME_VOICE_ID })
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `shipped mika voices surface only when their engine is installed`() {
        val (repo, dir) = newRepo()
        try {
            repo.ensureShippedClones(PurrDefaultPresets.mikaShippedVoices("/x/a.wav", "/x/b.wav"))
            assertFalse(
                "MIKA must be hidden while the 0.6B engine is missing",
                repo.allAvailableVoices().any { it.id == PurrDefaultPresets.MIKA_PRIME_VOICE_ID }
            )
            repo.updateModelState(
                PurrDefaultPresets.MIKA_ENGINE_06B,
                ModelBundleState(
                    PurrDefaultPresets.MIKA_ENGINE_06B,
                    DownloadState.INSTALLED,
                    sha256Verified = true,
                    localPath = "/models/x"
                )
            )
            assertTrue(
                "MIKA must surface once the engine is installed",
                repo.allAvailableVoices().any { it.id == PurrDefaultPresets.MIKA_PRIME_VOICE_ID }
            )
            assertFalse(
                "Max must stay hidden until ITS engine is installed",
                repo.allAvailableVoices().any { it.id == PurrDefaultPresets.MIKA_MAX_VOICE_ID }
            )
        } finally {
            dir.deleteRecursively()
        }
    }
}
