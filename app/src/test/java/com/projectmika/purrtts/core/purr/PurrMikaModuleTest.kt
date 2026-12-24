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
        // v2.10.2: the pawprint is a GLYPH, not a spelled-out name - identity restored.
        assertEquals("MIKA_SIGNATURE", spec.badge)
        assertEquals("MIKA'S_OWN_VOICE", spec.name)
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
        val voices = PurrDefaultPresets.mikaShippedVoices("/x/mika_ref_06b.wav", "/x/mika_ref_17b.wav", "/x/mika_ref_lite.wav")
        // v2.11.0: LITE joined the family - three tiers ship now.
        assertEquals(3, voices.size)
        val lite = voices.first { it.id == PurrDefaultPresets.MIKA_LITE_VOICE_ID }
        assertEquals(PurrDefaultPresets.MIKA_ENGINE_LITE, lite.cloneEngineId)
        assertEquals(SherpaModelFamily.POCKET_TTS, lite.family)
        val prime = voices.first { it.id == PurrDefaultPresets.MIKA_PRIME_VOICE_ID }
        val max = voices.first { it.id == PurrDefaultPresets.MIKA_MAX_VOICE_ID }
        assertEquals(PurrDefaultPresets.MIKA_ENGINE_06B, prime.resolvedCloneEngineId)
        assertEquals(PurrDefaultPresets.MIKA_ENGINE_17B, max.resolvedCloneEngineId)
        assertEquals(PurrDefaultPresets.MIKA_REF_TRANSCRIPT, prime.referenceTranscript)
    }

    @Test
    fun `shipped mika tiers home under her module cartridge`() {
        // v2.10.2 HOME LAW: the preferred-voice picker filters by cartridgeId. Before the
        // re-home these descriptors pointed at the Qwen hub and the module card rendered
        // "No voices found for MIKA..." even while her engine was installed and speaking.
        val (repo, dir) = newRepo()
        try {
            repo.ensureShippedClones(PurrDefaultPresets.mikaShippedVoices("/x/a.wav", "/x/b.wav", "/x/c.wav"))
            repo.updateModelState(
                PurrDefaultPresets.MIKA_ENGINE_06B,
                ModelBundleState(
                    PurrDefaultPresets.MIKA_ENGINE_06B,
                    DownloadState.INSTALLED,
                    sha256Verified = true,
                    localPath = "/models/x"
                )
            )
            val visibleTiers = repo.allAvailableVoices()
                .filter { it.id in PurrDefaultPresets.MIKA_SHIPPED_VOICE_IDS }
            assertEquals(1, visibleTiers.size) // PRIME only - MAX engine still missing
            visibleTiers.forEach { descriptor ->
                assertEquals(
                    "MIKA tier must home under rom_mika_voice",
                    PurrDefaultPresets.MIKA_VOICE_MODULE_ID,
                    descriptor.cartridgeId
                )
            }
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `lite engine spec is pinned to the exported bundle`() {
        // v2.11.1: LITE re-exported from the REAL weights (v2.11.0's bundle was traced
        // from the wrong model and played static on device). Runtime A/B gate PASS,
        // 2026-12-07 - sha256 must match the rebuilt int8 bundle exactly.
        // v2.12.01 BETA: EOS-decision floor (the stop Gemm stays fp32 in the int8 graph;
        // over-generation scar) + app-pinned num_steps=4. Gate: 7/7 lines at ns4 and ns5
        // including the audition line. New engine tar = new pin.
        // v2.12.02 BETA (2026-12-12): THE STUDENT — 6L depth-distill (rung 5000) replaces the
        // 24L bundle; her stop signal is trained on HER corpus; 88.6 MB int8 tar; gate 7/7
        // with the audition line at 7.15s (vs the 13.66s fp32 scar). New tar = new pin.
        val spec = PurrDefaultPresets.modelCatalog().firstOrNull { it.id == PurrDefaultPresets.MIKA_ENGINE_LITE }
        assertTrue("LITE engine spec must exist", spec != null)
        assertTrue(spec!!.isSubCartridge)
        assertEquals(PurrDefaultPresets.MIKA_VOICE_MODULE_ID, spec.parentCartridgeId)
        assertEquals(BackendType.SHERPA_ONNX, spec.backend)
        assertEquals(SherpaModelFamily.POCKET_TTS, spec.sherpaFamily)
        assertEquals(
            "1a4644e312cda06dfcb2f8ba9618df18f2d60499e36ea0636380a5693ba11101",
            spec.expectedSha256
        )
        assertEquals("sherpa-onnx-pocket-tts-mika24l-int8.tar.bz2", spec.fileName)
        assertEquals(CartridgeCategory.TTS, spec.category)
        // v2.13 STABLE (2026-12-23): GRADUATION RE-PIN - the tar is re-attached to the stable
        // release (byte-identical, same SHA) so the pin never depends on a prerelease asset.
        assertTrue(
            "engine asset must live on the stable v2.13 release",
            spec.downloadUrl.contains("releases/download/v2.13/")
        )
        assertTrue(
            "graduation law: the stable pin must never point at a prerelease asset",
            !spec.downloadUrl.contains("-beta")
        )
    }

    @Test
    fun `17b base engine pins a per-tree speaker encoder`() {
        // v2.10.2 SHA LAW: base/ and base_small/ ship DIFFERENT speaker encoders. The
        // shared helper's literal (base_small pin) made every MAX install fail verification
        // after the full multi-GB download - invisible on the old tier chips.
        val catalog = PurrDefaultPresets.modelCatalog()
        val maxSpec = catalog.first { it.id == PurrDefaultPresets.MIKA_ENGINE_17B }
        val primeSpec = catalog.first { it.id == PurrDefaultPresets.MIKA_ENGINE_06B }
        fun speakerPin(spec: ModelBundleSpec): String =
            spec.extraAssets.first { it.relativePath == "qwen3_tts_speaker_encoder.fp16.onnx" }.expectedSha256
        assertEquals(
            "b4df6ba9da2b06cb8cf9c85abc74c6434e4ea5ef6b8da8c2d013788c83896a5c",
            speakerPin(maxSpec)
        )
        assertTrue(
            "tiers must NOT share a speaker-encoder pin (different trees)",
            speakerPin(maxSpec) != speakerPin(primeSpec)
        )
        val codecPins = maxSpec.extraAssets.filter { it.relativePath.contains("codec_embedding_") }
        assertEquals(16, codecPins.size)
        assertEquals(16, codecPins.map { it.expectedSha256 }.toSet().size)
        assertTrue(codecPins.all { it.expectedSha256.length == 64 })
    }

    // -------------------- capability-vs-activation --------------------

    @Test
    fun `shipped clones register without touching bay or active profile`() {
        val (repo, dir) = newRepo()
        try {
            val before = repo.state.value
            repo.ensureShippedClones(PurrDefaultPresets.mikaShippedVoices("/x/a.wav", "/x/b.wav", "/x/c.wav"))
            val after = repo.state.value
            assertTrue(after.clonedVoices.any { it.id == PurrDefaultPresets.MIKA_PRIME_VOICE_ID })
            assertEquals(before.activeProfileId, after.activeProfileId)
            assertEquals(before.slottedCartridges, after.slottedCartridges)
            assertEquals(before.enabledSubCartridges, after.enabledSubCartridges)
            // Idempotent re-registration never duplicates.
            repo.ensureShippedClones(PurrDefaultPresets.mikaShippedVoices("/x/a.wav", "/x/b.wav", "/x/c.wav"))
            assertEquals(1, repo.state.value.clonedVoices.count { it.id == PurrDefaultPresets.MIKA_PRIME_VOICE_ID })
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `shipped mika voices surface only when their engine is installed`() {
        val (repo, dir) = newRepo()
        try {
            repo.ensureShippedClones(PurrDefaultPresets.mikaShippedVoices("/x/a.wav", "/x/b.wav", "/x/c.wav"))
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
