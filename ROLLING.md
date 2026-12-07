# ⏳ ROLLING — PURR-Engine
updated: 2026-12-06 21:55 · task: Session C2 — diagnose why MIKA // LITE plays static/gibberish on device, fix, re-ship v2.11.1

## ⏳ NOW
SHE SPEAKS ✅ (FINAL2_bos_int8_sherpa.wav approved by Master's ears: "sounds good, cut off at the end"). Chain of root causes FIXED tonight: (1) exporter silent-load of wrong model → ported exporter w/ weight gate; (2) A/B used bria (OOD ref) → now mika_ref_lite.wav from raw GitHub + REAL transcript; (3) sherpa feeds [voice,text] with NO bos_before_voice while training/lib always had it → BOS now baked into encoder graph; (4) cut-off = sherpa eos fires at logit>-4.0 vs trainer -1.0 → eos_logit shifted -3.0 in graph (shipping calibration).
RUNNING NOW: 20 re-export (eos shift) → 21 re-quant → 13 package (NEW SHA) → re-stage mika24l_i8 → 15 A/B → download render → Master's ears.

## ▶ NEXT
1. 15 A/B render → Master's ears (expect full sentence, no cutoff)
2. v2.11.1 RELEASE (after ears): PurrModels.kt — NEW SHA (from 13) + URL v2.11.1 (same filename) + MIKA_LITE_REF_TRANSCRIPT = "Welcome back, Master. The deck is warm and I missed you." used by LITE profile ONLY (Prime/Max keep 06b line) + comment/size fixes (tar ≈242MB not 97MB); version 2.11.1 / code 68; TUTORIAL_VERSION 7 + WHATS_NEW; npm test; commit scripts 13/15/20/21/23 + ROLLING/HANDOFF fold; purr-native-engine SKILL.md Session 9 scar block; tag + gh release (asset same filename + APK via CI); verify colab sessions EMPTY (teardown)
3. fp32 studio tar: re-run 13 --fp32 too (v2.11.0 shipped one) — decide at release
4. SHELVED (documented): depth_distill 6L student (cfg baked, ~92MB, full speed) as future upgrade

## 🧭 ANCHORS
- VM: mika-cpu2 (LIVE, free CPU) · safetensors /content/mika_lite_24l.safetensors · graphs /content/mika_onnx_current
- staged bundle: /content/mika_b/mika24l_i8 (int8 main/flow/decoder + fp32 encoder w/ BOS)
- sherpa contract (read 2026-12-07): offline-tts-pocket-impl.h — 2 conditioning passes (voice then text, empty seq [1,0,32]), NaN first latent, eos>-4.0, frames_after_eos 3, states via graph out_states (IO-driven, shape-adaptive)
- local renders: ~/Downloads/mika-voice/v2111_ab/ (cfg20=ceiling, FINAL2_bos=sherpa-approved)
- old stale tar local: sherpa-…-int8.tar.bz2 sha 4d804e3e… (PRE-BOS — do not ship)
- Master-approved transcript: "Welcome back, Master. The deck is warm and I missed you." (warm_default_101 take, NOT the 06b "queue is empty" line)

## PORT SPEC (for 20_export_flow_current.py — all facts verified)
- ROOT CAUSE: export_flow_lm.py loads TTSModel.load_model(DEFAULT_VARIANT=6-layer production!) then
  `tts.load_state_dict(our_safetensors, strict=False)` inside try/except that SWALLOWS errors →
  our 24L split-layout keys hit a SIZE MISMATCH (speaker_proj 1024x512 vs our 1024x32, mimi.downsample)
  → whole load dies silently → graphs traced from the default/partial model = gibberish with valid shapes.
- PROVEN HEALTHY PATH: current lib + config override (16_diag_lib.py pattern): copy
  pocket_tts/config/english_2026-04_24l.yaml, rewrite weights_path/tokenizer_path to local files,
  TTSModel.load_model(config=that_yaml) → rendered rms .11 ✓. USE THIS to build the model.
- CURRENT API DELTAS (kyutai main today): attention classes live in pocket_tts/modules/attention.py
  (`StreamingMultiheadAttention`, `complete_kv(cache, offset, k, v)`); transformer block in
  transformer.py (`StreamingTransformerLayer`, split layout 8 keys/layer, ctor takes rope/context/
  num_kv_heads). state dict per layer: offset long[B] + cache [2,B,T,H,D] (offset replaces old `step`).
  OLD exporter imports `modules.transformer.StreamingMultiheadAttention` + `modules.mimi_transformer.*`
  (module renamed — MimiStreamingMultiheadAttention location must be re-resolved in current tree).
- IO CONTRACT to reproduce (from official graphs, MUST match names+order):
  lm_main: in sequence[1,seq,32], text_embeddings[1,text_len,1024], state_0..N → out conditioning[1,1024],
  eos_logit[1,1], out_state_0..N. lm_flow: c[batch,1024],s,t,x[batch,32] → flow_dir[.,32].
  encoder: audio[1,1,len]→latents; decoder: latent[1,seq,32]+states→audio_frame; conditioner:
  token_ids[1,seq]→embeddings[1,seq,1024]. opset 14, dynamo=False.
- STATE-COUNT RISK: official = 6 layers x 3 states (20 in/out). Our 24L → 24 x 2 = 48 pairs? (old 3
  vs new 2 per layer). sherpa runner may be IO-driven (then fine) or hardcoded (then distill 6L).
  TEST with 15_diag_runtime.py right after export.

## 🧭 ANCHORS
- VM: mika-cpu2 (LIVE) · libs: /content/pocket-tts (current) · exporter: /content/pocket-tts-onnx-export (OLD, vendored pocket_tts)
- our safetensors: /content/mika_lite_24l.safetensors (1,344,315,200) · ckpt: /content/run_v2/checkpoint_00001500.pt
- diag wavs: /content/diag/{official,mika,lib_mika}.wav · logs: /content/{lib_diag,keys2,probes}.log
- exporter scripts read locally: /tmp/exp_flow.py (268 lines, the bug at lines 202-214)
- current modules locally: /tmp/cur_attention.py, /tmp/cur_transformer.py
- local scripts: docs/mika-voice/colab/{15_diag_runtime,16_diag_lib,17_diag_weights,18_diag_keys2,19_diag_probes}.py

## 🧭 ANCHORS (cont.)
- local safetensors: none local — VM only (rebuilt via 12_export_rung.py; needs HF_TOKEN + ckpt)
- bundles: ~/Downloads/mika-voice/lite_bundle/{int8 96,955,088 sha 7764edc0…, fp32}
- release asset URL in spec: releases/download/v2.11.0/sherpa-…-int8.tar.bz2 (v2.11.1 must reuse SAME filename)
- patch: PurrModels.kt sub_mika_lite_24l expectedSha256 (line ~2630)
- exporter: github csukuangfj/pocket-tts-onnx-export (vendored lib! PYTHONPATH order)
- parity renders (pytorch, rung 1500): ~/Downloads/mika-voice/lite_bundle/pt_p{1,2,3}_*.wav
- HF tokens: read/write via --env only (never on disk)
- v2.11.0 tag = 3f59550 · skill: purr-native-engine v2.11.0 section

## 💭 PARKED
- TTL 48h: publish the fixed bundle ALSO to HF? (hf:// config works app-side later)
- (RESOLVED — suspects cleared by 15-19: root cause = exporter silent-load of wrong model, see PORT SPEC)

## ⚠ GATES / BLOCKERS
- Nothing blocking. User impact contained: Master is the only tester; no revert needed (his call).
- DONE WHEN: numeric parity pt-vs-onnx + Master's ears approve + v2.11.1 asset swapped

## ✅ DONE (max 8, newest first)
- [21:52] global rule Rules/rolling-state.md + skill ~/.cline/skills/rolling-state ✓
- [21:50] v2.11.0 shipped (APK + int8/fp32 tars), CI green ×2, skill v2.11.0 filed
- [21:45] Master reports LITE = static/gibberish on device (weights fine per ladder listens → export path suspect)

## ⚡ CONTEXT
est-since-compact: ~10k tok post-compact · boundary: no (ACT — porting exporter)
