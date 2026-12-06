#!/usr/bin/env python3
"""MIKA Voice // 03 - transcript verification via faster-whisper on NUMPY audio.

02_qc_corpus.py --transcribe breaks on Colab because av>=15 dropped the
metadata_errors kwarg that faster-whisper's decode_audio still passes. We feed
float32 numpy directly, so decode_audio (and PyAV) is never touched.

Reads qc/metadata.tsv, recomputes text_ratio per clip, rewrites the column in
place, writes whisper_report.txt (mean + worst offenders). REPORT-ONLY - ends
with a filter decision in Session B, never deletes here.
"""
import difflib, io, os
import numpy as np
import soundfile as sf
from scipy.signal import resample_poly
import whisper  # openai-whisper: torch/CUDA path, no ctranslate2

CORPUS_ROOT = "/content/mika_corpus"
QC = os.path.join(CORPUS_ROOT, "qc")
meta_path = os.path.join(QC, "metadata.tsv")
rows = []
with io.open(meta_path, encoding="utf-8") as f:
    header = f.readline()
    for ln in f:
        parts = ln.rstrip("\n").split("\t")
        if len(parts) == 7:
            rows.append(parts)

print("[VERIFY] %d clips, loading openai-whisper base.en on cuda..." % len(rows), flush=True)
model = whisper.load_model("base.en", device="cuda")

scored = []
for i, parts in enumerate(rows, start=1):
    cid, rel, bucket, dur, peak, ratio, text = parts
    path = rel if os.path.isabs(rel) else os.path.join(CORPUS_ROOT, rel)
    data, sr = sf.read(path, dtype="float32")
    if data.ndim > 1:
        data = data.mean(axis=1)
    if sr != 16000:
        data = resample_poly(data, 16000, sr).astype("float32")
    result = model.transcribe(data, language="en", fp16=True, verbose=False)
    heard = result["text"].strip()
    r = difflib.SequenceMatcher(None, heard.lower().strip(), text.lower().strip()).ratio()
    parts[5] = "%.2f" % r
    scored.append((r, cid, text))
    if i % 25 == 0:
        print("[VERIFY] %d/%d" % (i, len(rows)), flush=True)

with io.open(meta_path, "w", encoding="utf-8") as f:
    f.write(header)
    for parts in rows:
        f.write("\t".join(parts) + "\n")

scored.sort(key=lambda x: x[0])
ratios = [w[0] for w in scored]
below = [w for w in scored if w[0] < 0.85]
with io.open(os.path.join(QC, "whisper_report.txt"), "w", encoding="utf-8") as f:
    f.write("clips=%d mean=%.3f below_0.85=%d\n" % (len(ratios), sum(ratios)/len(ratios), len(below)))
    for r, cid, text in scored[:25]:
        f.write("%.2f\t%s\t%s\n" % (r, cid, text[:90]))
print("[VERIFY] done mean=%.3f below0.85=%d" % (sum(ratios)/len(ratios), len(below)), flush=True)
