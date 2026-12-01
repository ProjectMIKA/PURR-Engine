# ZONOS1 Studio — bring-up playbook (runtime announced, not yet published)

**Status (2026-12-01):** Zyphra's HF model card for `Zyphra/ZONOS1-GGUF` documents `zonos1.cpp` in
full (CLI, HTTP server, desktop app, quantization tooling, benchmarks), but **`github.com/Zyphra/zonos1.cpp`
returns 404** and HF hosts only the weights (`zonos1-f16/q8_0/q4_k.gguf`, `dac.gguf`, `spk-encoder.gguf`).
Until the repo publishes, PURR keeps ROM-19 / SUB-19A **listed but download-gated** (`PurrNativeGates`,
v2.8.1) so nobody burns ~3.1GB on an engine that cannot run.

## Why we do NOT hand-port it

ZONOS1 is a full TTS pipeline (espeak-ng phonemization → prefix conditioner → 1.6B dense transformer
with classifier-free guidance → DAC-44kHz vocoder → ResNet293 speaker encoder). Writing that in ggml
C++ from scratch is a multi-week native project with no upstream reference — "more compute" does not
write C++. Zyphra's own port is imminent; wait for it, then port like ZONOS3.

## The moment the repo publishes — port steps (proven ZONOS3 recipe)

1. **Inspect** the repo layout: `CMakeLists.txt`, ggml dependency (submodule vs system), espeak-ng
   linkage (dlopen? vendored data?), release assets (the card promises `start-zonos1` launcher archives).
2. **CI fetch step** in `.github/workflows/build-android-apk.yml`: sparse clone + pinned ggml, mirroring
   the ZONOS3 fetch (see "Fetch ZONOS3 Native Engine Sources"). Same NDK pin (27.0.12077973) — the
   libc++ split-brain law applies.
3. **CMake targets**: static libs (`purr_z1_core` etc.) + `purr_zonos1_jni` SHARED target; keep the
   engine self-contained, link `c++_shared` last, `--no-undefined` stays on.
4. **JNI bridge**: extend `app/src/main/cpp/zonos/…` → `Zonos1NativeBridge` (`nativeCreate`,
   `nativeSynthesize(handle, text, referencePath, emotionAxes, speakingRate, languageHint, nThreads)`,
   `nativeGetLastError`, `nativeDestroy`). The Kotlin adapter (`Zonos1TtsEngine`) already expects this
   surface — only the stub stubs go away.
5. **Data requirements**: ROM-19 spec already carries `dac.gguf` (254MB) + `spk-encoder.gguf` (198MB)
   as extraAssets; espeak-ng-data — reuse PURR's shared `models/sherpa/shared_espeak/espeak-ng-data`
   if the runtime accepts a data-dir, else vendor the minimal set. Verify at act time.
6. **Un-gate checklist**: remove the ids from `PurrNativeGates.RUNTIME_UNPUBLISHED`; delete
   `NATIVE_PENDING_MESSAGE` from `Zonos1TtsEngine`; update the ROM-19 catalog copy; add a
   `PurrZonos1CatalogTest` equivalent; RELEASE_NOTES entry.
7. **Ship**: NDK audit step stays; expect 2–3 CI scar loops like ZONOS3 (`gh run view --log-failed`).

## Standing monitor

A Gemini work package (`docs/gemini-backlog/05-zonos1-runtime-watch.md`) keeps a weekly check on
`https://github.com/Zyphra/zonos1.cpp` + the HF card diff, and pre-reads the repo the day it lands.
