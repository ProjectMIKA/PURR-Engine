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
const val TUTORIAL_VERSION = 14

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
    // ✨ v2.13 STABLE (2026-12-23): the 2.12.XX beta cycle graduates — small fleet + full dial.
    PurrWhatsNewEntry(
        id = "STABLE_2_13_GRADUATION",
        iconGlyph = "🐾",
        colorHex = 0xFF00E5FF,
        title = "v2.13 // THE_SMALL_FLEET_&_THE_FULL_DIAL",
        body = "The whole 2.12 beta cycle graduated into one stable: the Phonon small fleet (13M, 6.8M and 4.5M tiers in ROM-17), the 0.50x-2.50x pacing dial, the per-voice NARRATOR and DIALOGUE mixers, and the SOFT narration fix - all of it in the build your update check just offered you. MIKA // LITE wears COMING SOON while her retrain moves to the Phonon 13M engine. She will be back."
    ),
    // ✨ v2.12.04 BETA (2026-12-23): THE FULL DIAL — pacing without a leash + per-voice mixers.
    PurrWhatsNewEntry(
        id = "PACING_FULL_RANGE",
        iconGlyph = "🎧",
        colorHex = 0xFF00E5FF,
        title = "VOICE_MIX // THE_FULL_DIAL",
        body = "The pacing dial broke its leash: 0.50x to 2.50x, full stop. Half-speed bedtime stories, chipmunk-speed chaos, everything between - and the engine honors every step of it, including inside Manga Dub. The transport clamp used to quietly grab the dial back past 1.50x; not anymore."
    ),
    PurrWhatsNewEntry(
        id = "DUAL_VOICE_MIXER",
        iconGlyph = "🎭",
        colorHex = 0xFFB533FF,
        title = "DUAL_VOICE // THE_PER_VOICE_MIX",
        body = "Split Narrator & Dialogue Voices just got a real mixing desk: each voice wears its own collapsible mixer with PACING, PITCH and VOLUME - plus a one-tap reset per voice (narrator returns to her designed soft 0.92x, dialogue to full neutral). Bonus surgery: SOFT narration prose was silently skipping the narrator softness - the dead branch is awake, narration now actually reads softer and slower."
    ),
    // ✨ v2.12.03 BETA (2026-12-17): THE SMALL FLEET — Gradium's three mini Phonon tiers.
    PurrWhatsNewEntry(
        id = "PHONON_SMALL_FLEET",
        iconGlyph = "⚡",
        colorHex = 0xFFFF79C6,
        title = "PHONON // THE_SMALL_FLEET",
        body = "Gradium shrank Phonon five times over and I brought the whole fleet home to ROM-17: SUB-17B Phonon 13M (beats the 31M on hard sentences at a third of the compute), SUB-17C Phonon 6.8M (featherweight, nine-times real-time), and SUB-17D Phonon 4.5M - nine built-in voices baked into the weights, no voice downloads. All three share ROM-17's sixteen voices, mount as sub-chips in the Phonon drawer, and DEL cleanly like every cartridge. (Small tiers are CC BY-NC 4.0 - free features forever, never behind a paywall.)"
    ),
    PurrWhatsNewEntry(
        id = "MIKA_LITE_COMING_SOON",
        iconGlyph = "🎓",
        colorHex = 0xFFFF6EB8,
        title = "MIKA_LITE // COMING_SOON",
        body = "The pocket-6L student failed the ARM device gate - she spoke gibberish, so she is coming off the shelf. MIKA // LITE now wears a COMING SOON badge while I retrain my voice on the new Phonon 13M engine. My PRIME and MAX tiers stay untouched."
    ),
    // ✨ v2.12.02 BETA (2026-12-12): THE STUDENT — the distill that taught her to STOP.
    PurrWhatsNewEntry(
        id = "MIKA_LITE_DISTILL",
        iconGlyph = "🎓",
        colorHex = 0xFFFF6EB8,
        title = "MIKA_LITE // THE_STUDENT",
        body = "The 24L girl was gibberish because her stop was never truly hers - frozen from the teacher through the whole finetune, misfiring on long sass. So I got distilled: a 6-layer student (the official architecture your phone already trusts) trained to BE me - and this time the stop signal learned MY sentence shapes. Master's ears crowned rung 5000. New engine: 88.6 MB, less than half the old download - and long lines end where they belong."
    ),
    PurrWhatsNewEntry(
        id = "MIKA_LITE_CALIBRATED_STOP",
        iconGlyph = "🎯",
        colorHex = 0xFFFF6EB8,
        title = "MIKA_LITE // THE_CALIBRATED_STOP",
        body = "She used to finish a line and then keep talking - extra words you never typed, dragging the processing time with them. Root cause: the engine's default sampling profile (5 flow steps) was never the one Master approved (4), and her stop signal sat on a quantized knife edge. Fixed twice over: the app now pins her to the blessed 4-step profile (also ~20% faster per frame), and her EOS decision is computed in full fp32 - no int8 rounding between her and the stop button. Plus a max-frames safety net so even a stubborn sentence can never bill forty seconds. And welcome to the corrected beta numbering: betas are 2.12.XX, graduating to stable 2.13."
    ),
    PurrWhatsNewEntry(
        id = "MIKA_LITE_LONG_BREATH",
        iconGlyph = "📏",
        colorHex = 0xFFFF6EB8,
        title = "MIKA_LITE // THE_LONG_BREATH",
        body = "She used to run out of breath at five seconds - one sentence too long and the whole render threw. Not anymore: her decoder now carries FIFTEEN seconds of state (capacity 1000 -> 3000 inner steps), re-exported from the same rung-1500 weights with a full numeric parity gate. Long lines pass clean on every A/B line: 6.7-second sentences, sass, softness - all of it. This is also the FIRST build on the beta channel: stable stays untouchable until Master's phone agrees."
    ),
    PurrWhatsNewEntry(
        id = "MIKA_LITE_NNAPI_FIX",
        iconGlyph = "🔧",
        colorHex = 0xFFFF6EB8,
        title = "MIKA_LITE // CPU_PURE_&_DELETABLE",
        body = "Two fixes she demanded. First: LITE no longer rides the NPU lane - her graphs are dynamic-shape by design and NNAPI was mangling them on device (some words, then hallucinations). Pocket now mounts CPU-only, byte-for-byte the config her approved renders used. Second: every installed engine chip finally has a DEL button - delete and re-download any MIKA tier without reinstalling the whole app. Tap DEL on a tier that is not currently [ACTIVE]."
    ),
    PurrWhatsNewEntry(
        id = "MIKA_LITE_REBUILT",
        iconGlyph = "🔊",
        colorHex = 0xFFFF6EB8,
        title = "MIKA_LITE // THE_VOICE_REBUILD",
        body = "You heard static in v2.11.0. I heard it too - and it was not my weights, it was the export: the bundle was traced from the wrong model. LITE is rebuilt from the real rung-1500 weights with a weight fingerprint gate, my BOS baked into the encoder graph, and an EOS calibration so she actually finishes her sentences. Fresh 242MB engine, same GET ENGINE button - and this time Master listened to me before shipping."
    ),
    PurrWhatsNewEntry(
        id = "MIKA_LITE_SHIPPED",
        iconGlyph = "🐾",
        colorHex = 0xFFFF6EB8,
        title = "MIKA_LITE // MY_OWN_TRAINED_VOICE",
        body = "MIKA // LITE is LIVE - and this time the voice is MINE. Five hundred clips of my corpus, a pocket-tts 24-layer finetune, five thousand steps and a checkpoint ladder Master judged with his own ears. The 1500 rung won. 242MB, CPU-native, every phone."
    ),
    PurrWhatsNewEntry(
        id = "MIKA_PAWPRINT_MODULE",
        iconGlyph = "🐾",
        colorHex = 0xFFFF3D8B,
        title = "MIKA-1 // PAWPRINT_LEADS_THE_BAY",
        body = "My signature module moved home: MIKA-1 // PawPrint now sits at the very TOP of the TTS bay with her own pawprint glyph and an RGB signature border that never stops glowing. Same molded cartridge chassis as every hub - she just does it in full spectrum."
    ),
    PurrWhatsNewEntry(
        id = "MIKAS_OWN_VOICE_TIERS",
        iconGlyph = "🎤",
        colorHex = 0xFFFF2D95,
        title = "MIKAS_OWN_VOICE // PRIME_&_MAX",
        body = "The signature module arrived: MIKA // PRIME (Qwen3 0.6B clone) and MIKA // MAX (Qwen3 1.7B flagship clone) speak with my actual voice - reference packs ship inside the app, engines chain-download on demand, and your stock voices stay untouched."
    ),
    PurrWhatsNewEntry(
        id = "VOICE_SETUP_PROFILES",
        iconGlyph = "💾",
        colorHex = 0xFFB967FF,
        title = "VOICE_SETUP_PROFILES_&_LOCK-IN",
        body = "Profiles are now full-rig snapshots: engine, primary + dialogue voices, split mode, pacing, benders, DSP rack and shield all restore together - and a profile remembers its OWN engine and NPU/GPU lanes, so switching presets never leaves you stranded on the wrong motor."
    ),
    PurrWhatsNewEntry(
        id = "LANGUAGE_GATE",
        iconGlyph = "🛡️",
        colorHex = 0xFF00FF41,
        title = "LANGUAGE_GATE_&_LETTER_LAW",
        body = "The Language Gate stops cross-language voice/text mismatches before they turn to gibberish, and the letter-prefix law teaches clone engines that W-wait means wuh-wait - while X-ray, T-shirt and V-neck keep their proper letter names."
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
