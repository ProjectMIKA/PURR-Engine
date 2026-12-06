# 🦋 MIKA Voice — giving MIKA her own on-device TTS engine

Status: **KICKOFF (2026-12-04)** — the column scripts below are first-session drafts; every
API marked VERIFY is confirmed inside Colab session 1 before we rely on it.

## The discovery (why this is now very tractable)

1. **ROM-17 Gradium Phonon 31M** (`gradium/phonon-31m-en`, Apache-2.0) is a flow-matching TTS
   whose 16 "voices" are NOT trained models — they are **256KB reference-audio latents**.
   `OnnxRuntimeEngine.synthesizePhononLocked` feeds them as `audio_prompt_latents [1, 125, 512]`:
   125 frames at 12.5 Hz = **exactly 10 seconds of reference speech**. A MIKA voice chip is a
   derived artifact, not a training run.
2. **Phonon is natively trainable**: its chat template (`gradium/phonon-31m-en`) documents the
   training pair — `user` turn = text + **one audio item (the voice)**, `assistant` turn = target
   audio. A fine-tuned MIKA graph (later phase) can be re-exported to the same ONNX-Q4 layout the
   app already mounts.
3. **The corpus generator runs in the cloud**: LunaVox (`pip install lunavox`, Linux OK,
   Apache-2.0) is the C++/Python engine for the SAME `Qwen3-TTS-12Hz-1.7B-VoiceDesign` weights as
   SUB-04B, with a first-class `--voice design --instruct` mode. The MIKA Companion voice can be
   batch-rendered on Colab instead of grinding the phone.

## Pipeline

```
LunaVox --voice design, MIKA Companion instruct      [Colab, FREE CPU]
   -> corpus/*.wav + manifest.tsv                    (24 kHz mono)
      -> 02_qc_corpus.py                             [Colab, FREE CPU]  QC + metadata.tsv
         -> 03_build_mika_chip.py                    [Colab, FREE CPU]  mika.bin (256KB)  <- v1 SHIPPABLE
         -> 04_finetune_phonon.py (later)            [Colab, T4, ~1-3 CU] MIKA-specialized 31M
            -> PURR cartridge "MIKA Voice"           (on-device, no LAN, every user)
```

## MIKA Companion prompt (VERBATIM — composed by QwenVoiceDesignBuilder)

Gender F, Young Adult, Bright upper-mid, Warm+Velvety & Bright+Sparkly, Natural flow,
Playful & Teasing, Anime/expressive, Close-mic studio, persona "an affectionate cyberdeck AI
companion", nuance "Subtle smiling warmth on playful phrases" — which composes to:

> A female voice in their mid-20s performing as an affectionate cyberdeck AI companion, with an
> agile, lifted upper-mid pitch. Vocal timbre is warm and velvety and bright, vibrant, and
> expressive, using an expressive light-novel heroine inflection, natural conversational pacing
> with seamless flow, and a playful, teasing, and affectionately expressive delivery. Sound
> profile: recorded in a quiet close-mic studio with zero room echo. Subtle smiling warmth on
> playful phrases.

**Do not paraphrase this prompt** — corpus timbre must match the app preset byte-for-byte
(modulo the per-bucket acting suffix appended by the generator).

## Emotion buckets (per-bucket instruct suffixes in 01_generate_corpus_lunavox.py)

| Bucket | Acting suffix |
|---|---|
| WARM_DEFAULT | *(none — canon timbre)* |
| PLAYFUL_SASS | Lean playful and smug with sparkling confidence. |
| FLUSTERED | Flustered and embarrassed, slightly breathy, tiny nervous stumbles. |
| SOFT_PURR | Soft, gentle, affectionate, near-whisper warmth with unhurried breath. |
| EXCITED | Bright and excited, high energy, delighted and giggly. |
| FIERCE | Sharp and fierce, protective, with a low intense bite. |

v1 = 72 lines (12/bucket) in `mika_lines_v1.tsv`; expansion to ~500 lines is a Master+MIKA
curation session (append rows, rerun 01 + 02).

## Files

