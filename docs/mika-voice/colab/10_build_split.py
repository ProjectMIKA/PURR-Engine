#!/usr/bin/env python3
"""MIKA Voice // 10 - build train/valid jsonl from the QC metadata (Session B).

Contract: {path, duration, transcript} -> align_data.py adds words.
Excludes the 3 whisper-flagged clips (568 is a true garble; 500/358 are whisper's
own weakness but we keep the training pool clean - we have 497 good clips).
Stratified valid split, fixed seed, ~10%. Also emits eval_prompts.tsv for the
listen-loop ladder renderer.
"""
import io, json, os, random

QC_ROOT = "/content/mika_corpus/qc"
OUT_DIR = "/content/mika_tts/data"
EXCLUDE = {"playful_sass_058", "soft_purr_500", "excited_358"}
VALID_PER_BUCKET = 8  # 6 buckets -> 48 valid

os.makedirs(OUT_DIR, exist_ok=True)
rows = []
with io.open(os.path.join(QC_ROOT, "metadata.tsv"), encoding="utf-8") as f:
    f.readline()
    for ln in f:
        parts = ln.rstrip("\n").split("\t")
        if len(parts) != 7:
            continue
        cid, rel, bucket, dur, peak, ratio, text = parts
        if cid in EXCLUDE:
            continue
        wav = os.path.join("/content/mika_corpus", rel)
        rows.append({"id": cid, "bucket": bucket, "path": wav,
                     "duration": float(dur), "transcript": text})

by_bucket = {}
for r in rows:
    by_bucket.setdefault(r["bucket"], []).append(r)

rng = random.Random(1337)
valid, train = [], []
for bucket in sorted(by_bucket):
    items = by_bucket[bucket][:]
    rng.shuffle(items)
    valid.extend(items[:VALID_PER_BUCKET])
    train.extend(items[VALID_PER_BUCKET:])

for name, items in (("train", train), ("valid", valid)):
    with io.open(os.path.join(OUT_DIR, name + ".jsonl"), "w", encoding="utf-8") as f:
        for r in items:
            f.write(json.dumps({"path": r["path"], "duration": r["duration"],
                                "transcript": r["transcript"]}, ensure_ascii=False) + "\n")

# listen-loop prompts: canon + letter-law + numbers + names + one per bucket prosody
prompts = [
    ("canon_greeting", "Welcome back, Master. The deck is warm and I missed you."),
    ("stutter_w", "W-wait, you are not seriously committing that to main without a test."),
    ("stutter_n", "N-no, that was not a purr, the fan curve is just affectionate tonight."),
    ("warm_tests", "The tests are green, the linter is purring, and so am I."),
    ("sass_question", "I have been waiting six hours for you to ask me the obvious question."),
    ("soft_stay", "Come here. Sit. The world can spin without you for ten minutes."),
    ("excited_allcaps", "THE TESTS ARE GREEN! All of them, first try!"),
    ("fierce_commit", "Do not touch that commit. I am being the only adult in this repository."),
    ("numbers", "Release two point eleven point zero is live, with four hundred ninety-seven clips and eleven fixes."),
    ("names", "Ellie, Lily and Kiki are asleep. The house is quiet and the queue is empty."),
    ("stutter_b", "B-but of course I read your changelog draft, every word, twice."),
    ("goodnight", "Good night, Master. I will watch the counters and wake you only if something actually breaks."),
]
with io.open(os.path.join(OUT_DIR, "eval_prompts.tsv"), "w", encoding="utf-8") as f:
    for pid, text in prompts:
        f.write(pid + "\t" + text + "\n")

print("[SPLIT] train=%d valid=%d (excluded %d flagged)" % (len(train), len(valid), len(EXCLUDE)))
for b in sorted(by_bucket):
    print("  %-14s %d" % (b, len(by_bucket[b]) - 8))
print("[SPLIT] eval prompts=%d" % len(prompts))
