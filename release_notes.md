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

