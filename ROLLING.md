# ⏳ ROLLING — PURR-Engine
updated: 2026-12-20 · task: NEW LANE — MIKA // LITE retrain on Phonon 13.3M (full finetune) · Phase A DONE · NEXT = Master gate-click → Colab T4 ladder · v2.12.03-beta device gate still pending · full anatomy: HANDOFF #11

## ▶ ACTIVE LANE (2026-12-20): MIKA // LITE retrain on Phonon 13.3M — full finetune
- HOW: Phonon is native in transformers v5.27.0 (GradiumPhononTTSForConditionalGeneration, loss built in: LSD flow + eos 0.1 on precomputed labels). Lab: `MIKA-Lab/purr-mika-phonon-ft/` (prep_data.py · finetune.py · audition.py · contract_smoke.py; out/ gitignored; MIKA-Lab commit 824becc).
- DATA DONE: out/data/{train.pt 449 items 59,231 frames · valid.pt 48 items 6,222} via eustlb/pocket-tts-audio-tokenizer (target latents (T,32)); voice = forged chip mika.bin → (125,512) constant prompt (variants: catalog / none).
- CONTRACT PROVEN locally on the OPEN 31m stand-in (contract_smoke.py): loss 2.3422 + backward 145 grads. SCAR: repos ship legacy tokenizer.json (audio ids 4004-4006 → embed crash) + tokenizer.5.0.0.json (correct 4/5/6) — finetune.py asserts ids vs config.
- HF ORG: `ProjectMIKA/mika-phonon-ft-internals` (private) created ✓ (fine-grained token "Mika Phanon Model", exec --env only, revoke after ship). Public model repo `mika-lite-phonon-13m` at Phase D. NEVER upload the corpus.
- ▶ NEXT: Master clicks Agree&access on https://huggingface.co/gradium/phonon-13.3m-en (403 until then) → `colab new -s mika-phonon-ft --gpu T4` → smoke 50 steps → full ladder (lr 1e-5, batch 16, 5k steps, ckpt/500, latent-stats frozen) → audition packs → Master rung pick → ONNX export to the 8-frame loop + selective quant → spec `sub_mika_lite_phonon13`.
- CU: balance 414.85 (2026-12-20). Est T4 ladder ~1-1.5h ≈ 1.5-2 CU. Local prep on AC (free).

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
