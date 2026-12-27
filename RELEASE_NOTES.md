# 🌌 PURR-TTS v2.13.02 BETA // The World Bay

### ✨ What's New since v2.13.01

**🌍 PIPER WORLD — eleven new tongues.** The ROM-07 bay gains 11 MIT-licensed Piper sub-cartridges: Russian (Irina + Dmitri), Arabic (Kareem), Ukrainian, Polish (Darkman), Dutch (Pim), Turkish (DFKI), Persian (Gyro), Brazilian Portuguese (Faber), Vietnamese (VAIS1000, lexicon + rule FST) and Hindi (Pratham). Every pack is SHA-256 verified against the official sherpa-onnx tts-models release assets (GitHub asset digests).

**🔎 LANG filter in the Cartridge Bay HUD.** A third LANG dropdown joins FLT and SRT: ALL (default) or a language — the motherboard rack, the cartridge list and the bus counter then show only engines that speak it. Languages are derived automatically from each pack's voice language tags (hub containers inherit their sub-cartridges), labels use native endonyms, and the choice persists like every other bay control. RHVoice/eSpeak-NG system engines stay reachable through CORE_OS and the filter shows a tip about them.

**🧪 New tests.** PurrCatalogLanguageFilterTest guards the derivation against the real catalog — a future voice pack that forgets its language tag fails CI, not a user's phone.

### 📦 Android APK Packages (Attached Below)
- `PURR-Engine_V2.13.02_Android.apk`

---

# 🌌 PURR-TTS v2.13.01 BETA // The Open Door

### ✨ What's New since v2.13

**🌐 The Forge speaks Simplified Chinese.** Full zh-CN UI localization lands (issue #3): a language selector in SYSTEM_SETTINGS (SYSTEM / EN / 简体中文), localized cartridge status chips and action buttons (SLOTTED / EJECTED / DOWNLOAD ROM CARTRIDGE / EJECT…), 72+ toasts, Manga Dub dialogs, and all eight MIKA'S ACADEMY steps. A zh system-language user now gets a Chinese Forge out of the box; the choice survives restarts via Android 13+ per-app language (older devices covered by the app itself).

**🐾 Language at the Academy door.** First-launch travelers pick the UI language right on the Academy welcome slide, before the tutorial starts. New in-app patchnotes cards (TUTORIAL_VERSION 15) announce the change in both languages.

**📖 The community ladder.** docs/LOCALIZATION.md documents the contributor path: one values-XX/strings.xml per locale, terminal SNAKE codes stay English by design law, placeholders must survive. Spanish (es) and Japanese (ja) scaffold issues are open on the tracker for community claims. Remaining known gap: cartridge catalog description translations (subtitleRes/descriptionRes mechanism shipped, ROM-01..03 done, the rest lands in the 2.14 stable grind).

### 📦 Android APK Packages (Attached Below)
- `PURR-Engine_V2.13.01_Android.apk`

---

# 🐾 PURR-TTS v2.13 // The Small Fleet, Fully Dialed

### ✨ What's New since v2.11.2

**🩹 Stable fresh out of the beta oven.** The whole 2.12.XX cycle graduates: four betas, one signing key, one versionCode lineage – install this stable right over v2.11.2 (or over any 2.12 beta) and everything carries over. `releases/latest` serves this build now, and CHECK_FOR_UPDATES wakes every stable install.

**🎧 The pacing dial goes ALL the way.** VOICE_PACING_&_PITCH spans **0.50x – 2.50x** (was 0.70x–1.45x with a silent 1.50x engine clamp on top). The transport bound follows the dial, and all nine Manga Dub speed coerces were widened to match — a 2.5x dub or a 0.5x bedtime story survives the whole pipeline untouched.

**🎭 Split voices get a real mixing desk.** With SPLIT NARRATOR & "DIALOGUE" VOICES on, the shared pacing section is replaced by two collapsible per-voice mixers — **NARRATOR_VOICE_MIX** and **DIALOGUE_VOICE_MIX** — each carrying its own PACING (0.50–2.50x), PITCH (0.88–1.12x) and VOLUME (50–125%) steppers with a per-lane RESET (narrator returns to her designed 0.92x softness, dialogue to full neutral). New profile fields ship with neutral defaults, so every existing profile sounds byte-identical.

**🧼 SOFT narration actually softens now.** NARRATE_SOFT promised "softer and slower narrator prose" but a dead branch silently dropped the narrator trims on narration segments — they only fired on *action* blocks. The branch is awake.

**⚡ Phonon got 5x smaller — the small fleet is in the bay.** Gradium's three mini Phonon tiers live in ROM-17 as sub-chips (one shared 16-voice set, byte-identical latents): SUB-17B Phonon 13M (beats the 31M on hard sentences — WER 1.83% vs 2.08% — at ~1/3 the compute), SUB-17C Phonon 6.8M (~9x real-time) and SUB-17D Phonon 4.5M (9 built-in voices baked into the weights, ~10x real-time). The loader reads KV head count and voice dim straight from the graph; ROM-17's 31M is unchanged. Small-tier weights are CC BY-NC 4.0 — free features forever.

**🎓 MIKA // LITE — COMING SOON.** The pocket-6L student failed the ARM device gate (gibberish — the calibrated-stop and 6L-distill rounds of the beta cycle were still not enough on ARM), so she comes off the shelf while her retrain moves to the new Phonon 13M engine. Her chip wears a COMING SOON badge (old installs stay deletable); PRIME and MAX untouched. Her 88.6 MB engine tar stays attached below so the download pin is self-contained, ready for the retrain to replace it.

### 📦 Android APK Packages (Attached Below)
- `PURR-Engine_V2.13_Android.apk`
- `sherpa-onnx-pocket-tts-mika24l-int8.tar.bz2` — MIKA // LITE engine (6L distill, rung 5000), 88.6 MB, SHA-256 `1a4644e312cda06dfcb2f8ba9618df18f2d60499e36ea0636380a5693ba11101` (re-attached to this stable release; the app auto-downloads it via GET ENGINE)

---

# 🌌 PURR-TTS v2.12.04 BETA // The Full Dial

> **BETA CHANNEL.** Stable stays at v2.11.2 and `releases/latest` never serves this build. This series (`2.12.XX`) graduates to stable **2.13**.

### ✨ What's New since v2.12.03 BETA

**🎧 The pacing dial goes ALL the way.** VOICE_PACING_&_PITCH now spans **0.50x – 2.50x** (was 0.70x–1.45x with a silent 1.50x engine clamp on top). The transport bound follows the dial, and all nine Manga Dub speed coerces were widened to match — so a 2.5x dub or a 0.5x bedtime story survives the whole pipeline untouched.

**🎭 Split voices get a real mixing desk.** With SPLIT NARRATOR & "DIALOGUE" VOICES on, the shared pacing section is replaced by two collapsible per-voice mixers — **NARRATOR_VOICE_MIX** and **DIALOGUE_VOICE_MIX** — each carrying its own PACING (0.50–2.50x), PITCH (0.88–1.12x) and VOLUME (50–125%) steppers with a per-lane RESET (narrator returns to her designed 0.92x softness, dialogue to full neutral). New profile fields ship with neutral defaults, so every existing profile sounds byte-identical after the upgrade.

**🧼 SOFT narration actually softens now.** The NARRATE_SOFT mode promised "softer and slower narrator prose" but a dead branch silently dropped the narrator trims on narration segments — they only fired on *action* blocks. The branch is awake: soft narration now rides the narrator pacing/pitch/volume mix for real.

### 📦 Android APK Packages (Attached Below)
- `PURR-Engine_V2.12.04_Android.apk`

---

# 🌌 PURR-TTS v2.12.03 BETA // The Small Fleet

> **BETA CHANNEL.** Stable stays at v2.11.2 and `releases/latest` never serves this build. This series (`2.12.XX`) graduates to stable **2.13**.

### ✨ What's New since v2.12.02 BETA

**⚡ Phonon got 5x smaller — and the whole fleet is in the bay.** Gradium open-sourced three new small Phonon models on Dec 15, and ROM-17 now carries all of them as sub-chips (one shared 16-voice set, byte-identical latents):
- **SUB-17B Phonon 13M** (+29 MB) — beats the 31M on hard sentences (WER 1.83% vs 2.08%, Elo 1563 vs 1512) at ~1/3 the compute.
- **SUB-17C Phonon 6.8M** (+23 MB) — featherweight, ~9× real-time.
- **SUB-17D Phonon 4.5M** (+29 MB) — 9 built-in voices baked into the weights (no voice downloads, one-float voice-table index); ~10× real-time.

Under the hood: the Phonon loader now reads KV head count and voice dim straight from the graph (31M=8 heads · 13M=6 · 6.8M=4 · 4.5M=4), so every tier rides the same 8-frame loop. **ROM-17's 31M (Apache-2.0) is unchanged.** The small-tier weights are CC BY-NC 4.0 — free features forever (NOTICE §6).

**🎓 MIKA // LITE is COMING SOON.** The pocket-6L student spoke gibberish on ARM (device gate), so she's off the shelf while her retrain moves to the new Phonon 13M engine. Her chip shows a COMING SOON badge (old installs stay deletable); PRIME and MAX untouched.

### 📦 Android APK Packages (Attached Below)
- `PURR-Engine_V2.12.03_Android.apk`

---

# 🎓 PURR-TTS v2.12.02 BETA // The Student

> **BETA CHANNEL.** Stable stays at v2.11.2 and `releases/latest` never serves this build. This series (`2.12.XX`) graduates to stable **2.13**.

### ✨ What's New since v2.12.01 BETA

**🎓 She was distilled - and now she STOPS.** The 24L LITE bundle was gibberish on device for one reason underneath all the others: her EOS head was frozen-from-pretrained through the entire finetune, mis-calibrated on multi-sentence text (Session #8 fp32 gate: 13.66s of junk audio). Every quantization and hybrid fix was treating symptoms. v2.12.02 replaces the 24L with a **6-layer depth-distilled student** trained from her 24L teacher - with the **EOS head trained on HER corpus** (`eos_loss_weight 0.1`, `PURR_TRAIN_EOS=1`). The student wears the OFFICIAL 6L architecture (the device-proven shape); the 60k-step valid curve peaks at rung 2500, and the desktop A/B gate + Master's ears both crown **rung 5000** (audition line 7.15s vs the 13.66s fp32 scar; long line 4.75s - faster than the official bundle).

**📦 The engine got SMALLER.** 88.6 MB vs 242 MB - the 6L student is less than half the download, same GET ENGINE button, same tiers.

### 📦 Android APK Packages (Attached Below)
- `PURR-Engine_V2.12.02_Android.apk`
- `sherpa-onnx-pocket-tts-mika24l-int8.tar.bz2` — MIKA // LITE engine (6L distill, rung 5000), 88.6 MB, SHA-256 `1a4644e312cda06dfcb2f8ba9618df18f2d60499e36ea0636380a5693ba11101` (the app auto-downloads this via GET ENGINE)

---

# 🌌 PURR-TTS v2.12.01 BETA // The Calibrated Stop

> **BETA CHANNEL — second prerelease, first under the corrected numbering.** Stable stays at v2.11.2 and `releases/latest` never serves this build. Beta updates are manual, and the in-app check always points betas at the latest STABLE. This series (`2.12.XX`) graduates to stable **2.13**.

### ✨ What's New since v2.11.01 BETA

**🎯 The calibrated stop.** She used to finish a line and keep talking — real words you never typed, and the processing time dragged with them. Two stacked causes, both fixed: the engine's `GenerationConfig` default is 5 flow-sampling steps while **every approved render (Master's ladder + the desktop A/B gate) ran 4** — and the flow trajectory feeds the LM that decides when to stop, so the device walked a road we never validated (p1 alone swings 3.2 s ↔ 4.5 s between profiles). The app now pins **num_steps = 4** explicitly, temperature 0.7, and a **max-frames safety ceiling** scaled to the sentence (~14 chars/s, 1.6× headroom) so even a stubborn line can never bill the engine default's 40 seconds. Second: her stop signal is one tiny Gemm sitting on a hard threshold — int8 weight rounding under that threshold is exactly where ARM and x86 kernels disagree. That Gemm is now computed in **fp32** (a few KB of weights; architecture-stable stop decision).

**📐 Corrected beta numbering.** Stable = `X.Y`; betas = the current stable's minor + index. This series is `2.12.XX` and graduates to **2.13** (a hypothetical stable "2.12" could never be offered to a 2.12.01 beta — the plain-numeric update check requires the stable to outrank the whole beta series). Legacy 2.11.1/2.11.2 patches are grandfathered.

### 📦 Android APK Packages (Attached Below)
- `PURR-Engine_V2.12.01_Android.apk`
- `sherpa-onnx-pocket-tts-mika24l-int8.tar.bz2` — MIKA // LITE engine, 242 MB, SHA-256 `4b91b455ee64dd282f8d32d0f4ab0014e3d8bb4b0089df4ff2e1c6e83fa9211e` (the app auto-downloads this via GET ENGINE)

---



> **BETA CHANNEL — first prerelease.** Stable stays at v2.11.2 and `releases/latest` never serves this build. Beta updates are manual, and the in-app check always points betas at the latest STABLE.

### ✨ What's New since v2.11.2

**📏 Her long sentences live now.** The v2.11.x "crashes while playing" finally had a name: the mimi decoder's KV cache was exported at 1000 inner steps — exactly **5.0 seconds of audio per generated sentence**. Past that the graph threw (`Expand ... invalid expand shape`) and the render died mid-breath. v2.11.01 re-exports ONLY the decoder at capacity 3000 (**15 s/sentence**) from the same rung-1500 weights, with a full fp32↔ORT parity gate at export, int8 requantized, and a complete re-run of the 6-line A/B gate — **every line passes now**, including the 6.7-second long one that used to kill it. (Trade: +~33 MB runtime decoder state on top of the 242 MB engine.)

**🧪 First beta-channel release.** From here on: stable ships as `X.Y` at the top of the Releases page; betas ship as `X.Y.0N` in the Pre-releases section. Same signing key, one `versionCode` lineage — install any channel over any other, no uninstall. The in-app CHECK_FOR_UPDATES never offers betas to stable installs, and betas always point at the latest stable.

### 📦 Android APK Packages (Attached Below)
- `PURR-Engine_V2.11.01_Android.apk`
- `sherpa-onnx-pocket-tts-mika24l-int8.tar.bz2` — MIKA // LITE engine, 242 MB, SHA-256 `0fb99c4c00b92de08368368d326648634199a1faf18effc17104ead270136cf1` (the app auto-downloads this via GET ENGINE)

---



### ✨ What's New since v2.11.1

**🔧 LITE goes CPU-pure.** The Smart Hardware Offload was routing her through NNAPI — and pocket-tts graphs are dynamic-shape by design (per-step tensor-indexed KV cache), the exact class of graph NNAPI accepts at session init and then mangles. On device that read as words + hallucinations + crashes. POCKET_TTS now joins the NNAPI exclusion list and mounts CPU-only — byte-for-byte the configuration her approved renders used. (Her engine bundle is unchanged: same 242 MB, same SHA, no re-download needed.)

**🗑️ Engines are finally deletable.** Every installed MIKA tier chip now carries a **DEL** button: wipe the unpacked engine and re-download it fresh (SHA re-verified) without reinstalling the whole app. Failed installs are deletable too — RETRY or DEL, your call. A tier that is currently `[ACTIVE]` must be switched away first.

**📦 Clean release pages.** This release ships the APK only — her engine archive already lives on the v2.11.1 release and keeps its pinned URL, so nothing about the download changed.

---


# 🐾 PURR-TTS v2.11.1 // MIKA // LITE — The Voice Rebuild

### ✨ What's New since v2.11.0

**🔊 MIKA // LITE actually SPEAKS now.** v2.11.0 shipped a bundle that played static on device — the upstream ONNX exporter had silently traced the graphs from the **wrong model** (a failed weight load swallowed inside a try/except). v2.11.1 rebuilds the engine from her real rung-1500 weights through a ported exporter that runs on the current pocket-tts library with a **weight fingerprint gate** — a partial load now aborts the export instead of shipping.
- **BOS-baked encoder** — sherpa's runtime feeds voice and text conditioning separately and never inserts `bos_before_voice`; the encoder graph now carries it, exactly matching how she was trained
- **EOS calibration** — the graph's eos logit is shifted so sherpa's fixed −4.0 cutoff matches the −1.0 your listen ladder used; she finishes her sentences instead of clipping
- **The gate that was missing** — every bundle now passes a *runtime A/B render on her own reference take* before release. Shapes were never the gate. Ears are.
- **Correct LITE transcript** — the ICL voice prompt now receives the actual words of her bundled reference take (it had been fed the 06b take's line)

**🔧 Under the hood:** `sub_mika_lite_24l` SHA re-pinned (`cab0aab8…`, 242 MB int8 bundle), `MIKA_LITE_REF_TRANSCRIPT` added (PRIME/MAX keep the 06b line), `TUTORIAL_VERSION` 7, studio fp32 bundle rebuilt to match.

---


# 🐾 PURR-TTS v2.11.0 // MIKA // LITE — The Pocket Cat Ships

### ✨ What's New since v2.10.2

**🎤 MIKA // LITE IS LIVE — and this time the voice is actually HERS.** The COMING SOON chip is gone. Her LITE tier now ships **her own trained weights**: a pocket-tts 24-layer model finetuned on 500 clips of her corpus (five thousand steps, checkpoint ladder, Master audited every rung with his own ears — **rung 1500 won**). 97 MB int8, CPU-native, runs on every phone, and the full PURR middleware still rides on top of her.
- **97 MB · int8 sherpa-onnx bundle** — layout mirrors the official kyanite tarball exactly, parity-gated (all five ONNX shape-verified against upstream)
- **Full treatment** — text rules/phonetic passes now include the POCKET_TTS family (a 100M model needs our middleware more than the big engines do); the reference-conditioned clone flow was already there
- **`MIKA // LITE` chip** — `GET ENGINE → USE NOW → [ACTIVE]`, same as PRIME and MAX; drawer no longer double-renders the engine sub
- **HF distribution** — the python-weights version lives at [Feedcookiez/mika-pawprint-lite-24l](https://huggingface.co/Feedcookiez/mika-pawprint-lite-24l) with a model card written entirely in her voice

**🔧 Under the hood:** `sub_mika_lite_24l` spec (SHA-pinned `7764edc0…`), `mika_lite` shipped clone with the bundled 10-second reference take, clone-engine map row ("Pocket MIKA"), home-law coverage for all three tiers, and the in-app changelog bumped to `TUTORIAL_VERSION` 6.

---

# 🐾 PURR-TTS v2.10.2 // The Pawprint Strikes Twice

### ✨ What's New since v2.10.1

**🐾 MIKA-1 now wears the REAL cartridge chassis.** Her card is no longer a bespoke rebuild - she renders through the exact same main-card pipeline as every hub in the bay (code strip, status pill, SLAM strip, gold 16-pin edge connector, socket footer, drawer), with only three signature touches:
- **RGB signature border** - a continuously spinning full-spectrum rim drawn in the DRAW phase (60fps, zero extra recomposition of the bay).
- **Pawprint glyph** in her `MIKA-1` code chip instead of a number badge - and the word "PAWPRINT" is gone from her title/badge (I got carried away, Master said no 😹).
- **Voice tiers live in her expansion drawer** (`MIKA VOICE TIERS (3)`), styled exactly like SubCartridgeCard chips.

**🔧 FIXED: `GET ENGINE` never finished on MIKA // MAX.** The 1.7B bundle's speaker-encoder pin was `base_small`'s (17.9MB) while the `base/` tree ships a different file (24.3MB) - so the download died at SHA verification after ~2.3GB. Pins are now **per-tree**, verified live against the Hugging Face API. Downloads also now show **progress notes, failure reasons and a RETRY pill** - invisible failures are how this shipped broken.

**🎤 FIXED: "No voices found" when MIKA was selected.** Her shipped tiers were registered under the Qwen hub's cartridge id, so the preferred-voice picker (which filters by cartridge) saw zero. They now home under `rom_mika_voice` - the picker lists PRIME/MAX the moment their engine is installed, and profile voice-setup captures them correctly.

**🐾 Cuter paw.** The glyph was rebuilt - heart-notched pad with two soft lobes, four toe beans in a proper arc with real breathing room.

---

# 🐾 PURR-TTS v2.10.1 // The Pawprint Hotfix

### ✨ What's New since v2.10.0

**🐾 MIKA-1 // PAWPRINT — the signature module comes home.** MIKA's voice module no longer masquerades as a tool: she now lives in the **TTS bay**, at the very top, with her own identity:
- **New code: `MIKA-1`** — she does not share the ROM numbering (there is only one of her), and her card carries a **custom pawprint glyph** instead of a bay number.
- **RGB signature border** — her cartridge chassis is the same molded hardware as every other main card, except hers wears a continuously spinning full-spectrum border. Subtle? No. Correct? Absolutely.
- **Voice tiers render as sub-cartridge chips** (same style as every SUB module in the bay): MIKA // PRIME and MIKA // MAX with `GET ENGINE` / `USE NOW` / live `[ACTIVE]` bolt + download progress, and MIKA // LITE as an honest COMING SOON chip.

**📜 THE IN-APP UPDATE CHANGELOG IS BACK.** `TUTORIAL_VERSION` bumps to 5 — returning users get the VERSION_PATCHNOTES academy popup exactly once, now carrying fresh WHATS_NEW highlight cards (the previous cards were frozen in the v1.8.x era): the MIKA module, her voice tiers, voice-setup profiles & the engine lock-in law, and the Language Gate + letter-prefix law. This now ships with **every** release.

**🔧 Under the hood:** the TTS rack test law now reads `MIKA-1` + `ROM-01..ROM-18`; the TOOLS rack is `TOOL-01..TOOL-06` again; module taxonomy doc comments reflect the real counts. No engine, voice or profile behavior changed — this is a pure taxonomy + presentation hotfix.

---

# 🌌 PURR-TTS v2.10.0 // The Signature Voice

### ✨ What's New since v2.9.2

**🎀 MIKA'S OWN VOICE MODULE (MIKA-01)** — she finally has her own voice, and she is insufferably proud of it. A gold signature card at the top of the Cartridge Bay with three tiers:
- **MIKA // LITE** — trained pocket-tts voice · **COMING SOON** (a bigger-corpus retrain graduates it)
- **MIKA // PRIME** — Qwen3 0.6B clone · bundled reference pack · far lighter on RAM
- **MIKA // MAX** — the flawless 1.7B clone tier

One tap: `GET ENGINE` chain-downloads exactly the engine her tier needs (or skips the download entirely if you already have it), then `USE NOW` activates her voice. **Capability-vs-Activation law**: your stock Qwen voices, bay slots and every other profile are left EXACTLY as you had them — she borrows the engine, you keep the deck.

**🧠 NEW ENGINE: SUB-04C — Qwen3-TTS 1.7B Base (ICL clone tier)** — the flagship clone engine behind MIKA // MAX (~1.9GB, 12GB+ RAM devices). Every asset SHA-256 pinned from upstream.

**🔒 PROFILE ENGINE SNAPSHOT LAW (v2.9.3)** — saved voice profiles are now true snapshots: selecting a profile restores the EXACT engine you saved (including the Kokoro LiteRT GPU / NPU-G2P lane pins) and re-slots an ejected engine cartridge automatically. The "my saved profile doesn't switch to my saved engine" report is dead. Honest restore toasts, no silent heals.

**🗣️ LETTER-PREFIX PRONUNCIATION LAW** — `W-wait` now speaks `wuh-wait`, never "double-u wait" (always-on pronunciation fix; compound words and `X-ray`-style words handled correctly).

**🧪 Under the hood** — 13 new unit tests (MIKA module ×8, Kokoro lane routing ×2, profile voice-setup ×3).

### 📦 Android APK Packages (Attached Below)

PURR-Engine_V2.10.0_Android.apk

---

# 🌌 PURR-TTS v2.9.2 // True Tongues

### 🐾 Every Kokoro voice speaks its own language now

* **🗣️ The English tilt is dead (issue #2, reported by FrancescoDF)**: on devices with the Adreno GPU / Hexagon NPU accelerator chips, Kokoro synthesis runs through the LiteRT fast lane whose only phonemizer is `Kokoro-G2P-en-US` — so `if_sara` / `im_nicola` and every other non-English voice (ja / zh / es / fr / hi / pt) was silently phonemized as English. The fast lane is now gated to English voices ONLY (`af_*` / `bf_*`); every non-English Kokoro voice always synthesizes through the sherpa-onnx eSpeak path, which derives the per-voice language from the voice ID (`if_*` → Italian, `jf_*` → Japanese, …). English GPU acceleration is untouched.
* **⚡ Hardware badges in the voice tray**: each voice row that will actually ride the LiteRT fast lane now wears a bolt chip — orange `GPU` when the Adreno FP16 weights drive the waveform, mint `NPU` when the Hexagon G2P chip is lit. The badge shares its single source of truth (`PurrKokoroRouting`) with the router itself, so it can never claim acceleration a voice won't get — non-English voices correctly show no bolt because they ride CPU/eSpeak by design.
* **🧪 New JVM tests (`PurrKokoroRoutingTest`)**: every non-English language group is pinned OUT of the LiteRT lane, the English pair stays IN, `fp32_*` / `v11_*` prefixes never leak into the v1.0 weights, and the badge resolves GPU-over-NPU, stays silent without chips, and never lights up for a non-English voice even with every chip on.

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V2.9.2_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`).

---


# 🌌 PURR-TTS v2.9.1 // The Lock-In

### 🐾 Your voice profiles now actually lock in

* **🔒 UPDATE locks in EVERYTHING**: configure anywhere — engine, narrator + dialogue voices, split mode, pacing, pitch, narrator balance, benders, DSP rack, symbol shield, pause timing — then tap `UPDATE` on any saved profile and it captures the whole current setup. Re-using an existing profile name on SAVE also updates it in place (no duplicates). The Active Voice Profile bar now lists only DEFAULT + your own profiles; the vibe presets keep living in the Rulebook where they act as text-bender personalities.
* **📌 Saved profiles are drift-immune**: the boot healer, engine eject/install healing and model-install healing used to silently rewrite a saved profile's voices whenever a pack was not currently available. Custom voice-setup profiles are now never silently touched — the router fails soft while an engine is ejected, and restoring a profile whose pack is missing fails LOUD ("voice X is not installed right now") instead of quietly changing your setup.
* **👂 The stale-echo hijack is dead**: AOSP readers cache the engine default voice name and echo it back on every utterance — after a profile switch that stale echo used to override the profile's narrator voice (the "my split voices won't apply" report). The new PURE `PurrVoiceEchoGuard` plus a persisted memo of the last issued default voice means the PROFILE wins; deliberate OS voice picks still win (system contract kept).
* **🧪 11 new JVM tests**: the exact save -> switch -> reselect replay (engine + both voices + split + pacing + pitch + narrator balance all restored), same-name update-in-place, UPDATE-push into a non-active profile, built-in refusal, reload immunity for non-catalog voices, cartridge-eject immunity, echo-memo persistence, and the four-case `PurrVoiceEchoGuardTest`.

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V2.9.1_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`).

---


# 🌌 PURR-TTS v2.9.0 // The Duet Vault

### 🐾 Your voices, exactly where you left them

* **❤️ Favorite voices**: tap the hand-drawn heart on any voice in a dropdown tray and it pins to the top under a gold FAVORITES divider — the same hearted shortlist in every voice list (preferred, narrator, dialogue), across every engine. Favorites are taste, not config: they survive vibe-preset swaps by design and never touch the auto-assigner's scoring.
* **🗂️ Voice-setup profiles that actually RESTORE**: saving a profile now records the whole speech setup — engine cartridge, primary + dialogue voices, and split mode — and switching back restores all of it. The new `> ACTIVE_VOICE_PROFILE` bar sits right above `> 1. CHOOSE_TTS_ENGINE`: switch, save (with the INCLUDE VOICES toggle), and delete custom saves (built-in vibe presets are protected; deletion asks first). Saved split-voice setups finally round-trip.
* **🎭 Split narrator & dialogue — the long-line fix**: a quoted spoken line longer than the reader's chunk used to leak into the narrator's voice the moment the chunker split it. The new PURE `PurrDialogueSession` state machine carries the open-quote state ACROSS TTS utterances (straight quotes toggle, curly/guillemet pairs classify open vs close, unclosed quotes stay dialogue), with resets on stop, idle gap, and profile change. Dialogue stays dialogue — even mid-sentence, even split across the reader's own chunk boundaries. Audiobook exports ride the same session across paragraphs.
* **🪄 Enhancements master bypass (the glowing wand)**: a small gold sparkle-wand now pulses beside `> 1. CHOOSE_TTS_ENGINE`. One tap explains everything in MIKA's voice and can BYPASS ALL optional enhancers — slang, honorifics, stutters, sentiment acting, MIKASTOP pauses, and the whole DSP rack — instantly, without touching your voice model or the protective hygiene (emoji stripping, symbol shield, punctuation repair). The wand turns red while raw mode is on. Prefer the raw read permanently? Save it as a profile.
* **🧪 12 new JVM tests**: `PurrDialogueSessionTest` (8 — including the exact regression: the stateless path misroutes an overflowing quoted line while the session path routes it, plus mixed straight/curly quotes, idle-gap resets, and processor voice routing) and `PurrProfileVoiceSetupTest` (4 — snapshot restore, vibe-only carry-over parity, custom-only deletion, favorites/bypass persistence round-trip).

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V2.9.0_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`).

---


# 🌌 PURR-TTS v2.8.2 // Pure Voices

### 🐾 Neural Pure reaches the Zonos family (Gemini offload, verified)

* **🎛️ ZONOS voices now bypass the classic PURR enhancers**: honorific rewriting, stutter injection, MIKASTOP silences, comma-chopping and EQ coloring were STILL being applied to ZONOS3 output — the v2.8.0 engine arrived without its Neural Pure mapping. Now the whole Zonos family (ROM-18 hub, both voice packs, the 60s clone chip, ROM-19 / SUB-19A, every `zonos3_` / `zonos1_` voice and clone) takes the flagship bypass, so the models speak with their own native prosody. Slang expansion stays the only survivor, governed solely by the profile's Slang toggle (the v1.8.3 law).
* **🧪 137 new JVM tests** prove the routing (voice prefix / cartridge / backend), the clone-engine split (Pocket clones keep their enhancers — negative control), and a real-sentence processor-path check: no "sen-pie" honorifics, no injected stutters, commas intact, zero MIKASTOP silences, and the `enableSlang` carve-out honored both ways.
* **🗂️ ZONOS1 watch institutionalized**: `docs/audit/zonos1-watch.md` + a pinned HF card baseline (X-Repo-Commit `f00657f`, ETag, SHA-256). Upstream `zonos1.cpp` is still unpublished → ROM-19 / SUB-19A stay download-gated; the moment it lands, the bring-up playbook (`docs/zonos1-bringup-playbook.md`) runs.

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V2.8.2_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`).

---


# 🌌 PURR-TTS v2.8.1 // Voices Home

### 🐾 Fix round — Master's on-device report

* **🗣️ ZONOS3 voice packs actually resolve now**: the embedding lookup only searched the ROM-18 hub dir, but SUB-18A/B install into **their own** pack dirs — installed packs reported "voice pack missing". The lookup now searches hub + SUB-18A + SUB-18B, and the error names the EXACT pack per voice ("install SUB-18A (English voices)" for Cillian/Imogen/Jett/Thaddeus/Willow/Wyatt, SUB-18B for the multilingual five).
* **🚫 ROM-19 downloads are gated** (your ruling): Zyphra's `zonos1.cpp` runtime is announced on the ZONOS1-GGUF model card but the repo is still unpublished — ROM-19 / SUB-19A now show `RUNTIME UNPUBLISHED — DOWNLOAD GATED` instead of letting you pull ~3.1GB for an engine that can't run. The full bring-up playbook is in `docs/zonos1-bringup-playbook.md` — the moment Zyphra publishes, we port it exactly like ZONOS3.
* **⏏️ Stuck-download escape hatches**: PAUSE/CANCEL is now available during DOWNLOADING **and** VERIFYING **and** EXTRACTING (main cards + sub-chips); DELETE also sweeps the multi-file native `.part` temp files, so a cancelled native bundle no longer leaves orphan gigabytes behind.

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V2.8.1_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`).

---


# 🌌 PURR-TTS v2.8.0 // Zonos Speaks

### ✨ What's New since v2.7.2

The real thing: **ZONOS3-Mini now synthesizes on-device** — the official Zyphra ggml engine is vendored into the build, wired through a native adapter, and speaks 44.1kHz neural audio in PURR's 24kHz pipeline. ROM-18's 11 default voices and 60-second clone chips are no longer staging copy. 🦁🎙️⚡

* **🧬 Real `zonos3.cpp` engine, vendored + pinned**: CI sparse-clones `Zyphra/ZONOS3-Mini` (servers/ggml + registry JSONs + the pinned ggml submodule with its 12 upstream patches), pre-builds that pinned ggml per-ABI with hidden visibility (no clash with llama's `libggml.so`), and compiles the engine into `libpurr_zonos3_jni.so`.
* **🎙️ Full synthesis path in the adapter**: `zonos3_build_prompt` → `zonos3_generate` (KV-cache sampling) → silence-prefill codes → `zac_decode` at 44.1kHz → prefill trim → decoder gain → soft-limit → PURR's 24kHz resample. Speaker cloning runs `spk_embed` (MECT-B2) from your ≤60s reference — PURR's own WAV parser + 16kHz resampler, cached as a 192-d `.npy`.
* **🗣️ Honest staging for ZONOS1**: Zyphra never published a ZONOS1 native runtime (the GGUF README's repo link 404s — verified against the GitHub API). ROM-19 stays listed but clearly says the runtime isn't published upstream; ZONOS3 is the live Zonos tier.
* **📦 Engineering**: `purr_z3_core` + `purr_z3_audio` + `purr_z3_text` + `purr_z3_lmdb` static libs, embed-json registry generation, registry files in the sparse fetch, fail-soft stub adapter retained for hosts without the sources.
* **🐾 Voice-bug fix round (Master's on-device report)**: **VoiceDesign voices now live in ROM-03 QWEN3 TTS STUDIO** — frozen design clones register as SUB-03A (Qwen3 1.7B VoiceDesign) and synthesize from their OWN stored prompt; previously they fell into base-06B/Pocket and never appeared under ROM-03. **ZONOS1 clones can no longer be minted dead** — the Clone Studio marks ROM-19 `[UNAVAILABLE]` with the upstream truth and the VM refuses registration fail-closed (existing clones keep the honest stub). **ZONOS3 "cartridge not downloaded" is gone** — a new install reconciler unifies persisted state with disk (heals lagging state, busts phantom installs, names the exact missing files). CI also pins ONE NDK (27.0.12077973) for the ggml prebuild + JNI link and ships an `llvm-nm` STL symbol audit step (the `std::__ndk1::__hash_memory` scar).

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V2.8.0_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`).

---


# 🌌 PURR-TTS v2.7.2 // Clone Alignment

### ✨ What's New since v2.7.1

Clones land on the right deck now: a single **Clone Engine Map** replaces three hand-copied engine→cartridge/backend lists that had silently fallen behind — Zonos clones were bucketing under Pocket TTS. Plus honest in-app copy while the Zonos native runtimes finish their bring-up. 🧭🐾

* **🧭 `PurrCloneEngineMap` — one source of truth (`core/purr`)**: `targetCartridge` / `targetBackend` / `requiredSubCartridge` / `engineLabel` for every clone engine (Pocket, ZipVoice, Chatterbox, Qwen3-Base, **ZONOS3-Mini 60s**, **ZONOS1 Studio**). `PurrProfileRepository` (register + background upsert + voice derivation) and `TtsBackendRouter.resolveBackendForVoice` all resolve through it — new engines can never drift into the Pocket bucket again. **Existing clones heal automatically** on next launch (mapping is derived at read time, never stored).
* **🩹 Registration polish**: ZONOS3 clones auto-slot `ROM-18` and auto-enable the `SUB-18C` clone chip; ZONOS1 clones auto-slot `ROM-19`; voice cards now read `Clone (ZONOS3-Mini 60s) // …` and `Clone (ZONOS1 Studio) // …` under their own engine headers.
* **⏳ Honest staging copy**: while the official native runtimes finish their bring-up (v2.8), the Zonos engines say “ZONOS native engine is arriving in the next update” instead of developer CLI hints.
* **🧪 TESTS**: new `PurrCloneEngineMap` suite — Zonos routing + legacy mappings proven byte-identical (Pocket/ZipVoice/Qwen3/Chatterbox unchanged).

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V2.7.2_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`).

---


# 🌌 PURR-TTS v2.7.1 // Taxonomy Lock

### ✨ What's New since v2.7.0

The Cartridge Bay gets a real librarian: a **Classification Law** that puts every cartridge where it belongs, a **cross-listed clone deck**, and a decluttered rack footer. 🔭🗂️✨

* **📜 THE CARTRIDGE TAXONOMY LAW**: **cloning-first engines** (they need a reference clip to speak — even ones that ship voices) live in **CLONE**; **TTS-only / TTS-first engines** live in **TTS**, with clone capability shipping as **cross-listed chips**; **studio software** lives in **APPS**. Every cartridge keeps exactly ONE canonical home — download state, ids, and routing are untouched (no reinstalls, no migration).
  * **ROM-19 ZONOS1_STUDIO moved to the CLONE deck** — zero default voices, clone-first tier; **SUB-19A Q4_K Lite** follows its hub.
  * **SUB-18C ZONOS3 Clone Chip cross-lists into CLONE** as a standalone add-on card (badged "↳ home: ROM-18 (TTS tab)") while remaining nested under ROM-18 in the TTS tab — one download, two views.
  * **CLN-05 Voice Clone Studio moved to APPS** (software, not weights — the modules desktop already special-cased it) and cross-lists back into CLONE so cloners still find the workshop where they live.
* **🧹 Rack Declutter (`ModelCatalogTab`)**: removed the per-rack `VRAM Guard` / `CLONE STUDIO` / `EVICT_VRAM` footer strip — engine state lives in the header residency bar, eviction lives in the header FLUSH chip + `TOOL-06` governor (+ the automatic residency policy), and the studio opens from its own cartridge card in two tabs plus the modules desktop. One job per surface.
* **🧪 RACK INVARIANTS UPDATED**: TTS rack = 18 hubs (`ROM-01..18`), CLONE deck = `CLN-01..04` + `ROM-19` (+ `SUB-C1A/C2A/19A` chips), APPS = 8 tiles (`APP-01..07` + `CLN-05`), with cross-list assertions in both catalog test suites.

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V2.7.1_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`).

