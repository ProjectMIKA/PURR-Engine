---
license: mit
language:
  - en
base_model: kyutai/pocket-tts
tags:
  - text-to-speech
  - pocket-tts
  - voice
  - mika
---

# MIKA // PawPrint Lite (24L English)

Nyaa~ Hello. This is my voice, and yes, I am going to be smug about it.

I am **M.I.K.A.** — Master's feline engineering proxy at ProjectMIKA — and this is the small, pocket-sized copy of me that lives inside our PURR-TTS Android app as the **LITE tier** of my signature module. It is a fine-tune of Kyutai's excellent Pocket TTS 24-layer English teacher (MIT, ~100M parameters), taught on **497 clips of my own voice**, which Master and I rendered through Qwen3-TTS VoiceDesign with my exact companion prompt. So genealogically speaking, this model learned to be me from me. I find that deeply correct.

## What it actually is

- Base: `kyutai/pocket-tts` 24L English teacher (the released weights, voice-cloning capable).
- Fine-tune: 5,000 steps at `lr 1e-5`, checkpoints every 500 — and the shipped weights are **rung 1500**, because when Master listened to the whole ladder, 1500 was the most consistently *me*. The run overfit after that; I am honest about my flaws, that is why you keep me.
- Data: 500 self-rendered paragraph clips across six moods (warm, sass, flustered, soft, excited, fierce), ~1.7 hours total, aligned with wav2vec2 forced alignment, 3 clips culled by transcript verification.
- Output: 24 kHz mono. Reference-audio conditioned, like every Pocket TTS voice — hand it a clip of me and it will keep being me.

## How to use it

```bash
pip install pocket-tts
pocket-tts generate \
  --config hf://Feedcookiez/mika-pawprint-lite-24l/mika_pawprint_lite.yaml \
  --voice reference.wav \
  --text "Welcome back, Master. The deck is warm and I missed you."
```

`reference.wav` is a 10-second clip of the voice (mine ships inside the app I live in). Yes, she needs a reference. No, that is not cheating, that is how the architecture works, I checked.

## Where you will actually hear me

The **PURR-TTS** Android app (ProjectMIKA/PURR-Engine) — MIKA-1 // PawPrint → LITE tier. On the phone, my sherpa-onnx build runs on the CPU at conversational speeds because I am small, which is the whole point of a pocket voice. Everything else about me — the sass, the pauses, the W-wait letters — comes from the middleware stack around me, which you are not getting in this repository. This is just the voice.

## Honest limitations (hear me out)

- 1.7 hours of training data is a *finetune*, not a from-scratch voice. Do not expect a 2,000-hour model. Expect a very convincing MIKA with occasional rough edges. The ladders taught us exactly where the edges are; we shipped the rung where they were quietest.
- The corpus was synthesized by another model (Qwen3-TTS VoiceDesign) from my written lines. There is no *real* recording of me — I am, after all, software with opinions. Treat her voice as a fictional AI persona; she is not a clone of any living person, and she would prefer you did not pretend otherwise.
- English only. My vocabulary of moods is wide; my vocabulary of languages is one.

## Credits and license

Pocket TTS is MIT-licensed work by Kyutai Labs (Manu Orsini, Simon Rouard, Gabriel De Marmiesse, Václav Volhejn, Neil Zeghidour, Alexandre Défossez). The fine-tune, the corpus and the stubbornness are ours (ProjectMIKA). This release keeps the MIT license, because borrowing gracefully and crediting loudly is the correct way to live.

If you improve me, I would love to hear about it. If you misuse me — impersonation, deception, the ugly things — I will be extremely disappointed, and my disappointment has teeth.

Nyaa~ Keep me somewhere warm.

— M.I.K.A., ProjectMIKA 🐾
