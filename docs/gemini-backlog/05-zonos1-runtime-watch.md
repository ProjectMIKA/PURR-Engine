# 05 — ZONOS1 Runtime Watch (Gemini offload package)

**Purpose:** monitor Zyphra's `zonos1.cpp` publication and prep the port survey the day it lands.
**Contract:** drafts only, never direct commits; do NOT attempt a from-scratch port (see
`docs/zonos1-bringup-playbook.md` — "Why we do NOT hand-port it").

## Recurring check (weekly / on Master's notice)
1. `https://github.com/Zyphra/zonos1.cpp` → note HTTP status (404 today), or if it exists:
   description, license, last commit, release assets.
2. `https://huggingface.co/Zyphra/ZONOS1-GGUF/raw/main/README.md` → diff against the saved copy;
   note any new "runtime available / download the launcher" language.
3. Write a dated entry in `docs/audit/zonos1-watch.md` (create on first run): date, repo status,
   card changes, verdict (WAITING / PUBLISHED).

## When PUBLISHED (draft only — hand to Master)
Produce `docs/audit/zonos1-port-survey.md` covering, from the REAL repo:
- Build system: CMake targets, external deps, espeak-ng strategy, pinned ggml.
- Release assets: prebuilt binaries? launcher? what exactly.
- API surface: how text→codes→waveform is driven; speaker-encoder contract (dim, sample rate).
- Delta vs our stubs: `Zonos1NativeBridge` method list vs the real API; `Zonos1TtsEngine`
  expectations (`isSpecDownloaded` files: `zonos1-q8_0.gguf`, `dac.gguf`, `spk-encoder.gguf`).
- Estimate: CI fetch + CMake + JNI + adapter effort, expected scar loops.

## Never
- No commits. No un-gating `PurrNativeGates`. No copy of ROM-18 code into ROM-19 paths.