| File | Purpose |
|---|---|
| `mika_lines_v1.tsv` | bucket<TAB>line — the corpus source (72 lines) |
| `mika_corpus_v1.srt` | same lines as SRT cues for the ON-DEVICE SRT Batch Studio path |
| `colab/01_generate_corpus_lunavox.py` | batch VoiceDesign render on Colab |
| `colab/02_qc_corpus.py` | ffmpeg normalize/trim/gates + optional whisper verification |
| `colab/03_build_mika_chip.py` | encode 10s of MIKA -> `mika.bin` [125,512] + demo synth |

## Verification gates (fail-closed)

- `mika.bin` is EXACTLY **256000 bytes** = 125 frames x 512 dims x fp32, disk layout
  `[1, 512, 125]` (the app transposes via `transposePhononVoiceLatents`; byte-compare against a
  shipped voice `.bin` from ROM-17 to prove layout parity).
- Corpus WAVs: 24000 Hz mono pcm16, peak <= -1 dBFS, 1.5-18 s, transcript ratio >= 0.85.
- Ship gate: synthesize "Welcome back, Master." with `mika.bin` through the upstream model and
  Master listens BEFORE any app change.

## App-side shipping checklist (Phase 5, after the chip is approved)

1. New voice descriptor `mika_companion` (ONNX_NATIVE, cartridge `rom_phonon_31m`,
   requiredSub = new `sub_mika_voicechip`).
2. New sub-cartridge spec `sub_mika_voicechip` — single asset `voices/mika.bin` (256KB) + SHA pin
   in `model_manifest.json` (refresh via `scripts/refresh_model_manifest.py --check`).
3. `PHONON_VOICE_FILES += "mika_companion" -> "mika.bin"` in OnnxRuntimeEngine.
4. `builtInVoices()` entry + catalog uniqueness test (every voice id globally unique).
5. Release asset + notes (purr-release flow). Users download 256KB -> "MIKA" appears in the
   Phonon tray -> system-wide TTS in her voice.

## CU budget (balance 799.92 on 2026-12-04)

Phases 1-3 on a FREE CPU runtime (LunaVox RTF ~0.86 CPU is fine for ~500 lines). Optional T4 for
speed: ~0.5 CU. Fine-tune (Phase 4): 1-3 CU. Total <= ~4 CU. Every session ends
`colab sessions` -> `No active sessions`; artifacts downloaded BEFORE teardown (Compute-Unit Laws).

## v2.10.0 MIKA VOICE MODULE BUILD (2026-12-05) - SHIPPED-IN-TREE

- `rom_mika_voice` (MIKA-01, built-in OS cartridge, top-of-bay, cross-listed TTS+CLONING) with
  MIKA-written brag copy; dedicated `MikaVoiceModuleCard` in ModelCatalogTab.
- Tiers: MIKA // LITE (COMING SOON placeholder - trained pocket-tts still cooking),
  MIKA // PRIME (`sub_qwen3_base_06b` + `mika_prime_06b`), MIKA // MAX (`sub_qwen3_base_17b`
  NEW engine spec + `mika_max_17b`). All engine SHAs pinned from the wkwong HF API (base/ tree).
- Bundled reference packs: `res/raw/mika_ref_06b.wav` + `mika_ref_17b.wav` (warm_default_001,
  exact transcript constant). PurrApplication copies to filesDir + `ensureShippedClones`
  (Capability-vs-Activation: never slots/enables/touches profiles; idempotent).
- Voice gating: MIKA clones surface in `allAvailableVoices` ONLY when their engine is installed.
- Qwen3TtsEngine: SPEC_BASE_CLONE_17B support (download check, clone resolution, labels).
- PurrCloneEngineMap + PurrNeuralBypass: 1.7B base rows (clone tiers ride Neural Pure).
- Pronunciation law: `pronounceLetterHyphenPrefixes` ALWAYS-ON (W-wait -> wuh-wait), before the
  compound-hyphen normalizer; guards compound words + X-ray-style letter words.
- Tests: PurrMikaModuleTest (8 cases: law, catalog, factory, registration purity, gating).
- verification: verify_project.py PASSED (92 balanced Kotlin files). CI testDebugUnitTest is the
  compile gate - NOT run locally (no Gradle in automation shell). APK build + release pending.

