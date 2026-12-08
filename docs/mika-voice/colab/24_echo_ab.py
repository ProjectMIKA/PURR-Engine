#!/usr/bin/env python3
"""MIKA Voice // 24 - ECHO A/B: the OFFICIAL 6L pocket engine (zero-shot clone of
MIKA's voice) vs OUR finetuned 24L bundle, through the SAME sherpa-onnx python
runtime the app drives, SAME reference wav, SAME transcript, SAME generation
settings. The ONLY variable is the bundle.

Question answered: is the official (phone-sized, 94 MB) engine's zero-shot
imitation of her voice good enough to ship as a stopgap tier (MIKA // ECHO)
while the 18M finetune cooks? Bonus control render: official + bria (the stock
reference) separates "model can't clone MIKA" from "bundle renders fine".

Usage:
  python 24_echo_ab.py --official <official bundle dir> --mika <mika bundle dir> \
      --ref <mika_ref_lite.wav> --out <listen pack dir>

Renders 6 ladder prompts x 2 bundles + 1 bria control, writes metrics + index.html.
"""
import argparse, glob, io, os
import numpy as np
import soundfile as sf
import sherpa_onnx

ap = argparse.ArgumentParser()
ap.add_argument("--official", required=True, help="extracted official int8 bundle dir")
ap.add_argument("--mika", required=True, help="extracted MIKA 24L int8 bundle dir")
ap.add_argument("--ref", required=True, help="MIKA reference wav (mika_ref_lite.wav)")
ap.add_argument("--out", default=os.path.expanduser("~/Downloads/mika-voice/echo_ab"))
ap.add_argument("--steps", type=int, default=4, help="flow num_steps (approved A/B used 4)")
ap.add_argument("--audition", action="store_true", help="append the app's default audition line")
args = ap.parse_args()
os.makedirs(args.out, exist_ok=True)

# The ladder's most diagnostic lines (mika_finetune_v2.yaml sample_sentences):
# ref-sentence anchor, stutter, exclamation, sass, long numbers, soft close.
LINES = [
    ("p1_anchor", "Welcome back, Master. The deck is warm and I missed you."),
    ("p2_stutter", "W-wait, you are not seriously committing that to main without a test."),
    ("p3_shout", "THE TESTS ARE GREEN! All of them, first try!"),
    ("p4_sass", "The tests are green, the linter is purring, and so am I."),
    ("p5_long", "Release two point eleven point zero is live, with four hundred ninety-seven clips and eleven fixes."),
    ("p6_soft", "Good night, Master. I will watch the counters and wake you only if something actually breaks."),
]
# The audition path's default line (TtsForgeViewModel._testInputText): three sentences
# + an exclamation tag through PurrTextProcessor chunking - the exact input shape that
# surfaced the device over-generation ("says the line, then adds random words").
if args.audition:
    LINES.append((
        "p7_audition",
        "Hey Master! It is really me, your PURR Engine, speaking in every app on this phone now. Nyaa!",
    ))
MIKA_PROMPT_TEXT = "Welcome back, Master. The deck is warm and I missed you."
BRIA_PROMPT_TEXT = "Hello."

def f(d, pat):
    hits = glob.glob(os.path.join(d, "**", pat), recursive=True)
    return hits[0] if hits else ""

def load_ref(path):
    data, sr = sf.read(path, dtype="float32")
    if data.ndim > 1:
        data = data.mean(axis=1)
    return data.tolist(), sr

def make_tts(bundle):
    cfg = sherpa_onnx.OfflineTtsConfig(
        model=sherpa_onnx.OfflineTtsModelConfig(
            pocket=sherpa_onnx.OfflineTtsPocketModelConfig(
                lm_flow=f(bundle, "*lm_flow*.onnx"),
                lm_main=f(bundle, "*lm_main*.onnx"),
                encoder=f(bundle, "*encoder*.onnx"),
                decoder=f(bundle, "*decoder*.onnx"),
                text_conditioner=f(bundle, "*text_conditioner*.onnx"),
                vocab_json=f(bundle, "*vocab*.json"),
                token_scores_json=f(bundle, "*token_scores*.json"),
            ),
            num_threads=4,
            provider="cpu",
        ),
        max_num_sentences=1,
    )
    if not cfg.validate():
        raise SystemExit("config invalid for bundle " + bundle)
    return sherpa_onnx.OfflineTts(cfg)

