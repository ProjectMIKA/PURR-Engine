# MIKA // LITE — Mannerism Injection (PARKED — build after the voice ships)

Status: DESIGN ONLY (2026-12-21, Master ruling: skip instruct-purr; train the WORDS,
sprinkle at runtime). The Phonon 13.3M MIKA voice is trained on text-anchored
catgirl vocalizations (`MIKA-Lab/purr-mika-phonon-ft/corpus_v4/mannerisms.tsv`):
Nyaa / Mrow / Mmm / Prrr / Hmph / Grrr / Nya — so the model performs them
correctly wherever they appear in text.

## Design: silent mannerism injection in the TTS pathway

- WHERE: PURR TTS middleware text-rules stage (the `supportsTextRules` lane), AFTER
  the LLM/chat layer — inject into the SYNTHESIS COPY only, never stored history
  (KV-cache/history laws untouched).
- WHAT: probabilistically insert trained mannerism words at safe slots:
  sentence-initial ("Nyaa, ..."), sentence-terminal ("..., nyaa."), or standalone
  tail ("... Mrow."). Vocabulary = ONLY words present in mannerisms.tsv.
- GUARDS: rate-limit (<= 1 per utterance, ~10-20% of utterances, per-utterance
  cooldown), seeded/deterministic per utterance id (reproducible A/B),
  MIKA-voice-gated (rom_mika_voice cartridge only — other characters never nya),
  respect text-rules ordering (after normalizers, before tokenizer), no injection
  into code/URL/number spans, never inside quotes.
- WHY SAFE: injection vocabulary is exactly the trained vocabulary — placement is
  the only new information, so the TTS renders it flawlessly.
- PURR bender alternative (also parked): DSP purr tremolo (~25 Hz) on purr-tagged
  utterances as a zero-training garnish; independent of this note.


## Ear-test log (2026-12-21)

Qwen VoiceDesign test render (54 lines, 0.15 CU): Nyaa / Mrow / Mmm / Prrr / Hmph /
Grrr / Nya = GOOD (Master ears). **Mrrp / Mrr FAILED** — Qwen cannot emit that
cluster; cut from the vocabulary (7 lines re-anchored to approved words).
