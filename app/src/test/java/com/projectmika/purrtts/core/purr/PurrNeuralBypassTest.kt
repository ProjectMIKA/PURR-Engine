package com.projectmika.purrtts.core.purr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * ✨ PURE-JVM TESTS FOR THE NEURAL PURE BYPASS (v1.8.3+) ✨
 * `shouldBypassEnhancers` is the master Neural Pure bypass for heavyweight voices (including
 * Zonos3/Zonos1 engines and clones). The old two-gate split (`shouldBypassSlang` + profile
 * `slangDuringNeuralPure`) is retired: with the three-way bender split, SLANG is the only
 * enhancer that survives Neural Pure on flagship voices (governed solely by the profile's
 * `enableSlang` toggle — enforced inside PurrTextProcessor.process()), while honorifics &
 * stutters stay bypassed with the rest.
 */
class PurrNeuralBypassTest {

    private fun profile(
        voiceId: String,
        autoBypass: Boolean = true,
        backend: BackendType = BackendType.CORE_OS,
        cartridgeId: String = "rom_core_os"
    ): PurrProfile = PurrProfile(id = "test", name = "Test").copy(
        primaryVoiceId = voiceId,
        preferredBackend = backend,
        selectedCartridgeId = cartridgeId,
        autoBypassEnhancersForNeuralModels = autoBypass
    )

    @Test
    fun `qwen3 voice is detected as an advanced neural voice`() {
        assertTrue(PurrNeuralBypass.isAdvancedNeuralVoice(profile("qwen3_vivian")))
    }

    @Test
    fun `classic kokoro voice is not an advanced neural voice`() {
        assertFalse(PurrNeuralBypass.isAdvancedNeuralVoice(profile("af_heart")))
    }

    @Test
    fun `neural pure bypasses enhancers on flagship voices by default`() {
        assertTrue(PurrNeuralBypass.shouldBypassEnhancers(profile("qwen3_vivian")))
    }

    @Test
    fun `master toggle off disables the whole bypass`() {
        assertFalse(PurrNeuralBypass.shouldBypassEnhancers(profile("qwen3_vivian", autoBypass = false)))
    }

    @Test
    fun `zonos3 voice prefix cartridge and backend are omitted from purr mode`() {
        assertTrue(PurrNeuralBypass.isAdvancedNeuralVoice(profile("zonos3_cillian")))
        assertTrue(PurrNeuralBypass.isAdvancedNeuralVoice(profile("core_os_auto", cartridgeId = "rom_zonos3_mini")))
        assertTrue(PurrNeuralBypass.isAdvancedNeuralVoice(profile("core_os_auto", cartridgeId = "sub_zonos3_clone")))
        assertTrue(PurrNeuralBypass.isAdvancedNeuralVoice(profile("core_os_auto", backend = BackendType.ZONOS3_NATIVE)))
        assertTrue(
            PurrNeuralBypass.shouldBypassEnhancers(
                profile(
                    voiceId = "zonos3_cillian",
                    backend = BackendType.ZONOS3_NATIVE,
                    cartridgeId = "rom_zonos3_mini"
                )
            )
        )
        assertFalse(
            PurrNeuralBypass.shouldBypassEnhancers(
                profile(
                    voiceId = "zonos3_cillian",
                    autoBypass = false,
                    backend = BackendType.ZONOS3_NATIVE,
                    cartridgeId = "rom_zonos3_mini"
                )
            )
        )
    }

