package com.projectmika.purrtts.core.purr

/**
 * ✨ MIKA'S INSTALL RECONCILER (v2.8.0) ✨
 * WHY: the app keeps TWO truths — the persisted `modelStates` and the files actually on disk —
 * and they can disagree in BOTH directions. A device that clearly HAS the ROM-18 files still
 * reported "cartridge not downloaded" because the persisted state lagged behind the disk; the
 * reverse (a phantom INSTALLED entry whose weights vanished) also happens after manual cleanup
 * or a half-finished extract. Every gate used to trust only one of the two.
 *
 * This reconciler is the ONE verdict used by the catalog card, the warm gate and the engines:
 *   - state + disk agree            → ConsistentInstalled / ConsistentAbsent
 *   - install/verify job in flight  → Busy (never fight an active job)
 *   - files present, state lags     → HealToInstalled (caller persists INSTALLED)
 *   - state INSTALLED, files gone   → FilesMissing (caller lists the exact files for resume)
 *
 * PURE — no Android/File imports (the caller injects the disk check) — unit-tested in
 * PurrInstallReconcilerTest.
 */
object PurrInstallReconciler {

    /** One required file inside a native bundle dir (primary GGUF + every extraAsset). */
    data class ExpectedAsset(val relativePath: String)

    sealed class Verdict {
        /** State and disk agree: installed and complete. */
        object ConsistentInstalled : Verdict()

        /** State and disk agree: absent (or failed) and the full file set is not present. */
        object ConsistentAbsent : Verdict()

        /** A download/verify/extract job is in flight — leave the state untouched. */
        object Busy : Verdict()

        /** Files are all present but the persisted state lags → caller should mark INSTALLED. */
        data class HealToInstalled(val reason: String) : Verdict()

        /** State claims INSTALLED but files are missing → caller lists + offers a resume download. */
        data class FilesMissing(val missing: List<String>) : Verdict()
    }

    private val BUSY_STATES = setOf(
        DownloadState.DOWNLOADING,
        DownloadState.VERIFYING,
        DownloadState.EXTRACTING
    )

    fun verdict(
        state: DownloadState?,
        expected: List<ExpectedAsset>,
        isFilePresent: (String) -> Boolean
    ): Verdict {
        if (state != null && state in BUSY_STATES) return Verdict.Busy
        if (expected.isEmpty()) {
            return if (state == DownloadState.INSTALLED) Verdict.ConsistentInstalled else Verdict.ConsistentAbsent
        }
        val missing = expected.filterNot { isFilePresent(it.relativePath) }.map { it.relativePath }
        return when {
            missing.isEmpty() && state == DownloadState.INSTALLED -> Verdict.ConsistentInstalled
            missing.isEmpty() -> Verdict.HealToInstalled("all ${expected.size} bundle file(s) verified on disk")
            state == DownloadState.INSTALLED -> Verdict.FilesMissing(missing)
            else -> Verdict.ConsistentAbsent
        }
    }
}
