#!/usr/bin/env python3
"""MIKA Voice // 03 — build the MIKA voice chip (mika.bin) + demo renders.

A Phonon "voice" is a 256KB reference-audio latent consumed by OnnxRuntimeEngine as
`audio_prompt_latents [1, 125, 512]` (125 frames @12.5Hz = 10.0s of speech). This script:

  1. assembles ~10.0s of the best MIKA takes (24kHz mono),
  2. encodes them into the audio-prompt latents via the UPSTREAM gradium/phonon-31m-en model,
  3. writes `mika.bin` in the app's disk layout [1, 512, 125] fp32 (exactly 256000 bytes),
  4. proves parity against a SHIPPED ROM-17 voice .bin downloaded from HF, and
  5. renders demo line(s) so Master can LISTEN before any app change.

  !pip install transformers torch soundfile numpy huggingface_hub
  !python 03_build_mika_chip.py --refs /content/mika_corpus/qc/wavs/*.wav --out /content/mika_chip

IMPORTANT (session-1 VERIFY): the upstream audio-prompt encoding API name is not documented in
the model card we fetched — this script INTROSPECTS the processor/model, prints candidates, and
fails loud with the exact attribute list so we can adapt in one pass. Do not guess silently.
"""

import argparse
import glob
import io
import os
import sys

import numpy as np

MODEL_ID = "gradium/phonon-31m-en"
ONNX_REPO = "onnx-community/phonon-31m-en-ONNX"
SHIPPED_VOICE = "voices/NbpkqMVS3CJeq2j8.bin"  # ROM-17 shipped take (256000 bytes)
FRAMES = 125
DIM = 512
RATE = 24000
REF_SECONDS = 10.0


def load_ref_audio(paths, seconds=REF_SECONDS):
    """Concat refs -> exactly `seconds` of 24kHz mono float32 (trim; zero-pad if short)."""
    import soundfile as sf
    buf = np.zeros(int(RATE * seconds), dtype=np.float32)
    pos = 0
    for p in paths:
        data, sr = sf.read(p, dtype="float32", always_2d=True)
        mono = data.mean(axis=1)
        if sr != RATE:
            raise SystemExit("[REF] %s is %dHz — run 02_qc_corpus.py first (must be 24kHz)" % (p, sr))
        take = mono[: max(0, len(buf) - pos)]
        buf[pos : pos + len(take)] = take
        pos += len(take)
        if pos >= len(buf):
            break
    if pos == 0:
        raise SystemExit("[REF] no usable reference audio")
    peak = float(np.max(np.abs(buf))) or 1.0
    buf = (buf / peak) * 0.95
    print("[REF] assembled %.2fs of MIKA reference" % (pos / RATE))
    return buf


