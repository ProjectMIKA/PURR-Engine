#!/usr/bin/env python3
"""MIKA Voice // 04b — canonical voice via pocket-tts export-voice + app-path validation."""
import os, subprocess, sys
import numpy as np

OUT = "/content/mika_chip2"
REF = "/content/mika_voice2/ref_a.wav"
VOICE_ST = os.path.join(OUT, "mika_voice.safetensors")
os.makedirs(OUT, exist_ok=True)

def sh(cmd, timeout=1200):
    r = subprocess.run(["bash","-lc",cmd], capture_output=True, text=True, timeout=timeout)
    out = (r.stdout or "")[-4000:]
    if out: print(out, flush=True)
    if r.stderr: print("[stderr]", (r.stderr or "")[-1500:], flush=True)
    return r.returncode

# 1) canonical export
rc = sh("pocket-tts export-voice %s %s" % (REF, VOICE_ST))
print("[EXPORT] rc=", rc, flush=True)
if not os.path.exists(VOICE_ST):
    print("[FATAL] export produced no file"); sys.exit(1)
print("[EXPORT] size=", os.path.getsize(VOICE_ST), flush=True)

# 2) inspect tensors
from safetensors.numpy import load_file
st = load_file(VOICE_ST)
for k, v in st.items():
    print("[ST] %s shape=%s dtype=%s" % (k, v.shape, v.dtype), flush=True)

# 3) comparison with gradium default voice
try:
    from huggingface_hub import hf_hub_download
    dv = hf_hub_download("gradium/phonon-31m-en", "default-voice.safetensors")
    dst = load_file(dv)
    for k, v in dst.items():
        print("[ST-DEFAULT] %s shape=%s dtype=%s" % (k, v.shape, v.dtype), flush=True)
except Exception as exc:
    print("[ST-DEFAULT][WARN]", exc, flush=True)

# 4) convert to app layout raw fp32 [1,512,125]
cand = None
for k, v in st.items():
    if v.size == 125 * 512:
        cand = v.astype(np.float32)
        break
assert cand is not None, "no 125*512 tensor in export"
arr = cand.reshape(125, 512)
disk = np.transpose(arr.reshape(1, 125, 512), (0, 2, 1)).astype(np.float32)
bin_path = os.path.join(OUT, "mika.bin")
disk.tofile(bin_path)
assert os.path.getsize(bin_path) == 256000
print("[CHIP] mika.bin v2 OK — 256000 bytes", flush=True)

# 5) DECISIVE: transformers phonon path (the app's code path)
try:
    import torch, soundfile as sf
    from transformers import AutoProcessor, AutoModelForTextToWaveform
    MID = "gradium/phonon-31m-en"
    proc = AutoProcessor.from_pretrained(MID, trust_remote_code=True)
    model = AutoModelForTextToWaveform.from_pretrained(MID, trust_remote_code=True, dtype=torch.float32)
    model.eval()
    text = "Welcome back, Master. The deck is warm, and I missed you."
    msgs = [{"role": "user", "content": [
        {"type": "text", "text": text},
        {"type": "audio", "audio": "marker"},
    ]}]
    prompt_text = proc.apply_chat_template(msgs, add_generation_prompt=True, tokenize=False)
    inputs = proc(text=prompt_text, audio_prompt_latents=[torch.from_numpy(arr)], return_tensors="pt")
    with torch.no_grad():
        gen = model.generate(**inputs)
    wav = None
    lat = getattr(gen, "audio_latents", None)
    if lat is not None:
        d = proc.decode(lat)
        if isinstance(d, list): d = d[0]
        if isinstance(d, torch.Tensor): d = d.detach().cpu().numpy()
        wav = np.asarray(d, dtype=np.float32).reshape(-1)
    if wav is not None:
        p = os.path.join(OUT, "demo_transformers.wav")
        sf.write(p, wav, 24000)
        print("[DEMO] transformers demo -> %s (%.2fs)" % (p, len(wav)/24000.0), flush=True)
    else:
        print("[DEMO][WARN] decode empty", flush=True)
except Exception as exc:
    import traceback; traceback.print_exc()
    print("[DEMO][ERR]", exc, flush=True)

# 6) cross-check: canonical pocket-tts runtime with the exported voice
sh("pocket-tts generate --voice %s --text \"Welcome back, Master. The deck is warm, and I missed you.\" --output-path %s/demo_canonical.wav" % (VOICE_ST, OUT))
print("[DONE]", flush=True)
