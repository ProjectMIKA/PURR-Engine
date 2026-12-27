---
name: purr-release
description: PURR-TTS release flow — version bumps, RELEASE_NOTES/README sync, tagging, CI APK build, gh release publishing. Use when cutting a PURR-Engine release or touching version/CI files.
---

# ✨ PURR-ENGINE RELEASE FLOW ✨

GachaSwipe's `release` skill pattern, adapted to the native Android repo. CI builds; you document.

## 🗣️ BUILD REALITY — SAY IT RIGHT (law, 2026-12-27)
**CI is the builder — the APK is always one push away. Never phrase the missing local
Android SDK as "we can't build."** Verification = push → `gh run watch <run-id>` → green.
Retrieve an APK outside a release: `gh run download <run-id> -n PURR-Engine-Release-APK`
(the artifact is pre-named `PURR-Engine_VX.Y.Z_Android.apk`). Local sanity check that
needs no SDK: `python3 scripts/verify_project.py`.

## Version sources (all must agree before building)
1. `app/build.gradle.kts` → `versionCode` (ONE global counter — increment by 1 per
   release on EITHER channel) + `versionName` per the channel doctrine below
   (stable `X.Y`, beta `X.Y.0N`).
2. `RELEASE_NOTES.md` → prepend `# 🌌 PURR-TTS vX.Y.Z // <Codename>` section with
   `### ✨ What's New since v<prev>` bullets + `### 📦 Android APK Packages (Attached Below)`
   naming the single `PURR-Engine_VX.Y.Z_Android.apk`, then `---` separator. Newest on top.
3. `README.md` → **NO changelog** — the GitHub Releases page is the canonical public
   changelog (README is app-info only; it carries only a pointer to the Releases page).

## 🌙 BETA CHANNEL DOCTRINE (v2.11.01+ — born when the v2.11.x bug-hunt flooded Releases)

Two channels, one repo, one signing key, one `versionCode` counter:

| | Stable | Beta |
|---|---|---|
| versionName | `X.Y` (`2.11`, `2.13`) | `X.Y.0N` — the CURRENT stable's minor + zero-padded index (`2.12.01`, `2.12.02`) |
| tag | `vX.Y` | `vX.Y.0N-beta` |
| GitHub release | normal (`draft=false`) | **`--prerelease` ALWAYS** (groups under "Pre-releases", excluded from `releases/latest`) |
| branch | `main` | `beta` (created from main; graduation = merge to `main`) |
| app update path | in-app check offers newer stable | manual only; the check points at the latest stable |