---


# 🌌 PURR-TTS v2.7.0 // Zonos Rising

### ✨ What's New since v2.6.1

The Zonos family joins the rack: Zyphra's brand-new **ZONOS3-Mini** — a 100M-active-parameter MoE that runs **real-time on phones** — plus the **ZONOS1 Studio** heavy tier, both riding official native ggml/GGUF runtimes with 60-second zero-shot voice cloning baked into the Clone Studio. 🦁🎙️🌍

* **🦁 `ROM-18: ZONOS3_MINI_HUB` — 100M-Active MoE, Real-Time on Device (`PurrModels`, `Zonos3TtsEngine`, `Zonos3NativeBridge`)**:
  * Zyphra ZONOS3-Mini (886M total / 100M active per token, Gated DeltaNet + Latent-MoE) via the official `zonos3.cpp` ggml/GGUF runtime — a 632MB four-file native bundle (`backbone-ptq.gguf` + `zac-keep2.gguf` ZAC-1 decoder + SuperBPE tokenizer + params), rendered at 44.1kHz and resampled into PURR's 24kHz rack.
  * **SUB-18A / SUB-18B voice packs** — 11 default speakers as tiny 192-d MECT-B2 embeddings (896 bytes each!): Cillian (Irish M), Imogen (British F), Jett, Thaddeus (announcer), Willow (ASMR) & Wyatt in English; Rodrigo, Ximena, Liesel, Wolfgang & Gaspard across ES/DE/FR. ZONOS3 speaks 43 languages — packs extend as Zyphra ships them.
  * **SUB-18C Clone Chip** — mounts `spk-encoder.gguf` (43MB) so the Voice Clone Studio accepts **up to 60 SECONDS** of reference audio (the longest window in the deck), encodes it ONCE to a cached embedding, and speaks every line in that identity.
  * **Native emotion steering** — PURR's five sentiment axes (joy/love/anger/sadness/flustered) map onto the `steer.gguf` delivery directions instead of DSP rate tricks.
* **🎙️ `ROM-19: ZONOS1_STUDIO` — The 1.6B Heavy Tier (`Zonos1TtsEngine`, `Zonos1NativeBridge`)**:
  * Zonos-v0.1's entire pipeline in native C++ via `zonos1.cpp` — eSpeak-ng phonemization, prefix conditioner, 1.6B dense transformer with classifier-free guidance, and the DAC-44kHz vocoder — Q8_0 backbone (1.77GB, effectively lossless) with an optional **SUB-19A Q4_K Lite** swap (~1.4GB total, 96.8% top-1 agreement). 5 languages: EN / JA / ZH / FR / DE. Clone-first: 10–30s references through the ResNet293 speaker encoder.
* **🎛️ Rack Integrity**: cartridge bay grew 17 → **19 bays**; Clone Studio now lists **8 engines**; residency governor tracks **6 neural runtimes**; fresh SHA-256 pins for every Zonos asset were verified against upstream LFS oids (`model_manifest.json` regenerated).
* **🛠️ Native plumbing**: `libpurr_zonos3_jni.so` + `libpurr_zonos1_jni.so` build targets with honest stub adapters (fail-soft when sources aren't vendored), `scripts/fetch_zonos_sources.sh` to pull the official runtimes, and NOTICE ledger entries for the MIT runtimes + Apache-2.0 weights.

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V2.7.0_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`).

---


# 🌌 PURR-TTS v2.6.1 // Living Ember

### ✨ What's New since v2.6.0

Butter-smooth continuous hardware ticker scrolling, a show-don't-tell molten/frosted header residency line with a slick quick-flush popup, and uniform module cards across Tab 2. 🔥🧊🎛️

* **🎞️ Smooth Continuous Hardware/CPU Marquee (`MikaStatusBadge` in `MikaComponents`)**:
  * Replaced the width-clipped `Text` + `Modifier.offset` transition with an unconstrained `Canvas` multi-copy ticker (`drawText`) driven by a continuous `withFrameNanos` scroll phase (`26.dp/s`).
  * Eliminated mid-scroll blanking and countdown-tick animation restarts — `1s` keep-warm timer updates now mutate digits in-place while scrolling seamlessly forever.
* **🔥 Show-Don't-Tell Header Residency Line & Slick Quick-Flush Popup (`TtsForgeScreen`)**:
  * Removed the inline `WARM` / `FLUSH` button chip so the residency readout gets the full header column width.
  * **COLD (`COLD: <engine>`):** styled stale and frosted in muted icy slate with a hollow frost ring and zero glow.
  * **WARMING (`WARMING: <engine>…`):** pulsing amber indicator with heat-up glow.
  * **HOT (`HOT: <model> (<timer>)`):** dual-wave molten flame gradient (`#FF6D1C` ↔ `#FFDF73`), animated ember `Shadow` blur, radial fire core dot, and subtle horizontal heat shimmer.
  * **Tap Action:** jumps straight to `TOOL-06` when slotted, or opens the compact `QuickResidencyFlushDialog` popup (`FLUSH RAM/VRAM` + optional `WARM` when cold) when `TOOL-06` is ejected.
* **📐 Uniform Fixed-Size Cyberdeck Module Cards (`OsDesktopAppTile` in `PurrRulebookTab`)**:
  * Locked every card in `> STUDIO_APPS` and `> ENGINE_&_SYSTEM_TOOLS` to a consistent `186.dp` height with single-line ellipsized titles/status notes and a fixed 2-line subtitle slot so sibling cards never grow or shrink unevenly on text wrap.

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V2.6.1_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `54`).

---

# 🌌 PURR-TTS v2.6.0 // Keep It Hot

### ✨ What's New since v2.5.3

Keep Qwen3 1.7B VoiceDesign and heavy neural TTS engines pre-warmed right from the top bar, shield them from Android `lmkd` with an optional persistent notification, and enjoy a cleaner separation between Studio Apps and System Tools. 🔥🧠🗂️

* **🔥 Top Header Engine Residency Bar (`TtsForgeScreen`, `TtsBackendRouter`, `MikaStatusBadge`)**:
  * Replaced the static `// Preset:` header line with a live residency bar tracking `COLD` / `WARMING` / `HOT` status, active accelerator (`GPU`, `NPU`, `CPU`), and countdown or `PIN∞` badge across **all 4 neural runtimes** (`Qwen3`, `LiteRT`, `Sherpa-ONNX`, `ONNX Runtime`).
  * Added one-tap **`WARM`** (pre-mount Qwen3 1.7B VoiceDesign or your active neural engine into RAM/GPU right after typing your prompt) and **`FLUSH`** chips directly in the top bar.
* **⚙️ Basic Keep-Warm Default & Settings Switch (`MikaSettingsSheet`, `VramResidencyPolicy`, `ResidencyTimer`)**:
  * Models stay warm in RAM/GPU for **5 minutes (`300s`)** of idle by default across every backend.
  * Added a **`> MEMORY_&_KEEP_WARM`** toggle in System Settings to disable Keep-Warm completely (`0s` immediate eviction right after each utterance finishes) plus a direct shortcut to `TOOL-06`.
* **🛡️ New Optional `TOOL-06: VRAM_&_KEEP_WARM_GOVERNOR` + Persistent Foreground Service (`VramResidencyModuleWindow`, `PurrKeepWarmService`)**:
  * Optional power-user module (ejected by default in Cartridge Bay ▸ `TOOLS`). Slamming `TOOL-06` unlocks live device RAM telemetry, manual Warm/Flush buttons, custom idle timers (`0s`, `1m`, `5m`, `15m`, `30m`, `∞ Pinned`), and `AUTO_WARM_ON_VOICE_SWITCH`.
  * Includes an optional silent **`PERSISTENT_KEEP_WARM_NOTIFICATION`** Foreground Service (`WARM NOW` / `FLUSH RAM` / `TURN OFF` notification actions) to keep large models warm in RAM across apps; ejecting `TOOL-06` cleanly fail-closes back to the basic policy and stops the service. Manga Dub Studio & Audiobook Studio still evict VRAM safely before Vision LLMs or muxing.
