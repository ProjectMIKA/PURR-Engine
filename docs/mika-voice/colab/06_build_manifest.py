#!/usr/bin/env python3
"""MIKA Voice // 06 - build pocket-tts manifests from QC metadata.tsv (escape-proof)."""
import argparse, io, json, os
import soundfile as sf

TAB = chr(9)
NL = chr(10)

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--metadata", default="/content/mika_tts/corpus/metadata.tsv")
    ap.add_argument("--base-dir", default="/content/mika_tts/corpus")
    ap.add_argument("--out", default="/content/mika_tts/data")
    args = ap.parse_args()
    os.makedirs(args.out, exist_ok=True)
    entries, skipped = [], 0
    reasons = {}
    with io.open(args.metadata, encoding="utf-8") as f:
        header = f.readline()
        print("[MANIFEST] header cols:", len(header.strip().split(TAB)), flush=True)
        for ln in f:
            ln = ln.rstrip()
            if not ln:
                continue
            parts = ln.split(TAB)
            if len(parts) < 7:
                skipped += 1
                reasons["cols"] = reasons.get("cols", 0) + 1
                continue
            _id, rel, bucket, dur_s, peak, ratio, text = parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6]
            rel = rel[3:] if rel.startswith("qc/") else rel
            wav = os.path.join(args.base_dir, rel)
            if not os.path.exists(wav):
                skipped += 1
                reasons["missing"] = reasons.get("missing", 0) + 1
                continue
            info = sf.info(wav)
            dur = float(info.frames) / float(info.samplerate)
            if dur < 2.0 or dur > 28.0 or info.samplerate != 24000:
                skipped += 1
                reasons["gate"] = reasons.get("gate", 0) + 1
                continue
            entries.append({"path": wav, "duration": round(dur, 3), "transcript": text.strip()})
    train = [e for i, e in enumerate(entries) if i % 6 != 0]
    valid = [e for i, e in enumerate(entries) if i % 6 == 0]
    for name, data in (("train.jsonl", train), ("valid.jsonl", valid)):
        with io.open(os.path.join(args.out, name), "w", encoding="utf-8") as f:
            for e in data:
                f.write(json.dumps(e, ensure_ascii=False) + NL)
    total_min = sum(e["duration"] for e in entries) / 60.0
    print("[MANIFEST] entries=%d train=%d valid=%d skipped=%d reasons=%s audio=%.1f min -> %s" % (len(entries), len(train), len(valid), skipped, reasons, total_min, args.out), flush=True)

if __name__ == "__main__":
    main()
