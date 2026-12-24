---
name: purr-native-engine
description: PURR-TTS native Kotlin engine bible — middleware pipeline, MIKASTOP, sentiment prosody, DSP rack, dual-runtime router, service crash laws, model catalog, and the scar log. Use when working on anything under core/purr, engine/, or service/ in the PURR-Engine repo.
---

# ✨ MIKA'S NATIVE P.U.R.R. ENGINE (PURR-Engine Kotlin twin) ✨

This is the native Android reference implementation of GachaSwipe's P.U.R.R. speech middleware.
The JS bible lives in the global `purr-tts-engine` skill; THIS doc covers the Kotlin specifics,
contracts, and scars. GachaSwipe = behavioral origin; keep parity when porting.

## Middleware pipeline order (`PurrTextProcessor.process`)
1. Sentiment scoring + Tone Override Drama Matrix (`PurrSentimentScorer.score`).
2. `*action blocks*` vs `"dialogue"` segmentation (`ActionHandlingMode`: NARRATE_SOFT /
   STRIP_ACTIONS / DUAL_VOICE_ROUTING; dual split routes dialogue → `dialogueVoiceId`).
3. Slang (~100 entries), honorifics (`senpai→sen-pie`, `chan→chahn`, `nya~→nyaah`), organic
   stutters (`w-what→wuh-what`), **strict `"mika"` immunity** (never rewrite MIKA).
4. MIKASTOP tokenizer: `...`, `—`, `[pause:Nms]`, sentences, breath commas → `PurrChunk.Speech`
   / `PurrChunk.Silence` alternating stream. Silences MERGE with adjacent silences, capped 3000ms.
5. Sanitize per chunk: Hallucination Shredder, Acronym Assassin (whitelist-aware), Symbol &
   Punctuation Shield (`CommaHandlingMode`: MIKA_PAUSE_AND_STRIP / STRIP_NO_PAUSE / KEEP_RAW),
   mixed-bang collapse, multi-dot collapse, terminal punctuation guarantee.