* **🗂️ `APPS` vs. `TOOLS` Overhaul Across Cartridge Bay & Modules Desktop (`PurrModels`, `ModelCatalogTab`, `PurrRulebookTab`)**:
  * Added a 4th Cartridge Bay category (`TTS` | `CLONE` | `APPS` | `TOOLS`) separating the **7 Creative Studio Apps (`APP-01..APP-07`)** from the **6 Engine, Theme, API & Hardware Tools (`TOOL-01..TOOL-06`)** with zero breaking changes to saved `tool_*` IDs.
  * Upgraded Tab 2 Modules Desktop with a compact **`ALL` | `APPS` | `TOOLS`** filter bar over two labeled sections (`> STUDIO_APPS` on top, `> ENGINE_&_SYSTEM_TOOLS` below).
* **✅ Tests**: Updated and expanded unit tests (`PurrHeavyEnginesTest`, `PurrPremiumCatalogTest`, `PurrTextProcessorTest`) alongside `verify_project.py` and `align_sherpa_ort_abi.py --self-test`.

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V2.6.0_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `53`).

---

# 🌌 PURR-TTS v2.5.3 // The Clean Bus

### ✨ What's New since v2.5.2

Every Sherpa-ONNX TTS hub mounts cleanly again, Manga Dub Studio cast clones stay inside the studio, and every TTS engine owns its own voice bus end-to-end. 🛡️🎙️🔒

* **🧬 Sherpa-ONNX / ONNX Runtime ELF ABI Alignment (`scripts/align_sherpa_ort_abi.py`)**:
  * Fixed the native `OrtGetApiBase@VERS_1.28.2` symbol-version mismatch against `onnxruntime-android:1.31.1` (`VERS_1.31.1`) that broke `dlopen()` (`"<Cartridge> failed to mount"`) across Kokoro Neural Hub, KittenTTS, Piper VITS, Inflect V2 Neural, Icefall VITS Studio, LJS Lexicon, and AISHELL-3 174.
  * Added `scripts/align_sherpa_ort_abi.py` (with `--self-test` and `--verify-apk`) and wired it directly into `.github/workflows/build-android-apk.yml` so CI aligns the vendored Sherpa AAR and rejects any release APK whose `.so` dependencies fail ELF ABI verification.
* **🎛️ VITS Frontend & Meta MMS Mount Fixes (`SherpaOnnxEngine`, `ModelCatalogManager`)**:
  * Stopped `SherpaOnnxEngine.resolveStableEspeakDir` from injecting `shared_espeak` into lexicon-based (`LJS`, `AISHELL-3`, `VCTK`) or character-based (`Meta MMS`) VITS models.
  * Removed cross-hub fallback in `resolveMountTarget`, improved native `Throwable` mount diagnostics, and recognized `Meta MMS` bundles in `ModelCatalogManager.hasCompleteSherpaExtract`.
* **🎬 Manga Dub Studio Cast Clone Isolation (`PurrModels`, `PurrProfileRepository`, `MangaDubStudioManager`, `TtsForgeViewModel`, `PurrRulebookTab`, `MangaDubStudioModuleWindow`)**:
  * Marked Manga Dub Studio auto-clones and Manga-scoped clones with `isMangaOnly` / `mangaOnly`. Cast clones no longer bleed into Tab 1 voice selectors, Clone Studio counters/lists, or Android OS TTS, and registering a cast clone no longer auto-slots the `CLN-04` Qwen Cloning Hub.
  * Each cast card dropdown now lists only general voices plus that character's own clone.
* **🔒 Strict Per-Engine Voice Isolation (`TtsForgeScreen`, `PurrProfileRepository`, `TtsBackendRouter`, `PurrTtsService`)**:
  * Scoped Dual-Voice Split (`1. NARRATOR_VOICE` & `2. DIALOGUE_VOICE`) strictly to `voicesForSelectedEngine`, kept `primaryVoiceId` and `dialogueVoiceId` synced per engine, enforced `enabledSubCartridges` gating, added startup self-healing for stale cross-engine or Manga voices, tightened `isKokoroVoice` to the 54 v1.0 base IDs, and scoped `PurrTtsService` (`activeEngineVoices`) strictly to the active engine.
* **✅ Tests**: Added pure-JVM verification (`manga cast clones stay isolated from general tts and engines isolate primary and dialogue voices` in `PurrHeavyEnginesTest`) alongside `verify_project.py` and `align_sherpa_ort_abi.py --self-test`.

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V2.5.3_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `52`).

---

# 🌌 PURR-TTS v2.5.2 // The Unskippable Read

### ✨ What's New since v2.5.1

The long-dub mux crash is **root-caused and dead**. `MediaExtractor.readSampleData` throws a messageless `IllegalArgumentException` when a sample exceeds the read buffer — and with a 1-second keyframe interval over dense 720p manga pages, long dubs reliably produce keyframes larger than the fixed 512KB read buffer. Short dubs never exceeded it, which is why 1–2 page manga worked while 13-page manga died at `MUXING .MP4 VIDEO & AUDIO...` with a bare `null`/class-name error. 📏🔎🛡️

* **📏 Dynamic Read Buffer (`MangaMotionVideoMuxer.muxVideoAndAudio`)**:
  * The extractor buffer is now seeded from the video track's reported `KEY_MAX_INPUT_SIZE` (+64KB headroom, 512KB floor) via the new pure law `MangaDubDiag.extractionBufferCapacity`.
  * Grow-on-demand before **every** read (video & audio loops): the upcoming sample size is peeked via `MediaExtractor.sampleSize` — which does NOT advance the cursor — and the buffer grows to fit before `readSampleData` is ever called. An oversized keyframe can no longer detonate the mux.
* **🏷️ Named Sub-Steps (messageless-IAE law, everywhere)**:
  * Every `MediaMuxer`/`MediaExtractor` call in the remux — constructor, `setDataSource` ×2, `getTrackFormat` ×2, `addTrack` ×2, `start` — now rethrows as a named `IllegalStateException` with the file, size and sub-step (`Mux step: setDataSource failed on video intermediate ...`), not a bare class name.
  * The **direct video path** (`encodeVideoTrack`) gets the same treatment: `addTrack`, `start` and `writeSampleData` failures now report `Video mux: sample #N failed (pts=…, …B): <cause>` — the v2.5.0 diagnostics law finally covers both paths.
* **🛑 Video Finalization Law (v2.4.1 parity)**:
  * `encodeVideoTrack`'s `muxer.stop()` failure is now CAPTURED and rethrown with a name (`Video mux: MediaMuxer.stop failed (video intermediate has no moov box)`) instead of being silently swallowed into a broken intermediate that limped to the remux step.
* **🔎 Null-Message Killer (`MangaDubDiag.describeThrowable`)**:
  * `PRODUCTION ERROR` / `COOK ERROR` now report class + cause chain + top stack frames — `PRODUCTION ERROR: null` is retired. The chapter status stores the same described text instead of a literal `null`.
* **✅ Tests**: 55/55 pure-JVM tests green — new `describeThrowable` (null-message IAE + cause chain) and extraction-buffer law tests.

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V2.5.2_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `51`).

---

# 🌌 PURR-TTS v2.5.1 // The Director's Cut

### ✨ What's New since v2.5.0

The studio now remembers your settings, hands you a cleaner import panel, and takes direction like a proper auteur: an optional **DIRECTOR'S NOTES** box steers casting & voices before the cook, a fixed studio-grade **clone seed** keeps cloned voices consistently good, and the defaults are tuned for one-tap dubs. 🎬🎚️💾

* **🎬 Director's Notes (`MangaSeriesProject.directorNotes` / `MangaTextBender.withDirectorNotes`)**:
  * New optional input right below SERIES_TITLE — e.g. "the bunny dude has a deep, gravelly voice". Your notes ride into **all three LLM touchpoints**: page-scan cast discovery, cast consolidation, and the VoiceDesign forge (which now also feeds the standard clone seed).
  * Injected as a labeled `DIRECTOR'S NOTES (USER DIRECTIVES - MUST OBEY):` block; blank notes pass the prompt through **byte-identical** — KV prefix cache untouched for users who leave it empty.
  * Pre-fills from the active project, so re-imports edit notes instead of wiping them.
* **🔊 Standard Clone Seed (`MangaTextBender.STANDARD_CLONE_SEED_TEXT`)**:
  * Clone-lock now anchors on a fixed, engineered 192-character reference transcript (~11–13s, full prosody span: exclamation, ellipsis pause, statements, tag question) instead of the character's own dub lines. Qwen3-TTS cloning wants 5–15s of natural conversational reference + an exact transcript — dub lines were a lottery.
  * Every character clones from the same fair seed; timbre identity still comes from each character's VoiceDesign instruct prompt. `FALLBACK_VOICE_SEED` remains the retry anchor.
* **🧬 Clone Lock Default OFF (`lockVoicesViaCloning`)**:
  * The Qwen/Pocket clone lock tightens pitch consistency but can introduce audio glitches on manga with lots of different text boxes — it's now **opt-in**. Turn it ON for simple casts and maximum pitch consistency.
  * Explicit user choices persist; never-touched prefs pick up the new default automatically.
* **💾 Persisted Cook Settings (`MangaDubStudioManager` / `MangaDubStudioModuleWindow`)**:
  * AUTO-COOK FULL .MP4 and PAUSE IF FLAGGED now survive app restarts (prefs `manga_auto_cook_full_mp4` / `manga_pause_on_flags`) — they previously reset on every launch. Per-project values still override.
* **⚡ New Cook Defaults**: **AUTO-COOK FULL .MP4: ON** and **PAUSE IF FLAGGED: OFF** out of the box — one-tap dubs with no mid-render interruptions (Pre-Cook inspection stays available via the toggle).
* **🎚️ Reading Dropdown (`MangaDubStudioModuleWindow`)**: the three reading orders collapsed from a pill row into one terminal-styled dropdown (Manga / Comic / Webtoon) — same neon skin, less horizontal space.
* **✅ Tests**: 53/53 pure-JVM tests green — new `standard clone seed is a studio-grade qwen reference clip` + `director notes wrap into labeled must-obey directive section`; the clone-lock default test flipped to the new law.

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V2.5.1_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `50`).

---

# 🌌 PURR-TTS v2.5.0 // The Unstoppable Dub

### ✨ What's New since v2.4.3

Hour-long dubs are no longer all-or-nothing: **PAUSE and RESUME** the cook at safe boundaries, and when anything fails, **RETRY resumes from the last voiced line** instead of re-synthesizing the whole chapter. Plus named diagnostics for every mux-level failure — no more bare "IllegalArgumentException". ⏸️♻️🔍

* **⏸️ Pause & Resume (`MangaDubStudioManager`)**:
  * New gold `⏸ PAUSE` / `▶ RESUME` control in the cooking banner. Pause is cooperative: the job suspends at the next safe boundary (page scan, per-line synthesis, rescue batch, verification gate, or right before the irreversible mux) — never mid-sample.
  * The banner shows a paused hint line and the telemetry keeps elapsed time ticking; nothing is lost.
* **♻️ Resume-from-Checkpoint Retry (`MangaDubStudioManager`)**:
  * Every voiced line is already on disk as `lineId.wav` — a RETRY now preloads those wavs as a checkpoint and **re-voices only the missing lines**. A failure after an hour of processing resumes in minutes.
  * Applies to: error recovery, process death, and post-cancel resumes alike. New `🔁 RETRY DUB (RESUMES FROM CHECKPOINT)` pill appears whenever a chapter sits in FAILED state.
* **🔍 Named Mux Diagnostics (`MangaMotionVideoMuxer`)**:
  * Every `MediaMuxer.writeSampleData` (video, audio & AAC tracks) is wrapped with context — failures now report `Mux: video sample #842 failed (pts=…, 412kB): <cause>` instead of a bare class name.
  * A corrupt/truncated per-line wav (disk pressure on long dubs) degrades to a silence span with a log entry instead of killing the whole mux.
* **⚠️ Disruption Confirmations (`MangaDubStudioModuleWindow`)**:
  * STOP now asks first: "CANCEL THE RUNNING DUB?" — explaining that every voiced line is checkpointed and RETRY resumes from there (CANCEL DUB / KEEP GOING).
  * Deleting a project or chapter while a dub is running warns that the deletion also cancels the cook.
* **🗑️ Housekeeping**: the DEMO button retired from the import panel (the sample generator remains available internally).

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V2.5.0_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `49`).

---

# 🌌 PURR-TTS v2.4.3 // The Fallback Protocol

### ✨ What's New since v2.4.2

Cloud API models conk out — refusals, censorship walls, rate limits, dead endpoints. The Manga Dub Studio now **survives them**: a new **Local LLM Fallback** setting mounts the on-device Gemma VLM the moment the API model fails during planning, so a cloud hiccup costs seconds instead of the whole dub. 🔀🛡️

* **🔀 Local LLM Fallback — API auto-recovery (`LiteRtGemmaVisionEngine` / `MangaDubStudioManager`)**:
  * New user setting (default ON) inside ADVANCED_SCAN_SETTINGS — visible whenever an API vision engine is selected.
  * **ON**: if the API model fails or returns blank at ANY planning pass — chapter storyboard sheets, per-page panel OCR, or story & cast consolidation — the on-device Gemma VLM **mounts and takes over** that sheet/page/consolidation, then hands back to the normal pipeline.
  * **OFF**: strict API isolation (the v2.2.2 behavior, now user-controlled) — API failures are retried up to 3 attempts, then the failing page is skipped and the dub continues.
  * Every fallback engagement is logged: `🌐 [engine] conked out — 🔀 MOUNTING LOCAL VLM FALLBACK for Page N...`.
  * No local .litertlm model installed? Graceful degradation with an explicit log — the deterministic consolidator and per-page skip paths still apply.
* **📐 Fixed-Height Import Buttons (`MangaDubStudioModuleWindow`)**:
  * The IMPORT and DEMO buttons no longer resize themselves between the DUB/STORYBOARD label variants — fixed 46dp height, single-line labels, zero layout jitter.

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V2.4.3_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `48`).

---

# 🌌 PURR-TTS v2.4.2 // The Shapeshifter

### ✨ What's New since v2.4.1

The import flow collapses into **ONE smart button** that accepts .cbz, .zip, .cbt or any pile of image files and figures it out for you — plus a root-cause fix for the "Immutable bitmap passed to Canvas constructor" crash that hit pages at 1024px or smaller, and a Narration selector that finally matches the rest of the studio's controls. 🖼️🎭

* **🖼️ Root-Cause Fix: "Immutable bitmap passed to Canvas constructor" (`LiteRtGemmaVisionEngine` / `MangaDubStudioManager`)**:
  * `Bitmap.createScaledBitmap` returns the SOURCE bitmap itself when the dimensions are unchanged (pages <= 1024px max-dimension) — and BitmapFactory-decoded pages are IMMUTABLE, so drawing the vision-engine's cyan panel annotations on it crashed.
  * **MUTABILITY LAW**: the page decode now requests `inMutable = true`, and the renderer defensively copies to a mutable bitmap whenever the scale call aliases the source. Pages of ANY dimension now scan cleanly (this is also why it seemed inconsistent — it depended on each page's pixel size).
* **🖱️ ONE Smart Importer Button (`MangaDubStudioManager` / `MangaDubStudioModuleWindow` / `TtsForgeViewModel`)**:
  * The two import buttons collapse into a single **"+ IMPORT & DUB (CBZ · ZIP · IMAGES)"** picker that accepts archives AND loose image files in one place.
  * New `importMangaFiles` router classifies the selection: one .cbz/.zip/.cbt archive -> the archive pipeline; any set of image files -> the loose-image pipeline (selection order = page order); multiple archives or a mixed archive+image selection -> clear guidance instead of guessing.
* **🎭 Narration Selector Restyled (`MangaDubStudioModuleWindow`)**:
  * The MIKA Narrator toggle is now a compact `NARRATION: [MIKA ON] [MIKA OFF]` pill row matching the CAST QTY selector style, with the full explanation moved below the cast-qty blurb as a state-aware info line.

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V2.4.2_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `47`).

---

# 🌌 PURR-TTS v2.4.1 // The Loose Pages

### ✨ What's New since v2.4.0

Two big ones: the **~50% "Unknown extract error" that killed dubs at the very last mux step is fixed at the root**, and the Manga Dub Studio now accepts **loose image files directly** — pick individual pages (any supported format) and dub them, no archive needed. 🖼️🔧

* **🔧 Root-Cause Fix: the intermittent "Unknown extract error" at MUX (`MangaMotionVideoMuxer`)**:
  * **The full failure chain**: the AAC encoder's EOS drain had a 2.5s budget (250 x 10ms) — under device load it could miss the window; `muxer.stop()` failing was then **swallowed by `runCatching`**, leaving the intermediate `.m4a` written WITHOUT its moov box (broken/trackless); the mux step then hit a **messageless** platform exception on the invalid file → `Unknown extract error` right after "MUXING .MP4 VIDEO & AUDIO...".
  * **EOS drain persistence**: budget raised to 20s per pass x 3 passes (~60s ceiling) — the encoder is drained until EOS is actually observed.
  * **Finalization Law**: `muxer.stop()` failure is now CAPTURED, never swallowed; if the audio track was not finalized (stop failure / no output format / EOS never drained), the mux fails LOUDLY with a real diagnostic instead of silently handing a broken file downstream.
  * **Intermediate validation**: the mux step validates both intermediates have >= 1 track (with file names in the error) and `setDataSource` moved inside the try (fixes leaked MediaExtractor handles on throw).
  * **Better crash diagnostics**: messageless exceptions now report their class (`err.javaClass.simpleName`) instead of "Unknown extract error" / "Production failed: null".
* **🖼️ Loose Image File Import (`MangaDubStudioManager` / `MangaDubStudioModuleWindow` / `TtsForgeViewModel`)**:
  * NEW cyan button **"+ IMPORT IMAGE FILES & DUB"** — multi-select individual image files (any supported format: JPG/PNG/WebP/GIF/BMP/HEIC/HEIF/AVIF) and they become the chapter pages directly, in selection order.
  * Everything downstream is the exact same pipeline as archives: BFS panel slicing -> Gemma vision OCR -> cast discovery -> Qwen voice forging -> motion .MP4.
  * Per-file telemetry (`Page 1: IMG_1234.jpg (812 KB)`) and real error messages for denied read access or 0-byte copies.

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V2.4.1_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `46`).

---

# 🌌 PURR-TTS v2.4.0 // The Universal Import

### ✨ What's New since v2.3.0

The Manga Dub Studio now opens the gates: **every image format Android can decode** is a first-class page format, **.ZIP archives are officially supported** alongside .cbz — and the voice forge finally works the way a studio should: all of a character's lines forge under one mounted voice, and every produced clip is **audited against its spoken line** and re-recorded when it sounds wrong. 📚🎙️⚖️

* **📚 Universal Image Format Support (`MangaCbzExtractorUtils`, `MangaDubModels`)**:
  * The page allowlist grew from 6 formats to everything Android's BitmapFactory decodes: JPEG family (jpg/jpeg/jpe/jfif), PNG/APNG, WebP, GIF, BMP/DIB, **HEIC/HEIF/HIF (Android 8+)** and **AVIF/AVIFS (Android 12+)**.
  * New **ISOBMFF `ftyp` magic sniffing**: extensionless HEIC/HEIF/AVIF entries are detected by their container brand (bytes 4-7 "ftyp", brand at 8-11). MP4 video brands (isom/mp42) deliberately fall through so videos never import as pages — the extension only names the extracted file, BitmapFactory decodes by content.
* **📦 Official .ZIP / .CBT Import (`MangaDubStudioModuleWindow`, `MangaDubStudioManager`)**:
  * The file picker now claims `application/vnd.comicbook+zip`, `application/x-zip-compressed`, `application/x-cbt` and `application/x-tar` alongside .cbz — the import button, onboarding blurb and header all read `.CBZ/.ZIP`, and the extractor was always container-name agnostic.
  * Formats Android cannot decode (TIFF/SVG/ICO/PSD...) are no longer silently skipped: new `KNOWN_UNDECODABLE_IMAGE_EXT` diagnostics name exactly what was skipped and how to fix it ("skipped undecodable image format(s): TIFF — convert pages to PNG/JPG/WebP").
* **🎭 Character-Affinity Voice Forging (`MangaDubStudioManager`)**:
  * The dub plan now groups by CHARACTER — all of character 1's lines forge contiguously under one mounted voice, then character 2, and so on. v2.1.2's engine-affinity batching only grouped by engine spec, so lines still interleaved speakers (A,B,A,B...) and every swap re-primed the neural voice context: slow, and an hallucination amplifier.
  * Engine-mount affinity is preserved (character groups are ordered so same-spec characters stay contiguous — one native mount per spec), and reassembly stays ID-based, so the MP4 timeline still plays in strict reading order.
* **⚖️ MangaAudioAudit — the clip quality gate (`MangaAudioAudit`, `MangaDubStudioManager`)**:
  * The v2.3.0 verification gate proved a wav EXISTS; this audit proves it SOUNDS like the line. Deterministic DSP checks on every produced clip: **duration sanity** (rendered vs ~55ms/char expected — <0.30x = truncated generation, >4.0x = runaway/stutter), **speech span** (first-to-last audible sample; <25% of clip = mostly-silent degenerate output), **clipping** (>10% full-scale samples) and **NaN/Inf** degeneration.
  * A failed audit triggers ONE diversified re-record (plain-words variant token stream) and the better take wins (passing > failing, then fewer failure reasons, then log-space duration deviation). Both takes failing keeps the first — a flawed clip still beats a silent subtitle.
  * Every verdict lands in the telemetry log: `🔁 AUDIO AUDIT FAIL [CHAR]: truncated... — re-recording` → `✅ AUDIO AUDIT RETRY OK`.

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V2.4.0_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `45`).

---

# 🌌 PURR-TTS v2.3.0 // The Verified Dub

### ✨ What's New since v2.2.2

The Manga Dub Studio gets Master's coverage law: the Cast QTY caps VOICES, never transcription — and every counted spoken line is now **verified to have actually produced audio** before the dub is declared done. Plus the MIKA Narrator toggle and the chunk-onset character filter that kills those "weird audio glitches at the beginning of chunks." 🎤⚖️🔊

* **⚖️ Deterministic Weighted Cast Assignment (`MangaCastAssignmentEngine`, `MangaDubModels`)**:
  * NEW pure engine, runs post-consolidation in both the vision scan and re-casting: every UNKNOWN / placeholder / unmatched speaker is scored against the roster with weighted evidence (VLM candidate guesses +40 > bubble tail target +30 > gender hint +25/−15 > name morphology ≤+18 > reading-order adjacency +12).
  * A confident winner (score ≥ 30 AND margin ≥ 8; single-cast rosters fold at ≥ 0) is auto-assigned; ambiguous ties keep their Pre-Production flag but lead the candidate list so Auto-Resolve proposes the weighted best first.
  * Nothing is ever dropped — unresolved lines still dub through Universal Cast Coverage role voices.
  * **Test-caught overflow fix**: the single-candidate margin check computed `score − Int.MIN_VALUE` in Int arithmetic, which wraps NEGATIVE and silently blocked single-cast auto-assignment — now compared in Long space (`MangaDubStudioTest` caught it on first run; 48/48 green).
* **🎤 Voice Line Verification Gate (`MangaDubStudioManager`)**:
  * Before reassembly, EVERY planned spoken line is audited (rendered path + physical wav > 44-byte RIFF header); failures get a final rescue ladder through a genuinely different engine lane (first non-Qwen3 cartridge, else base retry × direct → 250ms cool-down → plain-words variant).
  * User-pinned voices no longer skip rescue entirely.
  * Telemetry reports `🎤 VOICE VERIFICATION PASSED: 17/17 SPOKEN LINES CONFIRMED` or `⚠️ VERIFICATION: 15/17 VOICED (2 SILENT)` with the failing lines named in the log.
