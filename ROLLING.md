# ⏳ ROLLING — PURR-Engine

## 🚀 NOW (2026-12-12 #9d) — LADDER GATED · FOUR LISTEN PACKS READY · RUNG-5000 TAR BUILT · AWAITING MASTER EARS
- Gate (p7_audition/p5_long): r2500 8.49/5.03 · r5000 **7.15/4.75 BEST** · r7500 8.62/5.80 · r10000 11.10/6.15 (drift returns) · official 5.66/7.51. Valid curve: r2500 0.1237 best · monotone overfit to 0.1461 @60k (lr 4e-4 hot for 449 lines).
- LISTEN: ~/Downloads/mika-voice/echo_ab_rung[2500|5000|7500|10000]/index.html (+ trainer samples in distill_harvest/samples).
- RUNG-5000 SHIP TAR built (13 tar-path fix landed): distill/sherpa-onnx-pocket-tts-mika24l-int8.tar.bz2 · 88.6MB · sha256 1a4644e312cda06dfcb2f8ba9618df18f2d60499e36ea0636380a5693ba11101
- RECOMMENDATION: rung 5000 (gate best · valid near-best · p2/p4 sane). Master listens → verdict.
- NEXT (Phase C on verdict): vc72 · versionName 2.12.02 · TV 11 · PurrModels LITE re-pin (URL+sha) · PurrMikaModuleTest re-pin · purr-release tag-first (APK + 88.6MB tar) OR graduate 2.13 per Master. FALLBACK (all fail): gentle rerun lr ~1e-4 ckpt_freq 500 30k (~9-11 CU on word). Qwen lane P0/P1 parked on §7 rulings.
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
- [2026-12-12 #9d] Ladder gated (r5000 wins p7 7.15s) · 4 listen packs · rung-5000 tar 88.6MB sha 1a4644e3 · 13 tar-path fixed
- [2026-12-12 #9c] Distill 60k DONE (valid curve → rung 2500 best) · teardown verified · 4 ckpts harvested · ladder gate running
- [2026-12-12 #9b] Mika distill LAUNCHED + green: HF teacher shortcut + chunked corpus (10MB x 20 sha OK) + 3 config walls cleared (deps · sharding · gated weights → teacher mimi)
- [21:1x] HANDOFF #8 + ROLLING written; distill package (26 + yaml) committed LOCAL; push deferred (net down)
- [21:0x] hybrid bundle + gate log rescued to cache (5.5GB total)
- [20:5x] hybrid gate verdict: p7 13.66s vs 6.20s → EOS head = root; DO NOT SHIP hybrid
- [20:4x] network diagnosed DOWN (DNS/ping/NM limited; gh fails)
- [20:3x] hybrid bundle assembled (fp32 decoder+flow) → gate run
- [01:4x] (prev night) cache rescue 5.0GB, HANDOFF #7, logs committed
