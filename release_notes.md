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

