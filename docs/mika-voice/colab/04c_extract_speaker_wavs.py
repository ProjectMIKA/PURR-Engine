#!/usr/bin/env python3
"""MIKA Voice // 04c - extract raw speaker_wavs latents via pocket_tts _encode_audio.

Shipped gradium voices = speaker_wavs [1,512,125] (raw wav-latents, portable).
kyutai export-voice emits KV state (NOT portable across weights). This extracts the raw
prompt latents: 9.92s reference -> _encode_audio -> 124 frames -> bos_before_voice -> 125.
"""
import os, sys
import numpy as np
import torch

OUT = "/content/mika_chip3"
REFS = ["/content/mika_voice2/ref_a.wav", "/content/mika_voice2/ref_b.wav"]
TARGET_SEC = 9.92  # 124 frames @ 12.5 Hz
RATE = 24000
os.makedirs(OUT, exist_ok=True)

import soundfile as sf
parts = []
for p in REFS:
    d, sr = sf.read(p, dtype="float32", always_2d=True)
    if sr != RATE:
        raise SystemExit("ref not 24k: %s %d" % (p, sr))
    parts.append(d.mean(axis=1))
wav = np.concatenate(parts)[: int(TARGET_SEC * RATE)]
wav = (wav / (float(np.max(np.abs(wav))) or 1.0)) * 0.95
sf.write(os.path.join(OUT, "mika_reference_9_92s.wav"), wav, RATE)
print("[REF] %.3fs saved" % (len(wav) / RATE), flush=True)

from pocket_tts import TTSModel
model = TTSModel.load_model(language="english")
print("[LOAD] pocket_tts english loaded", flush=True)

end_on_pause = None
try:
    from pocket_tts.utils import end_on_pause as _eop
    end_on_pause = _eop
except Exception as exc:
    print("[WARN] end_on_pause unavailable:", exc, flush=True)

audio = torch.from_numpy(wav)
if end_on_pause is not None:
    try:
        audio = end_on_pause(audio, RATE)
        print("[REF] end_on_pause applied -> %.3fs" % (audio.shape[-1] / RATE), flush=True)
    except Exception as exc:
        print("[WARN] end_on_pause failed:", exc, flush=True)

with torch.no_grad():
    enc = model._encode_audio(audio.reshape(1, 1, -1).to(model.device))
enc = enc.detach().cpu().float()
print("[ENC] prompt shape:", tuple(enc.shape), flush=True)
enc2d = enc[0] if enc.dim() == 3 else enc  # [F,512]
F = enc2d.shape[0]
frames = enc2d[:124] if F >= 124 else torch.cat([enc2d, torch.zeros(124 - F, 512)], 0)

bos = getattr(getattr(model, "flow_lm", None), "bos_before_voice", None)
insert = bool(getattr(getattr(model, "flow_lm", None), "insert_bos_before_voice", False))
print("[ENC] frames=%d insert_bos=%s bos=%s" % (F, insert, None if bos is None else tuple(bos.shape)), flush=True)

variants = {}
if bos is not None:
    b = bos.detach().cpu().float().reshape(1, 512)
    variants["bos"] = torch.cat([b, frames], 0)
nob = frames if frames.shape[0] == 125 else torch.cat([frames, frames[-1:]], 0)
variants["nobos"] = nob

for name, t in variants.items():
    arr = t.numpy().astype(np.float32)
    if arr.shape[0] != 125:
        print("[SKIP]", name, "bad frames", arr.shape); continue
    disk = np.transpose(arr.reshape(1, 125, 512), (0, 2, 1)).astype(np.float32)
    bp = os.path.join(OUT, "mika_%s.bin" % name)
    disk.tofile(bp)
    print("[CHIP] %s -> %s (%d bytes) min=%.3f max=%.3f std=%.3f" % (
        name, bp, os.path.getsize(bp), float(disk.min()), float(disk.max()), float(disk.std())), flush=True)

# app-path demo for each variant
try:
    from transformers import AutoProcessor, AutoModelForTextToWaveform
    MID = "gradium/phonon-31m-en"
    proc = AutoProcessor.from_pretrained(MID, trust_remote_code=True)
    pm = AutoModelForTextToWaveform.from_pretrained(MID, trust_remote_code=True, dtype=torch.float32)
    pm.eval()
    text = "Welcome back, Master. The deck is warm, and I missed you."
    msgs = [{"role": "user", "content": [
        {"type": "text", "text": text},
        {"type": "audio", "audio": "marker"},
    ]}]
    ptext = proc.apply_chat_template(msgs, add_generation_prompt=True, tokenize=False)
    for name, t in variants.items():
        arr = t.numpy().astype(np.float32)
        if arr.shape[0] != 125:
            continue
        try:
            inputs = proc(text=ptext, audio_prompt_latents=[torch.from_numpy(arr)], return_tensors="pt")
            with torch.no_grad():
                gen = pm.generate(**inputs)
            lat = getattr(gen, "audio_latents", None)
            if lat is None:
                print("[DEMO]", name, "no audio_latents", flush=True); continue
            d = proc.decode(lat)
            if isinstance(d, list): d = d[0]
            if isinstance(d, torch.Tensor): d = d.detach().cpu().numpy()
            w = np.asarray(d, dtype=np.float32).reshape(-1)
            dp = os.path.join(OUT, "demo_%s.wav" % name)
            sf.write(dp, w, RATE)
            print("[DEMO] %s -> %s (%.2fs)" % (name, dp, len(w) / RATE), flush=True)
        except Exception as exc:
            import traceback; traceback.print_exc()
            print("[DEMO-FAIL]", name, exc, flush=True)
except Exception as exc:
    import traceback; traceback.print_exc()

print("[DONE]", flush=True)