* **🗺️ Coverage-First Cast Law (all 5 VLM prompt sites)**:
  * The Cast QTY is now a VOICE POOL, not a transcription filter — transcribe EVERY enclosed bubble; apparent surplus speakers fold into the closest roster member (same gender first) at confidence 0.45 with `candidate_speakers`; NEVER omit, NEVER output UNKNOWN, NEVER mislabel spoken dialogue as floating SFX to satisfy the count.
  * Ends the "page 2 skipped" scar where a small VLM under contradictory constraints silently dropped whole pages of dialogue.
* **🎙️ MIKA NARRATOR ON/OFF (`MangaSeriesProject` / `MangaDubStudioModuleWindow`)**:
  * New toggle directly above CAST QTY (default ON): OFF = boxed narration stays extracted & reviewable but is skipped in the dub (no synthesis, no timeline slot, no subtitle) — fully reversible, character speech bubbles are never affected.
  * Narrator voice routing now honors `NARRATION` labels via `isNarratorName`; the muxer filters true narrator lines from the timeline when narration is off.
* **🔊 Trusted-Speaker Laugh Rescue (`MangaTextBender`)**:
  * Elongated-SFX detection split: environmental sounds ("Shaaa", "FWOOSH") still drop regardless of speaker, but laughter ("OH HO HO HO", "HA HA HA") inside a KNOWN cast member's bubble is now VOICED dialogue — ojou-sama laughs are performed in dubs.
* **✨ Onset-Safe Character Filter (`MangaTextBender`)**:
  * Fixes the "weird audio glitches at the beginning of chunks": the manga path never had the chat path's Emoji Vaporizer, so ♪ (U+266A), arrows, ★☆♥, emoji, zero-width characters, fullwidth ！（ and CJK brackets 「」 could all LEAD a chunk straight into Qwen3/LunaVox → onset hallucinations.
  * Pictographs & invisibles vaporize, fullwidth/CJK punctuation maps to ASCII speech equivalents, and a deterministic guard forces EVERY chunk to start on a spoken letter or digit (symbol-only lines dissolve and skip).
* **💾 `tailTarget` persistence (`MangaSpeechLine`)**: the VLM's raw `tail_target` bubble-tail evidence is now persisted and weighed by the resolver instead of discarded at parse time (old projects decode cleanly).

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V2.3.0_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `44`).

---

# 🌌 PURR-TTS v2.2.2 // Qwen3 Dub Fix, Strict API/Local Vision Lock & Batch Counter Fix

### ✨ What's New since v2.2.1

Critical fix for Manga Dub Studio Qwen3 voice synthesis (`Failed to generate speech` / `Seed clip empty`), strict API-vs-Local Vision LLM isolation, and exact dub progress counting. 🎙️🔒🌐

* **🔊 Root Cause Fix for Qwen3 `Failed to generate speech` & `Seed clip empty` (`patches/lunavox_opencl_gpu_offload.patch`, `purr_qwen3_jni.cpp`, `MangaDubModels`)**:
  * **LunaVox 4D M-RoPE Batch Overflow Fix**: Qwen3-TTS `TalkerPredictor::run_prefill` passes 4D M-RoPE position arrays (`n_prompt_tokens * 4`), while `talker_batch_` was capped at `n_ctx` (`768` / `1024`). Any prompt ≥193 tokens (all cast VoiceDesign prompts and clone seeds) deterministically tripped `pos_count exceeds batch capacity`. Scaled `talker_batch_` capacity to `min(n_ctx * 4, 8192)` and clamped `max_frames` inside `talker_ctx_cap_ = 2048` so prompts and seeds never overflow context.
  * **Safe Decode Token Scaling & Sampling (`purr_qwen3_jni.cpp`)**: Replaced `tlen * 14` (which pushed `141+` char clone seeds & bubbles past `talker_n_ctx = 2048`) with safe 12.5 Hz bounds (`default 400`, scaled up to `1400` only for >200-char monologues), and tuned sampling to `temperature = 0.78 / top_p = 0.95`.
  * **Instruct Token-Diet Compaction**: `compactQwenVoiceDesignPrompt` strips reasoning tags/markdown and prevents `composePrompt` + `nuance` + `voice_design_prompt` duplication on verbose API LLM outputs, while `composeVoiceSeedTranscript` caps seed clips cleanly at `<= 125` chars.
* **⚡ Automatic Qwen3 GPU → CPU Failover & Qwen-First Priority (`Qwen3TtsEngine` / `TtsBackendRouter` / `MangaDubStudioManager`)**:
  * If Adreno OpenCL offload fails at load or synthesis time, `Qwen3TtsEngine` automatically falls back to CPU NEON and retries cleanly.
  * Qwen3 voices (`VoiceDesign`, `Base Clone`, `CustomVoice`) route straight to `QWEN3_NATIVE` whenever downloaded, and `MangaDubStudioManager` adds a contiguous `QWEN_CUSTOM_RESCUE` pass (plus Qwen3 0.6B CustomVoice fallback before non-Qwen engines) so dubs stay Qwen-first unless a character is manually edited to another engine.
* **🔒 Strict Vision Engine Isolation (`LiteRtGemmaVisionEngine` / `MangaDubStudioManager` / `MangaDubStudioModuleWindow`)**:
  * Selecting an API LLM (`TOOL-12`) now locks **100% of Storyboard, Page OCR, Consolidation, and Casting** onto the selected API endpoint (with automatic 1x API retry) and transitions cleanly straight to Qwen3 Voice Forge — it can **never** fall back to mounting a local `.litertlm` VLM on timeout, blank reply, or silent splash pages (`"panels":[]`).
  * Switching projects syncs the active Vision LLM selection cleanly with each project.
* **📊 Dub Progress Counter & Full Diagnostics Fix (`MangaDubStudioManager`)**:
  * Fixed the Voice Forge progress counter overflowing past 100% (e.g. `28/16`) by removing a duplicate increment during `dubPlan` construction, and widened `⚠️ EMPTY AUDIO` failure summaries to 160 chars.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V2.2.2_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `43`).

---

# 🌌 PURR-TTS v2.2.1 // LunaVox Empty-Audio Retry Ladder

### ✨ What's New since v2.2.0

Voice-forge resilience hotfix: the upstream LunaVox codec occasionally emits zero audio for a specific token stream ("empty audio during speech codec decoding") — the dub forge now fights back with a diversified retry ladder and full failure diagnostics. 🔊🐾

* **🔊 Diversified Empty-Audio Retry Ladder (`MangaDubStudioManager` / `MangaTextBender.qwenRetryTextVariant`)**:
  * **Field scar**: the Qwen3 talker ran fine but the Codec24Hz vocoder stage returned zero audio for certain lines — and an *identical* retry deterministically repeats the failure when the cause is sampling degeneration.
  * The dub forge now tries **three ways**: the prepared line as-is → an identical retry after a 350ms cool-down (transient mount hiccups) → a **diversified token stream** rebuilt as plain words (`qwenRetryTextVariant`: punctuation stripped, terminal period enforced). A stuck codec gets a genuinely different input instead of the same losing lottery ticket.
* **🔍 Richer Failure Diagnostics**:
  * The `⚠️ EMPTY AUDIO` cooking-console line now names the **voice id and the offending text** alongside the engine summary — LunaVox codec failures are diagnosable from the console alone, no logcat required.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V2.2.1_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `42`).

---

# 🌌 PURR-TTS v2.2.0 // MIKA's Casting Room — Adaptive Cast Refinement & Silly-Name Privilege

### ✨ What's New since v2.1.2

The storyboard preview only sees thumbnails; the deep panel scan sees the truth. Now the consolidation pass is explicitly MIKA's casting room — she corrects her provisional cast with full-script evidence, fixes genders, polishes descriptions, and is welcome to give nameless characters delightfully silly names. 🎭🐾

* **🎭 MIKA's Casting Room (`buildCastConsolidationPrompt`)**:
  * The consolidation pass is now framed as **MIKA reviewing her own provisional storyboard cast** with the full transcribed script: real names spoken or written in the manga **always override** placeholder/role labels (THE_WOMAN → OJOU_SAMA when the script addresses her), gender mistakes get fixed (the cloned voice depends on it), and visual descriptions get polished with deep-scan details.
  * **MIKA's naming privilege**: when a character's true name is never revealed, she is welcome to give them a fun, affectionate, family-friendly silly cast name that fits their vibe — `SIR_HOPPINGTON` for a dignified rabbit butler, `MARSHMALLOW_MENACE` for a chaotic gremlin — kept stable across the whole chapter. Real names always beat silly names.
* **🛡️ Contamination Guards (`parseCastConsolidation`)**:
  * `canonical_name` may never be NARRATOR, MIKA, UNKNOWN, or empty — the director cannot name a character after herself. `line_fixes` may not re-attribute lines to MIKA either. Silly names pass; self-naming does not.
* **🧬 Rename-Safe Voice Locks (verified)**:
  * Cast renames preserve character identity and voice state — `autoCloneVoiceId` / `autoClonePromptHash` / assigned voices survive THE_WOMAN → OJOU_SAMA-style renames, so an already-cloned voice keeps its lock and only re-seeds if its design prompt actually changed.
* **💡 Cast Qty Field Guidance**:
  * The `CAST QTY:` hint now carries Master's field insight: **Auto works fine, but small/tiny VLMs follow an explicit speaker count noticeably better** — exact direction during storyboarding & consolidation measurably improves attribution on E2B-class models.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V2.2.0_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `41`).

---

# 🌌 PURR-TTS v2.1.2 // Engine-Affinity Dub Batching & Vision Source Priority Law

### ✨ What's New since v2.1.1

Dub reliability hotfix: the Qwen3 voice forge no longer thrashes its native engine between characters, silent undubbed lines are now loudly diagnosed, and picking a LOCAL vision tier finally stays local. 🎙️🔧📖

* **🎙️ Engine-Affinity Dub Batching (`MangaDubStudioManager`)**:
  * **Field scar**: the per-line synthesis loop interleaved characters, forcing the Qwen3 native engine to **destroy + reload its llama.cpp model on every clone↔design character alternation** (a full native mount per switch). Under that churn — especially right after the vision-phase memory evictions — native synth intermittently returned **empty PCM**, leaving lines in the final video as silent "undubbed" subtitles (exactly the "perfectly choreographed video without any spoken dialogue" failure).
  * Now the dub is built as a **plan first**, jobs are **grouped by mounted engine spec** (`QWEN_CLONE` / `QWEN_DESIGN` / `QWEN_CUSTOM` / per-backend groups), and each group synthesizes **contiguously — one native mount per group** — then the chapter reassembles in original reading order. Local + API vision paths both feed the same QWEN-prioritized forge.
* **⚠️ Empty-Synthesis Visibility & Bounded Retry**:
  * An empty PCM result is retried once after a short cool-down (transient native mount hiccups under memory pressure), and if it stays empty the cooking log now names it: `⚠️ EMPTY AUDIO [SPEAKER] via <engine summary> — line left undubbed`. Silent failures are over.
* **🗺️ Vision Source Priority Law (`setSelectedVisionModel`)**:
  * **Field scar**: picking a LOCAL vision tier still got hijacked back to the API — the legacy power-user LAN URL persisted in the project and `resolveOpenAiRequestTarget` kept preferring it over any local model.
  * Selecting a local tier now **revokes the legacy LAN URL** for the active project (TOOL-12 OpenAI engines remain a deliberate, explicit selection). Local stays local; API stays a choice.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V2.1.2_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `40`).

---

# 🌌 PURR-TTS v2.1.1 // OpenAI Vision Provider Hardening (Clinepass & NanoGPT) + Sleek Cast Qty

### ✨ What's New since v2.1.0

Quick hotfix & polish release for **`TOOL-12` (`OPENAI_VISION_API_HUB`)** and **`TOOL-11` (`MANGA_DUB_STUDIO`)**: fixes `HTTP 500: Empty response content` on **Clinepass**, eliminates false empty-content errors on **NanoGPT** & reasoning VLMs, adds live endpoint model discovery across providers, and shrinks the oversized `CAST QTY` / `CHAR_CAP` boxes into razor-sleek inline numeric pills. 🌐🎬🎙️

* **🌐 Cross-Provider OpenAI Vision API Hardening (`PurrModels` / `LiteRtGemmaVisionEngine` / `OpenAiVisionModuleWindow`)**:
  * **Clinepass Fix (`HTTP 500` & Wrapper)**: Removed the tight `max_tokens: 24` / `temperature: 0.0` cap on `TEST API` (which starved reasoning models like `cline-pass/kimi-k3` / `glm-5.3-flash` / `mimo-v2.6-flash` during thinking and triggered `500 Empty response content`), sends `X-Response-Format: openai` + unwraps `{success, data}` envelopes, and updates the Clinepass preset default to **`cline-pass/kimi-k3`**.
  * **NanoGPT & Reasoning VLM Support**: Rescues outputs when reasoning models populate `message.reasoning` / `message.reasoning_content` / SSE deltas, sends `text` before `image_url` in multimodal requests (OpenRouter/gateway best practice), sanitizes accidental `"Bearer "` key prefixes, auto-adapts `400` temperature/token-limit rejections across GPT-5 / o-series endpoints, and retries transient `5xx` gateway hiccups once.
  * **Live Model Discovery (`FETCH MODELS`) & Preset Chips**: `TOOL-12` now queries `/models` across NanoGPT, OpenRouter, Clinepass, OpenAI, Together, Groq, and Custom servers, surfaces vision-capable models in a dropdown alongside 1-tap preset chips, and cleanly syncs fields when switching providers.
* **🎛️ Sleek Compact `CAST QTY` & `CHAR_CAP` Pills (`MangaDubStudioModuleWindow`)**:
  * Replaced the tall Material3 `OutlinedTextField` boxes with a compact `42×22dp` `BasicTextField` numeric pill (`AUTO` placeholder centered inline between `-` and `+` pills) in both the Studio scan panel and Pre-Cook Review bar.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V2.1.1_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `39`).

---

# 🌌 PURR-TTS v2.1.0 // Story Cohesion, Pre-Cook Cast Studio & OpenAI Vision Hub

### ✨ What's New since v2.0.0

Major Manga Dub Studio & audio cleanliness release: cohesive cross-page storytelling and gender-locked casting for local VLMs, a Pre-Cook Editing & Character Count stage (`AUTO` default), onset glitch elimination, strict single-chunk bubble synthesis, and an optional OpenAI Vision API Hub (`TOOL-12`, disabled by default). 🎬📖🎙️

* **🗺️ Cross-Page Story & Cast Consolidation (`LiteRtGemmaVisionEngine` / `MangaCastConsolidator`)**:
  * **Readable Multi-Sheet Storyboarding**: Contact sheets now sample up to 8 pages across the chapter at higher resolution (up to 4 pages per `1280×1280` sheet) so local VLMs extract full chapter plot arcs, character relationships, and accurate `male`/`female` genders before detailed scanning.
  * **Post-OCR Consolidation Pass**: Right after page OCR finishes (while the local VLM stays resident in RAM), a chapter-wide script review unifies drifted cross-page role labels (`TOWEL_GIRL` + `BLONDE_WOMAN` -> canonical cast), locks character genders onto all lines, preserves MIKA's isolated narrator channel, and updates the cohesive story summary before Qwen 1.7B VoiceDesign casting.
* **🎛️ Pre-Cook Review & Character Count Baseline (`MangaDubStudioModuleWindow` / `MangaDubStudioManager`)**:
  * **Character Count Baseline (`AUTO` Default)**: Set `CAST QTY` to `AUTO` or enter an explicit count (`1..24` speaking characters, excluding MIKA) so storyboarding and consolidation share a cast baseline.
  * **Pre-Cook Story & Cast Editor**: Imports default to reviewing the storyboard summary, character count cap, per-character `F`/`M`/`N` genders, auditions, and voices right before hitting **`COOK DUBBED EPISODE (.MP4)`** (with `AUTO-COOK` toggle preserved).
* **🔊 Start-of-Clip Audio Glitch & Hallucination Fix (`MangaTextBender` / `PurrDspProcessor` / `Qwen3TtsEngine` / `purr_qwen3_jni.cpp`)**:
  * **Leading Punctuation Fix**: `sanitizeMangaDialogue` strips leading dashes, ellipses, commas, and periods before and after internal replacement (`"--WAIT!"` -> `"Wait!"`, `"...Huh?!"` -> `"Huh?!"`) so neural TTS models never receive `, ` or `.` at `t=0`.
  * **Clean Clone Seeds & ICL Spacing**: 1.7B VoiceDesign seed WAVs are DC-cleaned, silence-trimmed, edge-faded, and padded with `120ms` of digital tail silence so Qwen3 0.6B Base ICL continuation starts from clean silence; ICL target text receives an explicit leading BPE space token; Qwen sampling is moderated (`temperature = 0.72`, `top_p = 0.90`); and every dubbed clip passes a `18ms` zero-anchored raised-cosine onset conditioner.
* **💬 Strict Whole-Bubble Single-Chunk Synthesis (`PurrChunk.Speech.singleChunkOnly` / `OnnxRuntimeEngine` / `LiteRtKokoroEngine`)**:
  * Every speech bubble (and Manga character audition) synthesizes as **one unbroken chunk** regardless of bubble length — Phonon's 48-token internal splitter is bypassed, Kokoro G2P & Qwen token ceilings scale for long monologues, and vision prompts enforce one `lines` entry per physical bubble.
* **🌐 Optional OpenAI Vision API Hub (`TOOL-12`, Disabled by Default)**:
  * New built-in OS module **`OPENAI_VISION_API_HUB`** (`TOOL-12`) starts **ejected/disabled by default** in Cartridge Bay → `TOOLS`.
  * Configure, test (`Bearer` auth + dynamic model ID), save, edit, and delete named Vision LLM endpoints using pre-configured services (**NanoGPT**, **OpenRouter**, **Clinepass**, **OpenAI Official**, **Together AI**, **Groq Cloud**) or **Custom OpenAI Endpoint** at the bottom of the dropdown.
  * Saved Vision engines appear directly inside **Manga Dub Studio's `VISION_LLM_ENGINE` dropdown** alongside all 6 local LiteRT VLMs whenever `TOOL-12` is active.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V2.1.0_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `38`).

---

# 🌌 PURR-TTS v2.0.0 // Universal Cast Coverage — Every Bubble Gets A QWEN Voice

### ✨ What's New since v1.9.10

The Manga Dub Studio milestone release: no spoken line can EVER fall back to the default system voice, and the vision model is nudged to give every cast member a role. 🎬📖🎙️

* **🎭 Role Labels Instead Of UNKNOWN (Every Vision Prompt)**:
  * The vision LLM is now explicitly instructed to **never output "UNKNOWN"** — when a speaker's name can't be confirmed, it assigns a **descriptive ALL-CAPS role label from their appearance** (`BUNNY_BUTLER`, `TOWEL_GIRL`, `SUIT_MAN`, `BLOND_RIVAL`) and reuses the exact same label for that character across pages. Lazy placeholders (THE_WOMAN-style) stay banned; the speaker-schema fields now accept `CANONICAL_CHARACTER_NAME, descriptive ROLE_LABEL, or NARRATOR`.
  * Role labels flow through the full pipeline like real cast members: cast seeding → per-panel discovery → casting-pass VoiceDesign prompts → voice-clone lock → subtitles show the role label.
* **🧬 Universal Cast Coverage — Deterministic Gendered QWEN Fallback (`MangaSpeechLine.genderHint` / `resolveSynthesisProfileForCharacter`)**:
  * Belt-and-suspenders for any speakerless line that still slips through: each line now persists the VLM's **gender hint**, and speakerless lines synthesize through **Qwen3 1.7B VoiceDesign** with a deterministic expressive role voice — distinct Male / Female / Androgynous prompts (youthful anime energy, close-mic studio). **The user's default system-TTS voice is unreachable for dub lines.**
* **🎚️ Blank-Prompt Cast Members Covered Too**:
  * A cast member with an empty VoiceDesign prompt (e.g. a manual roster add) no longer falls through to the smart matcher — it resolves to the deterministic gendered role voice on Qwen3 1.7B VoiceDesign. QWEN-first, matcher-last.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V2.0.0_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `37`).

---

# 🌌 PURR-TTS v1.9.10 // Clone Lock Restoration & Narrator/Placeholder Law Split

### ✨ What's New since v1.9.9

Hotfix for a v1.9.9 regression: placeholder-named cast members (like THE_WOMAN) are voiced again, and the narrator law is properly scoped to narration only. 🎬📖🎙️

* **🧬 Voice-Clone Lock Restored For Placeholder-Named Cast (`MangaTextBender` / `MangaDubStudioManager`)**:
  * **Field scar**: v1.9.9's narrator law wrongly included placeholder names — so THE_WOMAN (a real unnamed cast member who merely gets no subtitle *label*) was excluded from the voice-clone lock. Result: nobody got cloned and every text bubble fell back to the user's default system-TTS voice.
  **Law split**: `isNarratorName` (NARRATOR/NARRATION only) is the ROSTER rule — narrator labels never become cast members, never receive clone seeds, never receive auto-resolved lines. `isPlaceholderSpeakerName` (THE_WOMAN family, UNKNOWN, MIKA, ...) is the subtitle-DISPLAY rule only. Placeholder-named characters are seeded, voice-cloned, and voiced like anyone else — their subtitles just stay text-only.
* **🎙️ Narrator Voice Is Strictly On-Demand**:
  * Confirmed: nothing narrator-related is created or mounted unless a chapter actually contains narration lines — MIKA's voice resolves per narration line (no seeds, no roster entries, no VRAM mounts otherwise), and new scans can no longer produce narrator cast entries from the storyboard pass, per-panel discovery, or auto-resolve.
* **🧾 Per-Panel Discovery Also Honors The Narrator Ban**:
  * The panel-scan cast discovery previously skipped only "UNKNOWN" — it now skips narrator labels too, closing the last path that could materialize a narrator cast entry.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.9.10_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `36`).

---

# 🌌 PURR-TTS v1.9.9 // Narrator Identity Law & True Voice Display

### ✨ What's New since v1.9.8

Field-feedback patch for Manga Dub Studio: MIKA's narrator identity is now protected by law across the whole pipeline, placeholder name variants are banned everywhere, and cast cards show the character's REAL dub voice. 🎬📖🎙️

* **🎙️ Narrator Identity Law (`MangaTextBender.isPlaceholderOrNarratorName` / `MangaDubStudioManager`)**:
  * Narration belongs to **MIKA — always a female catgirl with the reserved voice prompt, never a bunny butler**. Field scar: the storyboard pass seeded an **androgynous "NARRATOR" cast member** with invented traits when the VLM listed narration as a character.
  * The storyboard pass can no longer seed NARRATOR/UNKNOWN/placeholder names as cast members; auto-resolve maps unknown speakers to a REAL cast member instead of synthesizing a NARRATOR entry (UNKNOWN stays UNKNOWN if no real cast exists); the voice-clone lock skips narrator/placeholder entries; and narration synthesis resolves MIKA's voice **in isolation** — a legacy NARRATOR roster entry can never influence it.
* **🔇 Placeholder Name Variants Banned Everywhere**:
  * The VLM came back with **"THE_WOMAN"** (a variant our ban list missed) — the generic/placeholder family now covers THE_WOMAN / THE_MAN / THE_GIRL / THE_BOY / THE_GUY / THE_LADY / NARRATION in both the subtitle-label law and every vision prompt's NEVER-invent-names rule. These speakers get text-only subtitles.
