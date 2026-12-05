#!/usr/bin/env python3
"""MIKA Voice // 03c — MIKA chip via Kyutai Mimi encoder + pocket_tts precomputed latents.

The phonon-31m checkpoint ships a DECODER-ONLY audio tokenizer; voices arrive as precomputed
`audio_prompt_latents` (its own voices/ dir). We encode MIKA reference audio with Kyutai's
public Mimi encoder (same 12.5 Hz / 512-dim continuous latent space) and feed the result through
the processor's precomputed path, then VERIFY by decoding a demo line with the shipped decoder.
"""
import argparse, glob, os
import numpy as np

MODEL_ID = "gradium/phonon-31m-en"
ONNX_REPO = "onnx-community/phonon-31m-en-ONNX"
SHIPPED_VOICE = "voices/NbpkqMVS3CJeq2j8.bin"
MIMI_ID = "kyutai/mimi"
FRAMES = 125
DIM = 512
RATE = 24000
REF_SECONDS = 10.0

def load_ref_audio(paths, seconds=REF_SECONDS):
    import soundfile as sf
    buf = np.zeros(int(RATE * seconds), dtype=np.float32)
    pos = 0
    for p in paths:
        data, sr = sf.read(p, dtype="float32", always_2d=True)
        mono = data.mean(axis=1)
        if sr != RATE:
            raise SystemExit("[REF] %s is %dHz" % (p, sr))
        take = mono[: max(0, len(buf) - pos)]
        buf[pos:pos + len(take)] = take
        pos += len(take)
        if pos >= len(buf):
            break
    if pos == 0:
        raise SystemExit("[REF] no usable reference audio")
    buf = (buf / (float(np.max(np.abs(buf))) or 1.0)) * 0.95
    print("[REF] assembled %.2fs" % (pos / RATE))
    return buf

def encode_mimi(ref):
    import torch
    from transformers import MimiModel, AutoFeatureExtractor
    fe = AutoFeatureExtractor.from_pretrained(MIMI_ID, sampling_rate=RATE)
    mimi = MimiModel.from_pretrained(MIMI_ID, dtype=torch.float32)
    mimi.eval()
    inp = fe(ref, sampling_rate=RATE, return_tensors="pt")
    with torch.no_grad():
        enc = mimi.encoder(inp["input_values"])
    print("[ENC] encoder output:", type(enc).__name__, [f for f in dir(enc) if not f.startswith("_")][:14])
    if hasattr(enc, "latents"):
        enc = enc.latents
    elif hasattr(enc, "last_hidden_state"):
        enc = enc.last_hidden_state
    elif hasattr(enc, "hidden_states") and enc.hidden_states:
        enc = enc.hidden_states[-1]
    elif isinstance(enc, (tuple, list)):
        enc = enc[0]
    lat = enc.detach().cpu().numpy()
    print("[ENC] raw mimi encoder out:", lat.shape)
    if lat.ndim == 3 and lat.shape[1] == DIM:
        lat = np.transpose(lat[0], (1, 0))
    elif lat.ndim == 3 and lat.shape[-1] == DIM:
        lat = lat[0]
    lat = lat.astype(np.float32)
    print("[ENC] frames=%d dim=%d" % (lat.shape[0], lat.shape[1]))
    if lat.shape[0] != FRAMES:
        fixed = np.zeros((FRAMES, DIM), dtype=np.float32)
        n = min(FRAMES, lat.shape[0])
        fixed[:n] = lat[:n]
        lat = fixed
        print("[ENC] padded/trimmed to %d frames" % FRAMES)
    return lat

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
    ref = load_ref_audio(paths)
    lat = encode_mimi(ref)

    # match the shipped voices' latent scale (same space, different normalization)
    try:
        from huggingface_hub import hf_hub_download
        shipped_path = hf_hub_download(ONNX_REPO, SHIPPED_VOICE)
        shipped_std = float(np.fromfile(shipped_path, dtype=np.float32).std())
        mika_std = float(lat.std()) or 1.0
        factor = shipped_std / mika_std
        print("[SCALE] shipped_std=%.3f mika_std=%.3f factor=%.3f" % (shipped_std, mika_std, factor))
        if abs(factor - 1.0) > 0.05:
            lat = lat * factor
            print("[SCALE] normalized latents to shipped distribution")
    except Exception as exc:
        print("[SCALE][WARN]", exc)

    disk = np.transpose(lat.reshape(1, FRAMES, DIM), (0, 2, 1)).astype(np.float32)
    chip_path = os.path.join(args.out, "mika.bin")
    disk.tofile(chip_path)
    size = os.path.getsize(chip_path)
    assert size == FRAMES * DIM * 4, "mika.bin must be %d bytes, got %d" % (FRAMES * DIM * 4, size)
    print("[CHIP] mika.bin OK — %d bytes [1,%d,%d]" % (size, DIM, FRAMES))

    try:
        from huggingface_hub import hf_hub_download
        shipped = hf_hub_download(ONNX_REPO, SHIPPED_VOICE)
        arr = np.fromfile(shipped, dtype=np.float32)
        print("[PARITY] shipped min=%.3f max=%.3f mean=%.3f" % (float(arr.min()), float(arr.max()), float(arr.mean())))
        print("[PARITY] mika    min=%.3f max=%.3f mean=%.3f" % (float(disk.min()), float(disk.max()), float(disk.mean())))
    except Exception as exc:
        print("[PARITY][WARN]", exc)

    try:
        import torch, soundfile as sf
        from transformers import AutoProcessor, AutoModelForTextToWaveform
        processor = AutoProcessor.from_pretrained(MODEL_ID, trust_remote_code=True)
        model = AutoModelForTextToWaveform.from_pretrained(MODEL_ID, trust_remote_code=True, dtype=torch.float32)
        model.eval()
        messages = [{"role": "user", "content": [
            {"type": "text", "text": args.demo_text},
            {"type": "audio", "audio": "marker"},
        ]}]
        prompt_text = processor.apply_chat_template(messages, add_generation_prompt=True, tokenize=False)
        voice = torch.from_numpy(lat)  # (frames, 512) — no batch dim (placeholder math)
        inputs = processor(text=prompt_text, audio_prompt_latents=[voice], return_tensors="pt")
        with torch.no_grad():
            gen = model.generate(**inputs)
        wav = None
        print("[DEMO] generate output:", type(gen).__name__, [f for f in dir(gen) if not f.startswith("_")][:14])
        lat_out = getattr(gen, "audio_latents", None)
        if lat_out is None:
            lat_out = getattr(gen, "sequences", None)
        if isinstance(gen, torch.Tensor):
            lat_out = gen
        if lat_out is not None:
            for name in ("batch_decode", "decode"):
                fn = getattr(processor, name, None)
                if fn is None:
                    continue
                try:
                    d = fn(lat_out)
                    if isinstance(d, list):
                        d = d[0]
                    if isinstance(d, torch.Tensor):
                        d = d.detach().cpu().numpy()
                    wav = np.asarray(d, dtype=np.float32).reshape(-1)
                    print("[DEMO] decoded via", name)
                    break
                except Exception as e:
                    print("[DEMO] %s err: %s" % (name, e))
        if wav is None:
            print("[DEMO][WARN] no audio decoded")
        else:
            demo = os.path.join(args.out, "demo_mika.wav")
            sf.write(demo, wav, RATE)
            print("[DEMO] wrote %s (%.2fs) — LISTEN" % (demo, len(wav) / RATE))
    except Exception as exc:
        print("[DEMO][WARN]", exc)

    print("[DONE] chip=%s" % chip_path)

if __name__ == "__main__":
    main()
