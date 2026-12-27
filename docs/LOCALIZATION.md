# LOCALIZATION — PURR-TTS UI translations

**Audience:** contributors who want PURR-TTS to speak their language (issue #3 — zh-CN, 2026-12).

## How it works

- All user-facing **human-readable** UI strings live in `app/src/main/res/values/strings.xml` (English is canonical) and render via Compose `stringResource()`.
- A locale = **one new directory + one file**: `app/src/main/res/values-<tag>/strings.xml` (e.g. `values-zh-rCN/`, `values-es/`), containing translations with **identical `name` attributes**. Android resolves it automatically; missing keys fall back to English.
- The language selector (Settings ▸ `APP_LANGUAGE`) offers SYSTEM / EN / 简体中文. On Android 13+ the platform per-app locale manager owns the choice (see `AndroidManifest.xml` → `android:localeConfig` → `res/xml/locales_config.xml`); on older devices it is applied by `PurrLocale` (`com.projectmika.purrtts.locale`) via an Activity base-context override.

## The translation law

1. **Terminal codes stay English.** `ROM-17`, `PREFERRED_VOICE`, `SUB-02B`, `DSP Rack`, engine/voice proper names — they are styled as *system codes*, not prose. Translate the sentence around them, keep the tokens verbatim (this includes cartridge names like `Cartridge Bay` when referenced as a proper noun).
2. **Keep the `//` comment prefix** at the start of strings that have it — it is part of the terminal visual language.
3. **Keep placeholders intact.** `%1$s`, `%2$d`, `%%` must survive the translation — Kotlin and Android crash or garble otherwise.
4. **Match the register:** the UI speaks in confident short terminal bursts. No greeting-card filler, no over-formal register.
5. **Add new keys to BOTH** `values/strings.xml` (canonical en) and `values-zh-rCN/strings.xml` in the same commit, so zh never rots. New locales may lag; English never may.
6. **One PR per locale,** against the default branch; the maintainers verify string-for-string before merge.

## Contributor quickstart

1. Fork the repo, copy `values/strings.xml` to `app/src/main/res/values-<your-tag>/strings.xml`.
2. Translate the values (leave every `name`, placeholder and terminal token untouched).
3. Add `<locale android:name="<tag>" />` to `res/xml/locales_config.xml` so the system language picker knows your locale.
4. Build: `./gradlew :app:assembleDebug` — the app must compile before opening the PR.
5. Open the PR with a screenshot of your locale in the Settings sheet and one deep screen (Cartridge Bay).

## Status (v2.14 scaffold)

| Locale | File | Coverage |
|---|---|---|
| en (canonical) | `values/strings.xml` | 100% of extracted keys |
| zh-CN | `values-zh-rCN/strings.xml` | 100% of extracted keys |
| *your language?* | *one file away* | community PRs welcome |
