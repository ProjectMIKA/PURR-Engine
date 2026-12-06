#!/usr/bin/env python3
"""MIKA Voice // 11 - render the 12-prompt eval set from EVERY checkpoint.

The listen ladder: same prompts, every rung, so Master's ear compares apples to
apples. Uses the official python API (README-verified):
  TTSModel.load_model(config=..., checkpoint=...) / get_state_for_audio_prompt / generate_audio
Writes /content/eval/ckpt_<step>/<prompt_id>.wav + index.html playlist.
"""
import glob, io, os
import soundfile as sf
from pocket_tts import TTSModel

RUN = "/content/runs/mika_finetune_v2"
OUT = "/content/eval"
VOICE = "/content/mika_corpus/qc/wavs/warm_default_101.wav  # v3 stems are global-indexed (PLAYFUL_SASS owns 001-100)"
CFG = "pocket_tts/config/english_2026-04_24l.yaml"

prompts = []
with io.open("/content/mika_tts/data/eval_prompts.tsv", encoding="utf-8") as f:
    for ln in f:
        if ln.strip():
            pid, text = ln.rstrip("\n").split("\t", 1)
            prompts.append((pid, text))

ckpts = sorted(glob.glob(os.path.join(RUN, "checkpoint_*.pt")))
print("[EVAL] %d checkpoints x %d prompts" % (len(ckpts), len(prompts)), flush=True)

for idx, ckpt in enumerate(ckpts, start=1):
    step = os.path.basename(ckpt).replace("checkpoint_", "").replace(".pt", "")
    outdir = os.path.join(OUT, "ckpt_" + step)
    os.makedirs(outdir, exist_ok=True)
    print("[EVAL] %d/%d step %s loading..." % (idx, len(ckpts), step), flush=True)
    try:
        model = TTSModel.load_model(config=CFG, checkpoint=ckpt)
        state = model.get_state_for_audio_prompt(VOICE)
    except Exception as exc:
        print("[EVAL] step %s LOAD FAILED: %s" % (step, exc), flush=True)
        continue
    for pid, text in prompts:
        dst = os.path.join(outdir, pid + ".wav")
        if os.path.exists(dst) and os.path.getsize(dst) > 2048:
            continue
        try:
            audio = model.generate_audio(state, text)
            sf.write(dst, audio.detach().cpu().numpy() if hasattr(audio, "detach") else audio, 24000)
        except Exception as exc:
            print("[EVAL] %s/%s FAILED: %s" % (step, pid, exc), flush=True)
    print("[EVAL] step %s done" % step, flush=True)

# playlist
rows = []
for d in sorted(glob.glob(os.path.join(OUT, "ckpt_*"))):
    step = os.path.basename(d)
    wavs = sorted(os.path.basename(w) for w in glob.glob(os.path.join(d, "*.wav")))
    rows.append((step, wavs))
with io.open(os.path.join(OUT, "index.html"), "w", encoding="utf-8") as f:
    f.write("<html><body style='background:#111;color:#eee;font-family:monospace'><h2>MIKA Ladder</h2>")
    for step, wavs in rows:
        f.write("<h3>%s</h3>" % step)
        for w in wavs:
            f.write("<div>%s <audio controls src='%s/%s'></audio></div>" % (w, step, w))
    f.write("</body></html>")
print("[EVAL] playlist written", flush=True)
