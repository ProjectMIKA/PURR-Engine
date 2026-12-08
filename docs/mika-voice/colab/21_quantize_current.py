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
# ✨ EOS-DECISION FLOOR (v2.12.01, over-generation scar) ✨ — the stop signal is ONE
# Gemm (`/out_eos/Gemm`) sitting on a hard threshold (`eos_logit > -4` in the sherpa
# impl). int8-quantizing that tiny readout puts weight-quantization noise directly
# under the decision boundary, and ARM's int8 kernels round differently than x86 —
# her EOS then fires late on device (she finishes the line and keeps talking). Keep
# the EOS head fp32: a few KB of weights buys an architecture-stable stop decision.
EXCLUDES = {
    # NOTE (scar): ONNX Runtime's quantizer FUSES Gemm->MatMul(name+"_MatMul") in its
    # preprocessing, and a pre-fusion exclusion name silently MISSES the fused node.
    # List every stage name; verified by checking /out_eos weights stay FLOAT in the
    # emitted int8 graph (MatMulInteger would mean the floor failed).
    "flow_lm_main": [
        "/out_eos/Gemm",
        "/out_eos/Gemm_MatMul",
        "/out_eos/Gemm_MatMul_quant",
    ],
}
for name in ["flow_lm_main", "flow_lm_flow", "mimi_decoder"]:
    src = os.path.join(SRC, name + ".onnx")
    # v2.11.01 beta: decoder-only re-exports land a SINGLE fp32 graph in a fresh
    # dir — absent inputs are skipped instead of crashing the quantize pass.
    if not os.path.exists(src):
        print("[Q8] skip (missing):", src, flush=True)
        continue
    dst = os.path.join(SRC, name + "_int8.onnx")
    exclude = EXCLUDES.get(name, [])
    if exclude:
        print("[Q8] keeping fp32 (decision path): %s" % exclude, flush=True)
    print("[Q8] quantizing", name, flush=True)
    quantize_dynamic(
        src, dst, weight_type=QuantType.QInt8,
        nodes_to_exclude=exclude if exclude else None,
    )
    print("[Q8] wrote", dst, os.path.getsize(dst), flush=True)
print("[Q8] done", flush=True)
