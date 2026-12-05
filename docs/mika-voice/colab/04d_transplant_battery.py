#!/usr/bin/env python3
"""MIKA Voice // 04d - latent transplant battery: 3 hypotheses, 3 phonon demos.

H4: gradium latents are PER-DIMENSION normalized (not global std) -> transplant per-column stats.
H6: shipped 125 frames = 124 audio + 1 learned BOS -> borrow a shipped BOS frame for frame 0.
Control: session-1 global-std chip.
"""
import os
import numpy as np
import torch

OUT = "/content/mika_chip4"
REFS = ["/content/mika_voice2/ref_a.wav", "/content/mika_voice2/ref_b.wav"]
RATE = 24000
os.makedirs(OUT, exist_ok=True)

# 1) reference audio (9.92s)
import soundfile as sf
parts = []
for p in REFS:
    d, sr = sf.read(p, dtype="float32", always_2d=True)
    assert sr == RATE, (p, sr)
    parts.append(d.mean(axis=1))
wav = np.concatenate(parts)[: int(9.92 * RATE)]
wav = (wav / (float(np.max(np.abs(wav))) or 1.0)) * 0.95
print("[REF] %.3fs" % (len(wav) / RATE), flush=True)

# 2) kyutai/mimi encode (512-dim, 125 frames)
from transformers import MimiModel, AutoFeatureExtractor
fe = AutoFeatureExtractor.from_pretrained("kyutai/mimi", sampling_rate=RATE)
mimi = MimiModel.from_pretrained("kyutai/mimi", dtype=torch.float32)
mimi.eval()
inp = fe(wav, sampling_rate=RATE, return_tensors="pt")
with torch.no_grad():
    enc = mimi.encoder(inp["input_values"])
lat = enc.latents.detach().cpu().float().numpy()
if lat.ndim == 3 and lat.shape[1] == 512:
    lat = np.transpose(lat[0], (1, 0))
enc_np = lat.astype(np.float32)
print("[ENC] kyutai/mimi frames=%d dim=%d" % enc_np.shape, flush=True)
if enc_np.shape[0] < 125:
    enc_np = np.concatenate([enc_np, np.repeat(enc_np[-1:], 125 - enc_np.shape[0], 0)], 0)
enc_np = enc_np[:125]

# 3) shipped voice stats (per-column)
from huggingface_hub import hf_hub_download
ship_path = hf_hub_download("onnx-community/phonon-31m-en-ONNX", "voices/NbpkqMVS3CJeq2j8.bin")
ship = np.fromfile(ship_path, dtype=np.float32).reshape(512, 125)  # disk layout [512,125]
ship_t = np.transpose(ship)  # [125,512]
ship_mean = ship_t.mean(0)
ship_std = ship_t.std(0) + 1e-6
print("[SHIP] std=%.3f range=%.2f..%.2f" % (float(ship_t.std()), float(ship_t.min()), float(ship_t.max())), flush=True)

variants = {}
# control: global std match
mika_std = float(enc_np.std()) or 1e-6
variants["global"] = enc_np * (float(ship_t.std()) / mika_std)
# H4: per-dimension transplant
perdim = ((enc_np - enc_np.mean(0)) / (enc_np.std(0) + 1e-6)) * ship_std + ship_mean
variants["perdim"] = perdim
# H6: perdim + shipped BOS frame as frame 0 (ours 1..124)
bos_swap = np.concatenate([ship_t[:1], perdim[1:]], 0)
variants["bosswap"] = bos_swap

for name, arr in variants.items():
    disk = np.transpose(arr.reshape(1, 125, 512), (0, 2, 1)).astype(np.float32)
    bp = os.path.join(OUT, "mika_%s.bin" % name)
    disk.tofile(bp)
    print("[CHIP] %s %d bytes std=%.3f" % (name, os.path.getsize(bp), float(disk.std())), flush=True)

# 4) phonon demos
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
for name, arr in variants.items():
    try:
        inputs = proc(text=ptext, audio_prompt_latents=[torch.from_numpy(arr)], return_tensors="pt")
        with torch.no_grad():
            gen = pm.generate(**inputs)
        d = proc.decode(gen.audio_latents)
        if isinstance(d, list):
            d = d[0]
        if isinstance(d, torch.Tensor):
            d = d.detach().cpu().numpy()
        w = np.asarray(d, dtype=np.float32).reshape(-1)
        dp = os.path.join(OUT, "demo_%s.wav" % name)
        sf.write(dp, w, RATE)
        print("[DEMO] %s -> %.2fs" % (name, len(w) / RATE), flush=True)
    except Exception as exc:
        import traceback
        traceback.print_exc()
        print("[DEMO-FAIL]", name, exc, flush=True)
print("[DONE]", flush=True)
