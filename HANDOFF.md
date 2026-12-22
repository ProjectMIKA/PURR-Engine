## SESSION 2026-12-22 #12 - MIKA // LITE PHONON 13.3M RETRAIN: v2 ROUND INVALID — ROOT CAUSE = v4 INVERSION TARGETS — SHELVED FOR HOME WIFI

- **GOAL**: full-finetune `gradium/phonon-13.3m-en` on MIKA's corpus (v3 + v4, DEFAULT-voice conditioning) → public MIKA // LITE voice in PURR-Engine → export to the 8-frame ONNX loop contract → graduate the LITE chip from COMING SOON.
- **CODEC TRUTH (proven Dec 20)**: 13.3M is `flow_type: drifting`; latent space = **phonon-mimi** (`gradium/phonon-mimi`, public decoder) — **no public encoder** → training targets built by DECODER INVERSION (`scripts/invert_dataset.py`: multi-scale log-mel + STFT, T4 ~0.27s/step amp). eustlb/pocket codec proven WRONG (silence). Drifting objective ported from kyutai `samplers.py::Drifting` (temp 10 learned, num_neg 64, normalize_force=batch).
- **RUN 1 (chip-conditioned) = INVALID**: forged `mika.bin` is OOD for the 13.3M speaker codec; base+chip = garbage. 12 rungs kept in HF internals `run1/` as record (out/rungs locally: rung 3000 only). Lesson: conditioning must be the DEFAULT voice (`default-voice.safetensors` from the gradium repo).
- **STAGE 0 BREADTH PROBE** (`breadth_probe.py`/`breadth_eval.py`, 8 unseen lines, default voice): whisper word acc base 0.934 → r500 0.832 → r1500 0.659 → r3000 0.673 → the chip-conditioned run NARROWED. Public release needs breadth + unseen-text gate.
- **CORPUS v4 DONE (Dec 21)**: 610 clips rendered (chat_short 209 · general_sweep 251 · numbers_names_tech 96 · mannerisms 54), QC body acc 0.936 mean / 1.000 median, 6 failures re-rendered, durations 0.56–7.92s, f0 medians sane. Mannerism verdict (Master's ears): Nyaa · Mrow · Mmm · Prrr · Hmph · Grrr · Nya IN; Mrrp/Mrr CUT → 7 lines re-anchored + re-rendered. PURR design note parked: `docs/mika-voice/mannerism_injection_notes.md`.
- **RUN 2 (v2, DEFAULT voice) FIRED Dec 21 ~23:05Z → COMPLETE Dec 22 ~02:00Z** (T4 session mika-ftv2): dataset `out/data_v2` (v3_* 497 + v4_* 610 → train 1000 / valid 107, 77.9k frames) → inversion 1107 clips (300 steps batch8 amp) → finetune 2500 steps b16 lr1e-5 `--voice default --voice-file default-voice.safetensors`, ckpt/250 → remote finisher uploaded 26 files to internals **`run2/`** (rungs 250..2500, final, logs, REMOTE_FINISH.json) → VM self-stopped. Balance 402.28, 0 sessions. eval_loss 1.228→1.156.
- **AUDITION FAILED (Dec 22 02:00Z)**: `checkpoint-2000` (local `out/rungs_v2/checkpoint-2000/`, 53MB + copied generation_config.json) = GIBBERISH with default voice AND with `--voice none` (`out/listen_v2/r2000*/`, voice_diag `out/diag_v2/`: base+default PERFECT, ft+default "I must admit, I am not a faint person…"). Weights LOAD fine (`from_pretrained` aliases flow_lm.flow_net→flow_head, verified `torch.equal`; only drift_objective.temp unexpected); weight deltas vs base normal-scale 1–7% (not a collapse); loss trace smooth, no NaN. **Loss curves did NOT flag it** — valid set had the same corruption.
- **ROOT CAUSE (proven Dec 22 02:40, local replays `out/inv_v4test/`)**: the v4 inversion targets are GARBAGE at 300 steps. Same recipe (invert_codec 300 steps lr .08) on 3 v4 clips: "Right away, Master." → "Yet we fought last time by nature." ❌ · "On it, Master." → "night at the" (no_speech .52) ❌ · "I knew it!" → "I know it." ok-ish. **+600 more steps (900 total) → wd002 "Right away, master." PERFECT ✅**; wd001 → "Oh, that's her!" (still off); 1500 steps made wd001 WORSE ("okay.") → some clips are inversion-hard. 610/1000 train items were v4 → the model learned ~half-garbage. v3 targets @300 steps had been validated OK-ish earlier (warm170).
- **SCAR LAW (README §Scars 2026-12-22)**: EVERY inversion output must pass a **decode + Whisper QC gate** (word accuracy vs source text; compare body words — interjections always misspell). Failures → retry (more steps / fresh restart); chronic fails → drop. Budget anchors: v4 (0.6–8s shorts) ~700–900 steps; v3 (8–18s) 300–400. Pick targets by whisper, not by loss.



- **v2.1 REDO PLAN (QUEUED — resume on HOME WIFI)**: (1) patch `invert_dataset.py`: per-bucket steps (v4 ~700–900 / v3 300–400) + decode-all + Whisper QC on T4 (install whisper, GPU) + retry/drop; (2) re-fire chain: wavs upload → invert+QC → finetune 2500 steps b16 lr1e-5 `--voice default` save-steps 250 → remote finisher upload to internals (`run3/`) → self_stop; (3) audit a rung + unseen-text gate; (4) Master ears → ONNX export to the PURR 8-frame KV loop contract (kv heads 6, latent 32, voice 512), kyutai-doctrine selective quant (int8 attn+ffn only, WER-gated), x86 A/B gate 7/7 → PURR spec `sub_mika_lite_phonon13` + pinned shas + voice chip → LITE chip off COMING SOON → GET ENGINE → release + device gate.
- **WHY SHELVED**: Master 2026-12-22 — "shelve this for now… we will continue on home wifi". **OHANA: the wavs re-upload is ~320MB (corpus_v3 242MB + corpus_v4_raw 77MB) → ONLY on SSID `Ohana` (current SSID Hubbell_Public → rule would ask; Master's ruling = wait for home wifi, no per-job ask needed).** T4 spend est ~2–3 CU (balance 402.28).
- **ARTIFACTS (local, gitignored in the lab)**: `MIKA-Lab/purr-mika-phonon-ft/out/` — `data_v2/` (train/valid), `rungs_v2/checkpoint-2000`, `inv_v4test/` (replays + recons + logs), `diag_v2/` (voice_diag wavs + asr), `listen_v2/r2000/` + `r2000_noprompt/` (garbage evidence), `prompts_audition_v2.tsv`, `breadth/`. Corpus: `~/Downloads/mika-voice/{corpus_v3, corpus_v4_raw, corpus_v4_raw.tar 79.8MB}`. Voice/tokenizer: `/tmp/m13/{config,processor_config,generation_config}.json + default-voice.safetensors`. Whisper ear: `~/mika-voice-build-cache/venv/bin/python scripts/asr.py`.
- **COMMITS/PUSHES (all pushed)**: MIKA-Lab `93b70f0` (README scar) + `f118765` (audition.py `--voice default`); PURR-Engine `792cd49` (ROLLING). HF internals repo `ProjectMIKA/mika-phonon-ft-internals` → `run1/` (invalid) + `run2/` (invalid, 26 files).
- **OPEN HOUSEKEEPING**: PURR `v2.12.03-beta` device gate pending since Dec 18 · HF fine-grained token ("Mika Phanon Model") leaked in chat logs — REVOKE after ship.
- **STATUS**: SHELVED 2026-12-22 — resume = ROLLING §ACTIVE LANE → v2.1 redo plan, on home wifi.

## SESSION 2026-12-17 #11 - PHONON SMALL TIERS (SUB-17B/C/D) + MIKA LITE COMING SOON - IMPLEMENTED ON DISK (uncommitted; verify PASSED)

- **MASTER'S ORDER**: "implement ALL the new Phonon models into PURR as sub modules - even the 45m - also multilingual" + "put a coming soon badge on Mika Lite while we work on the retraining" (training LATER, on the new Phonon engines).
- **PHASE 0 SPIKE (MIKA-Lab/purr-phonon-small)**: Gradium Dec-15 small models, onnx-community ONNX exports are UNGATED. All four bundles speak on the SAME 8-frame loop via a python clone of our engine (scripts/synth.py; out/listen.html A/B pack):
  · KV heads 31M=8 · 13.3M=6 · 6.8M=4 · 4.5M=4 (6 KV layers, audio 32, voice 512; hidden 512/384/256)
  · 4.5M voice = ONE float index (audio_prompt_latents [1,1,1]); stubs 4-byte f32: harper=0 tilly=1(default) sterling=2 marlowe=3 reuben=4 brooklyn=5 freya=6 russell=7 toby=8
  · 13.3M/6.8M vendor the SAME 16 voice .bins as 31M (sha-identical); phonon-voices catalog 165 voices Apache-2.0, one 1x512x125 f32 tensor for every size
  · upstream generation_config CONFIRMS our laws: eos 4.0, framesAfterEos 1 / short 3 (<=4 words), num_flow_steps 1 (one-call flow head in-graph)
  · timing (laptop CPU): 31M 4.7x RT · 13.3M 8.4x · 6.8M 9x · 4.5M 10.7x; same seed -> byte-identical wav
- **PHASE 1 CODE (on disk, UNCOMMITTED)**: PurrModels phonon13_/phonon68_/phonon45_ voices (requiredSubCartridgeId) + specs sub_phonon_13m (SUB-17B, 29MB) / sub_phonon_68m (SUB-17C, 23MB) / sub_phonon_45m (SUB-17D, 29MB) w/ pinned sha256 + phononSharedVoiceAssets(repoBase); OnnxRuntimeEngine phononSpecForVoice/phononMountLabel + ensurePhononLoadedLocked(spec) + graph-read kvHeadCount/phononVoiceDim + 45M index-voice path (PHONON45_VOICE_FILES) + phononActiveSpec + prefix dispatch; ModelCatalogTab/TtsBackendRouter labels; PurrHeavyEnginesTest new test.
- **PHASE 3 CODE (on disk)**: MikaTierChips - MIKA // LITE = amber COMING SOON (no GET ENGINE; DEL if old pocket bundle installed; note "Phonon 13M retrain in progress"). Pocket 27_selective_quantize PARKED as fallback.
- **PHASE 4 (partial)**: NOTICE §6 GRADIUM PHONON (31M Apache-2.0; small tiers CC BY-NC 4.0 + monetization boundary; voices Apache-2.0) · README hub line · skills purr-tts-engine §8 + purr-native-engine v2.13.
- **VERIFIED (ran)**: python3 scripts/verify_project.py PASSED (92 balanced Kotlin, 83 SHA bundles → +3 new pinned specs). NOT RUN: Gradle (no local toolchain — CI is the compile gate).
- **SHIPPED AS v2.12.03-beta (2026-12-18)**: commit d95fca5 on `beta` · tag v2.12.03-beta (release created first with `--target <sha> --prerelease`, then annotated tag force-pushed) · prerelease live https://github.com/ProjectMIKA/PURR-Engine/releases/tag/v2.12.03-beta · CI 3/3 GREEN (50229193538 branch 6m49s · tag 50229282379 + 50229287210) · APK `PURR-Engine_V2.12.03_Android.apk` 134.77MB attached · releases/latest stays v2.11.2 · vc73 · versionName 2.12.03 · TV 11→12 + 2 WHATS_NEW cards (PHONON_SMALL_FLEET, MIKA_LITE_COMING_SOON) · RELEASE_NOTES v2.12.03 BETA // The Small Fleet.
- **NEXT**: Master DEVICE GATE on the v2.12.03 APK (ROM-17 drawer → SUB-17B/17C/17D GET ENGINE → 13M/6.8M voices + 4.5M built-ins → LITE chip COMING SOON) · Phase 2 MULTILINGUAL 40M → invoke colab-engine FIRST; upstream gated:auto needs HF auth; NO onnx-community exports → self-export (selective-quant, WER-gated) + voices safetensors→.bin + host HF + 10 per-language subs under ROM-17 · then graduate 2.13 (merge beta→main, vc74).

## SESSION 2026-12-13 #10 - MIKA 6L DISTILL SHIPPED AS v2.12.02-beta -> DEVICE GATE FAILED -> ROOT CAUSE FOUND (kyutai quantization doctrine) - PAUSED for Master's other project

- **PHASE 3 (the model-level fix) RAN AND SHIPPED**: 60k steps (~9.2h L4 = ~22 CU of 577) - teacher pulled from HF `Feedcookiez/mika-pawprint-lite-24l` (byte-identical to mika_lite_24l.safetensors sha256 4393e996 - ZERO teacher upload) - corpus shipped as 20x10MB chunks (sha256 76f66345 verified on VM) - walls cleared: gated kyutai repo bypassed via `model_overrides.weights_path` -> teacher file (trainer extracts ONLY mimi.* when start_from_pretrained=false - builders.py:178) - sharding -> loader_procs 1 + num_bucket_batches 1 + batch 32 - missing dev deps (jiwer/whisper-normalizer/utmos-pytorch) - flaky wire -> chunked+idempotent+retried scripts.
- **VALID CURVE**: peaks at rung 2500 (0.1237) -> monotone overfit to 0.1461 @60k (lr 4e-4 too hot for 449 lines). Ladder gate (p7_audition/p5_long): r2500 8.49/5.03 - **r5000 7.15/4.75 (gate + Master's ears agree - "most Mika")** - r7500 8.62/5.80 - r10000 11.10/6.15. Scars: 13.66s fp32 - official 5.66s.
- **PIPELINE PROVEN END-TO-END (x86)**: 25 -> 20 (5 graphs, parity rtol 1e-4, fingerprint gate "6 flow_lm layers, speaker_proj (1024,32), probes match") -> 21 (EOS floor float VERIFIED) -> 13 bundle (name-match ok) -> 24 A/B 7/7.
- **SHIPPED v2.12.02-beta** (commit 13b7210 - vc72 - TV11 THE_STUDENT - LITE re-pin 89MB sha 1a4644e3 - spec id `sub_mika_lite_24l` kept for state compat): release live with APK + tar; releases/latest stayed v2.11.2; verify_project PASSED (92 Kotlin - 80 SHA bundles).
- **DEVICE GATE FAILED (Master)**: "sounds like her but pure gibberish, not real words" -> timbre path intact; **lm_main backbone emits garbage code sequences on ARM only**.
- **ROOT CAUSE FOUND (in our vendored clone)**: kyutai's doctrine in `pocket_tts/quantization.py` - RECOMMENDED_CONFIG {"attention","ffn"} ONLY; flow_net + Mimi decoder stay FP32; quality WER-gated (`scripts/evaluate_quantization.py`: SNR/PESQ/Whisper per group config). OUR `21_quantize_dynamic` blanket-int8'd the ENTIRE flow_lm_main graph (4000-bin lookup table + text embeddings + all projections) - x86-lucky, ARM-fatal. The OFFICIAL bundle is device-clean BECAUSE of the selective strategy. (The EOS-fp32 floor was necessary but not sufficient - the EOS head reads int8 backbone hidden states.)
- **NEXT SESSION (fix is concrete; ~1-2h + one device round)**: 1) `27_selective_quantize.py` - enumerate flow_lm_main.onnx nodes -> int8 ONLY attn+ffn matmuls (lookup/embeddings/EOS/projections fp32) reusing 21's machinery 2) rebuild rung-5000 bundle (decoder stays int8 this round - one variable) 3) x86 gate 7/7 + Whisper WER spot-check 4) v2.12.03-beta (vc73 - TV stays 11) -> tag-first -> Master DEL/GET/test 5) clean -> graduate 2.13 (vc74) - still bad -> decoder->fp32 (doctrine) -> lm_main-fp32 diagnostic -> PRIME (Qwen3 0.6B ICL clone = working MIKA voice on device TODAY) as safety net throughout.
- **GEMINI (optional - non-blocking)**: clone csukuangfj/pocket-tts-onnx-export -> document the official sherpa tarball's quantization approach; sweep sherpa/ORT ARM node-coverage quirks. NOT the driver - the recipe is in hand.
- **ARTIFACTS (all local)**: ~/mika-voice-build-cache/distill/{checkpoint_0000[2500..10000].pt x4 - rung5000.safetensors - onnx_rung5000 - bundle_rung5000 - ship tar 88.6MB sha 1a4644e3 - progress.jsonl - args.yaml} - listen packs ~/Downloads/mika-voice/echo_ab_rung{2500,5000,7500,10000}/index.html - trainer samples ~/Downloads/mika-voice/distill_harvest/samples (18).
- **COLAB**: session mika-distill STOPPED - `colab sessions` -> No active sessions (teardown law held). No Colab needed for the fix.
- **SCARS**: (1) **bash-heredoc multi-edit python TRUNCATED 6 source files** mid-session (verify_project caught it) -> restored via `git checkout` -> ALL 21 edits redone via the EDITOR TOOL. LAW: editor tool for source edits; never multi-edit piped heredocs. (2) flaky-wire: exec SSL drops + queued retry execs -> idempotent scripts + restart-kernel to flush. (3) `13_package_lite.py` tar path was /content-hardcoded -> now bundle-relative.
- **LANES ELSEWHERE**: Qwen perf study committed (docs/audit/qwen3-tts-perf-port-study.md) - parked on Master section-7 rulings - GachaSwipe 60B dev OAuth client-type fix still blocks the sync round-trip - GachaSwipe shared core untouched (release Step 6 check:sync unaffected).
- **STATUS**: PAUSED 2026-12-13 - Master starting another project. Resume = ROLLING NEXT step 1.



- **Master surfaced two repos**: `Markon101/s25-ultra-compute-lab` (S25 Ultra / Snapdragon 8 Elite research lab, MIT) and
  `Markon101/qwen3-tts.cpp` (`experimental/npu-max` — S25-optimized HTP/OpenCL/CPU fork of CHE3MZ/qwen3-tts.cpp). A prior
  session had already written the study doc UNCOMMITTED; this session re-verified EVERY number against the live repos
  (all matched — §10 of the doc) then committed it with two corrections:
  1. **LICENSE (material)**: the fork's own acknowledgements admit upstream `predict-woo/qwen3-tts.cpp` has **NO
     license**; CHE3MZ's MIT re-publication is shaky for inherited code → **algorithm/measurements import ONLY, never
     fork source** (doc §6 upgraded from engineering preference to legal boundary).
  2. **SCOPE**: on the `src1_spad`-fixed build only 0.6B HTP ICL long-form is verified (probe + e2e + user listening
     pass); plain TTS / 1.7B / OpenCL / server / batch unexercised, no speed comparison → any HTP spike re-runs the
     6-cell parity matrix first. Also confirmed their e2e gate needs `QWEN3_TTS_MAX_VOCODER=1` (invocation-error trap).
- **HEADLINE NUMBERS (theirs, not ours — re-measure before claiming)**: 0.6B HTP **50.40 ms/frame = 1.59× real-time**;
  1.7B HTP 68.14 ms/frame = 1.17× RT; vocoder HTP 398 ms/24f = **4.76× vs CPU / 2.69× vs Adreno OpenCL**, GPU dormant at
  56.9 °C, RSS ~1.25 GB; predictor = **~71 % of generation time**. Top pick unchanged: **P1 reference-conditioning cache**
  (we re-encode ECAPA+Mimi per chunk today — biggest Manga-Dub wall-clock win, bit-identical, zero quality risk).
- **AWAITING MASTER (doc §7)**: (a) HTP spike yes/no; (b) license ledger call (upstream unlicensed → clean-room only;
  Hexagon SDK/QAIRT = the one new NOTICE item); (c) parity gate in CI? Recommended order stays §8: **P0 parity+bench
  harness → P1 cache → P2 streaming → P3 decoder placement → P4 oryon-1 tuning**; P5/P6 only after P0 data + rulings.
- **VERIFIED (ran)**: study claims re-checked against live FORK_AUDIT / NPU_MAX_BACKEND_AUDIT / TOKEN_GENERATION_AUDIT /
  icl-regression REPORT / README / LICENSE (raw fetches); NOTICE re-grepped (LunaVox attribution present — no gap).
- **No code changed**; no GachaSwipe shared-core files touched (release Step 6 `check:sync` unaffected). The pocket-tts
  distill lane (Sessions #6–#8) is UNTOUCHED and remains the ▶ NEXT lane in ROLLING.

## SESSION 2026-12-08 #8 - DAY 2: NETWORK DOWN / HYBRID VERDICT = EOS HEAD IS THE ROOT / DISTILL PACKAGE BUILT (2026-12-08 eve)

- **NETWORK: was DOWN for most of the session** (DNS dead, ping 1.1.1.1 100% loss, NetworkManager
  `connected (site only):limited`, gh failing). Blocked early: uploads, Colab, GitHub ops. The link
  RECOVERED late in the session - **this commit chain (incl. the distill package) IS PUSHED**
  (origin/beta = 93befe2 verified via ls-remote; tree clean). Resume probe for tomorrow:
  `curl -sI https://api.github.com` must print an HTTP line before starting Colab/upload work.
- **HYBRID BUNDLE GATE (decoder+lm_flow FP32): VERDICT = DO NOT SHIP, but diagnostic GOLD.**
  int8 stack (ns4_fix): p1 3.23s, p7_audition 6.20s. Hybrid fp32 audio path: p1 **4.89s**,
  p7_audition **13.66s** (+7.5s of junk!), official 6L 5.33s. Same lm_main+EOS graph in both
  runs -> only the fp32-flow latents differed -> **the over-generation is IN THE MODEL**:
  her EOS head (frozen-from-pretrained through the whole v2 finetune) is mis-calibrated for
  multi-sentence shapes. int8 perturbations were randomly masking/unmasking it - THAT is the
  whack-a-mole, finally explained. Log: docs/mika-voice/logs/ab_hybrid_ns4.log.
  Bundle preserved: `~/mika-voice-build-cache/hybrid/lite_bundle_v2111` (479MB) - cached for
  reference only; do not ship as v2.12.02.
- **STRATEGY (sharpened):** Phase 3 is THE fix - 6L depth-distill with the EOS head TRAINED
  on her corpus. Desktop can now GATE EOS behavior (fp32 path exposes it), so the audition
  line + a multi-sentence stress set join the standard gate (`--audition` already wired).
- **DISTILL PACKAGE BUILT & READY (local):**
  * `docs/mika-voice/colab/mika_distill_6l.yaml` - student `english_2026-04.yaml` (6L,
    d_model 1024), teacher `english_2026-04_24l.yaml` (24L, d_model 1024 - compat VERIFIED,
    mimi 512/2 identical both), teacher weights `mika_lite_24l.safetensors` (flow_lm.* +
    mimi.* in ONE file - tokenless mimi trick), `distill_cfg_coef 2.0` (training-target
    guidance; ONNX export contract UNCHANGED - student runs single-pass at inference),
    `eos_loss_weight 0.1` (THE PURR DELTA), lr 4e-4 cosine / warmup 1000 / batch 64 /
    max_steps 60000 (official parity ~50k on their scale; early-stop on ladder),
    run_dir runs/mika_distill_6l, ckpt every 2500.
  * `docs/mika-voice/colab/26_distill_6l.py` - launcher: idempotent EOS-unfreeze patch
    (builders.py::attach_distillation `disable_grad(flow_lm.out_eos)` -> env-gated by
    PURR_TRAIN_EOS; adds the missing `import os`), sets PURR_TRAIN_EOS=1, optional
    --steps override, runs `python -m training.train <cfg>` (CLI verified from source:
    `assert len(sys.argv)==2`).
- **RESCUE:** hybrid bundle + gate log copied into `~/mika-voice-build-cache/` (now ~5.5GB).
  /tmp originals still present; cache is the source of truth.
- **COLAB RUN RECIPE (when network returns):**
  1. `git push origin beta` (local commits waiting).
  2. Invoke `colab-engine` skill FIRST; free CPU session -> inventory Drive (finetune-era
     files? if yes, skip uploads); upload otherwise: mika_lite_24l.safetensors (1.3GB),
     mika_corpus_v3_qc.zip (195MB) + run_v2_data/*.jsonl (844KB) + 26_distill_6l.py +
     mika_distill_6l.yaml (tiny). Chunked/background for the big two.
  3. GPU runtime -> `python 26_distill_6l.py --repo /content/pocket-tts --config
     /content/mika_distill_6l.yaml --steps 60000` (~1-2h; OOM -> batch 32/16).
  4. Export chosen rung: 25_convert_rung_local (ckpt -> safetensors; mimi-in-teacher trick)
     -> `20 --only all --dec_seq 3000` (CAPACITY LAW for the student's decoder too) ->
     `21_quantize` (EOS floor exclusions - verify FLOAT weights) -> package (13-style).
  5. Gate: `24_echo_ab.py --steps 4 --audition` (7 lines MUST pass, p7 < ~7s) + multi-sentence
     stress -> Master's device -> ship as 2.12.02-beta or graduate stable **2.13**.
- **LIVE STATE:** v2.12.01-beta is the latest live beta (static/junk unresolved - superseded
  by the model-level fix); latest stable v2.11.2. Numbering: betas 2.12.XX -> stable 2.13.


## SESSION 2026-12-08 #7 - PAUSED ON SLOW WIFI: THE OVER-GENERATION CHASE CONTINUES (2026-12-08)

**DEVICE VERDICT on v2.12.01-beta (Master's ears):** closer - good lines, and one **genuinely
realistic giggle** (her corpus contains laughter; the 24L model is rich - this is now a NUMERICS
war, not a modeling war). Remaining symptoms: **terrible static during playback** + **still
hallucinating words**. Diagnosis frame: whack-a-mole = every fix validated on x86 (always clean)
while **ARM int8 keeps finding new cliffs**. Symptom map: static -> decoder path (still int8);
junk words -> lm_main backbone (int8 except the EOS floor). Control: the OFFICIAL 6L int8 bundle
is CLEAN on the same phone via the same app path -> int8 CAN work on ARM; ours must be made
official-grade robust.

**APPROVED PLAN (Master; Phase-3 CU pre-authorized):**
- **Phase 1** - hybrid "clean audio path" bundle: decoder FP32 (41.6 MB, capacity 3000 - DONE)
  + `lm_flow` FP32 (38 MB, parity PASS - DONE) + lm_main int8-with-fp32-EOS + encoder/conditioner
  as-is ~ **290 MB** -> v2.12.02-beta. Assemble + gate + ship still pending (wifi).
- **Phase 2 (conditional)** - full-fp32 studio bundle (~1.6 GB) as device diagnostic + premium
  tier; then calibrated static quantization to compress back if fp32 proves clean on ARM.
  (13_package_lite.py `--fp32` mode exists.)
- **Phase 3 - THE REAL FIX (replaces the 18M plan):** **6L depth-distill** of her 24L into the
  OFFICIAL architecture (~92 MB, faster per frame, device-proven shape) with the **EOS head
  UNFROZEN so it trains on her corpus** (the true once-and-for-all stop signal). Recipe:
  `training/configs/depth_distill.yaml`; student config `pocket_tts/config/english_2026-04.yaml`
  (6L official); teacher = `mika_lite_24l.safetensors` (flow_lm.* + mimi.* in ONE file); corpus =
  `run_v2_data/{train,valid}_aligned.jsonl` + wav zip (`mika_corpus_v3_qc.zip`, 195 MB).
  **The capacity law + EOS floor apply to the student too** (`dec_seq 3000`, `/out_eos` fp32).
  Export -> package -> **~92 MB download home** (wifi-friendly).

**WIFI BLOCKERS (why paused):** ship = 290 MB UP + 290 MB DOWN to the phone; distill = ~1.5 GB UP
(1.3 GB teacher + 195 MB corpus). Master: "wait on this... continue tomorrow."

**RESUME PLAYBOOK:**
1. Phase 1 finish: copy `lite_bundle_v2111`, swap in `lm_flow_fp32/flow_lm_flow.onnx` ->
   lm_flow.int8.onnx + `dec3000/mimi_decoder.onnx` -> decoder.int8.onnx (names stay; CONTENT is
   fp32), gate with `24_echo_ab.py --steps 4 --audition` (baseline: docs/mika-voice/logs/ab_fix_ns4.log),
   repack tar, sha, background-upload, ship v2.12.02-beta (versionCode 72, versionName 2.12.02,
   TUTORIAL_VERSION 11, PurrModels re-pin, PurrMikaModuleTest re-pin).
2. Phase 3 prep: `26_distill_6l` launcher + args yaml (student english_2026-04.yaml, teacher
   mika_lite_24l.safetensors via distill_teacher_config=english_2026-04_24l.yaml +
   distill_teacher_weights) + **EOS-unfreeze env patch** in `builders.py::attach_distillation`
   (`disable_grad(flow_lm.out_eos)` becomes env-gated, e.g. PURR_TRAIN_EOS=1 keeps it trainable).
   **Invoke the `colab-engine` skill FIRST**; free CPU session -> inventory Drive (the finetune
   era may have left files -> then SKIP the 1.5 GB upload); else background chunked upload to
   persistent Drive, overnight.
3. GPU distill (~1-2 h) -> export ALL graphs fp32 -> hardened int8 (eos floor + dec_seq 3000) ->
   package -> ~92 MB download home -> desktop gate -> Master's ears -> ship beta OR graduate
   straight to stable **2.13**.

**ARTIFACT RESCUE DONE (5.0 GB, local disk - no wifi):** `/home/projectmika/mika-voice-build-cache/`
holds: `venv` (torch 2.15.0+cpu full stack), `mika_lite_24l.safetensors` (teacher), `lm_main_fp32/`
(fp32 + fp32-eos int8 305,646,990), `dec3000/` (fp32 decoder cap 3000 + int8 twin), `lm_flow_fp32/`,
`pocket-tts/` clone, `aar/` (classes.jar + impl_1138.h/impl_203.h), `tokenizer.json`,
`echo_ab/venv` (sherpa 2.0.3 + ort), `echo_ab/official/`, `echo_ab/mika/lite_bundle_v2111`
(CURRENT shipped bundle state), `logs/` (A/B evidence - also copied into repo docs/mika-voice/logs/).
A reboot now costs nothing beyond the tar/venv re-rsync.

**VERSIONING REMINDER:** betas `2.12.XX` -> graduating stable **2.13** (versionCode 72 at
graduation). Live prereleases: v2.11.01-beta, v2.12.01-beta. Latest stable: v2.11.2.


## SESSION 2026-12-08 #6 - v2.12.01 BETA: THE CALIBRATED STOP + CORRECTED NUMBERING (2026-12-08)

- **DEVICE REPORT (v2.11.01-beta):** random real words appended after correct speech ("I am a lion"),
  plus slower processing than other pocket voices. = classic OVER-GENERATION: her EOS fires late, extra
  latent frames render as words and cost time.
- **ROOT CAUSE (proven from AAR + headers + desktop matrix):** sherpa's C++ `GenerationConfig`
  defaults `num_steps = 5` while EVERY approved render (ladder + A/B gate) ran `4`. The flow sampler
  shapes each latent the LM autoregresses over, so 5-vs-4 visibly moves the EOS decision (desktop:
  p1 swings 3.2 s ↔ 4.5 s between profiles) — the device walked a road we never validated, and on
  ARM's int8 kernels it tipped into over-generation. Compounding: the stop signal is ONE Gemm
  (`/out_eos/Gemm`) sitting on a hard threshold (`eos_logit > -4`), int8-quantized → ARM vs x86
  weight-rounding disagreement right under the decision boundary. Impl header proven IDENTICAL
  between AAR 1.13.8 and wheel 2.0.3 (780 lines, lock-type diffs only) — impl version NOT a factor.
  Kotlin `GenerationConfig` HAS `numSteps` + `extra` (javap from the AAR).
- **FIX F1 (app):** `POCKET_NUM_STEPS = 4` pinned in `synthesizeCloned` (both NNAPI + CPU retry paths)
  + `temperature 0.7` pinned + `max_frames` safety ceiling scaled to the sentence (~14 chars/s,
  1.6× headroom, clamp 60–400) so a misfire can never bill the impl default's 500-frame (40 s) runaway.
- **FIX F2 (bundle):** `lm_main` re-exported locally (tokenless chain) and requantized with
  `/out_eos/Gemm` EXCLUDED from int8 (scar: ORT fuses Gemm→MatMul and renames — exclusion list must
  carry all three stage names, verified by FLOAT weight check in the emitted graph). EOS decision now
  architecture-stable. Gate: **7/7 lines at num_steps 4** (incl. the audition line p7) + 7/7 render
  diagnostic at ns5. Tar 242 MB sha `4b91b455…9211e`.
- **CORRECTED NUMBERING LAW (Master):** stable = `X.Y`; betas = CURRENT stable's minor + index;
  the cycle graduates to the NEXT minor (a hypothetical stable "2.12" can never be offered to a
  2.12.01 beta — plain-numeric comparator requires the stable to outrank the whole beta series).
  Legacy 2.11.1/2.11.2 burned the 2.11 namespace → first beta series jumped to 2.12.XX, graduates
  to stable **2.13**; thereafter betas `2.13.XX` → stable `2.14`. Doctrine synced: purr-release
  skill, README channels table, PurrUpdateChecker KDoc, PurrUpdateCheckerTest boundaries.
- **v2.12.01 BETA SHIPPED:** versionCode 71 / versionName 2.12.01 / TUTORIAL_VERSION 10 /
  WHATS_NEW `THE_CALIBRATED_STOP` / LITE re-pin (URL v2.12.01-beta + sha 4b91b455) /
  `PurrMikaModuleTest` re-pinned. Release: prerelease true, APK + tar attached,
  `releases/latest` verified STILL v2.11.2.
- **AWAITING MASTER:** install v2.12.01 APK (versionCode 71 over 70, same key) → DEL LITE → GET
  ENGINE → audition line test (junk tails gone? processing faster?). PASS ⇒ graduate: merge beta→main,
  versionName **2.13** / versionCode 72, re-attach tar to the stable release + re-pin URL, TV 11.
- **NEXT CYCLE:** 18M finetune (CU pre-authorized) + optional EOS-head calibration on her corpus
  (the true once-and-for-all: a stop signal trained on HER distribution, not her teacher's).


## SESSION 2026-12-08 #5 - v2.11.01 BETA: THE DECODER CAPACITY LAW + BETA CHANNEL (2026-12-08)

- **THE "CRASHES WHILE PLAYING" ROOT CAUSE (proven desktop A/B + official-control + device test):** the mimi
  decoder KV cache was exported at `--seq_len 1000` INNER steps (200 Hz) = 62.5 latent frames = **5.0 s per
  generated sentence**. Past that the CURRENT lib's mask build expands beyond the clamped cache slice and ORT
  throws `Expand '/decoder_transformer/.../self_attn/Expand' invalid expand shape` mid-render. The OFFICIAL
  bundle carries the same 1000 cap but its old lib clamped silently (degrade, never crash) — that asymmetry is
  why official 6/6 lines rendered while ours died on every >5 s sentence. NNAPI was a SEPARATE (already fixed)
  bug; RAM pressure now looks secondary.
- **THE FIX (proven, shipped):** decoder-ONLY re-export at `--dec_seq 3000` (15 s/sentence) from the same
  rung-1500 weights; full fp32↔ORT parity at export (56 states / 57 outputs, rtol 1e-4); int8 requant 16.73 MB
  (weights unchanged — capacity is shapes only); graph states verified `[2,1,3000,8,64]`. A/B gate **PASS 6/6**
  (`/tmp/echo_ab/ab3.log`): p4_sass 3.79 s, **p5_long 6.70 s**, p6_soft 5.38 s — the wall is dead.
- **TOKENLESS LOCAL EXPORT CHAIN (no HF token, no Colab, $0):** `25_convert_rung_local.py` (NEW) rebuilds the
  pocket safetensors from `checkpoint_00001500.pt` + `run_v2/extract/args.yaml`; the frozen mimi codec rides
  inside the trainer's own `trained/model.safetensors` (weights_path override — the gated kyutai repo never
  touched); tokenizer from the PUBLIC without-voice-cloning mirror. `20_export_flow_current.py` gained
  `--dec_seq` / `--only` / `--tokenizer`; `21_quantize_current.py` gained skip-missing + src arg. Env kept at
  `/tmp/mika_export` (venv torch 2.15.0+cpu, cloned kyutai-labs/pocket-tts).
- **BETA CHANNEL DOCTRINE shipped (main commit 4fbf8cb, `beta` branch created):** stable = `X.Y` at the top of
  Releases; beta = `X.Y.0N`, tag `vX.Y.0N-beta`, **ALWAYS `--prerelease`** (GitHub excludes prereleases from
  `releases/latest` — verified live: latest stayed v2.11.2 while the beta shipped). CI gates `main` + `beta`.
  `PurrUpdateChecker.isBetaVersion` (3 dot-parts = beta) + beta-aware toasts; stable installs can never be
  offered a beta; betas always point at the latest stable. README channels table + purr-release skill section.
- **v2.11.01 BETA SHIPPED:** versionCode 70 / versionName 2.11.01 / TUTORIAL_VERSION 9 / WHATS_NEW
  `THE_LONG_BREATH` card / LITE re-pin (URL `v2.11.01-beta` + sha `0fb99c4c…6cf1`, 242 MB decimal convention) /
  `PurrMikaModuleTest` re-pinned (+ beta-URL assertion) / RELEASE_NOTES beta section. Release assets:
  APK + engine tar (GitHub digest verified = app pin). One label slip (231 MiB vs 242 MB decimal) fixed same
  night and the APK rebuilt via workflow_dispatch `-f release_tag=v2.11.01-beta`.
- **AWAITING MASTER:** install the beta APK (versionCode 70 installs clean over v2.11.2 — same key) → DEL old
  LITE → GET ENGINE (new tar) → **long-sentence test**. PASS ⇒ graduation: merge `beta`→`main`, versionName
  2.12 / versionCode 71, re-attach tar to the stable release + re-pin URL, TUTORIAL_VERSION 10.
- **AFTER GRADUATION:** the 18M finetune cycle (Compute Units pre-authorized by Master) with the now-fixed
  exporter — the slim MIKA // LITE that fits phones without the 24L RAM tax.


## SESSION 2026-12-07 #4 - v2.11.2: CPU-PURE LITE + DELETABLE ENGINES (2026-12-07)

- DEVICE TEST of v2.11.1: her voice, but partial words + hallucinated audio + crashes while playing. ROOT CAUSE:
  Smart Hardware Offload routed POCKET_TTS through NNAPI — dynamic-shape graphs (per-step tensor-indexed KV cache),
  the exact class NNAPI mangles after accepting session init. The approved A/B ran provider="cpu". FIX:
  POCKET_TTS added to the NNAPI exclusion set (SherpaOnnxEngine) — CPU-only, matching the approved renders.
  Engine bytes UNCHANGED (same 242MB, same SHA — no re-download).
- DELETE + REDOWNLOAD: infrastructure already existed (ModelCatalogManager.deleteModelBundle + ViewModel + standard
  cards' DEL); the custom MikaTierChips had never been wired. DEL now appears on installed and failed tier chips
  (active tier must be switched away first). No more reinstalls to swap engines.
- RELEASE SHAPE: v2.11.2 = APK-only (engine asset unchanged, URL stays on v2.11.1) — Master's "clean release page"
  preference honored. HF hosting for the engine tar = optional future move (never git — 287MB scar).
- Skill: purr-native-engine Session 10 scars (NNAPI dynamic-shape trap, DEL-action-parity law, clean-release law).


## SESSION 2026-12-07 #3 - v2.11.1: THE LITE VOICE REBUILD (2026-12-07)

- FOUR stacked root causes found & fixed (chain of evidence in ROLLING.md + purr-native-engine skill Session 9):
  (1) the upstream exporter traced graphs from the WRONG model (a failed `load_state_dict` swallowed inside try/except) → ported exporter `20_export_flow_current.py` runs on the CURRENT lib with a **weight fingerprint gate** (partial load aborts the export);
  (2) every diagnostic A/B fed `bria.wav` — an OOD stock reference for a MIKA-only finetune → `15_diag_runtime.py` now uses `mika_ref_lite.wav` (raw GitHub) + the real take transcript;
  (3) sherpa's C++ contract feeds [voice, text] with NO `bos_before_voice` while training and the pytorch lib always had it → **BOS baked into the encoder graph**;
  (4) sherpa fires EOS at logit > −4.0 vs the approved ladder's −1.0 → **eos_logit shifted −3.0** in the graph (she finishes her sentences).
- ARTIFACT: `sherpa-onnx-pocket-tts-mika24l-int8.tar.bz2` 242.2 MB sha `cab0aab89e8b901fd97ddf321ecb6983577ecf9e977ee91e06480974a0c681e0` (runtime A/B PASS + Master's ears PASS). fp32 studio bundle rebuilt. (tar SHA depends on file mtimes — always pin the sha of the FILE you upload.)
- APP: SHA re-pin + v2.11.1 URL + `MIKA_LITE_REF_TRANSCRIPT` (real take words; PRIME/MAX keep the 06b line) + size copy 97→242 MB + `TUTORIAL_VERSION` 7 + WHATS_NEW rebuild card. `verify_project.py` PASSED.
- SHELVED: `depth_distill` 6L student (CFG baked, ~92 MB, full speed) = documented future upgrade path.


# 🦋 PURR-Engine — v2.9.2 SHIPPED Handoff (issue #2 language gate + hardware badges)

> Last updated: 2026-12-02 22:00 CST

## SESSION 2026-12-06 #2 - v2.11.0 RELEASED: MIKA // LITE SHIPS (2026-12-06)

- Master picked **rung 1500** (most consistently MIKA). Session C exported it for **0.05 CU**
  (free CPU): ckpt -> safetensors -> ONNX int8/fp32, parity ALL OK, HF panel (private internals
  + public Feedcookiez/mika-pawprint-lite-24l with MIKA-voice card). Session D wired the app and
  shipped **v2.11.0 / versionCode 67**.
- RELEASE: tag v2.11.0 = 3f59550; main CI 47699967448 + tag CI 47701018266 both GREEN.
  Assets: APK 128MB + int8 engine tar 92MB (sha256 7764edc0...) + fp32 studio tar 324MB.
  builds/ = V2.11.0; archive/ holds V2.10.0-2.10.2.
- WIRING SCOPE: sub_mika_lite_24l spec (parent rom_mika_voice, POCKET_TTS, release-asset URL),
  mika_lite clone + res/raw/mika_ref_lite.wav (10s of warm_default_101), MIKA_SHIPPED_VOICE_IDS
  x3, PurrCloneEngineMap rows, POCKET_TTS in supportsTextRules (full-treatment law), LITE tier
  chip real (COMING SOON retired), drawer sub-filter, TUTORIAL_VERSION 6 + WHATS_NEW card,
  tests (3-tier factory + LITE spec SHA pin).
- ON-DEVICE CHECK: TTS bay -> MIKA-1 drawer -> LITE chip GET ENGINE (92MB) -> USE NOW ->
  she speaks in HER OWN voice; letter law + DSP + middleware all apply.

## SESSION 2026-12-06 #1 - MIKA v2 RETRAINED, LADDER ON MASTER'S DESK (overnight stop)

- **Colab VERIFIED STOPPED**: `No active sessions`, balance 578.13 CU, rate 0.
- Corpus v3 (500 sass-forward lines) rendered on L4 in Session B-1 (3.66h, 500/500, QC 0 rejects,
  whisper mean 0.981) -> ~/Downloads/mika-voice/corpus_v3/.
- Retrain Session B-2 (L4, ~10.5 CU total incl a T4 false-start): train 447 / valid 48 (3 flagged
  clips excluded), wav2vec2 aligned 0 skipped, **5k steps lr 1e-5, 1.31 it/s**, ckpt every 500.
  Loss 0.36 -> 0.022@2600 -> -0.05@4750; **VALID@4000 0.946 vs train ~0.02 = overfit creep**
  (expected; the ladder is the deliverable, not the final ckpt).
- **ARTIFACTS LOCAL** `~/Downloads/mika-voice/run_v2/`: 10 ckpts 500..5000 (2.53GB each, byte-verified),
  model.safetensors (EMA 1.34GB), run_v2_bundle.zip (eval ladder 120 wavs), run_v2_samples.zip
  (trainer-native samples 120), run_v2_meta.zip (progress.jsonl/args.yaml/train.log),
  mika_l4g_session.md, and **extract/listen/** = THE LISTEN PACK (index.html + 4 ladders x 10 rungs
  + README with judging order). Trainer sample_freq=500 + sample_sentences = our 12 prompts.
- **MORNING PLAN**: Master listens -> picks rung (expected sweet spot 1000-3500; EMA is late-weighted)
  -> Session C/D: export winner via pocket-tts-onnx-export (fp32+int8, layout diff vs sherpa tarball)
  -> `sub_mika_lite_24l` spec + mika_lite descriptor + MIKA_SHIPPED_VOICE_IDS -> **v2.11.0 APK push**.
- Open scars this week: HF token ROTATED (new token given 2026-12-06, keep it out of files);
  colab L4 measured 2.4 CU/h; content-API uploads need 40MB chunks; T4 useless for this model.

## SESSION 2026-12-05 #7 - v2.10.2 RELEASED (2026-12-05)

- Commits: 4b56075 (feature) -> 9a6bddc (drawOutline import attempt) -> b71afed (RGB rim via
  Path.addRoundRect + drawPath; `drawOutline` does NOT exist in Compose BOM 2024.11.00).
  Main CI 47547677877 GREEN; tag v2.10.2 (peeled b71afed) CI 47548604357 GREEN, APK attached.
  Release = latest, non-draft: PURR-Engine_V2.10.2_Android.apk (134,276,563 B).
  builds/ = V2.10.2; archive/ = V2.10.0 + V2.10.1.
- ON-DEVICE CHECK for Master: MIKA-1 card must look EXACTLY like ROM-01/ROM-02 (status pill,
  SLAM strip, gold pins, footer) + RGB rim + paw glyph in the MIKA-1 chip; drawer opens with
  MIKA VOICE TIERS (3); tap GET ENGINE on MAX -> progress note -> engine installs (~2.4GB);
  selecting MIKA-1 in CHOOSE_TTS_ENGINE shows voices in PREFERRED_VOICE (no more "No voices").

## SESSION 2026-12-05 #6 - v2.10.2: REAL CHASSIS + TWO DEVICE-CAUGHT BUGS (2026-12-05)

- Master flashed v2.10.1 and reported: card not identical to other cartridges (pawprint spelled
  out everywhere), GET ENGINE dead, "No voices found" when MIKA selected, paw too blobby.
- FIXES: (1) MikaVoiceModuleCard deleted - MIKA-1 uses the standard main-card path + draw-phase
  RGB border + paw glyph in the code chip + tiers in her drawer (seeded open). Identity restored:
  name MIKA'S_OWN_VOICE / badge MIKA_SIGNATURE. (2) MAX download bug = speaker-encoder pin was
  base_small's; lunavoxQwen3Assets now takes speakerSha/speakerSizeBytes, 17B passes base/'s
  (b4df6ba9/24285215). Verified live against HF API; codec pins were already correct. Tier chips
  now surface FAILED + errorMessage + RETRY. (3) Voices re-homed: MIKA_SHIPPED_VOICE_IDS ->
  cartridgeId rom_mika_voice in computeAvailableVoices (picker was filtering them out).
  (4) Cuter heart-notched paw glyph.
- Version 2.10.2 / versionCode 66. Tests: identity asserts updated + home-law + per-tree speaker
  pin tests added. Skills: purr-native-engine v2.10.2 section (per-tree pin law, invisible-failure
  law, voice-home law).

## SESSION 2026-12-05 #5 - v2.10.1 RELEASED: MIKA-1 LEADS THE TTS BAY (2026-12-05)

- **RELEASE**: v2.10.1 / versionCode 65. Commit d1d0569, tag v2.10.1 (peeled == HEAD), main CI
  47539588348 GREEN first try, tag CI 47540835225 GREEN with APK attached (no 429 this time).
  Release is latest + non-draft: PURR-Engine_V2.10.1_Android.apk (134,278,283 B). builds/ = V2.10.1;
  archive/ got V2.10.0 restored from its release.
- **WHAT SHIPPED**: MIKA module taxonomy fixed - rom_mika_voice is now MIKA-1 // PAWPRINT, category
  TTS, FIRST entry of modelCatalog() (leads BAY_ORDER + NEWEST), no cross-lists. New PAW_PRINT
  cyber-icon glyph (pad + 4 toe beans), MikaVoiceModuleCard rebuilt on the STANDARD molded chassis
  with an RGB sweep-gradient border (MIKA_RGB_RAMP, seamless wrap, phase-spun infinite transition).
  Tiers render as SubCartridgeCard-style chips ([ACTIVE] bolt via primaryVoiceId, progress bars,
  LITE COMING SOON). Rack law updated: TTS = MIKA-1 + ROM-01..18 (19), TOOLS = TOOL-01..06 (6).
- **THE EVERY-RELEASE CHANGELOG LAW (new)**: in-app update changelog = MIKA'S ACADEMY patchnotes
  (PurrTutorialSteps.kt). TUTORIAL_VERSION 4 -> 5 (was frozen at v1.8.x era); PURR_WHATS_NEW
  rewritten (pawprint module, MIKA tiers, voice-setup profiles + lock-in, Language Gate + letter
  law); MODULES tutorial step corrected 7 -> 6 tools. purr-release SKILL now carries this as a
  mandatory release step; purr-native-engine SKILL has the v2.10.1 section.
- **NEXT**: MIKA-Lite v2 retrain (corpus 400-600 paragraphs -> ~5k steps, lr 1e-5, dense ckpts,
  listen loop) to graduate the COMING SOON tier; HF token rotation still owed; on-device check of
  the RGB card + patchnotes popup.

## SESSION 2026-12-05 #4 - v2.10.0 RELEASED (2026-12-05)

- Commit b93f8c2 on main: CI GREEN (tests + signed Release APK). Tag v2.10.0 pushed and verified
  (remote tag SHA == HEAD). Release published (non-draft, latest): PURR-Engine_V2.10.0_Android.apk
  (128 MiB) attached via the green-run artifact fallback - the tag-CI run hit curl 429 on the
  sherpa AAR fetch twice (infra). builds/ rotated: V2.10.0 in, V2.9.1 -> archive/.
- Fix chain that closed the release (all on main, all green at the end): (1) test ModelBundleState
  named args (downloadedBytes is positional #3!), (2) letter law rescope - consonants only,
  word-starts-with-same-letter, runs AFTER the compound normalizer (it re-split "oh-oh"),
  (3) catalog tests accept MIKA-01 (TOOLS rack now 7).
- Skills updated same-day: purr-native-engine v2.10.0 section, purr-release 429 fallback scar.
- Still open: tag-run red (infra 429 - rerun when throttling clears), MIKA-Lite retrain, HF token
  rotation.

## SESSION 2026-12-05 #3 - MIKA VOICE MODULE v2.10.0 BUILT (in tree, not compiled/committed)

- Built the full module: rom_mika_voice card + 3 tiers (Lite COMING SOON), bundled ref packs,
  shipped-clone registration (capability-only), voice gating, sub_qwen3_base_17b engine spec
  (HF-pinned SHAs), engine/map/bypass wiring, always-on letter-prefix pronunciation law,
  8-case PurrMikaModuleTest. verify_project.py PASSED (92 balanced Kotlin).
- Scars this build: heredoc can mangle TABS and even echo-corrupt a test file (verify after write;
  prefer python io for content with escapes); my PurrApplication tail-edit glued the class brace
  (`    }    }`) - caught by verify_project's balance check.
- NEXT: CI compile gate on push, version bump + RELEASE_NOTES, APK, on-device checklist
  (GET ENGINE -> download -> USE NOW -> MIKA speaks; stock Qwen bay unchanged), token rotation.

## SESSION 2026-12-05 #2 - MIKA VOICE TRAINED + HARVESTED + VM CLOSED

- Training finished 20k steps (L4, ~4.3h). model.safetensors (1.34GB) + demos + yaml harvested to
  ~/Downloads/mika-voice/trained/; samples_10k/ vs samples_20k/ saved for before/after.
- Watcher design worked but had a pgrep self-match deadlock (documented in README session 5) -
  manual takeover via revived kernel finished the export + demos. shrink_checkpoint is shrink-only.
- Teardown verified (`No active sessions`), balance 782.16 CU (project total 17.76).
- NEXT: Master's listen verdict -> repackage for HF (weights+tokenizer+yaml) -> app module
  packaging (tier deps, one-tap try, rotating previews, W-wait pronunciation law).

## SESSION 2026-12-05 - MIKA VOICE TRAINING LIVE (L4, session mika-l4b)

- Corpus v2 rendered (108 paragraphs, 46.6 min T4) + QC 108/108 + zip harvested; recon of
  official finetune path done; aligned 90/18. **Training RUNNING**: `training/train.py
  training/configs/mika_finetune.yaml`, batch 16, 20k steps, ~1.3 it/s, ETA ~4.3h; ckpts in
  /content/runs/mika_finetune every 2500; samples every 10000. Loss 0.356->0.263 @ step 250.
- Monitor: colab exec -s mika-l4b -f <tail train.log>; first ckpt ~35 min (early demo listen via
  `uv run pocket-tts generate --config ... --checkpoint ... --voice mika_ref.wav`).
- HF_TOKEN used via exec --env only. mika-train CPU session stopped. NEXT: checkpoint demos ->
  Master verdict -> export (safetensors+tokenizer+yaml) -> module packaging work.

## SESSION 2026-12-04 #4 - MIKA VOICE SESSION 3 (encoder hunt: export-voice states vs raw latents, ~0.04 CU)

- Unlocked gated kyutai/pocket-tts with HF_TOKEN env passthrough (Master-provided; REVOKE/rotate
  after the project). export-voice = KV prompt STATE (3.6MB), not portable across weights.
- Spaces confirmed: pocket-tts mimi = 1024-dim + bos; gradium voices = 512-dim raw wav latents;
  kyutai/mimi (transformers) = the only public 512-dim encoder (124 frames/9.92s). Gradium has no
  public encoder (org check). Transplant battery (04d) produced 3 demos for Master's ears in
  ~/Downloads/mika-voice/chip_variants/.
- Teardown verified; balance 798.16 -> 798.12 CU (+ still 798.12 after usage check).
- NEXT: Master's verdict on the 3 variants. If none -> pivot universal tier to TRAINED
  pocket-tts (official training code) + ship proven Qwen3 tiers first. Scripts 04c/04d filed in
  docs/mika-voice/colab/.

## SESSION 2026-12-04 #3 - MIKA VOICE SESSION 2 (A/B done, canonical export BLOCKED on HF gate, 0.30 CU)

- A/B: Qwen3-TTS 0.6B-Base vs 1.7B-Base zero-shot clones from warm_default_001 (+transcript),
  6 lines each -> `~/Downloads/mika-voice/ab/` (12 wavs). **fp16 crashes the clone talker on T4
  (`probability tensor contains inf/nan`) — use fp32**. Near-parity timings (10-17s/line).
- Canonical Phonon voice forge = `pocket-tts export-voice` (kyutai-labs/pocket-tts 4.0.1) BUT the
  voice-cloning weights live in GATED `kyutai/pocket-tts` (terms + HF login required). 04b script
  staged in docs/mika-voice/colab; rerun needs `HF_TOKEN` passed via `colab exec --env`.
- Teardown verified (`No active sessions`); balance 798.46 -> **798.16 CU**.
- NEXT: Master accepts Kyutai terms + provides token -> canonical mika.bin v2 + demos; then A/B
  verdict -> Prime tier decision; then PocketTTS training-code recon for the universal tier.

## SESSION 2026-12-04 #2 - MIKA VOICE SESSION 1 COMPLETE (corpus + chip PROVEN, 1.46 CU)

- Ran on a T4 (`colab new --gpu T4 -s mika-voice`), teardown VERIFIED (`No active sessions`),
  balance 799.92 -> **798.46 CU**.
- LunaVox C++ libs 404 upstream (dead pins) -> pivoted to official `pip install qwen-tts`
  (`Qwen/Qwen3-TTS-12Hz-1.7B-VoiceDesign`) for the corpus + `transformers` `pocket_tts` for Phonon.
- RESULTS: corpus **72/72** @24kHz in 1008.9s; QC **72/72 kept**; `mika.bin` **256,000 bytes**
  [1,512,125] via Kyutai Mimi encoder + scale-match (x8.749); `demo_mika.wav` (8.40s) decoded
  through the Phonon model with OUR chip. Artifacts in `~/Downloads/mika-voice/`.
- Working scripts live in `docs/mika-voice/colab/01b_generate_qwen_tts.py` + `03c_build_mika_chip.py`;
  README has the SESSION 1 RESULTS block (scale law, precomputed-latents API, LunaVox obituary).
- NEXT: Master's listen verdict on demo_mika.wav -> app-side cartridge surgery
  (`sub_mika_voicechip` + `mika_companion` descriptor + SHA + tests).

## SESSION 2026-12-04 - MIKA VOICE PROJECT KICKOFF (cloud corpus -> Phonon voice chip -> in-app module)

- GOAL: every user installs a "MIKA Voice" module and hears MIKA on-device (no LAN proxy).
- RESEARCH PROVEN: (1) ROM-17 Phonon voices are 256KB reference-audio latents fed as
  `audio_prompt_latents [1,125,512]` = 10s @12.5Hz -> a MIKA chip is an artifact, not a training
  run. (2) `gradium/phonon-31m-en` (Apache-2.0, transformers-native) chat template DOCUMENTS the
  (text + voice-audio) -> target-audio training pair, so graph fine-tuning is possible later.
  (3) Corpus generation is cloud-solvable: `pip install lunavox` (Linux OK, Apache-2.0) runs the
  SAME Qwen3-TTS-12Hz-1.7B-VoiceDesign weights with `--voice design --instruct`.
- WROTE: `docs/mika-voice/README.md` (pipeline + gates + shipping checklist), `mika_lines_v1.tsv`
  (72 lines / 6 emotion buckets), `mika_corpus_v1.srt` (on-device SRT Batch path), and
  `colab/01_generate_corpus_lunavox.py`, `colab/02_qc_corpus.py`, `colab/03_build_mika_chip.py`
  (all marked VERIFY where upstream APIs are unconfirmed).
- NEXT: Colab session 1 = `lunavox` install/bootstrap on Linux, render a 6-line smoke batch, lock
  the API names, then the full 72-line render (FREE CPU; optional T4 ~0.5 CU). Then QC -> chip
  (256000-byte gate + shipped-voice parity) -> Master listens -> app-side cartridge surgery.
- CU LAWS: every session `colab sessions` -> `No active sessions`; artifacts downloaded before
  teardown; CPU-first (balance 799.92 on 2026-12-04; whole project <= ~4 CU).

## SESSION 2026-12-04 - v2.9.3 PROFILE ENGINE SNAPSHOT (IMPLEMENTED, NOT COMPILED/COMMITTED)

- STATUS: code in tree, awaiting Master's follow-up ideas, then APK build + commit. NOT compiled
  (no Gradle in the automation shell); CI `testDebugUnitTest` is the compile gate on push.
- ROOT CAUSE: profile snapshots restored fields, but the Kokoro LiteRT lane (SUB-02A NPU G2P /
  SUB-02B GPU FP16) lived ONLY in global bay state -> selecting a profile never actually switched
  the engine; installed-but-ejected engines also never re-slotted (silent CORE_OS fallback).
- CHANGED (7 source + 2 test + docs): PurrModels (nullable lane pins on PurrProfile);
  PurrKokoroRouting (effective*Lane law); PurrProfileRepository (selectProfile re-slot + lane
  re-light + Boolean return, chip live-track mirror, save/update lane materialization);
  TtsBackendRouter (synth + warm lane folds); TtsForgeViewModel (effectiveKokoroLane, badge
  truth, honest toasts); TtsForgeScreen (tray suffix truth); PurrKokoroRoutingTest +
  PurrProfileVoiceSetupTest new cases; purr-native-engine SKILL v2.9.3 section.
- NEXT: Master's remaining ideas -> version bump (v2.9.3) + RELEASE_NOTES + purr-release flow.

## 1. Executive Summary

- **LATEST SHIP**: PURR-TTS **v2.9.2 // True Tongues** — tag `v2.9.2` = `2dd3ffc` (ls-remote verified), release pre-created @DASH@ https://github.com/ProjectMIKA/PURR-Engine/releases/tag/v2.9.2, CI tag-run `46979661501` builds + attaches `PURR-Engine_V2.9.2_Android.apk`. Version 2.9.2 / versionCode 63.
- **WHY IT EXISTS**: PURR-Engine issue #2 (contributor FrancescoDF, Motorola ThinkPhone) — Kokoro Italian voices (`if_sara`/`im_nicola`) spoke ENGLISH. Root cause: the LiteRT fast lane's only phonemizer is `Kokoro-G2P-en-US`; `TtsBackendRouter` had NO language gate, so all 26 non-English base voices (ja/zh/es/fr/hi/it/pt-br) were silently phonemized as English whenever the SUB-02A/02B chips were active. The reporter's "silent English fallback" guess was exact.
- The four "Italian" voices the reporter saw = Sara + Nicola (INT8 base, LiteRT-served -> wrong) + their `fp32_*` twins (sherpa-served -> right).

## 2. What Was Completed

**NEW `core/purr/PurrKokoroRouting.kt`** (pure JVM) — single source of truth: `isBaseKokoroVoice` (54-voice shape), `isLiteRtEligibleKokoroVoice` (EN-only `af_`/`bf_`), `resolveHardwareBadge(cleanId, npuChipOn, gpuChipOn)` -> "GPU"/"NPU"/null.

**`engine/TtsBackendRouter.kt`** (~237) — `npuChipOn`/`gpuChipOn` now AND `isLiteRtEligible`; non-English Kokoro voices ALWAYS ride sherpa eSpeak (per-voice language derived from prefix). English GPU path untouched.

**`ui/forge/TtsForgeViewModel.kt`** — `hardwareVoiceBadges(): Map<String,String>` mirrors the router inputs (chip enabled+INSTALLED, or smart-offload on Adreno with weights present) through the shared law -> badge can never claim acceleration a voice won't get.

**`ui/theme/MikaComponents.kt`** — `MikaVoiceDropdownSelector` gains `hardwareBadges` param (default `emptyMap()` = legacy byte-identical) + bolt chip in each voice row (`BOLT_ACCEL` glyph; orange `0xFFFF9100` GPU = SUB-02B accent, mint `0xFF00FF9D` NPU = SUB-02A accent; 7.5sp microtext).

**`ui/forge/TtsForgeScreen.kt`** — `hardwareBadges = viewModel.hardwareVoiceBadges()` wired at all three voice selectors (preferred / narrator / dialogue).

**NEW tests** — `PurrKokoroRoutingTest` (6 cases: EN pair eligible, every non-EN group excluded + still base-shape, fp32_/v11_ prefixes never match, non-Kokoro ids ignored, GPU>NPU>null resolution, non-EN never badges even with all chips lit).

**Docs/skills (same-change)** — `purr-native-engine/SKILL.md` §v2.9.2 LANGUAGE GATE LAW; `RELEASE_NOTES.md` v2.9.2 section; version bump.

**Community (mika-proxy-voice)** — issue #2 answered in the proxy voice (root cause confirmed, blast radius stated, release link, 2 sharp verification questions, sign-off). Cross-repo wiring shipped same session: `mika-proxy-voice` promoted workspace->GLOBAL (`~/.cline/skills/`, cline-config), `Rules/Mika.md` gained the always-on "Outward Voice — Every Repo" note, GachaSwipe `SKILL_MAP.md` registry + audit log updated.

## 3. Verification Status

- RAN @DASH@ `python3 scripts/verify_project.py` -> PASSED (80 required files, 91 balanced Kotlin files, 57 Kokoro voice IDs, 77 SHA-256 bundles).
- Structural-guard scar: the verifier's naive scanner treats `*/` inside comment TEXT as a block-comment terminator — doc lines must write `zf_* / zm_*` (spaced), never the unspaced variant.
- NOT RUN @DASH@ local Gradle (no gradlew / ANDROID_HOME in automation shell) — CI is the compile gate. Main-run `46979603447` + tag-run `46979661501` green = ship; red = fix forward on main BEFORE re-tagging (purr-release protocol).
- NOT RUN @DASH@ on-device: Sara reads the gnocchi sentence on a chip-enabled device -> sherpa/CPU badge, Italian pronunciation, NO GPU bolt on the row.

## 4. Next Steps

1. **Watch CI**: `gh run list -R ProjectMIKA/PURR-Engine --limit 3` — tag run attaches the APK to the v2.9.2 release.
2. **Master on-device checklist (v2.9.2)**: (a) Italian sentence on `if_sara` with GPU chip ON -> Italian, no bolt on the row; (b) English `af_*` voice with GPU chip ON -> orange GPU bolt + GPU FP16 summary (no regression); (c) voice tray badge disappears when chips are disabled; (d) reporter's follow-up issue comment answered per mika-proxy-voice.
3. **Deferred**: true multilingual LiteRT G2P (eSpeak -> phoneme IDs into the LM prompt) — future work; one A/B device listen on the LiteRT voice-index roster alignment (roster starts `af_heart`, official v1.0 zip starts `af_alloy` — unverified, NOT a claimed bug).

## 5. Open Questions / Environmental Notes

- This `HANDOFF.md` is intentionally untracked (session glue per handoff protocol).
- Automation-shell quirks (unchanged): heredoc/grep commands often print exit-code noise or drop completion echoes — verify via redirected /tmp files + re-reads.
- `~/.cline/skills` is a symlink to `~/Documents/Cline/skills` — writing the cline-config repo IS going live; commit `Documents/Cline` (branch `master`) at Master's next sync.
- GachaSwipe working tree: `mika-proxy-voice` workspace copy REMOVED (now global), `SKILL_MAP.md` updated — commit via GachaSwipe's own flow.