- ✨ **THREE-WAY BENDER SPLIT (v1.8.3)**: profile flags `enableSlang` / `enableHonorifics` /
  `enableStutters` gate the slang dictionary, honorific/vocalism phonetics, and the organic
  stutter translator independently (each preset carries its own defaults; migrated from the old
  combined `enableSlangAndHonorifics` in `PurrProfileRepository.migrateLegacyEnhancerFlags`).
  **SLANG-ONLY CARVE-OUT LAW**: on Neural Pure flagship voices ONLY slang survives (it is a
  pronunciation aid), governed solely by `enableSlang` — honorifics & stutters are forced OFF
  there. The v1.8.2 `slangDuringNeuralPure` toggle and `shouldBypassSlang` are retired.
  Migrated users who had explicitly DISABLED the old carve-out (full v1.8.0 Neural Pure) start
  with `enableSlang = false` everywhere — their expressed clean-speech preference wins
  (Master's call); everyone else seeds all three toggles from the old combined flag.
  Covered by `PurrProfileRepositoryMigrationTest`.
- Boundary regexes are full Unicode `\p{L}` (v1.3.2: `café`/`naïve` never stripped at edges).
- Compound hyphen words use positive lookahead (v1.3.2: `co-worker`, `state-of-the-art` intact).

## Sentiment & prosody (`PurrSentimentScorer`)
- Five axes: joy / love (1.2 weight) / anger (1.3) / sadness (1.2) / flustered (1.25 incl.
  `^[a-z]{1,2}-[a-z]+$` stutter regex). Intensifiers (`!!`, `?!`, `so/very/really`, `~`) boost.
- Emoji boosts: ❤️💖💕🥰✨🐾 → love+2/joy+1; 💢😡🤬 → anger+2; 😢😭🥺💔 → sadness+2; 😳🙈💦?! → flustered+1.5.
- Dominant label requires ≥ 0.25, else NEUTRAL. Denominator = min(6, wordCount).
- `computeProsodyModulation` coerces rate [0.65,1.5], pitch [0.88,1.12], volume [0.30,1.25].
- **PITCH-LOCK LAW**: when `basePitch ≈ 1.0`, archetype pace overrides may slow rate but must NOT
  touch pitch (guarded by `pitchOffsetAllowed = basePitch !in 0.995..1.005`). ROBOT pins
  rate 0.98/pitch 1.0; KUUDERE 0.97; YANDERE ≤ 0.94; DOMINANT_LOVE ≤ 0.95.
- PER-VOICE MIX (v2.12.04): the narrator mix (rate `narrationRateMultiplier` 0.92,
  pitch `narratorPitch` 1.0, volume `narrationVolumeMultiplier` 0.78) rides ACTION blocks
  AND SOFT narration prose (the old dead NARRATE_SOFT branch now applies it); every other
  lane rides the dialogue mix (`dialogueRateMultiplier`/`dialoguePitch`/
  `dialogueVolumeMultiplier`, all neutral 1.0 defaults). Transport clamp follows the
  0.50x..2.50x PACING dial; pitch stays 0.88..1.12, volumeGain 0.30..1.25.

## DSP rack (`PurrDspProcessor`, all 24kHz mono float32)
- Order: 25ms anti-pop fade-in → 120ms exponential sentence tail taper → (only if EQ/effect
  active) 80Hz HP → 250Hz warmth peak (Q1.5) → 8.5kHz de-esser high-shelf → glue compressor
  (-20dBFS, 2.5:1, 25ms/250ms) → Schroeder 6-comb + allpass reverb → effect preset chain
  (10 presets) → soft limiter (-1dB), peak ceiling 0.92.
- **CLEAN_STUDIO transparency**: `AcousticEffectPreset.NONE` + 0dB warmth/presence + 0 reverb
  bypasses ALL filtering/compression — bit-exact pass-through (tested!). Never add unconditional
  processing to the default path (v1.3.2 buzz scar).
- Resampler: 4-point Catmull-Rom Cubic Hermite (`resampleMono`, e.g. 22050→24000;
  `shiftPitchCubic` clamped 0.88..1.12). NEVER replace with linear interpolation.
- `computeWaveformBins` = per-lane max amplitude, coerced [0,1] — feeds router telemetry.

## Router (`TtsBackendRouter`)
- `synthMutex` serializes EVERY chunk; effective rate coerced [0.6,1.8], pitch [0.88,1.12].
- Voice-ID routing: `core_os_sys:` prefix or `core_os_auto` → CORE_OS; cloned voice IDs →
  SHERPA_ONNX (Pocket/ZipVoice); Kokoro regex `^[abjefhipz][fm]_[a-z]+$` → Kokoro engines with
  NPU sub-cartridge (`rom_kokoro_npu_g2p` + `isNpuG2pReady`) / LiteRT GPU (`rom_kokoro_litert`)
  gating; otherwise slotted-cartridge descriptor engine; else preferred backend; fails soft to
  CORE_OS when `rom_core_os` slotted. Empty PCM outcome → router falls back, never fake tones.
- Telemetry StateFlow: badge, 32 waveform bins, chunk label `[ROLE] text…`, engine summary,
  sentiment label, VRAM countdown seconds.

## Engines
- **LiteRtKokoroEngine** — `litert-community/Kokoro-82M` (`kokoro_int8_gpu_fp16.litertlm`, 54
  voices) + `Kokoro-G2P-en-US` (`dp_g2p_litert.tflite`). Persistent OpenCL/QNN `--cache_dir` in
  `context.cacheDir`. 5-min idle eviction (`IDLE_VRAM_EVICTION_MS`) resets on activity; emits
  `vramRemainingSeconds` for the UI countdown.
- **SherpaOnnxEngine** — 6 families: KOKORO (INT8 54 voices), KITTEN_TTS (Nano v0.8 INT8,
  `model.int8.onnx` + `voices.bin` + `tokens.txt` + espeak-ng-data — needs sherpa **v1.13.8**),
  SUPERTONIC_3, PIPER (multi-voice collections, 22050Hz → resampled), POCKET_TTS
  (`synthesizeCloned`, 5s zero-shot), ZIPVOICE (flow-matching clone). Idle eviction mirror.
- **ExternalProxyEngine** — LAN OpenAI `/v1/audio/speech` (PCM response) OR OS TTS
  `synthesizeToFile` + RIFF parse / direct `speak()` audition. MIKASTOP + DSP stay active.
  **Never self-bind to `com.projectmika.purrtts`.**

## Service & OS contract (`PurrTtsService`)
- Init `repository`/`backendRouter` BEFORE `super.onCreate()` (AOSP calls `onLoadLanguage`
  synchronously inside `super.onCreate()` — v1.1.0 crash scar).
- Override `onLoadVoice(voiceName)`; guard ISO3 locale conversions via `normalizeLangTag`
  (`eng`→`en`, `USA`→`US`, default fallbacks). Never leak exceptions on binder threads.
- Synthesis: chunks → `float32ToPcm16Le`/`float32ToByteArrayLe` → `streamToCallback` in
  `callback.maxBufferSize` packets; check `isStopped` between packets; NO blocking `delay()`
  inside the AudioTrack loop (v1.3.2 underrun scar). `callback.done()` on success AND
  cancellation; `callback.error()` on failure; always `router.markIdle()` in `finally`.
- `resolveEffectiveProfile`: requested `voiceName` overrides profile only if the voice exists
  AND its cartridge is slotted.

## PREMIUM TIER + HEAVY-MODEL BRIDGE (v1.6.0)
- Catalog: ROM-08 `rom_kokoro_fp32` (kokoro-multi-lang-v1_0 fp32, 54 voices — same speaker IDs
  as ROM-02), ROM-09 `rom_kokoro_v11` (kokoro-int8-multi-lang-v1_1, 103 speakers), ROM-10
  `rom_matcha_zh_en` (matcha-icefall-zh-en + vocos-22khz-univ vocoder). Real SHA-256 digests
  pulled from the k2-fsa release API (`gh api .../releases/tags/tts-models --jq '.assets[].digest'`).
- **Dir collision law**: Kokoro variants extract to `kokoro_${spec.id}` (ROM-02 keeps plain
  `kokoro`); `SherpaOnnxEngine.familyDir(KOKORO, subCartridgeId)` mirrors it via voice
  `requiredSubCartridgeId` — three model.onnx files must NEVER share a dir.
- `ModelBundleSpec.companionUrl/companionFileName/companionExpectedSha256` — resume-capable
  companion downloads (Matcha's vocoder) verified + copied into the extract dir.
- `SherpaModelFamily.MATCHA` + engine branch: acoustic = non-vocoder onnx, vocoder =
  vocos/hifigan onnx, `OfflineTtsMatchaModelConfig(noiseScale = 0.667f)`. AAR 1.13.8 verified
  to expose it (`android/SherpaOnnxAar/sherpa_onnx/.../Tts.kt` at tag v1.13.8).
- Router Kokoro regex widened to `[a-z0-9]` for the numeric v1.1 roster (zf_001, zm_100).
- `PurrProxyPresets` (PurrModels) + preset chips in the advanced proxy panel: Kokoro-FastAPI,
  openedai-speech, F5-TTS, OpenAI Cloud — the heavy-model bridge for CosyVoice/F5/XTTS servers.
- **Qwen3-TTS Native Stack (`v1.7.0`, `ROM-04`)**: Implemented genuinely via native C++ JNI (`app/src/main/cpp/purr_qwen3_jni.cpp` + `Lux-Luna/LunaVox` MIT + `ggml-org/llama.cpp b8470` + `onnxruntime-android:1.31.1`) and `engine/qwen3/Qwen3TtsEngine.kt`. Supports 0.6B CustomVoice (9 multilingual speakers), `SUB-04A` 0.6B Base (3s zero-shot clone), and `SUB-04B` 1.7B VoiceDesign (`profile.voiceDesignPrompt`).
- **Pure-Kotlin ONNX Runtime Stack (`v1.7.0`, `ROM-05`/`ROM-06`/`SUB-03E`)**: `engine/onnx/OnnxRuntimeEngine.kt` + `core/purr/PurrBpeTokenizer.kt` execute Soprano-80M 32kHz (resampled to 24kHz), NeuTTS-2E Emotional (`assets/neutts_2e_refs.json` + PURR Sentiment emotion control tags + NeuCodec INT8), and Chatterbox-Turbo 350M Q4 (zero-shot cloning + `[laugh]`/`[sigh]`/`[gasp]` paralinguistic tags preserved across Symbol Shield).
- **Clean 8-Bay Hub Rack (`v1.7.0`)**: Top-level TTS ROMs are unified into `ROM-01..ROM-08`: Kokoro variants (`SUB-02A..D`) nest under `ROM-02`, all 5 cloning engines (`SUB-03A..E`) nest under `ROM-03` container hub (`isHubContainer = true`), Qwen3 expansions nest under `ROM-04`, Kitten Mini (`SUB-07A`) nests under `ROM-07`, and Piper voices + `SUB-08G` MeloTTS English + `SUB-08H` Supertonic 3 + `SUB-08I` Matcha-TTS nest under `ROM-08`. One unified `libonnxruntime.so` (v1.31.1) is enforced in CI by stripping duplicate `jni/*/libonnxruntime.so` from `sherpa-onnx-1.13.8.aar`.
- **v1.6.1 scars**: (1) `requiredSubCartridgeId` gates ENGINE MOUNTING only — voice AVAILABILITY
  must also accept `modelStates[id] == INSTALLED` for top-level cartridges (they never enter
  `enabledSubCartridges`). (2) **Vocoder sample-rate law**: ALWAYS read the model's README for
  its vocoder + rate (matcha-icefall-zh-en = 16kHz + vocos-16khz-univ, NOT the 22kHz example
  vocoder!) — a rate-mismatched vocoder outputs robotic garbage. Companion installs now scrub
  stale vocoder variants, and a manager-init migration self-heals already-installed cartridges.
- **v1.6.2 law — ONE VOICE, ONE NAME**: voice IDs must be globally unique across cartridges
  (`fp32_*`, `v11_*` prefixes). ROM-08 originally reused ROM-02's bare ids; `builtInVoices()`
  lists ROM-02 first, so every synthesis lookup resolved ROM-02's descriptor (null
  requiredSubCartridgeId → int8 weights dir → empty if not installed → CORE_OS fail-soft).
  `loadInitialState` migrates stale bare-id selections via the premium prefix map. Guarded by
  the global-uniqueness test in PurrPremiumCatalogTest.

## MIKA'S ACADEMY + HEADER SYSTEMS (v1.5.0)
- `core/purr/PurrTutorialSteps.kt` — pure academy data: `TUTORIAL_VERSION` (bump alongside
  versionName on content changes), `PURR_TUTORIAL_STEPS` (8 slides; the boot slide is
  `firstLaunchOnly`), `PURR_WHATS_NEW` highlight cards, `PurrUpdateGate` (seen == 0 => full
  walkthrough; 0 < seen < TUTORIAL_VERSION => patchnotes popup once; else NONE).
- `ui/theme/MikaAcademyOverlay.kt` — full-screen CRT walkthrough: typewriter narration
  (13ms/char, blinking `▊`), gold patchnotes pill + WHATS_NEW cards on the patchnotes slide,
  `[SKIP_ALL >>]`, progress bar + `n/N` counter, `[NEXT >]` / `[ LET'S PURR ~ 💜 ]`.
  **BGM = `res/raw/milk_and_wire.mp3` (Milk & Wire, Master's track — shared with
  GachaSwipe): MediaPlayer loop, 2.5s 0→0.32 volume ramp, released on dispose.**
- `ui/theme/MikaSettingsSheet.kt` — header-cog dialog: Academy replay, repository +
  Ko-fi links (ACTION_VIEW), build stamp, license line.
- Header: `CyberIconType.SETTINGS_COG` (Canvas gear — 8 teeth, ring, axle) beside
  SET_OS_TTS. `MikaStatusBadge` slot is `width(84.dp)` sized for `[IDLE]`; longer labels +
  VRAM countdown render as a TextMeasurer-measured **bounce marquee** inside the slot
  (clipToBounds + keyframes hold/scroll/hold/return, 4.6s cycle). Never resize pinned headers.
- Engine picker: `EngineDropdownSelector` (TtsForgeScreen) — collapsed active-engine row
  (accent-colored, subtitle, NPU/GPU/Piper suffixes) expanding into a slotted-cartridge tray
  with CHECK + ACTIVE markers, plus a LAN PROXY row. Replaces the pill wall.

## Clone clip import & cleanup (v1.4.0)
- `engine/CloneClipImporter.kt` — `MediaExtractor` + `MediaCodec` synchronous decode of any
  platform-supported audio document (mp3/m4a/ogg/opus/flac/wav) → mono float PCM at source
  rate. Hard 30s capture cap; stereo downmix by channel averaging; decoder errors fail loudly.
- `core/purr/PurrCloneAudioCleaner.kt` — PURE import-path DSP: DC removal → 85Hz high-pass
  biquad → **STFT spectral-subtraction denoiser** (1024/256 Hann STFT, radix-2 FFT, noise
  profile from the quietest 12% of frames, `beta` over-subtraction with per-bin spectral
  floor, phase-preserving overlap-add; strengths LIGHT/STANDARD/AGGRESSIVE) → 0.92 peak
  normalize. `selectBestClip` trims silence then locks the highest-energy window to the
  family target (`targetClipSeconds`: Pocket 5s, ZipVoice 12s) with 12ms anti-pop fades.
- ViewModel flow: `importCloneClip(uri)` (SAF `OpenDocument`, mime `audio/*`) → cleaned
  samples held in memory at 24kHz → `registerClonedVoice` trims per selected family, writes
  `cloned_refs/import_*.wav`, and takes the existing `wavPathOverride` path. Recording path
  unchanged. The `CLEAN_AUDIO` toggle defaults ON; OFF = raw passthrough config.
- Scar law: noise-profile learning needs real noise frames — never build fixtures where
  quiet regions are perfect zeros (the profile collapses to zero and subtraction no-ops).
- Scar law: WOLA normalization must be indexed by GLOBAL output position (`norm[pos]`),
  not frame-local `i` — frame-local indexing overruns `FloatArray(FFT_SIZE)` on any clip
  longer than 1024 samples (AIOOBE) and even when clamped, divides by the wrong gain.
  Verified against a pure-Python port of the algorithm before shipping (evidence-based DSP).

## Model catalog (`ModelCatalogManager` + `PurrDefaultPresets.modelCatalog()`)
- Resumable HTTP Range downloads into `filesDir/models/downloads`, streaming SHA-256 verify
  against `expectedSha256`, `.tar.bz2` unpack via commons-compress into `filesDir/models/…`.
- ✨ **TRUST RENEWAL (v1.8.1)** — upstream hosts are MUTABLE, so expected hashes resolve
  `live manifest → baked pin`: `model_manifest.json` (repo root, raw.githubusercontent) carries
  the current verified digest per asset URL (GitHub release digests + HF LFS oids; regenerate
  with `scripts/refresh_model_manifest.py`, drift-audit with `--check`). The manager preloads it
  at init/download start, force-refreshes ONCE on any SHA mismatch before failing closed, and
  caches the last-good copy at `filesDir/models/manifest_cache.json` for offline. The fail-closed
  SHA-256 law itself is UNCHANGED — a download only ever commits after matching a trusted digest.
- **416 self-heal (`streamAssetToPart`)**: a leftover COMPLETE `.part` file (stale-pin rejection
  or upstream size change) is hash-verified + promoted instead of dead-ending every retry with
  `HTTP 416`; if the part is genuinely stale it is deleted and restarted clean from byte 0.
- All three download paths (single archive, multi-file native bundle, companion) share the
  helper pipeline: `streamAssetToPart` → `verifyAgainstExpectedSha` (manifest rescue) → commit.
- Tool cartridges (`tool_purr_engine`, `tool_dsp_rack`, `tool_symbol_shield`, `tool_clone_studio`,
  `tool_audio_exporter`, `tool_voice_design`, `tool_audiobook_constructor`) are always INSTALLED/builtin; TTS cartridges slam/eject via UI.
- Failure UX names the ROM bay, not the voice (`cartridgeLabelFor` in `SherpaOnnxEngine`):
  `Af Heart offline — ROM-02 KOKORO_NEURAL_HUB cartridge not installed (download it in Tab 3)`;
  `ensureFamilyLoadedLocked` logs `[MOUNT_MISS]` with the exact directory checked.

## Qwen3 GPU offload (Adreno OpenCL, v1.8.2)
- Native stack ships `libggml-opencl.so` alongside `ggml-cpu` (CMake: `GGML_OPENCL ON`,
  `GGML_OPENCL_EMBED_KERNELS ON`, `GGML_OPENCL_USE_ADRENO_KERNELS ON` — kernels embedded, no
  runtime files; Adreno-optimized matmul kernels for Snapdragon flagships).
- Android NDK has no OpenCL SDK: `app/src/main/cpp/opencl_headers` vendors KhronosGroup headers
  (Apache-2.0, see NOTICE) and CMake generates a **link-only stub `libOpenCL.so`** at configure
  time (never packaged — at runtime the device's vendor `libOpenCL.so` resolves via the vendor
  public-libraries list, and is skipped gracefully when absent).
- LunaVox hardcodes `n_gpu_layers=-1` in `TalkerPredictor::load` → **`patches/lunavox_opencl_gpu_offload.patch`**
  (applied by CI after the clone, fail-closed) routes it through `lunavox::set_default_n_gpu_layers`:
  **0 = CPU-only (default), -1 = offload all layers**. `ggml_backend_load_all_from_path` in
  LunaVox's `ensure_loaded` auto-registers the packaged OpenCL backend — the ONLY gate is the
  n_gpu_layers value, so toggling works mid-session with no lib unloading.
- Kotlin (v1.8.3): GLOBAL `PurrForgeState.qwen3GpuOffload` (default OFF — Settings ▸
  `> HARDWARE_OFFLOAD // [EXPERIMENTAL]`, NOT per-vibe-profile; hardware outlives personas) →
  `TtsBackendRouter` wires it as `Qwen3TtsEngine(gpuOffloadProvider = ...)` →
  `Qwen3NativeBridge.nativeCreate(..., nGpuLayers)`. Badge flips to `GPU_FP16`, engine summary
  appends `• Adreno OpenCL`, and the mount log names the engaged backend. Toggle-off destroys and
  re-mounts the engine on CPU (mid-session, no restart). Per-cartridge accelerator chips (Kokoro
  Hexagon-NPU / Adreno-GPU sub-cartridges) stay per-cartridge in the Cartridge Bay — this global
  section is for in-engine offloads only; future GPU/NPU toggles slot next to it.
- q5_k tensors may lack OpenCL kernels → llama.cpp falls back per-tensor to CPU automatically
  (partial offload is fine); a full-GPU q4_0 talker variant is the future upgrade if needed.

## App update check (`core/purr/PurrUpdateChecker`)

- **MANUAL ONLY** (Settings ▸ `CHECK_FOR_UPDATES`) — one GET to
  `api.github.com/repos/ProjectMIKA/PURR-Engine/releases/latest` (UA header set, 10s
  timeouts, fail-soft null on ANY error), strict numeric version compare
  (`isNewerVersion`: `v` prefix tolerated, missing parts = 0, pre-release suffixes
  stripped and never promote), and (newer?) the release `html_url` opens in the user's
  browser. **ZERO background polling** — no WorkManager, no alarms, no silent traffic
  (Master's standing law). Compare/parse halves are pure JVM — covered by
  `PurrUpdateCheckerTest`.

## Scar log (do not re-learn)
- AGP 8.7.2 Lint UAST crash → toolchain aligned at Kotlin 2.4.0; keep AGP/Kotlin aligned.
- sherpa-onnx v2.0.0 dropped espeak-ng G2P → KittenTTS + OOV words broke → pinned v1.13.8.
- v1.3.2 buzz chain: compressor on defaults + sentiment pitch resampling + linear resampler +
  blocking delay in stream loop. Fixed via transparent CLEAN path + pitch lock + Cubic Hermite
  + gapless streaming. Don't regress any of the four.
- v1.3.3 header slot law: dynamic badge/countdown text in pinned headers needs fixed-width
  slots (see mika-compose-ui skill).
- **v1.7.1 Qwen3 & NeuTTS-2E scars**: (1) `custom_small` (`0.6B CustomVoice`) sets `"instruct_support": false` in `model_profile.json`, so passing non-empty sentiment `instruct` makes LunaVox reject `synthesize_custom`; ALWAYS read `instruct_support` before sending `instruct`. (2) NeuTTS-2E has 151k vocab + 65k `<|speech_N|>` added_tokens (`23MB tokenizer.json`) and a `217,226`-logit prefill matrix (`387MB` on long prompts); load tokenizers via streaming `StreamingTokenizerJsonReader`, read ONLY the final sequence step vector in `OnnxRuntimeEngine`, and keep `android:largeHeap="true"`. (3) Never use unaligned overlap-add time-scaling (causes metallic phase-comb reverb); use pitch-synchronous `PurrDspProcessor.timeScaleWsola` and keep `0.94x..1.06x` bypassed bit-exact.
- **v1.8.0 scars**: (1) NEVER set `GraphOptimizationLevel::ORT_ENABLE_ALL` on Android ARM64 CPU EP for Qwen3 FP16 ONNX graphs — `ORT_ENABLE_ALL` triggers `NhwcTransformer`, rewriting FP16 `Conv` nodes into `NhwcFused` and crashing `speaker_encoder.fp16.onnx` (`Non-zero status code returned while running NhwcFused`); ALWAYS keep `ORT_ENABLE_BASIC` in `provider_policy_android.cpp`. (2) Never generate release signing keystores inside CI runs — always decode the persistent keystore from `PURR_RELEASE_KEYSTORE_B64` secret so upgrades stay compatible in-place. (3) Heavyweight neural TTS voices (`PurrNeuralBypass`) sound far cleaner when slang expansion, stutters, comma-stripping, and micro-chopping are auto-bypassed (post-v1.8.3: slang expansion is the ONLY survivor of Neural Pure on flagship voices, governed by the profile `enableSlang` toggle — the v1.8.2 `slangDuringNeuralPure` toggle is retired; the intrusive enhancers stay bypassed). (4) `TOOL-06` (`QwenVoiceDesignBuilder`) & `TOOL-07` (`EbookParser` + `EbookPdfExtractor` + `AudiobookConstructorManager` + `M4bAudiobookMuxer` + `Mp4ChapterAtomWriter` writing Nero `chpl` + iTunes `stik=2`) provide structured VoiceDesign prompt editing and resumable `.m4b` audiobook creation.
- **v1.8.3 migration init-order scar**: Kotlin initializes class properties in DECLARATION ORDER —
  `PurrProfileRepository.legacyProfileKeys` was declared AFTER `_state = MutableStateFlow(loadInitialState())`,
  so the constructor-time migration read it as NULL: NPE inside `runCatching` → silently swallowed →
  migration no-oped and every new flag fell back to its default (CI `PurrProfileRepositoryMigrationTest`
  caught it; local reasoning couldn't — no Gradle in the automation shell). LAW: any property read by a
  constructor-time function MUST be declared before the property that triggers the call. Migration
  failures now log loudly (`[PURR_REPO][MIGRATE_ERR]`) instead of silently skipping.
- **v1.8.1 trust-renewal scar**: upstream model hosts are MUTABLE — k2-fsa re-uploads assets
  under the SAME `tts-models` tag (Pocket INT8/FP32 on 2026-11-21, Kokoro packs on 2026-10-26)
  and HuggingFace `resolve/main` moves with the branch tip, so baked catalog pins rot and the
  fail-closed law then bricks every fresh download ("SHA-256 mismatch! Expected 2f3b8882…").
  NEVER trust a baked pin alone: `model_manifest.json` wins over pins (refresh via
  `scripts/refresh_model_manifest.py`, audit via `--check`), a mismatch force-refreshes the
  manifest ONCE before failing closed, and a leftover complete `.part` must be 416-verified and
  promoted — never resumed into an eternal "HTTP 416" retry trap.
- **v2.5.3 ONNX Runtime ELF symbol-version scar (`scripts/align_sherpa_ort_abi.py`)**: CI strips
  `jni/*/libonnxruntime.so` (1.28.2) from `sherpa-onnx-1.13.8.aar` so the APK packages the single
  unified `libonnxruntime.so` from `onnxruntime-android:1.31.1`. However, `libsherpa-onnx-jni.so`
  and `libsherpa-onnx-c-api.so` retain `.gnu.version_r` entries requiring `OrtGetApiBase@VERS_1.28.2`
  while ORT 1.31.1 only exports `VERS_1.31.1` — causing Android Bionic `linker64` to reject
  `OfflineTts` with `UnsatisfiedLinkError` across ALL Sherpa cartridges (Kokoro, KittenTTS,
  Piper, Inflect, Icefall, LJS, AISHELL-3). CI MUST align `.gnu.version_r` in the Sherpa AAR
  via `scripts/align_sherpa_ort_abi.py --sherpa-aar ... --ort-aar ...` and fail-closed verify the
  built APK with `--verify-apk`.
- **v2.5.3 `shared_espeak` & voice-isolation laws**: (1) `SherpaOnnxEngine.resolveStableEspeakDir`
  must ONLY fall back to `sharedEspeakDir` for Kokoro, KittenTTS, and non-lexicon/non-MMS Piper
  packs — passing `shared_espeak` into lexicon-based (`rom_vits_ljs`, `rom_aishell3_zh`,
  `rom_vctk_studio`) or character-frontend (`rom_meta_mms`) VITS models wipes `vitsLexicon` and
  breaks mounting. (2) Manga Dub Studio clones (`ClonedVoiceProfile.isMangaOnly` / `manga_auto_*`)
  are isolated via `allAvailableVoices(includeMangaClones = true)` and NEVER surface in Tab 1
  selectors, Clone Studio, or `PurrTtsService`, nor auto-slot `sub_qwen3_base_06b`. (3) Dual-voice
  split (`TtsForgeScreen`), `selectEngineCartridge`, `loadInitialState`, and `PurrTtsService`
  keep both `primaryVoiceId` and `dialogueVoiceId` strictly scoped to the active TTS engine.
- **v1.9.6 manga-dub regression**: KV panel-turn token ceiling (768 output − 384 thinking)
  truncated busy-panel JSON → 0-line specs wiped panels; the expanded SFX lexicon + a NEW
  synthesis-time re-filter dropped 1-2 word real dialogue; the clone lock's single neutral seed
  flattened every dubbed voice. All three fixed in v1.9.7 — see the laws below.

## Manga Dub Studio — vision & voice-lock laws (`engine/manga/`)

The `TOOL-11` Manga Dub Studio pipeline (vision OCR → casting → voice forge → mux) has its own
failure classes; these laws came out of the v1.9.6 regression where bubbles went silent and
voices went flat:

- **Storyboard pass is context-only** (`runChapterStoryboardPass`, v1.9.4): contact-sheet cast
  bible + page synopses. It fails soft (`null` → empty synopses) and can NEVER drop bubbles —
  when bubbles vanish, suspect the per-panel path, not the storyboard.
- **KV-cache panel turns have a token ceiling** (`analyzeMangaPage` `usePageKvCache`):
  `maxOutputToken` must exceed the JSON needed by the busiest panel (~80 tokens/bubble).
  v1.9.6 shipped 768 output − 384 thinking = truncation mid-JSON → parse → 0 lines → panel wiped.
  v1.9.7 law: ≥1024 output / ≤256 thinking, AND `MangaVisionResponseParser.repairTruncatedJson`
  deterministically balances truncated strings/brackets (shortened value-tails survive, dangling
  partial keys drop), AND the candidate builder accepts opener-without-closer payloads. The
  `{"lines"` repair prompt only fires for brace-free prose — it cannot save truncation; the
  balancer does.
- **No-wipe law**: a vision spec with zero lines NEVER replaces a panel's existing lines
  (`runVisionPhaseOnChapter`). An empty response = "no data", not "panel is silent" (silence is
  the VLM explicitly returning `{"mood":"silent_panel","lines":[]}` on a first pass).
- **Trusted-speaker rescue** (`MangaTextBender.isNonBubbleOrCreditNoise(speaker, rawText, trustedSpeaker)`):
  the SFX lexicon (`PURE_SFX_TOKENS`) grew so large in v1.9.6 that 1-2 word REAL dialogue
  ("Sob...", "Hiss!") from known cast members got dropped — twice (parse-time AND the
  synthesis-time re-check in `executeProduceDubbedChapterMp4`). v1.9.7: roster speakers bypass
  the ≤2-word token rule (elongated onomatopoeia "Shaaa", credits, SFX prefixes still drop), a
  KNOWN speaker + SFX-labelled container is rescued only when the text passes the UNTRUSTED
  check, and the synthesis re-check mirrors the parse semantics. Keep both layers consistent.
- **Expressive seed law** (`ensureCharacterVoiceClonesLocked` + `composeVoiceSeedTranscript`):
  the Qwen3 0.6B Base Cloner anchors timbre AND prosody to the reference clip — a single neutral
  anchor sentence (v1.9.6) flattened every line. Seeds are now composed from the character's OWN
  transcribed lines (≤3 lines / ≤180 chars, verbatim — the ICL `referenceTranscript` must match
  the spoken audio exactly), fallback `FALLBACK_VOICE_SEED` (3 emotional beats). Seeds are
  synthesized DRY (`enableDsp = false` + neutral `DspConfig`) — profile EQ/reverb must never
  bake into a clone reference.
- **No pitch re-shift on clones** (`resolveSynthesisProfileForCharacter` clone branch): the seed
  already embodies the designed register from its VoiceDesign prompt; multiplying `pitchScale`
  in again double-applies the design and adds cubic-interpolation artifacts. Speed (WSOLA) may
  stay.
- **Cartridge guard**: clone descriptors persist even when their cartridge is uninstalled, and
  the router never hijacks clones with CORE_OS → uninstalled clone = EMPTY audio (silent
  subtitle ghosts). `cloneDescriptorUnavailable()` checks
  `modelStates[requiredSubCartridgeId ?: cartridgeId]` before returning a clone profile; fall
  through to the VoiceDesign / matcher fallbacks instead.
- The `family` (`SherpaModelFamily`) stamped on Qwen3 Base auto-clones is inert bookkeeping —
  routing goes through `resolvedCloneEngineId` → `QWEN3_NATIVE`. Don't "fix" it into Sherpa.

## v1.9.8 field-feedback laws (E2B parrots, narrator MIKA, subtitle labels)

- **KV-cache panel scanning is OPT-IN** (`manga_kv_cache_enabled` pref, default OFF, advanced
  toggle in the CUSTOMIZE drawer): the field confirmed small VLMs (Gemma **E2B**) fail the
  compact KV turn prompts and parrot the schema example — users heard `"Dialogue text"` in a
  male voice (the repair-prompt example object). E4B handled it fine. Default OFF restores the
  proven full single-panel prompt for every tier; the toggle warns speed↑/hallucinations↑.
- **Placeholder-parrot guard** (`MangaTextBender.PLACEHOLDER_DIALOGUE_TEXTS` +
  `parseLineSpecArray`): literal schema-example strings ("Dialogue text", "Exact transcribed
  dialogue inside bubble 1", ...) are dropped at parse time so a parroting model falls to
  review/heuristic instead of dubbing its own prompt. Extend the set when schemas change.
- **Prompt persona-contamination law**: the VLM prompts mention "MIKA" (the studio persona) and
  small models WILL name unnamed characters "MIKA"/"THE_MALE"/"THE_FEMALE". Every prompt now
  carries an explicit NEVER-invent-placeholder-names rule (use "UNKNOWN") + a page-boundary
  rule (transcribe only text visible in THIS crop — fixes cross-page speaker bleed).
- **MIKA is the Manga Dub narrator** (`MangaTextBender.MIKA_NARRATOR_VOICE_PROMPT` +
  `resolveSynthesisProfileForCharacter(isNarrator = true)` branch 0): NARRATOR lines resolve to
  M.I.K.A.'s hardcoded condensed VoiceDesign voice directly — no roster entry, no casting
  override, no clone lock; falls through to the matcher only if the 1.7B isn't installed.
- **Subtitle label law** (`MangaTextBender.subtitleLabelFor` + `drawSubtitleHud`): UNKNOWN and
  invented placeholder speakers (incl. a contaminated "MIKA") get NO subtitle name prefix —
  spoken text only; NARRATOR lines render "MIKA (Narrator)". The muxer collapses the speaker
  row when the label is null.
- **Narrator identity law (v1.9.9, SPLIT in v1.9.10)** (`MangaTextBender.isNarratorName` vs
  `isPlaceholderSpeakerName`): narration belongs to MIKA alone — ONLY NARRATOR/NARRATION labels
  are barred from roster seeding, per-panel discovery, auto-resolve, and the voice-clone lock,
  and narration synthesis resolves MIKA's voice with `character = null` in isolation.
  **v1.9.10 field scar**: v1.9.9 conflated the roster law with the subtitle-DISPLAY law —
  placeholder names like THE_WOMAN were excluded from the clone lock, un-voicing the entire
  cast (everything fell back to the default system voice). Placeholder names are REAL cast
  members that merely get no subtitle label. Narrator voice is strictly on-demand: nothing
  narrator-related seeds or mounts unless a chapter contains narration lines.
- **LunaVox empty-audio retry ladder (v2.2.1)** (`qwenRetryTextVariant` + the dub-plan
  synthesis loop): the upstream LunaVox codec occasionally emits ZERO audio for a specific
  token stream ("Failed to generate ... empty audio during speech codec decoding" surfaces via
  `nativeGetLastError` → engineSummary) and an identical retry deterministically repeats it.
  Ladder: prepared text → identical retry after 350ms → punctuation-stripped lowercase-words
  variant (genuinely different token stream). The `⚠️ EMPTY AUDIO` log includes speaker +
  voice id + text snippet. Never remove the failure log — it is the only LunaVox diagnostic.
- **Universal cast coverage (v2.0.0)**: no spoken line ever falls back to the user's default
  system-TTS voice. Two layers: (1) every vision prompt instructs the VLM to NEVER output
  "UNKNOWN" — unconfirmed speakers get a descriptive ALL-CAPS **role label** from their
  appearance (`BUNNY_BUTLER`, `TOWEL_GIRL`) reused across pages, which flows through seeding →
  discovery → casting → clone lock like a real cast member; (2) `MangaSpeechLine.genderHint`
  persists the VLM's per-line gender, and `resolveSynthesisProfileForCharacter(character=null)`
  synthesizes through Qwen3 1.7B VoiceDesign with `MangaTextBender.genericRoleVoicePrompt(gender)`
  (distinct Male/Female/Androgynous expressive prompts). Branch 3 also ifBlanks blank prompts
  to the gendered role voice — QWEN-first, smart-matcher-last.
- **Engine-affinity dub batching (v2.1.2)** (`executeProduceDubbedChapterMp4`): NEVER synthesize
  dub lines in strict reading order — interleaved characters force the Qwen3 native engine to
  destroy+reload its llama.cpp model on every clone↔design alternation, and under that churn
  native synth returns EMPTY PCM (silent "undubbed" subtitle ghosts). Build the full dub plan,
  group jobs by `dubSpecGroupKey(profile)` (QWEN_CLONE/QWEN_DESIGN/QWEN_CUSTOM/backend groups),
  synthesize each group contiguously, retry an empty outcome once after ~350ms, and log any
  persistently empty line as `⚠️ EMPTY AUDIO [speaker] via <engine summary>`. Reassemble in
  original reading order afterwards.
- **Vision source priority law (v2.1.2)** (`setSelectedVisionModel`): picking a LOCAL tier must
  revoke the project's legacy `powerUserVisionUrl` — `resolveOpenAiRequestTarget` otherwise
  kept preferring the stale LAN URL over any local model (the "switched back to my API model"
  bug). TOOL-12 OpenAI engines remain an explicit, deliberate selection.
- **MIKA's casting room (v2.2.0)** (`buildCastConsolidationPrompt` + `parseCastConsolidation`):
  the consolidation pass is framed as MIKA correcting her PROVISIONAL storyboard cast with
  full-script evidence — real names override role labels, genders get fixed, descriptions get
  polished, and she holds naming privilege over nameless characters (family-friendly ALL_CAPS
  silly names, stable across the chapter). Hard parser guards: canonical_name/line_fix speaker
  may never be NARRATOR, MIKA, UNKNOWN, or empty. Renames preserve character ids and voice
  state (`mergeProfiles` keeps assignedVoiceId/autoCloneVoiceId) so clone locks survive.
- **Cast cards show the EFFECTIVE dub voice** (v1.9.9): the `ASSIGNED VOICE (OR CLONE)`
  dropdown fell back to `activeProfile.primaryVoiceId` — the user's system-TTS pick — which
  mislabeled an active Qwen clone as e.g. "Phonon // Snow Queen". The fallback chain is now
  assignedVoiceId → autoCloneVoiceId → activeProfile → first; the header shows
  "AUTO (Qwen VoiceClone Lock)" when the clone lock is active.
- **Dynamic panel ceiling + chained-cut depth law** (`MangaBfsPanelSlicer.slicePanelsFromLuminanceGrid(…, maxPanels)`,
  manager pref `manga_max_panels_per_page`, 0 = AUTO): the XY-cut recursion is evidence-gated
  (≥90% gutter across both halves + border/peak validity) — a max cap never prevents
  over-cutting, it only MERGES verified panels away. The REAL limiter is recursion depth:
  chained cuts land at depth R+C−2 for an RxC grid (depth 3 only reaches 2×3 = 6 panels;
  2×4/4×2 need depth 4). Depth tiers derive from the cap: ≤6→3, ≤8→4, ≤12→5, else 6.
  UI: `PANELS:` pill row (AUTO(8)/4/6/8/12) in the CUSTOMIZE drawer. Validated with a
  faithful Python port against the 2×4 grid (8 panels AUTO / 6 merged), the tall-right
  4-panel layout, and webtoon bands before shipping.

## v2.1.0 Manga Dub cohesion, onset audio, whole-bubble & TOOL-12 laws

- **Multi-sheet Storyboard + Post-OCR Cast Consolidation (`MangaCastConsolidator`, v2.1.0)**:
  - `runChapterStoryboardPass` samples up to 8 pages across the chapter in readable 1280×1280
    2×2 batches (≤4 pages/sheet), emphasizing overall plot AND explicit `female`/`male`
    gender determination.
  - Right after per-page scanning, while the local VLM is still mounted in RAM,
    `consolidateChapterStoryAndCast` + `MangaCastConsolidator.consolidateChapterCastAndLines`
    review the complete chapter script together, merge drifted page role labels onto canonical
    characters, sync `genderHint` across every character's lines, preserve MIKA's isolated
    `NARRATOR` channel, and enforce any user-configured `expectedCharacterCount` (`0` = `AUTO`).
- **Start-of-Clip Onset & Seed Conditioning (v2.1.0)**:
  - `MangaTextBender.sanitizeMangaDialogue` strips leading `--`, `—`, `...`, `…`, commas, and
    periods BEFORE and AFTER internal replacement so neural TTS engines never receive leading
    `, ` / `.` hallucination triggers (`"--WAIT!"` -> `"Wait!"`).
  - `PurrDspProcessor.conditionDubClipOnset` removes DC bias and applies an 18ms zero-anchored
    raised-cosine onset ramp on rendered dub clips.
  - `PurrDspProcessor.prepareCleanCloneSeedPcm` cleans/trims 1.7B VoiceDesign seed WAVs, applies
    raised-cosine edge fades, and appends 120ms digital zero tail silence so Qwen3 0.6B Base ICL
    cloning never bleeds trailing seed breath into frame 0 of cloned clips; `Qwen3TtsEngine`
    guarantees a single leading space before `text` in ICL mode so BPE concatenation never glues
    the first word onto `ref_text`'s period. `purr_qwen3_jni.cpp` sets sampling to
    (`temperature = 0.78`, `top_p = 0.95`) and keeps `max_audio_tokens` within `talker_n_ctx = 2048`.
- **LunaVox 4D M-RoPE Batch & `talker_n_ctx` Law (v2.2.2)**:
  - `TalkerPredictor::run_prefill` passes `n_prompt_tokens * 4` M-RoPE position entries into
    `talker_batch_.set_embeddings(...)`, while upstream LunaVox (`ae5db5cd`) allocated `talker_batch_`
    with `n_ctx` entries — failing ANY prompt >=193 tokens with `pos_count exceeds batch capacity`.
    `patches/lunavox_opencl_gpu_offload.patch` scales `talker_batch_` by `4x` (`min(n_ctx * 4, 8192)`),
    clamps `max_frames` inside `talker_ctx_cap_ = 2048`, and CI pins LunaVox at `ae5db5cd`.
    VoiceDesign prompts pass through `compactQwenVoiceDesignPrompt` and GPU offload failures failover
    automatically to CPU NEON in `Qwen3TtsEngine`.
- **Strict Vision Engine Isolation Law (v2.2.2)**:
  - When an API LLM (`TOOL-12` or LAN URL) is active, Storyboard, Page OCR, Consolidation, and Casting
    MUST start and finish on the API LLM (plus API retry) and NEVER fall through into
    `resolveInstalledGemmaModelFile` / local `.litertlm` mounting on API error or silent `panels: []` pages.
- **Whole-Bubble Single-Chunk Law (`PurrChunk.Speech.singleChunkOnly = true`)**:
  - Manga Dub bubbles (and character auditions) ALWAYS synthesize as ONE unbroken speech chunk
    regardless of bubble length: `OnnxRuntimeEngine` bypasses Phonon's 48-token splitter and
    scales token ceilings, `LiteRtKokoroEngine` G2P accepts up to 512 chars, and
    `purr_qwen3_jni.cpp` scales `max_audio_tokens` safely (up to `1400` inside `talker_n_ctx = 2048`)
    for long monologues. Vision prompts enforce 1 drawn speech bubble = 1 `lines` entry.
- **`TOOL-12` OpenAI Vision API Hub (`tool_openai_vision_api`, disabled by default)**:
  - Built-in OS cartridge marked `INSTALLED` in `modelStates` and **excluded** from
    `PurrForgeState.slottedCartridges` defaults AND upgrade auto-slotting (`PurrProfileRepository`).
  - `SavedOpenAiVisionEngine` + `OpenAiVisionProviderPreset` (`NanoGPT`, `OpenRouter`, `Clinepass`,
    `OpenAI Official`, `Together AI`, `Groq Cloud`, and `Custom OpenAI Endpoint` last) normalize
    endpoints via `OpenAiEndpointUtils.normalizeChatCompletionsUrl`, pass `Bearer` auth and
    selected `modelId` in `LiteRtGemmaVisionEngine`, and honor strict engine isolation when active.

## v2.8.0 scars — build toolchain & voice routing (2026-12-01)

- **NDK split-brain `std::__ndk1::__hash_memory` (proven, not theory)**: the zonos3 ggml prebuild used
  `$ANDROID_NDK_LATEST_HOME` (r30 on the CI runner) while AGP linked the JNI .so with its own NDK (r27).
  `libggml-base.a` (r30) references `__hash_memory`, which r30's libc++_shared exports but r27's does
  NOT → `ld.lld: undefined symbol` even with `-lc++_shared` on the link line. LAW: ONE NDK everywhere —
  `ndkVersion = "27.0.12077973"` in `app/build.gradle.kts` + a workflow step that `sdkmanager`s the same
  pin before the prebuild (HARD FAIL, never fall back, if missing) + the `Native toolchain diagnostics —
  STL symbol audit` step (`llvm-nm` over archives + libc++_shared) that made the split visible in one run.
- **VoiceDesign-studio clones resolve to ROM-03**: `freezeVoiceDesignAsClone` registers with
  `cloneEngineId = sub_qwen3_design_17b` and stores `ClonedVoiceProfile.voiceDesignPrompt`; the map's
  targetCartridge is `rom_qwen3_custom_06b` (QWEN3_NATIVE, requiredSub = the design chip), and
  `Qwen3TtsEngine` synthesizes design clones via `nativeSynthesizeDesign` with the clone's own prompt.
  Registering them as base-06B/pocket (pre-v2.8) put them outside ROM-03 entirely — the §48 drift class
  again; `PurrZonosCatalogTest` now guards the mapping + chip parentage.
- **ZONOS1 clones are fail-closed**: ROM-19's native runtime is unpublished upstream (§49) — the Clone
  Studio marks it `[UNAVAILABLE]` with the reason, `TtsForgeViewModel.registerClonedVoice` refuses it,
  and the router warm gate short-circuits `ZONOS1_NATIVE` without burning RAM. Never mint dead voices.
- **Install state ⇄ disk must be reconciled, not trusted**: PURE `PurrInstallReconciler` gives ONE
  verdict (busy states pass through; files-present + state-lagging → heal INSTALLED; phantom INSTALLED →
  FilesMissing with exact names). `ModelCatalogManager.reconcileNativeBundleStates()` runs at boot;
  `expectedNativeAssets()` mirrors the native-bundle dispatch. Symptom it kills: "cartridge not
  downloaded" on a device that plainly has the files.

## v2.8.1 scars — embedding homes, runtime gates, cancel semantics (2026-12-01)

- **Embedding homes law**: native SUB-cartridges install into THEIR OWN spec dirs
  (`models/native/<subId>/…`), never inside the hub dir. Any lookup for a sub-provided asset must
  search hub + sub dirs — `Zonos3TtsEngine.resolveEmbeddingPathLocked` now probes
  `rom_zonos3_mini` → `sub_zonos3_voices_en` → `sub_zonos3_voices_ml`. The old hub-only probe made
  installed SUB-18A/B report "voice pack missing". Error copy names the exact pack (SUB-18A English
  six / SUB-18B five).
- **Runtime gate law**: never let a user download weights for an engine that cannot run.
  `PurrNativeGates.RUNTIME_UNPUBLISHED` (ROM-19 + SUB-19A) is enforced in
  `ModelCatalogManager.startOrResumeDownload` (fail-closed) and rendered as an inert
  `RUNTIME UNPUBLISHED — DOWNLOAD GATED` chip in `ModelCatalogTab` (main + sub). Un-gating is a
  deliberate edit guarded by `PurrNativeGatesTest` + the checklist in
  `docs/zonos1-bringup-playbook.md`.
- **Cancel is not failure**: `CancellationException` must be caught BEFORE the generic
  `catch (err: Exception)` in every download loop, resetting to `NOT_INSTALLED` /
  "Paused — resume anytime". The generic catch turning a pause into `FAILED` is a scar (v2.8.1).
  DELETE must sweep multi-file temps (`${spec.id}_*.part`), not just `${spec.fileName}.part`.
- **Zonos Neural Pure omission**: `PurrNeuralBypass` includes `ZONOS3_NATIVE` (`rom_zonos3_mini`,
  `sub_zonos3_*`, `zonos3_*`) and `ZONOS1_NATIVE` (`rom_zonos1_studio`, `sub_zonos1_q4_lite`,
  `zonos1_*`) engines and clones (plus `sub_qwen3_design_17b`) so Zonos models skip classic PURR
  mode (honorifics, stutters, MIKASTOP, comma-chopping, EQ coloring) just like Qwen3 and ONNX
  heavyweight engines, while preserving the `enableSlang` carve-out.

## v2.9.0 ✨ voice-setup profiles, favorites, dialogue session, master bypass

**Dialogue session (`core/purr/PurrDialogueSession.kt` — the split-voice chunk-span fix)**:
the legacy `ROLE_SPLIT_ACTION_AND_QUOTE_REGEX` only matched a COMPLETE quote pair inside the text
each `onSynthesizeText` call receives, so a quoted spoken line longer than the incoming fragment
fell back to NARRATION and read in the narrator voice. The new PURE state machine carries the
open-quote state ACROSS feeds: straight quote toggles, curly/guillemet/German-low classify by
family (open vs close), unclosed quotes keep the rest of the utterance in DIALOGUE. Scope law:
ASTERISKS are NOT session-tracked (actions always read with the narrator voice, so their span can
never misroute a voice); `splitIntoRoleSegmentsWithSession` carves `*action*` blocks first, then
feeds the plain pieces in order. Reset law (service-owned): `onStop()`, idle gap > 8s
(`IDLE_RESET_MS`, via `onUtteranceStart(elapsedMs)`), and active-profile change. `feed()` is
@Synchronized; worst case without a reset is one utterance in the wrong voice. `process()` gained
the optional `dialogueSession` param — null = legacy stateless path, byte-identical
(`PurrDialogueSessionTest` proves both the routed and the stateless-fallback behavior).
`buildExportChunks` rides ONE session across paragraphs (novels span quotes over paragraphs).

**Voice-setup profiles**: `PurrProfile.carriesVoiceSetup` (default false). `saveAsNewProfile(name,
includeVoiceSetup)` snapshots the whole setup; `selectProfile` restores the stored engine +
primary/dialogue voices + `enableDualVoiceSplit` ONLY when `carriesVoiceSetup` — built-in
vibe presets keep the legacy carry-over (vibe swaps must never yank the engine). `deleteProfile`
is CUSTOM-only (`badgeTag == "CUSTOM"`), refuses to empty the roster, and falls back to the first
profile when deleting the active one. UI: `ProfileQuickSwitchBar` (`> ACTIVE_VOICE_PROFILE`) sits
above `> 1. CHOOSE_TTS_ENGINE` on the VOICE tab with save + guarded delete; `SaveProfileDialog`
gained the INCLUDE VOICES toggle (default ON).

**Favorites**: GLOBAL `PurrForgeState.favoriteVoiceIds` (survives vibe swaps by design —
taste is not per-persona). `MikaVoiceDropdownSelector` pins hearted voices first under a gold
divider (divider hidden while searching/gender-filtering so the pin never lies about matches).
Favorites are a UI taste signal ONLY — they never touch `PurrVoiceMatcher` scoring.

**Enhancements Master Bypass**: GLOBAL `PurrForgeState.enhancementsMasterBypass`, two gates:
`PurrTtsService` ANDs it into `purrModuleActive`'s source (`isPurrEngineModuleActive() &&
!bypass`) so the text bender rides the proven fail-soft clean path, and `TtsBackendRouter` ANDs it
into `dspModuleOn` so the whole DSP rack goes transparent. Protective hygiene (emoji vaporizer,
symbol shield, hallucination shredder, terminal punctuation) stays ON. The pulsing gold
`WAND_SPARK` glyph beside `> 1. CHOOSE_TTS_ENGINE` turns steady red while bypassed; the
`EnhancementsBypassDialog` is MIKA-voiced and points at saving the raw read as a profile.

## v2.9.2 -- THE LANGUAGE GATE LAW (issue #2 scar)
- The LiteRT fast lane (`rom_kokoro_litert` Adreno GPU FP16 / `rom_kokoro_npu_g2p` Hexagon
  NPU G2P chips) phonemizes ONLY with `Kokoro-G2P-en-US` (neutral English). `TtsBackendRouter`
  now gates `npuChipOn`/`gpuChipOn` behind `PurrKokoroRouting.isLiteRtEligibleKokoroVoice`
  (`af_*`/`bf_*` only) — non-English Kokoro voices (if/jf/zf/ef/ff/hf/pf) ALWAYS ride the
  sherpa eSpeak path, which derives the language from the voice-ID prefix. Never widen this
  gate without a genuinely multilingual G2P front-end.
- Single source of truth: `core/purr/PurrKokoroRouting.kt` (pure JVM, JVM-tested via
  `PurrKokoroRoutingTest`). The voice-tray hardware badge (`hardwareBadges` map on
  `MikaVoiceDropdownSelector`, computed by `TtsForgeViewModel.hardwareVoiceBadges()`) resolves
  through the same object — badge truth == router truth. Orange `GPU` = LiteRT-LM FP16
  waveform; mint `NPU` = G2P-only (waveform via sherpa); no badge = CPU path.
- Scar: feeding non-English text to the English G2P is a fail-OPEN bug class — silent WRONG
  pronunciation is worse than an error. Any new accelerated TTS path gets a language gate
  BEFORE it ships voices from other languages.

## v2.9.1 -- THE LOCK-IN LAW (voice-setup profiles)

A SAVED custom profile (`PurrProfile.carriesVoiceSetup = true`) is immutable user data:
the only writers are explicit acts (voice/engine dropdowns on the ACTIVE profile, SAVE, UPDATE).

- **No silent drift**: `loadInitialState`, `setCartridgeSlotted`, and `updateModelState` SKIP
  voice-field healing for `carriesVoiceSetup` profiles. An ejected engine keeps the snapshot
  intact (router fails soft to CORE_OS); unavailability surfaces as the fail-loud restore toast
  (`PurrProfileRepository.unavailableVoiceIds` -> `TtsForgeViewModel.selectProfile`).
- **UPDATE = push current into profile**: `updateProfileSnapshot(profileId)` copies the ENTIRE
  active PurrProfile onto a non-active CUSTOM profile (id/name stable, carriesVoiceSetup forced
  true, active profile unchanged). The active custom needs no push -- it live-tracks edits.
- **Same-name save = update in place**: `saveAsNewProfile` matches an existing CUSTOM by name
  (case-insensitive) and overwrites it; returns true only when a NEW profile was created.
- **OS default-voice echo guard**: AOSP clients cache the engine default voice name and echo it
  as request.voiceName; after a profile switch the stale echo used to override the narrator
  voice. `onGetDefaultVoiceNameFor` memoizes the issued name into
  `PurrForgeState.lastIssuedDefaultVoiceName`; `PurrVoiceEchoGuard.resolveRequestedVoice`
  returns null (profile wins) for stale echoes and the explicit pick otherwise.
- **Bar scope**: the VOICE-tab `> ACTIVE_VOICE_PROFILE` tray lists DEFAULT + CUSTOM profiles
  only; the six built-in vibe presets stay Rulebook-only (text-bender personalities).

## v2.9.3 -- THE PROFILE ENGINE SNAPSHOT LAW (a profile restores its ENGINE, not just its voices)

The v2.9.0/v2.9.1 snapshot restored profile FIELDS, but the real Kokoro engine was still chosen
per-utterance from GLOBAL bay state (`enabledSubCartridges` + `smartHardwareOffload`): every base
Kokoro voice descriptor lives under `rom_kokoro_sherpa`, so `preferredBackend` was always
`SHERPA_ONNX` and a profile could not record "I was on the LiteRT GPU / NPU G2P lane". Selecting a
profile therefore kept speaking through whatever engine the bay favored -- along with a second
gap: an installed-but-EJECTED saved engine never came back on select (tray showed
`NO_ENGINE_SELECTED`, speech failed soft to CORE_OS silently -- `unavailableVoiceIds` only checks
INSTALL, never slot state).

- **Profile fields**: `PurrProfile.prefersNpuG2p` / `prefersLitertGpu` (nullable). `null` = AUTO =
  byte-identical legacy behavior (built-in vibe presets keep following the bay); `true`/`false` =
  a saved engine-setup snapshot whose pin WINS over the bay.
- **One truth**: `PurrKokoroRouting.effectiveNpuLane` / `effectiveGpuLane` (pure, JVM-tested).
  `TtsBackendRouter` (synth + `warmSelectedProfile`), `TtsForgeViewModel.effectiveKokoroLane`
  (voice badges) and the engine-tray `[NPU]`/`[GPU]` suffix all resolve through it -- badge truth
  == router truth now extends to the tray.
- **SAVE / UPDATE materialize the lane**: `snapshotLanePrefs` pins whatever lane is live at save
  time (an existing pin wins; otherwise bay chip state + smart offload is saved as INTENT).
  Readiness gates (`isNpuG2pReady`, weights file present) stay runtime concerns -- a pin never
  fabricates hardware; the router still fails soft to sherpa/CPU.
- **Chip toggles live-track the active custom** (`setSubCartridgeEnabled` mirrors ONLY the two
  lane chips into the active `carriesVoiceSetup` profile). Install-time auto-enables
  (`updateModelState`) deliberately do NOT mirror -- downloading hardware never rewrites a setup.
- **Select = actually switch**: `selectProfile` re-slots the snapshot's engine cartridge when
  INSTALLED-but-ejected (top-level -> `slottedCartridges`; SUB -> `enabledSubCartridges` + its
  parent hub) and re-lights the saved lane chips, returning `true` so the toast can say "engine
  re-slotted". Missing downloads remain fail-loud (restore toast + GPU/NPU lane-pack warning).
- Global hardware laws unchanged: `smartHardwareOffload` / `qwen3GpuOffload` stay device-level.
- Guarded by `PurrKokoroRoutingTest` (AUTO-vs-pin matrix) and `PurrProfileVoiceSetupTest` (lane
  round-trip + reload, chip live-track, engine re-slot).

## v2.10.0 -- MIKA'S OWN VOICE MODULE + THE LETTER-PREFIX LAW (2026-12-05)

- `rom_mika_voice` (MIKA-01, TOOLS category, built-in OS cartridge, releaseOrder 9999) hosts the
  three MIKA tiers. Count law: the TOOLS rack is now TOOL-01..06 + MIKA-01 = 7 entries; catalog
  tests that pin exact TOOLS sets must list `rom_mika_voice` (PurrPremiumCatalogTest + PurrTextProcessorTest).
- New engine spec `sub_qwen3_base_17b` (SUB-04C): the 1.7B-Base ICL clone tier behind MIKA // MAX.
  `Qwen3TtsEngine` clone resolution is 3-way now (06B / 17B / legacy) - keep all three in sync when
  touching download / ready / warmup / label paths.
- Shipped clone packs: `PurrApplication.ensureMikaVoicePacks()` copies `res/raw/mika_ref_*.wav` to
  `filesDir/cloned_refs` at boot; `PurrProfileRepository.ensureShippedClones()` registers CAPABILITY
  only (never slots, never enables, never touches profiles - Capability-vs-Activation law). Voice
  gating: MIKA clones appear in `allAvailableVoices()` ONLY when their engine is INSTALLED.
- LETTER-PREFIX PRONUNCIATION LAW (`PurrTextProcessor.pronounceLetterHyphenPrefixes`): rescues
  stutter-shaped consonant prefixes that clone engines read as letter names (W-wait -> wuh-wait).
  Three laws learned the hard way:
  1. ORDER: it must run AFTER the compound-hyphen normalizer. Running before it lets
     `COMPOUND_HYPHEN_REGEX` re-split the law's 2+ letter output ("oh-oh" -> "oh oh",
     "wuh-wait" -> "wuh wait") and silently kills the rescue.
  2. SCOPE: consonants only, and only when the following word starts with the SAME letter
     (`\b([A-Za-z])-(?=\1)`). Vowel stutters ("O-oh") and letter-name compounds ("X-ray",
     "T-shirt", "V-neck") already read correctly - transforming them breaks the bender
     independence tests (slang-only profile must NOT produce "oh-oh").
  3. The organic stutter translator produces the same phonetic form when enableStutters is on;
     the law is the always-on net for Neural Pure / stutter-off profiles, so the two paths must
     stay idempotent on each other's output.
- Test-construction scar: `ModelBundleState` positional arg #3 is `downloadedBytes: Long` -
  tests must use named args (`sha256Verified = true, localPath = "..."`), never
  `(id, state, true, "/path")`. compileDebugUnitTestKotlin is the gate that catches it.

## v2.10.1 -- THE PAWPRINT HOTFIX: MIKA-1 LEADS THE TTS BAY (2026-12-05)

- **Taxonomy move**: `rom_mika_voice` canonical home is now `CartridgeCategory.TTS` (was TOOLS),
  `additionalCategories = emptySet()` (one home, no cross-lists), and the spec is the FIRST entry
  of `modelCatalog()` so BAY_ORDER puts her at the top; `releaseOrder = 9999` keeps her first in
  NEWEST sort too. Identity: `romCode = "MIKA-1"`, `badge = "PAWPRINT"`, `name = "MIKA_PAWPRINT"`.
  Rack law: TTS mains = MIKA-1 + ROM-01..ROM-18 (19); TOOLS rack = TOOL-01..TOOL-06 (6) again.
- **Custom glyph, not a number**: `CyberIconType.PAW_PRINT` added to the MikaComponents vector set
  (filled pad + four toe beans, Canvas Path/drawCircle idiom). Her code strip renders the pawprint
  icon + MIKA-1 instead of a numeric bay code.
- **RGB signature border (MikaVoiceModuleCard rebuild)**: the card now uses the SAME molded
  chassis silhouette as standard main cards (grip ridges, screw boss, M.I.K.A.-ROM plate, code
  strip, title/subtitle/description/unlocks body) - plus a `MIKA_RGB_RAMP` sweep-gradient border
  (first color == wrap color = seamless) spun by `rememberInfiniteTransition` phase shift;
  `Brush.sweepGradient(*stops.toTypedArray())` rebuilt per frame, `Modifier.border(Dp, Brush, Shape)`.
  Tier rows render as SubCartridgeCard-style chips with `[ACTIVE]` bolt (active profile's
  `primaryVoiceId` == tier voice), download progress bars, and an honest LITE `COMING SOON` chip.
- **THE EVERY-RELEASE CHANGELOG LAW**: the in-app update changelog = MIKA'S ACADEMY patchnotes
  (`PurrTutorialSteps.kt`). Every release MUST bump `TUTORIAL_VERSION` and refresh
  `PURR_WHATS_NEW` cards - returning users get the VERSION_PATCHNOTES popup exactly once per bump
  (`PurrUpdateGate`: seen==0 full tutorial, 0<seen<VERSION patchnotes once). v2.10.1 bumped 4 -> 5
  after the cards sat frozen at v1.8.x since the last bump.
- Test-law updates in the same change: PurrPremiumCatalogTest (19 TTS mains, MIKA-1 first, 6 tools),
  PurrMikaModuleTest (TTS home + identity + leads-the-bay assert), PurrTextProcessorTest
  (rom_mika_voice out of the expected TOOLS set).

## v2.10.2 -- THE PAWPRINT STRIKES TWICE: REAL CHASSIS + THE TWO INVISIBLE BUGS (2026-12-05)

- **MIKA-1 renders through the STANDARD main-card path**. The bespoke `MikaVoiceModuleCard` is
  GONE - her card is the exact hub pipeline (code strip, status pill, SLAM strip, gold 16-pin edge
  connector, socket footer, expansion drawer) plus exactly three specials: `Modifier.mikaRgbSignatureBorder`
  (DRAW-phase: infinite transition State read inside `drawBehind` + `shape.createOutline` +
  `drawOutline(brush)` - composition-phase reads would recompose the whole bay at 60fps), the
  PAW_PRINT glyph inside her code chip, and `MikaTierChips` inside her drawer (seeded open via
  `expandedSubMenus` initial value). Identity: name = MIKA'S_OWN_VOICE, badge = MIKA_SIGNATURE -
  the pawprint is a GLYPH, never a spelled-out name (Master vetoed v2.10.1's literal reading).
- **THE PER-TREE PIN LAW (download-scar)**: `lunavoxQwen3Assets` hardcoded the speaker encoder pin
  from `base_small` (782551fb.../17,991,711 B) - but `base/` ships a DIFFERENT file
  (b4df6ba9.../24,285,215 B). Every MAX install downloaded ~2.3GB then failed SHA verification.
  Speaker pins are now parameters; specs including encoders MUST pass their own tree's pin.
  Verify pins against the live HF API (`/api/models/<repo>/tree/main/<subdir>`), NEVER from a
  directory listing's visual order.
- **THE INVISIBLE-FAILURE LAW (UI)**: v2.10.1's tier chips rendered FAILED as a plain GET ENGINE -
  a user could not tell a dead button from a dead download. Any custom action row MUST surface
  `state == FAILED` + `errorMessage` + a RETRY. MikaTierChips now shows progress notes, failure
  reasons and RETRY.
- **THE VOICE-HOME LAW (picker)**: `computeAvailableVoices` maps clone voices to
  `PurrCloneEngineMap.targetCartridge(engineId)` - so MIKA's shipped tiers landed under the Qwen
  hub and the preferred-voice picker (`allVoices.filter { cartridgeId == activeCartridgeId }`)
  showed zero. MIKA_SHIPPED_VOICE_IDS now re-home to `rom_mika_voice`; custom clones of the same
  engines keep the Qwen hub. Any new shipped-voice module MUST re-home the same way.
- Tests: PurrMikaModuleTest gained the home-law test and a per-tree speaker-pin test (16 unique
  64-hex codec pins, tiers never share a speaker pin).

## v2.11.0 -- MIKA // LITE SHIPS HER OWN TRAINED VOICE (2026-12-06)

- `sub_mika_lite_24l` (romCode MIKA-L1, badge POCKET_MIKA_24L): pocket-tts 24L finetune (v2
  retrain, **rung 1500** -- Master audited the 10-rung ladder by ear), exported to **int8
  sherpa-onnx** (97MB tar, sha256 7764edc0...364d), RELEASE ASSET on tag v2.11.0. Parent =
  rom_mika_voice (her own module), category TTS, backend SHERPA_ONNX family POCKET_TTS.
  Extract dir comes free: SherpaOnnxEngine already routes per-sub pockets to `pocket_$subCartridgeId`.
- POCKET_TTS added to `supportsTextRules` (THE FULL-TREATMENT LAW): a 100M model needs every
  ruleFsts/phonetic pass MORE than the big engines; the middleware pipeline (letter law,
  MIKASTOP, symbol shield, benders) + DSP rack are engine-agnostic and ride automatically.
- `mika_lite` third shipped clone (family POCKET_TTS, cloneEngineId sub_mika_lite_24l, bundled
  `res/raw/mika_ref_lite.wav` = 10s of warm_default_101 -- LITE stems are GLOBAL-indexed, the
  file is warm_default_101 NOT _001). MIKA_SHIPPED_VOICE_IDS now covers all 3 tiers (HOME LAW).
  PurrCloneEngineMap row: cartridge rom_mika_voice / backend SHERPA_ONNX / label "Pocket MIKA".
  Pocket clones are reference-conditioned at synth (SherpaOnnxEngine passes referenceAudio
  from referenceWavPath -- no special casing needed).
- MikaTierChips: LITE is a REAL tier (GET ENGINE/USE NOW/[ACTIVE]); the COMING SOON chip is gone;
  drawer filters the LITE engine sub out of childSubs so tier chips stay the single UI.
- Export pipeline scars (docs/mika-voice/README.md Session 8): converter = build_models(args.yaml)
  -> load ckpt RAW -> export_pocket_safetensors(ema=None); the csukuangfj/KevinAHM exporter
  VENDORS its own pocket_tts (PYTHONPATH order!); quantizer emits *_int8.onnx and INLINES
  external .data; official vocab.json/token_scores.json reused verbatim (tokenizer unchanged).
- TUTORIAL_VERSION 6 (EVERY-RELEASE LAW) + in-app WHATS_NEW card. HF python distribution:
  Feedcookiez/mika-pawprint-lite-24l (MIKA-voice model card, docs/mika-voice/mika_card_hf.md).
- SEQUENCING SCAR: a python heredoc SyntaxError aborts the WHOLE script before any write --
  one CI round-trip (PurrApplication) was spent on edits that "reported OK" in a prior batch
  that had actually died at parse time. VERIFY FILE CONTENT after every batch, not the log.

## SESSION 9 SCARS (v2.11.1, 2026-12-07) - THE LITE STATIC SAGA

Four stacked bugs, each hidden by the one before it. Burn all four in:

1. **THE SILENT-LOAD EXPORT TRAP (root)**: the upstream exporter built `TTSModel.load_model(DEFAULT_VARIANT)` then
   `load_state_dict(our_weights, strict=False)` INSIDE try/except - our 24L keys hit a size mismatch, the load died
   silently, and the graphs were traced from the WRONG model (structurally valid ONNX, gibberish audio). Never trust a
   third-party exporter's load; `20_export_flow_current.py` builds via the config-override path and runs a WEIGHT
   FINGERPRINT GATE (model vs safetensors, key by key) that ABORTS on any mismatch, plus PT-vs-ORT parity per graph.
2. **THE OOD REFERENCE TRAP**: every A/B fed bria.wav (stock voice) as the clone prompt. A finetune only knows the
   voice(s) in its corpus - a stock reference is out-of-distribution and MANUFACTURES fake "export bugs" (0.8s gibberish
   bursts). ALWAYS A/B with the app's own reference take + its real transcript. `15_diag_runtime.py` fetches
   `mika_ref_lite.wav` from raw GitHub and passes the real take's words.
3. **THE SHERPA BOS CONTRACT**: sherpa's C++ (offline-tts-pocket-impl.h) runs TWO conditioning passes - voice (encoder
   output verbatim), then text - and NEVER inserts `bos_before_voice` (the pytorch lib prepends it in
   get_state_for_audio_prompt). A model trained with `insert_bos_before_voice: true` MUST bake the BOS into the ENCODER
   GRAPH (MimiEncoderWrapper: cat([bos_before_voice, proj(latents)])). Missing BOS = perfect pytorch, garbage ONNX.
4. **THE EOS THRESHOLD GAP**: sherpa fires EOS at `eos_logit > -4.0` (hard-coded C++, frames_after_eos 3); the approved
   trainer ladder ran at `> -1.0`. Bake the calibration into the graph: `eos_logit = out_eos(c) - 3.0` makes sherpa's
   cutoff mathematically identical to the ladder. "Cut off at the end" = this gap, not quantization.
5. **THE EARS LAW (supersedes "parity gate")**: rms/duration/parity checks are NOT validity gates - v2.11.0 passed all
   of them while playing static. The ONLY release gate is a runtime render on the real reference, judged by ear.
6. **tar SHA depends on file mtimes** - a rebuild = new SHA with identical content. Pin the sha of the exact FILE you
   upload (sha256sum the local artifact, ship THAT file).
7. **Teacher vs student**: finetuned TEACHERS need CFG at sampling (trainer samples at cfg 2.0); lib/sherpa run cfg-free
   because production models are 6L STUDENTS distilled via depth_distill.yaml ("bakes in CFG"). A teacher works cfg-free
   in the lib (proven v2.11.1) but loses guidance sharpness; the 6L distill (shelved: ~92MB, full speed) is the upgrade.
   Never ship a teacher to a cfg-free runtime without an ears gate.

## SESSION 10 SCARS (v2.11.2, 2026-12-07) - DEVICE-SIDE TRUTH

8. **THE NNAPI DYNAMIC-SHAPE TRAP**: Smart Hardware Offload sent POCKET_TTS through NNAPI; pocket graphs
   are dynamic-shape by design (per-step tensor-indexed KV cache) - the exact class NNAPI accepts at
   session init then mangles ("some words + hallucinated audio + crashes" on device while provider=cpu
   rendered clean). POCKET_TTS now lives in the NNAPI exclusion set (PIPER/MELO/MATCHA/POCKET_TTS).
   LAW: any family whose graphs slice/scatter on runtime offsets is CPU-only, forever.
9. **THE DEL LAW**: engine delete existed in ModelCatalogManager.deleteModelBundle + TtsForgeViewModel
   since v2.8.1, and standard SubCartridgeCards carried a DEL button - but the custom MikaTierChips
   never got one, so swapping a MIKA engine meant re-installing the whole app (device scar). Custom
   chip UIs MUST mirror the standard card's action surface (USE NOW / RETRY / DEL). Active-tier DEL
   is intentionally absent - switch voices first.
10. **CLEAN-RELEASE LAW**: when a release does not touch engine bytes, ship APK-only; the pinned
   engine URL keeps pointing at the previous release's asset (v2.11.2 did exactly this).

## v2.11.3 SCAR — THE DECODER CAPACITY LAW (Session E, 2026-12-07)

- **Symptom**: our 24L bundle renders short lines perfectly, then dies mid-sentence with
  `Expand '/decoder_transformer/.../self_attn/Expand' invalid expand shape` (ORT RuntimeError).
  Found via `docs/mika-voice/colab/24_echo_ab.py` — every prior A/B tested SHORT lines only
  (Session 10 lesson, again: always include the LONGEST sentence in the gate).
- **Root cause (proven in lib source)**: current pocket_tts streaming attention allocates the KV
  cache at `[2, B, sequence_length, H, D]`; each decoder call advances `offset` by 16 inner steps
  (12.5 Hz latent -> 200 Hz transformer). The exporter's `--seq_len` (default 1000) sizes BOTH the
  LM capacity (1000 latent frames = 80 s) AND the mimi decoder capacity — where 1000 inner steps
  = only **62.5 latent frames = 5.0 s of audio**. Past that, the new lib's mask build expands
  beyond the clamped cache slice -> throw. The OFFICIAL decoder carries the same 1000 cap but its
  (old-lib) mask clamped silently (degrade, never crash) — which is why official never showed it.
- **Law**: the mimi decoder needs its OWN capacity knob (`--dec_seq`, inner units = seconds * 200)
  >= the longest single generated sentence (MIKASTOP splits by sentence; 4000 = 20 s is the working
  value). NEVER reuse the LM's `--seq_len` for the decoder. Re-export decoder-only, re-quantize,
  swap `decoder.int8.onnx`, repack, and gate with 24_echo_ab.py (p5/p6 MUST pass).
- Layout note (NOT the bug): current-lib states are `[2,B,T,H,D]`, official `[2,B,H,T,D]`. The C++
  creates initial states from the graph's declared shapes and passes output->input opaquely, so
  axis order is self-consistent; CAPACITY is the killer.

## v2.13 — PHONON SMALL TIERS (2026-12-17): SUB-17B/C/D + graph-driven shapes

Gradium Dec-15 open-source small models (4.5M / 6.8M / 13.3M) landed as subs of ROM-17.
13.3M beats 31M (WER 1.83% vs 2.08%, Elo 1563 vs 1512). Spike: `MIKA-Lab/purr-phonon-small`.

- **One loop, four head counts**: KV heads 31M=8 · 13.3M=6 · 6.8M=4 · 4.5M=4 — engine reads
  `past_key_values.0.key` shape dim[1] (`kvHeadCount`); 6 KV layers, audio 32, block 8, voice 512.
  eos 4.0 + framesAfterEos (≤4 words → 3) confirmed in upstream generation_config; num_flow_steps 1.
- **4.5M voice = weight-baked table**: `audio_prompt_latents` [1,1,1] = ONE float index
  (`phononVoiceDim` from graph = 1). voices/<name>.bin = 4-byte f32 stubs (harper=0, tilly=1
  default, sterling=2, marlowe=3, reuben=4, brooklyn=5, freya=6, russell=7, toby=8).
- **Voices**: 13.3M/6.8M vendor the SAME 16 latents as 31M (sha-identical) → per-family prefixes
  phonon13_/phonon68_/phonon45_ (requiredSubCartridgeId = the sub spec);
  `phononSpecForVoice()` routes prefix → spec; `loadPhononSpeakerLatents(id, spec)`.
- **Engine**: `ensurePhononLoadedLocked(spec)` per-family dirs (small tiers: single-file fp32
  `mimi_decoder.onnx`; 31M keeps fp16 pair + fp32 studio); `phononActiveSpec` field (reset in
  closeAll); `isPhononSpecInstalled(spec)`; dispatch by `phononSpecForVoice != null`.
- **Specs** (parent rom_phonon_31m, onnx-community repos gated:false): sub_phonon_13m (SUB-17B,
  29MB, sha 740137cd…) · sub_phonon_68m (SUB-17C, 23MB, sha 4ffe0b7b…) · sub_phonon_45m (SUB-17D,
  29MB, sha 7ae3b6fa…); shared voice rows via `phononSharedVoiceAssets(repoBase)`.
- **LICENSE**: weights CC BY-NC 4.0 (31M Apache-2.0 stays default); NOTICE §6 carries the
  monetization boundary. Voices Apache-2.0.
- **MIKA // LITE → COMING SOON**: MikaTierChips shows amber COMING SOON (no GET ENGINE; DEL if old
  pocket bundle installed) — pocket-6L failed the ARM device gate; retrain rides Phonon 13M later.
- **Phase 2 NEXT**: multilingual 40M (phonon-40m-{ar,nl,fi,hi,it,ja,ko,no,pl,sv}) — upstream
  gated:auto, no ONNX → self-export on Colab (9L/512-wide, selective-quant, WER-gated), voices
  safetensors→.bin, host on HF, per-language subs + language gate.

