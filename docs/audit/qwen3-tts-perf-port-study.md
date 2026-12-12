# 🔬 Qwen3-TTS performance port study — Markon101 upstream intelligence

> Started 2026-12-12 by Mika (Cline). Status: **RESEARCH ONLY — no code changed.**
> Second-pass verification 2026-12-12 (fresh context): every quoted number re-checked against the live repo docs
> — all matched (§10). Two corrections folded in: upstream license defect (§7.2) + fixed-build scope (§7.1).
> Sources: [`Markon101/qwen3-tts.cpp`](https://github.com/Markon101/qwen3-tts.cpp) (branch `experimental/npu-max`, MIT fork of `CHE3MZ/qwen3-tts.cpp`)
> and [`Markon101/s25-ultra-compute-lab`](https://github.com/Markon101/s25-ultra-compute-lab) (MIT, S25 Ultra / Snapdragon 8 Elite SM8750 research lab).
> Every number below is quoted from that project's own audit docs — **not measured by us**. Re-measure before shipping a claim.

## 0. Why this matters to us

Our Qwen3-TTS lane is `Qwen3TtsEngine.kt` → `libpurr_qwen3_jni.so` → **LunaVox** (`Lux-Luna/LunaVox` @ `ae5db5cd`) +
**llama.cpp b8470** (talker + 15-step code predictor, GGUF `q5_k`) + **ONNX Runtime 1.31.1 CPU EP** (ECAPA speaker
encoder, Mimi codec encoder, Codec24Hz vocoder). Markon101's fork is *the same architecture*, re-implemented on raw
ggml with a full measurement + parity discipline and an NPU-Max backend. So its findings transfer as **algorithms,
patches and gates** — not as artifacts (see §6 "do NOT port").

## 1. The single highest-value import: reference-conditioning cache (ICL)

**Their fix** (`01bf80e`, documented in `docs/FORK_AUDIT.md`): `Qwen3TTS` caches the extracted **ECAPA speaker
embedding** and the **Mimi ICL reference codec frames** for one active reference voice (≤30 s), keyed by loaded
model + tokenizer paths **and** `memcmp` of the normalized `ref_samples`, invalidated on `unload_models()` or any
reference change.

**Our state:** `Qwen3TtsEngine.synthesizeChunk()` calls `Qwen3NativeBridge.nativeSynthesizeClone(handle, text,
refWavPath, refText, …)` **once per text chunk**. Nothing in the JNI or the LunaVox C API carries reference
conditioning across calls, so every chunk re-reads the WAV, re-resamples, re-runs ECAPA and re-runs the Mimi
reference encoder for the *same* frozen clone. Manga Dub Studio renders hundreds of lines with **locked
per-character clones** (clone-lock on a fixed 192-char reference) — that is the worst-case multiplier: identical
reference, encoded over and over.

**Expected win:** eliminates one ECAPA + one Mimi encode + one WAV decode *per chunk after the first*. Pure overhead
removal — zero quality risk, bit-identical conditioning by construction. Cheap to prove: log wall-clock of the
reference stage before/after.

**Design note from their guard:** invalidation must key on reference identity, not just path — the character-alternation
scar in our own RELEASE_NOTES (engine destroy/reload on clone↔design switches) is the same disease at a larger scale.
Cache an **LRU of 2–4 voices**, not one, so alternating characters stay warm.

## 2. Vocoder: bounded windows, left context, and the prefix-trim trap

Their launcher exposes `--vocoder-chunk-frames` **17..256** (default **100**), being the total codec frames
admitted to one vocoder graph **including up to 16 frames of replayed left context**. Consequences they document:
- A larger window changes **first-audio latency and total completion separately** — measure both.
- Overlap is an *approximation* of past context → **seam quality needs a matched listening pass**; NRMSE alone lies.
- Their ICL streaming fix: `decode_codes_streaming` takes `trim_prefix_frames = n_ref_frames` so callbacks never emit
  the reference audio prefix; verified `icl_trim_callback_bit_exact: true` (concatenated callback samples ==
  `result.audio` bit-for-bit). **This is the exact bug class we would hit** the moment we stream a cloned voice:
  the reference WAV leaks into the first output buffer.

**Our state:** whole-chunk decode into a single `FloatArray`, no streaming callback, no left-context window control.
Also relevant: `provider_policy_android.cpp` pins the decoder to **CPU EP with `ORT_ENABLE_BASIC`**, arena/mem-pattern
disabled — a deliberate dodge around `NhwcTransformer → NhwcFusedConv` rewriting FP16 Conv nodes. That is a
correctness-driven downgrade whose cost we have never measured.

**Their measured vocoder placement** (24-frame window, short background case, vocoder work only):

| Backend | compute time / 24 frames | vs HTP |
|---|---|---|
| Hexagon HTP | **398.3 ms** | 1.00× |
| Adreno 830 OpenCL | 1,070.9 ms | 2.69× slower |
| ARM CPU (native conv) | 1,896.6 ms | 4.76× slower |

Plus: "correctness depended on the activation" — matching the intended **tanh GELU** dropped vocoder NRMSE vs OpenCL
from `0.0518` to `≈0.00130`. Same class of bug as our fp16/NHWC graph-optimization dodge: the kernel you *think* you
are running may not be the kernel the model was trained against.

## 3. Placement headroom we are leaving on the table

Their end-to-end (SM8750, 0.6B, `npu-max.sh --profile htp`):

| Stage | Nodes / splits | Note |
|---|---|---|
| Speaker encoder | HTP=760, CPU=0, splits=1 (**141 ms**) | 4.2× vs CPU 591 ms, cosine 0.99999971 |
| Talker transformer | HTP=815 prefill / 759 step, **0 CPU** | 100 % on HTP |
| Code predictor | HTP=149 prefill / 138 step, **0 CPU** | after fusions: 139 / 108 |
| Neural vocoder | HTP=1,609, CPU=0, splits=1 | see §2 |
| Speech-code parity | — | **bit-exact SHA-256 match across all backends** |
| RSS / GPU temp | ~1.25 GB / **56.9 °C** | vs OpenCL ~1.40 GB / 81.5 °C (GPU dormant) |

Token generation, 32-frame fixed-work cells (per-frame medians):

| Cell | ms/frame | frames/s | reduction vs baseline |
|---|---:|---:|---:|
| 0.6B HTP | **50.40** | 19.84 (1.59× RT) | −6.29 % |
| 1.7B HTP | **68.14** | 14.67 (1.17× RT) | −6.21 % |
| 0.6B OpenCL | 72.18 | 13.85 | −18.48 % |
| 1.7B OpenCL | 91.67 | 10.91 | −10.81 % |

Profiling law: **the code predictor (15 sequential passes/frame) is ~71 % of generation time; the talker ~27 %.** Any
talker-side micro-optimization is rounding error next to predictor work. We should confirm we see the same split
before investing (our thread count is `availableProcessors().coerceIn(2, 6)`).

**Importantly:** `ggml/src/ggml-hexagon/ggml-hexagon.cpp` is **native FastRPC shared memory + a DSP op queue — it does
not invoke QNN graph compilation.** So the HTP path is *not* a QAIRT/QNN graph-compile problem; it is a ggml backend.
Licensing and packaging implications still need a Master ruling (§7).

## 4. Talker / predictor graph work (portable in principle, invasive here)

Their default-enabled optimizations (all in their own `tts_transformer.cpp` / `.h`):
1. **Pre-concatenated `attn_qkv`** (`[attn_q|attn_k|attn_v]`) and **`ffn_gate_up`** — one `ggml_backend_tensor_set` per
   tensor. Cost: **+55.7 MB RAM**. Required by OpenCL `Q8_0` (splits `d` scales / `qs` quants in the CL buffer).
2. **Fused QKV matmul + contiguous `ggml_view_3d` slices** → `20 → 5` matmul dispatches per predictor step.
3. **`ggml_swiglu` / `ggml_swiglu_split`** replacing separate gate/up matmuls and `silu`+`mul`.
4. **Strided KV cache views** read directly → removes **10 `ggml_cont` copy nodes** per predictor step.
5. **15 persistent `ggml_backend_sched_t` plans** (`code_pred_plans[0..14]`) — each predictor step has fixed shapes, so
   pre-allocating kills **14 graph reconstructions + 14 alloc/reset cycles per frame**.
6. Fast host token sampling: `thread_local` scratch, skip `expf` on `-INFINITY` logits, no per-step `vector<float>`.
Net: predictor step HTP nodes **138 → 108** (0.6B, −420 ops/frame) and **140 → 110** (1.7B).

**Our reality:** we ride llama.cpp b8470, so items 1–5 are *not* drop-in — llama.cpp rebuilds its compute graph per
`llama_decode` call and shapes its own KV views. Item 5 is the one worth studying: **15 predictor steps per frame × one
graph build each** is a real tax, and their −6 % (fusion + plan reuse, before any NPU) bounds the prize. Treat as a
**patch-the-runtime research spike**, gated behind §5 measurements. Item 6 (host sampling) is cheap and self-contained.



## 5. Process imports — the highest-leverage thing on this page

These cost almost nothing and would have saved us the pocket-tts arc:

1. **Bit-exact parity gate per backend.** Their 6-cell matrix (0.6B/1.7B × CPU/HTP/OpenCL) pins fixed text + fixed
   seed, then asserts **codec-code SHA-256** equality and vocoder **cosine/NRMSE** within tolerance. We have *zero*
   such gate for the Qwen lane. Our pocket-tts scar (EOS head + int8 cliffs — "every fix validated on x86 while ARM
   int8 keeps finding new cliffs") is the identical failure class, and their ICL regression proves it generalizes:
   **prefill cosine 0.99999 while single-token decode cosine = 0.056**, a defect invisible to any "sounds fine on my
   machine" check.
2. **Foreground-only benchmarking.** All their historical timing tables were taken while Termux was backgrounded
   (`cpuset` restriction, clock throttling) and they explicitly **retract them as background observations**. Any
   PURR perf number must assert `/proc/self/cpuset == /top-app` throughout the run, or it does not get published.
3. **Protected baseline.** They keep `.cache/npu-max/protected-baseline.json` (5 hashes) and re-verify before *and*
   after every experiment — "never replace the baseline merely to test a change". Cheap insurance against silently
   re-pinning a model SHA to make CI green.
4. **Invocation-error vs regression.** Their doc records that `QWEN3_TTS_MAX_VOCODER=1` is mandatory or the vocoder
   graph splits ~90 ways → `Vocoder decode failed` **on the known-good build too**. Same trap as our own
   "changed the launcher env, got a fake regression".

## 6. do NOT port

- **GGUF artifacts / conversion scripts.** Their fork explicitly warns "older GGUFs are incompatible; you must use the
  included Python conversion scripts", and their converter supports **f16 / f32 / q8_0 only** (K-quants unsupported).
  Our manifest pins `wkwong/Lunavox-Qwen3-TTS-GGUF` **q5_k** SHA-256s. So: algorithm-level port only.
- **CoreML code-predictor path** (Apple-only, no-ops elsewhere).
- **`--server` JSON-line mode** — irrelevant in-process; though the RFC 8259 lexer fix is a fine reference if we ever
  shell out.
- **F16 as a default.** Their own reference table: F16 vs Python f32 gives codes matching only **CB0 ~81 %,
  CB1-4 ~84 %** (perceptually equivalent, numerically divergent). Our pocket-tts scar says exactly this is what bites
  on ARM.
- Their 15-plan scheduler code verbatim — different runtime (raw ggml, not llama.cpp).

## 7. Open decisions for Master

1. **Hexagon HTP spike — yes/no?** Biggest ceiling (vocoder 4.8× vs CPU, 2.7× vs Adreno; GPU dormant at 56.9 °C;
   lower RSS). Costs: vendoring Hexagon SDK headers + `rpcmem` (Qualcomm terms ≠ MIT), a ggml backend we do not
   control, and an 8 MiB VTCM ceiling. **Concurrency law if we do: never run talker and vocoder on HTP in parallel** —
   two HTP sessions contend for VTCM and hit FastRPC/QURT arbitration locks; they use `mixed` (talker HTP + vocoder
   OpenCL) for pipelined streaming.
   **Scope caveat (second pass):** on the `src1_spad`-fixed build (GGML `717597a2`) their own report lists **plain
   non-ICL TTS / 1.7B / OpenCL+`mixed` / server / batch as NOT yet exercised** with **no measured speed comparison**
   ("user report, not a measurement"). A spike must re-run their 6-cell parity matrix before trusting any timing —
   and note their finding that a fresh `experimental/npu-max` checkout no longer carries the defect.
2. **License ledger — CORRECTED on second pass.** Both repos *carry* MIT license files but the fork's own
   THIRD-PARTY ACKNOWLEDGEMENTS admit the true upstream — `predict-woo/qwen3-tts.cpp` — has **"No license specified
   by upstream author"**; CHE3MZ re-published it under MIT "with the intent of open-source distribution". That grant
   is shaky for the *inherited* code: unlicensed upstream defaults to all-rights-reserved so **vendoring fork source
   imports provenance we cannot clear**. Consequences: (a) §6's "algorithm-level port only" is now a LEGAL boundary —
   not an engineering preference; import *ideas / measurements / process* (not copyrightable) — never their source.
   (b) The compute lab's MIT covers Markon101's *original* code/docs — clean for reference reading. (c) ggml's
   `ggml-hexagon` backend is MIT (ggml-org) but building it needs Qualcomm's Hexagon SDK/QAIRT + FastRPC runtime —
   *not* MIT; needs an explicit NOTICE entry plus a redistributability call (unchanged from the first pass). Our
   existing `NOTICE` already carries the LunaVox/Qwen attribution (re-verified this session) so Hexagon SDK/QAIRT is
   the only NEW ledger item.
3. **Do we buy the parity gate into CI?** The CPU-only cell runs on the existing GH runner; GPU cells stay a manual
   device checklist.

## 8. Recommended sequence (measurement first, always)

| # | Phase | Effort | Risk | Why this order |
|---|---|---|---|---|
| P0 | **Parity + bench harness**: fixed text/seed, codec-code SHA, vocoder cosine, `/top-app` assertion, per-stage timings (ECAPA / Mimi / talker / predictor / vocoder) | 1–2 d | none | Every later claim needs it, and it finally tells us where our 0.6B time actually goes (is the predictor really ~71 % for us?) |
| P1 | **Reference-conditioning cache** (LRU 2–4 voices, identity-keyed) | 1–2 d | very low | §1 — pure overhead, bit-identical output, biggest Manga-Dub wall-clock win |
| P2 | **Vocoder windows + streaming** with `trim_prefix_frames` for ICL | 3–5 d | medium | §2 — first-audio latency + peak RSS; needs the bit-exact trim gate from P0 |
| P3 | **Decoder placement experiments**: fp32 decoder + `ORT_ENABLE_ALL`, NNAPI EP, XNNPACK; tanh-GELU check | 2–3 d | medium | §2/§3 — 2.7–4.8× vocoder headroom with no HTP dependency |
| P4 | **ggml CPU tuning**: `-mcpu=oryon-1` (compiler-flag-guarded, as they did with `QWEN3_TTS_AARCH64_MCPU`), flash-attn on decode, thread sweep, host sampling scratch reuse | 1 d | low | §4 item 6 + their AArch64 tuning commit; cheap and measurable |
| P5 | **Predictor graph plans** in llama.cpp (only if P0 shows the predictor dominates) | weeks | high | §4 item 5 — real prize, invasive patch |
| P6 | **Hexagon HTP** (only after P1–P4 are banked and Master rules on §7) | weeks | high | largest ceiling, largest commitment |

## 9. Verbatim scar quotes worth remembering

> "the over-generation is IN THE MODEL … int8 perturbations were randomly masking/unmasking it — THAT is the
> whack-a-mole, finally explained." — our own HANDOFF #8 (pocket-tts)

> "Rows 3 and 6 fail on all eight decode steps while prefill and the 216-position forward pass still match
> (cosine 0.99999), i.e. the defect is confined to single-token decode." — their ICL report

Two different projects, one law: **the decode step is where numerics break, and only a per-backend bit-exact gate
finds it.** That is the import that outranks every optimization in this document.


## 10. Second-pass verification (2026-12-12, fresh context)

Every number in §1–§6 was re-derived from the live repos (raw.githubusercontent.com / branch `experimental/npu-max`)
by an independent session pass before this document was committed:

| Claim | Source re-checked | Result |
|---|---|---|
| Vocoder 398.3 / 1,070.9 / 1,896.6 ms per 24 frames (§2) | `NPU_MAX_BACKEND_AUDIT.md` §4 | ✅ match |
| Token-gen 50.40 / 68.14 / 72.18 / 91.67 ms per frame (§3) | `TOKEN_GENERATION_AUDIT.md` foreground bench | ✅ match |
| Speaker encoder 141 ms vs CPU 591 ms, cosine 0.99999971 (§3) | `NPU_MAX_BACKEND_AUDIT.md` §4 | ✅ match |
| Predictor ≈71 % / talker ≈27 % of generation time (§3) | README "Profiling" | ✅ match |
| Ref-conditioning cache semantics, commit `01bf80e` (§1) | `FORK_AUDIT.md` item 3 | ✅ match |
| Vocoder windows 17–256 incl. 16-frame left context (§2) | `FORK_AUDIT.md` | ✅ match |
| `src1_spad` ICL regression, decode-only failure (§9) | `docs/performance/icl-regression-20261110/REPORT.md` | ✅ verbatim |
| GGUF incompatibility + f16/f32/q8_0-only converter (§6) | README "Important" + Model Setup | ✅ match |
| `QWEN3_TTS_AARCH64_MCPU=oryon-1` (§4 / P4) | `FORK_AUDIT.md` resolved improvements | ✅ match |

**Corrections folded in on this pass:**

1. **§7.2 license** — the fork's THIRD-PARTY ACKNOWLEDGEMENTS state upstream `predict-woo/qwen3-tts.cpp` has
   *"No license specified by upstream author"*; the MIT re-publication is CHE3MZ's own act. Algorithm and
   measurements import only.
2. **§7.1 scope** — the fixed build is verified only for 0.6B HTP ICL long-form (probe + end-to-end render + user
   listening pass); plain TTS / 1.7B / OpenCL / server / batch unexercised, no speed comparison exists.
3. Primary-source confirmation for §5 item 4: their e2e gate needs `QWEN3_TTS_MAX_VOCODER=1` or the vocoder graph
   splits ~90 ways and fails **on the known-good build too** (invocation error, not a regression).
