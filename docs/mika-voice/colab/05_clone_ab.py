#!/usr/bin/env python3
"""MIKA Voice // 05 — Qwen3-TTS clone A/B: 0.6B Base vs 1.7B Base, same MIKA reference.

Answers: does the 0.6B clone keep enough of MIKA to be the Prime tier? (2.5-3x faster, less RAM.
Training does NOT speed inference — size/quant does; training buys identity + prefill savings;
distillation 1.7B->0.6B is the real speed-by-training play if the A/B shows a quality gap.)

  refs: warm_default_001.wav + its exact transcript (ground truth from mika_lines_v1.tsv)
  models: Qwen/Qwen3-TTS-12Hz-0.6B-Base / -1.7B-Base (IDs verified via huggingface_hub)
  lines: 6 representative lines across buckets -> qwen06b_*.wav + qwen17b_*.wav for Master A/B
Run (T4): python3 05_clone_ab.py --ref warm_default_001.wav --out /content/mika_ab
"""
import argparse, io, os, time

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--ref", required=True)
    ap.add_argument("--ref-text", required=True)
    ap.add_argument("--out", default="/content/mika_ab")
    ap.add_argument("--dtype", default="float32")
    ap.add_argument("--model-06b", default="Qwen/Qwen3-TTS-12Hz-0.6B-Base")
    ap.add_argument("--model-17b", default="Qwen/Qwen3-TTS-12Hz-1.7B-Base")
    args = ap.parse_args()
    os.makedirs(args.out, exist_ok=True)
    import torch, soundfile as sf, numpy as np
    from huggingface_hub import model_info
    from qwen_tts import Qwen3TTSModel

    lines = [
        "Welcome back, Master. The deck is warm, the queue is empty, and I missed you.",
        "Nya ha! Another flawless catch by yours truly. You may thank me with chin scratches.",
        "W-wait, that was not supposed to compile! I mean, good job, but still!",
        "Purr... there you go. Breathe with me for a moment. Just a moment.",
        "It works! It works! Master, get in here, we are geniuses!",
        "Back away from his work. Slowly. I am not asking twice.",
    ]
    for mid in (args.model_06b, args.model_17b):
        try:
            print("[OK]", mid, "->", model_info(mid).id)
        except Exception as e:
            print("[MISS]", mid, e)
    tag = {args.model_06b: "qwen06b", args.model_17b: "qwen17b"}
    dtype = torch.float32 if args.dtype == "float32" else torch.float16
    for mid in (args.model_06b, args.model_17b):
        print("[LOAD]", mid, "dtype=", args.dtype, flush=True)
        model = None
        try:
            model = Qwen3TTSModel.from_pretrained(mid, device_map="cuda", dtype=dtype)
            for i, text in enumerate(lines, 1):
                stem = "%s_%02d" % (tag[mid], i)
                path = os.path.join(args.out, stem + ".wav")
                if os.path.exists(path) and os.path.getsize(path) > 2048:
                    continue
                ts = time.time()
                wavs, sr = model.generate_voice_clone(text=text, language="English",
                                                      ref_audio=args.ref, ref_text=args.ref_text)
                sf.write(path, np.asarray(wavs[0], dtype=np.float32), sr)
                print("[CLONE] %s ok %.1fs" % (stem, time.time()-ts), flush=True)
        except Exception as exc:
            print("[MODEL-FAIL]", mid, exc, flush=True)
        finally:
            del model
            torch.cuda.empty_cache()
    print("[DONE] A/B set in", args.out)

if __name__ == "__main__":
    main()
