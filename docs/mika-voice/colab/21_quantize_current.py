#!/usr/bin/env python3
"""MIKA Voice // 21 - int8-quantize the re-exported graphs (app artifact step).

Only lm_main/lm_flow/decoder are quantized (matches the official tarball,
where encoder + text_conditioner stay fp32). Input: the five fp32 graphs from
20_export_flow_current.py. Output: *_int8.onnx beside them (13_package_lite.py
globs these first)."""
import os

from onnxruntime.quantization import QuantType, quantize_dynamic

SRC = "/content/mika_onnx_current"
for name in ["flow_lm_main", "flow_lm_flow", "mimi_decoder"]:
    src = os.path.join(SRC, name + ".onnx")
    dst = os.path.join(SRC, name + "_int8.onnx")
    print("[Q8] quantizing", name, flush=True)
    quantize_dynamic(src, dst, weight_type=QuantType.QInt8)
    print("[Q8] wrote", dst, os.path.getsize(dst), flush=True)
print("[Q8] done", flush=True)
