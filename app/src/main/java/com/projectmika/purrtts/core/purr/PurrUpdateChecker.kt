package com.projectmika.purrtts.core.purr

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

/**
 * ✨ MIKA'S PURR-TTS UPDATE CHECKER (v1.8.4) ✨
 * MANUAL update check for the Settings sheet — deliberately NO background polling:
 * zero scheduled work, zero wake-locks, zero silent traffic (Master's standing law).
 * One tap → one GET to GitHub's `releases/latest` endpoint → version compare →
 * (newer?) the caller hands the release page to the user's browser for downloading.
 *
 * Pure JVM (java.net + kotlinx.serialization — no Android imports) so the compare
 * and parse halves stay unit-testable in CI (`PurrUpdateCheckerTest`).
 *
 * Fail-soft everywhere: any network/parse failure returns null = "check failed"
 * (the UI toasts it) — it never throws into the caller and never hangs the sheet
 * (both socket timeouts are capped at 10s).
 */
object PurrUpdateChecker {

    /**
     * GitHub's always-current release endpoint. Unauthenticated = 60 req/hr per IP,
     * which is plenty for a manual button — this is exactly why there is no polling.
     */
    const val RELEASES_LATEST_URL = "https://api.github.com/repos/ProjectMIKA/PURR-Engine/releases/latest"

    private val json = Json { ignoreUnknownKeys = true }

    @Serializable
    data class LatestRelease(
        // GitHub's API speaks snake_case (`tag_name`, `html_url`) — kotlinx-serialization
        // does NOT auto-map camelCase, so the @SerialName bindings are load-bearing.
        @SerialName("tag_name") val tagName: String = "",
        val name: String = "",
        @SerialName("html_url") val htmlUrl: String = ""
    )

    /** Dot-separated numeric parts of a version — `v`/`V` prefix and `-`/`+` suffixes stripped. */
    private fun numericParts(version: String): List<Int> = version.trim()
        .removePrefix("v").removePrefix("V")
        .substringBefore('-').substringBefore('+')
        .split('.')
        .map { it.toIntOrNull() ?: 0 }

    /**
     * ✨ SEMVER LAW: strict numeric compare over dot-separated parts. `v`/`V` prefix
     * tolerated, missing parts read as 0, and pre-release/build suffixes (`-beta`,
     * `+meta`) are STRIPPED before comparing — a suffix never promotes a version,
     * so `1.8.3-beta` == `1.8.3` (not newer). Stable tags are `vX.Y`, beta tags
     * `vX.Y.0N-beta` — the suffix strip keeps both comparable.
     */
    fun isNewerVersion(latest: String, current: String): Boolean {
        val latestParts = numericParts(latest)
        val currentParts = numericParts(current)
        for (index in 0 until maxOf(latestParts.size, currentParts.size)) {
            val latestValue = latestParts.getOrElse(index) { 0 }
            val currentValue = currentParts.getOrElse(index) { 0 }
            if (latestValue != currentValue) return latestValue > currentValue
        }
        return false
    }

    /**
     * ✨ BETA CHANNEL DOCTRINE (2026-12-08) ✨ — stable builds are TWO dot-parts
     * (`2.11`, `2.13`); beta builds are THREE — the CURRENT stable's minor plus a
     * zero-padded beta index (`2.12.01`, `2.12.02`). The cycle graduates to the
     * NEXT minor (betas `2.12.XX` -> stable `2.13`, then betas `2.13.XX` ->
     * stable `2.14`), which is FORCED by [isNewerVersion]'s plain numeric compare:
     * a beta `2.12.01` outranks a hypothetical stable `2.12`, so only a `2.13`
     * can ever be offered to it. Legacy patches `2.11.1`/`2.11.2` burned the
     * `2.11.XX` namespace (they read as betas now, and any `2.11.0X` beta would
     * rank BELOW shipped stable `2.11.2`), so the first beta series jumped to
     * `2.12.XX` and graduates to `2.13`. Stable installs can never be told about
     * a beta: GitHub's `releases/latest` excludes prereleases, and beta releases
     * are always published with `--prerelease`.
     */
    fun isBetaVersion(version: String): Boolean = numericParts(version).size >= 3

    /** Parses a `releases/latest` JSON payload; fails soft to null on anything odd. */
    fun parseLatestRelease(payload: String): LatestRelease? = runCatching {
        json.decodeFromString<LatestRelease>(payload)
    }.getOrNull()

    /**
     * One blocking GET — call from a coroutine (this switches to `Dispatchers.IO`
     * itself). 10s connect/read timeouts, a `User-Agent` header (GitHub's API
     * requires one), and fail-soft to null on ANY error.
     */
    suspend fun fetchLatestRelease(): LatestRelease? = withContext(Dispatchers.IO) {
        runCatching {
            val connection = URL(RELEASES_LATEST_URL).openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = 10_000
                connection.readTimeout = 10_000
                connection.instanceFollowRedirects = true
                connection.setRequestProperty("User-Agent", "PURR-TTS-UpdateCheck")
                connection.setRequestProperty("Accept", "application/vnd.github+json")
                if (connection.responseCode !in 200..299) return@runCatching null
                val payload = connection.inputStream.bufferedReader().use { reader ->
                    reader.readText()
                }
                parseLatestRelease(payload)
            } finally {
                connection.disconnect()
            }
        }.getOrNull()
    }
}