#!/usr/bin/env python3
"""MIKA Voice // 23 - CFG-dependence probe (the make-or-break experiment).

The trainer renders its listen-ladder samples with cfg_coef=2.0 (classifier-free
AGREED: training/modules/model.py::generate). The pocket-tts inference LIB has
NO cfg at all - because kyutai's production models are 6L STUDENTS distilled via
"depth_distill.yaml" which BAKES guidance in (trainer README: "This also bakes
in classifier-free guidance (CFG)"). We finetuned a TEACHER (rung 1500) and the
lib renders it cfg-free -> hypothesis for the 0.8s gibberish burst in
16_diag_lib / the sherpa bundle.

This script replicates the trainer's generate() EXACTLY on the same weights:
  row  = [bos_before_voice, voice_latents @ speaker_proj, text_embeddings]
  CFG  = z_null + cfg_coef * (z_cond - z_null)
  temp 0.3, eos_threshold -1.0, eos_countdown 1, lsd n_steps 1
and renders ONE sentence three ways, same MIKA reference clip:
  cfg20.wav  - cfg 2.0  (what the ladder you approved played)
  cfg10.wav  - cfg 1.0  (guidance-free, trainer assembly)
  lib.wav    - stock lib generate_audio path (0.8s-gibberish reference)
FORK: cfg20 clean + cfg10 garbage -> distill the student (depth_distill.yaml).
      both garbage -> weights/conversion still suspect, hunt upstream.
      both clean -> lib assembly bug, hunt in tts_model.
"""
import glob
import io
import os
import sys
from functools import partial

import numpy as np
import soundfile as sf
import torch
import torch.nn.functional as F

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

from pocket_tts import TTSModel
from pocket_tts.models.flow_lm import lsd_decode
from pocket_tts.modules.stateful_module import increment_steps, init_states

print("[CFG] loading model...", flush=True)
model = TTSModel.load_model(config=cfg_path).eval()
fl, mimi = model.flow_lm, model.mimi

TEXT = "Welcome back, Master. The deck is warm and I missed you."
# MIKA reference FIRST (voice the finetune actually learned); the ladder's voice
# latents came from MIKA corpus clips, so bria would be out of distribution.
REF_GITHUB = (
    "https://raw.githubusercontent.com/ProjectMIKA/PURR-Engine/main/"
    "app/src/main/res/raw/mika_ref_lite.wav"
)
refs = sorted(glob.glob("/content/mika_tts/**/*.wav", recursive=True))
if not refs:
    refs = sorted(glob.glob("/content/corpus*/**/*.wav", recursive=True))
if not refs and not os.path.exists("/content/mika_ref_lite.wav"):
    import urllib.request

    try:
        urllib.request.urlretrieve(REF_GITHUB, "/content/mika_ref_lite.wav")
        print("[CFG] fetched MIKA reference from GitHub", flush=True)
    except Exception as e:  # noqa: BLE001
        print("[CFG] MIKA ref fetch failed: %s" % e, flush=True)
if os.path.exists("/content/mika_ref_lite.wav"):
    refs = ["/content/mika_ref_lite.wav"]
REF = refs[0] if refs else sorted(glob.glob("/content/official/*/test_wavs/bria.wav"))[0]
print("[CFG] reference:", REF, flush=True)

audio, sr = sf.read(REF, dtype="float32")
if audio.ndim > 1:
    audio = audio.mean(axis=1)
assert sr == 24000, "reference must be 24k"
audio_t = torch.from_numpy(audio)[None, None]

with torch.no_grad():
    latent_ref = mimi.encode_to_latent(audio_t)  # [1, T, 32]
voice = latent_ref[0]
tokens = fl.conditioner.prepare(TEXT)
print("[CFG] voice frames:", tuple(voice.shape), "tokens:", tuple(tokens.shape), flush=True)


def render(cfg_coef, out_wav, temp=0.3, eos_threshold=-1.0, eos_countdown=1,
           max_frames=375, seed=1234):
    torch.manual_seed(seed)
    with torch.no_grad():
        t_emb = fl.conditioner(tokens)[0]
        v_emb = F.linear(voice, fl.speaker_proj_weight)
        cond = torch.cat([fl.bos_before_voice[0], v_emb, t_emb], dim=0)[None]
        prefixes = [cond]
        if cfg_coef != 1.0:
            prefixes.append(fl.bos_before_voice.expand(1, -1, -1))
        states = [
            init_states(fl, 1, p.shape[1] + max_frames + 2) for p in prefixes
        ]
        first = [True]

        def run(x_lat):
            zs = []
            for i, st in enumerate(states):
                inp = fl.input_linear(x_lat)
                if first[0]:
                    inp = torch.cat([prefixes[i], inp], dim=1)
                out = fl.out_norm(fl.transformer(inp, st))
                if fl.z_proj is not None:
                    out = fl.z_proj(out)
                increment_steps(fl, st, increment=inp.shape[1])
                zs.append(out[:, -1].float())
            first[0] = False
            return zs[0] if len(zs) == 1 else zs[1] + cfg_coef * (zs[0] - zs[1])

        x_lat = fl.bos_emb.view(1, 1, -1)
        countdown = -1
        end = max_frames
        frames = []
        for t in range(max_frames):
            z = run(x_lat)
            noise = temp ** 0.5 * torch.randn(1, fl.ldim)
            latent = lsd_decode(partial(fl.flow_net, z), noise, 1)  # [1, 32]
            fired = bool((fl.out_eos(z).squeeze(-1) > eos_threshold).item())
            if fired and countdown < 0:
                countdown = eos_countdown
            if countdown > 0:
                countdown -= 1
            frames.append(latent[0])
            x_lat = latent[:, None, :]
            if countdown == 0:
                end = t
                break
        lat_seq = torch.stack(frames[:end])[None]
        ratio = round(mimi.encoder_frame_rate / mimi.frame_rate)
        mstate = init_states(mimi, 1, (lat_seq.shape[1] + 8) * ratio)
        audio_out = mimi.decode_from_latent(
            lat_seq * fl.emb_std + fl.emb_mean, mstate
        )[0, 0]
        arr = audio_out.float().cpu().numpy()
        sf.write(out_wav, arr, 24000)
        dur = len(arr) / 24000.0
        rms = float(np.sqrt(np.mean(arr ** 2)))
        print("[CFG] wrote %s cfg=%.1f frames=%d dur=%.2fs rms=%.4f" % (
            out_wav, cfg_coef, lat_seq.shape[1], dur, rms), flush=True)


render(2.0, "/content/diag/cfg20.wav")
render(1.0, "/content/diag/cfg10.wav")

# Stock lib path, same reference + text (the 0.8s-gibberish baseline)
with torch.no_grad():
    state = model.get_state_for_audio_prompt(REF)
    audio_lib = model.generate_audio(state, TEXT)
arr = audio_lib.detach().cpu().numpy() if hasattr(audio_lib, "detach") else np.asarray(audio_lib)
arr = np.squeeze(arr)
sf.write("/content/diag/lib_same_ref.wav", arr, 24000)
print("[CFG] wrote lib_same_ref.wav dur=%.2fs rms=%.4f" % (
    len(arr) / 24000.0, float(np.sqrt(np.mean(arr ** 2)))), flush=True)
print("[CFG] done", flush=True)
