package com.projectmika.purrtts.core.purr

/**
 * ✨ MIKA'S NATIVE RUNTIME GATES (v2.8.1) ✨
 * WHY: Zyphra's zonos1.cpp runtime is ANNOUNCED on the ZONOS1-GGUF model card (CLI/server/desktop
 * docs, benchmarks) but its GitHub repo is not published (404 as of 2026-12-01). Downloading
 * ROM-19 / SUB-19A today buys up to ~3.1GB of weights for an engine that cannot run. These specs
 * stay LISTED (honest staging, §49) but their downloads are refused fail-closed until the runtime
 * is vendored and the gate is removed.
 *
 * PURE — shared by ModelCatalogManager (refusal) and ModelCatalogTab (button state).
 * Un-gate checklist lives in docs/zonos1-bringup-playbook.md.
 */
object PurrNativeGates {

    const val RUNTIME_UNPUBLISHED_REASON =
        "Zyphra's zonos1.cpp runtime is announced on the ZONOS1-GGUF model card but not published yet — download gated until it's vendored."

    val RUNTIME_UNPUBLISHED: Set<String> = setOf(
        "rom_zonos1_studio",
        "sub_zonos1_q4_lite"
    )

    fun isDownloadGated(specId: String): Boolean = specId in RUNTIME_UNPUBLISHED
}
