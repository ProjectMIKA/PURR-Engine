#!/usr/bin/env python3
"""MIKA Voice // 12 - convert a training checkpoint to pocket-tts inference format.

The trainer only auto-exports the FINAL EMA (model.safetensors). Master picked rung
1500 from the listen ladder, so we rebuild the models from the run's args.yaml,
load checkpoint_00001500.pt RAW (ema=None - what the ladder samples played), and
export via the repo's own export_pocket_safetensors (flow_lm.* + mimi.* keys).

Usage: python 12_export_rung.py /content/ckpt1500.pt /content/run_v2_meta/args.yaml \
          /content/mika_lite_24l.safetensors
"""
import sys, os
sys.path.insert(0, "/content/pocket-tts")
os.chdir("/content/pocket-tts")

ckpt_path, args_path, out_path = sys.argv[1], sys.argv[2], sys.argv[3]

import torch
from training.args import load_args
from training.train import build_models
from training.checkpointing import export_pocket_safetensors

print("[CONV] loading args from", args_path, flush=True)
args = load_args(args_path)
print("[CONV] building models (mimi weights via HF - needs HF_TOKEN for the gated repo)...", flush=True)
model, mimi, _config = build_models(args)

print("[CONV] loading", ckpt_path, flush=True)
payload = torch.load(ckpt_path, map_location="cpu", weights_only=True)
model.load_state_dict(payload["model"])
print("[CONV] checkpoint step:", payload["step"], flush=True)

# RAW rung weights (ema=None): this is exactly what the ladder samples played.
export_pocket_safetensors(out_path, model.flow_lm, mimi, ema=None)
print("[CONV] wrote", out_path, flush=True)
