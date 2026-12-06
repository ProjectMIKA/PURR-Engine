package com.projectmika.purrtts.core.purr

/**
 * ✨ MIKA'S CLONE ENGINE MAP (v2.7.2) ✨
 * Single source of truth for clone-engine-id → cartridge / backend / required-sub / label.
 * WHY: three hand-copied `when` blocks in PurrProfileRepository drifted behind new engines
 * (Chatterbox, Qwen3-Base, then ZONOS) and silently bucketed new clones under Pocket TTS —
 * the v2.7.0 Zonos clone showed up as "POCKET_TTS_CLONER". Every clone flow MUST resolve
 * through here. PURE — no Android imports — unit-tested in PurrZonosCatalogTest.
 */
object PurrCloneEngineMap {

    /** Auto-slotted parent cartridge for a clone engine (the deck the voice lives under). */
    fun targetCartridge(engineId: String): String = when (engineId) {
        "sub_qwen3_base_06b" -> "sub_qwen3_base_06b"
        "sub_qwen3_base_17b" -> "sub_qwen3_base_17b"
        // ✨ v2.11.0: MIKA // LITE rides her own module card (her own trained weights).
        "sub_mika_lite_24l" -> "rom_mika_voice"
        // ✨ v2.8.0 BUG-1: VoiceDesign-studio voices are Qwen3 family voices — they live in the
        // ROM-03 QWEN3 TTS STUDIO hub (rom_qwen3_custom_06b), NOT in Pocket's else-branch.
        "sub_qwen3_design_17b" -> "rom_qwen3_custom_06b"
        "sub_chatterbox_turbo" -> "sub_chatterbox_turbo"
        "rom_zipvoice", "sub_zipvoice_full" -> "rom_zipvoice"
        // ✨ ZONOS (v2.7.2): the clone chip lives under ROM-18; ZONOS1 IS its own deck cartridge.
        "sub_zonos3_clone" -> "rom_zonos3_mini"
        "rom_zonos1_studio" -> "rom_zonos1_studio"
        else -> "rom_pocket_tts"
    }

    /** Backend that actually synthesizes this clone engine. */
    fun targetBackend(engineId: String): BackendType = when (engineId) {
        "sub_qwen3_base_06b" -> BackendType.QWEN3_NATIVE
        "sub_qwen3_base_17b" -> BackendType.QWEN3_NATIVE
        "sub_qwen3_design_17b" -> BackendType.QWEN3_NATIVE
        "sub_chatterbox_turbo" -> BackendType.ONNX_NATIVE
        "sub_zonos3_clone" -> BackendType.ZONOS3_NATIVE
        "rom_zonos1_studio" -> BackendType.ZONOS1_NATIVE
        "sub_mika_lite_24l" -> BackendType.SHERPA_ONNX
        else -> BackendType.SHERPA_ONNX
    }

    /** Sub-chip that must be installed & enabled alongside the clone engine, if any. */
    fun requiredSubCartridge(engineId: String): String? = when (engineId) {
        "sub_pocket_fp32", "sub_zipvoice_full", "sub_zonos3_clone", "sub_qwen3_design_17b" -> engineId
        else -> null
    }

    /** Short engine label for the voice card ("Clone (X) // Name"). */
    fun engineLabel(engineId: String, family: SherpaModelFamily): String = when (engineId) {
        "sub_qwen3_base_06b" -> "Qwen3 0.6B Base"
        "sub_qwen3_base_17b" -> "Qwen3 1.7B Base"
        "sub_qwen3_design_17b" -> "Qwen3 1.7B VoiceDesign"
        "sub_chatterbox_turbo" -> "Chatterbox-Turbo"
        "sub_pocket_fp32" -> "Pocket FP32"
        "sub_zipvoice_full" -> "ZipVoice Full"
        "sub_zonos3_clone" -> "ZONOS3-Mini 60s"
        "rom_zonos1_studio" -> "ZONOS1 Studio"
        "sub_mika_lite_24l" -> "Pocket MIKA"
        else -> family.label
    }
}