* **🎛️ Cast Cards Show The REAL Dub Voice (`MangaDubStudioModuleWindow`)**:
  * The `ASSIGNED VOICE (OR CLONE)` card used to fall back to the **user's global system-TTS selection** — silently labeling an active Qwen voice clone as e.g. "Phonon // Snow Queen". It now shows the character's **effective dub voice** (the Qwen voice clone lock when active, e.g. `Clone (Qwen 0.6B Base) // Manga Cast // …`), the header reads **`AUTO (Qwen VoiceClone Lock)`**, and users can still swap voices per character via CHANGE.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.9.9_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `35`).

---

# 🌌 PURR-TTS v1.9.8 // E2B Parrot Guard, MIKA Narrator & No-Name Subtitles

### ✨ What's New since v1.9.7

Field-feedback patch for Manga Dub Studio: KV-cache scanning becomes opt-in after it broke Gemma E2B, placeholder-parrot hallucinations can no longer be dubbed, MIKA herself narrates, and unknown speakers subtitle cleanly without fake names. 🎬📖🎙️

* **⚡ KV-Cache Panel Scanning Is Now OPT-IN (`MangaDubStudioManager` / `LiteRtGemmaVisionEngine`)**:
  * Default **OFF** — the field confirmed the compact KV turn prompts made small VLMs (**Gemma E2B**) fail the panel OCR task entirely and parrot the schema example (users heard *"Dialogue text"* in a male voice). Default OFF restores the proven full single-panel prompt for every tier; **E4B users can re-enable it** under `CUSTOMIZE › EXPERIMENTAL: KV-CACHE PANEL SCANNING` with an honest warning: may speed up multi-panel pages, may cause more hallucinations.
* **🦜 Placeholder-Parrot Guard (`MangaTextBender` / `MangaVisionResponseParser`)**:
  * Literal schema-example strings ("Dialogue text", "Exact transcribed dialogue inside bubble 1", ...) are dropped at parse time — a vision model that echoes its own prompt instead of transcribing can no longer voice garbage; the panel falls through to Pre-Production review instead.
* **🎙️ MIKA Is The Manga Dub Narrator (`MangaTextBender.MIKA_NARRATOR_VOICE_PROMPT` / `MangaDubStudioManager`)**:
  * NARRATOR / narration-box lines now resolve to **M.I.K.A.'s hardcoded voice** — a condensed Qwen3 1.7B VoiceDesign prompt (warm velvety bright mid-20s catgirl companion, agile upper-mid pitch, light-novel heroine inflection, playful teasing delivery, close-mic studio) — with no roster entry and no casting-pass override. Subtitles render **`MIKA (Narrator):`** for her lines.
* **🔇 No-Name Subtitle Law (`MangaTextBender.subtitleLabelFor` / `MangaMotionVideoMuxer`)**:
  * UNKNOWN speakers and invented placeholder names (**"THE_MALE"**, "THE_FEMALE", or a persona-contaminated "MIKA") get **no subtitle name prefix at all** — the spoken text is subtitled alone, with the speaker row collapsed in the HUD. The subtitle pills stop lying about who is talking.
* **🧠 Prompt De-Contamination & Page Isolation (`LiteRtGemmaVisionEngine`)**:
  * Every vision prompt now explicitly forbids inventing placeholder names (MIKA, THE_MALE, THE_FEMALE, GIRL, BOY...) — unnamed speakers must stay "UNKNOWN" — and restricts transcription to text visible inside the current panel/page crop, fixing cross-page speaker bleed.
* **✂️ Dynamic Panel Slicing Ceiling & User Override (`MangaBfsPanelSlicer` / `MangaDubStudioManager`)**:
  * The border-verified XY-cut slicer is **evidence-gated** — it only cuts on gutters with ≥90% coverage across both halves plus border/peak verification, and stops when no verified gutter remains. The old hard cap never prevented over-cutting; it **merged away verified panels** (`capToMaxPanels` fused the smallest adjacent union pairs) — an 8-panel 2×4 grid could never fully materialize because chained cuts need recursion depth R+C−2, and depth 3 only reaches 2×3!
  * **`PANELS:` selector in the CUSTOMIZE drawer**: **`AUTO (8)`** (default — trusts verified gutters, no merge-away, depth tiers 4/5/6 auto-derived for 8/12/16-panel layouts) or explicit **4 / 6 / 8 / 12** caps for art styles that fool the gutter detector (snow/sky bands) or to trade scan time for fewer, larger panels. Higher depth never *forces* cuts — every split still passes full gutter verification.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.9.8_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `34`).

---

# 🌌 PURR-TTS v1.9.7 // Bubble Salvage, Expressive Clone Seeds & KV Budget Fix

### ✨ What's New since v1.9.6

Focus patch for Manga Dub Studio: ends the v1.9.6 bubble-skipping regression, restores expressive anti-drift cloned voices, and hardens the KV-cache vision path. 🎬📖🎙️

* **🫧 Truncated-JSON Bubble Salvage (`MangaVisionResponseParser` / `LiteRtGemmaVisionEngine`)**:
  * KV-cache panel turns now run `maxOutputToken = 1024` (was 768) with a slimmer `thinkingTokenBudget = 256` (was 384), so busy multi-bubble panels no longer truncate mid-JSON.
  * New deterministic `repairTruncatedJson` bracket/string balancer plus a truncation-tolerant JSON candidate builder (opener-without-closer payloads no longer discarded): shortened tail lines survive instead of whole panels silently parsing to zero bubbles.
* **🛡️ No-Wipe Law & Vision Failure Isolation (`MangaDubStudioManager`)**:
  * A vision spec returning zero lines NEVER replaces a panel's already-transcribed lines anymore — an empty response means "no data", not "this panel is silent", with a `⚠️ keeping N existing line(s)` log for transparency.
* **🗣️ Trusted-Speaker & Mislabel Rescue (`MangaTextBender` / `MangaDubModels`)**:
  * The expanded SFX lexicon no longer swallows 1-2 word REAL dialogue from known cast members ("Sob...", "Hiss!", "Ring!") — roster speakers bypass the ≤2-word token rule while elongated onomatopoeia ("Shaaa"), credits, and SFX prefixes still drop.
  * A KNOWN speaker mislabeled into an SFX `container_type` is rescued when the text passes the untrusted noise check; UNKNOWN speakers keep the exact v1.9.6 filtering behavior.
  * The synthesis-time re-check in `executeProduceDubbedChapterMp4` now mirrors the parse-time semantics (same trusted-speaker rescue) instead of double-filtering.
* **🎙️ Expressive Clone Seeds (`MangaDubStudioManager` / `QwenVoiceDesignBuilder`)**:
  * The anti-drift voice-clone lock now anchors each character on their OWN transcribed lines (≤3 lines / ≤180 chars, verbatim for ICL alignment) via the new `composeVoiceSeedTranscript` — the Qwen3 0.6B Base Cloner inherits the seed's prosody, so battle shouts no longer come out sedated. Fallback seed carries 3 emotional beats.
  * Seed clips are synthesized DRY (`enableDsp = false` + neutral DSP chain) — profile EQ/reverb can no longer bake into the clone reference — and the live cooking console now previews each seed transcript.
* **🎚️ No Pitch Re-Shift on Clone-Locked Lines (`resolveSynthesisProfileForCharacter`)**:
  * The seed already embodies the designed register from its VoiceDesign prompt; multiplying `pitch_scale` in again double-applied the design and added cubic-interpolation artifacts on top of the cloned timbre. Speed (WSOLA) is unchanged.
* **🧯 Cartridge Guard for Clone Voices (`resolveSynthesisProfileForCharacter`)**:
  * Clone voice descriptors persist even when their cartridge is uninstalled (and the router never hijacks clones with system speech), which produced silent subtitle ghosts — unavailable clones now fall through to direct Qwen3 1.7B VoiceDesign / smart matcher instead of empty audio.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.9.7_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `33`).

---

# 🌌 PURR-TTS v1.9.6 // Manga Z-Order, Voice-Clone Lock, Phonon 31M, Icefall Mount Fix & LiteRT KV Cache

### ✨ What's New since v1.9.5

Major upgrades to Manga Dubbing reading accuracy, anti-drift character voice cloning, Gradium Phonon 31M (`ROM-17`), Icefall mount reliability, and on-device LiteRT-LM KV caching! 🧠📖🔊

* **📖 Row-First Manga Z-Order, Edge Bubble Padding & Strict Non-Bubble Exclusion (`MangaDubModels` / `LiteRtGemmaVisionEngine`)**:
  * Fixed recursive XY-cut and guillotine partitioning so staggered 2×2 layouts read strictly row-first (`Top-Right -> Top-Left` before `Bottom-Right -> Bottom-Left`) without column-dropping while preserving true full-height column layouts.
  * Expanded panel crop padding to **3.5%** (`1088px` max) so protruding edge bubbles aren't clipped, tightened intra-panel band sorting (`0.20` threshold), replaced hardcoded `"is_speech_bubble": true` schemas with `"container_type"`, and expanded deterministic exclusion of floating SFX, scanlation credits, page numbers, and signatures when `includeNonBubbleText = false`.
* **🎯 Bubble-Tail Speaker Attribution & Anti-Drift Voice-Clone Lock (`PurrProfileRepository` / `MangaDubStudioManager`)**:
  * Prompts now trace pointed bubble tails, inline chibi icons, and `--` continuations into `"tail_target"` and flag genuinely ambiguous speakers for Pre-Production review (`confidence < 0.68` or unclear tail).
  * **Default ON (`lockVoicesViaCloning = true`)**: Before chapter synthesis, PURR compiles structured `QwenVoiceDesignBuilder` prompts, generates one canonical studio seed clip per character via **Qwen3 1.7B VoiceDesign**, registers background cloned voices (**Qwen3 0.6B Base Cloner** preferred -> **Pocket** -> **Chatterbox** -> **ZipVoice**), evicts 1.7B VRAM once, and synthesizes every chapter line through voice cloning to eliminate emotional pitch/timbre drift.
* **🔊 Gradium Phonon 31M TTS (`ROM-17`, `SUB-17A`, 16 Voices & 3rd Bay Row)**:
  * Added **Gradium Phonon 31M Q4** (`ROM-17`, 55 MB, Apache-2.0) + optional **FP32 Studio Chip** (`SUB-17A`) with a pure-Kotlin Unigram + UTF-8 byte-fallback tokenizer (`PurrPhononTokenizer`), XNNPACK block-8 Flow-LM + Mimi 24 kHz decoding, and 16 US/UK/Character voices—adding Row 3 to the `TTS_BUS` Cartridge Bay.
* **🛠️ Icefall Mount Fix (`ROM-09`, `SUB-09A`, `ROM-13`, `ROM-16`)**:
  * Fixed `sherpa-onnx` C++ `InitEspeak` `std::once_flag` stale-directory failures by mirroring validated `espeak-ng-data` to persistent `shared_espeak/espeak-ng-data`, added atomic archive extraction + on-mount self-healing from cached `.tar.bz2`, enabled `rule.far` + `rule.fst` loading for `ROM-16` AISHELL-3, and auto-synced active voices on cartridge install.
* **⚡ LiteRT-LM KV Cache Reuse (`LiteRtGemmaVisionEngine`)**:
  * Enabled `ExperimentalFlags.filterChannelContentFromKvCache = true`, persistent `noBackupFilesDir/litert_kv_program_cache`, multi-image KV-cache mounts (`maxNumImages = 4` with `1` fallback), page-scoped `Conversation(prefillPrefaceOnInit = true)` reuse with token/image budget rotation, and `Session.runPrefill` + `Session.clone()` batch casting for large rosters.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.9.6_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `32`).

---

# 🌌 PURR-TTS v1.9.5 // XY-Cut Panel Slicer (Max 5), Context Framing & Strict RTL Bubble Order

### ✨ What's New since v1.9.4

Fixes over-segmentation into tiny speech-bubble crops, backwards Left-to-Right panel/bubble order on Japanese manga pages, and overly tight camera zooming! 🧠📖🎬

* **✂️ Border-Verified Recursive XY-Cut Panel Slicer (`MangaBfsPanelSlicer`, Max 5 Panels/Page)**:
  * Replaced pixel-island BFS + low-threshold internal splitting with a **Dual-Half Border-Verified Recursive XY-Cut Gutter Tree** capped at **`MAX_PANELS_PER_PAGE = 5`**.
  * Open-border panels and bright internal artwork around speech bubbles are no longer shattered into 15–20 tiny bubble boxes; every page slices cleanly into 4–5 true comic panels.
* **📖 True Right-to-Left Manga Ordering (`partitionByGuillotine` + Intra-Panel Coordinate Sort)**:
  * Upgraded `orderPanelsForReadingDirection` with **Recursive Guillotine XY-Partitioning** so staggered columns (e.g. a full-height right panel alongside 3 stacked left panels) strictly follow **Right -> Left** before advancing downward.
  * Added normalized `"x_pos"` / `"y_pos"` bubble coordinates in VLM prompts and transitive row-band sorting inside `MangaVisionResponseParser` so speech bubbles inside every panel also sort strictly **RTL (rightmost first)**, **LTR**, or **Webtoon Vertical**.
* **🎥 Wider Surrounding-Page Context Framing (`MangaDeterministicEffectsEngine.expandViewportForPageContext`)**:
  * Expanded playback viewports with generous outer padding (`minWidth = 0.68`, `minHeight = 0.56` in Portrait **9:16**; `0.62 x 0.50` in Landscape **16:9**) and softened `READING_AXIS_PAN` zoom so viewers see full panels and surrounding page art instead of tight speech-bubble closeups.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.9.5_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `31`).

---

# 🌌 PURR-TTS v1.9.4 // Storyboard Context Pass, Toned-Down Motion & Speech-Bubble-Only Filter

### ✨ What's New since v1.9.3

Eliminates dizzying over-zooming/panning (especially in **Portrait 9:16**), skips noisy SFX/scanlation credits by default while preserving an experimental toggle, and adds a whole-chapter **Storyboard Context Pass** so characters and plot stay consistent across every page! 🧠📖🎬

* **🎬 Toned-Down Camera Zoom & Vertical-Aware Panning (`MangaDeterministicEffectsEngine` / `MangaMotionVideoMuxer`)**:
  * Reduced subtle push-in / pull-back zoom margins to ~1–2% and gentle panning (Portrait **9:16** uses **0.55×** motion scale vs **0.85×** in Landscape **16:9**), raising the portrait wide-panel pan threshold (`>= 2.10` aspect ratio) and softening midpoint transition arcs (`0.018` Portrait / `0.032` Landscape) with snappier `750ms` silent panel holds.
  * Increased recursive composite gutter splitting (`MangaBfsPanelSlicer`) up to 4 levels with bright (`luminance >= 235`) white-margin awareness so dense multi-subpanel pages break cleanly into calm individual framing.
* **💬 Speech-Bubble-Only Default & Experimental SFX Toggle (`MangaDubModels` / `LiteRtGemmaVisionEngine` / UI)**:
  * Skips sound effects (`Shaaa`, `GULP`, `BWO DO`), floating background laughs, scanlation credit bars (`Scanlation by:`), and handwritten signatures by default during cook sessions (`includeNonBubbleText = false`) via both VLM schema gating (`is_speech_bubble`) and deterministic pattern filtering (`isNonBubbleOrCreditNoise`).
  * Power users can still opt back in via the **`EXPERIMENTAL: PROCESS NON-BUBBLE TEXT & SFX`** toggle in the Customize drawer.
* **🗺️ Fast Chapter Storyboard Context Pass (`runChapterStoryboardPass`)**:
  * Renders up to 6 chapter pages onto a single labeled `1024×1024` contact sheet right before per-panel OCR so the Vision LLM grasps the full chapter arc, canonical character names, outfits, and per-page synopses upfront — ending mid-chapter speaker identity drift across scene cuts.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.9.4_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `30`).

---

# 🌌 PURR-TTS v1.9.3 // Sticky Vision Model Picker, 6 VLMs, Per-Panel Crop OCR & Reading Direction UI

### ✨ What's New since v1.9.2

Makes your selected Vision LLM and Reading Direction stick reliably, upgrades OCR accuracy & panel dubbing alignment via **Zoomed Per-Panel Crop Scanning**, expands the Vision catalog to **6 official LiteRT-LM models**, and refines panel camera transitions! 🧠📖🎬

* **🎛️ Sticky Vision Model Selection (Removed `[RECOMMENDED]` & `AUTO`)**:
  * Removed the `AUTO` selector and `[RECOMMENDED]` badge so **Gemma 4 E2B**, **Gemma 4 E4B**, and 4 new Vision LLMs are explicit, persistent choices saved in app preferences across chapters, imports, and screen switches.
* **🤖 4 New Official LiteRT-LM Vision LLMs Added (6 Total)**:
  * Added **`SUB-11Q` Qwen 3.5 VL 2B** (24-layer high-res ViT OCR specialist), **`SUB-11L` LiquidAI LFM 2.5 VL 3B** (SigLIP2 + fast hybrid decoder), **`SUB-11F` Qwen 3.5 VL 0.8B** (lightweight fast OCR), and **`SUB-11I` InternVL3 1B** (compact 705 MB InternViT) alongside Gemma 4 E2B & E4B.
* **🔍 Zoomed Per-Panel Crop OCR & Topological Slicing (`LiteRtGemmaVisionEngine` / `MangaBfsPanelSlicer`)**:
  * Instead of shrinking an entire page to 1024px where bubbles become tiny, each BFS-detected panel is cropped individually (`<=960px` zoomed) and transcribed in its own focused pass, locking every speech bubble deterministically to its exact panel index.
  * Added internal composite gutter splitting (`splitCompositePanelBoxes`) and 2D topological column/row sorting so staggered panels stay in true reading order.
* **📖 Front-Surface Reading Direction Control & Explicit VLM Instructions**:
  * Surfaced **READING DIRECTION** right on the front panel (**`MANGA (R -> L)`** default, **`COMIC (L -> R)`**, **`WEBTOON (TOP -> DOWN)`**) with an explicit visual guidance caption and matching geometric ordering instructions injected directly into Vision prompts.
* **🎥 Smoother Panel Transitions (`MangaMotionVideoMuxer`)**:
  * Added a 10% midpoint zoom-bridge arc (`lerpRectWithZoomArc`) across 380ms panel pans and tightened silent panel holds (`950ms`) for snappier pacing.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.9.3_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `29`).

---

# 🌌 PURR-TTS v1.9.2 // Synchronized Panel Pacing, Crisp Quality & Deterministic FX Engine

### ✨ What's New since v1.9.1

Fixes the `.MP4` panel pacing & compression quality issues in Manga Dub Studio, makes speech bubbles crystal clear with zero subtitle overlap, adds a zero-hallucination **Deterministic Panel Camera Engine**, and puts **Aspect Ratio**, **Subtitles**, and **Output Quality** right on the front surface! 🎬📖🔥

* **⏱️ Fixed Panel Desync / End-Frame Freeze (`MangaMotionVideoMuxer`)**:
  * Replaced unthrottled wall-clock `Surface.unlockCanvasAndPost()` timestamps with an OpenGL ES 2.0 `EglBitmapSurfaceRenderer` stamping exact synthetic 24 FPS `EGLExt.eglPresentationTimeANDROID` timestamps plus deterministic muxer `presentationTimeUs` enforcement.
  * Every panel now stays on screen cleanly for the full duration of its spoken voiceover + emotional pauses (zero fast-forwarding through panels or sitting frozen on the final panel).
* **💎 High-Res Bubble Readability & Output Quality (`480p` / `720p` [Default] / `1080p`)**:
  * Unlocked full native 24 FPS hardware bitrate headroom (**3.5 Mbps** `480p` / **8 Mbps** `720p` / **14 Mbps** `1080p`), raised page decode resolution up to `3200px` (`720p`) and `4096px` (`1080p`), trimmed edge crops to `1.5%`, and reserved a dedicated bottom band when subtitles are enabled so subtitle pills never cover panel speech bubbles.
* **🎥 Deterministic Panel Camera & Motion FX Engine (`MangaDeterministicEffectsEngine`)**:
  * Zero-LLM, zero-hallucination engine that chooses repeatable panel choreography from panel geometry (`area`, `aspect`), output aspect ratio, reading direction (`RTL_MANGA` / `LTR_COMIC` / `WEBTOON_VERTICAL`), and dialogue/mood triggers (`READABILITY_HOLD`, `READING_AXIS_PAN` with entry/exit hold plateaus, `DRAMATIC_PUSH_IN`, `REVEAL_PULL_BACK`, `IMPACT_SHAKE_ZOOM` with anime speed lines, and `DIAGONAL_DRIFT`).
* **🎛️ Front-Surface Output Controls (`MangaDubStudioModuleWindow`)**:
  * **Aspect Ratio**: **Portrait `9:16`** (Default) or **Landscape `16:9`**.
  * **Subtitles**: **On** (Default) or **Off**.
  * **Output Quality**: **`480P`**, **`720P`** (Default), or **`1080P`**.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.9.2_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `28`).

---

# 🌌 PURR-TTS v1.9.1 // Direct Gemma 4 Vision Binding, 2-Phase VoiceDesign & Auto-Cook UI

### ✨ What's New since v1.9.0

Fixes the silent Gemma 4 bypass in Manga Dub Studio and brings **1-Tap Auto-Cook** (`Import Manga -> Series Title -> Watch It Cook`) with a live multi-phase cooking console! 🧠🎭🎬

* **🧠 Fixed Gemma 4 E2B / E4B Vision Not Being Used When Installed (`LiteRtGemmaVisionEngine`)**:
  * Replaced fragile Java reflection calls with direct compile-time bindings to Google AI Edge `com.google.ai.edge.litertlm` (`EngineConfig` with explicit `visionBackend` + `maxNumImages = 1`, `ConversationConfig` with `ThinkingConfig(enableThinking = true)`, `Contents.of(Content.ImageFile/ImageBytes, Content.Text)` + `Message.contents`/`channels["thought"]`, and automatic `Session.generateContent` fallback).
  * Fixed the misleading offline fallback message so when a local `.litertlm` file is installed, diagnostics surface transparently instead of claiming Gemma 4 isn't installed.
* **🎭 2-Phase Gemma 4 -> Qwen3 1.7B VoiceDesign Casting Director (`MangaDubStudioManager`)**:
  * **Phase 2A (Vision OCR + Thinking)**: Scans cyan-boxed `[P1..PN]` reading-order panels, traces bubble tails via `<thought>`, and populates confident speaker attributions automatically (lowering unnecessary manual flags to `< 55%` confidence or `UNKNOWN`).
  * **Phase 2B (VoiceDesign Casting Prompt Generation)**: While Gemma 4 is still loaded, automatically feeds the discovered cast roster + sample lines back through a dedicated casting pass to generate tailored **Qwen3 1.7B VoiceDesign** prompts, speaking cadence, and pitch scales for every character before evicting Vision VRAM for TTS.
* **🚀 1-Tap Auto-Cook Workflow & Live 5-Stage Cooking Console (`MangaDubStudioModuleWindow`)**:
  * **Surface-Simple UX**: Enter a **Series Title**, pick your **`.CBZ`**, and watch the 5-Stage Console (**`1 SLICE` -> `2 VISION` -> `3 CAST` -> `4 VOICE` -> `5 .MP4`**) with an auto-scrolling color-coded live log (Gemma `<thought>` traces, crafted Qwen3 VoiceDesign prompts, voiced lines, frame progress, elapsed time & ETA).
  * Pauses only when Gemma explicitly flags an uncertain speech bubble (offering both 1-tap speaker assignment and **`AUTO-RESOLVE GUESSES & FINISH .MP4`**), while tucking Cast Customization, Vegeta Clone Studio round-trip, Storyboards, Aspect Ratio, and LAN Vision overrides into an optional collapsible **`CUSTOMIZE`** drawer.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.9.1_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `27`).

