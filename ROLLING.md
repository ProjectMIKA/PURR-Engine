# ⏳ ROLLING — PURR-Engine
updated: 2026-12-23 · task: ⏸️ LANE 1 SHELVED (home wifi) · LANE 2: v2.12.04-beta PUBLISHED (tag-CI 51508168192) · other: v2.12.03-beta device gate (Master)

## ⏸️ SHELVED LANE (resume on home wifi): MIKA // LITE phonon 13.3M retrain — v2.1 redo
- v2 round INVALID: v4 inversion targets garbage @300 steps (610/1000 train items) → r2000 gibberish (default AND no prompt). Root cause + local replays: out/inv_v4test · scars: MIKA-Lab/purr-mika-phonon-ft/README.md §Scars 2026-12-22 · full record HANDOFF §SESSION 2026-12-22 #12.
- v2.1: patch invert_dataset.py (steps v4 ~700-900 / v3 300-400 + decode-all + Whisper QC gate + retry/drop) → upload wavs ~320MB → invert+QC → ft 2500 b16 lr1e-5 --voice default → finisher run3/ → self_stop (~2-3 CU, balance 402.28) → audition + unseen-text gate → Master ears → ONNX export (8-frame loop, kv 6/latent 32/voice 512) + kyutai selective quant → spec sub_mika_lite_phonon13 → LITE chip off COMING SOON.
- OHANA: wavs upload = corpus_v3 242MB + corpus_v4_raw 77MB → allow ONLY on SSID `Ohana`; any other SSID = ask. (Hubbell_Public right now.)
- ARTIFACTS: MIKA-Lab/purr-mika-phonon-ft/out/ (data_v2, rungs_v2/ckpt-2000, inv_v4test, diag_v2, listen_v2) · ~/Downloads/mika-voice/{corpus_v3,corpus_v4_raw} · /tmp/m13/* · whisper venv ~/mika-voice-build-cache/venv · HF internals ProjectMIKA/mika-phonon-ft-internals run1/ run2/ (both INVALID) · commits MIKA-Lab 93b70f0+f118765, PURR 792cd49.
- housekeeping: HF token "Mika Phanon Model" leaked in chat logs — REVOKE after ship.

## ▶ LANE 2 (2026-12-23): v2.12.04-beta PUBLISHED — tag-CI attaching APK (run 51508168192)
- Master asks shipped in-place: PACING dial 0.70–1.45 → 0.50..2.50 (UI + transport clamp + 9 MangaDub coerces) · PurrProfile += narratorPitch/dialogueRateMultiplier/dialoguePitch/dialogueVolumeMultiplier (neutral defaults, serialization-safe) · scorer routes narrator mix (ACTION + SOFT narration — dead branch woken) vs dialogue mix · TtsForgeScreen: DualVoiceMixerSection (2 collapsible NARRATOR/DIALOGUE mixers, PACING/PITCH/VOLUME each + per-lane RESET) replaces shared split section · SimpleSliderRow deleted · vc73→74, versionName 2.12.04 · scorer tests updated + 4 new · purr-native-engine skill § synced.
- SHIPPED 2e4b492 (beta pushed · prerelease v2.12.04-beta @sha · tag pushed · verify_project PASSED · tutorial v13 + 2 cards · notes prepended). NEXT: confirm tag-CI green + APK asset attached → Master device audition.

## ▶ OTHER LANE: PURR v2.12.03-beta — Master device gate pending (since Dec 18)
- vc73 APK live (CI 3/3 green · tag prerelease · APK attached) → ROM-17 drawer → SUB-17B/17C/17D GET ENGINE → 13M/6.8M voices + 4.5M built-ins → LITE chip COMING SOON.
- then: Phase 2 MULTILINGUAL 40M (invoke colab-engine first; gated repos need HF auth; self-export selective-quant WER-gated; 10 lang subs) · graduate 2.13 (merge beta→main, vc74) · SKILL_MAP audit (next due ~42).

## 🅿️ PARKED
- mannerism injection middleware — design docs/mika-voice/mannerism_injection_notes.md; build AFTER voice ships · 27_selective_quantize.py fallback only · PRIME promotion (Qwen3 0.6B ICL clone = on-device safety net) · 24L fp32 studio bundle retire-or-keep · Qwen lane P0/P1 (§7 rulings) · xn-ptts QNN eval · Gemini research brief · GachaSwipe §60B dev OAuth.

## 🧭 ANCHORS
- lab MIKA-Lab/purr-mika-phonon-ft/ (README = contract cheatsheet + scars + rerun) · spike lab MIKA-Lab/purr-phonon-small/ (pins out/sha_pins.txt) · distill recipe docs/mika-voice/colab/{26_distill_6l.py,mika_distill_6l.yaml} · qwen study docs/audit/qwen3-tts-perf-port-study.md.
- PURR files (line numbers in HANDOFF #11): PurrModels.kt · OnnxRuntimeEngine.kt · ModelCatalogTab.kt · TtsBackendRouter.kt · PurrHeavyEnginesTest.kt.

## ✅ DONE (newest first)
- [2026-12-23 #13] v2.12.04-beta PUBLISHED (2e4b492 · prerelease · CI 51508168192) — per-voice mix + 0.5x–2.5x dial
- [2026-12-22 #12] v2 round invalid → root cause v4 inversion targets · QC-gate scar law · shelved for home wifi
- [2026-12-18 #11b] v2.12.03-beta SHIPPED (d95fca5 · prerelease · CI 3/3 · APK 134.77MB · vc73 TV12) — awaiting device gate
- [2026-12-17 #11] Phonon small tiers SUB-17B/C/D + LITE COMING SOON
- [2026-12-13 #10] device gate failed → kyutai selective-quant doctrine
- [2026-12-12 #9e] v2.12.02-beta SHIPPED (13b7210 · vc72)

## ⚡ CONTEXT
⏸️ SHELVED 2026-12-22 (Master: "continue on home wifi") · nothing in flight · 0 colab sessions · artifacts local + pushed · boundary: READY
