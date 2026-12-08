#!/usr/bin/env python3
"""MIKA Voice // 25 - LOCAL rung -> inference-safetensors conversion (tokenless).

Same recipe as 12_export_rung.py (run's args.yaml -> build_models -> load the RAW
checkpoint -> export_pocket_safetensors), adapted to run on a plain Linux box
with NO Hugging Face token:

  * build_models() insists on `config.weights_path` for the (frozen) mimi codec
    weights. The canonical gated repo 401s without a token, but the trainer's own
    export (`trained/model.safetensors`) already carries EVERY `mimi.*` tensor
    (training/checkpointing.py: export_pocket_safetensors writes flow_lm.* +
    mimi.*) - so we point the config's weights_path at that local file. The
    flow_lm tensors it seeds with are overwritten by the raw checkpoint seconds
    later, so only the frozen codec survives from it (exactly what we want).
  * the current lib moved build_models to training.modules.builders (12 imported
    it from training.train); both import paths are supported.

Usage:
  python 25_convert_rung_local.py \
      --lib /tmp/mika_export/pocket-tts \
      --args <run>/extract/args.yaml \
      --ckpt <run>/checkpoint_00001500.pt \
      --mimi-weights <run dir>/trained/model.safetensors \
      --out /tmp/mika_export/mika_lite_24l.safetensors
"""
import argparse
import io
import os
import sys


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--lib", required=True)
    ap.add_argument("--args", required=True)
    ap.add_argument("--ckpt", required=True)
    ap.add_argument(
        "--mimi-weights",
        required=True,
        help="any safetensors carrying mimi.* keys (the trainer's own export works)",
    )
    ap.add_argument("--out", required=True)
    a = ap.parse_args()

    sys.path.insert(0, a.lib)
    os.chdir(a.lib)

    import torch
    from training.args import load_args
    try:
        from training.modules.builders import build_models  # current lib
    except ImportError:  # colab-era lib layout
        from training.train import build_models
    from training.checkpointing import export_pocket_safetensors

    args = load_args(a.args)

    # Point the model config at a LOCAL safetensors (weights_path override).
    cfg_path = args.model_config
    if not os.path.isabs(cfg_path):
        cfg_path = os.path.join(a.lib, cfg_path)
    out_lines = []
    for line in io.open(cfg_path, encoding="utf-8").read().split("\n"):
        if line.startswith("weights_path:"):
            out_lines.append(
                "weights_path: %s" % os.path.abspath(a.mimi_weights)
            )
        elif line.startswith("weights_path_without_voice_cloning:"):
            out_lines.append(
                "weights_path_without_voice_cloning: %s"
                % os.path.abspath(a.mimi_weights)
            )
        else:
            out_lines.append(line)
    local_cfg = "/tmp/mika_local_train_cfg.yaml"
    io.open(local_cfg, "w", encoding="utf-8").write("\n".join(out_lines))
    args.model_config = local_cfg
    print(
        "[CONV] model_config -> %s (weights_path = %s)" % (local_cfg, a.mimi_weights),
        flush=True,
    )

    model, mimi, _config = build_models(args)
    print("[CONV] models built (tokenless: mimi from local safetensors)", flush=True)

    payload = torch.load(a.ckpt, map_location="cpu", weights_only=True)
    model.load_state_dict(payload["model"])
    print("[CONV] checkpoint step:", payload.get("step"), flush=True)

    # RAW rung weights (ema=None): exactly what the approved ladder samples played.
    export_pocket_safetensors(a.out, model.flow_lm, mimi, ema=None)
    print("[CONV] wrote", a.out, flush=True)


if __name__ == "__main__":
    main()
