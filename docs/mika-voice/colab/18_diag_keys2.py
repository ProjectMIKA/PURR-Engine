#!/usr/bin/env python3
"""MIKA Voice // 18 - naming-scheme inspection for the export mismatch.

We know: official weights = 213 keys, ours = 358 (145 = 24 transformer layers + bos flag),
plus 2 shape mismatches (speaker_proj 1024x512 vs 1024x32; mimi.downsample 512 vs 32).
This script shows the actual key NAMES on both sides + hashes the two transformer.py copies
+ prints the exporter's flow loading code, so the fix is derived from facts, not guesses.
"""
import hashlib, io, os, subprocess
from safetensors import safe_open

def keys_of(path):
    with safe_open(path, framework="pt", device="cpu") as f:
        return list(f.keys())

off = keys_of("/content/tts_b6369a24.safetensors")
ours = keys_of("/content/mika_lite_24l.safetensors")

def group(keys):
    out = {}
    for k in keys:
        parts = k.split(".")
        depth = 3 if parts[0] == "flow_lm" and len(parts) > 3 else 2
        prefix = ".".join(parts[:depth])
        out.setdefault(prefix, 0)
        out[prefix] += 1
    return out

print("=== OFFICIAL grouped prefixes (top 30) ===", flush=True)
for k, v in sorted(group(off).items())[:30]:
    print("  %-60s %d" % (k, v), flush=True)
print("=== OURS grouped prefixes (top 30) ===", flush=True)
for k, v in sorted(group(ours).items())[:30]:
    print("  %-60s %d" % (k, v), flush=True)

print("\n=== OFFICIAL flow_lm keys (first 40) ===", flush=True)
for k in [k for k in off if k.startswith("flow_lm")][:40]:
    print("  ", k, flush=True)
print("\n=== OFFICIAL mimi keys (all) ===", flush=True)
for k in sorted(k for k in off if k.startswith("mimi")):
    print("  ", k, flush=True)

print("\n=== transformer.py hashes ===", flush=True)
for p in ("/content/pocket-tts/pocket_tts/modules/transformer.py",
          "/content/pocket-tts-onnx-export/pocket_tts/modules/transformer.py"):
    h = hashlib.md5(io.open(p, "rb").read()).hexdigest()
    print("  %s  %s" % (h, p), flush=True)

print("\n=== export_flow_lm.py first 90 lines ===", flush=True)
lines = io.open("/content/pocket-tts-onnx-export/scripts/export_flow_lm.py", encoding="utf-8").read().split("\n")
for i, ln in enumerate(lines[:90], 1):
    print("%3d %s" % (i, ln), flush=True)
