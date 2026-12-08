#!/usr/bin/env python3
"""MIKA Voice // 21 - int8-quantize the re-exported graphs (app artifact step).

Only lm_main/lm_flow/decoder are quantized (matches the official tarball,
where encoder + text_conditioner stay fp32). Input: the five fp32 graphs from
20_export_flow_current.py. Output: *_int8.onnx beside them (13_package_lite.py
globs these first)."""
import os
import sys

from onnxruntime.quantization import QuantType, quantize_dynamic

SRC = sys.argv[1] if len(sys.argv) > 1 else "/content/mika_onnx_current"
for name in ["flow_lm_main", "flow_lm_flow", "mimi_decoder"]:
    src = os.path.join(SRC, name + ".onnx")
    # v2.11.01 beta: decoder-only re-exports land a SINGLE fp32 graph in a fresh
    # dir — absent inputs are skipped instead of crashing the quantize pass.
    if not os.path.exists(src):
        print("[Q8] skip (missing):", src, flush=True)
        continue
    dst = os.path.join(SRC, name + "_int8.onnx")
    print("[Q8] quantizing", name, flush=True)
    quantize_dynamic(src, dst, weight_type=QuantType.QInt8)
    print("[Q8] wrote", dst, os.path.getsize(dst), flush=True)
print("[Q8] done", flush=True)
