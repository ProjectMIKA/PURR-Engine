package com.projectmika.purrtts.core.purr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * ✨ PURE-JVM TESTS FOR THE v2.9.0 DIALOGUE SESSION ✨
 * The split-voice chunk-span fix: quote state must carry ACROSS onSynthesizeText utterances so a
 * quoted spoken line longer than the incoming chunk keeps the DIALOGUE voice instead of falling
 * back to NARRATION. Also guards mixed straight/curly pairs, unclosed quotes, idle-gap resets,
 * and the PurrTextProcessor integration (voice routing + stateless fallback byte-parity).
 */
class PurrDialogueSessionTest {

    private val dq = '\'"'
    private val ldq = '\'“'
    private val rdq = '\'”'

    @Test
    fun `complete quote pair inside one utterance classifies as dialogue`() {
        val session = PurrDialogueSession()
        val segments = session.feed("She stepped closer. " + dq + "Come here." + dq + " The door closed.")
        val roles = segments.map { it.role }
        assertEquals(SegmentRole.NARRATION, roles.first())
        assertTrue("expected a DIALOGUE span", SegmentRole.DIALOGUE in roles)
        assertEquals(SegmentRole.NARRATION, roles.last())
        assertFalse(session.isQuoteOpen)
    }

    @Test
    fun `quote spanning two utterances keeps dialogue voice - the chunk-span fix`() {
        val session = PurrDialogueSession()
        val first = session.feed("She whispered, " + dq + "I never wanted")
        assertEquals(SegmentRole.DIALOGUE, first.last().role)
        assertTrue(session.isQuoteOpen)

        val second = session.feed("this to end. Please do not go." + dq + " She froze.")
        assertEquals(SegmentRole.DIALOGUE, second.first().role)
        assertEquals(SegmentRole.NARRATION, second.last().role)
        assertFalse(session.isQuoteOpen)
    }

    @Test
    fun `unclosed quote reads the rest of the utterance as dialogue`() {
        val session = PurrDialogueSession()
        val segments = session.feed("She leaned in " + dq + "you know I have always wanted to tell you")
        assertEquals(SegmentRole.NARRATION, segments.first().role)
        assertEquals(SegmentRole.DIALOGUE, segments.last().role)
        assertTrue(session.isQuoteOpen)
    }

    @Test
    fun `mixed straight and curly quote pairs still classify as dialogue`() {
        val session = PurrDialogueSession()
        // Straight opens, curly closes (and the reverse) - the legacy regex matched NEITHER.
        val mixedClose = session.feed("He said " + dq + "wait" + rdq + " then left")
        assertEquals(SegmentRole.DIALOGUE, mixedClose[1].role)

        val mixedOpen = PurrDialogueSession()
        val mixed = mixedOpen.feed("He said " + ldq + "wait" + dq + " then left")
        assertEquals(SegmentRole.DIALOGUE, mixed[1].role)
    }

    @Test
    fun `idle gap resets stale carried quote state`() {
        val session = PurrDialogueSession()
        session.onUtteranceStart(1000L)
        session.feed("She said " + dq + "hello")
        assertTrue(session.isQuoteOpen)

        // A new reader/app arriving after the idle window must not inherit the open quote.
        session.onUtteranceStart(1000L + PurrDialogueSession.IDLE_RESET_MS + 1)
        val next = session.feed("a fresh app starts reading plainly")
        assertTrue(next.all { it.role == SegmentRole.NARRATION })
        assertFalse(session.isQuoteOpen)
    }

    @Test
    fun `explicit reset clears carried state`() {
        val session = PurrDialogueSession()
        session.feed("open " + dq + "quote")
        assertTrue(session.isQuoteOpen)
        session.reset()
        assertFalse(session.isQuoteOpen)
        val next = session.feed("plain narration")
        assertTrue(next.all { it.role == SegmentRole.NARRATION })
    }

    @Test
    fun `process routes carried dialogue span to the dialogue voice`() {
        val session = PurrDialogueSession()
        val profile = PurrDefaultPresets.builtInProfiles().first().copy(
            enableDualVoiceSplit = true,
            primaryVoiceId = "voice_narrator",
            dialogueVoiceId = "voice_dialogue"
        )

        val firstChunks = PurrTextProcessor.process(
            rawText = "She said " + dq + "wait for me",
            profile = profile,
            dialogueSession = session
        )
        val firstSpeech = firstChunks.filterIsInstance<PurrChunk.Speech>()
        assertTrue(firstSpeech.isNotEmpty())
        assertEquals("voice_narrator", firstSpeech.first().targetVoiceId)
        assertEquals("voice_dialogue", firstSpeech.last().targetVoiceId)

        val secondChunks = PurrTextProcessor.process(
            rawText = "do not leave me here alone." + dq + " She froze.",
            profile = profile,
            dialogueSession = session
        )
        val secondSpeech = secondChunks.filterIsInstance<PurrChunk.Speech>()
        assertTrue(secondSpeech.isNotEmpty())
        assertEquals("voice_dialogue", secondSpeech.first().targetVoiceId)
    }

    @Test
    fun `stateless fallback keeps legacy byte-parity - no session means no quote pair no dialogue`() {
        val profile = PurrDefaultPresets.builtInProfiles().first().copy(
            enableDualVoiceSplit = true,
            primaryVoiceId = "voice_narrator",
            dialogueVoiceId = "voice_dialogue"
        )
        // The exact reported bug: an opening quote whose spoken line overflows the incoming chunk.
        val chunks = PurrTextProcessor.process(
            rawText = "She said " + dq + "wait for me",
            profile = profile
        )
        val speech = chunks.filterIsInstance<PurrChunk.Speech>()
        assertTrue(speech.isNotEmpty())
        assertTrue(speech.all { it.targetVoiceId == "voice_narrator" })
    }
}