def render(tts, label, text, prompt_text, ref_samples, ref_sr):
    audio = tts.generate(text, prompt_text, ref_samples, ref_sr, speed=1.0, num_steps=args.steps)
    arr = np.asarray(audio.samples, dtype=np.float32)
    dst = os.path.join(args.out, label + ".wav")
    sf.write(dst, arr, 24000)
    dur = len(arr) / 24000.0
    rms = float(np.sqrt(np.mean(arr ** 2))) if len(arr) else 0.0
    zero_frac = float(np.mean(np.abs(arr) < 1e-4)) if len(arr) else 1.0
    print("[AB] %-18s dur=%5.2fs rms=%.4f zero=%.2f -> %s" % (label, dur, rms, zero_frac, dst), flush=True)
    return dur, rms, zero_frac

def safe_render(tts, label, text, prompt_text, ref_samples, ref_sr):
    # A single bundle defect must never abort the whole listen pack.
    try:
        return render(tts, label, text, prompt_text, ref_samples, ref_sr)
    except Exception as exc:
        first = str(exc).splitlines()[0][:120] if str(exc) else type(exc).__name__
        print("[AB] %-18s FAIL %s" % (label, first), flush=True)
        return None

mika_ref, mika_sr = load_ref(args.ref)
print("[AB] mika ref:", args.ref, "sr=", mika_sr, "samples=", len(mika_ref), flush=True)
bria_path = f(args.official, "bria.wav")
bria_ref, bria_sr = load_ref(bria_path) if bria_path else (None, None)

print("[AB] loading official bundle...", flush=True)
tts_official = make_tts(args.official)
print("[AB] official sample_rate:", tts_official.sample_rate, flush=True)
print("[AB] loading mika bundle...", flush=True)
tts_mika = make_tts(args.mika)
print("[AB] mika sample_rate:", tts_mika.sample_rate, flush=True)

results = []
for pid, text in LINES:
    results.append((pid, text,
                    safe_render(tts_official, "official_" + pid, text, MIKA_PROMPT_TEXT, mika_ref, mika_sr),
                    safe_render(tts_mika, "mika24l_" + pid, text, MIKA_PROMPT_TEXT, mika_ref, mika_sr)))
if bria_ref:
    ctrl = safe_render(tts_official, "official_ctrl_bria_p1", LINES[0][1], BRIA_PROMPT_TEXT, bria_ref, bria_sr)
else:
    ctrl = None
    print("[AB] no bria control (bria.wav missing)", flush=True)

def fmt(r):
    return ("%5.2fs rms %.3f" % (r[0], r[1])) if r else "FAILED (render error above)"

# listen pack
with io.open(os.path.join(args.out, "index.html"), "w", encoding="utf-8") as fh:
    fh.write("<html><body style='background:#0a0a0f;color:#e8e8f0;font-family:monospace;padding:20px'>")
    fh.write("<h2 style='color:#ff6eb8'>MIKA // ECHO A/B - official 6L vs her 24L</h2>")
    fh.write("<p style='color:#888'>Same reference (mika_ref_lite.wav), same transcript, same num_steps=%d, CPU. Only the bundle changes.</p>" % args.steps)
    for pid, text, o, m in results:
        fh.write("<div style='margin:14px 0;border-left:3px solid #ff6eb8;padding-left:10px'>")
        fh.write("<div style='color:#aaa'>%s: <i>%s</i></div>" % (pid, text))
        fh.write("<div>official %s <audio controls src='official_%s.wav'></audio></div>" % (fmt(o), pid))
        fh.write("<div>mika24l  %s <audio controls src='mika24l_%s.wav'></audio></div>" % (fmt(m), pid))
        fh.write("</div>")
    if ctrl:
        fh.write("<div style='margin:14px 0;border-left:3px solid #666;padding-left:10px'>")
        fh.write("<div style='color:#aaa'>CONTROL: official + stock bria reference (sanity that the bundle speaks)</div>")
        fh.write("<audio controls src='official_ctrl_bria_p1.wav'></audio></div>")
    fh.write("</body></html>")

print("[AB] VERDICT TABLE", flush=True)
print("%-10s %-28s %-28s" % ("prompt", "official (6L, zero-shot)", "mika24l (finetuned)"), flush=True)
for pid, _, o, m in results:
    print("%-10s %-28s %-28s" % (pid, fmt(o), fmt(m)), flush=True)
print("[AB] listen pack:", os.path.join(args.out, "index.html"), flush=True)
print("[AB] done", flush=True)