    @Test
    fun `zonos1 backend cartridge and voice prefix are omitted from purr mode`() {
        assertTrue(PurrNeuralBypass.isAdvancedNeuralVoice(profile("core_os_auto", backend = BackendType.ZONOS1_NATIVE)))
        assertTrue(PurrNeuralBypass.isAdvancedNeuralVoice(profile("core_os_auto", cartridgeId = "rom_zonos1_studio")))
        assertTrue(PurrNeuralBypass.isAdvancedNeuralVoice(profile("core_os_auto", cartridgeId = "sub_zonos1_q4_lite")))
        assertTrue(PurrNeuralBypass.isAdvancedNeuralVoice(profile("zonos1_custom")))
        assertTrue(
            PurrNeuralBypass.shouldBypassEnhancers(
                profile(
                    voiceId = "zonos1_custom",
                    backend = BackendType.ZONOS1_NATIVE,
                    cartridgeId = "rom_zonos1_studio"
                )
            )
        )
        assertFalse(
            PurrNeuralBypass.shouldBypassEnhancers(
                profile(
                    voiceId = "zonos1_custom",
                    autoBypass = false,
                    backend = BackendType.ZONOS1_NATIVE,
                    cartridgeId = "rom_zonos1_studio"
                )
            )
        )
    }

    @Test
    fun `zonos3 and zonos1 clones are omitted from purr mode via clone engine id`() {
        val zonos3Clone = ClonedVoiceProfile(
            id = "clone_z3",
            displayName = "Z3 Clone",
            family = SherpaModelFamily.ZONOS3,
            cloneEngineId = "sub_zonos3_clone",
            referenceWavPath = "/tmp/z3.wav",
            referenceTranscript = "hello"
        )
        val zonos1Clone = ClonedVoiceProfile(
            id = "clone_z1",
            displayName = "Z1 Clone",
            family = SherpaModelFamily.ZONOS1,
            cloneEngineId = "rom_zonos1_studio",
            referenceWavPath = "/tmp/z1.wav",
            referenceTranscript = "hello"
        )
        val pocketClone = ClonedVoiceProfile(
            id = "clone_pocket",
            displayName = "Pocket Clone",
            family = SherpaModelFamily.POCKET_TTS,
            cloneEngineId = "rom_pocket_tts",
            referenceWavPath = "/tmp/pocket.wav",
            referenceTranscript = "hello"
        )
        val clones = listOf(zonos3Clone, zonos1Clone, pocketClone)

        assertTrue(PurrNeuralBypass.isAdvancedNeuralVoice(profile("clone_z3"), clones))
        assertTrue(PurrNeuralBypass.shouldBypassEnhancers(profile("clone_z3"), clones))
        assertTrue(PurrNeuralBypass.isAdvancedNeuralVoice(profile("clone_z1"), clones))
        assertTrue(PurrNeuralBypass.shouldBypassEnhancers(profile("clone_z1"), clones))
        assertFalse(PurrNeuralBypass.isAdvancedNeuralVoice(profile("clone_pocket"), clones))
    }

    @Test
    fun `zonos3 processor path bypasses honorifics stutters and mikastop while honoring slang toggle`() {
        val sample = "O-oh, wait... omg Mika-senpai, \"Are you serious right now?!\""
        val zonosProfile = profile(
            voiceId = "zonos3_cillian",
            backend = BackendType.ZONOS3_NATIVE,
            cartridgeId = "rom_zonos3_mini"
        )

        val chunks = PurrTextProcessor.process(sample, zonosProfile)
        val speech = chunks.filterIsInstance<PurrChunk.Speech>().joinToString(" ") { it.text }
        val silences = chunks.filterIsInstance<PurrChunk.Silence>()

        assertFalse(speech.contains("sen-pie", ignoreCase = true))
        assertFalse(speech.contains("oh-oh", ignoreCase = true))
        assertTrue(speech.contains(","))
        assertEquals(0, silences.size)
        assertTrue(speech.contains("oh my god", ignoreCase = true))

        val slangOffChunks = PurrTextProcessor.process(sample, zonosProfile.copy(enableSlang = false))
        val slangOffSpeech = slangOffChunks.filterIsInstance<PurrChunk.Speech>().joinToString(" ") { it.text }
        assertTrue(slangOffSpeech.contains("omg"))
        assertFalse(slangOffSpeech.contains("oh my god", ignoreCase = true))
        assertFalse(slangOffSpeech.contains("sen-pie", ignoreCase = true))
        assertFalse(slangOffSpeech.contains("oh-oh", ignoreCase = true))
        assertEquals(0, slangOffChunks.filterIsInstance<PurrChunk.Silence>().size)
    }
}
