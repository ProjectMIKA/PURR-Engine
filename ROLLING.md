# ⏳ ROLLING — PURR-Engine
updated: 2026-12-08 01:4x · task: PAUSED (slow wifi) — resume the over-generation chase tomorrow

## ⏳ NOW
v2.12.01-beta shipped (calibrated stop). Master's device verdict: closer + a REAL GIGGLE (model is rich)
but STATIC during playback + still hallucinating words. Diagnosis: ARM int8 cliffs — static=decoder path,
junk=lm_main backbone. Official 6L int8 is CLEAN on the same phone → int8 CAN work on ARM.
PLAN APPROVED (Phase-3 CU pre-authorized): P1 hybrid fp32-audio-path bundle → P2 conditional fp32 studio /
calibrated static quant → P3 THE REAL FIX: 6L depth-distill of her 24L into the official architecture with
the EOS head TRAINED on her corpus (~92MB, faster, wifi-friendly download).
PAUSED BY MASTER: slow wifi — 290MB ship up/down + ~1.5GB distill upload would take forever. Continue tomorrow.
DONE TONIGHT: lm_flow fp32 exported (parity ✓), dec3000 fp32 ready, 5.0GB /tmp work RESCUED to
~/mika-voice-build-cache/ (venv+torch, teacher safetensors, graphs, AAR, echo_ab, bundle, logs), A/B logs
committed to docs/mika-voice/logs/, detailed HANDOFF Session #7 written.

## ▶ NEXT (tomorrow, in order)
1. **PHASE 1 FINISH**: copy cache bundle → swap lm_flow_fp32/flow_lm_flow.onnx + dec3000/mimi_decoder.onnx
   (fp32 CONTENT, keep filenames) → `24_echo_ab.py --steps 4 --audition` (baseline docs/mika-voice/logs/
   ab_fix_ns4.log) → repack (~290MB) → background upload → ship **v2.12.02-beta** (vc72 / 2.12.02 / TV 11 /
   PurrModels + PurrMikaModuleTest re-pin).
2. **PHASE 3 PREP**: 26_distill_6l launcher + args (student english_2026-04.yaml [6L], teacher via
   distill_teacher_config=english_2026-04_24l.yaml + distill_teacher_weights=mika_lite_24l.safetensors) +
   EOS-unfreeze env patch in builders.py attach_distillation. **colab-engine skill FIRST** → free CPU session
   → inventory Drive (finetune-era files? skip upload) → else background chunked upload overnight.
3. **DISTILL GPU** (~1-2h): export fp32 → hardened int8 (eos floor + dec_seq 3000 for the student too) →
   package → download ~92MB → gate → Master's ears → beta or graduate **stable 2.13**.

## 🧭 ANCHORS
- cache: ~/mika-voice-build-cache/ (venv, mika_lite_24l.safetensors, lm_main_fp32, dec3000, lm_flow_fp32,
  pocket-tts, aar, tokenizer.json, echo_ab/{venv,official,mika/lite_bundle_v2111}, logs)
- repo evidence: docs/mika-voice/logs/{ab_fix_ns4,ab_fix_ns5,ab3,ab_ns5}.log · HANDOFF Session #7 = full playbook
- releases: v2.12.01-beta LIVE (tar sha 4b91b455…9211e) · latest stable v2.11.2 · next stable target 2.13
- scripts: 20 (--dec_seq/--only/--tokenizer), 21 (EOS floor exclusions), 24 (--audition), 25 (tokenless convert)
- skills: purr-native-engine (SANDBOX + EOS FLOOR + CLEAN AUDIO PATH scars) · purr-release (numbering law)

## ⚡ CONTEXT
est-since-compact: context fresh tomorrow · boundary: READY (nothing in flight, resume doc self-sufficient)

## ✅ DONE (max 8, newest first)
- [01:4x] HANDOFF #7 + ROLLING resume stub + A/B logs committed; cache rescue verified 5.0GB
- [01:3x] 5.0GB /tmp → ~/mika-voice-build-cache rsync (no wifi)
- [01:2x] lm_flow fp32 export PASS (38MB) — hybrid bundle one assembly step away
- [00:5x] v2.12.01-beta shipped + verified (latest stable still v2.11.2)
- [00:4x] device verdict in: static + junk remain; giggle confirmed; decorum: pause for wifi
