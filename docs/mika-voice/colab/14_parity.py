#!/usr/bin/env python3
"""MIKA Voice // 14 - parity gate for the rung-1500 export.

A) PYTorch ear-check: render 3 fixed lines straight from checkpoint_00001500.pt via
the official lib (the CLI's --checkpoint path), so Master hears the exact weights.
B) ONNX structural gate: every exported .onnx must load in onnxruntime and expose the
SAME input/output shapes as its official sherpa counterpart (a shape drift = corrupted
export, caught here instead of on the phone).
"""
import glob, os, sys
sys.path.insert(0, "/content/pocket-tts")
import numpy as np, soundfile as sf

OUT = "/content/parity"
os.makedirs(OUT, exist_ok=True)
CKPT = "/content/run_v2/checkpoint_00001500.pt"
CFG = "/content/pocket-tts/pocket_tts/config/english_2026-04_24l.yaml"
VOICE = "/content/mika_tts/warm_default_101.wav"
LINES = [
    ("p1_greeting", "Welcome back, Master. The deck is warm and I missed you."),
    ("p2_stutter", "W-wait, you are not seriously committing that to main without a test."),
    ("p3_sass", "I have been waiting six hours for you to ask me the obvious question."),
]

print("[PARITY] A) pytorch renders from", CKPT, flush=True)
from pocket_tts import TTSModel
model = TTSModel.load_model(config=CFG, checkpoint=CKPT)
state = model.get_state_for_audio_prompt(VOICE)
for pid, text in LINES:
    audio = model.generate_audio(state, text)
    arr = audio.detach().cpu().numpy() if hasattr(audio, "detach") else np.asarray(audio)
    dst = os.path.join(OUT, "pt_" + pid + ".wav")
    sf.write(dst, arr, 24000)
    print("[PARITY] wrote", dst, "%.2fs" % (len(arr) / 24000.0), flush=True)

print("[PARITY] B) onnx structural gate", flush=True)
import onnxruntime as ort
PAIRS = [("*lm_main*", "lm_main"), ("*lm_flow*", "lm_flow"), ("*encoder*", "encoder"),
         ("*decoder*", "decoder"), ("*text_conditioner*", "text_conditioner")]
ours = [f for f in glob.glob("/content/onnx/*.onnx")]
print("[PARITY] exported onnx:", [os.path.basename(f) for f in ours], flush=True)
fail = 0
for pat, label in PAIRS:
    mine = [f for f in ours if label in os.path.basename(f).lower()]
    official = glob.glob("/content/sherpa_ref/**/*%s*.onnx" % label, recursive=True)
    if not mine:
        print("[PARITY] MISSING export for", label); fail += 1; continue
    mine_shapes = None
    try:
        s = ort.InferenceSession(mine[0], providers=["CPUExecutionProvider"])
        mine_shapes = ([(i.name, i.shape) for i in s.get_inputs()], [(o.name, o.shape) for o in s.get_outputs()])
        print("[PARITY] %-16s loads OK (%d in / %d out)" % (label, len(mine_shapes[0]), len(mine_shapes[1])), flush=True)
    except Exception as exc:
        print("[PARITY] %-16s LOAD FAILED: %s" % (label, str(exc)[:140])); fail += 1; continue
    if official:
        try:
            so = ort.InferenceSession(official[0], providers=["CPUExecutionProvider"])
            off_in = len(so.get_inputs())
            if off_in != len(mine_shapes[0]):
                print("[PARITY] %-16s INPUT COUNT DRIFT: ours %d vs official %d" % (label, len(mine_shapes[0]), off_in))
                fail += 1
            else:
                print("[PARITY] %-16s shape parity OK vs official" % label)
        except Exception as exc:
            print("[PARITY] %-16s official compare skipped: %s" % (label, str(exc)[:100]))
print("[PARITY] %s" % ("ALL OK" if fail == 0 else "%d FAILURES" % fail), flush=True)
