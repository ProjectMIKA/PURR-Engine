# ⏳ ROLLING — PURR-Engine
updated: 2026-12-08 04:4x · task: Session E — Track B DONE (beta channel), Track A in progress (decoder 3000 export)

## ⏳ NOW
TRACK B SHIPPED TO MAIN+BETA ✅ — CI GREEN both branches (main 9m47s / beta 6m52s, runs 47985232471/47985238299).
Beta doctrine live: PurrUpdateChecker.isBetaVersion (3 dot-parts=beta), beta-aware toasts in TtsForgeViewModel, 4 new unit tests, CI triggers on beta branch, README channels table, purr-release skill section, `beta` branch created+pushed.
TRACK A (decoder capacity 3000) — env building: /tmp/mika_export/ (venv + kyutai-labs/pocket-tts clone + tokenizer.json public mirror 240K). torch CPU installing (slow wheel).
Key unlock: NO gated HF token needed — mimi codec weights ride INSIDE trained/model.safetensors (trainer export writes flow_lm.*+mimi.*); gateway = 25_convert_rung_local.py (weights_path override).

## ▶ NEXT
1. torch ready → pip install rest (safetensors pydantic sentencepiece tokenizers huggingface_hub einops scipy onnx onnxruntime ...)
2. `25_convert_rung_local.py --args run_v2/extract/args.yaml --ckpt checkpoint_00001500.pt --mimi-weights trained/model.safetensors --out /tmp/mika_export/mika_lite_24l.safetensors`
3. `20_export_flow_current.py --only decoder --dec_seq 3000 --tokenizer /tmp/mika_export/tokenizer.json` → `21_quantize_current.py <dir>`
4. Swap decoder.int8.onnx into /tmp/echo_ab/mika/lite_bundle_v2111 → repack tar (top dir = lite_bundle_v2111) → re-run 24_echo_ab.py — p1–p6 MUST all pass (FAIL=STOP)
5. Track C: versionCode 70, versionName 2.11.01, TUTORIAL_VERSION bump, PurrModels URL→beta prerelease asset, verify_project, tag v2.11.01-beta (prerelease, create-release-first), CI attach, Master device test.

## 🧭 ANCHORS
- CI green runs: 47985232471 (main) / 47985238299 (beta) · watchdog: gh run list
- export env: /tmp/mika_export/{venv,pocket-tts,tokenizer.json} · logs pip_torch.log
- bundle staging: /tmp/echo_ab/mika/lite_bundle_v2111 (12 files, decoder.int8.onnx 16.7MB) · A/B: 24_echo_ab.py
- app pin: PurrModels.kt LITE entry (URL+sha) — Track C re-pin target
- Skill scars: purr-native-engine "DECODER CAPACITY LAW" + purr-release "BETA CHANNEL DOCTRINE"

## ⚡ CONTEXT
est-since-compact: ~30k tok · boundary: no (mid-Track-A, torch installing)

## ✅ DONE (max 8, newest first)
- [04:2x] Track B CI green on main+beta (beta branch exists remotely)
- [04:0x] Track B 9 files committed 4fbf8cb + pushed; beta branch created
- [03:5x] 20/21/25 scripts patched: --dec_seq/--only/--tokenizer + skip-missing + tokenless convert
- [03:4x] tokenless path PROVEN viable (mimi in trained/model.safetensors; public tokenizer mirror 307)
- [03:2x] recon: update checker exists (releases/latest, manual-only); versionCode 69/2.11.2; single CI workflow
- [02:0x] Step 2 A/B rerun: official 6/6 clean, mika24l FAILED past ~5s (decoder Expand throw) — capacity law confirmed
