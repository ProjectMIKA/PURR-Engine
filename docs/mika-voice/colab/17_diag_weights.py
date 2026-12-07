#!/usr/bin/env python3
"""MIKA Voice // 17 - weight-key diff: official released weights vs OUR exported safetensors.

The official sherpa bundles were exported by this SAME exporter from tts_b6369a24.safetensors.
Ours was exported from export_pocket_safetensors output. If the key sets/shapes differ in any
way, the exporter's loader may leave params at random init -> structurally valid ONNX that
emits gibberish (exactly the device symptom).

Also prints the exporter's flow-load code path for inspection.
"""
import io, os, subprocess
from safetensors import safe_open

def keys_of(path):
    out = {}
    with safe_open(path, framework="pt", device="cpu") as f:
        for k in f.keys():
            out[k] = tuple(f.get_slice(k).get_shape())
    return out

off_path = "/content/tts_b6369a24.safetensors"
if not os.path.exists(off_path):
    from huggingface_hub import hf_hub_download
    off_path = hf_hub_download("kyutai/pocket-tts", "tts_b6369a24.safetensors",
                               local_dir="/content", token=os.environ.get("HF_TOKEN"))
ours_path = "/content/mika_lite_24l.safetensors"

off = keys_of(off_path)
ours = keys_of(ours_path)
print("[KEYS] official:", len(off), "| ours:", len(ours), flush=True)
only_off = sorted(set(off) - set(ours))
only_ours = sorted(set(ours) - set(off))
shape_mismatch = sorted(k for k in set(off) & set(ours) if off[k] != ours[k])
print("[KEYS] only in OFFICIAL (%d):" % len(only_off), only_off[:15], flush=True)
print("[KEYS] only in OURS (%d):" % len(only_ours), only_ours[:15], flush=True)
print("[KEYS] shape mismatches (%d):" % len(shape_mismatch),
      [(k, off[k], ours[k]) for k in shape_mismatch[:10]], flush=True)

print("\n[KEYS] sample prefixes official:", sorted({k.split('.')[0] for k in off}), flush=True)
print("[KEYS] sample prefixes ours:", sorted({k.split('.')[0] for k in ours}), flush=True)

print("\n[CODE] export_flow_lm.py load section:", flush=True)
r = subprocess.run("grep -n 'load\\|state_dict\\|weights_path\\|strict\\|from_pretrained' "
                   "/content/pocket-tts-onnx-export/scripts/export_flow_lm.py | head -20",
                   shell=True, capture_output=True, text=True)
print(r.stdout, flush=True)
print("[CODE] done", flush=True)
