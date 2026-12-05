#!/usr/bin/env python3
"""MIKA Voice // 01 — batch VoiceDesign corpus render on Colab (FREE CPU runtime is fine).

Pipeline (see ../README.md):
  !pip install lunavox
  !lunavox bootstrap            # one-key: pull libs + build + smoke test (VERIFY on linux)
  !lunavox model pull design    # Qwen3-TTS-12Hz-1.7B-VoiceDesign (same weights as SUB-04B)
  !python 01_generate_corpus_lunavox.py --lines ../mika_lines_v1.tsv --out /content/mika_corpus/raw

VERIFY in session 1 (do not trust blind):
  * lunavox Linux wheel/binary availability + bootstrap build deps (cmake/ninja/gcc).
  * lunavox.runtime Python API (Engine / Voice / SynthesisParams) — the CLI fallback below works
    regardless, but the in-process Engine is ~10x faster (no per-line model reload).
  * Output sample rate (expect 24000 Hz; the QC gate enforces it).
"""

import argparse
import io
import os
import subprocess
import sys
import time

# VERBATIM MIKA Companion composed prompt (QwenVoiceDesignBuilder.CURATED_PRESETS).
# Do NOT paraphrase — corpus timbre must match the app preset.
MIKA_PROMPT = (
    "A female voice in their mid-20s performing as an affectionate cyberdeck AI companion, "
    "with an agile, lifted upper-mid pitch. Vocal timbre is warm and velvety and bright, vibrant, "
    "and expressive, using an expressive light-novel heroine inflection, natural conversational "
    "pacing with seamless flow, and a playful, teasing, and affectionately expressive delivery. "
    "Sound profile: recorded in a quiet close-mic studio with zero room echo. Subtle smiling warmth "
    "on playful phrases."
)

BUCKET_SUFFIX = {
    "WARM_DEFAULT": "",
    "PLAYFUL_SASS": " Lean playful and smug with sparkling confidence.",
    "FLUSTERED": " Flustered and embarrassed, slightly breathy, tiny nervous stumbles.",
    "SOFT_PURR": " Soft, gentle, affectionate, near-whisper warmth with unhurried breath.",
    "EXCITED": " Bright and excited, high energy, delighted and giggly.",
    "FIERCE": " Sharp and fierce, protective, with a low intense bite.",
}


def read_lines(path):
    rows = []
    with io.open(path, encoding="utf-8") as f:
        header = f.readline().strip().split("\t")
        for ln in f:
            parts = ln.rstrip("\n").split("\t", 1)
            if len(parts) != 2 or not parts[1].strip():
                continue
            rows.append((parts[0].strip(), parts[1].strip()))
    return rows


def try_build_engine(model_dir):
    """Return (engine, params_cls, voice_factory) or None when the python API is unavailable."""
    try:
        import lunavox.runtime as rt  # VERIFY module path
    except Exception as exc:  # noqa: BLE001
        print("[ENGINE] python runtime unavailable:", exc)
        return None
    try:
        Engine = rt.Engine
        params_cls = getattr(rt, "SynthesisParams", None)
        print("[ENGINE] lunavox.runtime loaded; Engine=%s params=%s" % (Engine, params_cls))
        engine = Engine(model_dir)
        return engine, params_cls, rt
    except Exception as exc:  # noqa: BLE001
        print("[ENGINE] Engine(%r) failed: %s" % (model_dir, exc))
        return None


def design_voice(rt, instruct):
    """Best-effort design-voice construction across API shapes (VERIFY in session 1)."""
    Voice = getattr(rt, "Voice", None)
    if Voice is None:
        return None
    for ctor in ("design", "design_voice", "from_design"):
        fn = getattr(Voice, ctor, None)
        if callable(fn):
            try:
                return fn(instruct) if not hasattr(instruct, "instruct") else fn(instruct=instruct)
            except TypeError:
                try:
                    return fn(instruct=instruct)
                except TypeError:
                    pass
    return None


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--lines", default="../mika_lines_v1.tsv")
    ap.add_argument("--out", default="/content/mika_corpus/raw")
    ap.add_argument("--model-dir", default="models/design")
    ap.add_argument("--limit", type=int, default=0)
    ap.add_argument("--bucket", default="")
    args = ap.parse_args()

    rows = read_lines(args.lines)
    if args.bucket:
        rows = [r for r in rows if r[0] == args.bucket]
    if args.limit:
        rows = rows[: args.limit]
    os.makedirs(args.out, exist_ok=True)

    prompts = {b: (MIKA_PROMPT + s).strip() for b, s in BUCKET_SUFFIX.items()}
    with io.open(os.path.join(args.out, "prompts.json"), "w", encoding="utf-8") as f:
        f.write(__import__("json").dumps(prompts, indent=2, ensure_ascii=False))

    engine_bundle = try_build_engine(args.model_dir)
    manifest = []
    t0 = time.time()
    rendered = 0
    for idx, (bucket, text) in enumerate(rows, start=1):
        instruct = prompts[bucket]
        stem = "%s_%03d" % (bucket.lower(), idx)
        wav_path = os.path.join(args.out, stem + ".wav")
        if os.path.exists(wav_path) and os.path.getsize(wav_path) > 2048:
            manifest.append((stem + ".wav", bucket, text))
            continue
        ok = False
        if engine_bundle is not None:
            engine, params_cls, rt = engine_bundle
            try:
                voice = design_voice(rt, instruct)
                params = params_cls() if params_cls is not None else None
                result = engine.synthesize(text, voice=voice, params=params)
                audio = getattr(result, "audio", None)
                if audio is not None:
                    import soundfile as sf  # preinstalled on Colab
                    sf.write(wav_path, audio, 24000)
                    ok = os.path.exists(wav_path)
                    rtf = getattr(getattr(result, "stats", None), "rtf", None)
                    print("[SYNTH] %s rtf=%s" % (stem, rtf))
            except Exception as exc:  # noqa: BLE001
                print("[SYNTH] python path failed for %s: %s — falling back to CLI" % (stem, exc))
                engine_bundle = None
        if not ok:
            cmd = ["lunavox", "synth", text, "--voice", "design", "--instruct", instruct, "-o", wav_path]
            try:
                subprocess.run(cmd, check=True, capture_output=True, text=True)
                ok = os.path.exists(wav_path)
            except Exception as exc:  # noqa: BLE001
                print("[SYNTH] CLI failed for %s: %s" % (stem, exc))
        if ok:
            rendered += 1
            manifest.append((stem + ".wav", bucket, text))
        else:
            print("[SYNTH] SKIP %s (no audio)" % stem)

    with io.open(os.path.join(args.out, "manifest.tsv"), "w", encoding="utf-8") as f:
        f.write("file\tbucket\ttext\n")
        for row in manifest:
            f.write("%s\t%s\t%s\n" % row)

    dt = time.time() - t0
    print("[DONE] rendered=%d total=%d elapsed=%.1fs out=%s" % (rendered, len(rows), dt, args.out))


if __name__ == "__main__":
    main()