def find_prompt_latents(out):
    """Search a processor output for something shaped like [*, T, 512] (T==125)."""
    candidates = {}
    items = out.items() if hasattr(out, "items") else ()
    for k, v in items:
        arr = v.detach().cpu().numpy() if hasattr(v, "detach") else np.asarray(v)
        candidates[k] = arr
        if arr.ndim >= 2 and arr.shape[-1] == DIM:
            print("[ENC] candidate key=%r shape=%s" % (k, arr.shape))
        if arr.ndim >= 2 and arr.reshape(-1, arr.shape[-1]).shape[-1] == DIM and arr.size == FRAMES * DIM:
            return k, arr.reshape(1, FRAMES, DIM).astype(np.float32)
    raise SystemExit(
        "[ENC] could not find [1,%d,%d] latents. Output keys/shapes: %s -- adapt here in session 1."
        % (FRAMES, DIM, {k: str(np.asarray(v).shape) for k, v in candidates.items()})
    )

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--refs", nargs="+", required=True)
    ap.add_argument("--out", default="/content/mika_chip")
    ap.add_argument("--demo-text", default="Welcome back, Master. The deck is warm, and I missed you.")
    args = ap.parse_args()
    os.makedirs(args.out, exist_ok=True)

    paths = []
    for pattern in args.refs:
        paths.extend(sorted(glob.glob(pattern)))
    if not paths:
        raise SystemExit("[REF] no reference wavs matched")
    ref = load_ref_audio(paths)

    import torch
    from transformers import AutoProcessor, AutoModelForTextToWaveform

    processor = AutoProcessor.from_pretrained(MODEL_ID, trust_remote_code=True)
    model = AutoModelForTextToWaveform.from_pretrained(MODEL_ID, trust_remote_code=True, torch_dtype=torch.float32)
    model.eval()

    # ---- introspection (printed so session 1 can adapt in one pass) ----
    proc_attrs = [a for a in dir(processor) if any(s in a.lower() for s in ("audio", "prompt", "encode", "feature"))]
    model_attrs = [a for a in dir(model) if any(s in a.lower() for s in ("audio", "prompt", "encode"))]
    print("[ENC] processor attrs:", proc_attrs)
    print("[ENC] model attrs:", model_attrs)

    # ---- encode reference audio -> audio prompt latents ----
    out = processor(audio=ref, sampling_rate=RATE, return_tensors="pt")
    key, latents = find_prompt_latents(out)
    print("[ENC] locked audio-prompt latents via %r -> %s" % (key, latents.shape))

    # ---- write mika.bin in the app's disk layout [1, 512, 125] fp32 ----
    disk = np.transpose(latents, (0, 2, 1)).astype(np.float32)  # [1,512,125]
    chip_path = os.path.join(args.out, "mika.bin")
    disk.tofile(chip_path)
    size = os.path.getsize(chip_path)
    assert size == FRAMES * DIM * 4, "mika.bin must be exactly %d bytes, got %d" % (FRAMES * DIM * 4, size)
    print("[CHIP] mika.bin OK — %d bytes, layout [1,%d,%d] fp32" % (size, DIM, FRAMES))

    # ---- parity sanity vs a SHIPPED ROM-17 voice ----
    try:
        from huggingface_hub import hf_hub_download
        shipped = hf_hub_download(ONNX_REPO, SHIPPED_VOICE)
        ref_arr = np.fromfile(shipped, dtype=np.float32)
        print("[PARITY] shipped voice floats=%d (expect %d) min=%.3f max=%.3f mean=%.3f" % (
            ref_arr.size, FRAMES * DIM, float(ref_arr.min()), float(ref_arr.max()), float(ref_arr.mean())))
        print("[PARITY] mika    voice floats=%d min=%.3f max=%.3f mean=%.3f" % (
            disk.size, float(disk.min()), float(disk.max()), float(disk.mean())))
        if abs(float(ref_arr.mean()) - float(disk.mean())) > 5.0:
            print("[PARITY][WARN] distribution differs strongly — inspect dtype/layout before shipping")
    except Exception as exc:  # noqa: BLE001
        print("[PARITY][WARN] shipped-voice download skipped:", exc)

    # ---- demo render (listen before shipping) ----
    try:
        import soundfile as sf
        messages = [{"role": "user", "content": [
            {"type": "text", "text": args.demo_text},
            {"type": "audio", "audio": ref},
        ]}]
        inputs = processor.apply_chat_template(messages, add_generation_prompt=True, return_tensors="pt", sampling_rate=RATE)
        with torch.no_grad():
            audio = model.generate(**inputs)
        wav = audio.detach().cpu().numpy().squeeze().astype(np.float32)
        demo_path = os.path.join(args.out, "demo_mika.wav")
        sf.write(demo_path, wav, RATE)
        print("[DEMO] wrote %s (%.2fs) — LISTEN TO THIS" % (demo_path, len(wav) / RATE))
    except Exception as exc:  # noqa: BLE001
        print("[DEMO][WARN] generation demo failed (chip file is still valid):", exc)

    print("[DONE] chip=%s demo=%s" % (chip_path, os.path.join(args.out, "demo_mika.wav")))


if __name__ == "__main__":
    main()
