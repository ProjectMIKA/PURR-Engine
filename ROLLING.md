# ⏳ ROLLING — PURR-Engine
updated: 2026-12-07 20:0x · task: Session E steps 1-2 (official-research verdict → decoder DEFECT found)

## ⏳ NOW
STEP 2 desktop A/B DONE (24_echo_ab.py, local venv, sha-verified tars) → **KEY FINDING: our decoder graph THROWS past ~62 latent frames (~5.0 s)** —
`Expand '/decoder_transformer/.../self_attn/Expand' invalid expand shape`; boundary bracketed: 38f OK / 55f OK / ~63f+ FAIL (24L bundle crashed at p5_long, official 6L rendered 6/6 clean).
Caught with official research (kyutai finetune.yaml = we matched it; official DEFAULT English = 6L, ours = 24L big variant; kyutai ships depth_distill.yaml; issue #345 = community Android-validated ONNX pipeline).
ROOT CAUSE (proven from lib source): current pocket_tts attention KV cache = `torch.full((2,B,sequence_length,H,D))`, offset += 16 inner (200 Hz) steps per decoder call;
`--seq_len 1000` (export default) ⇒ capacity = 62.5 latent frames = 5.0 s/sentence; new lib's mask build THROWS on overflow (old lib clamped silently — why the official 1000-cap decoder never crashed).
⇒ **the 18M finetune ALONE cannot fix the device crash — the exporter must re-export the decoder with a bigger capacity first.**

## ▶ NEXT (revised order after 1-2)
1. Finish listen pack (ab2.log → ~/Downloads/mika-voice/echo_ab/index.html) → Master ears (official zero-shot vs her 24L on the 6 ladder lines).
2. THE FIX (Session E proper): patch 20_export_flow_current.py → `--dec_seq` (decoder-only capacity, e.g. 4000 inner = 20 s; lm stays 1000 latent frames) + `--only decoder`; re-export decoder (CPU venv + cloned kyutai lib, or free Colab CPU); re-quantize (21), swap decoder.int8.onnx into bundle, repack, re-run 24_echo_ab.py — p5/p6 MUST pass.
3. Master device test (CLN-01 official engine, Step 1 checklist) + suspect re-check: v2.11.2 "crash while playing" = THIS decoder throw on >5 s sentences (NNAPI fixed separately).
4. THEN the 18M finetune decision (CU PRE-AUTHORIZED) — with the fixed exporter.

## 🧭 ANCHORS
- A/B harness: docs/mika-voice/colab/24_echo_ab.py · venv /tmp/echo_ab/venv (sherpa_onnx 2.0.3 + onnxruntime 1.32.0)
- tars: /tmp/echo_ab/{official,mika} (sha f4da7c7b… / cab0aab8… verified) · renders: ~/Downloads/mika-voice/echo_ab/
- contract note: current lib attention KV (2,B,T,H,D) vs official decoder states (2,B,H,1000,D) — layout differs but C++ passes states opaquely; CAPACITY is the killer
- CLN-01 (official int8 engine) pin LIVE-matches GitHub digest — Step 1 needs ZERO app changes.

## ⚡ CONTEXT
est-since-compact: ~45k tok · boundary: no (mid-session, fix pending)

## ✅ DONE (max 8, newest first)
- [20:0x] Step 2 render #2 running (harness hardened: per-line try/except + FAIL rows)
- [19:5x] decoder capacity boundary bracketed; root cause proven from lib source
- [19:4x] bundles staged digest-verified; venv + A/B harness built; first run exposed decoder defect (official 6/6 clean)
- [19:3x] research verdict: training followed official recipe; 24L backbone = aggressive pick; official 6L default; depth_distill + community ONNX pipeline exist
- [15:56] release verified: latest=v2.11.2 draft=false, 1 asset (APK)
- [15:53] tag CI GREEN, APK attached → v2.11.2 COMPLETE
