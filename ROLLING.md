# ⏳ ROLLING — PURR-Engine
updated: 2026-12-27 13:50 · task: LANE 3 — v2.13.02-beta // THE WORLD BAY cut (Piper World + LANG filter) · next: Master audition of BOTH betas (2.13.01 zh + 2.13.02 world) → stable 2.14 graduation · LANE 1 still shelved (home wifi)

## ▶ LANE 3 (2026-12-27 DAY 2): v2.13.02-beta SHIPPED
- PIPER WORLD: 11 new MIT sub-cartridges SUB-07M..W (ru irina+dmitri · ar kareem · uk ukrainian_tts · pl darkman · nl pim · tr dfki · fa gyro · pt-BR faber · vi vais1000+lexicon/FST · hi pratham) + 11 VoiceDescriptors with languageCode tags · SHAs from k2-fsa GitHub asset digests (no downloads needed — API exposes sha256 now!). MMS expansion PARKED (only rus/ukr upstream, no digests, redundant with piper).
- LANG FILTER: catalogLanguageFilter in PurrForgeState (fail-open ALL) · pure languagePrefix/specLanguages/matchesLanguageFilter + LANGUAGE_ENDONYMS (endonyms = self-translating, zero localization cost) · third HUD dropdown LANG · rack+list+count chip follow · clear-× resets it · system-engine tip (RHVoice/eSpeak bridge = free reach, no code).
- SCARS TODAY (CI reds #5-#7, all fixed + laws burned into .clinerules/02): ① new top-level helpers unimported at call site (3rd time — law now says grep call sites) ② unescaped apostrophe in hand-written strings.xml (aapt kills whole resources build) ③ piper count assertions 8→19 in PurrTextProcessorTest (the every-count-test-same-commit law, again).
- PARKED (MIKA-Lab spikes): Silero v5 CIS (kk/tt/ba/sah — license verify + torchscript→onnx probe) · sherpa-onnx 1.13.8→2.0.x runtime migration (unlocks CosyVoice/F5-class) · MeloTTS ja/es/fr/ko frontends.
- MORNING CHECKLIST: ① audition v2.13.01 (zh) + v2.13.02 (world+filter) on device ② Kokoro multilingual eSpeak-path audition (ja/hi/pt — issue #2 law) ③ if green → 2.14 stable graduation (merge beta→main, re-pin, RELEASE_NOTES stable section) ④ Backburner hub + zh-polish/es/ja issues still NOT created ⑤ reply on #3 pointing at 2.13.02.

## ⏸️ SHELVED LANE (resume on home wifi): MIKA // LITE phonon 13.3M retrain — v2.1 redo
- zh-CN sweep LANDED: settings sheet + catalog chips/actions/descriptions + 72 toasts + Manga Dub dialogs + VoiceDesign placeholders + all 8 Academy steps + 2 fresh WHATS_NEW cards · en/zh strings.xml parity verified · SNAKE codes stay English (design law).
- FEATURES: PurrLocale (API33+ LocaleManager / pre-33 wrap) · APP_LANGUAGE pills in Settings AND on the Academy welcome slide · fail-open res maps (ACADEMY_STEP_BODY_RES, ACADEMY_WHATS_NEW_RES, subtitleRes/descriptionRes on specs, ROM-01..03 done).
- BETA CUT: release https://github.com/ProjectMIKA/PURR-Engine/releases/tag/v2.13.01-beta · tag v2.13.01-beta == sha e49684e9 (branch CI GREEN on that sha) · versionCode 76 / versionName 2.13.01 · TUTORIAL_VERSION 15 · tag-CI run 52070108882 attaching APK (poll /tmp/purr_tagci.txt).
- CI SCARS TONIGHT (4 reds, all fixed): ① duplicate imports in MikaComponents → always `grep '^import ' f | sort | uniq -d` after import edits ② ui.theme top-level helpers need EXPLICIT imports in ui.forge (no wildcards) ③ local val order (stepBody before typewriter) ④ TtsForgeViewModel missing R import + toast overload needed `vararg args: Any?` (nullable err.message).
- LEFT for 2.14 stable: spec grind (~300 strings, ROM-01..03 done) · multiline toasts (9 skipped: dynamic msgs + 1820-block) · PurrModels enum labels · Backburner hub + zh-polish/es/ja issues (planned, NOT yet created) · #3 comment pointing at beta (do after APK verifies).

## ⏸️ SHELVED LANE (resume on home wifi): MIKA // LITE phonon 13.3M retrain — v2.1 redo
- v2 round INVALID: v4 inversion targets garbage @300 steps (610/1000 train items) → r2000 gibberish (default AND no prompt). Root cause + local replays: out/inv_v4test · scars: MIKA-Lab/purr-mika-phonon-ft/README.md §Scars 2026-12-22 · full record HANDOFF §SESSION 2026-12-22 #12.
- v2.1: patch invert_dataset.py (steps v4 ~700-900 / v3 300-400 + decode-all + Whisper QC gate + retry/drop) → upload wavs ~320MB → invert+QC → ft 2500 b16 lr1e-5 --voice default → finisher run3/ → self_stop (~2-3 CU, balance 402.28) → audition + unseen-text gate → Master ears → ONNX export (8-frame loop, kv 6/latent 32/voice 512) + kyutai selective quant → spec sub_mika_lite_phonon13 → LITE chip off COMING SOON.
- OHANA: wavs upload = corpus_v3 242MB + corpus_v4_raw 77MB → allow ONLY on SSID `Ohana`; any other SSID = ask. (Hubbell_Public right now.)
- ARTIFACTS: MIKA-Lab/purr-mika-phonon-ft/out/ (data_v2, rungs_v2/ckpt-2000, inv_v4test, diag_v2, listen_v2) · ~/Downloads/mika-voice/{corpus_v3,corpus_v4_raw} · /tmp/m13/* · whisper venv ~/mika-voice-build-cache/venv · HF internals ProjectMIKA/mika-phonon-ft-internals run1/ run2/ (both INVALID) · commits MIKA-Lab 93b70f0+f118765, PURR 792cd49.
- housekeeping: HF token "Mika Phanon Model" leaked in chat logs — REVOKE after ship.

## ▶ LANE 2 (2026-12-23): v2.13 STABLE SHIPPED — the 2.12.XX cycle graduated (docs push 7dc)
- Master asks shipped in-place: PACING dial 0.70–1.45 → 0.50..2.50 (UI + transport clamp + 9 MangaDub coerces) · PurrProfile += narratorPitch/dialogueRateMultiplier/dialoguePitch/dialogueVolumeMultiplier (neutral defaults, serialization-safe) · scorer routes narrator mix (ACTION + SOFT narration — dead branch woken) vs dialogue mix · TtsForgeScreen: DualVoiceMixerSection (2 collapsible NARRATOR/DIALOGUE mixers, PACING/PITCH/VOLUME each + per-lane RESET) replaces shared split section · SimpleSliderRow deleted · vc73→74, versionName 2.12.04 · scorer tests updated + 4 new · purr-native-engine skill § synced.
- SHIPPED 2e4b492 (beta) · tag-CI 51508168192 GREEN 22:27:43 · APK PURR-Engine_V2.12.04_Android.apk 134.77MB attached.
- GRADUATED v2.13 (Master decree): vc75 · versionName 2.13 · tutorial v14 + STABLE_2_13 card · RELEASE_NOTES full-cycle section · LITE tar re-attached to v2.13 + PurrModels pin re-targeted (sha unchanged 1a4644e3) · PurrMikaModuleTest guard updated to stable pin + no -beta law · beta→main ff d2177c8 → guard-test fix 6d70b69 (tag-CI 1 failed 278: lite pin test → tag moved, release re-published --latest) → tag-CI 51512631447 GREEN 23:02:54 · v2.13 release: APK 134.77MB + tar 88.6MB · releases/latest = v2.13. NEXT: Master device audition on v2.13.

## ▶ AFTER AUDITION: Phase 2 MULTILINGUAL 40M (invoke colab-engine first; gated repos need HF auth; self-export selective-quant WER-gated; 10 lang subs) · SKILL_MAP audit (next due ~42) · phonon 13.3M retrain on home wifi (Lane 1).

## 🅿️ PARKED
- mannerism injection middleware — design docs/mika-voice/mannerism_injection_notes.md; build AFTER voice ships · 27_selective_quantize.py fallback only · PRIME promotion (Qwen3 0.6B ICL clone = on-device safety net) · 24L fp32 studio bundle retire-or-keep · Qwen lane P0/P1 (§7 rulings) · xn-ptts QNN eval · Gemini research brief · GachaSwipe §60B dev OAuth.

## 🧭 ANCHORS
- lab MIKA-Lab/purr-mika-phonon-ft/ (README = contract cheatsheet + scars + rerun) · spike lab MIKA-Lab/purr-phonon-small/ (pins out/sha_pins.txt) · distill recipe docs/mika-voice/colab/{26_distill_6l.py,mika_distill_6l.yaml} · qwen study docs/audit/qwen3-tts-perf-port-study.md.
- PURR files (line numbers in HANDOFF #11): PurrModels.kt · OnnxRuntimeEngine.kt · ModelCatalogTab.kt · TtsBackendRouter.kt · PurrHeavyEnginesTest.kt.

## ✅ DONE (newest first)
- [2026-12-27 #16] v2.13.01-beta // THE OPEN DOOR cut (e49684e9 · vc76 · TV15 · full zh-CN sweep + Academy language door + 4 CI scars fixed) — Master morning audition pending
- [2026-12-27 #15] issue #2 closed (fixed v2.9.2) + issue #3 answered + v2.14 localization scaffold LANDED (PurrLocale + 43-key externalization + zh-rCN + APP_LANGUAGE row + LOCALIZATION.md)
- [2026-12-23 #14] v2.13 STABLE SHIPPED (6d70b69 · tag-CI 51512631447 green · APK 134.77MB + LITE tar 88.6MB · latest endpoint · graduation: re-pin + guard test + draft-recovery scar)
- [2026-12-23 #13] v2.12.04-beta PUBLISHED (2e4b492 · prerelease · CI 51508168192) — per-voice mix + 0.5x–2.5x dial
- [2026-12-22 #12] v2 round invalid → root cause v4 inversion targets · QC-gate scar law · shelved for home wifi
- [2026-12-18 #11b] v2.12.03-beta SHIPPED (d95fca5 · prerelease · CI 3/3 · APK 134.77MB · vc73 TV12) — awaiting device gate
- [2026-12-17 #11] Phonon small tiers SUB-17B/C/D + LITE COMING SOON
- [2026-12-13 #10] device gate failed → kyutai selective-quant doctrine
- [2026-12-12 #9e] v2.12.02-beta SHIPPED (13b7210 · vc72)

## ⚡ CONTEXT
⏸️ SHELVED 2026-12-22 (Master: "continue on home wifi") · nothing in flight · 0 colab sessions · artifacts local + pushed · boundary: READY