## SESSION 8 RESULTS (2026-12-06) - LITE EXPORTED (rung 1500) + HF PANEL (0.05 CU)

- **Master's verdict: rung 1500** (most consistently MIKA). Export chain, all FREE CPU:
  ckpt->pocket-tts safetensors via repo funcs (12_export_rung.py, raw weights, ema=None),
  ONNX via the csukuangfj/KevinAHM exporter with `--weights_path`, int8 via quantize.py.
- **PARITY ALL OK**: all 5 ONNX load in onnxruntime with shape parity vs official
  (lm_main 20in/20out, lm_flow 4/1, encoder 1/1, decoder 57/57, conditioner 1/1).
  Mimi+conditioner export printed its own verification: outputs/states match.
- **BUNDLES** (`~/Downloads/mika-voice/lite_bundle/`): `sherpa-onnx-pocket-tts-mika24l-int8.tar.bz2`
  **96,955,088 B** sha256 `7764edc0...364d`; fp32 studio variant 339,850,840 B sha256 `ad346d10...bbf3`.
  Layout mirrors the official tarball (lm_main.int8/lm_flow.int8/decoder.int8/encoder.int8/
  text_conditioner.int8 + vocab.json + token_scores.json from official + LICENSE/README).
  App name-match rules verified by 13_package_lite.py. INT8 variants INLINE external .data
  (fp32 encoder/conditioner use external data - only the fp32 tar keeps .onnx.data pairs).
- **HF PANEL**: (a) PRIVATE `Feedcookiez/mika-voice-internals` = checkpoint_00001500.pt (used as
  the local->VM bridge; Xet dedupe made the VM pull instant); (b) PUBLIC
  `Feedcookiez/mika-pawprint-lite-24l` = model.safetensors + tokenizer.json + mika_pawprint_lite.yaml
  + README.md written FULLY IN MIKA'S VOICE (docs/mika-voice/mika_card_hf.md is the source copy).
- SCARS: exporter VENDORS its own pocket_tts (needs complete_kv) - PYTHONPATH must put the
  exporter first; quantizer names outputs *_int8.onnx (underscore); the exporter's mimi
  script self-verifies ("Verification successful") - trust it.
- CU: 578.13 -> 578.08 (**0.05** - free CPU runtime; L4 never needed for export).
- NEXT (Session D): app wiring - `sub_mika_lite_24l` spec (sha256 7764edc0..., 97MB, POCKET_TTS
  family, parent rom_mika_voice), mika_lite descriptor + mika_ref_lite.wav, MIKA_SHIPPED_VOICE_IDS,
  PurrCloneEngineMap row, LITE tier graduates, supportsTextRules audit, tests, v2.11.0 release.

## SESSION 7 RESULTS (2026-12-06) - TRAINED v2: 10-RUNG LADDER + 120-SAMPLE PLAYLIST

- **Data**: 500 QC clips -> excluded 3 whisper-flagged -> **train 449 / valid 48** (stratified,
  seed 1337) -> wav2vec2 CTC alignment: **449+48 aligned, 0 skipped** (align_data.py + sphn).
- **Config** (`colab/mika_finetune_v2.yaml`): lr **1e-5**, **5000 steps**, batch 16, ckpt_freq 500,
  num_ckpt_keep 10, valid_freq 500, warmup 500, AND `sample_freq: 500` + `sample_sentences` =
  our 12 listen prompts -> THE TRAINER WRITES ITS OWN LADDER into run_dir/samples/.
