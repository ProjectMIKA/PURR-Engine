# ⏳ ROLLING — PURR-Engine
updated: 2026-12-08 00:5x · task: v2.12.01-beta — THE CALIBRATED STOP (shipping)

## ⏳ NOW
ROOT CAUSE of over-generation FOUND + FIXED (F1+F2): sherpa's C++ GenerationConfig defaults
`num_steps=5` while EVERY approved render ran 4; EOS decision is trajectory-fragile (desktop ns4 vs
ns5 swings p1 3.2s-4.5s) and the stop Gemm was int8-quantized (ARM/x86 kernel drift at the -4.0
threshold). Impl proven IDENTICAL 1.13.8 vs 2.0.3 (780 lines); Kotlin GenerationConfig HAS
numSteps + extra map (javap-confirmed from the AAR).
FIXES SHIPPED IN CODE: app pins POCKET_NUM_STEPS=4 + temperature 0.7 + max_frames safety ceiling;
21_quantize excludes /out_eos/Gemm (fp32 floor; ORT fusion renames — all 3 stage names listed).
GATE: ns4 7/7 clean (audition p7 6.20s), ns5 7/7 render (p1 wobble only). Tar 242MB sha 4b91b455…9211e.
versionCode 71 / versionName 2.12.01 / TV 10 / WHATS_NEW THE_CALIBRATED_STOP / PurrModels re-pinned.
CORRECTED NUMBERING (Master): betas=current-stable minor, graduate +1; this series 2.12.XX -> stable 2.13;
2.11 burnt by legacy patches. Doctrine updated: skill + README + PurrUpdateChecker KDoc + tests.

## ▶ NEXT
1. Beta CI green -> create v2.12.01-beta (prerelease, --target 019a720) + upload tar -> tag CI attaches APK
2. Verify releases/latest STAYS v2.11.2 · deliver: install over old, DEL LITE, GET ENGINE, audition line
3. Confirm -> GRADUATE: merge beta->main, versionName 2.13 / versionCode 72, re-attach tar to stable, TV 11
4. Then: 18M finetune cycle (pre-authorized) + optional EOS-head calibration (Phase G)

## 🧭 ANCHORS
- commit 019a720 (beta) · A/B: /tmp/echo_ab/ab_fix_ns4.log (7/7) + ab_fix_ns5.log (diag)
- tar: /tmp/mika_export/sherpa-onnx-pocket-tts-mika24l-int8.tar.bz2 (sha 4b91b455…)
- AAR ground truth: /tmp/mika_export/aar/{classes.jar, impl_1138.h, impl_203.h}
- bundle staging: /tmp/echo_ab/mika/lite_bundle_v2111 (+ _prevlm, _old1000 backups)
- renders: /tmp/echo_ab_ns4_fix/ (keep; 7 lines both bundles)

## ⚡ CONTEXT
est-since-compact: ~40k tok · boundary: no (release in flight)

## ✅ DONE (max 8, newest first)
- [00:4x] ship edits done; committed 019a720; pushed beta; CI in flight
- [00:3x] gate ns4 7/7 PASS + ns5 diagnostic; tar repacked sha 4b91b455
- [00:2x] fp32 EOS floor verified in int8 graph (weight FLOAT, MatMul+Add path)
- [00:1x] lm_main re-export + exclusion scar (Gemm fusion renames) solved
- [00:0x] AAR javap: numSteps field EXISTS; impl identical across versions
- [23:5x] ns4-vs-ns5 desktop matrix proved EOS trajectory sensitivity
- earlier: v2.11.01-beta shipped (capacity fix, 7/7 then)
