#!/usr/bin/env python3
"""MIKA Voice // 26 - 6L depth-distillation launcher (her 24L teacher -> official 6L).

WHY THIS RUN EXISTS (Session E, 2026-12-08): her EOS head was frozen-from-pretrained
through the entire v2 finetune and misbehaves on multi-sentence lines - the desktop FP32
gate (int8 perturbations removed) renders the 3-sentence audition line at 13.66 s vs
6.20 s on int8 and 5.33 s for the official 6L. The stop signal was never trained on HER
text shapes. This launcher:
  1. patches training/modules/builders.py so `out_eos` stays TRAINABLE under
     PURR_TRAIN_EOS=1 (idempotent; adds the missing `import os` too),
  2. runs the official depth-distill recipe (training/configs/depth_distill.yaml layout,
     our args: docs/mika-voice/colab/mika_distill_6l.yaml) - 24L teacher -> 6L student,
  3. leaves the rung ladder in runs/mika_distill_6l/ for the listen/export gate.

Colab VM inputs expected:
  /content/pocket-tts                    kyutai-labs/pocket-tts clone
  /content/mika_lite_24l.safetensors     teacher (flow_lm.* + mimi.* in ONE file)
  /content/mika_tts/data/*.jsonl + wavs  her corpus (run_v2_data)

Usage (on the GPU runtime):
  python 26_distill_6l.py --repo /content/pocket-tts \
      --config /content/mika_distill_6l.yaml --steps 60000

NEXT AFTER TRAINING: export the chosen rung with 25_convert_rung_local.py (ckpt ->
safetensors, mimi rides in the teacher file), then 20 --dec_seq 3000 per graph, then
21_quantize (EOS floor exclusions), then package + 24_echo_ab gate (7 lines + audition
at num_steps 4). The capacity law + EOS floor apply to the student's export too.
"""
import argparse
import io
import os
import re
import subprocess
import sys


def patch_builders(repo):
    """Env-gated EOS unfreeze, idempotent. builders.py::attach_distillation freezes
    out_eos unconditionally (frozen teacher head -> mis-calibrated stop on her domain).
    PURR_TRAIN_EOS=1 keeps it trainable; eos_loss_weight in the args yaml does the rest."""
    path = os.path.join(repo, "training", "modules", "builders.py")
    src = io.open(path, encoding="utf-8").read()
    if "PURR_TRAIN_EOS" in src:
        print("[EOS-PATCH] already applied", flush=True)
        return
    old = "    disable_grad(flow_lm.flow_net)\n    disable_grad(flow_lm.out_eos)\n"
    if old not in src:
        raise SystemExit(
            "[EOS-PATCH] anchor not found in %s - upstream layout changed, fix the "
            "launcher before running" % path
        )
    new = (
        "    disable_grad(flow_lm.flow_net)\n"
        "    # PURR (Session E, 2026-12-08): the stop signal trains on HER corpus under\n"
        "    # PURR_TRAIN_EOS=1 - the frozen-from-pretrained head misfires on multi-sentence\n"
        "    # lines (desktop fp32 gate: audition 13.66s vs 6.20s int8).\n"
        "    if os.environ.get(\"PURR_TRAIN_EOS\"):\n"
        "        logger.info(\n"
        "            \"PURR_TRAIN_EOS=1: out_eos stays trainable (stop-signal calibration)\"\n"
        "        )\n"
        "    else:\n"
        "        disable_grad(flow_lm.out_eos)\n"
    )
    src = src.replace(old, new)
    if "\nimport os\n" not in src and not src.startswith("import os\n"):
        src = src.replace("import copy\n", "import copy\nimport os\n", 1)
    io.open(path, "w", encoding="utf-8").write(src)
    print("[EOS-PATCH] applied (import os + env-gated out_eos)", flush=True)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--repo", default="/content/pocket-tts")
    ap.add_argument("--config", default="/content/mika_distill_6l.yaml")
    ap.add_argument("--steps", type=int, default=0, help="override max_steps (0 = yaml)")
    a = ap.parse_args()

    patch_builders(a.repo)

    env = dict(os.environ)
    env["PURR_TRAIN_EOS"] = "1"  # the whole point of this run

    cfg = a.config
    if a.steps:
        txt = io.open(cfg, encoding="utf-8").read()
        txt = re.sub(r"(?m)^max_steps:\s*\d+", "max_steps: %d" % a.steps, txt)
        cfg = "/content/mika_distill_6l_steps.yaml"
        io.open(cfg, "w", encoding="utf-8").write(txt)
        print("[DISTILL] max_steps override -> %d" % a.steps, flush=True)

    print("[DISTILL] launching: python -m training.train %s" % cfg, flush=True)
    raise SystemExit(
        subprocess.call([sys.executable, "-m", "training.train", cfg], cwd=a.repo, env=env)
    )


if __name__ == "__main__":
    main()