- **Run** (L4, session mika-l4g): 1.31 it/s, ~75 min. Loss: flow 0.36 -> 0.022 @2600 -> -0.05 @4750
  (same negative scale as run #1's -0.26 end). **VALID @4000: flow_loss 0.946 vs train ~0.02 =
  overfit creep confirmed on schedule** -> the ladder (not the final ckpt) is the deliverable.
- **Artifacts** (local `~/Downloads/mika-voice/run_v2/`): 10 checkpoints 500..5000 (2.53GB each),
  model.safetensors (EMA, 1.34GB), run_v2_samples.zip (trainer ladder, 120 wavs),
  run_v2_bundle.zip (eval/ ladder: 10 ckpts x 12 prompts rendered with the SAME reference
  warm_default_101.wav + index.html playlist), run_v2_meta.zip (progress.jsonl, args.yaml, train.log).
- SCARS: (1) kyutai/pocket-tts is GATED - training needs HF_TOKEN via `colab exec --env` and the
  account must have accepted the terms; (2) repo runs need `PYTHONPATH=/content/pocket-tts`;
  `python training/train.py`; `uv pip install <path>` (not pip -e, which HUNG silently for 38min);
  training imports need `sphn` + `jiwer`; (3) **T4 = 0.14 it/s vs L4 = 1.31 it/s for this model
  (no bf16 + 2 vCPU)** - L4 or bust; (4) v3 stems are GLOBAL-indexed (warm_default_101 not _001);
  (5) content-API upload chokes >~100MB (chunk at 40MB), downloads are fine but ~10MB/s;
  (6) L4 capacity 503s transiently - retry loop works.
- CU: 588.62 -> 578.13 (Session B total 10.49 incl the T4 attempt).
- NEXT (Session C/D): Master listens to the ladder -> pick rung -> export winner -> ONNX bridge
  (pocket-tts-onnx-export) -> sub_mika_lite_24l spec + voice descriptor -> v2.11.0.

## SESSION 6 RESULTS (2026-12-06) - CORPUS v3 RENDERED + QC'D (500/500)

- Corpus v3 (mika_lines_v3.tsv, 500 sass-forward lines, PS100/WARM95/FIERCE80/FLUSTERED75/
  EXCITED75/SOFT75) rendered on L4 (mika-l4c) through 01b with the verbatim VoiceDesign prompt:
  **500/500 in 13,182s (3.66h)**, 24kHz, zero failures.
- QC (02, no transcribe): **kept=500 rejected=0** (MAX_DUR raised 18->20s for paragraph takes).
- Transcript verification: `02 --transcribe` BREAKS on this image (av>=15 dropped
  `metadata_errors` which faster-whisper's decode_audio still passes). New `03b_verify_openai_whisper.py`
  avoids PyAV entirely (numpy 16k in, openai-whisper base.en on cuda): **mean ratio 0.981,
  below 0.85 = 3** (playful_sass_058 @0.10 = suspicious re-render candidate; soft_purr_500 @0.33
  and excited_358 @0.81 are whisper's own weakness on near-whisper/shout deliveries).
- Harvested: `~/Downloads/mika-voice/mika_corpus_v3_qc.zip` (204MB) -> `corpus_v3/mika_corpus/qc/`
  (500 wavs + metadata.tsv with real text_ratio + qc_report + whisper_report). Session log
  exported to `mika_l4c_session.md`. Teardown VERIFIED (`No active sessions`).
- **CU LAW CORRECTION: L4 measures ~2.4 CU/h** (this session: 4.7h => **11.38 CU**, balance
  600.00 -> 588.62). Prior budgets that assumed ~0.3 CU for an L4 session were wrong - L4 is
  the expensive tier; T4 (~0.5-0.7 CU/h) is the cheap render option. Project total now ~29.1 CU.
  PLAN IMPACT (Session B/C/D): train ~1.5h L4 ~3.6 CU; listen-loop render ~0.5h ~1.2 CU;
  ONNX export ~0.5h ~1.2 CU -> remaining budget ~6 CU, still fine at 588.
- NEXT (Session B): align (~450/50) + 5k steps lr 1e-5, ckpt 500 x10 kept, on L4 or T4.

## SESSION 5 RESULTS (2026-12-05) - TRAINING COMPLETE, MODEL HARVESTED

- 20,000 steps done on L4 (~4.3h, peak GPU 10.9 GiB, loss stable ~-0.26, flow_diag 0.15).
  Trainer auto-exported `/content/runs/mika_finetune/model.safetensors` (**1.34GB** - the official
  distribution artifact; `shrink_checkpoint.py` is shrink-ONLY, not a plain exporter - scar).
- HARVESTED to ~/Downloads/mika-voice/: `trained/model.safetensors` (byte-exact),
  `trained/demo_warm.wav` + `trained/demo_sass.wav` (rendered from checkpoint_00020000 via the
  official runtime + MIKA reference prompt), `trained/mika_lite.yaml`, plus `samples_10k/` vs
  `samples_20k/` before/after takes.
- SCARS: pgrep/pkill patterns SELF-MATCH their own bash wrapper (watcher deadlocked on
  'training/train.py'; a pkill -f 'name' killed its own chain) - use the bracket trick
  `mika_wat[ch]er` and never put the target string bare in the same command line. The L4
  Jupyter kernel ghosts but detached processes + the content API (lbs/download) keep working.
- VM stopped, `No active sessions`, balance **782.16 CU** (project total: 17.76 CU).
- NEXT: Master listens -> export repackage (weights + tokenizer + yaml -> HF ProjectMIKA repo)
  -> module packaging (3 tiers, capability-vs-activation, rotating previews) -> ship.

## SESSION 4 RESULTS (2026-12-04 #4) - CORPUS v2 + TRAINING LIVE

- Recon: official `finetune.yaml` (start_from_pretrained, 20k steps, lr 2e-5, aligned JSONL, 24L en model).
  Data contract: {path,duration,transcript} -> align_data.py (wav2vec2, CUDA/bf16) adds words;
  loader cuts mid-utterance to mint voice-prompt+target pairs (paragraph-length clips are best).
- Corpus v2: mika_lines_v2.tsv (108 paragraph clips, 6 buckets) rendered 1.7B in 46.6 min T4;
  QC 108/108 kept; harvested to ~/Downloads/mika-voice/mika_corpus_v2.zip.
- LESSONS (scars): heredoc layers STRIP TABs (build TSVs/parsers via python with chr(9));
  the fine-tune DataLoader needs batch_size <= valid entries and loader_procs*buckets*bs <= train
  entries -> small corpora use batch 16 + valid stride 6 + loader_procs 1 + num_bucket_batches 1;
  L4 Jupyter kernel can ghost (VM IDLE but exec 'Connection was lost') -> stop + recreate session.
- ALIGN: 90 train / 18 valid, 0 skipped. TRAIN LAUNCHED on L4 (session mika-l4b):
  run_dir=/content/runs/mika_finetune, ckpt every 2500, sample every 10000, ETA ~4.3h (~1.3 it/s).

## SESSION 3 RESULTS (2026-12-04 #3, CPU, ~0 CU) - THE ENCODER HUNT

- **Gated forge unlocked** (HF_TOKEN via `colab exec --env`, never on disk): `pocket-tts
  export-voice` works, BUT it emits a **prompt KV-cache state (3.6MB)** - NOT portable
  (pocket-tts source: precomputed states are out-of-distribution across weights; pass AUDIO).
- **Two tokenizers, two spaces**: pocket-tts internal Mimi -> **1024-dim + bos_before_voice**;
  gradium shipped voices -> **512-dim raw wav latents** `speaker_wavs [1,512,125]`. The public
  `kyutai/mimi` (transformers) DOES emit 512-dim @12.5Hz (124 frames / 9.92s).
- **Gradium publishes NO encoder/tokenizer** (checked their whole HF org: only phonon model
  variants 31m/40m + auto snapshots). The shipped voices were built with a private tool.
- **Transplant battery (04d)**: 3 hypotheses -> 3 phonon demos for ears:
  `~/Downloads/mika-voice/chip_variants/{demo_1_global, demo_2_perdim, demo_3_bosswap}.wav`
  (global std-match = session-1 control; per-dimension z-score transplant; + shipped BOS frame).
- If none carry her timbre: the 256KB chip shortcut is blocked on a private encoder -> the
  **universal tier becomes a TRAINED pocket-tts MIKA** (official `training/` code, corpus ready),
  while the proven Qwen3 tiers ship first. The chip file format itself is fully verified on our side.

## SESSION 2 RESULTS (2026-12-04 #2, CPU + T4, 0.30 CU)

- **Canonical chip path identified but GATED**: `pocket-tts export-voice {audio} {out.safetensors}`
  is the official forge (the files the checkpoint's voices were built with), but it needs the
  **voice-cloning-capable weights from `kyutai/pocket-tts`**, which is a GATED HF repo — accept the
  terms at https://huggingface.co/kyutai/pocket-tts and pass `HF_TOKEN` into the VM. Our session hit
  `ValueError: We could not download the weights for the model with voice cloning`.
- **A/B CLONE RENDERED (fp32 lesson)**: Qwen3-TTS **0.6B Base vs 1.7B Base** zero-shot clones from
  `warm_default_001.wav` (+ exact transcript), 6 lines each, 12 WAVs. fp16 on T4 crashed with
  `probability tensor contains inf/nan` (device-side assert) — **always run Qwen3 clone in fp32**
  (0.6B ≈ 2.4GB, 1.7B ≈ 6.8GB; both fit a 16GB T4).
- Timings (T4 fp32, per ~5s line): 0.6B 10-17s, 1.7B 10-14s — near-parity for one-shot clone
  (the 0.6B advantage is RAM + on-device speed, not cloud wall-clock).
- Artifacts: `~/Downloads/mika-voice/ab/{qwen06b_01..06,qwen17b_01..06}.wav` — Master A/B verdict
  pending.
- NEXT: (1) accept kyutai/pocket-tts terms + HF_TOKEN -> rerun 04b -> canonical mika.bin v2 +
  demo_transformers.wav; (2) A/B verdict decides MIKA-Prime tier (0.6B clone vs 1.7B vs distill).

## SESSION 1 RESULTS (2026-12-04, T4, 1.46 CU) — FULL PIPELINE PROVEN

- **LunaVox C++ path is DEAD upstream**: `build libs` pins `onnxruntime-linux-x64[-gpu]-1.24.4.tgz`
  which 404s on BOTH CUDA-12 and CPU variants (and the CLI needs an interactive menu even with
  `--yes`). Do not retry it until upstream republishes libs. The repo/docs remain for reference.
- **WINNING PATH (shipped in `colab/`)**: official `qwen-tts` library (Alibaba
  `Qwen/Qwen3-TTS-12Hz-1.7B-VoiceDesign`, T4 fp16) for the corpus, and **Phonon runs in
  transformers as `pocket_tts`** (`gradium/phonon-31m-en` = `AutoModelForTextToWaveform`).
- Corpus: **72/72 rendered, 1008.9s total (~14s/line)**, 24kHz, QC 72/72 kept, 0 rejected.
- Chip: reference = 10.00s of WARM_DEFAULT takes -> **Kyutai Mimi encoder** (`kyutai/mimi`,
  `mimi.encoder(...).latents` = [1,512,125] @12.5Hz) -> `mika.bin` **256,000 bytes** [1,512,125].
- **SCALE LAW (critical)**: shipped voices std=0.647, raw Mimi latents std=0.074 -> multiply by
  **8.749** to match the checkpoint's distribution before writing the .bin (script auto-detects
  the factor from a shipped voice). Unscaled latents are distributionally wrong.
- The pocket_tts tokenizer ships **decoder-only** (`encoder_config=None`): voices MUST be
  precomputed latents; feed them via `processor(text=..., audio_prompt_latents=[tensor])`
  (2D `(125,512)` rows, no batch dim). Demo decode: `processor.decode(gen.audio_latents)`.
- Artifacts (local): `~/Downloads/mika-voice/{mika.bin, demo_mika.wav, manifest.tsv,
  metadata.tsv, 6 bucket samples}`. Master listened: (pending verdict)
- NEXT: app-side cartridge (`sub_mika_voicechip` + `mika_companion` descriptor) OR iterate the
  chip (different ref takes / scale sweep / fine-tune later).

## Session-1 VERIFY list

- `pip install lunavox` Linux wheel + `lunavox bootstrap` on Colab (build deps: cmake/gcc/Ninja).
- Python API shape of `lunavox.runtime` (Engine / Voice / SynthesisParams) and how `design` mode is
  constructed in Python (CLI fallback is written into the script).
- `gradium/phonon-31m-en` transformers API: how the processor encodes reference audio into
  `audio_prompt_latents`; whether a voice-builder script ships upstream (check gradium GitHub).
- Exact dtype/frame-count parity against a shipped ROM-17 voice `.bin`.
- Qwen3-TTS output sample rate (expect 24000 Hz; QC enforces it).
