# ⏳ ROLLING — PURR-Engine
updated: 2026-12-13 · task: PAUSED after device-gate FAIL on v2.12.02-beta — root cause FOUND, fix planned · full anatomy: HANDOFF #10 (top of HANDOFF.md)

## ⏳ NOW
v2.12.02-beta (vc72 · 6L distill rung-5000 · 88.6MB) SHIPPED → MASTER DEVICE GATE FAILED: "sounds like her but pure gibberish" = lm_main backbone emits garbage codes on ARM only (timbre path intact). x86 gate was genuinely green (7/7 · p7 7.15s · parity rtol 1e-4 · EOS floor float).
ROOT CAUSE FOUND in our vendored clone: kyutai's quantization doctrine = SELECTIVE int8 — `pocket_tts/quantization.py` RECOMMENDED_CONFIG {"attention","ffn"} only · flow_net + Mimi decoder stay fp32 · WER-gated (scripts/evaluate_quantization.py). OUR 21 blanket ORT-dynamic-int8'd the ENTIRE flow_lm_main graph (4000-bin lookup table + text embeddings + all projections) — x86-lucky, ARM-fatal. The official bundle is device-clean BECAUSE of the selective strategy.
COLAB TORN DOWN (sessions empty ✓) · all artifacts LOCAL · no Colab needed for the fix.

## ▶ NEXT (resume in order)
1. `27_selective_quantize.py`: enumerate flow_lm_main.onnx nodes → int8 ONLY attn+ffn matmuls (lookup/embeddings/EOS/projections fp32) — reuse 21 machinery + kyutai group doctrine.
2. Rebuild rung-5000 bundle (decoder stays int8 this round — one variable) → x86 gate `24_echo_ab 7/7` + Whisper WER spot-check.
3. v2.12.03-beta (vc73 · versionName 2.12.03 · TV stays 11 · LITE re-pin new sha) → tag-first → Master DEL/GET/test.
4. Clean → graduate 2.13 (merge beta→main · vc74 · re-pin stable · releases/latest flips). Still bad → decoder→fp32 (doctrine) → lm_main-fp32 diagnostic → PRIME safety net.
5. Optional parallel: Gemini research — csukuangfj/pocket-tts-onnx-export quantization approach + sherpa/ORT ARM node quirks (non-blocking; recipe already in hand).

## 🧭 ANCHORS
- artifacts: ~/mika-voice-build-cache/distill/{checkpoint_0000[2500..10000].pt ×4 · rung5000.safetensors · onnx_rung5000 · bundle_rung5000 · ship tar 88.6MB sha 1a4644e3 · progress.jsonl · args.yaml}
- listen packs: ~/Downloads/mika-voice/echo_ab_rung{2500,5000,7500,10000}/index.html · trainer samples ~/Downloads/mika-voice/distill_harvest/samples (18)
- pocket-tts clone @ e6d97d44: ~/mika-voice-build-cache/pocket-tts (quantization.py + evaluate_quantization.py = the doctrine)
- release: v2.12.02-beta live (APK + tar · releases/latest = v2.11.2) · logs: /tmp/{export20,quant21,gate24,ladder}.log
- distill recipe: docs/mika-voice/colab/{26_distill_6l.py, mika_distill_6l.yaml} · qwen study (parked): docs/audit/qwen3-tts-perf-port-study.md

## ✅ DONE (max 8, newest first)
- [2026-12-13 #10] device gate FAILED → kyutai selective-quant doctrine found · handoffs written · session paused clean
- [2026-12-12 #9e] v2.12.02-beta SHIPPED (release + APK + tar · vc72 · TV11 · verify PASSED · 13b7210)
- [2026-12-12 #9d] ladder gated (rung 5000 wins p7 7.15s) · 4 listen packs · 13 tar-path fixed
- [2026-12-12 #9c] distill 60k DONE (~22 CU) · teardown verified · 4 ckpts harvested
- [2026-12-12 #9b] distill launched green (HF teacher shortcut · chunked corpus · sharding+deps walls cleared)
- [2026-12-12 #9] qwen perf study verified + committed (license defect + scope caveat)
- [2026-12-08 #8] EOS head isolated as root cause · distill package built (26 + yaml)
- [2026-12-08 #7/#6] hybrid verdict DO NOT SHIP · calibrated stop shipped as v2.12.01

## 🅿️ PARKED (48h)
- PRIME promotion decision if pocket-LITE needs more rounds (Qwen3 0.6B ICL clone = working MIKA voice on device TODAY)
- 24L fp32 studio bundle retire-or-keep (superseded by the distill)
- Qwen lane P0/P1 (docs/audit/qwen3-tts-perf-port-study.md) — awaits Master §7 rulings
- Gemini research brief dispatch (optional · non-blocking)
- GachaSwipe §60B: dev OAuth client type fix (separate lane)

## ⚡ CONTEXT
fresh session expected · boundary: READY (nothing in flight · colab torn down · all artifacts local · handoffs current)
