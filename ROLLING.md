# ⏳ ROLLING — PURR-Engine
updated: 2026-12-08 05:2x · task: Session E — v2.11.01 BETA shipping (decoder fix proven, release in flight)

## ⏳ NOW
DECODER FIX PROVEN + SHIPPED TO PRERELEASE. Tokenless local chain worked end-to-end:
25_convert_rung_local (ckpt1500 -> safetensors, mimi from trained/model.safetensors) -> 20 --only decoder --dec_seq 3000 -> 21 int8 -> swap -> repack 231MB sha 0fb99c4c…6cf1.
**A/B GATE PASS 6/6** (ab3.log): p4 3.79s, p5_long 6.70s, p6 5.38s — the old 5.0s Expand-throw wall is DEAD.
Release v2.11.01-beta CREATED (prerelease:true, target b3be7f9, tar uploaded) · `releases/latest` still v2.11.2 ✓ · tag CI run 4799186… IN FLIGHT (APK attach pending).
Beta CI on branch green 9m38s (47990582325) after re-pinning PurrMikaModuleTest to new sha + beta URL assertion.

## ▶ NEXT
1. Tag CI green -> `gh release view v2.11.01-beta` must show APK + tar (2 assets). Then deliver to Master: DEL old LITE -> GET ENGINE -> LONG SENTENCE device test.
2. Graduate on Master's confirm: merge beta->main, versionName 2.12 + versionCode 71, re-pin URL to stable release asset, TUTORIAL_VERSION 10, stable release flow.
3. THEN the 18M finetune cycle (CU pre-authorized) with the fixed exporter.

## 🧭 ANCHORS
- prerelease: https://github.com/ProjectMIKA/PURR-Engine/releases/tag/v2.11.01-beta (tar + APK pending)
- export env: /tmp/mika_export ({venv,pocket-tts,tokenizer.json,mika_lite_24l.safetensors,dec3000/,tar})
- A/B: /tmp/echo_ab/ab3.log + ~/Downloads/mika-voice/echo_ab/index.html (fresh listen pack, 6/6 mika lines)
- bundle staging: /tmp/echo_ab/mika/lite_bundle_v2111 (+ _old1000 backup)
- app pins: PurrModels LITE sha 0fb99c4c + v2.11.01-beta URL; versionCode 70 / 2.11.01; TV 9
- skills: purr-native-engine DECODER CAPACITY LAW · purr-release BETA CHANNEL DOCTRINE

## ⚡ CONTEXT
est-since-compact: ~55k tok · boundary: no (tag CI in flight)

## ✅ DONE (max 8, newest first)
- [05:1x] prerelease v2.11.01-beta created + engine tar uploaded; releases/latest untouched (v2.11.2)
- [05:0x] beta CI green 9m38s (47990582325) — LITE test re-pinned, +URL assertion
- [04:5x] v2.11.01 commit 3ad67b9: versionCode 70/2.11.01, TV 9, WHATS_NEW card, engine sha+URL, notes
- [04:4x] A/B GATE PASS 6/6 with dec_seq 3000 (p5_long 6.70s); tar repacked 231MB sha 0fb99c4c
- [04:3x] decoder-only export + parity (56 states/57 outs, rtol 1e-4), int8 16.73MB, capacity [2,1,3000,8,64] verified
- [04:2x] tokenless conversion PROVEN: ckpt1500 step 1500 -> 1.3GB safetensors (mimi from trainer export)
- [04:1x] Track B CI green both branches; beta branch live