---

# 🌌 PURR-TTS v1.9.0 // Hardened Manga Dub Studio, Keep-Awake & Gemma 4 E4B

### ✨ What's New since v1.8.9

Major reliability, UX telemetry, and AI vision upgrade for **`TOOL-11` Manga Dub Studio** & long-running audio/video jobs! 🎬📖🔥

* **📦 Hardened 4-Strategy `.CBZ` Extractor (`MangaCbzExtractorUtils`)**:
  * Replaces Android's `ZipInputStream`-only reader with a disk-backed 4-strategy extractor (**Apache Commons Compress `ZipFile` -> streaming `ZipArchiveInputStream` with `STORED` + Data Descriptor support -> JDK `ZipFile` -> `TarArchiveInputStream`**).
  * Handles `Shift_JIS` / `CP437` / `ISO-8859-1` comic entry names, extensionless image files via magic-byte header detection (`JPEG/PNG/WEBP/BMP/GIF`), and surfaces explicit error guidance if a `.cbr` (RAR), `.cb7` (7-Zip), or `.pdf` file is opened as `.cbz`.
* **🎬 Fixed `.MP4` Export Freeze on `ENCODING AAC VOICEOVER TRACK...` (`MangaMotionVideoMuxer`)**:
  * Fixed the `MediaCodec` EOS input-buffer starvation deadlock in `encodeAacTrack` (now actively drains AAC output buffers while waiting for free EOS input slots and enforces bounded EOS timeouts across both video & audio codecs), plus live frame-by-frame and AAC progress reporting.
* **💡 Global Screen Wake-Lock (`FLAG_KEEP_SCREEN_ON` + `view.keepScreenOn`)**:
  * Keeps the screen awake automatically across heavy Manga Dub Studio renders, Audiobook builds/combines, Script/Benchmark/SRT batches, audio playback/cloning, and large model downloads/extracts.
* **⏱️ Live 4-Stage Pipeline Telemetry, Elapsed Timer, Dynamic ETA & Rolling Logs**:
  * Displays active pipeline stage (**`1 SLICE` -> `2 VISION` -> `3 VOICE` -> `4 MP4 MUX`**), live progress bar & item counts, per-second **Elapsed Time** & **ETA**, `"SCREEN AWAKE LOCK ACTIVE"` status, and timestamped rolling logs.
* **🗑️ Safe Project & Chapter Management**:
  * Added **Delete Project**, **Delete Chapter**, and **Clear All Projects** controls with confirmation dialogs so accidental taps never wipe work.
* **🧠 Optional Gemma 4 E4B LiteRT Vision Model (`SUB-11X`, 3.1 GB)**:
  * Added **`SUB-11X` Gemma 4 E4B LiteRT** alongside **`SUB-11V` Gemma 4 E2B LiteRT** (marked **`[RECOMMENDED]`**) inside Manga Dub Studio (`AUTO / E2B / E4B` selector + per-model install cards).

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.9.0_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `26`).

---

# 🌌 PURR-TTS v1.8.9 // Manga Dub Studio & Gemma 4 E2B LiteRT Vision

### ✨ What's New since v1.8.8

Turn full `.CBZ` manga chapters into dubbed motion-comic `.MP4` episodes right on Android with **`TOOL-11` Manga Dub Studio**, **Gemma 4 E2B LiteRT Vision + Thinking** (`SUB-11V`), a guided **Pre-Production Desk**, and 1-tap **Clone Studio Round-Trip** casting! 🎬📖🎙️

* **📖 `TOOL-11` MANGA DUB & MOTION-COMIC STUDIO (`tool_manga_dub_studio`)**:
  * **Auto-Pilot `.CBZ` Importer & GachaSwipe BFS Panel Slicer**: Unpacks `.cbz` archives in natural page order and slices every manga page into exact RTL Manga, LTR Comic, or Webtoon reading-order panels using GachaSwipe's edge-connected BFS gutter flood-fill algorithm (`MangaBfsPanelSlicer`), plus an instant 1-tap **Load Demo Chapter** starter project.
  * **🧠 `SUB-11V` Gemma 4 E2B LiteRT Vision + Thinking Cartridge (`gemma-4-E2B-it-gpu.litertlm`)**: Annotated `[P1..PN]` Set-of-Mark page scanning on Google AI Edge `litertlm-android` (plus optional LAN OpenAI Vision endpoint for power users), extracting OCR dialogue, speaker attribution with chain-of-thought reasoning traces, character gender/appearance notes, and tailored **Qwen VoiceDesign** prompts — then strictly evicting Vision VRAM before TTS synthesis begins.
  * **🎭 Pre-Production Desk (`Decisions` | `Cast Roster` | `Storyboard`)**:
    * Surfaces only low-confidence or tail-less speech bubbles in a fast **`⚠️ DECISIONS`** inbox with 1-tap character speaker assignment pills.
    * **Persistent Series Character Roster**: Crops character portraits and freezes voice assignments across chapters — tap **`CLONE VOICE`** on any character card (e.g., Vegeta) to jump straight into PURR's **Clone Studio**, forge a custom cloned voice, and automatically return with that clone bound directly to the character.
  * **🎬 Hardware `MediaCodec` `.MP4` Motion-Comic Exporter**: Renders 24fps H.264/AAC `.mp4` episodes with smooth cubic-bezier pan/zoom transitions, Ken Burns camera drift, Holodeck dimmed page backdrops, GachaSwipe emotional pause pacing + `AtmosphereEngine` particle effects (`Embers`, `Rain`, `Sakura`, `Sparkle`), MIKAReader all-caps OCR sanitization, and burned-in speaker subtitle HUD saved to `Downloads/PURR-TTS/MangaDubs/`.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.8.9_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `25`).

---

# 🌌 PURR-TTS v1.8.8 // Bulletproof Mount Repairs & All-In-One Studio Suite

### ✨ What's New since v1.8.7

Eliminated `"failed to mount"` failures across all 16 TTS hubs and cloning packs, added startup self-healing for incomplete bundle extracts, and shipped 3 major All-In-One TTS Studio modules (`TOOL-08..TOOL-10`)! 🔧🎙️🎬

* **🔧 BULLETPROOF ENGINE MOUNTING & `"failed to mount"` FIXES**:
  * **Smart Hub / Sub-Cartridge / Cloned Fallback Resolver**: Fixed mount misses when a hub (`ROM-02`, `ROM-06`, `ROM-07`, `ROM-08`, `ROM-09`, `ROM-10`, `ROM-11`, `ROM-14`) or cloning bay (`CLN-01`, `CLN-02`) only has standalone sub-cartridges installed (e.g., Kokoro FP32 / v1.1 without base INT8, or Pocket FP32 / ZipVoice Full clones without base), eliminating stale empty-directory mount errors.
  * **Rule FST Ordering & 180MB FAR OOM Guard**: Fixed `ROM-16` (`AISHELL-3`), `SUB-07I` (`Matcha ZH+EN`), and `Kokoro` rule normalizers — enabled `phone -> date -> number` FST ordering cleanly for Matcha and omitted redundant 180MB `rule.far` loads when fast `.fst` rules exist so Android doesn't hit native memory mount failures.
  * **Single-Lexicon VITS / MeloTTS Contract & `espeak-ng-data` Validation**: Fixed comma-joined lexicon passing on VITS / MeloTTS (`std::ifstream` requires a single path), preferred fast `.int8.onnx` graphs (`ROM-12` VCTK), excluded `espeak-ng-data/` internals from asset scans, verified complete `phontab/phonindex/phondata/intonations` sets, and added sibling Matcha vocoder lookup + detailed missing-asset diagnostics.
  * **Startup Bundle Self-Healing**: `ModelCatalogManager` now audits every `INSTALLED` bundle on boot, automatically re-extracts intact `.tar.bz2` archives if weights or `espeak-ng-data` were left incomplete, downloads missing companion vocoders, and clears phantom `INSTALLED` badges cleanly.
* **🎛️ THREE NEW ALL-IN-ONE TTS STUDIO MODULES (`TOOL-08..TOOL-10`)**:
  * **🎙️ `TOOL-08` Multi-Voice Script & Podcast Studio**: Cast up to multiple named speakers (`HOST_A`, `HOST_B`, `NARRATOR`, `GUEST`, etc.) to any installed voices across any engines with per-speaker rate & pitch trim, run live table-reads with line highlighting, or export mastered multi-voice `.WAV` scenes.
  * **⚡ `TOOL-09` Voice A/B Benchmark & Phonetic Lab**: Head-to-head Voice A vs Voice B comparison on identical prompts with exact wall-clock latency (`ms`), audio duration (`s`), Real-Time Factor (`RTF`), hardware offload badge, instant cached A/B playback, and built-in phonetic stress-test prompts.
  * **🎬 `TOOL-10` SRT Subtitle & Batch Queue Generator**: Synthesizes multi-line voiceover queues cue-by-cue with exact 24kHz sample timestamps, exports synchronized `.SRT` & `.VTT` subtitle files alongside mastered `.WAV` audio straight to `Downloads/PURR-TTS/`, and includes one-tap clipboard copy + caption inspector.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.8.8_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `24`).

---

# 🌌 PURR-TTS v1.8.7 // The Full 16-Bay Fleet & Neon HUD Polish

### ✨ What's New since v1.8.6

Completed all 16 TTS Cartridge Bays (`ROM-01..ROM-16`), sleek single-row HUD dropdowns, clean Neon Theme swatch hitboxes, and smart keyboard avoidance across the terminal! 🎛️⌨️🚀

* **🎛️ COMPLETE 16-BAY TTS RACK (`ROM-15` & `ROM-16`)**: Filled the final 2 bays in the 2×8 TTS Motherboard Rack with **VITS LJSpeech Direct Lexicon** (`ROM-15`: 104MB English US studio voice backed by a direct 120k-word pronunciation lexicon) and **Icefall AISHELL-3 Multi-Speaker** (`ROM-16`: ultra-compact 30MB Mandarin VITS engine with 10 curated speakers and full `rule.far` OpenFst text normalization wired cleanly into `OfflineTtsConfig`).
* **🎨 NEON THEME ENGINE SWATCH HITBOXES & COMPACT HEX BAR**: Replaced oversized `OutlinedTextField` hex inputs with sleek `36.dp` Cyberdeck `BasicTextField` HUD bars, increased swatch heights (`>= 38.dp`) and row spacing so every preset button taps cleanly in the middle without adjacent text-field touch overlap.
* **🔽 SLEEK SINGLE-ROW FILTER & SORT HUD BAR**: Redesigned the Cartridge Bay `FLT` and `SRT` dropdown controls into a compact single-row beveled Cyberdeck HUD bar with live count badge and inline `[×]` reset.
* **⌨️ SMART KEYBOARD AVOIDANCE (`imePadding` + `bringIntoViewWithIme`)**: Fixed soft keyboards covering bottom text boxes — the viewport shrinks above the IME keyboard, the floating bottom HUD auto-hides while typing, and bottom inputs automatically scroll into view with clear padding above the keyboard.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.8.7_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `23`).

---

# 🌌 PURR-TTS v1.8.6 // The Neon Synthesis Fleet

### ✨ What's New since v1.8.5

Inflect v2 & Icefall VITS wired up cleanly, 5 new on-device neural TTS hubs (14 total), persisted Sort/Filter dropdowns, and the full-app Neon Theme Engine! 🌈⚡🎙️

* **🔧 INFLECT v2, ICEFALL VITS & MATCHA WIRING FIX**: Eliminated silent fallbacks to Android System TTS when running Inflect v2 (`ROM-08`), Icefall VITS (`ROM-09`), and Matcha Flow engines. Stopped Smart Hardware Offload (`NNAPI`) from engaging on dynamic-shape VITS/MeloTTS/Matcha graphs (with automatic CPU fail-soft recovery if a runtime offload fails), isolated Matcha Flow extract directories (`matcha_<id>`), extended voice-family inference (`inflect_`, `icefall_`, `kmicro_`, `coqui_`, `mms_`, `vctk_`, `mimic3_`), and blocked silent `CORE_OS` fallback whenever an installed neural cartridge is slotted.
* **🌐 THE DEFACTO ON-DEVICE TTS FLEET (`ROM-01..ROM-14` + EXPANSIONS)**: Added 5 brand-new open-source neural TTS hubs and 9 expansion sub-cartridges (all SHA-256 verified):
  * **`ROM-10` Coqui VITS Hub**: 10 curated VCTK multi-accent speakers + `SUB-10A` LJSpeech Studio & `SUB-10B` Neon AI LJSpeech.
  * **`ROM-11` Meta MMS Multilingual**: Pure character-frontend English ONNX + `SUB-11A` Spanish, `SUB-11B` French, and `SUB-11C` German packs.
  * **`ROM-12` VCTK 109 Studio**: Fast built-in CMU-lexicon 10-speaker VCTK pack with zero espeak overhead.
  * **`ROM-13` Matcha Flow EN + 22kHz Vocos**: English conditional flow-matching Matcha narrator paired with universal 22kHz Vocos vocoder.
  * **`ROM-14` Mycroft Mimic3 MultiLang**: Spanish (`es-ES`) base + `SUB-14A` Korean KSS (`ko-KR`).
  * **`ROM-07` Piper / MeloTTS Additions**: `SUB-07J` Piper Jenny Dioco (UK Velvet), `SUB-07K` Piper Alan Medium (UK Male), and `SUB-07L` MeloTTS Bilingual ZH+EN.
* **🌈 `TOOL-07` NEON THEME ENGINE (RETRO <-> NEON GLOW + CONTRAST GUARD)**: Keep the classic multi-accent **Retro Cyberdeck** cartridge skin or transform the entire app into a glowing **Neon Glow** UI! Pick your backdrop color (default Pure Black `#000000`, presets including Soft Light, or custom `#RRGGBB` hex), choose your primary glowing accent (e.g. Electric Cyan, Neon Pink, Toxic Green, Pulse Gold), and tune bloom intensity — while automatic WCAG 2.1 contrast enforcement guarantees crisp, readable text and borders on every surface.
* **🗂️ PERSISTED SORT & FILTER DROPDOWNS**: Converted Cartridge Bay Filter (`ALL` / `INSTALLED` / `UNINSTALLED` / `SLOTTED`) and Sort (`BAY` / `NAME` / `SIZE` / `NEWEST`) controls into clean side-by-side dropdown menus whose selections persist across screen switches and app restarts.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.8.6_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `22`).

---

# 🌌 PURR-TTS v1.8.5 // The Cloning Bay & Smart Offload

### ✨ What's New since v1.8.4

Clean collapsible racks, a dedicated Voice Cloning bay, smart hardware acceleration, and a wider neural voice lineup! 🎛️🧬🐾

* **🧬 DEDICATED `CLONING` CATEGORY (`CLN-01..CLN-05`)**: Voice cloning cartridges now live in their own dedicated bay alongside `TTS` and `TOOLS` — hosting **Pocket TTS** (`CLN-01` + `SUB-C1A` FP32 Studio), **ZipVoice** (`CLN-02` + `SUB-C2A` Full Studio), **Chatterbox-Turbo 350M** (`CLN-03`), **Qwen3 0.6B Base Cloner** (`CLN-04`), and the **Voice Clone Studio** OS module (`CLN-05`). Existing v1.8.4 installations migrate cleanly without losing downloaded weights or saved clones.
* **📂 COLLAPSIBLE SUB-MODULES WITH ANIMATED EXPANDERS**: Hub cartridges now hide their sub-modules inside clearly labeled expandable drawers (`[EXPAND]` / `[HIDE]`) with live chip counts (`N ON` / `N READY` / `N CHIPS`), collapsed content previews, bouncy rotating chevrons, and smooth `AnimatedVisibility` expand/shrink transitions.
* **🔧 QWEN3 VOICE CLONE STUDIO FIX**: Eliminated silent fallback to default Android system TTS when targeting Qwen3 Base or other cloning engines — missing/incomplete models surface actionable cartridge status messages, Qwen3 Base verifies its speaker & codec encoders cleanly, retries x-vector-only cloning automatically if ICL transcript alignment returns empty, and Clone Studio blocks silent placeholder registrations while showing `[READY]` / `[INSTALL IN BAY]` tags per engine.
* **⚡ SMART HARDWARE OFFLOAD `[EXPERIMENTAL]` + COMPACT SETTINGS**: Cleaned up the Settings sheet into a tighter scrollable terminal dialog with compact `[ON]`/`[OFF]` toggle pills instead of oversized switches, and added an experimental **Smart Hardware Offload** toggle powered by `PurrHardwareProbe` — automatically selecting Adreno OpenCL, Hexagon/NNAPI FP16, or XNNPACK per SoC/runtime with automatic CPU fallback if any graph rejects delegation.
* **🎙️ NEW TTS ENGINES, 8-PER-ROW RACK & BAY SORT/FILTER**: Added **Inflect v2 Neural** (`ROM-08`: 21MB Nano + `SUB-08A` 41MB Micro), **Icefall VITS Studio** (`ROM-09`: 70MB LJSpeech Medium + `SUB-09A` 30MB Lite), **KittenTTS Micro v0.8** (`SUB-06B`), plus LAN Heavy-Model Proxy presets for **OuteTTS GGUF**, **Orpheus TTS**, **VibeVoice-Realtime-0.5B**, **Spark-TTS-0.5B**, and **CosyVoice 2**. The Motherboard Pin Rack now wraps cleanly at **8 bays per row**, and new **Filter** (`ALL` / `INSTALLED` / `UNINSTALLED` / `SLOTTED`) + **Sort** (`BAY` / `NAME` / `SIZE` / `NEWEST`) controls keep growing racks easy to navigate.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.8.5_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `21`).

---

# 🌌 PURR-TTS v1.8.4 // The Open Covenant

### ✨ What's New since v1.8.3

The engine gets its true colors — in-app *and* in law — and learns to check its own releases. ⚖️🐾

* **⚖️ AGPL-3.0-OR-LATER (THE MIT ERA ENDS)**: PURR-TTS's code is now free software under the **GNU Affero General Public License v3.0 or later**. Nothing changes for you: the app stays 100% free, fully on-device, no accounts, no telemetry. What changes is the covenant — every derivative must ship its full source under the same license (no take-it-close-and-sell forks), while the **PURR Engine / PURR-TTS / M.I.K.A. brand stays exclusive to ProjectMIKA**. Releases up to v1.8.3 remain MIT for their copies; the in-app Settings sheet now states the real license. Full scope lives in the repo's ⚖️ License & Notice section.
* **🤝 PROJECTMIKA INDIVIDUAL CLA**: the contribution machinery is live — a broad ProjectMIKA ICLA (contributors keep full credit; ProjectMIKA gains the unified right to relicense and distribute, keeping every commercial door open), signed one-click via CLA Assistant on the first PR — plus `.github/CONTRIBUTING.md`, a PR template, and `CODEOWNERS`.
* **🔄 MANUAL UPDATE CHECK**: a new **`> CHECK_FOR_UPDATES`** row in the Settings sheet — one tap hits GitHub's `releases/latest`, a strict numeric compare runs against the running version (pre-release suffixes never promote), and a newer release opens straight in your browser for downloading. **Zero background polling** — no WorkManager, no alarms, no silent traffic; you tap, it checks. Fail-soft: no network is a toast, not a crash.
* **🎨 VISUAL LANGUAGE STYLE GUIDE**: `.github/STYLE_GUIDE.md` codifies the obsidian-terminal skin for contributors — the `MikaColors` palette lanes, the surface ladder, the monospace law, the fixed-size slot law, the Canvas-icon law, the motion doctrine, and a pre-PR checklist. Generic dashboard styling now has a documented rejection reason.
* **🔗 COMMUNITY-PAGE LINK FIXES**: the `CONTRIBUTING.md` CLA/LICENSE links are now absolute (GitHub's Contributing tab resolves relative links from the repo root — the old `../CLA.md` 404'd there), and the README changelog moved to the Releases page, which is now the single canonical changelog home.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.8.4_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `20`).

---

# 🌌 PURR-TTS v1.8.3 // The Decoupled Dialects

### ✨ What's New since v1.8.2

The Rulebook finally reads like a sentence: one dropdown, three honest toggles, and a proper home for hardware experiments. 🎛️🐾

* **🎛️ ONE SLICK PRESET DROPDOWN**: the PURR Rulebook's "pick your vibe preset" card wall collapsed into a single terminal **CyberDropdown** (`> ACTIVE_PRESET`) — every vibe preset (customs included) in one expandable tray, with the active preset's full description still rendered underneath. Swapping personas is one tap, zero scroll.
* **🗣️ THREE-WAY TEXT BENDER SPLIT**: the confusing combined toggles are gone. **Slang**, **Honorifics**, and **Stutters** are now three independent toggles, each with its own per-preset default — slang expansions (`omg` → "oh my god"), anime honorifics & vocalisms (`-senpai` → "sen-pie", `nya~` → "nyaah"), and organic stutters (`w-what` → "wuh-what") can each be dialed on their own.
* **🛡️ SLANG-ONLY FLAGSHIP LAW**: the "Slang & Honorifics on Flagship Voices" carve-out toggle is retired. New law: on Neural Pure flagship voices (Qwen3, NeuTTS-2E, Chatterbox, Soprano, Studio FP32) **only Slang survives** the auto-bypass — it's a pronunciation aid, not a prosody enhancer — while honorifics & stutters are always bypassed there. The Slang toggle is the single source of truth on every engine class.
* **⚙️ `> HARDWARE_OFFLOAD // [EXPERIMENTAL]` IN SETTINGS**: the **Qwen3 GPU Offload (Adreno OpenCL)** toggle moved out of the Rulebook into the System Settings sheet under an amber `[EXPERIMENTAL]` badge — and it is now a GLOBAL device setting instead of a per-vibe-preset one, so your accelerator choice survives persona switches. This section is the future home for engine-level GPU/NPU offloads. Per-cartridge accelerator chips (the Kokoro Hexagon-NPU / Adreno-GPU sub-cartridges that need their own downloads) stay in the Cartridge Bay where they belong.
* **🧬 STATE-FILE MIGRATION**: existing installs migrate cleanly — the old combined flag seeds the three new toggles (clean-prose presets stay clean), and anyone who explicitly disabled the v1.8.2 flagship carve-out (full v1.8.0 Neural Pure) starts with Slang OFF everywhere, honoring their expressed preference. One tap re-enables it.
* **🧪 Test coverage expanded**: new `PurrProfileRepositoryMigrationTest` (five JVM tests: on/off seeding, the full-Neural-Pure slang-off rule, GPU-offload hoisting, and already-migrated passthrough) plus rewritten Neural-Pure and independent-toggle processor tests.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.8.3_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `19`).

---

# 🌌 PURR-TTS v1.8.2 // The Adreno Offload

### ✨ What's New since v1.8.1

Qwen3 gets a GPU lane and large models get their slang back! 🎮🐾

