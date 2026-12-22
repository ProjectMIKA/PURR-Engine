# ⏳ ROLLING — PURR-Engine
updated: 2026-12-22 · task: ⚠️ v2 round INVALID — listen pack revealed r2000 garbage; ROOT CAUSE FOUND: v4 short-clip inversion targets broken (300 steps not enough) → retrain needs re-invert+QC gate (~2-3 CU, ask pending)

## ▶ ACTIVE LANE (2026-12-21): MIKA // LITE phonon 13.3M — BREADTH round (public-release grade)
- LAB: `MIKA-Lab/purr-mika-phonon-ft/` @ cfa33a4 (scripts + corpus_v4 draft + README). HF internals: `ProjectMIKA/mika-phonon-ft-internals` → run1/ all 12 rungs (chip-conditioned — INVALID for ship, kept as record).
- NIGHT RUN (2026-12-20/21): inversion 497 clips (amp fp16 0.27s/step T4) → ft 3000 steps 42min → upload → self_stop VM (balance 408.49, 0 sessions). Logs /tmp/ft_chip.log; all rungs in out/rungs locally.
- DIAGNOSIS: (1) **chip mika.bin is OOD for 13.3M speaker codec** — base+chip = garbage (voice_diag.py). Conditioning must be DEFAULT voice (`default-voice.safetensors`) or catalog voice. (2) **Stage 0 breadth probe** (`breadth_probe.py`/`breadth_eval.py`, 8 unseen lines, default voice): Whisper word acc base 0.934 → r500 0.832 → r1500 0.659 → r3000 0.673 → the chip-conditioned finetune NARROWED (loops). Public release needs breadth + unseen-text gate.
- DATA GAP: v3 corpus = 449 lines ALL 120-200 chars (ZERO short lines). corpus_v4 draft (556 new, validated): chat_short 209 (2-8 words) · general_sweep 251 (everyday English) · numbers_names_tech 96 (spelled numbers, names, tech vocab). 0 digits, 0 dupes. Render via 01b_generate_qwen_tts.py --lines with sacred MIKA_PROMPT verbatim. Plus free v2 corpus (108 paragraphs) as extra data.
- BIG RENDER DONE (2026-12-21): corpus_v4_all 610/610 rendered 4004.6s on T4 mika-render4 -> ~/Downloads/mika-voice/corpus_v4_raw/ (+ .tar, 79.8MB) -> VM stopped, balance 406.41 (~1.87 CU total render). Local QC: 610 wavs 24kHz, dur 0.56-7.92s med 2.64; bucket f0 medians sane (excited 364 > flustered 338 > rest ~265-279); naive outlier scan unreliable (autocorr quantization) -> whisper word-match QC running (~25min). WHISPER QC DONE (2026-12-21): body 556 mean word acc 0.936 median 1.000, 0 empty; 6 fails re-rendered+verified (Smooth/I knew it!/Ship it!/Slow down!/But what if?/Ugh fine), originals in corpus_v4_bad/; mannerisms 0.698 (ASR-expected); f0 by bucket sane (excited 364 > flustered 338 > rest ~265-279); balance 406.20, VM stopped. NEXT: watch v2 round -> audition ladder + unseen-text gate -> Master ears.
- V2 ROUND RESULT (2026-12-22 02:00Z): chain finished, 26 files uploaded to internals `run2/`, `[ft] done`, eval_loss 1.228→1.156, VM stopped (balance 402.28). **AUDITION FAILED**: r2000 default-voice = gibberish (voice_diag: base+default PERFECT, ft+default "I must admit, I am not a faint person…", no-prompt also garbage). Weights load fine; deltas normal-scale → not a collapse.
- **ROOT CAUSE (proven 2026-12-22 02:40)**: v4 inversion targets are GARBAGE. Replayed the VM recipe (invert_codec 300 steps lr .08) on 3 v4 clips: "On it, Master." → recon "night at the" (no_speech .52) ❌ · "Right away, Master." → "Yet we fought last time by nature." ❌ · "I knew it!" → "I know it." ok-ish. +600 more steps (900 total): wd002 → **"Right away, master." PERFECT** ✅; wd001 → "Oh, that's her!" (better, still off); 1500 steps made wd001 worse ("okay.") → some clips are inversion-hard. v3 targets @300 steps were validated OK-ish earlier (warm170). 610/1000 train items were v4 → model learned ~half-garbage → broken. eval_loss "looked fine" because valid had same corruption. **Never again: inversion MUST have a decode+Whisper QC gate.**
- V2.1 REDO PLAN (awaiting Master): invert v4 @~700-900 steps + v3 @300-400 → decode-all + Whisper QC on T4 (install whisper, GPU) → retry failures (multi-restart/+steps) → drop chronic fails → finetune 2500 steps --voice default → finisher → self_stop (~2-3 CU). Wavs re-upload = v3 242MB + v4 77MB ≈ 320MB → **OHANA: ask** (SSID Hubbell_Public). Local test artifacts: out/inv_v4test/ (recons + logs), out/diag_v2/ (voice_diag), out/listen_v2/r2000/ + r2000_noprompt/ (garbage evidence).
- V2 ROUND FIRING (2026-12-21 ~23:05Z): T4 session mika-ftv2 (gpu-t4-s-usw4a0-2fly67ini9s12). dataset out/data_v2 (v3_* 497 + v4_* 610, train 1000 / valid 107, 77.9k frames); VM 1107 wavs + default-voice.safetensors + transformers 5.27.0+accelerate. CHAIN: invert (300 steps batch8 amp) -> stage2_runner_v2 (ft --voice default, 2500 steps b16 ckpt/250 lr1e-5 -> /content/runs/v2) -> remote_finisher_v2 (run2/ -> internals, REMOTE_FINISH.json) -> self_stop. Launch cell pipe-blocked but chain runs serially; watch over REST. Local watcher /tmp/poll_v2.log. Inversion ~2.0s/clip (short v4!). ETA ~1.5h total.
- MANNERISM TEST RENDER DONE (2026-12-21, 0.15 CU, VM stopped, balance 408.34): 54/54 lines rendered by Qwen VoiceDesign on T4 (5min) -> lab out/mannerisms/ (wavs + manifest + asr.txt + summary.txt + index.html listen pack). Whisper: Mmm/PURR/Hm heard fine; Nyaa->"Yeah/Nyonya", Mrrp->"Nipper/Merrell", Mrow->"Well/Roo", Grrr->"GIRR" (expected ASR confusion on interjections; 2 Mrrp lines garble). MASTER VERDICT (2026-12-21): Nyaa/Mrow/Mmm/Prrr/Hmph = GOOD; Mrrp/Mrr = CUT (cannot emit) -> 7 lines re-anchored (Mrow/Hmph/Mmm/Nyaa/Grr), mannerisms_fix.tsv re-rendered 7/7 (0.06 CU, VM stopped, balance 408.28; listen pack out/mannerisms_fix/index.html). Pitch variation across renders = Qwen sampling, kept (f0-outlier QC pass planned at full render).
- ▶ NEXT (v2.1 round): (a) Master blesses re-upload (~320MB wavs on Hubbell_Public — OHANA ask) + T4 spend (~2-3 CU); (b) patch invert_dataset.py: steps schedule (v4 ~700-900 / v3 300-400) + decode-all + Whisper QC gate + retry (restart/+steps) + drop chronic fails; (c) re-fire chain → audit rung → unseen-text gate; (d) Master ears → export ONNX + selective quant → PURR spec sub_mika_lite_phonon13.
- CU: balance 402.28 (2026-12-22). v2.1 est: invert+QC ~1.5h T4 ≈ 1.3 CU + train ~43min ≈ 0.9 CU → ~2-3 CU.

