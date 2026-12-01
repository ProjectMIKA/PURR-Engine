package com.projectmika.purrtts.core.purr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * ✨ PURE-JVM TESTS FOR THE INSTALL RECONCILER (v2.8.0 BUG-3) ✨
 * Locks the one verdict every gate uses: state+disk agree, busy jobs are never fought,
 * lagging state heals to INSTALLED, and phantom installs name their missing files.
 */
class PurrInstallReconcilerTest {

    private val expected = listOf(
        PurrInstallReconciler.ExpectedAsset("backbone-ptq.gguf"),
        PurrInstallReconciler.ExpectedAsset("zac-keep2.gguf"),
        PurrInstallReconciler.ExpectedAsset("voices/a.embedding.npy")
    )

    private fun present(vararg paths: String): (String) -> Boolean {
        val set = paths.toSet()
        return { rel -> rel in set }
    }

    @Test
    fun `installed state with every file present is consistent`() {
        val verdict = PurrInstallReconciler.verdict(
            DownloadState.INSTALLED,
            expected,
            present("backbone-ptq.gguf", "zac-keep2.gguf", "voices/a.embedding.npy")
        )
        assertTrue(verdict is PurrInstallReconciler.Verdict.ConsistentInstalled)
    }

    @Test
    fun `files present with lagging state heals to installed`() {
        val verdict = PurrInstallReconciler.verdict(
            DownloadState.NOT_INSTALLED,
            expected,
            present("backbone-ptq.gguf", "zac-keep2.gguf", "voices/a.embedding.npy")
        )
        assertTrue(verdict is PurrInstallReconciler.Verdict.HealToInstalled)
        // No persisted entry at all (null state) is the same lagging-state class.
        val nullState = PurrInstallReconciler.verdict(
            null,
            expected,
            present("backbone-ptq.gguf", "zac-keep2.gguf", "voices/a.embedding.npy")
        )
        assertTrue(nullState is PurrInstallReconciler.Verdict.HealToInstalled)
    }

    @Test
    fun `installed state with missing files reports the exact list`() {
        val verdict = PurrInstallReconciler.verdict(
            DownloadState.INSTALLED,
            expected,
            present("backbone-ptq.gguf")
        )
        assertTrue(verdict is PurrInstallReconciler.Verdict.FilesMissing)
        val missing = (verdict as PurrInstallReconciler.Verdict.FilesMissing).missing
        assertEquals(listOf("zac-keep2.gguf", "voices/a.embedding.npy"), missing)
    }

    @Test
    fun `absent state with missing files stays absent`() {
        val verdict = PurrInstallReconciler.verdict(
            DownloadState.NOT_INSTALLED,
            expected,
            present("backbone-ptq.gguf")
        )
        assertTrue(verdict is PurrInstallReconciler.Verdict.ConsistentAbsent)
        val failed = PurrInstallReconciler.verdict(
            DownloadState.FAILED,
            expected,
            present()
        )
        assertTrue(failed is PurrInstallReconciler.Verdict.ConsistentAbsent)
    }

    @Test
    fun `busy states are never fought`() {
        listOf(DownloadState.DOWNLOADING, DownloadState.VERIFYING, DownloadState.EXTRACTING).forEach { busy ->
            val verdict = PurrInstallReconciler.verdict(busy, expected, present())
            assertTrue("$busy must pass through untouched", verdict is PurrInstallReconciler.Verdict.Busy)
        }
    }

    @Test
    fun `empty expected returns consistent verdicts`() {
        assertTrue(
            PurrInstallReconciler.verdict(DownloadState.INSTALLED, emptyList(), present()) is
                PurrInstallReconciler.Verdict.ConsistentInstalled
        )
        assertTrue(
            PurrInstallReconciler.verdict(DownloadState.NOT_INSTALLED, emptyList(), present()) is
                PurrInstallReconciler.Verdict.ConsistentAbsent
        )
    }
}
