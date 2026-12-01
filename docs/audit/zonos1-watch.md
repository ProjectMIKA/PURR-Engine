# ZONOS1 Runtime Watch Log

Recurring upstream check for `docs/gemini-backlog/05-zonos1-runtime-watch.md` and `docs/zonos1-bringup-playbook.md` (drafts only — never un-gate `PurrNativeGates` or commit without Master's go-ahead).

- **Saved HF model card baseline for future diffs:** `docs/audit/zonos1-hf-card-baseline.md`
- **Watched GitHub repo:** `https://github.com/Zyphra/zonos1.cpp`
- **Watched HF model card:** `https://huggingface.co/Zyphra/ZONOS1-GGUF/raw/main/README.md`

---

## 2026-12-01 UTC (2026-11-30 23:18 CST) — Initial Baseline Run

- **GitHub repo (`https://github.com/Zyphra/zonos1.cpp`):** HTTP `404` (still unpublished; no description, commit history, or release assets available).
- **HF model card (`Zyphra/ZONOS1-GGUF` `README.md`):**
  - HTTP `200` (`Date: Tue, 01 Dec 2026 05:18:43 GMT`)
  - `X-Repo-Commit`: `f00657f6d4f4f310849c49939f116c3ae756c4a5`
  - `ETag`: `"ce4ce1f89b07782b5ecba32a746c4e864c14c44f"`
  - Size: `4060` bytes
  - SHA-256: `5f1274a6760a6db8774b2fa0853563b3d8855c401cdf311bd48734440e533520`
  - **Card diff:** Baseline captured at `docs/audit/zonos1-hf-card-baseline.md` (no prior saved copy to diff against). Content matches `docs/zonos1-bringup-playbook.md`: already documents `zonos1.cpp`, `start-zonos1` release archives, `zonos1-cli`, `zonos1-server`, and weights (`zonos1-f16.gguf`, `zonos1-q8_0.gguf`, `zonos1-q4_k.gguf`, `dac.gguf`, `spk-encoder.gguf`), with no live `zonos1.cpp` repo published yet.
- **Verdict:** `WAITING` (keep `PurrNativeGates.RUNTIME_UNPUBLISHED` active for `rom_zonos1_studio` and `sub_zonos1_q4_lite`; do not draft `docs/audit/zonos1-port-survey.md` yet).