## ⏳ NOW (old lane — v2.12.03-beta)
- Phase 0 spike DONE (`MIKA-Lab/purr-phonon-small`): 4/4 ONNX bundles speak on the SAME 8-frame loop. KV heads 31M=8 / 13.3M=6 / 6.8M=4 / 4.5M=4 — read from the graph. 4.5M voice = ONE index float (stubs: harper=0 tilly=1(default) sterling=2 marlowe=3 reuben=4 brooklyn=5 freya=6 russell=7 toby=8). 16 shared voice .bins sha-identical 31M↔13M↔6.8M. eos 4.0 + framesAfterEos 1/3 + num_flow_steps 1 CONFIRMED in upstream generation_config. ~6–10x RT on laptop CPU. Seed-deterministic.
- Phase 1 CODE (on disk, UNCOMMITTED): PurrModels — phonon13_/phonon68_ (16 each via phononSmallFamilyVoices) + phonon45_ (9) voices (requiredSubCartridgeId) · specs sub_phonon_13m (SUB-17B, 29MB) / sub_phonon_68m (SUB-17C, 23MB) / sub_phonon_45m (SUB-17D, 29MB) w/ pinned sha256 + phononSharedVoiceAssets(repoBase). OnnxRuntimeEngine — phononSpecForVoice/phononMountLabel, ensurePhononLoadedLocked(spec), graph-read kvHeadCount + phononVoiceDim, 45M index-voice path (PHONON45_VOICE_FILES), prefix dispatch, phononActiveSpec. ModelCatalogTab header/guide, TtsBackendRouter labels, PurrHeavyEnginesTest new test.
- Phase 3 CODE (on disk): MikaTierChips — MIKA // LITE = amber COMING SOON (no GET ENGINE; DEL if old bundle installed; note "Phonon 13M retrain in progress").
- NOTICE §6 GRADIUM PHONON (31M Apache-2.0 · small tiers CC BY-NC 4.0 + monetization boundary) · README hub line · skills purr-tts-engine §8 + purr-native-engine v2.13 appended.
- verify_project.py PASSED (92 balanced Kotlin, 83 SHA bundles).

