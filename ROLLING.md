# ⏳ ROLLING — PURR-Engine
updated: 2026-12-07 06:50 · task: (idle — v2.11.1 shipped, awaiting Master's device verdict)

## ⏳ NOW
v2.11.1 SHIPPED ✅. Release live: tag v2.11.1 = 4311c64, main CI 47762878825 GREEN (8m3s), tag CI 47764265081 GREEN (9m32s). Assets: PURR-Engine_V2.11.1_Android.apk (134,757,363 B) + sherpa-onnx-pocket-tts-mika24l-int8.tar.bz2 (242,223,410 B, sha cab0aab8…c681e0 — runtime A/B + Master's ears PASS). releases/latest = v2.11.1, draft=false. VM mika-cpu2 STOPPED — 'No active sessions'.

## ▶ NEXT
1. Master installs v2.11.1 APK → TTS bay → MIKA-1 drawer → LITE chip → GET ENGINE (242MB) → USE NOW → listen. EXPECTED: her voice, full sentences, no static, no cutoff.
2. If device sounds wrong: pull ROLLING history via HANDOFF Session 2026-12-07 #3 + skill Session 9 scars; the whole export chain is scripted (20→21→13→15) and the sherpa contract is documented.
3. Optional backlog: fp32 studio tar (reproducible: 13_package_lite.py --env MIKA_PKG_FP32=1; Colab download API 500s >242MB — split or retry); depth_distill 6L student (cfg baked, ~92MB, full speed — future upgrade, needs CU ask).

## 🧭 ANCHORS
- local artifacts: ~/Downloads/mika-voice/v2111_ab/ (int8 tar = ship file; renders incl. FINAL3_eos_shifted.wav)
- scripts: docs/mika-voice/colab/{13,15,20,21,23}_*.py (all committed 4311c64)
- sherpa contract: offline-tts-pocket-impl.h — [voice],[text] passes, no BOS, eos>-4.0, states via out_states

## ⚡ CONTEXT
est-since-compact: ~15k tok · boundary: READY

## ✅ DONE (max 8, newest first)
- [06:50] VM torn down (No active sessions) · release verified latest/draft=false
- [06:44] int8 tar uploaded + tag CI APK attached → release COMPLETE
- [06:35] v2.11.1 tag + release created; main CI GREEN 8m3s; tag CI GREEN 9m32s
- [06:19] Kotlin/notes/skill/HANDOFF commit 4311c64 pushed (verify_project PASSED)
- [06:07] final bundle built: 242.2MB sha cab0aab8… — BOS + EOS-calibrated, A/B + ears PASS
- [05:5x] EOS calibration (-3.0 shift) + BOS-baked encoder + OOD-reference fix
- [05:3x] sherpa C++ contract read → missing bos_before_voice identified as ONNX-only root cause
- [04:5x] ported exporter (weight gate) + reference fix; bria-OOD discovery
