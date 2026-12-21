# ⏳ ROLLING — PURR-Engine
updated: 2026-12-20 · task: MIKA // LITE retrain on Phonon 13.3M — codec bridge SOLVED (inversion); T4 session mika-phonon-ft RUNNING full inversion → finetune → audition · v2.12.03-beta device gate still pending · full anatomy: HANDOFF #11

## ▶ ACTIVE LANE (2026-12-20): MIKA // LITE retrain on Phonon 13.3M — CODEC WAR WON
- LAB: `MIKA-Lab/purr-mika-phonon-ft/` (commit 0c94677): prep_data · drifting.py · finetune.py · audition.py · invert_codec.py · invert_dataset.py · codec_probe.py · asr.py + README (all scars).
- CODEC TRUTH (probes + Master ears + Whisper base.en): 13.3M is a `drifting` flow head; its latent space is **phonon-mimi** (`gradium/phonon-mimi` public 10.3M decoder decodes 13.3M latents whisper-perfect −0.407; eustlb/pocket codec = WRONG, decodes to silence). NO phonon encoder published → **codec inversion**: optimize z so phonon-mimi.decode(z)≈wav (ms log-mel+STFT; T4 0.27s/step amp fp16+cudnn.benchmark B=8; ~10s/clip@300 steps). 300-step amp smoke: Whisper −0.405/−0.433 (2 minor slurs) OK.
- DRIFTING OBJECTIVE: ported kyutai pocket-tts samplers.py::Drifting (arXiv 2602.04770) → drifting.py + DriftingPhononTTS subclass (temp 10 learned→min 1e-3, temp_loss_weight 1, num_neg 64, normalize_force batch, + stock EOS 0.1). SCAR: transformers from_pretrained re-inits missing params → temp clobbered 10→1e-21 → finetune.py sets temp explicitly (--drift-temp). Smoke: train_loss 1.113/eval 1.1 ✓, tokenizer ids 4/5/6 ✓.
- HF: org internals repo `ProjectMIKA/mika-phonon-ft-internals` (private) ✓; token fine-grained "Mika Phanon Model" (env/file only, revoke after ship). Corpus NEVER goes to HF (laptop→VM transient only).
- VM: `colab new -s mika-phonon-ft --gpu T4` (gpu-t4-s-usw4b0-3a82ac7gzke2k; 1.32 CU/h). Uploaded: /content/scripts/* + data/{train,valid}.pt + wavs(500) + mika.bin + eval_prompts.tsv + .hf_token (600). transformers 5.27.0 + accelerate installed. colab upload: 8MB/chunk max (60MB timed out) — 31 chunks reassembled.
- RUNNING NOW: full inversion (train 449 + valid 48) → /content/data_phonon/{train,valid}.pt; log /content/invd_full.log; nohup detached. ETA ~1.4h (started 22:48Z).
- ▶ NEXT (same VM): finetune on data_phonon (5k steps batch16 lr1e-5 ckpt/500, --voice chip) → audition ckpts (patched proc + phonon-mimi decode + asr.py) → upload ckpts+listen to internals → colab stop -s mika-phonon-ft + sessions verify → ONNX export + selective quant + PURR spec sub_mika_lite_phonon13.
- CU: 412.13 (burning 1.32/h while T4 active); start 414.85.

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
fresh session expected · boundary: READY (nothing in flight · colab torn down · all artifacts local · handoffs current)
