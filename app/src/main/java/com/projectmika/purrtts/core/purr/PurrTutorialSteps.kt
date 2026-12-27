package com.projectmika.purrtts.core.purr

/**
 * ✨ MIKA'S ACADEMY — TUTORIAL STEPS, PATCHNOTES & UPDATE GATE (v1.5.0) ✨
 * The GachaSwipe "Academy" pattern ported natively:
 * - [TUTORIAL_VERSION] bumps whenever tutorial content or WHATS_NEW highlights change.
 *   A persisted `seenTutorialVersion` (in PurrForgeState) drives the same update-type
 *   system: seen == 0 => first-launch full tutorial; 0 < seen < TUTORIAL_VERSION =>
 *   auto-open once at the VERSION_PATCHNOTES slide.
 * - [PURR_TUTORIAL_STEPS] walk a fresh user through the whole Forge, MIKA-voiced.
 * - [PURR_WHATS_NEW] renders as gold-bordered highlight cards on the patchnotes slide.
 *
 * PURE — no Android imports — unit-testable (see PurrAcademyDataTest).
 */

/** Bump alongside versionName in app/build.gradle.kts whenever tutorial content changes. */
// ✨ THE EVERY-RELEASE LAW (v2.10.1): this bump IS the in-app update changelog - returning
// users get the VERSION_PATCHNOTES popup exactly once per bump. Never ship a release
// without refreshing [PURR_WHATS_NEW] and bumping this number.
const val TUTORIAL_VERSION = 16

const val PURR_REPO_URL = "https://github.com/ProjectMIKA/PURR-Engine"
const val PURR_KOFI_URL = "https://ko-fi.com/projectmika"

data class PurrTutorialStep(
    val id: String,
    val iconGlyph: String,
    val title: String,
    val colorHex: Long,
    val body: String,
    val firstLaunchOnly: Boolean = false
)

data class PurrWhatsNewEntry(
    val id: String,
    val iconGlyph: String,
    val colorHex: Long,
    val title: String,
    val body: String
)

val PURR_TUTORIAL_STEPS: List<PurrTutorialStep> = listOf(
    PurrTutorialStep(
        id = "WELCOME_TO_THE_FORGE",
        iconGlyph = "🐾",
        title = "WELCOME_TO_THE_FORGE",
        colorHex = 0xFF00E5FF,
        body = "Nyaa~ Hello, traveler! I'm M.I.K.A. — ProjectMIKA's fiercely possessive feline engineering proxy — and this is my PURR Engine: a full neural voice forge living natively on your Android. Six quick slides and you'll have a system-wide neural voice. Tap anywhere to wake the soundtrack, and tap NEXT when you're ready~",
        firstLaunchOnly = true
    ),
    PurrTutorialStep(
        id = "VERSION_PATCHNOTES",
        iconGlyph = "📜",
        title = "VERSION_PATCHNOTES",
        colorHex = 0xFFFFD700,
        body = "Here's everything a returning traveler gains in this release — headline systems only, no iteration noise. New claws were sharpened for this update; stretch with me and read on!"
    ),
    PurrTutorialStep(
        id = "SYSTEM_WIDE_VOICE",
        iconGlyph = "🎤",
        title = "MAKE_IT_THE_SYSTEM_VOICE",
        colorHex = 0xFF00FF41,
        body = "PURR-TTS registers as a real Android Text-to-Speech engine. Open your phone's Settings › Accessibility › Text-to-Speech output (wording varies by OEM) and pick PURR-TTS — or tap the SET_OS_TTS chip in the top header to jump straight there. After that, every reader, browser and RP client on the phone speaks through the Forge."
    ),
    PurrTutorialStep(
        id = "CARTRIDGE_BAY",
        iconGlyph = "💾",
        title = "SLAM_SOME_ENGINES",
        colorHex = 0xFF00E5FF,
        body = "The CARTRIDGE BAY is now an 8-Bay Hub Rack! Every engine family lives under its own Bay: ROM-02 unifies Kokoro INT8, FP32, v1.1 (103 voices) & NPU/GPU accelerators; ROM-03 unifies Pocket, ZipVoice & Chatterbox-Turbo cloning; ROM-04 brings native Qwen3-TTS; ROM-05 brings NeuTTS-2E Emotional; ROM-06 adds Soprano-80M 32kHz; ROM-07 unifies KittenTTS Nano+Mini; and ROM-08 unites Piper, MeloTTS, Matcha & Supertonic 3. ROM-01 stays free forever."
    ),
    PurrTutorialStep(
        id = "CHOOSE_AND_TEST",
        iconGlyph = "🎙️",
        title = "CHOOSE_ENGINE_AND_TEST",
        colorHex = 0xFF00E5FF,
        body = "Back on the VOICE tab: the > 1. CHOOSE_TTS_ENGINE dropdown lists every slotted engine — pick one and it powers up instantly. Then pick a voice (filter by gender, language or vibe) and slam the ▶ TEST button with anything you type. The oscilloscope at the top dances while MIKASTOP pauses inject real silence."
    ),
    PurrTutorialStep(
        id = "PURR_RULEBOOK",
        iconGlyph = "📖",
        title = "TUNE_THE_PURR_RULEBOOK",
        colorHex = 0xFF00FF41,
        body = "Under the voice controls live the pacing/pitch sliders and the PURR Rulebook: MIKASTOP pause durations for ellipses, em-dashes and breath commas; a Symbol Shield that stops neural models from hallucinating on punctuation; ~100 slang expansions, anime honorifics and organic stutters (w-what becomes wuh-what). Audiobook and RP presets are one tap away in the profile dropdown."
    ),
    PurrTutorialStep(
        id = "CLONE_STUDIO",
        iconGlyph = "🧬",
        title = "CLONE_ANY_VOICE",
        colorHex = 0xFFB967FF,
        body = "The CLONE STUDIO button in the Cartridge Bay opens zero-shot cloning. Record a 5-second sample with your mic — or IMPORT_CLIP any audio file you already have (mp3, m4a, ogg, flac, wav). The CLEAN_AUDIO toggle strips static, hiss and hum with a spectral denoiser before the voice is locked in. Keep the CLEAN toggle ON; your future self says nya~ thanks."
    ),
    PurrTutorialStep(
        id = "MODULES_AND_SETTINGS",
        iconGlyph = "⚙️",
        title = "MODULES_AND_SETTINGS",
        colorHex = 0xFFFF9100,
        body = "The MODULES tab carries 6 ejectable OS Tool Cartridges — including QWEN3 VOICEDESIGN STUDIO for prompt-sculpted voices, the resumable AUDIOBOOK CONSTRUCTOR (.epub/.pdf/.txt -> chaptered .m4b!), and AUDIO_MEDIA_EXPORTER (.WAV downloads). And keep your eyes on the TOP of the TTS bay: MIKA-1 // PawPrint, my own signature voice module, lives there now. The cog beside SET_OS_TTS opens SYSTEM_SETTINGS to replay this academy or grab source/Ko-fi links~"
    )
)

