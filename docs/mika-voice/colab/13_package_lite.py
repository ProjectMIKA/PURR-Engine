#!/usr/bin/env python3
"""MIKA Voice // 13 - assemble the sherpa-onnx Pocket TTS bundle for the app.

Mirrors the OFFICIAL tarball layout exactly (verified 2026-12-06 against
sherpa-onnx-pocket-tts-int8-2026-01-26.tar.bz2):
  lm_main.int8.onnx  lm_flow.int8.onnx  decoder.int8.onnx   (quantized)
  encoder.onnx  text_conditioner.onnx                        (fp32, as official)
  vocab.json  token_scores.json                              (official, tokenizer unchanged)
  LICENSE  README.md                                         (ours, MIKA voice)
The app name-matches *lm_flow*.onnx / *lm_main*.onnx / *encoder*.onnx / *decoder*.onnx /
*text_conditioner*.onnx / *vocab*.json / *token_scores*.json - all satisfied.
"""
import argparse, glob, os, shutil, subprocess, hashlib, json

ap = argparse.ArgumentParser()
ap.add_argument("--onnx-dir", default="/content/mika_onnx_current")   # full fp32 exports
ap.add_argument("--int8-dir", default="/content/mika_onnx_current")   # quantized outputs
ap.add_argument("--sherpa-dir", default="/content/official")
ap.add_argument("--out-dir", default="/content/lite_bundle_v2111")
ap.add_argument("--fp32", action="store_true", help="assembly the all-fp32 studio variant")
# parse_known_args: the colab CLI appends its own trailing args to sys.argv
args, _ = ap.parse_known_args()
# Env fallback (colab exec -f cannot pass script args): MIKA_PKG_FP32=1 = studio variant
if os.environ.get("MIKA_PKG_FP32") == "1":
    args.fp32 = True
if os.path.isdir(args.out_dir):
    shutil.rmtree(args.out_dir)
os.makedirs(args.out_dir)

def pick(dirs, pats):
    for d in dirs:
        for pat in pats:
            hits = sorted(glob.glob(os.path.join(d, pat)))
            if hits:
                return hits[0]
    return None

search = [args.int8_dir, args.onnx_dir]
# exporter quantizer emits *_int8.onnx (underscore); accept .int8. too. INT8 variants inline
# their external .data files (verified) - single-file names are what the app + tarball want.
plan = [
    ("lm_main", ["*lm_main*_int8.onnx", "*lm_main*.int8.onnx", "*lm_main*.onnx"], "lm_main.int8.onnx"),
    ("lm_flow", ["*lm_flow*_int8.onnx", "*lm_flow*.int8.onnx", "*lm_flow*.onnx"], "lm_flow.int8.onnx"),
    ("decoder", ["*decoder*_int8.onnx", "*decoder*.int8.onnx", "*decoder*.onnx"], "decoder.int8.onnx"),
    ("encoder", ["*encoder*_int8.onnx", "*encoder*.int8.onnx", "*encoder*.onnx"], "encoder.int8.onnx"),
    ("text_conditioner", ["*text_conditioner*_int8.onnx", "*text_conditioner*.int8.onnx", "*text_conditioner*.onnx"], "text_conditioner.int8.onnx"),
]
for label, pats, dest in plan:
    if args.fp32:
        pats = [p for p in pats if "_int8" not in p and ".int8." not in p]
        dest = dest.replace(".int8", "")
    src = pick(search, pats)
    if not src:
        raise SystemExit("MISSING onnx: " + label)
    shutil.copy(src, os.path.join(args.out_dir, dest))
    print("[PKG] + %s <- %s (%.1f MB)" % (dest, os.path.basename(src), os.path.getsize(src)/1e6))

for pat, dest in (("*vocab*.json", "vocab.json"), ("*token_scores*.json", "token_scores.json")):
    src = pick([args.sherpa_dir], ["**/" + pat])
    src = src or pick([args.sherpa_dir], [pat])
    if not src:
        raise SystemExit("MISSING json: " + pat)
    shutil.copy(src, os.path.join(args.out_dir, dest))
    print("[PKG] + %s" % dest)

for extra in ("LICENSE", "README.md"):
    src = pick([args.sherpa_dir], ["**/" + extra])
    if src:
        shutil.copy(src, os.path.join(args.out_dir, extra))
        print("[PKG] + %s (from official tarball)" % extra)

files = os.listdir(args.out_dir)
def has(sub, ext): return any(f.lower().find(sub) >= 0 and f.lower().endswith(ext) for f in files)
rules = [("lm_flow", ".onnx"), ("lm_main", ".onnx"), ("encoder", ".onnx"), ("decoder", ".onnx"),
         ("text_conditioner", ".onnx"), ("vocab", ".json"), ("token_scores", ".json")]
missing = [str(r) for r in rules if not has(*r)]
if missing:
    raise SystemExit("APP RULES MISSING: %s" % missing)
print("[PKG] app name-match rules satisfied")

suffix = "fp32" if args.fp32 else "int8"
# Place the tarball beside the bundle dir (was hardcoded /content - breaks local runs).
tar = os.path.join(os.path.dirname(args.out_dir) + chr(47) + "sherpa-onnx-pocket-tts-mika24l-%s.tar.bz2" % suffix)
subprocess.run(["tar", "-cjf", tar, "-C", os.path.dirname(args.out_dir), os.path.basename(args.out_dir)], check=True)
h = hashlib.sha256()
with open(tar, "rb") as f:
    for chunk in iter(lambda: f.read(1 << 20), b""):
        h.update(chunk)
print("[PKG] tar:", tar)
print("[PKG] sha256:", h.hexdigest())
print("[PKG] size_mb: %.1f" % (os.path.getsize(tar) / 1e6))
