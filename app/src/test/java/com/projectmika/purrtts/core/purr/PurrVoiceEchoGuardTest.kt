package com.projectmika.purrtts.core.purr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * ✨ PURE-JVM TESTS FOR THE v2.9.1 OS DEFAULT-VOICE ECHO GUARD ✨
 * AOSP readers cache the engine default voice name and echo it back as request.voiceName.
 * After a profile switch that echo is STALE and used to override the saved profile's narrator
 * voice. The guard lets the PROFILE win on a stale echo while explicit OS voice picks still win.
 */
class PurrVoiceEchoGuardTest {

    @Test
    fun `stale default echo never overrides the profile`() {
        assertNull(PurrVoiceEchoGuard.resolveRequestedVoice("voice_new", "voice_old", "voice_old"))
    }

    @Test
    fun `explicit voice pick still wins`() {
        assertEquals("voice_pick", PurrVoiceEchoGuard.resolveRequestedVoice("voice_new", "voice_pick", "voice_old"))
    }

    @Test
    fun `request matching the primary is a no-op`() {
        assertNull(PurrVoiceEchoGuard.resolveRequestedVoice("voice_new", "voice_new", "voice_any"))
    }

    @Test
    fun `blank request or blank memo never blocks an explicit pick`() {
        assertNull(PurrVoiceEchoGuard.resolveRequestedVoice("voice_new", null, "voice_old"))
        assertNull(PurrVoiceEchoGuard.resolveRequestedVoice("voice_new", "", "voice_old"))
        assertEquals("voice_pick", PurrVoiceEchoGuard.resolveRequestedVoice("voice_new", "voice_pick", ""))
    }
}