**Numbering law (Master's correction, 2026-12-08):** betas carry the CURRENT stable's minor
and the stable that concludes the cycle lands **one minor above the beta series** — on stable
`2.13`, betas are `2.13.XX` and they graduate to `2.14`. This is FORCED by the plain-numeric
update comparator: a beta `2.13.01` outranks a hypothetical stable `2.13`, so the graduating
stable must be `2.14` for the betas to ever be offered it. **One-time transition:** legacy
stable patches `2.11.1` / `2.11.2` burned the `2.11.XX` namespace (they read as betas under
this scheme, and any `2.11.0X` beta would rank BELOW shipped stable `2.11.2`), so the first
beta series jumps to **`2.12.XX`**, graduating to stable **`2.13`**. Grandfathered:
`v2.11.01-beta` stays as shipped; its installs get offered `2.13` when it lands.

**Laws:**
- **Never a subdirectory for beta APKs.** APKs and engine tars live ONLY as release
  assets (the 287MB scar). GitHub's Pre-releases group IS the "separate beta page" —
  do not invent folder channels.
- **The `--prerelease` flag is load-bearing**: `releases/latest` (the in-app update
  endpoint) excludes prereleases by definition. Publish a beta WITHOUT the flag and
  every stable user gets told to install it. There is no separate endpoint to fix that.
- **Graduation**: device-confirm the beta → bump versionName to the next stable `X.Y`
  + versionCode → merge `beta` → `main` → normal stable release flow below.
- **Re-pin engine URLs on graduation**: if the beta attached a new engine tar,
  re-attach it to the stable release and update the pinned URL + sha in
  `PurrModels.kt` (direct asset URLs from a prerelease work, but the stable release
  must stay self-contained).
  **Guard test moves in the SAME commit (v2.13 scar, 2026-12-23)**: `PurrMikaModuleTest >
  lite engine spec is pinned to the exported bundle` asserts the LITE `downloadUrl` host
  release. The v2.13 graduation re-pin (v2.12.02-beta -> v2.13) tripped it in tag-CI (278
  tests, 1 failed, APK never attached). Whenever a `downloadUrl` in PurrModels changes,
  update that test in the same commit - it now asserts the stable `v2.13` path AND that the
  pin contains no `-beta`. Recovery when tag-CI fails after publish: fix -> commit -> merge
  main -> `git tag -f v2.13 <newsha>` -> `git push origin :refs/tags/v2.13` + re-push tag ->
  release flips to DRAFT (scar) -> `gh release edit v2.13 --target <newsha> --draft=false
  --latest` -> verify `releases/latest` -> new tag-CI attaches the APK.
- **Beta release order (same scar, beta flavor)**: `gh release create vX.Y.0N-beta
  --target <full-sha> --prerelease --title ... --notes-file ...` FIRST, then
  `git push origin beta vX.Y.0N-beta` → tag-CI attaches the APK.
- **Beta notes are short-form**: `RELEASE_NOTES.md` gets a compact
  `# 🌌 PURR-TTS vX.Y.0N BETA // ...` section; the graduating stable release gets the
  full changelog covering the whole cycle.
- **`TUTORIAL_VERSION` still bumps on every beta** (the Academy patchnotes popup is the
  in-app changelog — beta testers deserve to see what changed).
- **README channels table** (Installation section) documents the doctrine publicly —
  update it whenever the doctrine changes.
- **Update checker contract** (`PurrUpdateChecker.kt`): stable = two dot-parts,
  beta = three — `isBetaVersion()` derives the channel from the versionName, and
  `isNewerVersion()` needs no channel awareness (a beta is always numerically below
  the next stable minor). Unit tests in `PurrUpdateCheckerTest` guard the boundaries.


1. `python3 scripts/verify_project.py` locally (must print VERIFICATION PASSED).
2. Commit: `vX.Y.Z: <summary>` (short imperative).
3. `git tag vX.Y.Z` — **REQUIRED every release, no exceptions** (untagged = unreachable release).
4. `git push origin main --tags` (or `git push origin main vX.Y.Z`).
5. CI (`.github/workflows/build-android-apk.yml`) auto-runs on the tag: fetch sherpa AAR →
   verify_project.py → unit tests → assembleRelease → `builds/PURR-Engine_VX.Y.Z_Android.apk` → attaches to the GitHub Release IF it already exists.
6. Create the release (CI only uploads to EXISTING releases):
   ```
   gh release create vX.Y.Z \
     builds/PURR-Engine_VX.Y.Z_Android.apk \
     --title "PURR-TTS vX.Y.Z // <Codename>" --notes-file release_notes.md
   ```
   (Order matters: push tag → wait green CI → create release → CI-on-tag already ran, so either
   create the release BEFORE pushing the tag with `--target main`, or `gh release upload --clobber`
   after. Prefer: create release first with draft=false and no assets, push tag, CI attaches.)
7. Rotate artifacts locally: keep newest in `builds/`, `git mv`-style move olders to `archive/`
   (both gitignored — local only).

## Past release codenames (continue the pattern)
v1.0.0 The Neural Voice Forge · v1.1.0 The Cartridge Bay Overhaul · v1.2.0 (Stylized Voice
Dropdown, Ejectable System Cartridge & NPU Models) · v1.3.0 (KittenTTS, 6 Piper Voice Packs,
Bottom HUD, Cyberdeck OS Modules & Audio Media Exporter) · v1.3.1 (Glassmorphic Icon HUD,
Phasing Transitions & Custom Cyberdeck SVG Icons) · v1.3.2 (Crystal-Clear Audio, KittenTTS Fix
& Full OOV Word Pronunciation) · v1.7.0 The Heavy Local Fleet · v1.8.0 The Audiobook Constructor
· v1.8.1 The Trust Renewal · v1.8.2 The Adreno Offload.

## CI gates that can fail the release
- `verify_project.py`: missing/empty required file, invalid XML, manifest missing TTS service
  contract entries, unbalanced Kotlin delimiters, <54 Kokoro voice IDs, <6 SHA-256 bundles.
- Unit tests (`testDebugUnitTest`): all suites in `app/src/test/`.
- Release APK must exist at `app/build/outputs/apk/release/app-release.apk` or packaging fails.

## Keystore
CI generates `release.keystore` via keytool (passes default `purrtts`); local builds use debug
signing if no keystore exists. Never commit keystores (`.gitignore` covers `*.keystore`).

## Release scar (do not re-learn)
- **v1.8.1 `gh release create --target <branch>` ref-cache race**: creating the release with
  `--target main` IMMEDIATELY after `git push origin main` resolved main to the PREVIOUS head —
  the v1.8.1 tag got created on the v1.8.0 commit, CI built the old code and attached
  `V1.8.0`-named APKs to the v1.8.1 release. ALWAYS pass the explicit commit SHA
  (`gh release create vX.Y.Z --target <sha>`) or push the tag with git FIRST
  (`git push origin vX.Y.Z`) and create the release after. If wrong assets land:
  `gh release delete-asset`, delete the remote tag, re-push the local tag (git push can't race),
  and either let the fresh tag-CI attach or `gh run download <run-id> -n PURR-Engine-Release-APK`
  + `gh release upload vX.Y.Z *.apk --clobber` manually.
- **`--target <sha>` can ALSO be rejected** ("Release.target_commitish is invalid") during
  API replication lag even when the commit exists — fallback: confirm `main` via
  `git ls-remote origin refs/heads/main` (the authoritative git endpoint, not the REST cache)
  and use `--target main`, then IMMEDIATELY verify `git ls-remote origin refs/tags/vX.Y.Z`
  equals the expected SHA before relying on the tag CI.
- **Deleting a release's tag CONVERTS the release into a DRAFT** (invisible to users and to
  `releases/latest` — v1.8.1 sat as a draft with correct APKs while v1.8.0 still looked "latest").
  After any tag delete/re-push recovery, ALWAYS re-publish:
  `gh release edit vX.Y.Z --draft=false --latest`, then re-verify
  `gh api repos/<owner>/<repo>/releases/latest` points at the new tag.

- **v2.9.0 smoke scar (main-first gating paid off)**: the first push failed ONLY at
  `compileDebugUnitTestKotlin` (three "Unsupported escape sequence" errors in
  `PurrDialogueSessionTest`) while `compileDebugKotlin` passed -- the main sources were
  fine; the generated TEST helpers carried literal backslashes inside char literals.
  Gating main CI green BEFORE pushing the tag meant zero release damage and no tag
  dance. Gen-tooling law: when scripting Kotlin source, build quote chars with Python
  chr(0x22) / chr(0x201C) / chr(0x201D) -- never backslash concatenation (the command
  layer decodes escapes and mangles them into invalid Kotlin). Kotlin char literals for
  straight and curly quotes need NO escaping at all.

- **v2.12.04 surrogate-pair scar (2026-12-23)**: the same gen-tooling law bites PYTHON too —
  writing an emoji as a surrogate PAIR (ud83c/udfa7 halves in a Python string) is invalid
  UTF-8: `io.open(...,'w').write()` throws `UnicodeEncodeError: surrogates not allowed`
  MID-WRITE, leaving the target .kt file TRUNCATED (verify_project then fails
  "missing or invalid package declaration"). Recovery: `git checkout -- <file>` (the write
  never got committed) and re-apply. ALWAYS build emojis with `chr(0x1F3A7)` /
  `🎧` (full codepoint), never surrogate halves, never backslash escapes.
- **v2.12.04 release-order refinement (2026-12-23)**: `gh release create --target <sha>`
  422s with "target_commitish is invalid" when the commit is not on the remote yet — the
  beta order that works: (1) `git push origin beta` (branch only — no tag, no CI fire),
  (2) `gh release create vX.Y.0N-beta --target <full-sha> --prerelease --notes-file`,
  (3) `git tag vX.Y.0N-beta <sha>` + `git push origin vX.Y.0N-beta` (the release API
  already minted the remote tag at the exact sha; the local tag push is a verified no-op
  and the tag-push event is what feeds tag-CI). ls-remote the tag == sha before walking away.

- **v2.10.0 tag-CI 429 scar (2026-12-05)**: the `Fetch Prebuilt sherpa-onnx Android JNI AAR`
  step died twice with `curl: (22) HTTP 429` - GitHub rate-limited the unauthenticated release-asset
  download after three heavy CI runs in one hour. It is INFRA, not code: the green main-run
  artifact is already the signed APK. Fix at release speed:
  `gh run download <green-main-run-id> -n PURR-Engine-Release-APK -D /tmp/apk_art` (the artifact is
  pre-named `PURR-Engine_VX.Y.Z_Android.apk`), then `gh release upload vX.Y.Z <apk> --clobber` and
  verify `releases/latest`. Leave the red tag-run for a later `gh run rerun --failed`; never block
  a release on infra throttling.

- **THE EVERY-RELEASE CHANGELOG LAW (v2.10.1, was forgotten v1.8.x -> v2.10.0)**: PURR-Engine's
  in-app update changelog is the MIKA'S ACADEMY patchnotes popup (`PurrTutorialSteps.kt`). EVERY
  release: bump `TUTORIAL_VERSION` and rewrite the `PURR_WHATS_NEW` highlight cards for what
  actually shipped (headline systems only, no iteration noise), and fix any version-count copy in
  `PURR_TUTORIAL_STEPS` bodies (e.g. the MODULES tab tool count). Returning users then get the
  patchnotes popup exactly once per bump. Forgetting this = users install blind.
