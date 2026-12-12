# ⏳ ROLLING — PURR-Engine

## 🚀 NOW (2026-12-12 #9b) — MIKA 6L DISTILL RUNNING ON COLAB
- Session `mika-distill` L4 LIVE (2.4 CU/h) · training ~1.96 it/s · ckpt+valid every 2500 (~21 min/rung) · 60k cap w/ early-stop.
- VM layout: /content/{pocket-tts@e6d97d44 · mika_lite_24l.safetensors (HF dl sha 4393e996 OK) · mika_corpus/qc/wavs (500) · mika_tts/data/*.jsonl · 26_distill_6l.py · mika_distill_6l.yaml}
- Walls cleared: gated kyutai repo → model_overrides weights_path → teacher file (mimi-only extract, builders.py:178) · sharding → loader_procs 1 + num_bucket_batches 1 + batch 32 · deps → jiwer/whisper-normalizer/utmos-pytorch · wire → HF+chunked 10MB×20 (sha 76f66345 OK).
- POLL: echo 'import io; s=io.open("/content/train.log").read(); print(s[-1500:])' | colab exec -s mika-distill
- NEXT: early-stop on ladder → export chosen rung LOCALLY (25 → 20 --dec_seq 3000 → 21 EOS floor → package) → 24_echo_ab gate → Master ears → 2.12.02-beta or graduate 2.13. TEARDOWN LAW: colab stop + sessions empty.

updated: 2026-12-08 21:1x · task: NETWORK DOWN — hybrid verdict captured, DISTILL PACKAGE READY to run

## ⏳ NOW
*** ROOT CAUSE FINALLY ISOLATED ***: hybrid fp32 gate proved the over-generation is IN THE MODEL —
her EOS head (frozen-from-pretrained through the v2 finetune) is miscalibrated on multi-sentence text
(fp32: audition 13.66s vs int8 6.20s vs official 5.33s). int8 layers were randomly masking it = the
whack-a-mole. Hybrid = DO NOT SHIP (cached for reference). Phase 3 is THE fix: 6L depth-distill with
EOS trained on her corpus (eos_loss_weight 0.1 + PURR_TRAIN_EOS=1).
NETWORK DOWN all session (DNS/ping/gh fail; NM limited) → no pushes, no Colab, no uploads. Local-only day.
BUILT TODAY: 26_distill_6l.py (launcher + idempotent EOS-unfreeze patch) + mika_distill_6l.yaml
(student 6L / teacher 24L, d_model 1024 BOTH verified; CLI python -m training.train; 60k steps cap).
RESCUED: hybrid bundle + gate log → ~/mika-voice-build-cache (now 5.5GB). Commits LOCAL, push DEFERRED.

## ▶ NEXT (network back, in order)
1. `git push origin beta` (check `curl -sI https://api.github.com` first).
2. colab-engine skill → free CPU session → Drive inventory (skip uploads if finetune-era files live) →
   else background-upload teacher 1.3GB + corpus 195MB + jsonls 844KB + 26 script/yaml (tiny).
3. GPU: `python 26_distill_6l.py --repo /content/pocket-tts --config /content/mika_distill_6l.yaml
   --steps 60000` (~1-2h; OOM → batch 32/16). CU pre-authorized.
4. Export chain student: 25_convert_rung_local → 20 --only all --dec_seq 3000 → 21 (EOS floor, verify
   FLOAT) → package 13-style → gate `24_echo_ab.py --steps 4 --audition` (p7 < ~7s) + multi-sentence set.
5. Master device → ship 2.12.02-beta or graduate stable **2.13** (vc72, versionName 2.13, TV 11).

## 🧭 ANCHORS
- distill pkg: docs/mika-voice/colab/{26_distill_6l.py, mika_distill_6l.yaml} · HANDOFF #8 = full recipe
- evidence: docs/mika-voice/logs/{ab_hybrid_ns4.log (verdict), ab_fix_ns4.log (int8 baseline), ab_fix_ns5.log}
- cache: ~/mika-voice-build-cache/ (5.5GB: venv, teacher, graphs, hybrid bundle, echo_ab, pocket-tts clone, aar)
- live: v2.12.01-beta (tar sha 4b91b455…9211e) · latest stable v2.11.2 · target stable 2.13
- scripts: 20/21/24/25/26 + variants · skills: purr-native-engine scars · purr-release numbering law

## 🅿️ PARKED (48h)
- [2026-12-12] Qwen3-TTS perf port study — **DOC SHIPPED + SECOND-PASS VERIFIED** → `docs/audit/qwen3-tts-perf-port-study.md`
  (committed / HANDOFF #9). Top pick unchanged = P1 reference-conditioning cache; build order §8: P0 parity harness → P1 cache →
  P2 streaming → P3 decoder placement → P4 oryon-1 tuning → P5/P6 gated. BLOCKED ON MASTER §7 rulings: (a) HTP spike yes/no
  (their fixed build covers only 0.6B HTP ICL today), (b) license ledger: upstream predict-woo is UNLICENSED → algorithm-port
  only, never fork source; Hexagon SDK/QAIRT = the one new NOTICE item, (c) parity gate in CI? Qwen lane — NOT the
  pocket-tts distill in ▶ NEXT above.

## ⚡ CONTEXT
est-since-compact: ~35k tok · boundary: READY (nothing in flight; everything cached/committed locally)


## ✅ DONE (max 8, newest first)
- [2026-12-12 #9] Qwen3-TTS perf study SECOND-PASS VERIFIED + committed (license defect + scope caveat folded in; HANDOFF #9)
- [2026-12-12 #9b] Mika distill LAUNCHED + green: HF teacher shortcut + chunked corpus (10MB x 20 sha OK) + 3 config walls cleared (deps · sharding · gated weights → teacher mimi)
- [21:1x] HANDOFF #8 + ROLLING written; distill package (26 + yaml) committed LOCAL; push deferred (net down)
- [21:0x] hybrid bundle + gate log rescued to cache (5.5GB total)
- [20:5x] hybrid gate verdict: p7 13.66s vs 6.20s → EOS head = root; DO NOT SHIP hybrid
- [20:4x] network diagnosed DOWN (DNS/ping/NM limited; gh fails)
- [20:3x] hybrid bundle assembled (fp32 decoder+flow) → gate run
- [01:4x] (prev night) cache rescue 5.0GB, HANDOFF #7, logs committed
