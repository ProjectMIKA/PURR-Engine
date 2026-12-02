package com.projectmika.purrtts.core.purr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * ✨ v2.9.2 KOKORO LANGUAGE GATE — issue #2 regression tests ✨
 *
 * The LiteRT fast lane's phonemizer (Kokoro-G2P-en-US) is English-only. These tests pin the
 * routing law: only af_* / bf_* (en-US/en-GB) may ride it, every other Kokoro language group
 * must fall through to the sherpa eSpeak path, and the voice-tray badge mirrors the router.
 */
class PurrKokoroRoutingTest {

    private val englishVoices = listOf("af_heart", "af_bella", "am_adam", "bf_emma", "bm_george")

    private val nonEnglishVoices = listOf(
        "ef_dora", "em_alex", "ff_siwis",
        "hf_alpha", "hm_psi",
        "if_sara", "im_nicola",
        "jf_alpha", "jm_kumo",
        "pf_dora", "pm_santa",
        "zf_xiaoxiao", "zm_yunxi"
    )

    @Test
    fun `english kokoro voices are liteRT eligible`() {
        englishVoices.forEach { id ->
            assertTrue("$id should be LiteRT-eligible", PurrKokoroRouting.isLiteRtEligibleKokoroVoice(id))
        }
    }

    @Test
    fun `every non-english language group is excluded from liteRT`() {
        nonEnglishVoices.forEach { id ->
            assertTrue("$id should be a base Kokoro voice", PurrKokoroRouting.isBaseKokoroVoice(id))
            assertFalse(
                "$id must NOT ride the English-only LiteRT lane",
                PurrKokoroRouting.isLiteRtEligibleKokoroVoice(id)
            )
        }
    }

    @Test
    fun `fp32 and v11 prefixed ids never match either gate`() {
        listOf("fp32_if_sara", "fp32_af_heart", "v11_af_maple", "v11_zf_001").forEach { id ->
            assertFalse(id, PurrKokoroRouting.isBaseKokoroVoice(id))
            assertFalse(id, PurrKokoroRouting.isLiteRtEligibleKokoroVoice(id))
        }
    }

    @Test
    fun `non kokoro ids are ignored`() {
        listOf("core_os_auto", "qwen3_vivian", "kitten_f1", "").forEach { id ->
            assertFalse(id, PurrKokoroRouting.isBaseKokoroVoice(id))
            assertNull(id, PurrKokoroRouting.resolveHardwareBadge(id, npuChipOn = true, gpuChipOn = true))
        }
    }

    @Test
    fun `badge resolves GPU over NPU and stays silent without hardware`() {
        assertEquals("GPU", PurrKokoroRouting.resolveHardwareBadge("af_heart", npuChipOn = true, gpuChipOn = true))
        assertEquals("NPU", PurrKokoroRouting.resolveHardwareBadge("af_heart", npuChipOn = true, gpuChipOn = false))
        assertNull(PurrKokoroRouting.resolveHardwareBadge("af_heart", npuChipOn = false, gpuChipOn = false))
    }

    @Test
    fun `non-english voice never wears a hardware badge even with every chip lit`() {
        nonEnglishVoices.forEach { id ->
            assertNull(id, PurrKokoroRouting.resolveHardwareBadge(id, npuChipOn = true, gpuChipOn = true))
        }
    }
}
