#!/usr/bin/env python3
"""MIKA Voice // 15 - runtime A/B: OUR int8 bundle vs the OFFICIAL bundle through the
SAME sherpa-onnx python runtime the app drives (zero-shot overload:
generate(text, prompt_text, prompt_samples, sample_rate)).

Same text, same reference wav, same everything - the ONLY variable is the bundle.
If ours = static/gibberish and official = speech -> the bug is in OUR bundle (export),
not the runtime, not the app plumbing.
"""
import glob, io, os, wave
import numpy as np
import soundfile as sf
import sherpa_onnx

OUT = "/content/diag"
os.makedirs(OUT, exist_ok=True)
TEXT = "Welcome back, Master. The deck is warm and I missed you."

def find_bundle(root):
    for d in glob.glob(os.path.join(root, "*")):
        if os.path.isdir(d) and glob.glob(os.path.join(d, "lm_main*.onnx")):
            return d
    raise SystemExit("no bundle under " + root)

def f(d, pat):
    hits = glob.glob(os.path.join(d, pat))
    return hits[0] if hits else ""

def load_ref(path):
    data, sr = sf.read(path, dtype="float32")
    if data.ndim > 1:
        data = data.mean(axis=1)
    return data.tolist(), sr

def render(label, root, ref_samples, ref_sr, prompt_text):
    d = find_bundle(root)
    cfg = sherpa_onnx.OfflineTtsConfig(
        model=sherpa_onnx.OfflineTtsModelConfig(
            pocket=sherpa_onnx.OfflineTtsPocketModelConfig(
                lm_flow=f(d, "*lm_flow*.onnx"),
                lm_main=f(d, "*lm_main*.onnx"),
                encoder=f(d, "*encoder*.onnx"),
                decoder=f(d, "*decoder*.onnx"),
                text_conditioner=f(d, "*text_conditioner*.onnx"),
                vocab_json=f(d, "*vocab*.json"),
                token_scores_json=f(d, "*token_scores*.json"),
            ),
            num_threads=4,
            provider="cpu",
        ),
        max_num_sentences=1,
    )
    if not cfg.validate():
        raise SystemExit("[DIAG] %s config invalid" % label)
    tts = sherpa_onnx.OfflineTts(cfg)
    print("[DIAG] %s: bundle=%s sr=%s" % (label, os.path.basename(d), tts.sample_rate), flush=True)
    audio = tts.generate(TEXT, prompt_text, ref_samples, ref_sr, speed=1.0, num_steps=4)
    arr = np.asarray(audio.samples, dtype=np.float32)
    dst = os.path.join(OUT, label + ".wav")
    sf.write(dst, arr, 24000)
    dur = len(arr) / 24000.0
    rms = float(np.sqrt(np.mean(arr ** 2))) if len(arr) else 0.0
    zero_frac = float(np.mean(np.abs(arr) < 1e-4)) if len(arr) else 1.0
    print("[DIAG] %s wrote %s dur=%.2fs rms=%.4f zero_frac=%.2f" % (label, dst, dur, rms, zero_frac), flush=True)
    return dur, rms, zero_frac

ref_path = glob.glob("/content/official/*/test_wavs/bria.wav")
ref_path = ref_path[0] if ref_path else None
if not ref_path:
    raise SystemExit("reference wav missing")
ref_samples, ref_sr = load_ref(ref_path)
print("[DIAG] official reference:", ref_path, "sr=", ref_sr, "samples=", len(ref_samples), flush=True)

# ---------------------------------------------------------------------------
# MIKA side: use the APP'S OWN reference take (res/raw/mika_ref_lite.wav) and
# its REAL transcript. SCAR (Session 9): every previous A/B fed bria.wav - a
# stock voice the MIKA finetune never saw - which manufactures fake "export
# bugs" (0.8s gibberish bursts) for a model whose voice range is MIKA-only.
# ---------------------------------------------------------------------------
MIKA_REF_URL = (
    "https://raw.githubusercontent.com/ProjectMIKA/PURR-Engine/main/"
    "app/src/main/res/raw/mika_ref_lite.wav"
)
MIKA_REF = "/content/mika_ref_lite.wav"
if not os.path.exists(MIKA_REF):
    import urllib.request

    urllib.request.urlretrieve(MIKA_REF_URL, MIKA_REF)
    print("[DIAG] fetched MIKA reference from GitHub", flush=True)
mika_samples, mika_sr = load_ref(MIKA_REF)
print("[DIAG] mika reference:", MIKA_REF, "sr=", mika_sr, "samples=", len(mika_samples), flush=True)
# The actual words of the warm_default_101 take (NOT the 06b "queue is empty" line).
MIKA_PROMPT_TEXT = "Welcome back, Master. The deck is warm and I missed you."

a = render("official", "/content/official", ref_samples, ref_sr, "Hello.")
b = render("mika", "/content/mika_b", mika_samples, mika_sr, MIKA_PROMPT_TEXT)
print("[DIAG] VERDICT: official dur=%.2fs rms=%.4f | mika dur=%.2fs rms=%.4f" % (a[0], a[1], b[0], b[1]), flush=True)
print("[DIAG] done", flush=True)