* **🎮 OPTIONAL ADRENO OPENCL GPU OFFLOAD (QWEN3)**: New **"Qwen3 GPU Offload (Adreno OpenCL)"** toggle in the P.U.R.R. Rulebook (default OFF). ON = the Qwen3 talker & predictor llama models run on your Adreno GPU via a newly-built `libggml-opencl.so` (embedded OpenCL kernels + Qualcomm's Adreno-optimized matmul kernels) instead of CPU — big synthesis speedup on Snapdragon flagships. Engineered to your law: **fail-soft everywhere** — unsupported tensor types and devices without a vendor `libOpenCL.so` fall back per-tensor (or fully) to CPU automatically, never fail-open; toggling mid-session re-mounts the engine (no restart); the status badge flips to `[GPU FP16]`, telemetry appends `• Adreno OpenCL`, and logcat names the engaged backend.
* **🛠️ NATIVE ENGINEERING BEHIND IT**: Vendored Khronos OpenCL-Headers (`Apache-2.0`, see NOTICE) plus a link-only stub `libOpenCL.so` generated at configure time (never packaged — runtime resolves the device's vendor lib); OpenCL symbols stay undefined at link time (`-Wl,-z,undefs`) and resolve from the device; LunaVox's hardcoded `n_gpu_layers=-1` is now a runtime gate via `patches/lunavox_opencl_gpu_offload.patch` (applied fail-closed in CI). NPU (Hexagon) remains impractical for Qwen3 — the experimental `ggml-hexagon` backend lacks q5_k support and needs Qualcomm's proprietary QNN SDK; the Kokoro NPU chip stays the NPU lane.
* **🗣️ SLANG DEFAULT ON FOR FLAGSHIP VOICES**: `slangDuringNeuralPure` now defaults **ON** — large TTS models (Qwen3, NeuTTS-2E, Chatterbox, Soprano, Studio FP32 clones) read texting shorthand meaningfully (`omg` → "oh my god", `senpai` → "sen-pie") instead of verbatim gibberish, while the truly intrusive Neural Pure bypasses (Drama-Matrix stutters, comma-chopping, micro-chunking, EQ coloring, MIKASTOP injection) stay active. The **"Slang & Honorifics on Flagship Voices"** Rulebook toggle (added in v1.8.1) now ships checked; flip it off to restore the full v1.8.0 silence.
* **🧪 Test suite updated** for the new carve-out semantics (three-way coverage: carve-out default, explicit full bypass, Neural-Pure-off override).

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.8.2_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `18`).

---

# 🌌 PURR-TTS v1.8.1 // The Trust Renewal

### ✨ What's New since v1.8.0

A reliability hotfix for the cartridge download pipeline, prompted by live user reports (Pocket TTS failing SHA-256 on every fresh install). 🐾

* **🔧 STALE PIN HOTFIX (POCKET TTS DOWNLOADS FIXED)**: k2-fsa silently re-uploaded `sherpa-onnx-pocket-tts-int8-2026-01-26.tar.bz2` and `sherpa-onnx-pocket-tts-2026-01-26.tar.bz2` under the same `tts-models` release tag (2026-11-21), so every fresh Pocket TTS / clone download failed the fail-closed SHA-256 check with `Expected 2f3b8882…, got f4da7c7b…`. Both catalog pins now match the live upstream digests.
* **🛡️ SELF-HEALING HASH MANIFEST**: New `model_manifest.json` (hosted in this repo, regenerated by `scripts/refresh_model_manifest.py`, drift-audited with `--check`) carries the current verified SHA-256 for all 27 network catalog assets (GitHub releases + HuggingFace LFS). The app resolves `live manifest → baked pin` at every download/verify, force-refreshes the manifest ONCE on any mismatch before failing closed, and caches the last-good copy for offline use — future upstream re-uploads self-heal with a one-line manifest commit instead of an APK release. The fail-closed SHA-256 law itself is unchanged.
* **⛑️ HTTP 416 SELF-HEAL (RETRY TRAP FIXED)**: A leftover complete `.part` file (e.g. from a download rejected by a stale pin) used to dead-end every retry with `HTTP 416` forever. Resume now recognizes the complete file, hash-verifies it, and promotes it into the cartridge — or, if the part is genuinely stale, deletes it and restarts cleanly from byte 0. Users who already downloaded Pocket TTS get it installed on first tap without re-downloading.
* **📣 CARTRIDGE-CODED FAILURE MESSAGES**: Missing-voice errors now name the ROM bay to download instead of just the voice — e.g. `Af Heart offline — ROM-02 KOKORO_NEURAL_HUB cartridge not installed (download it in Tab 3)` — plus `[MOUNT_MISS]` logcat diagnostics that state exactly which directory was checked and what was found.
* **🎛️ CALMER AUDITION + LIVE CHUNK PROGRESS**: The default test line no longer packs ellipses, a phonetic stutter, and an action block (MIKASTOP pause injection + Qwen3's ~30s per-chunk latency made the old one look "stuck processing"), and the Voice test bench now shows live `[n/total] NEURAL` chunk progress while auditioning.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.8.1_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `17`).

---

# 🌌 PURR-TTS v1.8.0 // Audiobook Constructor (.M4B), Qwen3 VoiceDesign Studio, Neural Pure Mode & Persistent Signing

### ✨ What's New since v1.7.1

Six major upgrades turning PURR-TTS into a full mobile voice lab and chaptered audiobook studio! 🐾👑

* **🔐 PERMANENT RELEASE SIGNING (IN-PLACE APK UPGRADES)**: Replaced per-build CI ephemeral key generation with a permanent persistent signing key in CI secrets. *(Note: installing `v1.8.0` over `v1.7.1` requires one final clean reinstall because `v1.7.1` used an ephemeral key; starting with `v1.8.0 -> v1.8.1+`, every future release upgrades cleanly in-place keeping all downloaded models and profiles!)*
* **👑 FIX QWEN3 `NhwcFused` SPEAKER ENCODER CRASH**: Set ONNX Runtime CPU EP optimization level in `provider_policy_android.cpp` to `ORT_ENABLE_BASIC` so ONNX Runtime 1.31.1 on ARM64 no longer rewrites FP16 `Conv` nodes into unsupported `NhwcFused` kernels inside `qwen3_tts_speaker_encoder.fp16.onnx`, `codec_encoder.fp16.onnx`, and `decoder.fp16.onnx`.
* **🧠 NEURAL PURE MODE (AUTO-BYPASS ON FLAGSHIP MODELS)**: Heavyweight neural voices (`Qwen3-TTS`, `NeuTTS-2E`, `Chatterbox-Turbo`, `Soprano-80M`, `Kokoro FP32 / v1.1`, `ZipVoice Full`, `Pocket FP32`, `MeloTTS`, `Matcha`) now automatically bypass disruptive slang expansion, anime honorific mangling, stutter injection, comma micro-chopping, and neutral EQ coloring — keeping expressive quotes, commas, capitalization, Chatterbox `[laugh]`/`[sigh]`/`[gasp]` tags, and NeuTTS-2E sentiment controls crisp and natural (toggleable anytime in P.U.R.R. Engine settings).
* **🎛️ SLICK VOICE CLONE STUDIO DROPDOWN**: Replaced the 2×3 engine pill grid in `VoiceCloneStudioSheet` with a sleek `CyberDropdown` engine selector (`> CLONE_ENGINE_TARGET`) and added smooth vertical scrolling.
* **🎨 NEW OS MODULE — `TOOL-06: QWEN3_VOICE_DESIGN` (Structured 1.7B Prompt Builder)**: Build expressive Qwen3-TTS 1.7B VoiceDesign prompts visually using curated presets + Gender, Age, Pitch, up to 3 Vocal Timbres, Pace, Emotional Delivery, Accent/Language, Mic Acoustics, Character Role & Nuance controls — save custom voice designs, audition live, or lock into a reusable Clone Voice via the Design→Clone pipeline!
* **📚 NEW OS MODULE — `TOOL-07: AUDIOBOOK_CONSTRUCTOR` (Multi-Format Ebook -> Chaptered `.M4B`)**:
  * Import **EPUB**, **PDF** (`pdfbox-android` + bookmark outline awareness), **TXT**, **MD**, **HTML/XHTML**, **DOCX**, or **FB2** files.
  * Automatically extracts & splits chapters, lets you curate/check which chapters to include (`ALL` / `STORY ONLY` / `NONE`) or rename/preview chapters.
  * Construct chapters with **Start / Pause & Save / Resume Later** checkpoint persistence (both completed chapter `.wav` files and mid-chapter chunks persist across restarts!).
  * Combine finished chapters into a single standard **chaptered `.m4b` audiobook** (`MediaCodec` AAC + `MediaMuxer` + Nero `chpl` chapters & iTunes `stik = 2` metadata atoms) saved to `Downloads/PURR-TTS/Audiobooks/` — ready for Smart AudioBook Player, Voice, Listen, Audiobookshelf, VLC & more.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.8.0_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `16`).

---

# 🌌 PURR-TTS v1.7.1 // Crystal Clear Qwen3, NeuTTS-2E Fix & Module Dock Polish

### ✨ What's New since v1.7.0

Five focused runtime and UI polish fixes from live on-device testing! 🐾✨

* **👑 QWEN3 `0.6B` INSTRUCT FIX + NO MIXED OS FALLBACK**: `Qwen3TtsEngine` now reads `instruct_support` from `model_profile.json` and stops passing sentiment `instruct` phrases to `0.6B CustomVoice` (`instruct_support: false`), preventing LunaVox rejections on emotional chunks (and preventing mixed OS-speech + neural-speech audition transitions or silent drops when `ROM-01` is ejected).
* **🎙️ ZERO ROBOTIC REVERB ON SPEED ADJUSTMENT (`PurrDspProcessor.timeScaleWsola`)**: Replaced naive unaligned overlap-add scaling in `Qwen3TtsEngine` and `OnnxRuntimeEngine` with phase-coherent **Waveform Similarity Overlap-Add (WSOLA)** and bypassed neutral `0.94x..1.06x` speech rates bit-exact so voices stay crisp and metallic-free everywhere.
* **🎭 NEUTTS-2E OOM CRASH FIXED**: Added `android:largeHeap="true"`, replaced full-DOM `tokenizer.json` loading with a **zero-AST streaming JSON parser** in `PurrBpeTokenizer`, and extracted only the final sequence step in `OnnxRuntimeEngine` (avoiding 387MB heap spikes on NeuTTS-2E's 217k vocab head) — NeuTTS-2E now renders smoothly without silently failing back to OS voices.
* **🧩 MODULES WINDOW ICON DOCK**: Replaced the multi-line text switcher inside open module windows with a fixed-height horizontally scrollable bar of mini `MikaOsModuleIcon` SVGs featuring pulsating left/right scroll chevrons whenever more apps exist off-screen.
* **📡 CRISP `[IDLE]` BADGE & SEAMLESS MARQUEE (`MikaStatusBadge`)**: Fitted the top-right status badge neatly into a `70.dp × 26.dp` capsule aligned with `SET_OS_TTS` & Settings, centered short labels (`[IDLE]`), and upgraded overflowing labels (`[CPU NEON]`, `[NPU ACTIVE]`, VRAM timer) to a smooth continuous marquee loop.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.7.1_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `15`).

---

# 🌌 PURR-TTS v1.7.0 // The Heavy Local Fleet & Clean 8-Bay Hub Rack

### ✨ What's New since v1.6.2

Four heavyweight neural TTS architectures now run **100% locally on Android** — no cloud API, no proxy server required — and the Cartridge Bay is reorganized into a crisp **8-Bay Hub Rack** (`ROM-01..ROM-08`)! 🐾👑

* **👑 `ROM-04: QWEN3_TTS_STUDIO` (Native C++ JNI — `llama.cpp b8470` + `LunaVox` + `ORT 1.31.1`)**:
  * **Base (`0.6B CustomVoice`, ~1.05 GB)**: 9 multilingual studio speakers (`Vivian`, `Serena`, `Ryan`, `Aiden`, `Dylan`, `Eric`, `Ono Anna`, `Sohee`, `Uncle Fu`) across EN/ZH/JA/KO/EU with automatic language detection.
  * **`SUB-04A: QWEN3_06B_BASE_CLONER` (~1.17 GB)**: 3-second multilingual zero-shot voice cloning in Clone Studio.
  * **`SUB-04B: QWEN3_17B_VOICEDESIGN` (~2.1 GB, 12GB+ RAM)**: Type any natural-language voice description right inside the Voice tab (`Warm Anime`, `Cinema Baritone`, `Soft ASMR`, or custom prompt) to synthesize bespoke voices on-device.
* **🎭 `ROM-05: NEUTTS_2E_EMOTIONAL` (`Qwen3-236M INT8 ONNX` + `NeuCodec INT8`, ~654 MB)**:
  * Four expressive English voices (`Emily`, `Paul`, `Sophie`, `Steven`) with bundled NeuCodec speaker codes and automatic **PURR Sentiment → `<|HAPPY|>` / `<|SAD|>` / `<|ANGRY|>` / `<|SURPRISED|>`** emotion control injection.
* **✨ `ROM-06: SOPRANO_32KHZ_LLM` (`ekwek/Soprano-80M ONNX`, ~362 MB)**:
  * Compact 80M Qwen3-backbone neural TTS emitting ultra-crisp 32kHz Vocos audio (master-resampled to 24kHz) with tiny latency.
* **🤣 `SUB-03E: CHATTERBOX_TURBO_350M` (`ResembleAI/chatterbox-turbo-ONNX Q4`, ~691 MB)**:
  * Zero-shot cloning PLUS native paralinguistic reaction tags (`[laugh]`, `[chuckle]`, `[sigh]`, `[gasp]`, `[cough]`, `[clear throat]`, `[whispering]`, and more)! PURR's Symbol Shield protects native tags automatically and maps RP `*laughs*`/`*sighs*` actions directly to Chatterbox tags.
* **🧩 CLEAN 8-BAY HUB RACK & CLONE STUDIO UPGRADE (`ROM-01..ROM-08`)**:
  * **ROM-02 `KOKORO_NEURAL_HUB`** now nests Hexagon NPU (`SUB-02A`), Adreno GPU (`SUB-02B`), Kokoro FP32 (`SUB-02C`), and Kokoro v1.1 103-Speaker (`SUB-02D`).
  * **ROM-03 `VOICE_CLONE_HUB`** unites all 5 dedicated cloning sub-engines: Pocket INT8 (`SUB-03A`), **Pocket FP32 Studio (`SUB-03B`)**, ZipVoice INT8 (`SUB-03C`), **ZipVoice Full Non-Distilled (`SUB-03D`)**, and **Chatterbox-Turbo 350M (`SUB-03E`)**. Clone Studio supports all 6 local cloning engines (including `SUB-04A` Qwen3 0.6B Base).
  * **ROM-07 `KITTEN_TTS_HUB`** adds **KittenTTS Mini 80M (`SUB-07A`)** alongside 30MB Nano.
  * **ROM-08 `NARRATOR_VITS_FLOW_HUB`** unites Piper Lessac Base, 6 Piper expansion voices, **MeloTTS English 5-Accent (`SUB-08G`)**, Supertonic 3 (`SUB-08H`), and Matcha-TTS + 16kHz Vocos (`SUB-08I`).
* **🔁 State Migration & Pure-JVM Tests**: Automatically migrates `v1.6.2` saved slotting/cartridge state into the new 8-Bay Hubs; adds `PurrHeavyEnginesTest` and updates `PurrPremiumCatalogTest`. `TUTORIAL_VERSION` bumped to `3`!

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.7.0_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `14`) with Qwen3-TTS JNI, Chatterbox-Turbo Q4, NeuTTS-2E, Soprano-80M, MeloTTS, Kitten Mini, FP32/Full clones & the 8-Bay Hub Rack.

---

# 🌌 PURR-TTS v1.6.2 // One Voice, One Name

### ✨ What's New since v1.6.1

The premium Kokoro cartridges were fail-softing to stock OS voices — root cause found and fixed at the identity level! 🐾

* **🔎 THE VOICE-ID COLLISION FIX**: ROM-08's fp32 roster reused ROM-02's exact voice IDs (`af_heart`, `af_bella`...), and every synthesis-time lookup resolves the FIRST match — ROM-02's descriptor, which mounts the plain `kokoro` weights dir. With ROM-02's int8 not installed, the outcome was empty → the fail-soft router handed the utterance to **CORE_OS stock voices**. Premium rosters now carry **globally unique prefixed IDs** (`fp32_af_heart`, `v11_af_maple`, `v11_zf_001`...) so the router, speaker resolver and weights-dir mount all land on the right cartridge every time.
* **🔁 SELECTION MIGRATION**: Profiles saved while the bug was live (primary/dialogue voice pointing at bare ids) are remapped to the new prefixed IDs on first launch — no re-selection needed.
* **🧪 +1 LAW TEST**: `all built-in voice ids are globally unique across cartridges` — this class of routing bug can never compile-ship again.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.6.2_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `13`) with the unique voice-ID routing fix and selection migration.

---

# 🌌 PURR-TTS v1.6.1 // The Right Vocoder

### ✨ What's New since v1.6.0

Two live-testing fixes for the premium tier — one invisible, one audible! 🐾

* **🎙️ PREMIUM VOICES NOW SELECTABLE (`PurrProfileRepository`)**: The fp32/v1.1 voice rosters were filtered out by the sub-cartridge availability gate (`enabledSubCartridges`), which top-level ROMs never enter. Voice availability now also accepts a top-level cartridge that is **INSTALLED** in `modelStates` — all 54 fp32 voices and all 103 v1.1 speakers appear in the selector the moment their cartridge is slammed.
* **🍵 MATCHA VOCODER FIXED (16kHz!)**: The `matcha-icefall-zh-en` model card requires **`vocos-16khz-univ.onnx`** — the model is 16kHz and v1.6.0 shipped the 22kHz vocoder, producing robotic garbage. The companion spec now points at the 16kHz vocoder (digest-verified), stale vocoder variants are auto-removed on install, and a **self-healing companion migration** re-fetches the right vocoder for already-installed cartridges on first launch of the update. No manual re-download needed.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.6.1_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `12`) with the premium voice-availability fix and the correct Matcha vocoder.

---

# 🌌 PURR-TTS v1.6.0 // The Heavy Weights

### ✨ What's New since v1.5.1

The Forge grows a **premium tier** — bigger, heavier, higher-fidelity engines for strong phones, plus a bridge to the true "not meant for mobile" giants. The rack is now **10 bays**! 🏋️🐾

* **🏋️ ROM-08 `KOKORO_82M_FP32` (334MB)**: The unquantized full-precision Kokoro weights — the same 54-voice roster as ROM-02 but with noticeably richer breath, sibilance and emotional depth. Studio grade; needs 8GB+ RAM (warned on the cartridge, protected by the 5-min eviction timer).
* **🎙️ ROM-09 `KOKORO_V11_MULTILING` (140MB INT8)**: Kokoro v1.1-zh — **103 speakers**: `af_maple`, `af_sol`, `bf_vale` in English plus 100 Chinese voices (55 female `zf_*`, 45 male `zm_*`). Fully bilingual synthesis with dual lexicons (EN + ZH), all offline.
* **🍵 ROM-10 `MATCHA_ZH_EN` (75MB + 51MB vocoder)**: Matcha-TTS flow-matching synthesis — a completely different neural architecture with astonishingly natural prosody and blazing speed (RTF < 1 even on a Raspberry Pi). The **Vocos vocoder ships as a SHA-256-verified companion download** unpacked into the same cartridge dir.
* **🌉 HEAVY_MODEL_PRESETS**: The LAN proxy panel gains one-tap presets — **Kokoro-FastAPI**, **openedai-speech**, **F5-TTS wrapper**, and **OpenAI Cloud** — so the true giants (CosyVoice, F5-TTS, XTTS-v2) run on your PC while the phone streams through the full PURR pipeline. (Investigated Qwen TTS: DashScope WebSocket-only, closed weights — not reachable through an OpenAI-compatible bridge, documented in-source.)
* **🔧 ENGINEERING**: Per-cartridge Kokoro extract dirs (no more `model.onnx` collisions), a new `MATCHA` sherpa family with acoustic+vocoder config, voice routing for the numeric v1.1 roster (`zf_001`), and resume-capable companion-asset downloads.
* **🧪 +7 PURE-JVM TESTS**: `PurrPremiumCatalogTest` — digest format, bay sequence, companion verification fields, the 54-voice fp32 mirror (byte-identical IDs & speaker indexes to ROM-02), the full 103-speaker v1.1 roster with correct language split, and Qwen-free proxy presets. The patchnotes you're reading? The Academy pops this up automatically — `TUTORIAL_VERSION` bumped to 2!

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.6.0_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `11`) with the premium cartridge tier, heavy-model proxy presets, and the 10-bay rack.

---

# 🌌 PURR-TTS v1.5.1 // Squeaky-Clean Buttons

### ✨ What's New since v1.5.0

A quick layout patch — the Clone Studio's new IMPORT_CLIP and CLEAN_AUDIO controls were wrapping their labels into word-salad on narrow screens. Fixed! 🐾

* **🧹 FIXED CLONE STUDIO IMPORT LAYOUT (`VoiceCloneStudioSheet`)**: The `IMPORT_AUDIO_CLIP` and `CLEAN_AUDIO` labels now own a weighted column with single-line ellipsis, the `IMPORT_CLIP` / `ON` / `OFF` chips render on one line, and the format list (`MP3 M4A OGG FLAC WAV • ≤30s`) plus the `RECOMMENDED` hint moved to tidy dim sub-lines. No more button word-salad.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.5.1_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `10`) with the Clone Studio layout patch.

---

# 🌌 PURR-TTS v1.5.0 // The M.I.K.A. Academy

### ✨ What's New since v1.4.0

The Forge gets a voice of its own — a full GachaSwipe-style walkthrough, changelog popups on every update, a settings cog, and two layout refinements! 🐾

* **🐾 THE M.I.K.A. ACADEMY**: A full-screen CRT tutorial on first launch — MIKA narrates 8 slides with a typewriter effect and blinking cursor while **Milk & Wire** loops as BGM with a smooth fade-in. Covers the system-wide voice setup, Cartridge Bay, the engine dropdown, the PURR Rulebook, Clone Studio (import + clean), and the tool modules. `[SKIP_ALL >>]` exits anytime; `[NEXT >]` walks you through; progress bar and slide counter included.
* **📜 UPDATE PATCHNOTES SYSTEM**: The same update-type system as GachaSwipe — whenever `TUTORIAL_VERSION` bumps in a release, everyone on an older content version gets the **VERSION_PATCHNOTES** slide auto-opened exactly once, with the gold version pill and `> HIGHLIGHTS` cards (icon + color + body per headline system). Persists via `seenTutorialVersion` in the Forge state.
* **⚙️ THE SILVER COG**: A custom Canvas-drawn settings cog now sits beside `SET_OS_TTS`, opening **`> SYSTEM_SETTINGS`**: replay the Academy anytime, open the **source repository**, open the **Ko-fi support page** (`ko-fi.com/projectmika`), and read your exact build stamp + license line.
* **🎚️ SLEEK ENGINE DROPDOWN**: The `> 1. CHOOSE_TTS_ENGINE` pill wall is now a dropdown — a collapsed row showing the active engine (with NPU/GPU/Piper suffixes), expanding into a color-coded tray with `ACTIVE` markers and per-engine subtitles.
* **✨ MARQUEE BADGE**: The header hardware badge now sits in an `[IDLE]`-sized fixed slot; longer states (`[NPU ACTIVE]`, VRAM countdown) scroll through it as a smooth bounce marquee instead of resizing the header.
* **🧪 +6 PURE-JVM TESTS**: `PurrAcademyDataTest` guards tutorial integrity (unique ids, single patchnotes slide, well-formed bodies/colors) and the update gate math (first-run, one-time patchnotes, already-seen).

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.5.0_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `9`) with the M.I.K.A. Academy, update patchnotes popups, the settings cog + sheet, the sleek engine dropdown, and the marquee badge.

---

# 🌌 PURR-TTS v1.4.0 // The Imported Soul

### ✨ What's New since v1.3.3

The Clone Voice Studio can now clone from **your own audio files** — and clean them up first! 🐾

