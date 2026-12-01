package com.projectmika.purrtts.core.purr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * ✨ PURE-JVM TESTS FOR THE NATIVE RUNTIME GATES (v2.8.1) ✨
 * Locks the download gate: ROM-19 + SUB-19A stay refused until zonos1.cpp is vendored, and the
 * honest reason is always present. Removing a gate must be a deliberate edit guarded here.
 */
class PurrNativeGatesTest {

    @Test
    fun `zonos1 studio hub and q4 lite chip are download-gated`() {
        assertTrue(PurrNativeGates.isDownloadGated("rom_zonos1_studio"))
        assertTrue(PurrNativeGates.isDownloadGated("sub_zonos1_q4_lite"))
        assertEquals(2, PurrNativeGates.RUNTIME_UNPUBLISHED.size)
    }

    @Test
    fun `live engines are never gated`() {
        listOf("rom_zonos3_mini", "sub_zonos3_clone", "sub_zonos3_voices_en", "rom_qwen3_custom_06b", "rom_pocket_tts")
            .forEach { id -> assertFalse("$id must stay downloadable", PurrNativeGates.isDownloadGated(id)) }
    }

    @Test
    fun `the gate reason is honest and points at the upstream reality`() {
        assertTrue(PurrNativeGates.RUNTIME_UNPUBLISHED_REASON.contains("zonos1.cpp"))
        assertTrue(PurrNativeGates.RUNTIME_UNPUBLISHED_REASON.contains("not published"))
    }
}
