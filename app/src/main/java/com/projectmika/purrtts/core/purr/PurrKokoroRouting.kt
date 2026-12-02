package com.projectmika.purrtts.core.purr

/**
 * ✨ MIKA'S KOKORO ROUTING LAW (v2.9.2 — issue #2 scar) ✨
 *
 * The LiteRT fast lane (SUB-02A Hexagon NPU G2P + SUB-02B Adreno GPU FP16) phonemizes
 * exclusively with `Kokoro-G2P-en-US` — an ENGLISH-ONLY grapheme-to-phoneme model. Feeding
 * it Italian (or ja / zh / es / fr / hi / pt) text silently produced English pronunciation:
 * a fail-OPEN capability claim, the exact bug reported in PURR-Engine issue #2.
 *
 * LAW: only English Kokoro voices (af_* / bf_* → en-US / en-GB) may ride the LiteRT fast
 * lane. Every other base Kokoro voice MUST synthesize on the sherpa-onnx engine, whose
 * eSpeak-NG data dir derives the per-voice language from the voice-ID prefix
 * (if_* → Italian, jf_* → Japanese, zf_* / zm_* → Chinese, …).
 *
 * This object is the SINGLE SOURCE OF TRUTH shared by `TtsBackendRouter` (routing) and the
 * voice-tray hardware badge (UI): pure Kotlin, no android.* imports, JVM-testable.
 */
object PurrKokoroRouting {

    /** All 54 base Kokoro v1.0 voices: 8 language groups incl. the English pair. */
    private val BASE_KOKORO_VOICE_REGEX = Regex("^[abjefhipz][fm]_[a-z]+$")

    /** English-only gate for the LiteRT fast lane (en-US + en-GB). */
    private val LITERT_ELIGIBLE_REGEX = Regex("^[ab][fm]_[a-z]+$")

    fun isBaseKokoroVoice(cleanVoiceId: String): Boolean =
        cleanVoiceId.matches(BASE_KOKORO_VOICE_REGEX)

    fun isLiteRtEligibleKokoroVoice(cleanVoiceId: String): Boolean =
        cleanVoiceId.matches(LITERT_ELIGIBLE_REGEX)

    /**
     * Badge kind for the voice tray: "GPU" when the LiteRT-LM weights drive the waveform,
     * "NPU" when only the Hexagon G2P chip is lit (phonemes on NPU, waveform via sherpa),
     * null when the voice rides the CPU path — or when it is not LiteRT-eligible at all.
     */
    fun resolveHardwareBadge(cleanVoiceId: String, npuChipOn: Boolean, gpuChipOn: Boolean): String? =
        when {
            !isLiteRtEligibleKokoroVoice(cleanVoiceId) -> null
            gpuChipOn -> "GPU"
            npuChipOn -> "NPU"
            else -> null
        }
}
