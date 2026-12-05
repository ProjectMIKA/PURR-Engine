#!/usr/bin/env python3
"""MIKA Voice // 01b — corpus render via the OFFICIAL Qwen3-TTS library (qwen-tts).

Same weights as SUB-04B (Qwen/Qwen3-TTS-12Hz-1.7B-VoiceDesign), same MIKA Companion prompt,
T4-accelerated. Replaces the LunaVox path (its prebuilt-lib pins 404 upstream as of 2026-12-04).

  !pip install -q qwen-tts
  !python 01b_generate_qwen_tts.py --lines mika_lines_v1.tsv --out /content/mika_corpus/raw
"""
import argparse, io, os, time
import numpy as np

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
        f.readline()
        for ln in f:
            parts = ln.rstrip("\n").split("\t", 1)
            if len(parts) == 2 and parts[1].strip():
                rows.append((parts[0].strip(), parts[1].strip()))
    return rows

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--lines", default="mika_lines_v1.tsv")
    ap.add_argument("--out", default="/content/mika_corpus/raw")
    ap.add_argument("--limit", type=int, default=0)
    ap.add_argument("--bucket", default="")
    ap.add_argument("--model-id", default="Qwen/Qwen3-TTS-12Hz-1.7B-VoiceDesign")
    args = ap.parse_args()
    os.makedirs(args.out, exist_ok=True)

    rows = read_lines(args.lines)
    if args.bucket:
        rows = [r for r in rows if r[0] == args.bucket]
    if args.limit:
        rows = rows[: args.limit]

    import json, torch, soundfile as sf
    from qwen_tts import Qwen3TTSModel
    prompts = {b: (MIKA_PROMPT + s).strip() for b, s in BUCKET_SUFFIX.items()}
    with io.open(os.path.join(args.out, "prompts.json"), "w", encoding="utf-8") as f:
        f.write(json.dumps(prompts, indent=2, ensure_ascii=False))

    print("[LOAD] %s (fp16 cuda)..." % args.model_id, flush=True)
    model = Qwen3TTSModel.from_pretrained(args.model_id, device_map="cuda", dtype=torch.float16)
    print("[LOAD] ready", flush=True)

    manifest = []
    t0 = time.time()
    for idx, (bucket, text) in enumerate(rows, start=1):
        stem = "%s_%03d" % (bucket.lower(), idx)
        wav_path = os.path.join(args.out, stem + ".wav")
        if os.path.exists(wav_path) and os.path.getsize(wav_path) > 2048:
            manifest.append((stem + ".wav", bucket, text))
            continue
        ts = time.time()
        try:
            wavs, sr = model.generate_voice_design(
                text=text, instruct=prompts[bucket], language="English"
            )
            sf.write(wav_path, np.asarray(wavs[0], dtype=np.float32), sr)
            print("[SYNTH] %s ok %.2fs (sr=%d) [%d/%d]" % (stem, time.time() - ts, sr, idx, len(rows)), flush=True)
            manifest.append((stem + ".wav", bucket, text))
        except Exception as exc:
            print("[SYNTH] %s FAILED: %s" % (stem, exc), flush=True)

    with io.open(os.path.join(args.out, "manifest.tsv"), "w", encoding="utf-8") as f:
        f.write("file\tbucket\ttext\n")
        for row in manifest:
            f.write("%s\t%s\t%s\n" % row)
    print("[DONE] rendered=%d/%d elapsed=%.1fs" % (len(manifest), len(rows), time.time() - t0), flush=True)

if __name__ == "__main__":
    main()
