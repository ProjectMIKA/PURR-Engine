#!/usr/bin/env python3
"""MIKA Voice // 02 — corpus QC + packaging (Colab FREE CPU runtime).

For every rendered take: loudness-normalize, trim, force 24kHz mono pcm16, apply duration and
peak gates, optionally verify the transcript against the ground-truth line (faster-whisper),
then emit metadata.tsv ready for the chip builder / later fine-tune.

  !pip install faster-whisper          # only needed with --transcribe
  !python 02_qc_corpus.py --manifest /content/mika_corpus/raw/manifest.tsv --out /content/mika_corpus/qc
"""

import argparse
import io
import os
import re
import subprocess
import sys

MIN_DUR = 1.5
MAX_DUR = 20.0  # v3: longest corpus lines run ~16-19s; the trainer (max_duration_sec: 30 + mute-cut loader) prefers paragraph-length takes
MAX_PEAK_DB = -1.0
MIN_RATIO = 0.85


def run(cmd):
    return subprocess.run(cmd, capture_output=True, text=True)


def probe(path):
    r = run(["ffprobe", "-v", "error", "-select_streams", "a:0", "-show_entries", "stream=sample_rate,channels", "-show_entries", "format=duration", "-of", "default=nw=1", path])
    info = {"sample_rate": 0, "channels": 0, "duration": 0.0}
    for ln in r.stdout.splitlines():
        if ln.startswith("sample_rate="):
            info["sample_rate"] = int(ln.split("=", 1)[1])
        elif ln.startswith("channels="):
            info["channels"] = int(ln.split("=", 1)[1])
        elif ln.startswith("duration="):
            try:
                info["duration"] = float(ln.split("=", 1)[1])
            except ValueError:
                pass
    return info


def peak_db(path):
    r = run(["ffmpeg", "-hide_banner", "-i", path, "-af", "volumedetect", "-f", "null", "-"])
    m = re.search(r"max_volume: (-?[0-9.]+) dB", r.stderr)
    return float(m.group(1)) if m else 0.0


def normalize(src, dst):
    filt = (
        "silenceremove=start_periods=1:start_threshold=-45dB:start_silence=0.05,"
        "areverse,silenceremove=start_periods=1:start_threshold=-45dB:start_silence=0.05,areverse,"
        "loudnorm=I=-20:TP=-1.5:LRA=11"
    )
    r = run(["ffmpeg", "-hide_banner", "-y", "-i", src, "-af", filt, "-ar", "24000", "-ac", "1",
             "-c:a", "pcm_s16le", dst])
    return r.returncode == 0 and os.path.exists(dst) and os.path.getsize(dst) > 2048


def similarity(a, b):
    import difflib
    return difflib.SequenceMatcher(None, a.lower().strip(), b.lower().strip()).ratio()


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--manifest", default="/content/mika_corpus/raw/manifest.tsv")
    ap.add_argument("--out", default="/content/mika_corpus/qc")
    ap.add_argument("--transcribe", action="store_true")
    ap.add_argument("--whisper-model", default="base.en")
    args = ap.parse_args()

    raw_dir = os.path.dirname(os.path.abspath(args.manifest))
    wav_dir = os.path.join(args.out, "wavs")
    rej_dir = os.path.join(args.out, "rejected")
    os.makedirs(wav_dir, exist_ok=True)
    os.makedirs(rej_dir, exist_ok=True)

    whisper = None
    if args.transcribe:
        from faster_whisper import WhisperModel  # VERIFY wheel on Colab
        whisper = WhisperModel(args.whisper_model, device="cpu", compute_type="int8")
        print("[QC] whisper %s loaded (int8 cpu)" % args.whisper_model)

    rows = []
    with io.open(args.manifest, encoding="utf-8") as f:
        f.readline()
        for ln in f:
            parts = ln.rstrip("\n").split("\t", 2)
            if len(parts) == 3:
                rows.append(parts)

    kept, rejected = 0, 0
    meta = []
    for fname, bucket, text in rows:
        src = os.path.join(raw_dir, fname)
        if not os.path.exists(src):
            rejected += 1
            continue
        stem = os.path.splitext(fname)[0]
        dst = os.path.join(wav_dir, stem + ".wav")
        if not normalize(src, dst):
            print("[QC] REJECT %s (ffmpeg)" % stem)
            run(["cp", src, os.path.join(rej_dir, fname)])
            rejected += 1
            continue
        info = probe(dst)
        peak = peak_db(dst)
        ratio = 1.0
        if whisper is not None:
            segs, _ = whisper.transcribe(dst, language="en")
            heard = " ".join(s.text for s in segs).strip()
            ratio = similarity(heard, text)
        bad = []
        if not (MIN_DUR <= info["duration"] <= MAX_DUR):
            bad.append("dur=%.2fs" % info["duration"])
        if info["sample_rate"] != 24000 or info["channels"] != 1:
            bad.append("fmt=%dHz/%dch" % (info["sample_rate"], info["channels"]))
        if peak > MAX_PEAK_DB:
            bad.append("peak=%.1fdB" % peak)
        if ratio < MIN_RATIO:
            bad.append("ratio=%.2f" % ratio)
        if bad:
            print("[QC] REJECT %s (%s)" % (stem, ", ".join(bad)))
            run(["cp", dst, os.path.join(rej_dir, stem + ".wav")])
            os.remove(dst)
            rejected += 1
            continue
        kept += 1
        meta.append((stem, os.path.relpath(dst, os.path.dirname(args.out)), bucket, "%.2f" % info["duration"], "%.1f" % peak, "%.2f" % ratio, text))

    with io.open(os.path.join(args.out, "metadata.tsv"), "w", encoding="utf-8") as f:
        f.write("id\tpath\tbucket\tduration\tpeak_db\ttext_ratio\ttext\n")
        for row in meta:
            f.write("\t".join(row) + "\n")
    with io.open(os.path.join(args.out, "qc_report.txt"), "w", encoding="utf-8") as f:
        f.write("kept=%d rejected=%d total=%d\n" % (kept, rejected, len(rows)))
    print("[QC] kept=%d rejected=%d -> %s" % (kept, rejected, args.out))


if __name__ == "__main__":
    main()
