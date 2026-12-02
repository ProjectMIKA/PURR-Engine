package com.projectmika.purrtts.core.purr

/**
 * ✨ MIKA’S DIALOGUE SESSION STATE MACHINE (v2.9.0 — the split-voice chunk-span fix) ✨
 *
 * THE BUG THIS KILLS: PurrTextProcessor used to classify roles with a regex that only matched a
 * COMPLETE quote pair inside the text it was handed. Android’s TTS framework and reading apps
 * feed onSynthesizeText in fragments — when a quoted spoken line is longer than the incoming
 * chunk, the opening quote lands in one fragment and the closing quote in another, no pair ever
 * completes, and the character’s spoken line falls back to NARRATION and gets read in the
 * narrator’s voice.
 *
 * THE FIX: a stateful, pure-Kotlin scanner that carries the open-quote state ACROSS feeds.
 * Quote glyphs classify by family — the straight double quote toggles, curly-open /
 * guillemet-open / German-low open, curly-close / guillemet-close — so mixed straight/curly
 * pairs and never-closed quotes classify correctly, and a quote left open at the end of one
 * utterance keeps the following utterance in DIALOGUE until it closes.
 *
 * SCOPE LAW: asterisk *action* blocks are NOT scanned here — PurrTextProcessor carves them
 * first, because actions always read with the narrator voice regardless of span behavior, so an
 * unclosed asterisk can never misroute a VOICE. Only quotes can, so only quotes get state.
 *
 * CONCURRENCY / RESET LAW: one session per PurrTtsService. feed() is synchronized (binder
 * threads can interleave) and auto-resets when the idle gap between utterances exceeds
 * idleResetMs — a different calling app starting a fresh read never inherits a stale
 * open-quote. PurrTtsService additionally resets on onStop() and on an active-profile change.
 * Worst-case failure without a reset is soft: at most one utterance read in the wrong voice.
 */
data class PurrRoleSegment(
    val text: String,
    val role: SegmentRole
)

class PurrDialogueSession {

    /** True while the scanner is inside an unclosed quoted line carried from a previous feed. */
    @Volatile
    var isQuoteOpen: Boolean = false
        private set

    private var hasFed: Boolean = false
    private var lastFeedElapsedMs: Long = 0L

    /** Explicit reset (onStop / active-profile change / fresh client). */
    @Synchronized
    fun reset() {
        isQuoteOpen = false
        hasFed = false
        lastFeedElapsedMs = 0L
    }

    /**
     * Stamp the start of a new utterance on the caller’s monotonic clock
     * (SystemClock.elapsedRealtime in the service, any increasing value in tests). A gap above
     * [idleResetMs] since the previous utterance auto-resets the carried open-quote state — a
     * different calling app starting a fresh read never inherits stale state. Pure-Kotlin
     * callers (unit tests, audiobook paragraph loops) skip this entirely; feed() stays pure.
     */
    @Synchronized
    fun onUtteranceStart(elapsedNowMs: Long, idleResetMs: Long = IDLE_RESET_MS) {
        if (hasFed && elapsedNowMs - lastFeedElapsedMs > idleResetMs) {
            isQuoteOpen = false
        }
        hasFed = true
        lastFeedElapsedMs = elapsedNowMs
    }

    /**
     * Consumes one utterance and returns role segments: every span inside a quote pair (or
     * carried open state) is [SegmentRole.DIALOGUE]; everything else is [SegmentRole.NARRATION].
     * Boundary quote glyphs are consumed as delimiters — they never reach the synthesizer.
     */
    @Synchronized
    fun feed(text: String): List<PurrRoleSegment> {
        val segments = mutableListOf<PurrRoleSegment>()
        if (text.isEmpty()) return segments

        var spanStart = 0
        for (i in text.indices) {
            val kind = quoteKind(text[i])
            if (kind == QuoteKind.NONE) continue

            if (i > spanStart) {
                val span = text.substring(spanStart, i).trim()
                if (span.isNotEmpty()) {
                    segments += PurrRoleSegment(span, if (isQuoteOpen) SegmentRole.DIALOGUE else SegmentRole.NARRATION)
                }
            }
            when (kind) {
                QuoteKind.OPEN -> isQuoteOpen = true
                QuoteKind.CLOSE -> isQuoteOpen = false
                QuoteKind.TOGGLE -> isQuoteOpen = !isQuoteOpen
                QuoteKind.NONE -> Unit
            }
            spanStart = i + 1
        }

        if (spanStart < text.length) {
            val tail = text.substring(spanStart).trim()
            if (tail.isNotEmpty()) {
                segments += PurrRoleSegment(tail, if (isQuoteOpen) SegmentRole.DIALOGUE else SegmentRole.NARRATION)
            }
        }
        return segments
    }

    private fun quoteKind(c: Char): QuoteKind = when (c) {
        '\"' -> QuoteKind.TOGGLE
        '“', '«', '„' -> QuoteKind.OPEN
        '”', '»' -> QuoteKind.CLOSE
        else -> QuoteKind.NONE
    }

    private enum class QuoteKind { OPEN, CLOSE, TOGGLE, NONE }

    companion object {
        /** A silence longer than this between utterances means a new reader/app — drop carried state. */
        const val IDLE_RESET_MS: Long = 8000L
    }
}