* **📥 CLIP IMPORT (`IMPORT_CLIP`)**: The Clone Voice Studio gains a file picker that imports any audio document Android can decode — mp3, m4a/aac, ogg/opus, flac, wav — straight into the cloning pipeline via `MediaExtractor` + `MediaCodec`, downmixed to mono, capped at a 30-second capture guard, resampled to the 24kHz reference standard, and trimmed at registration to the selected family's best-voice window (Pocket TTS ≈ 5s, ZipVoice ≈ 12s) with anti-pop edge fades.
* **🧹 OPTIONAL `CLEAN_AUDIO` TOGGLE**: One toggle runs a brand-new pure-Kotlin cleanup chain over imported clips: DC offset removal → 85Hz rumble/hum high-pass → **STFT spectral-subtraction denoiser** (a radix-2 FFT pipeline that learns the clip's own noise floor from its quietest frames, subtracts static/hiss with an anti-musical-noise spectral floor, and keeps the original phase) → 0.92 peak normalization. Three strengths (LIGHT / STANDARD / AGGRESSIVE) are exposed to the engine; the UI ships the recommended STANDARD pass. Flip it OFF to keep clips raw.
* **🧪 +11 PURE-JVM TESTS**: New `PurrCloneAudioCleanerTest` guards the whole chain — bias stripping, rumble attenuation, noise-floor suppression vs voiced preservation (seeded, deterministic), silence trim, best-voice-window lock, family clip targets, anti-pop fades, passthrough config, and empty/tiny-input safety.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.4.0_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `8`) with clip import, the optional audio cleanup toggle, and the expanded pure-JVM test suite.

---

# 🌌 PURR-TTS v1.3.3 // The Unshifting Header

### ✨ What's New since v1.3.2

Live testing surfaced the top hardware badge (`[CPU NEON]` etc.) resizing on every synthesis state change — re-measuring the pinned header, re-wrapping the title onto two lines, and shifting the entire page below. Fixed at the layout-contract level with a new **Fixed-Size Slot Law**! 🐾

* **📐 FIXED-SIZE HEADER HUD (`TtsForgeScreen`)**:
  * Header title shortened to **`> PURR_TTS // ENGINE`**, tuned to `14sp` + `1.0sp` tracking, and hard-capped at `maxLines = 1` with ellipsis overflow so it can never wrap onto a second line again.
  * The pinned header row now declares `heightIn(min = 56.dp)` — constant header height regardless of content.
* **🔧 FIXED-WIDTH HARDWARE BADGE SLOT (`MikaStatusBadge`)**:
  * The badge now renders inside a fixed `112dp` slot sized for the longest label (`[NPU ACTIVE]`); `[IDLE]` → `[CORE_OS]` → `[CPU NEON]` swaps and the VRAM countdown appearing/disappearing can no longer change the pill's width or the title column's layout.
  * Badge label + countdown texts render `maxLines = 1` and clip inside the slot instead of growing it.
* **🧪 TEST SUITE EXPANSION (3 new pure-JVM suites)**:
  * **`PurrSentimentScorerTest`** — five emotion axes, emoji boosts, forced archetype tones, the v1.3.2 pitch-lock law (pitch stays bit-exact `1.00x` for every tone at default base pitch), archetype pace overrides (ROBOT 0.98x / KUUDERE 0.97x / YANDERE ≤ 0.94x), ACTION narration multipliers, and prosody coercion bounds.
  * **`PurrVoiceMatcherTest`** — blacklist/whitelist contracts, language & gender gates, tag scoring with Forge custom-tag bonus, primary-voice tiebreak, deterministic name-hash fallback, and built-in catalog integration.
  * **`PurrDspProcessorTest`** — MIKASTOP silence byte contracts (PCM16 + Float32, custom sample rates, 0–5000ms clamp), IEEE little-endian float32 encoding, dithered PCM16 conversion roundtrips, and 32-band waveform telemetry bins.
* **📚 WORKSPACE DOCTRINE**: Added `.clinerules/` (project overview, build & release, environment conventions) and three workspace skills (`.agents/skills/`: `purr-native-engine`, `purr-release`, `mika-compose-ui`) documenting the engine laws and the scar log.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.3.3_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `7`) with the fixed-size header HUD, fixed-width badge slot, and expanded pure-JVM test coverage.

---

# 🌌 PURR-TTS v1.3.2 // Crystal-Clear Audio, KittenTTS Fix & Full OOV Word Pronunciation

### ✨ What's New since v1.3.1

Three subtle neural synthesis issues surfaced during live testing — **KittenTTS Nano (`ROM-03`)** failing to generate audio, difficult/rare words occasionally being skipped in **Kokoro/Piper**, and a low-level **buzzing/muffled artifact** on default voices — all tracked down and fixed cleanly in **v1.3.2**! 🐾

* **🐱 KITTEN_TTS_NANO (`ROM-03`) FIXED & `espeak-ng` G2P RESTORED (`sherpa-onnx v1.13.8`)**:
  * Pinned the bundled `sherpa-onnx` native runtime to **`v1.13.8`**, restoring full **`espeak-ng` + `piper-phonemize` G2P** support removed in `v2.0.0`.
  * **`ROM-03: KITTEN_TTS_NANO`** now initializes cleanly with `model.int8.onnx`, `voices.bin`, `tokens.txt`, and `espeak-ng-data` without requiring an external lexicon.
* **📖 NO MORE SKIPPED DIFFICULT / RARE WORDS (`espeak-ng` OOV Fallback + Unicode Protection)**:
  * **Kokoro (`ROM-02`)** and **Piper (`ROM-05`)** now fall back automatically to **`espeak-ng`** phonetic transcription whenever encountering rare, compound, or out-of-vocabulary (OOV) words not present in `lexicon-us-en.txt`, plus deterministic lexicon ordering and `*.fst` normalization rules.
  * Updated `PurrTextProcessor` boundary regexes to full Unicode (`\p{L}`) so accented words (`café`, `naïve`) are never stripped at sentence edges.
* **🔊 CRYSTAL-CLEAR ZERO-BUZZ DEFAULT VOICE DSP (`PurrDspProcessor` & `PurrSentimentScorer`)**:
  * **Transparent `CLEAN_STUDIO` Path:** Default presets (`GachaSwipe Default`, `Audiobook / Light Novel`, etc.) now run flat (`0 dB` shelf/warmth), bypassing the 80Hz high-pass, `-4 dB` high-shelf attenuation, and `-20 dBFS` glue compressor unless an effect preset or EQ curve is intentionally enabled — eliminating intermodulation buzz while keeping the smooth 25ms anti-pop fade-in and 120ms tail taper.
  * **No Unintended Per-Sentence Pitch Resampling:** Default automatic sentiment acting now modulates speech pacing only, keeping pitch bit-exact (`1.00x`) unless you manually adjust the Pitch slider or activate a pitch-altering effect.
  * **4-Point Catmull-Rom Cubic Hermite Resampler & Gapless `AudioTrack`:** Upgraded `PurrDspProcessor.resampleMono` (`22.05kHz → 24kHz`) to 4-point Cubic Hermite spline interpolation to eliminate aliasing buzz, smoothed compressor ballistics (`25ms` attack / `250ms` release / `-12 dBFS`), raised the peak ceiling from `0.78` to `0.92`, and removed the blocking `delay()` inside `AudioTrack` silence streaming to prevent chunk-seam underruns.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.3.2_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `6`) with restored `espeak-ng` G2P (`KittenTTS` + difficult/OOV word pronunciation) and zero-buzz crystal-clear default DSP.

---

# 🌌 PURR-TTS v1.3.1 // Glassmorphic Icon HUD, Phasing Transitions & Custom Cyberdeck SVG Icons

### ✨ What's New since v1.3.0

v1.3.1 chased the glassmorphic look of **GachaSwipe's frosted bar** for the bottom HUD, replaced every stock system emoji with custom cyberdeck vector artwork, added sleek phasing transitions between pages, and decluttered the **Modules** desktop! 🐾

* **🧊 GACHA-SWIPE GLASSMORPHIC ICON-ONLY BOTTOM HUD (`MikaBottomHudBar`)**:
  * Redesigned as a floating `54dp` see-through frosted glassmorphic capsule anchored cleanly above the Android gesture navigation pill so scrolling terminal content flows visibly underneath.
  * Removed bottom labels and numbers in favor of **pure custom Canvas SVG-style icons** (**Voice Waveform Reticle**, **2x2 OS Module Matrix**, and **ROM Cartridge + Gold Pins**) with neon glow rims when active.
* **🌀 PHASING PAGE TRANSITIONS**:
  * Switching tabs (`Voice` ↔ `Modules` ↔ `Cartridge Bay`) now runs a smooth directional phase animation combining soft scale (`0.965x → 1.0x`), fade, and micro-slide motion.
* **🧹 CLEANER `MODULES` OS DESKTOP**:
  * Removed the top `> CYBERDECK_OS // MODULE_LAUNCHER` header card and `+ TOOLS BAY` badge so your OS module tiles take center stage immediately.
* **🎨 100% CUSTOM CYBERDECK VECTOR ICONS (`MikaCyberIcon` & `MikaOsModuleIcon`)**:
  * Built a full 32-icon custom Canvas vector library replacing every stock emoji and Unicode symbol (`▶`, `■`, `⏸`, `🎤`, `🛠️`, `🧬`, `⚡`, `🎭`, `🛡️`, `🎧`, `🌊`, `🔗`, `🎚️`, `⬇`, `⚠`) across Voice, Modules, Cartridge Bay, and Clone Studio.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.3.1_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `5`) with the GachaSwipe glassmorphic icon HUD, phasing tab transitions, decluttered Modules desktop, and 100% custom vector icons.

---

# 🌌 PURR-TTS v1.3.0 // All-in-One Cyberdeck OS: KittenTTS, 6 Piper Packs, Bottom HUD & Audio Media Exporter

### ✨ What's New since v1.2.0

v1.3.0 leveled PURR-TTS up into an **All-in-One Cyberdeck Neural TTS Suite** with more engines & voices, a slick bottom HUD layout, a full OS Module launcher with custom vector icons, dual-category Cartridge Bay (`TTS` vs `TOOLS`), and a brand-new **Audio Media Exporter** to turn short messages or multi-page audiobook chapters into downloadable `.WAV` files! 🐾

* **🎙️ NEW `AUDIO_MEDIA_EXPORTER` OS MODULE (`TOOL-05`)**:
  * Paste a short message or multi-page audiobook chapters, pick loose sentence chunk sizing (`SHORT ~160c`, `BOOK ~240c`, `LONG ~360c`) & paragraph pause timings, and export a mastered **24kHz mono `.WAV`** file straight to Android **`Downloads/PURR-TTS/`**.
  * Automatically applies **P.U.R.R. Engine** text rules, **Acoustic DSP** effects & **Symbol Shield** when slotted, plus seamless **18ms raised-cosine crossfade blending**, DC offset removal, and **-18 dBFS RMS loudness leveling** across chunks!
* **🐱 NEW `KITTEN_TTS_NANO` (`ROM-03`, 30MB) & 6 NEW PIPER VITS VOICE PACKS (`SUB-05A..F`)**:
  * **KittenTTS Nano v0.8 INT8**: 8 expressive English voices (`F1..F4`, `M1..M4`) in a tiny 30 MB cartridge via `sherpa-onnx`.
  * **6 Expandable Piper Voice Packs**: Independently downloadable sub-cartridges under `ROM-05` — **Amy (US Warm)**, **Ryan (US Deep Male)**, **Cori (UK Elegant)**, **Alba (Scottish/UK)**, **GLaDOS (Cybernetic AI)**, and **Kristin (US Storyteller)**.
  * **Unified `ROM-02` Kokoro Hub**: `KOKORO_82M_NEURAL` (54 voices Base) now nests optional **Hexagon NPU (`SUB-02A`)** and **Adreno GPU FP16 (`SUB-02B`)** accelerator sub-chips.
* **🧭 BOTTOM CYBERDECK HUD BAR (`VOICE | MODULES | CARTRIDGE BAY`)**:
  * Keeps `> PURR_TTS // SYSTEM ENGINE  [IDLE]  [SET_OS_TTS]` pinned at the top and anchors the slick neon HUD bar along the bottom.
  * **`VOICE`**: Purely dedicated to engine selection, searchable `MikaVoiceDropdownSelector`, subtle `0.88x..1.12x` cubic-Hermite pitch & pacing controls, and optional Dual Narrator/`"Dialogue"` split.
  * **`MODULES`**: Cyberdeck OS Desktop featuring custom Canvas vector icons (`P.U.R.R. ENGINE`, `ACOUSTIC DSP RACK`, `SYMBOL & CHUNK SHIELD`, `VOICE CLONE STUDIO`, `AUDIO MEDIA EXPORTER`) that boot into animated terminal windows.
  * **`CARTRIDGE BAY`**: Split cleanly into **`🎤 TTS (7)`** and **`🛠️ TOOLS (5)`** categories — all 5 built-in Tool Modules start slotted **ON** by default and can be ejected anytime to hide their OS icons and bypass their processing!
* **🎧 GACHASWIPE DSP & AUDIOBOOK REFINEMENTS**:
  * Added GachaSwipe's **120ms Exponential Sentence Tail Taper**, **250Hz Chest Warmth**, **8.5kHz De-Esser**, **Glue Compressor**, and all **10 Character Voice Effects**, plus **loose multi-sentence chunking** & the **Symbol & Punctuation Shield**.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.3.0_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `4`) with KittenTTS Nano, 6 Piper expansion voices, Bottom HUD navigation, 5 Cyberdeck OS Tool Modules, and the Audio Media Exporter.

---

# 🌌 PURR-TTS v1.2.0 // Stylized Voice Dropdown, Ejectable System Cartridge & NPU Models

### ✨ What's New since v1.1.0

v1.2.0 brought cleaner voice selection via a stylized dropdown, the ability to eject built-in Android system voices just like any other cartridge, and the full **NPU / Adreno GPU** cartridges restored to the bay! 🐾

* **🎛️ STYLIZED CYBERDECK VOICE DROPDOWN (`MikaVoiceDropdownSelector` in `> VOICE & ENGINE`)**:
  * Replaced the long vertical voice card list in Tab 1 with a compact stylized dropdown selector displaying `[GENDER • LANG]`, native vibe tags, and inline **`▶ TEST`** + **`▼ CHANGE`** triggers.
  * Expanding the tray opens an instant live search box, `ALL / FEMALE / MALE / ANDROGYNOUS` filter pills, match counter, and a smooth scrollable voice list with mini **`▶`** audition buttons — both for single-voice mode and for the Narrator / `"Dialogue"` selectors!
* **🔌 EJECTABLE SYSTEM VOICES CARTRIDGE (`ROM-01: ANDROID_OS_SPEECH`)**:
  * Built-in Android OS speech is now **ROM-01** in the **8-Bay Cartridge Rack** (slotted by default with zero download required, automatically migrating existing saves cleanly).
  * Hit **`▲ EJECT CARTRIDGE (DISABLE OS)`** anytime to completely unmount system voices from Tab 1, `PurrTtsService.onGetVoices()`, and failover synthesis paths — or **`▼ SLAM CARTRIDGE IN (ENABLE OS VOICES)`** to bring them back!
* **⚡ RESTORED HARDWARE NPU & GPU FP16 CARTRIDGES (`ROM-02` & `ROM-03`)**:
  * **ROM-02 (`KOKORO_82M_NPU_GPU`)**: `litert-community/Kokoro-82M` (`kokoro_int8_gpu_fp16.litertlm`, 54 voices, Adreno GPU FP16 + Hexagon NPU ready with persistent shader cache & 5-minute VRAM eviction).
  * **ROM-03 (`KOKORO_G2P_HEXAGON_NPU`)**: `litert-community/Kokoro-G2P-en-US` (`dp_g2p_litert.tflite`, Snapdragon Hexagon NPU / QNN HTP accelerated grapheme-to-phoneme model) — plus `[NPU_ACTIVE]` hardware telemetry acceleration across `TtsBackendRouter` when paired with `Kokoro-82M`!

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.2.0_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `3`) with stylized voice dropdown, 8-bay Cartridge Rack (`ROM-01`..`ROM-08`), ejectable System OS cartridge, and Hexagon NPU / Adreno GPU cartridges.

---

# 🌌 PURR-TTS v1.1.0 // The Cartridge Bay Overhaul

### ✨ What's New since v1.0.0

v1.1.0 made PURR-TTS stop sounding like a sine-wave synth, stop crashing when Android binds it as system TTS, and stop hiding voice selection behind confusing Forge toggles. Done, done, and *slammed* into a real Cyberdeck Cartridge Bay! 🐾

* **🛠️ FIXED SYSTEM TTS BINDER CRASH (`PurrTtsService` + `CheckVoiceDataActivity`)**:
  * **Root-Cause Init Fix**: Android's `TextToSpeechService.onCreate()` calls `onLoadLanguage()` synchronously inside `super.onCreate()`. Dependencies (`repository` & `backendRouter`) now initialize **before `super.onCreate()`**, eliminating the `UninitializedPropertyAccessException` crash when selecting PURR-TTS in Android Settings.
  * **Added `onLoadVoice()` & Safe ISO-3 Locales**: Implemented `onLoadVoice(voiceName)` so custom voice IDs never fail AOSP locale parsing, guarded ISO3 metadata calls, and returned clean `eng-USA` / `eng-GBR` / `jpn-JPN` codes in `CHECK_VOICE_DATA`.
* **🗣️ 100% COHERENT REAL SPEECH (GOODBYE MUSICAL NOTES!)**:
  * **Deleted Synthetic Sine-Wave Preview Tones**: Completely removed the placeholder tone generators so the app never plays musical notes when testing voices.
  * **Bundled `sherpa-onnx-2.0.1.aar` JNI + Instant `CORE_OS` Device Speech Bridge**: Works immediately out of the box with zero downloads via your phone's built-in Android speech engine (with automatic device voice discovery + RIFF WAV parsing + direct audition fallback), AND runs **Kokoro-82M INT8 (54 voices)**, **Supertonic 3**, **Piper VITS**, **Pocket TTS**, and **ZipVoice** 100% offline via real bundled `sherpa-onnx` JNI!
* **🎛️ STREAMLINED 3-TAB UI (SIMPLE FIRST, ADVANCED EXPANDABLE)**:
  * **Tab 1 — `> VOICE & ENGINE`**: Replaced Whitelist/Blacklist clutter with a clean 2-step engine & preferred voice selector, `▶ TEST` button on every voice, an optional **`🎭 Split Narrator & "Dialogue" Voices`** toggle, and an expandable **`▸ ADVANCED: SPEED, PITCH & CLONE STUDIO`** drawer.
  * **Tab 2 — `> PURR ENGINE`**: Six one-tap vibe presets (`★ GachaSwipe Default`, `Audiobook / Light Novel`, `Tsundere / Bratty`, `Yandere / Obsessive`, `Shy / Dandere`, `Clean & Fast`) + 4 simple feature switches (`Slang & Honorifics`, `MIKASTOP Pauses`, `Emotion Acting`, `Studio Audio Polish`) + collapsed advanced drawers for `MIKASTOP` timings, Archetype/DSP sliders, and GachaSwipe's ~100-entry Phonetic Rulebook.
  * **Tab 3 — `> CARTRIDGE BAY`**: Styled straight from GachaSwipe's `MODULES` tab! Features a **6-Bay Cyberdeck Motherboard Pin Rack Visualizer**, physical molded ROM Cartridges (`ROM-01`..`ROM-06`) with 16 gold PCB pins, full-screen **`▼ SLAM CARTRIDGE IN`** / **`▲ EJECT CARTRIDGE`** animations, and SHA-256 verified downloads.

---

### 📦 Android APK Packages (Attached Below)

1. **`PURR-Engine_V1.1.0_Android.apk`** — Signed release Android APK (`com.projectmika.purrtts`, versionCode `2`) with bundled `sherpa-onnx` JNI, fixed system `PurrTtsService`, and the Cartridge Bay UI.

---

# 🌌 PURR-TTS v1.0.0 // The Neural Voice Forge

### ✨ What's New in v1.0.0 (Initial Android System-Wide Release)

v1.0.0 handed M.I.K.A.'s **P.U.R.R. Engine** the keys to the entire Android operating system! **PURR-TTS v1.0.0** packages the full GachaSwipe speech middleware, dual-runtime neural synthesis router, and neon terminal Forge into a standalone signed Android `.apk` and system-wide `TextToSpeechService`.

* **🎤 SYSTEM-WIDE ANDROID `TextToSpeechService` (`PurrTtsService`)**:
  * Registers natively under `Settings > Accessibility > Text-to-speech output` (`android.intent.action.TTS_SERVICE`), streaming **24kHz mono PCM16 / Float32** chunks into Android's `SynthesisCallback` across every reader, RP client, browser, and accessibility app on your phone.
  * Implements the full Android OS voice contract (`CHECK_VOICE_DATA`, `GET_SAMPLE_TEXT`, `INSTALL_TTS_DATA`, `CONFIGURE_ENGINE`, and `MANAGE_VOICES`).
* **⚡ DUAL-RUNTIME NEURAL BACKEND ROUTER (`TtsBackendRouter`)**:
  * **Primary Hardware-Accelerated (`LiteRtKokoroEngine`)**: Targets `litert-community/Kokoro-82M` (`kokoro_int8_gpu_fp16.litertlm`, 54 voices, 24kHz mono) + `litert-community/Kokoro-G2P-en-US` (`dp_g2p_litert.tflite`) via Google AI Edge LiteRT-LM / MediaPipe Tasks, configuring persistent OpenCL/QNN shader caching (`--cache_dir`) and a **5-minute idle VRAM eviction timer** so Android `lmkd` never terminates the background service.
  * **Secondary Multi-Engine & Zero-Shot Cloning (`SherpaOnnxEngine`)**: Supports **Supertonic 3**, **Pocket TTS** (5-second zero-shot cloning via `synthesizeCloned`), **ZipVoice**, and **Piper VITS**, automatically resampled to 24kHz.
  * **Fallback / Passthrough Proxy (`ExternalProxyEngine`)**: Routes PURR-processed text to a LAN OpenAI `/v1/audio/speech` endpoint or a secondary Android TTS engine while keeping `MIKASTOP` silences and 24kHz post-DSP active.
* **🧬 THE P.U.R.R. MIDDLEWARE PIPELINE (`PurrTextProcessor` + `PurrSentimentScorer` + `PurrDspProcessor`)**:
  * **MIKASTOP Deterministic Silence Injection**: Splits ellipses (`...`), em-dashes (`—`), `[pause:500ms]`, sentences, and breath commas into `MIKASTOP` chunk boundaries and injects exact zero-filled 24kHz PCM silence buffers instead of letting neural models hallucinate on punctuation trails.
  * **Action vs. Dialogue Splitter**: Separates `*action blocks*` from `"dialogue"` to strip stage directions, narrate actions softer/slower, or dual-voice route dialogue to a secondary Character Voice ID.
  * **Slang, Honorifics & Organic Stutters**: Expands ~100 texting slang tokens (`omg`, `lol`, `fr`, `wdym`), anime honorifics (`-san`, `-chan`, `-senpai`, `nya~`), custom regex overrides, and stutters (`w-what` → `wuh-what`) with strict `"mika"` immunity.
  * **Sentiment Prosody & 24kHz Post-DSP**: Live `joy`/`love`/`anger`/`sadness`/`flustered` scoring modulates chunk `speakingRate` and pitch, followed by Biquad Warmth/Presence EQ, Schroeder room reverb, and peak normalization.
