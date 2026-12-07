#!/usr/bin/env python3
"""MIKA Voice // 16 - inference-lib render from OUR safetensors (isolates the export step).

Renders the SAME text + reference through the OFFICIAL inference library (pocket_tts)
loading OUR converted safetensors via a local config.

- If THIS is clean speech  -> weights + safetensors format are fine; the ONNX exporter
  (vendored-lib trace) is the broken step.
- If THIS is garbage       -> the safetensors conversion/format or the lib's expectation
  of our finetuned weights is wrong (upstream of the exporter).
"""
import io, os, sys
import numpy as np
import soundfile as sf

sys.path.insert(0, "/content/pocket-tts")
CFG_SRC = "/content/pocket-tts/pocket_tts/config/english_2026-04_24l.yaml"
WORK = "/content/libcfg"
os.makedirs(WORK, exist_ok=True)

from huggingface_hub import hf_hub_download
tok = hf_hub_download("kyutai/pocket-tts", "tokenizer.json", token=os.environ.get("HF_TOKEN"))

cfg = io.open(CFG_SRC, encoding="utf-8").read()
out = []
for line in cfg.split("\n"):
    if line.startswith("weights_path:"):
        out.append("weights_path: /content/mika_lite_24l.safetensors")
    elif line.startswith("weights_path_without_voice_cloning:"):
        out.append("weights_path_without_voice_cloning: /content/mika_lite_24l.safetensors")
    elif "tokenizer_path:" in line:
        out.append("    tokenizer_path: %s" % tok)
    else:
        out.append(line)
cfg_path = os.path.join(WORK, "mika_local.yaml")
io.open(cfg_path, "w", encoding="utf-8").write("\n".join(out))
print("[LIB] local config written:", cfg_path, flush=True)

from pocket_tts import TTSModel

TEXT = "Welcome back, Master. The deck is warm and I missed you."
REF = "/content/official/sherpa-onnx-pocket-tts-int8-2026-01-26/test_wavs/bria.wav"

print("[LIB] loading model with OUR safetensors...", flush=True)
model = TTSModel.load_model(config=cfg_path)
state = model.get_state_for_audio_prompt(REF)
audio = model.generate_audio(state, TEXT)
arr = audio.detach().cpu().numpy() if hasattr(audio, "detach") else np.asarray(audio)
os.makedirs("/content/diag", exist_ok=True)
sf.write("/content/diag/lib_mika.wav", arr, 24000)
rms = float(np.sqrt(np.mean(arr ** 2))) if len(arr) else 0.0
zero = float(np.mean(np.abs(arr) < 1e-4)) if len(arr) else 1.0
print("[LIB] wrote lib_mika.wav dur=%.2fs rms=%.4f zero=%.2f" % (len(arr) / 24000.0, rms, zero), flush=True)
print("[LIB] done", flush=True)