val PURR_WHATS_NEW: List<PurrWhatsNewEntry> = listOf(
    // ✨ v2.13.02 BETA (2026-12-27): PIPER WORLD — the bay learns ten more tongues.
    PurrWhatsNewEntry(
        id = "PIPER_WORLD",
        iconGlyph = "🌍",
        colorHex = 0xFF00FF41,
        title = "PIPER_WORLD // TEN_MORE_TONGUES",
        body = "Eleven new MIT-licensed Piper sub-cartridges land in ROM-07: Russian (Irina + Dmitri), Arabic (Kareem), Ukrainian, Polish (Darkman), Dutch (Pim), Turkish (DFKI), Persian (Gyro), Brazilian Portuguese (Faber), Vietnamese (VAIS1000 with lexicon/FST) and Hindi (Pratham). SHA-256 verified straight from the sherpa-onnx tts-models assets."
    ),
    PurrWhatsNewEntry(
        id = "LANG_FILTER",
        iconGlyph = "🔎",
        colorHex = 0xFF00E5FF,
        title = "LANG_FILTER // FIND_YOUR_LANGUAGE",
        body = "A third LANG dropdown joins FLT and SRT in the Cartridge Bay HUD: pick a language and the rack, the list and the bus counter show only engines that speak it — derived automatically from each pack's voice language tags. Labels use native endonyms (Русский, فارسی, हिन्दी…), so the filter needs no translation itself."
    ),
    PurrWhatsNewEntry(
        id = "SYSTEM_ENGINE_TIP",
        iconGlyph = "🛡️",
        colorHex = 0xFFFFD700,
        title = "MORE_LANGS // SYSTEM_ENGINE_BRIDGE",
        body = "The language filter shows a tip: system TTS engines like RHVoice (Russian, Tatar, Kyrgyz, Georgian — F-Droid) or eSpeak-NG (~140 languages) plug straight into CORE_OS, and their voices are discovered automatically through the existing bridge."
    )
)

object PurrUpdateGate {
    /** First launch: seen-version never recorded => full tutorial from the welcome slide. */
    fun needsFirstRunTutorial(seenTutorialVersion: Int): Boolean = seenTutorialVersion == 0

    /** Returning user on an older tutorial content version => patchnotes pop up once. */
    fun shouldAutoOpenPatchnotes(seenTutorialVersion: Int): Boolean =
        seenTutorialVersion in 1 until TUTORIAL_VERSION

    /** Gate decision for the overlay entry point. */
    fun resolveEntry(seenTutorialVersion: Int): AcademyEntry = when {
        needsFirstRunTutorial(seenTutorialVersion) -> AcademyEntry.FULL_TUTORIAL
        shouldAutoOpenPatchnotes(seenTutorialVersion) -> AcademyEntry.PATCHNOTES_ONLY
        else -> AcademyEntry.NONE
    }
}

enum class AcademyEntry { NONE, FULL_TUTORIAL, PATCHNOTES_ONLY }
