#!/usr/bin/env python3
"""MIKA Voice // 19 - the three probes that decide the fix strategy.

1. OFFICIAL ONNX graph IO contract (names+shapes) - the contract sherpa's runner drives.
2. Current lib's weights_loading: does it remap fused<->split layouts? (proves dual-arch)
3. kyutai git log for transformer.py changes since the released weights' epoch.
"""
import io, subprocess
import onnxruntime as ort
import glob, os

print("=== 1. OFFICIAL GRAPH IO CONTRACT ===", flush=True)
off_dir = glob.glob("/content/official/*/")[0]
for name in ("lm_main.int8.onnx", "lm_flow.int8.onnx", "encoder.onnx", "decoder.int8.onnx", "text_conditioner.onnx"):
    p = os.path.join(off_dir, name)
    if not os.path.exists(p):
        continue
    s = ort.InferenceSession(p, providers=["CPUExecutionProvider"])
    ins = [(i.name, i.shape) for i in s.get_inputs()]
    outs = [(o.name, o.shape) for o in s.get_outputs()]
    print("\n-- %s" % name, flush=True)
    print("   IN:", flush=True)
    for n, sh in ins[:12]:
        print("     %-40s %s" % (n, sh), flush=True)
    if len(ins) > 12:
        print("     ... (%d more)" % (len(ins) - 12), flush=True)
    print("   OUT:", flush=True)
    for n, sh in outs[:12]:
        print("     %-40s %s" % (n, sh), flush=True)
    if len(outs) > 12:
        print("     ... (%d more)" % (len(outs) - 12), flush=True)

print("\n=== 2. CURRENT LIB weight-loading remaps ===", flush=True)
r = subprocess.run("grep -n 'fused\\|in_proj\\|remap\\|speaker_proj\\|convert' /content/pocket-tts/pocket_tts/utils/weights_loading.py | head -20",
                   shell=True, capture_output=True, text=True)
print(r.stdout or "(no matches)", flush=True)

print("\n=== 3. transformer.py git history ===", flush=True)
r = subprocess.run("cd /content/pocket-tts && git log --oneline -12 -- pocket_tts/modules/transformer.py", shell=True, capture_output=True, text=True)
print(r.stdout, flush=True)
print("[PROBES] done", flush=True)