## ▶ NEXT (in order)
1. WATCH CI runs (branch 50229193538 · tag 50229282379 + 50229287210) → green = compile gate + unit tests passed; tag run attaches `PURR-Engine_V2.12.03_Android.apk` to the v2.12.03-beta release. Red → fix-forward on beta → re-run. THEN Master device gate: install vc73 APK → ROM-17 drawer → SUB-17B/17C/17D GET ENGINE → voices + 4.5M built-ins → LITE chip shows COMING SOON.
2. Phase 2 MULTILINGUAL (Colab free CPU; invoke colab-engine FIRST): gated:auto 40m-<lang> repos need HF auth → selective-quant ONNX export (fp32 mimi + q4/selective-int8 lm, WER-gated) → voices safetensors→.bin + voices.jsonl → host public HF → 10 per-language subs under ROM-17 + language-gate wiring.
3. Phase 4 graduation: version bump 2.13 (vc74) · full-cycle RELEASE_NOTES · merge beta→main · tag-first + APK attach → Master device gate (13M voices · 6.8M · 4.5M index voices · one multilingual).
4. SKILL_MAP audit log entry (next audit due ~42 skills).

## 🅿️ PARKED (48h+)
- 27_selective_quantize.py (pocket-6L ARM int8 fix) — fallback only; LITE retrain rides Phonon 13M (Master: training later).
- ~~Mika retrain on Phonon 13M~~ → ACTIVE LANE 2026-12-20 (above).
- **MANNERISM INJECTION (parked, design DONE 2026-12-21)**: TTS middleware silently injects trained catgirl words (Nyaa/Mrrp/Mmm...) into the synthesis copy (rate-limited, seeded, MIKA-voice-gated) — see docs/mika-voice/mannerism_injection_notes.md · build AFTER the voice ships.
- xn-ptts runtime evaluation (QNN NPU; also runs pocket checkpoints) — research.
- PRIME promotion decision · 24L fp32 studio bundle retire-or-keep · Qwen lane P0/P1 · GachaSwipe §60B.

## 🧭 ANCHORS
- spike lab: MIKA-Lab/purr-phonon-small/{scripts,models,out}; README = contract table + rerun cmds; pins out/sha_pins.txt (13.3m 740137cd data / 665d9f28 onnx / a3030a0d mimi; 6.8m 4ffe0b7b / c2cd98fc; 4.5m 7ae3b6fa / 448056cc / 102ffca0; tok13/68 79bc603c, tok45 36bc375e).
- PURR files: PurrModels.kt (voices ~2140+, helper 2648, specs 3170–3259), OnnxRuntimeEngine.kt (consts 79–99, 45map 120–132, ensure 1567+, synth 1640–1910), ModelCatalogTab.kt (1132/1284, LITE 1767+/1810/1944), TtsBackendRouter.kt (516–519), PurrHeavyEnginesTest.kt (~434).
- release: v2.12.02-beta live (APK + tar · releases/latest = v2.11.2) · logs: /tmp/{export20,quant21,gate24,ladder}.log
- distill recipe: docs/mika-voice/colab/{26_distill_6l.py, mika_distill_6l.yaml} · qwen study (parked): docs/audit/qwen3-tts-perf-port-study.md

## ✅ DONE (max 8, newest first)
- [2026-12-18 #11b] v2.12.03-beta SHIPPED: commit d95fca5 · tag v2.12.03-beta · prerelease live · CI 3/3 GREEN (50229193538 branch 6m49s · tag 50229282379 + 50229287210) · APK 134.77MB attached · releases/latest stays v2.11.2 · vc73 · TV12 · awaiting device gate
- [2026-12-17 #11] Phonon small tiers: spike 4/4 speak · SUB-17B/C/D code + voices + pins · LITE COMING SOON · NOTICE/README/skills · verify PASSED (uncommitted)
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
this session heavy (audition-fail autopsy → v4 inversion root cause → local replay tests) · nothing in flight · colab torn down (0 sessions) · boundary: READY
