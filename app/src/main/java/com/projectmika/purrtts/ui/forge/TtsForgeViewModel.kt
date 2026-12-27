package com.projectmika.purrtts.ui.forge

import android.annotation.SuppressLint
import android.app.Application
import android.content.ContentValues
import com.projectmika.purrtts.R
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.projectmika.purrtts.BuildConfig
import com.projectmika.purrtts.PurrApplication
import com.projectmika.purrtts.core.audiobook.AudiobookChapter
import com.projectmika.purrtts.core.audiobook.AudiobookProject
import com.projectmika.purrtts.core.manga.MangaAtmospherePreset
import com.projectmika.purrtts.core.manga.MangaCharacterProfile
import com.projectmika.purrtts.core.manga.MangaCloneHandoffTarget
import com.projectmika.purrtts.core.manga.MangaJobTelemetry
import com.projectmika.purrtts.core.manga.MangaPanelCameraEffect
import com.projectmika.purrtts.core.manga.MangaReadingOrder
import com.projectmika.purrtts.core.manga.MangaSeriesProject
import com.projectmika.purrtts.core.manga.MangaTextBender
import com.projectmika.purrtts.core.manga.MangaVideoAspect
import com.projectmika.purrtts.core.manga.MangaVideoQuality
import com.projectmika.purrtts.core.manga.MangaVisionModelTier
import com.projectmika.purrtts.core.purr.BackendType
import com.projectmika.purrtts.core.purr.CartridgeCategory
import com.projectmika.purrtts.core.purr.CartridgeFilterMode
import com.projectmika.purrtts.core.purr.CartridgeSortMode
import com.projectmika.purrtts.core.purr.ClonedVoiceProfile
import com.projectmika.purrtts.core.purr.DownloadState
import com.projectmika.purrtts.core.purr.PurrDefaultPresets
import com.projectmika.purrtts.core.purr.ExportedAudioFile
import com.projectmika.purrtts.core.purr.HardwareProfile
import com.projectmika.purrtts.core.purr.HardwareStatusBadge
import com.projectmika.purrtts.core.purr.KeepWarmTimeoutPreset
import com.projectmika.purrtts.core.purr.MikaStopConfig
import com.projectmika.purrtts.core.purr.ModelBundleSpec
import com.projectmika.purrtts.core.purr.OpenAiEndpointUtils
import com.projectmika.purrtts.core.purr.OpenAiVisionProviderPreset
import com.projectmika.purrtts.core.purr.PhoneticRule
import com.projectmika.purrtts.core.purr.PurrChunk
import com.projectmika.purrtts.core.purr.PurrCloneAudioCleaner
import com.projectmika.purrtts.core.purr.PurrDspProcessor
import com.projectmika.purrtts.core.purr.PurrForgeState
import com.projectmika.purrtts.core.purr.PurrKokoroRouting
import com.projectmika.purrtts.core.purr.PurrProfile
import com.projectmika.purrtts.core.purr.PurrScriptCastSlot
import com.projectmika.purrtts.core.purr.PurrScriptLine
import com.projectmika.purrtts.core.purr.PurrSrtFormatter
import com.projectmika.purrtts.core.purr.PurrSubtitleCue
import com.projectmika.purrtts.core.purr.PurrTextProcessor
import com.projectmika.purrtts.core.purr.PurrThemeConfig
import com.projectmika.purrtts.core.purr.PurrUpdateChecker
import com.projectmika.purrtts.core.purr.RuleCategory
import com.projectmika.purrtts.core.purr.SavedOpenAiVisionEngine
import com.projectmika.purrtts.core.purr.SavedVoiceDesign
import com.projectmika.purrtts.core.purr.SegmentRole
import com.projectmika.purrtts.core.purr.SentimentResult
import com.projectmika.purrtts.core.purr.SherpaModelFamily
import com.projectmika.purrtts.core.purr.TUTORIAL_VERSION
import com.projectmika.purrtts.core.purr.VoiceDescriptor
import com.projectmika.purrtts.core.purr.VoiceDesignSpec
import com.projectmika.purrtts.core.purr.VoiceGender
import com.projectmika.purrtts.core.purr.VramResidencyPolicy
import android.os.SystemClock
import com.projectmika.purrtts.engine.CloneClipImporter
import com.projectmika.purrtts.engine.TtsBackendRouter
import com.projectmika.purrtts.engine.audiobook.AudiobookConstructorManager
import com.projectmika.purrtts.engine.manga.MangaDubStudioManager
import com.projectmika.purrtts.engine.qwen3.Qwen3TtsEngine
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * ✨ MIKA'S PURR-TTS VIEWMODEL ✨
 * Connects the streamlined 3-tab UI (`> VOICE & ENGINE`, `> PURR ENGINE`, `> CARTRIDGE BAY`),
 * real-time 24kHz coherent speech auditioning (with direct device TTS fallback when no offline
 * cartridge is slotted), ROM cartridge insert/eject animations, and 5-second WAV cloning.
 */
class TtsForgeViewModel(application: Application) : AndroidViewModel(application) {

    data class CartridgeAnimEvent(
        val spec: ModelBundleSpec,
        val isInsert: Boolean
    )

    private val app = application as PurrApplication
    val repository = app.repository
    val backendRouter = app.backendRouter
    val catalogManager = app.modelCatalogManager
    val audiobookManager = app.audiobookManager
    val mangaDubManager = MangaDubStudioManager(app, repository, backendRouter)

    val mangaProjects: StateFlow<List<MangaSeriesProject>> = mangaDubManager.projects
    val activeMangaProjectId: StateFlow<String?> = mangaDubManager.activeProjectId
    val isMangaBusy: StateFlow<Boolean> = mangaDubManager.isBusy
    val mangaStatusLabel: StateFlow<String> = mangaDubManager.statusLabel
    val mangaProgress: StateFlow<Float> = mangaDubManager.overallProgress
    val mangaTelemetry: StateFlow<MangaJobTelemetry> = mangaDubManager.telemetry

    private val _pendingMangaCloneTarget = MutableStateFlow<MangaCloneHandoffTarget?>(null)
    val pendingMangaCloneTarget: StateFlow<MangaCloneHandoffTarget?> = _pendingMangaCloneTarget.asStateFlow()

    val audiobookProjects: StateFlow<List<AudiobookProject>> = audiobookManager.projects
    val activeAudiobookId: StateFlow<String?> = audiobookManager.activeProjectId
    val isBuildingAudiobook: StateFlow<Boolean> = audiobookManager.isBuilding
    val isCombiningAudiobook: StateFlow<Boolean> = audiobookManager.isCombining
    val audiobookStatusLabel: StateFlow<String> = audiobookManager.statusLabel
    val audiobookProgress: StateFlow<Float> = audiobookManager.overallProgress

    val forgeState: StateFlow<PurrForgeState> = repository.state
    val discoveredSystemVoices: StateFlow<List<VoiceDescriptor>> = repository.discoveredSystemVoices
    val telemetry: StateFlow<TtsBackendRouter.LiveTelemetry> = backendRouter.telemetry
    val residencyState: StateFlow<TtsBackendRouter.ResidencySnapshot> = backendRouter.residencyFlow
    val vramRemainingSeconds: StateFlow<Int> = backendRouter.residencyFlow
        .map { it.remainingSeconds }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)
    val hardwareProfile: HardwareProfile = backendRouter.hardwareProfile
    val modelCatalog: List<ModelBundleSpec> = catalogManager.catalog
    val mainCartridgeCatalog: List<ModelBundleSpec> = modelCatalog.filter {
        !it.isSubCartridge && (it.category == CartridgeCategory.TTS || (it.category == CartridgeCategory.CLONING && !it.isBuiltInOsCartridge))
    }
    val cloningCartridgeCatalog: List<ModelBundleSpec> = modelCatalog.filter {
        !it.isSubCartridge && (it.category == CartridgeCategory.CLONING ||
            CartridgeCategory.CLONING in it.additionalCategories)
    }
    // ✨ TAXONOMY LAW (v2.7.1): Clone Studio now lives in APPS categorically — the old
    // hardcoded `tool_clone_studio` id smuggle is retired.
    val toolCartridgeCatalog: List<ModelBundleSpec> = modelCatalog.filter {
        !it.isSubCartridge && (it.category == CartridgeCategory.APPS || it.category == CartridgeCategory.TOOLS)
    }

    fun subCartridgesFor(parentId: String): List<ModelBundleSpec> =
        modelCatalog.filter { it.isSubCartridge && it.parentCartridgeId == parentId }

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _cartridgeAnim = MutableStateFlow<CartridgeAnimEvent?>(null)
    val cartridgeAnim: StateFlow<CartridgeAnimEvent?> = _cartridgeAnim.asStateFlow()

    // ✨ TRUST RENEWAL UX (v1.8.1): a calm audition line — the old default packed ellipses,
    // a phonetic stutter, and an action block, which MIKASTOP + chunking turned into a
    // minutes-long gauntlet on slow neural engines (Qwen3) that looked "stuck processing".
    private val _testInputText = MutableStateFlow(
        "Hey Master! It is really me, your PURR Engine, speaking in every app on this phone now. Nyaa!"
    )
    val testInputText: StateFlow<String> = _testInputText.asStateFlow()

    private val _isPlayingPreview = MutableStateFlow(false)
    val isPlayingPreview: StateFlow<Boolean> = _isPlayingPreview.asStateFlow()

    // ✨ TRUST RENEWAL UX (v1.8.1): per-chunk audition progress so slow neural engines
    // (Qwen3 ≈ 30s per 5-8s clip) never look frozen mid-audition.
    private val _auditionProgress = MutableStateFlow<String?>(null)
    val auditionProgress: StateFlow<String?> = _auditionProgress.asStateFlow()

    private val _isRecordingClone = MutableStateFlow(false)
    val isRecordingClone: StateFlow<Boolean> = _isRecordingClone.asStateFlow()

    private val _recordingProgress = MutableStateFlow(0f)
    val recordingProgress: StateFlow<Float> = _recordingProgress.asStateFlow()

    private val _lastRecordedWavPath = MutableStateFlow<String?>(null)
    val lastRecordedWavPath: StateFlow<String?> = _lastRecordedWavPath.asStateFlow()

    // ✨ CLONE CLIP IMPORT (v1.4.0): user-imported audio → cleaned 24kHz reference
    private val _cleanImportedAudio = MutableStateFlow(true)
    val cleanImportedAudio: StateFlow<Boolean> = _cleanImportedAudio.asStateFlow()

    private val _isImportingClone = MutableStateFlow(false)
    val isImportingClone: StateFlow<Boolean> = _isImportingClone.asStateFlow()

    private val _cloneImportStatus = MutableStateFlow<String?>(null)
    val cloneImportStatus: StateFlow<String?> = _cloneImportStatus.asStateFlow()

    private val _importedCloneWavPath = MutableStateFlow<String?>(null)
    val importedCloneWavPath: StateFlow<String?> = _importedCloneWavPath.asStateFlow()

    /** Cleaned full-length import held in memory (24kHz mono); trimmed per-family at registration. */
    private var importedCloneSamples: FloatArray? = null

    private val _isExportingAudio = MutableStateFlow(false)
    val isExportingAudio: StateFlow<Boolean> = _isExportingAudio.asStateFlow()

    private val _exportProgressFraction = MutableStateFlow(0f)
    val exportProgressFraction: StateFlow<Float> = _exportProgressFraction.asStateFlow()

    private val _exportStatusLabel = MutableStateFlow("IDLE // READY TO RENDER")
    val exportStatusLabel: StateFlow<String> = _exportStatusLabel.asStateFlow()

    data class BenchmarkResult(
        val slotLabel: String,
        val voiceName: String,
        val backendBadge: String,
        val synthTimeMs: Long,
        val audioDurationMs: Long,
        val rtf: Float,
        val summary: String,
        val wavPath: String = ""
    )

    data class SrtBatchOutput(
        val wavFile: ExportedAudioFile?,
        val srtText: String,
        val vttText: String,
        val srtDownloadPath: String,
        val vttDownloadPath: String,
        val cueCount: Int,
        val totalDurationMs: Long
    )

    private val _isRunningScriptStudio = MutableStateFlow(false)
    val isRunningScriptStudio: StateFlow<Boolean> = _isRunningScriptStudio.asStateFlow()

    private val _scriptStudioStatus = MutableStateFlow<String?>(null)
    val scriptStudioStatus: StateFlow<String?> = _scriptStudioStatus.asStateFlow()

    private val _scriptStudioActiveLineIndex = MutableStateFlow(-1)
    val scriptStudioActiveLineIndex: StateFlow<Int> = _scriptStudioActiveLineIndex.asStateFlow()

    private val _isRunningBenchmark = MutableStateFlow(false)
    val isRunningBenchmark: StateFlow<Boolean> = _isRunningBenchmark.asStateFlow()

    private val _benchmarkResultA = MutableStateFlow<BenchmarkResult?>(null)
    val benchmarkResultA: StateFlow<BenchmarkResult?> = _benchmarkResultA.asStateFlow()

    private val _benchmarkResultB = MutableStateFlow<BenchmarkResult?>(null)
    val benchmarkResultB: StateFlow<BenchmarkResult?> = _benchmarkResultB.asStateFlow()

    private val _isRunningSrtBatch = MutableStateFlow(false)
    val isRunningSrtBatch: StateFlow<Boolean> = _isRunningSrtBatch.asStateFlow()

    private val _srtBatchProgress = MutableStateFlow(0f)
    val srtBatchProgress: StateFlow<Float> = _srtBatchProgress.asStateFlow()

    private val _srtBatchStatus = MutableStateFlow("IDLE // READY")
    val srtBatchStatus: StateFlow<String> = _srtBatchStatus.asStateFlow()

    private val _srtBatchOutput = MutableStateFlow<SrtBatchOutput?>(null)
    val srtBatchOutput: StateFlow<SrtBatchOutput?> = _srtBatchOutput.asStateFlow()

    private var activePlaybackJob: Job? = null
    private var activeExportJob: Job? = null
    private var activeScriptJob: Job? = null
    private var activeBenchmarkJob: Job? = null
    private var activeSrtBatchJob: Job? = null
    private var activeToastJob: Job? = null
    private var activeAnimJob: Job? = null

    init {
        refreshSystemVoices()
    }

    fun refreshSystemVoices() {
        viewModelScope.launch(Dispatchers.IO) {
            val sysVoices = backendRouter.proxyEngine.discoverSystemVoices(
                repository.currentProfile.proxyConfig.fallbackSystemEnginePackage
            )
            repository.updateDiscoveredSystemVoices(sysVoices)
        }
    }

    fun showToast(msg: String) {
        activeToastJob?.cancel()
        _toastMessage.value = msg
        activeToastJob = viewModelScope.launch {
            delay(3000L)
            _toastMessage.value = null
        }
    }

    // ✨ LOCALIZATION (v2.14 // issue #3): resource-backed toast overload — call sites
    // migrate to `showToast(R.string.…)` incrementally; string toasts stay valid forever.
    // Any? (not Any): err.message-style nullable args are common (CI scar #4).
    fun showToast(msgRes: Int, vararg args: Any?) {
        showToast(app.getString(msgRes, *args))
    }

    // ✨ MIKA'S APP UPDATE CHECK (v1.8.4): MANUAL ONLY — one tap in Settings ▸
    // CHECK_FOR_UPDATES, zero background polling (no WorkManager, no alarms, no
    // silent traffic — Master's standing law). One GET to GitHub's releases/latest,
    // strict numeric compare against the running versionName, and (newer?) the
    // release page opens in the user's browser for downloading. Fail-soft: any
    // error toasts instead of throwing; the in-flight guard stops double taps.
    private val _updateCheckInFlight = MutableStateFlow(false)
    val updateCheckInFlight: StateFlow<Boolean> = _updateCheckInFlight.asStateFlow()

    fun checkForAppUpdates() {
        if (_updateCheckInFlight.value) return
        viewModelScope.launch {
            _updateCheckInFlight.value = true
            try {
                val latest = PurrUpdateChecker.fetchLatestRelease()
                val running = BuildConfig.VERSION_NAME
                // ✨ BETA CHANNEL (v2.11.01): beta builds say so and always point at
                // STABLE — `releases/latest` can only ever return a stable release, and
                // betas are manual-swap by design (never nudge one beta toward another).
                val runningIsBeta = PurrUpdateChecker.isBetaVersion(running)
                when {
                    latest == null ->
                        showToast(R.string.toast_update_check_failed_is_the)
                    !PurrUpdateChecker.isNewerVersion(latest.tagName, running) ->
                        showToast(
                            if (runningIsBeta) {
                                "PURR-TTS v$running (beta) — no newer stable yet. Betas update manually."
                            } else {
                                "PURR-TTS v$running — you're current."
                            }
                        )
                    else -> {
                        showToast(
                            if (runningIsBeta) {
                                "Stable ${latest.tagName} is out — betas update manually. Opening the release page…"
                            } else {
                                "Update available: ${latest.tagName} — opening the release page…"
                            }
                        )
                        val url = latest.htmlUrl.ifBlank {
                            "https://github.com/ProjectMIKA/PURR-Engine/releases/latest"
                        }
                        runCatching {
                            getApplication<Application>().startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        }.onFailure {
                            showToast(R.string.toast_couldn_t_open_a_browser, url)
                        }
                    }
                }
            } finally {
                _updateCheckInFlight.value = false
            }
        }
    }

    fun dismissCartridgeAnim() {
        activeAnimJob?.cancel()
        _cartridgeAnim.value = null
    }

    fun updateTestInputText(text: String) {
        _testInputText.value = text
    }

    fun allAvailableVoices(includeMangaClones: Boolean = false): List<VoiceDescriptor> =
        repository.allAvailableVoices(includeMangaClones)

    /**
     * PROFILE ENGINE SNAPSHOT (v2.9.3): the EFFECTIVE LiteRT lane for the ACTIVE profile -
     * a saved pin wins over the bay; null = AUTO = legacy chip/smart-offload behavior.
     * Shared by the voice badges and the engine-tray suffix, so no UI surface can claim
     * acceleration the router will not deliver (v2.9.2 badge-truth law).
     */
    fun effectiveKokoroLane(): Pair<Boolean, Boolean> {
        val state = repository.state.value
        val profile = repository.currentProfile
        val smart = state.smartHardwareOffload
        val litertChipOn = "rom_kokoro_litert" in state.enabledSubCartridges &&
            state.modelStates["rom_kokoro_litert"]?.state == DownloadState.INSTALLED
        val npuChipOn = "rom_kokoro_npu_g2p" in state.enabledSubCartridges &&
            state.modelStates["rom_kokoro_npu_g2p"]?.state == DownloadState.INSTALLED
        val npuEffective = PurrKokoroRouting.effectiveNpuLane(profile.prefersNpuG2p, npuChipOn, smart) &&
            backendRouter.liteRtEngine.isNpuG2pReady
        val gpuEffective = PurrKokoroRouting.effectiveGpuLane(
            profilePin = profile.prefersLitertGpu,
            chipEnabled = litertChipOn,
            smartOffload = smart,
            hasAdrenoOpenCl = hardwareProfile.hasAdrenoOpenCl,
            weightsPresent = backendRouter.liteRtEngine.kokoroModelFile.exists()
        )
        return npuEffective to gpuEffective
    }

    /**
     * ✨ v2.9.2 HARDWARE VOICE BADGES (issue #2) ✨
     * Maps voiceId -> "GPU" | "NPU" for every voice the router will ACTUALLY hand to the
     * LiteRT fast lane. Inputs come from effectiveKokoroLane() (profile pins folded in), so
     * the badge can never claim acceleration the voice won't get. Non-English Kokoro voices
     * ride sherpa/eSpeak and correctly show no badge.
     */
    fun hardwareVoiceBadges(): Map<String, String> {
        val (npuEffective, gpuEffective) = effectiveKokoroLane()
        if (!gpuEffective && !npuEffective) return emptyMap()
        return allAvailableVoices().mapNotNull { voice ->
            PurrKokoroRouting.resolveHardwareBadge(
                cleanVoiceId = voice.id.substringAfter(':'),
                npuChipOn = npuEffective,
                gpuChipOn = gpuEffective
            )?.let { kind -> voice.id to kind }
        }.toMap()
    }

    private fun isChatterboxVoiceActive(profile: PurrProfile): Boolean {
        if (profile.primaryVoiceId.startsWith("chatterbox_") ||
            (profile.enableDualVoiceSplit && profile.dialogueVoiceId.startsWith("chatterbox_"))
        ) {
            return true
        }
        return repository.state.value.clonedVoices.any { c ->
            (c.id == profile.primaryVoiceId || (profile.enableDualVoiceSplit && c.id == profile.dialogueVoiceId)) &&
                c.resolvedCloneEngineId == "sub_chatterbox_turbo"
        }
    }

    fun previewChunks(text: String, profile: PurrProfile, rules: List<PhoneticRule>): List<PurrChunk> {
        return PurrTextProcessor.process(
            rawText = text,
            profile = profile,
            customRules = rules,
            purrModuleActive = repository.isPurrEngineModuleActive(),
            symbolShieldModuleActive = repository.isSymbolShieldModuleActive(),
            isChatterboxVoice = isChatterboxVoiceActive(profile),
            clonedVoices = repository.state.value.clonedVoices
        )
    }

    fun updateVoiceDesignPrompt(prompt: String) {
        repository.updateActiveProfile { p -> p.copy(voiceDesignPrompt = prompt) }
    }

    fun activateVoiceDesignAndAudition(prompt: String, sampleLine: String) {
        val cleanPrompt = prompt.trim()
        if (cleanPrompt.isEmpty()) {
            showToast(R.string.toast_enter_or_build_a_voicedesign)
            return
        }
        val designReady = repository.state.value.modelStates[Qwen3TtsEngine.SPEC_DESIGN_17B]?.state == DownloadState.INSTALLED
        if (!designReady) {
            showToast(R.string.toast_download_sub_03a_qwen3_1)
            return
        }
        repository.setCartridgeSlotted("rom_qwen3_custom_06b", true)
        repository.setSubCartridgeEnabled(Qwen3TtsEngine.SPEC_DESIGN_17B, true)
        repository.updateActiveProfile { p ->
            p.copy(
                selectedCartridgeId = "rom_qwen3_custom_06b",
                preferredBackend = BackendType.QWEN3_NATIVE,
                primaryVoiceId = "qwen3_design_custom",
                voiceDesignPrompt = cleanPrompt
            )
        }
        val textToSpeak = sampleLine.trim().ifBlank { _testInputText.value }
        auditionText(text = textToSpeak)
    }

    fun saveVoiceDesignPreset(name: String, prompt: String, spec: VoiceDesignSpec) {
        val cleanName = name.trim().ifEmpty { "Designed Voice" }
        val cleanPrompt = prompt.trim()
        if (cleanPrompt.isEmpty()) return
        val entry = SavedVoiceDesign(
            id = "vd_${cleanName.lowercase().replace(Regex("[^a-z0-9]+"), "_")}_${System.currentTimeMillis() % 10000}",
            name = cleanName,
            prompt = cleanPrompt,
            spec = spec,
            createdAtEpochMs = System.currentTimeMillis()
        )
        repository.saveVoiceDesign(entry)
        repository.updateActiveProfile { p -> p.copy(voiceDesignPrompt = cleanPrompt) }
        showToast(R.string.toast_saved_voicedesign_cleanname, cleanName)
    }

    fun deleteVoiceDesignPreset(designId: String) {
        repository.deleteVoiceDesign(designId)
        showToast(R.string.toast_deleted_voicedesign_preset)
    }

    fun freezeVoiceDesignAsClone(
        name: String,
        prompt: String,
        gender: VoiceGender,
        sampleLine: String
    ) {
        val cleanPrompt = prompt.trim()
        val designReady = repository.state.value.modelStates[Qwen3TtsEngine.SPEC_DESIGN_17B]?.state == DownloadState.INSTALLED
        if (!designReady) {
            showToast(R.string.toast_download_sub_03a_qwen3_1_2)
            return
        }
        val cleanSample = sampleLine.trim().ifBlank {
            "Hello Master, this reference sample locks my custom voice identity cleanly."
        }
        viewModelScope.launch(Dispatchers.IO) {
            showToast(R.string.toast_synthesizing_1_7b_voicedesign_clone)
            val designProfile = repository.currentProfile.copy(
                selectedCartridgeId = "rom_qwen3_custom_06b",
                preferredBackend = BackendType.QWEN3_NATIVE,
                primaryVoiceId = "qwen3_design_custom",
                voiceDesignPrompt = cleanPrompt,
                baseSpeed = 1.0f,
                basePitch = 1.0f
            )
            val outcome = backendRouter.synthesizeSpeechChunk(
                chunk = PurrChunk.Speech(
                    text = cleanSample,
                    role = com.projectmika.purrtts.core.purr.SegmentRole.DIALOGUE,
                    targetVoiceId = "qwen3_design_custom",
                    speakingRate = 1.0f,
                    pitch = 1.0f,
                    volumeGain = 1.0f,
                    sentiment = com.projectmika.purrtts.core.purr.SentimentResult()
                ),
                profile = designProfile
            )
            if (outcome.pcmFloat24k.isEmpty()) {
                showToast(outcome.engineSummary.ifBlank { "VoiceDesign render failed" })
                return@launch
            }
            val outDir = File(app.filesDir, "cloned_refs").apply { mkdirs() }
            val seedFile = File(outDir, "vd_seed_${System.currentTimeMillis()}.wav")
            val pcm16 = PurrDspProcessor.float32ToPcm16Le(outcome.pcmFloat24k)
            writePcm16MonoWav(seedFile, pcm16, pcm16.size, PurrDspProcessor.SAMPLE_RATE_HZ)

            registerClonedVoice(
                displayName = name.trim().ifEmpty { "Designed_Clone" },
                family = SherpaModelFamily.ZIPVOICE,
                gender = gender,
                transcript = cleanSample,
                tagsRaw = "voicedesign, qwen3, locked",
                wavPathOverride = seedFile.absolutePath,
                // ✨ v2.8.0 BUG-1: a designed voice IS a Qwen3 1.7B VoiceDesign voice — register it
                // under SUB-03A so PurrCloneEngineMap files it in ROM-03 QWEN3 TTS STUDIO with the
                // QWEN3_NATIVE backend. (Previously it fell into base-06B/Pocket and vanished from
                // the TTS list.) The design prompt rides the clone so synthesis reproduces THIS voice.
                cloneEngineId = Qwen3TtsEngine.SPEC_DESIGN_17B,
                voiceDesignPrompt = cleanPrompt
            )
        }
    }

    fun selectProfile(profileId: String) {
        val reSlotted = repository.selectProfile(profileId)
        val profile = repository.currentProfile
        // ✨ v2.9.1: fail LOUD when a saved setup references voices that are not
        // installed right now — the snapshot stays untouched, but the user must know why it
        // sounds different.
        val missing = if (profile.carriesVoiceSetup) repository.unavailableVoiceIds(profile) else emptyList()
        // PROFILE ENGINE SNAPSHOT (v2.9.3): a pinned LiteRT lane whose pack is gone must say so.
        val laneState = repository.state.value
        val laneNote = if (profile.carriesVoiceSetup) {
            when {
                profile.prefersLitertGpu == true &&
                    laneState.modelStates["rom_kokoro_litert"]?.state != DownloadState.INSTALLED ->
                    " // GPU lane pack missing - CPU fallback"
                profile.prefersNpuG2p == true &&
                    laneState.modelStates["rom_kokoro_npu_g2p"]?.state != DownloadState.INSTALLED ->
                    " // NPU G2P pack missing - CPU fallback"
                else -> ""
            }
        } else {
            ""
        }
        showToast(
            when {
                missing.isNotEmpty() -> "Profile [${profile.name}] applied — voice ${missing.first()} is not installed right now"
                profile.carriesVoiceSetup && reSlotted ->
                    "Voice profile [${profile.name}] active // locked setup restored + engine re-slotted$laneNote"
                profile.carriesVoiceSetup ->
                    "Voice profile [${profile.name}] active // locked setup restored$laneNote"
                else -> "Preset [${profile.name}] active!"
            }
        )
    }

    fun saveAsNewProfile(name: String, includeVoiceSetup: Boolean = true) {
        val created = repository.saveAsNewProfile(name, includeVoiceSetup)
        showToast(
            when {
                !created -> "Profile [${name.trim()}] updated in place // current setup locked in"
                includeVoiceSetup -> "Saved voice profile [$name] // engine + voices + split setup locked in"
                else -> "Saved preset [$name]"
            }
        )
    }

    // ✨ v2.9.1 LOCK-IN LAW: push the CURRENT active setup into an existing custom
    // profile — configure anywhere, tap UPDATE on your profile, it is locked.
    fun updateProfileSnapshot(profileId: String) {
        val updated = repository.updateProfileSnapshot(profileId)
        val name = repository.state.value.profiles.firstOrNull { it.id == profileId }?.name ?: "Profile"
        showToast(
            if (updated) "Profile [$name] updated with the current setup"
            else "Profile [$name] is already active and live-tracks your edits"
        )
    }

    // ✨ v2.9.0: user-saved voice profiles are deletable from the quick-switch bar; built-in
    // vibe presets are refused by the repository (fail-closed) and reported honestly.
    fun deleteProfile(profileId: String) {
        val removed = repository.deleteProfile(profileId)
        showToast(if (removed) R.string.toast_profile_deleted else R.string.toast_built_in_vibe_presets_cannot)
    }

    // ✨ v2.9.0 FAVORITE VOICES: global heart set — pinned at the top of every
    // voice dropdown tray; favorites are a UI taste signal and never touch voice matching.
    fun toggleFavoriteVoice(voiceId: String) {
        repository.toggleFavoriteVoice(voiceId)
    }

    // ✨ v2.9.0 ENHANCEMENTS MASTER BYPASS: one flag, two gates (text bender + DSP rack).
    // The next utterance after the flip is already raw — no restart, no queue flush needed.
    fun setEnhancementsMasterBypass(enabled: Boolean) {
        repository.setEnhancementsMasterBypass(enabled)
        showToast(
            if (enabled) "All enhancements BYPASSED // raw voice mode ON" else "Enhancements restored // full P.U.R.R. experience"
        )
    }

    fun updateActiveProfile(transform: (PurrProfile) -> PurrProfile) {
        repository.updateActiveProfile(transform)
    }

    fun updateMikaStopConfig(transform: (MikaStopConfig) -> MikaStopConfig) {
        repository.updateActiveProfile { p -> p.copy(mikaStopConfig = transform(p.mikaStopConfig)) }
    }

    fun setCatalogSortMode(mode: CartridgeSortMode) {
        repository.setCatalogSortMode(mode)
    }

    fun setCatalogFilterMode(mode: CartridgeFilterMode) {
        repository.setCatalogFilterMode(mode)
    }

    // ✨ LANG FILTER (v2.13.02): bay language filter passthrough.
    fun setCatalogLanguageFilter(tag: String) {
        repository.setCatalogLanguageFilter(tag)
    }

    fun updateThemeConfig(transform: (PurrThemeConfig) -> PurrThemeConfig) {
        repository.updateThemeConfig(transform)
    }

    // ✨ SMART HARDWARE OFFLOAD (v1.8.5): experimental auto-offload across supported accelerators.
    fun setSmartHardwareOffload(enabled: Boolean) {
        repository.setSmartHardwareOffload(enabled)
        viewModelScope.launch { backendRouter.evictAllVram() }
        showToast(
            if (enabled) "Smart Hardware Offload ON (${hardwareProfile.recommendedStrategyLabel})"
            else "Smart Hardware Offload OFF — reverted to manual/CPU settings"
        )
    }

    // ✨ HARDWARE OFFLOAD (v1.8.3): global device-level toggle — Settings ▸ HARDWARE_OFFLOAD.
    fun setQwen3GpuOffload(enabled: Boolean) {
        repository.setQwen3GpuOffload(enabled)
    }

    fun warmSelectedEngine() {
        viewModelScope.launch {
            val outcome = backendRouter.warmSelectedProfile(repository.currentProfile)
            showToast(outcome.message)
        }
    }

    fun setBasicKeepWarmEnabled(enabled: Boolean) {
        repository.updateVramResidency { cur ->
            cur.copy(
                basicKeepWarmEnabled = enabled,
                moduleTimeoutPreset = if (enabled && cur.moduleTimeoutPreset == KeepWarmTimeoutPreset.IMMEDIATE_EVICT) {
                    KeepWarmTimeoutPreset.FIVE_MIN
                } else {
                    cur.moduleTimeoutPreset
                }
            )
        }
        showToast(
            if (enabled) "Keep-Warm enabled (5m idle default)"
            else "Keep-Warm OFF — models evict right after speech"
        )
    }

    fun setKeepWarmTimeoutPreset(preset: KeepWarmTimeoutPreset) {
        repository.updateVramResidency { cur ->
            cur.copy(
                basicKeepWarmEnabled = preset != KeepWarmTimeoutPreset.IMMEDIATE_EVICT,
                moduleTimeoutPreset = preset
            )
        }
        showToast(R.string.toast_keep_warm_preset_displaylabel, preset.displayLabel)
    }

    fun setForegroundKeepWarmService(enabled: Boolean) {
        repository.updateVramResidency { cur ->
            val nextPreset = if (enabled && cur.moduleTimeoutPreset == KeepWarmTimeoutPreset.IMMEDIATE_EVICT) {
                KeepWarmTimeoutPreset.ALWAYS_HOT
            } else {
                cur.moduleTimeoutPreset
            }
            cur.copy(
                basicKeepWarmEnabled = if (enabled) true else cur.basicKeepWarmEnabled,
                moduleTimeoutPreset = nextPreset,
                foregroundKeepWarmService = enabled
            )
        }
        showToast(
            if (enabled) "Always-Hot Foreground Notification ON"
            else "Always-Hot Foreground Notification OFF"
        )
    }

    fun setAutoWarmOnVoiceSelect(enabled: Boolean) {
        repository.updateVramResidency { it.copy(autoWarmOnVoiceSelect = enabled) }
        showToast(if (enabled) R.string.toast_auto_warm_on_voice_switch else R.string.toast_auto_warm_on_voice_switch_2)
    }

    fun selectEngineCartridge(cartridgeId: String) {
        repository.selectEngineCartridge(cartridgeId)
        showToast(R.string.toast_engine_cartridgeid_uppercase, cartridgeId.uppercase())
        maybeAutoWarmSelectedProfile()
    }

    fun selectPrimaryVoice(voice: VoiceDescriptor) {
        repository.updateActiveProfile { p ->
            p.copy(
                primaryVoiceId = voice.id,
                preferredBackend = voice.engine,
                selectedCartridgeId = voice.cartridgeId,
                sherpaFamily = voice.sherpaFamily ?: p.sherpaFamily
            )
        }
        showToast(R.string.toast_voice_voice_displayname, voice.displayName)
        maybeAutoWarmSelectedProfile()
    }

    private fun maybeAutoWarmSelectedProfile() {
        val state = repository.state.value
        if (VramResidencyPolicy.shouldAutoWarmOnSelect(state.vramResidency, repository.isVramResidencyModuleActive())) {
            val profile = repository.currentProfile
            val (_, canWarm) = backendRouter.selectedEngineTargetLabel(profile, state)
            if (canWarm) {
                viewModelScope.launch {
                    backendRouter.warmSelectedProfile(profile)
                }
            }
        }
    }

    fun selectDialogueVoice(voice: VoiceDescriptor) {
        repository.updateActiveProfile { p ->
            p.copy(
                dialogueVoiceId = voice.id,
                enableDualVoiceSplit = true
            )
        }
        showToast(R.string.toast_dialogue_voice_voice_displayname, voice.displayName)
    }

    fun toggleCartridgeSlotted(spec: ModelBundleSpec, slotIn: Boolean) {
        val modelState = repository.state.value.modelStates[spec.id]
        val hasStandaloneSubReady = subCartridgesFor(spec.id).any {
            it.id !in setOf("rom_kokoro_npu_g2p", "rom_kokoro_litert") &&
                repository.state.value.modelStates[it.id]?.state == DownloadState.INSTALLED
        }
        val isReady = spec.isBuiltInOsCartridge || modelState?.state == DownloadState.INSTALLED || hasStandaloneSubReady
        if (slotIn && !isReady) {
            showToast(R.string.toast_download_spec_romcode_first_before, spec.romCode)
            return
        }
        repository.setCartridgeSlotted(spec.id, slotIn)
        val isSpeechEngine = spec.category == CartridgeCategory.TTS ||
            (spec.category == CartridgeCategory.CLONING && !spec.isBuiltInOsCartridge)
        if (!slotIn && isSpeechEngine) {
            viewModelScope.launch { backendRouter.evictAllVram() }
        } else if (slotIn && isSpeechEngine) {
            repository.selectEngineCartridge(spec.id)
        }

        activeAnimJob?.cancel()
        _cartridgeAnim.value = CartridgeAnimEvent(spec, slotIn)
        activeAnimJob = viewModelScope.launch {
            delay(1750L)
            _cartridgeAnim.value = null
        }
        showToast(if (slotIn) R.string.toast_slotted_spec_romcode_spec_name else R.string.toast_ejected_spec_romcode_spec_name, spec.romCode, spec.name)
    }

    fun toggleSubCartridgeEnabled(spec: ModelBundleSpec, enabled: Boolean) {
        val modelState = repository.state.value.modelStates[spec.id]
        if (enabled && modelState?.state != DownloadState.INSTALLED) {
            showToast(R.string.toast_download_spec_romcode_first_before_2, spec.romCode)
            return
        }
        repository.setSubCartridgeEnabled(spec.id, enabled)
        if (!enabled) {
            viewModelScope.launch { backendRouter.evictAllVram() }
        }
        showToast(if (enabled) R.string.toast_active_spec_romcode_spec_name else R.string.toast_bypassed_spec_romcode_spec_name, spec.romCode, spec.name)
    }

    fun addPhoneticRule(pattern: String, replacement: String, isRegex: Boolean, category: RuleCategory) {
        if (pattern.isBlank()) return
        val rule = PhoneticRule(
            id = "rule_${System.currentTimeMillis()}",
            pattern = pattern.trim(),
            replacement = replacement.trim(),
            isRegex = isRegex,
            enabled = true,
            category = category
        )
        repository.addOrUpdatePhoneticRule(rule)
        showToast(R.string.toast_added_rule_pattern_replacement, pattern, replacement)
    }

    fun togglePhoneticRule(ruleId: String) {
        repository.togglePhoneticRule(ruleId)
    }

    fun deletePhoneticRule(ruleId: String) {
        repository.deletePhoneticRule(ruleId)
        showToast(R.string.toast_deleted_rule)
    }

    /**
     * Auditions text using PURR middleware + active slotted engine (or real Android device
     * speech fallback so voices NEVER emit musical sine-wave tones).
     */
    fun auditionText(text: String = _testInputText.value, overrideVoice: VoiceDescriptor? = null) {
        activePlaybackJob?.cancel()
        backendRouter.proxyEngine.stopDirectAudition()
        activePlaybackJob = viewModelScope.launch(Dispatchers.IO) {
            _isPlayingPreview.value = true
            var audioTrack: AudioTrack? = null
            try {
                val baseProfile = repository.currentProfile
                val effectiveProfile = if (overrideVoice != null) {
                    baseProfile.copy(
                        primaryVoiceId = overrideVoice.id,
                        preferredBackend = overrideVoice.engine,
                        selectedCartridgeId = overrideVoice.cartridgeId,
                        sherpaFamily = overrideVoice.sherpaFamily ?: baseProfile.sherpaFamily
                    )
                } else {
                    baseProfile
                }

                val chunks = PurrTextProcessor.process(
                    rawText = text,
                    profile = effectiveProfile,
                    customRules = repository.state.value.customPhoneticRules,
                    purrModuleActive = repository.isPurrEngineModuleActive(),
                    symbolShieldModuleActive = repository.isSymbolShieldModuleActive(),
                    isChatterboxVoice = isChatterboxVoiceActive(effectiveProfile),
                    clonedVoices = repository.state.value.clonedVoices
                )
                if (chunks.isEmpty()) {
                    showToast(R.string.toast_nothing_speakable_after_purr_filter)
                    return@launch
                }

                val sampleRate = PurrDspProcessor.SAMPLE_RATE_HZ
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(4096)

                audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                audioTrack.play()

                var playedAnyAudio = false
                var showedFallbackToast = false
                var lastEmptySummary: String? = null
                // ✨ TRUST RENEWAL UX (v1.8.1): per-chunk progress for the audition HUD.
                val speechTotal = chunks.count { it is PurrChunk.Speech }
                var speechIndex = 0

                for ((chunkIndex, chunk) in chunks.withIndex()) {
                    if (!isActive) break
                    when (chunk) {
                        is PurrChunk.Silence -> {
                            _auditionProgress.value = "[MIKASTOP] +${chunk.durationMs}ms pause • chunk ${chunkIndex + 1}/${chunks.size}"
                            backendRouter.emitSilenceTelemetry(chunk.durationMs, chunk.reason)
                            val silenceBytes = PurrDspProcessor.createSilencePcm16Le(sampleRate, chunk.durationMs)
                            var offset = 0
                            while (offset < silenceBytes.size && isActive) {
                                val step = minOf(4096, silenceBytes.size - offset)
                                audioTrack.write(silenceBytes, offset, step)
                                offset += step
                            }
                        }
                        is PurrChunk.Speech -> {
                            speechIndex++
                            _auditionProgress.value = "[$speechIndex/$speechTotal] NEURAL • ${chunk.text.take(26)}"
                            val outcome = backendRouter.synthesizeSpeechChunk(chunk, effectiveProfile)
                            if (outcome.pcmFloat24k.isNotEmpty()) {
                                playedAnyAudio = true
                                val pcmBytes = PurrDspProcessor.float32ToPcm16Le(outcome.pcmFloat24k)
                                var offset = 0
                                while (offset < pcmBytes.size && isActive) {
                                    val step = minOf(4096, pcmBytes.size - offset)
                                    audioTrack.write(pcmBytes, offset, step)
                                    offset += step
                                }
                            } else if (effectiveProfile.preferredBackend == BackendType.CORE_OS &&
                                repository.isCartridgeSlotted("rom_core_os")
                            ) {
                                // Direct speaker fallback when OEM TTS blocks synthesizeToFile and ROM-01 is explicitly active
                                val pulseBins = FloatArray(32) { i -> 0.25f + 0.55f * abs(sin(i * 0.45f)) }
                                backendRouter.emitSpeechTelemetry(
                                    label = "[${chunk.role.name}] ${chunk.text.take(40)}",
                                    badge = HardwareStatusBadge.CORE_OS,
                                    summary = "Direct System Speech Audition",
                                    sentiment = chunk.sentiment.dominantLabel,
                                    bins = pulseBins
                                )
                                val spoken = backendRouter.proxyEngine.speakDirectAudition(
                                    text = chunk.text,
                                    voiceId = chunk.targetVoiceId ?: effectiveProfile.primaryVoiceId,
                                    speed = chunk.speakingRate,
                                    pitch = chunk.pitch,
                                    preferredPkg = effectiveProfile.proxyConfig.fallbackSystemEnginePackage
                                )
                                if (spoken) {
                                    playedAnyAudio = true
                                } else {
                                    showToast(R.string.toast_install_google_speech_services_or)
                                    showedFallbackToast = true
                                    break
                                }
                            } else {
                                lastEmptySummary = outcome.engineSummary.ifBlank {
                                    "No active voice cartridge ready — slam a cartridge in Tab 3!"
                                }
                                showToast(lastEmptySummary)
                                showedFallbackToast = true
                                break
                            }
                        }
                    }
                }
                if (!playedAnyAudio && !showedFallbackToast && !lastEmptySummary.isNullOrBlank()) {
                    showToast(lastEmptySummary)
                }
            } catch (err: Exception) {
                showToast(R.string.toast_audition_error_err_message, err.message)
            } finally {
                runCatching {
                    audioTrack?.stop()
                    audioTrack?.release()
                }
                backendRouter.onUtteranceComplete()
                _auditionProgress.value = null
                _isPlayingPreview.value = false
            }
        }
    }

    fun stopAudition() {
        activePlaybackJob?.cancel()
        backendRouter.proxyEngine.stopDirectAudition()
        viewModelScope.launch { backendRouter.onUtteranceComplete() }
        _auditionProgress.value = null
        _isPlayingPreview.value = false
    }

    /**
     * MIKA'S OWN VOICE (v2.10.0) - Capability-vs-Activation law.
     * Selecting a MIKA tier downloads ONLY the missing engine cartridge (chain via the
     * standard resumable pipeline), then activates HER voice setup. The stock Qwen
     * speaker wall, the bay state and every other profile are left exactly as the user
     * had them.
     */
    fun activateMikaVoice(engineSpecId: String, voiceId: String, tierLabel: String) {
        val state = repository.state.value
        val installed = state.modelStates[engineSpecId]?.state == DownloadState.INSTALLED
        if (!installed) {
            val spec = PurrDefaultPresets.modelCatalog().firstOrNull { it.id == engineSpecId }
            if (spec == null) {
                showToast(R.string.toast_mika_tier_engine_spec_missing)
                return
            }
            startModelDownload(spec)
        }
        repository.updateActiveProfile { p ->
            p.copy(
                selectedCartridgeId = engineSpecId,
                preferredBackend = BackendType.QWEN3_NATIVE,
                primaryVoiceId = voiceId
            )
        }
        val sizeMb = PurrDefaultPresets.modelCatalog().firstOrNull { it.id == engineSpecId }?.approximateSizeMb ?: 0
        showToast(
            if (installed) "[MIKA] $tierLabel engaged. Flawless, as promised. Nyaa~"
            else "[MIKA] $tierLabel queued - engine downloading (${sizeMb}MB). I speak the moment it lands."
        )
    }

    fun startModelDownload(spec: ModelBundleSpec) {
        catalogManager.startOrResumeDownload(spec)
        showToast(R.string.toast_downloading_spec_romcode_spec_name, spec.romCode, spec.name)
    }

    fun pauseModelDownload(specId: String) {
        catalogManager.pauseDownload(specId)
        showToast(R.string.toast_paused_download)
    }

    fun verifyModelChecksum(spec: ModelBundleSpec) {
        viewModelScope.launch {
            val ok = catalogManager.verifyInstalledSha256(spec)
            showToast(if (ok) R.string.toast_sha_256_verified_spec_romcode else R.string.toast_sha_256_mismatch_spec_romcode, spec.romCode)
        }
    }

    fun deleteModelBundle(spec: ModelBundleSpec) {
        repository.setCartridgeSlotted(spec.id, false)
        catalogManager.deleteModelBundle(spec)
        showToast(R.string.toast_deleted_spec_romcode_bundle, spec.romCode)
    }

    fun evictAllVramNow() {
        viewModelScope.launch {
            backendRouter.evictAllVram()
            showToast(R.string.toast_evicted_native_tts_model_memory)
        }
    }

    @SuppressLint("MissingPermission")
    fun recordFiveSecondReferenceSample() {
        if (_isRecordingClone.value) return
        viewModelScope.launch(Dispatchers.IO) {
            _isRecordingClone.value = true
            _recordingProgress.value = 0f
            val sampleRate = 24000
            val totalSeconds = 5
            val targetBytes = sampleRate * totalSeconds * 2
            val outDir = File(app.filesDir, "cloned_refs").apply { mkdirs() }
            val wavFile = File(outDir, "ref_${System.currentTimeMillis()}.wav")

            var recorder: AudioRecord? = null
            try {
                val minBuf = AudioRecord.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(4096)

                recorder = AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    minBuf * 2
                )
                if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                    throw IllegalStateException("Microphone unavailable — grant RECORD_AUDIO permission")
                }

                val capturedPcm = ByteArray(targetBytes)
                var written = 0
                val readBuf = ByteArray(minBuf)
                recorder.startRecording()
                while (written < targetBytes && isActive) {
                    val read = recorder.read(readBuf, 0, minOf(readBuf.size, targetBytes - written))
                    if (read > 0) {
                        System.arraycopy(readBuf, 0, capturedPcm, written, read)
                        written += read
                        _recordingProgress.value = (written.toFloat() / targetBytes.toFloat()).coerceIn(0f, 1f)
                    }
                }
                recorder.stop()
                writePcm16MonoWav(wavFile, capturedPcm, written, sampleRate)
                _lastRecordedWavPath.value = wavFile.absolutePath
                showToast(R.string.toast_captured_5s_24khz_reference_wav)
            } catch (err: Exception) {
                showToast(R.string.toast_mic_capture_error_err_message, err.message)
            } finally {
                runCatching { recorder?.release() }
                _isRecordingClone.value = false
            }
        }
    }

    /**
     * ✨ CLONE CLIP IMPORT (v1.4.0): decodes any user-selected audio document (mp3/m4a/ogg/
     * flac/wav/opus) into a cleaned 24kHz mono reference held in memory. At registration the
     * clip is trimmed to the selected family's best-voice window (Pocket ≈ 5s, ZipVoice ≈ 12s).
     * The optional CLEAN_AUDIO toggle runs the pure-Kotlin denoise chain: DC removal → 85Hz
     * rumble high-pass → STFT spectral-subtraction (learns the clip's own noise floor) →
     * peak normalization.
     */
    fun importCloneClip(uri: Uri) {
        if (_isImportingClone.value) return
        viewModelScope.launch(Dispatchers.IO) {
            _isImportingClone.value = true
            try {
                _cloneImportStatus.value = "> DECODING_AUDIO_CLIP..."
                val decoded = CloneClipImporter.decodeToMonoPcm(app, uri)
                    ?: throw IllegalStateException("No decodable audio track in that file")

                _cloneImportStatus.value = "> RESAMPLING ${decoded.sampleRateHz}HZ -> 24KHZ..."
                val mono24k = PurrDspProcessor.resampleMono(decoded.samples, decoded.sampleRateHz, 24000)

                val cleaned = if (_cleanImportedAudio.value) {
                    _cloneImportStatus.value = "> CLEANING_NOISE // SPECTRAL_SUBTRACT..."
                    PurrCloneAudioCleaner.cleanClip(mono24k, 24000)
                } else {
                    mono24k
                }

                importedCloneSamples = cleaned
                _importedCloneWavPath.value = null
                val seconds = cleaned.size / 24000.0
                val suffix = if (_cleanImportedAudio.value) " • CLEANED" else " • RAW"
                _cloneImportStatus.value = "READY: %.1fs @ 24kHz%s".format(seconds, suffix)
                showToast(R.string.toast_imported_clone_clip_1fs, seconds)
            } catch (err: Exception) {
                _cloneImportStatus.value = "IMPORT FAILED: ${err.message}"
                showToast(R.string.toast_import_failed_err_message, err.message)
            } finally {
                _isImportingClone.value = false
            }
        }
    }

    fun toggleCleanImportedAudio(enabled: Boolean) {
        _cleanImportedAudio.value = enabled
    }

    fun registerClonedVoice(
        displayName: String,
        family: SherpaModelFamily,
        gender: VoiceGender,
        transcript: String,
        tagsRaw: String,
        wavPathOverride: String? = null,
        cloneEngineId: String = when (family) {
            SherpaModelFamily.ZIPVOICE -> "rom_zipvoice"
            SherpaModelFamily.ZONOS3 -> "sub_zonos3_clone"
            SherpaModelFamily.ZONOS1 -> "rom_zonos1_studio"
            else -> "rom_pocket_tts"
        },
        voiceDesignPrompt: String? = null
    ): Boolean {
        // ✨ v2.8.0 BUG-2 fail-closed gate: ZONOS1's native runtime is NOT published upstream (§49),
        // so a fresh ROM-19 clone could never speak. Block creation with the honest reason instead
        // of minting dead voices; existing ZONOS1 clones keep their honest stub message.
        if (cloneEngineId == "rom_zonos1_studio") {
            showToast(R.string.toast_zonos1_studio_can_t_synthesize)
            return false
        }
        val cleanName = displayName.trim().ifEmpty { "Mika Clone" }
        val existingImportedPath = _importedCloneWavPath.value?.takeIf { File(it).exists() && File(it).length() > 44L }
        val existingRecordedPath = _lastRecordedWavPath.value?.takeIf { File(it).exists() && File(it).length() > 44L }
        val wavPath = when {
            // Imported clip: trim to the selected engine's best-voice window and write the WAV.
            importedCloneSamples != null -> {
                val targetSeconds = PurrCloneAudioCleaner.targetClipSecondsForEngine(cloneEngineId)
                val trimmed = PurrCloneAudioCleaner.selectBestClip(
                    importedCloneSamples!!, 24000, targetSeconds
                )
                val outDir = File(app.filesDir, "cloned_refs").apply { mkdirs() }
                val file = File(outDir, "import_${System.currentTimeMillis()}.wav")
                val pcm16 = PurrDspProcessor.float32ToPcm16Le(trimmed)
                writePcm16MonoWav(file, pcm16, pcm16.size, 24000)
                importedCloneSamples = null
                _importedCloneWavPath.value = file.absolutePath
                _cloneImportStatus.value = null
                showToast(R.string.toast_reference_trimmed_to_targetseconds_s, targetSeconds)
                file.absolutePath
            }
            wavPathOverride != null -> wavPathOverride
            existingImportedPath != null -> existingImportedPath
            existingRecordedPath != null -> existingRecordedPath
            else -> {
                showToast(R.string.toast_record_a_5s_sample_or)
                return false
            }
        }
        val parsedTags = tagsRaw.split(',').map { it.trim().lowercase() }.filter { it.isNotEmpty() }
            .ifEmpty { listOf("cloned", "custom", gender.tag) }
        val voiceId = "clone_${cleanName.lowercase().replace(Regex("[^a-z0-9]+"), "_")}_${System.currentTimeMillis() % 10000}"

        val mangaTarget = _pendingMangaCloneTarget.value
        val cloned = ClonedVoiceProfile(
            id = voiceId,
            displayName = cleanName,
            family = family,
            gender = gender,
            languageCode = "en-US",
            referenceWavPath = wavPath,
            referenceTranscript = transcript.trim().ifEmpty { "Sample reference voice for zero-shot cloning." },
            tags = parsedTags,
            cloneEngineId = cloneEngineId,
            voiceDesignPrompt = voiceDesignPrompt,
            mangaOnly = mangaTarget != null
        )
        if (mangaTarget != null) {
            repository.upsertBackgroundClonedVoice(cloned)
            mangaDubManager.assignVoiceToCharacter(
                projectId = mangaTarget.projectId,
                characterId = mangaTarget.characterId,
                voiceId = cloned.id,
                voiceLabel = "${cloned.displayName} [CLONED]"
            )
            _pendingMangaCloneTarget.value = null
            showToast(R.string.toast_bound_cleanname_directly_to_mangatarget, mangaTarget.characterName, cleanName)
            return true
        }
        repository.registerClonedVoice(cloned)
        val engineInstalled = repository.state.value.modelStates[cloneEngineId]?.state == DownloadState.INSTALLED
        showToast(
            if (engineInstalled) "Registered Cloned Voice [$cleanName]"
            else "Registered [$cleanName] — download ${cloneEngineId.uppercase()} in Cartridge Bay > CLONING to speak!"
        )
        return true
    }

    fun removeClonedVoice(voiceId: String) {
        repository.removeClonedVoice(voiceId)
        showToast(R.string.toast_removed_cloned_voice)
    }

    /** ✨ ACADEMY (v1.5.0): persist the tutorial content version after finish/dismiss. */
    fun markTutorialSeen() {
        repository.markTutorialSeen(TUTORIAL_VERSION)
    }

    /**
     * Synthesizes a short message or multi-page audiobook chapter chunk-by-chunk, blends chunks
     * smoothly with raised-cosine crossfading & RMS loudness leveling, writes a mastered
     * 24kHz mono `.wav` file, and saves a copy to `Downloads/PURR-TTS/`.
     */
    fun renderAndExportMediaFile(
        title: String,
        rawText: String,
        targetChunkChars: Int = 240,
        paragraphPauseMs: Int = 550,
        normalizeLoudness: Boolean = true,
        smoothTransitions: Boolean = true
    ) {
        val cleanText = rawText.trim()
        if (cleanText.isEmpty()) {
            showToast(R.string.toast_enter_some_text_or_paste)
            return
        }
        if (_isExportingAudio.value) {
            showToast(R.string.toast_render_already_in_progress)
            return
        }

        activeExportJob?.cancel()
        activeExportJob = viewModelScope.launch(Dispatchers.IO) {
            _isExportingAudio.value = true
            _exportProgressFraction.value = 0.02f
            _exportStatusLabel.value = "CHUNKING TEXT BOUNDARIES..."

            try {
                val activeProfile = repository.currentProfile
                val purrOn = repository.isPurrEngineModuleActive()
                val shieldOn = repository.isSymbolShieldModuleActive()
                val chunks = PurrTextProcessor.buildExportChunks(
                    rawText = cleanText,
                    profile = activeProfile,
                    customRules = repository.state.value.customPhoneticRules,
                    purrModuleActive = purrOn,
                    symbolShieldModuleActive = shieldOn,
                    targetChunkCharsOverride = targetChunkChars,
                    paragraphPauseMs = paragraphPauseMs,
                    isChatterboxVoice = isChatterboxVoiceActive(activeProfile),
                    clonedVoices = repository.state.value.clonedVoices
                )

                val speechCount = chunks.count { it is PurrChunk.Speech }.coerceAtLeast(1)
                if (chunks.none { it is PurrChunk.Speech }) {
                    _exportStatusLabel.value = "NOTHING SPEAKABLE AFTER FILTER"
                    showToast(R.string.toast_no_speakable_words_found_in)
                    return@launch
                }

                val sampleRate = PurrDspProcessor.SAMPLE_RATE_HZ
                val segments = ArrayList<PurrDspProcessor.ExportAudioSegment>(chunks.size)
                var speechDone = 0
                var renderedSpeechChunks = 0

                for (chunk in chunks) {
                    if (!isActive) return@launch
                    when (chunk) {
                        is PurrChunk.Silence -> {
                            val silenceCount = ((chunk.durationMs * sampleRate) / 1000).coerceAtLeast(1)
                            segments += PurrDspProcessor.ExportAudioSegment(
                                pcmFloat24k = FloatArray(silenceCount),
                                isSilence = true
                            )
                        }
                        is PurrChunk.Speech -> {
                            speechDone++
                            _exportProgressFraction.value = (speechDone.toFloat() / (speechCount + 1).toFloat()).coerceIn(0.05f, 0.90f)
                            _exportStatusLabel.value = "SYNTHESIZING CHUNK $speechDone / $speechCount..."
                            val outcome = backendRouter.synthesizeSpeechChunk(chunk, activeProfile)
                            if (outcome.pcmFloat24k.isNotEmpty()) {
                                segments += PurrDspProcessor.ExportAudioSegment(
                                    pcmFloat24k = outcome.pcmFloat24k,
                                    isSilence = false
                                )
                                renderedSpeechChunks++
                            }
                        }
                    }
                }

                if (renderedSpeechChunks == 0) {
                    _exportStatusLabel.value = "FAILED // NO AUDIO GENERATED"
                    showToast(R.string.toast_no_tts_cartridge_or_system)
                    return@launch
                }

                _exportProgressFraction.value = 0.94f
                _exportStatusLabel.value = "BLENDING & MASTERING 24KHZ TRACK..."
                val masteredFloat = PurrDspProcessor.stitchAndMasterAudiobook(
                    segments = segments,
                    sampleRate = sampleRate,
                    normalizeLoudness = normalizeLoudness,
                    smoothTransitions = smoothTransitions
                )

                val pcm16Bytes = PurrDspProcessor.float32ToPcm16Le(masteredFloat)
                val safeTitle = title.trim()
                    .ifEmpty { "PURR_Audiobook" }
                    .replace(Regex("[^a-zA-Z0-9._-]+"), "_")
                    .trim('_')
                    .ifEmpty { "PURR_Audio" }
                    .take(36)
                val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                val fileName = "${safeTitle}_$timestamp.wav"

                val exportDir = File(app.filesDir, "exported_audio").apply { mkdirs() }
                val localWavFile = File(exportDir, fileName)
                writePcm16MonoWav(localWavFile, pcm16Bytes, pcm16Bytes.size, sampleRate)

                val publicDownloadLabel = copyWavToPublicDownloads(localWavFile, fileName)
                val durationSec = masteredFloat.size.toFloat() / sampleRate.toFloat()
                val voiceLabel = allAvailableVoices()
                    .firstOrNull { it.id == activeProfile.primaryVoiceId }
                    ?.displayName ?: activeProfile.primaryVoiceId

                val record = ExportedAudioFile(
                    id = "exp_${System.currentTimeMillis()}",
                    title = title.trim().ifEmpty { safeTitle },
                    fileName = fileName,
                    localPath = localWavFile.absolutePath,
                    publicDownloadPath = publicDownloadLabel,
                    durationSec = durationSec,
                    sizeBytes = localWavFile.length(),
                    chunkCount = renderedSpeechChunks,
                    voiceLabel = voiceLabel,
                    createdAtEpochMs = System.currentTimeMillis()
                )
                repository.registerExportedAudio(record)

                _exportProgressFraction.value = 1.0f
                _exportStatusLabel.value = "READY // ${"%.1f".format(durationSec)}s (${renderedSpeechChunks} CHUNKS)"
                showToast(
                    if (publicDownloadLabel.isNotBlank()) "[SAVED] $publicDownloadLabel"
                    else "[EXPORTED] $fileName (${"%.1f".format(durationSec)}s)"
                )
            } catch (err: Exception) {
                _exportStatusLabel.value = "ERROR // ${err.message ?: "Export failed"}"
                showToast(R.string.toast_export_failed_err_message, err.message)
            } finally {
                _isExportingAudio.value = false
                backendRouter.markIdle()
            }
        }
    }

    fun cancelAudioExport() {
        activeExportJob?.cancel()
        activeExportJob = null
        _isExportingAudio.value = false
        _exportProgressFraction.value = 0f
        _exportStatusLabel.value = "CANCELLED // READY TO RENDER"
        showToast(R.string.toast_cancelled_audio_export)
    }

    fun playExportedAudioFile(entry: ExportedAudioFile) {
        playWavFileInternal(
            wavFile = File(entry.localPath),
            label = "[MEDIA] ${entry.title}",
            summary = "${entry.fileName} (${"%.1f".format(entry.durationSec)}s)"
        )
    }

    fun playCompletedChapterWav(chapter: AudiobookChapter) {
        playWavFileInternal(
            wavFile = File(chapter.renderedWavPath),
            label = "[BOOK] ${chapter.title}",
            summary = "${chapter.wordCount}w (${chapter.renderedDurationMs / 1000}s)"
        )
    }

    private fun playWavFileInternal(wavFile: File, label: String, summary: String) {
        if (!wavFile.exists() || wavFile.length() <= 44L) {
            showToast(R.string.toast_audio_file_not_found_on)
            return
        }
        activePlaybackJob?.cancel()
        activePlaybackJob = viewModelScope.launch(Dispatchers.IO) {
            _isPlayingPreview.value = true
            var audioTrack: AudioTrack? = null
            try {
                val allBytes = FileInputStream(wavFile).use { it.readBytes() }
                if (allBytes.size <= 44) return@launch
                val pcmData = allBytes.copyOfRange(44, allBytes.size)
                val sampleRate = PurrDspProcessor.SAMPLE_RATE_HZ
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(4096)

                audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                audioTrack.play()

                val stepSize = 4096
                var offset = 0
                while (offset < pcmData.size && isActive) {
                    val count = minOf(stepSize, pcmData.size - offset)
                    val written = audioTrack.write(pcmData, offset, count)
                    if (written <= 0) break
                    val sliceFloat = PurrDspProcessor.pcm16LeToFloat32(pcmData.copyOfRange(offset, offset + count))
                    backendRouter.emitSpeechTelemetry(
                        label = label,
                        badge = HardwareStatusBadge.CPU_NEON,
                        summary = summary,
                        sentiment = "PLAYBACK",
                        bins = PurrDspProcessor.computeWaveformBins(sliceFloat, 32)
                    )
                    offset += count
                }
            } catch (err: Exception) {
                showToast(R.string.toast_playback_error_err_message, err.message)
            } finally {
                runCatching {
                    audioTrack?.stop()
                    audioTrack?.release()
                }
                backendRouter.markIdle()
                _isPlayingPreview.value = false
            }
        }
    }

    // ✨ AUDIOBOOK CONSTRUCTOR (TOOL-07) ACTIONS
    fun importAudiobookDocument(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            showToast(R.string.toast_parsing_ebook_chapters)
            val result = audiobookManager.importEbook(uri)
            result.onSuccess { proj ->
                val activeCh = proj.includedChapters.size
                showToast(R.string.toast_imported_proj_title_proj_chapters, proj.title, proj.chapters.size, activeCh)
            }.onFailure { err ->
                showToast(R.string.toast_ebook_import_failed_err_message, err.message)
            }
        }
    }

    fun selectAudiobookProject(projectId: String) = audiobookManager.selectProject(projectId)

    fun deleteAudiobookProject(projectId: String) {
        audiobookManager.deleteProject(projectId)
        showToast(R.string.toast_deleted_audiobook_project)
    }

    fun toggleAudiobookChapter(projectId: String, chapterIndex: Int, included: Boolean) =
        audiobookManager.toggleChapterIncluded(projectId, chapterIndex, included)

    fun applyAudiobookChapterFilter(projectId: String, mode: AudiobookConstructorManager.ChapterFilterMode) =
        audiobookManager.applyChapterFilter(projectId, mode)

    fun renameAudiobookChapter(projectId: String, chapterIndex: Int, newTitle: String) =
        audiobookManager.renameChapter(projectId, chapterIndex, newTitle)

    fun updateAudiobookProjectOptions(
        projectId: String,
        title: String? = null,
        author: String? = null,
        targetChunkChars: Int? = null,
        paragraphPauseMs: Int? = null,
        chapterGapMs: Int? = null,
        normalizeLoudness: Boolean? = null,
        smoothTransitions: Boolean? = null
    ) = audiobookManager.updateProjectOptions(
        projectId = projectId,
        title = title,
        author = author,
        targetChunkChars = targetChunkChars,
        paragraphPauseMs = paragraphPauseMs,
        chapterGapMs = chapterGapMs,
        normalizeLoudness = normalizeLoudness,
        smoothTransitions = smoothTransitions
    )

    fun startOrResumeAudiobookBuild(projectId: String) =
        audiobookManager.startOrResumeBuild(projectId) { msg -> showToast(msg) }

    fun pauseAudiobookBuild() {
        audiobookManager.pauseBuild()
        showToast(R.string.toast_audiobook_build_paused_progress_saved)
    }

    fun retryAudiobookChapter(projectId: String, chapterIndex: Int) =
        audiobookManager.retryChapter(projectId, chapterIndex)

    fun combineAudiobookToM4b(projectId: String) =
        audiobookManager.combineIntoFullAudiobook(projectId) { msg -> showToast(msg) }

    fun exportAudiobookChapterWav(projectId: String, chapterIndex: Int) =
        audiobookManager.exportChapterToDownloads(projectId, chapterIndex) { msg -> showToast(msg) }

    fun saveExportedFileToDownloads(entry: ExportedAudioFile) {
        viewModelScope.launch(Dispatchers.IO) {
            val wavFile = File(entry.localPath)
            if (!wavFile.exists()) {
                showToast(R.string.toast_source_wav_file_missing)
                return@launch
            }
            val pathLabel = copyWavToPublicDownloads(wavFile, entry.fileName)
            if (pathLabel.isNotBlank()) {
                repository.registerExportedAudio(entry.copy(publicDownloadPath = pathLabel))
                showToast(R.string.toast_saved_pathlabel, pathLabel)
            } else {
                showToast(R.string.toast_saved_in_app_storage_wavfile, wavFile.name)
            }
        }
    }

    fun deleteExportedAudioFile(entry: ExportedAudioFile) {
        runCatching { File(entry.localPath).delete() }
        repository.removeExportedAudio(entry.id)
        showToast(R.string.toast_deleted_entry_filename, entry.fileName)
    }

    private fun profileForVoiceDescriptor(
        baseProfile: PurrProfile,
        voice: VoiceDescriptor,
        speedScale: Float = 1.0f,
        pitchScale: Float = 1.0f
    ): PurrProfile = baseProfile.copy(
        primaryVoiceId = voice.id,
        preferredBackend = voice.engine,
        selectedCartridgeId = voice.cartridgeId,
        sherpaFamily = voice.sherpaFamily ?: baseProfile.sherpaFamily,
        baseSpeed = (baseProfile.baseSpeed * speedScale).coerceIn(0.6f, 1.8f),
        basePitch = (baseProfile.basePitch * pitchScale).coerceIn(0.88f, 1.12f)
    )

    // =========================================================================
    // ✨ TOOL-08: MULTI-VOICE SCRIPT & PODCAST STUDIO ACTIONS
    // =========================================================================

    fun auditionScriptScene(
        lines: List<PurrScriptLine>,
        castMap: Map<String, PurrScriptCastSlot>,
        startIndex: Int = 0
    ) {
        if (lines.isEmpty()) {
            showToast(R.string.toast_add_at_least_one_speaker)
            return
        }
        activePlaybackJob?.cancel()
        activeScriptJob?.cancel()
        backendRouter.proxyEngine.stopDirectAudition()
        activeScriptJob = viewModelScope.launch(Dispatchers.IO) {
            _isRunningScriptStudio.value = true
            _isPlayingPreview.value = true
            var audioTrack: AudioTrack? = null
            try {
                val voicesById = allAvailableVoices().associateBy { it.id }
                val baseProfile = repository.currentProfile
                val sampleRate = PurrDspProcessor.SAMPLE_RATE_HZ
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(4096)
                audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                audioTrack.play()

                for (idx in startIndex.coerceIn(0, lines.lastIndex) until lines.size) {
                    if (!isActive) break
                    val line = lines[idx]
                    _scriptStudioActiveLineIndex.value = idx
                    val slot = castMap[line.speakerTag]
                    val voiceDesc = slot?.voiceId?.let { voicesById[it] }
                    _scriptStudioStatus.value = "READING [${line.speakerTag}] (${idx + 1}/${lines.size})..."
                    val lineProfile = if (voiceDesc != null) {
                        profileForVoiceDescriptor(
                            baseProfile = baseProfile,
                            voice = voiceDesc,
                            speedScale = slot.speedScale,
                            pitchScale = slot.pitchScale
                        )
                    } else {
                        baseProfile
                    }
                    val outcome = backendRouter.synthesizeSpeechChunk(
                        chunk = PurrChunk.Speech(
                            text = line.text,
                            role = SegmentRole.DIALOGUE,
                            targetVoiceId = lineProfile.primaryVoiceId,
                            speakingRate = lineProfile.baseSpeed,
                            pitch = lineProfile.basePitch,
                            volumeGain = 1.0f,
                            sentiment = SentimentResult()
                        ),
                        profile = lineProfile
                    )
                    if (outcome.pcmFloat24k.isNotEmpty()) {
                        val pcm = PurrDspProcessor.float32ToPcm16Le(outcome.pcmFloat24k)
                        var offset = 0
                        while (offset < pcm.size && isActive) {
                            val step = minOf(4096, pcm.size - offset)
                            audioTrack.write(pcm, offset, step)
                            offset += step
                        }
                    } else {
                        _scriptStudioStatus.value = outcome.engineSummary.ifBlank {
                            "Voice offline for [${line.speakerTag}] — skipped turn"
                        }
                    }
                    if (line.pauseAfterMs > 0 && isActive) {
                        val sil = PurrDspProcessor.createSilencePcm16Le(sampleRate, line.pauseAfterMs)
                        var offset = 0
                        while (offset < sil.size && isActive) {
                            val step = minOf(4096, sil.size - offset)
                            audioTrack.write(sil, offset, step)
                            offset += step
                        }
                    }
                }
                _scriptStudioStatus.value = "TABLE READ COMPLETE (${lines.size} TURNS)"
            } catch (err: Exception) {
                _scriptStudioStatus.value = "ERROR: ${err.message}"
            } finally {
                runCatching {
                    audioTrack?.stop()
                    audioTrack?.release()
                }
                _scriptStudioActiveLineIndex.value = -1
                _isRunningScriptStudio.value = false
                _isPlayingPreview.value = false
                backendRouter.markIdle()
            }
        }
    }

    fun stopScriptStudio() {
        activeScriptJob?.cancel()
        backendRouter.proxyEngine.stopDirectAudition()
        _scriptStudioActiveLineIndex.value = -1
        _isRunningScriptStudio.value = false
        _isPlayingPreview.value = false
        _scriptStudioStatus.value = "STOPPED"
        backendRouter.markIdle()
    }

    fun exportScriptSceneWav(
        title: String,
        lines: List<PurrScriptLine>,
        castMap: Map<String, PurrScriptCastSlot>
    ) {
        if (lines.isEmpty() || _isRunningScriptStudio.value) return
        activeScriptJob?.cancel()
        activeScriptJob = viewModelScope.launch(Dispatchers.IO) {
            _isRunningScriptStudio.value = true
            try {
                val voicesById = allAvailableVoices().associateBy { it.id }
                val baseProfile = repository.currentProfile
                val sampleRate = PurrDspProcessor.SAMPLE_RATE_HZ
                val segments = ArrayList<PurrDspProcessor.ExportAudioSegment>(lines.size * 2)
                var speechRendered = 0

                for ((idx, line) in lines.withIndex()) {
                    if (!isActive) return@launch
                    _scriptStudioActiveLineIndex.value = idx
                    _scriptStudioStatus.value = "RENDERING [${line.speakerTag}] ${idx + 1}/${lines.size}..."
                    val slot = castMap[line.speakerTag]
                    val voiceDesc = slot?.voiceId?.let { voicesById[it] }
                    val lineProfile = if (voiceDesc != null) {
                        profileForVoiceDescriptor(
                            baseProfile = baseProfile,
                            voice = voiceDesc,
                            speedScale = slot.speedScale,
                            pitchScale = slot.pitchScale
                        )
                    } else {
                        baseProfile
                    }
                    val outcome = backendRouter.synthesizeSpeechChunk(
                        chunk = PurrChunk.Speech(
                            text = line.text,
                            role = SegmentRole.DIALOGUE,
                            targetVoiceId = lineProfile.primaryVoiceId,
                            speakingRate = lineProfile.baseSpeed,
                            pitch = lineProfile.basePitch,
                            volumeGain = 1.0f,
                            sentiment = SentimentResult()
                        ),
                        profile = lineProfile
                    )
                    if (outcome.pcmFloat24k.isNotEmpty()) {
                        segments += PurrDspProcessor.ExportAudioSegment(outcome.pcmFloat24k, isSilence = false)
                        speechRendered++
                    }
                    if (line.pauseAfterMs > 0) {
                        val gapSamples = ((line.pauseAfterMs * sampleRate) / 1000).coerceAtLeast(1)
                        segments += PurrDspProcessor.ExportAudioSegment(FloatArray(gapSamples), isSilence = true)
                    }
                }

                if (speechRendered == 0) {
                    _scriptStudioStatus.value = "FAILED // NO AUDIO PRODUCED"
                    showToast(R.string.toast_no_active_engine_produced_scene)
                    return@launch
                }

                val mastered = PurrDspProcessor.stitchAndMasterAudiobook(
                    segments = segments,
                    sampleRate = sampleRate,
                    normalizeLoudness = true,
                    smoothTransitions = true
                )
                val safeTitle = sanitizeFileBasename(title, "PURR_Scene")
                val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                val fileName = "${safeTitle}_$timestamp.wav"
                val exportDir = File(app.filesDir, "exported_audio").apply { mkdirs() }
                val localWav = File(exportDir, fileName)
                val pcm16 = PurrDspProcessor.float32ToPcm16Le(mastered)
                writePcm16MonoWav(localWav, pcm16, pcm16.size, sampleRate)
                val publicLabel = copyFileToPublicDownloads(localWav, fileName, "audio/wav")
                val durationSec = mastered.size.toFloat() / sampleRate.toFloat()
                repository.registerExportedAudio(
                    ExportedAudioFile(
                        id = "script_${System.currentTimeMillis()}",
                        title = title.trim().ifEmpty { safeTitle },
                        fileName = fileName,
                        localPath = localWav.absolutePath,
                        publicDownloadPath = publicLabel,
                        durationSec = durationSec,
                        sizeBytes = localWav.length(),
                        chunkCount = speechRendered,
                        voiceLabel = "Multi-Cast (${castMap.size} voices)",
                        createdAtEpochMs = System.currentTimeMillis()
                    )
                )
                _scriptStudioStatus.value = "EXPORTED ${"%.1f".format(durationSec)}s -> $fileName"
                showToast(if (publicLabel.isNotBlank()) "[SAVED] $publicLabel" else "[EXPORTED] $fileName")
            } catch (err: Exception) {
                _scriptStudioStatus.value = "EXPORT ERROR: ${err.message}"
                showToast(R.string.toast_scene_export_failed_err_message, err.message)
            } finally {
                _scriptStudioActiveLineIndex.value = -1
                _isRunningScriptStudio.value = false
                backendRouter.markIdle()
            }
        }
    }

    // =========================================================================
    // ✨ TOOL-09: VOICE A/B BENCHMARK & PHONETIC LAB ACTIONS
    // =========================================================================

    fun runVoiceAbBenchmark(
        prompt: String,
        voiceA: VoiceDescriptor,
        voiceB: VoiceDescriptor
    ) {
        val cleanPrompt = prompt.trim()
        if (cleanPrompt.isEmpty() || _isRunningBenchmark.value) return
        activeBenchmarkJob?.cancel()
        activeBenchmarkJob = viewModelScope.launch(Dispatchers.IO) {
            _isRunningBenchmark.value = true
            _benchmarkResultA.value = null
            _benchmarkResultB.value = null
            try {
                val baseProfile = repository.currentProfile
                val resA = synthesizeBenchmarkSlot("SLOT_A", cleanPrompt, voiceA, baseProfile)
                _benchmarkResultA.value = resA
                if (!isActive) return@launch
                val resB = synthesizeBenchmarkSlot("SLOT_B", cleanPrompt, voiceB, baseProfile)
                _benchmarkResultB.value = resB
                showToast(R.string.toast_benchmark_complete_a_2f_format, "%.2f".format(resA.rtf), "%.2f".format(resB.rtf))
            } catch (err: Exception) {
                showToast(R.string.toast_benchmark_failed_err_message, err.message)
            } finally {
                _isRunningBenchmark.value = false
                backendRouter.markIdle()
            }
        }
    }

    private suspend fun synthesizeBenchmarkSlot(
        slotLabel: String,
        prompt: String,
        voice: VoiceDescriptor,
        baseProfile: PurrProfile
    ): BenchmarkResult {
        val prof = profileForVoiceDescriptor(baseProfile, voice)
        val t0 = SystemClock.elapsedRealtime()
        val outcome = backendRouter.synthesizeSpeechChunk(
            chunk = PurrChunk.Speech(
                text = prompt,
                role = SegmentRole.DIALOGUE,
                targetVoiceId = voice.id,
                speakingRate = prof.baseSpeed,
                pitch = prof.basePitch,
                volumeGain = 1.0f,
                sentiment = SentimentResult()
            ),
            profile = prof
        )
        val elapsedMs = (SystemClock.elapsedRealtime() - t0).coerceAtLeast(1L)
        val sampleRate = PurrDspProcessor.SAMPLE_RATE_HZ
        val audioMs = if (outcome.pcmFloat24k.isNotEmpty()) {
            (outcome.pcmFloat24k.size * 1000L) / sampleRate.toLong()
        } else {
            0L
        }
        val rtf = if (audioMs > 0L) elapsedMs.toFloat() / audioMs.toFloat() else 0f
        var wavPath = ""
        if (outcome.pcmFloat24k.isNotEmpty()) {
            val benchDir = File(app.filesDir, "bench_cache").apply { mkdirs() }
            val wavFile = File(benchDir, "${slotLabel.lowercase(Locale.US)}.wav")
            val pcm = PurrDspProcessor.float32ToPcm16Le(outcome.pcmFloat24k)
            writePcm16MonoWav(wavFile, pcm, pcm.size, sampleRate)
            wavPath = wavFile.absolutePath
        }
        return BenchmarkResult(
            slotLabel = slotLabel,
            voiceName = voice.displayName,
            backendBadge = outcome.hardwareBadge.terminalLabel,
            synthTimeMs = elapsedMs,
            audioDurationMs = audioMs,
            rtf = rtf,
            summary = outcome.engineSummary,
            wavPath = wavPath
        )
    }

    fun playBenchmarkResult(result: BenchmarkResult) {
        playWavFileInternal(
            wavFile = File(result.wavPath),
            label = "[${result.slotLabel}] ${result.voiceName}",
            summary = "RTF ${"%.2f".format(result.rtf)} • ${result.synthTimeMs}ms"
        )
    }

    // =========================================================================
    // ✨ TOOL-10: SRT SUBTITLE & BATCH QUEUE GENERATOR ACTIONS
    // =========================================================================

    fun renderSrtBatchQueue(
        title: String,
        cues: List<String>,
        interCueGapMs: Int = 300,
        normalizeLoudness: Boolean = true
    ) {
        if (cues.isEmpty()) {
            showToast(R.string.toast_enter_at_least_one_subtitle)
            return
        }
        if (_isRunningSrtBatch.value) return
        activeSrtBatchJob?.cancel()
        activeSrtBatchJob = viewModelScope.launch(Dispatchers.IO) {
            _isRunningSrtBatch.value = true
            _srtBatchProgress.value = 0.02f
            _srtBatchStatus.value = "PREPARING ${cues.size} CUES..."
            try {
                val activeProfile = repository.currentProfile
                val sampleRate = PurrDspProcessor.SAMPLE_RATE_HZ
                val segments = ArrayList<PurrDspProcessor.ExportAudioSegment>(cues.size * 2)
                val timedCues = ArrayList<PurrSubtitleCue>(cues.size)
                var timelineMs = 0L

                cues.forEachIndexed { idx, lineText ->
                    if (!isActive) return@launch
                    _srtBatchProgress.value = ((idx + 1).toFloat() / (cues.size + 1).toFloat()).coerceIn(0.05f, 0.92f)
                    _srtBatchStatus.value = "SYNTHESIZING CUE ${idx + 1}/${cues.size}..."
                    val outcome = backendRouter.synthesizeSpeechChunk(
                        chunk = PurrChunk.Speech(
                            text = lineText,
                            role = SegmentRole.DIALOGUE,
                            targetVoiceId = activeProfile.primaryVoiceId,
                            speakingRate = activeProfile.baseSpeed,
                            pitch = activeProfile.basePitch,
                            volumeGain = 1.0f,
                            sentiment = SentimentResult()
                        ),
                        profile = activeProfile
                    )
                    if (outcome.pcmFloat24k.isNotEmpty()) {
                        val cueDurationMs = ((outcome.pcmFloat24k.size.toLong() * 1000L) / sampleRate.toLong()).coerceAtLeast(100L)
                        val startMs = timelineMs
                        val endMs = timelineMs + cueDurationMs
                        timedCues += PurrSubtitleCue(
                            index = timedCues.size + 1,
                            startMs = startMs,
                            endMs = endMs,
                            text = lineText
                        )
                        segments += PurrDspProcessor.ExportAudioSegment(outcome.pcmFloat24k, isSilence = false)
                        timelineMs = endMs
                        if (interCueGapMs > 0 && idx < cues.lastIndex) {
                            val gapSamples = ((interCueGapMs * sampleRate) / 1000).coerceAtLeast(1)
                            segments += PurrDspProcessor.ExportAudioSegment(FloatArray(gapSamples), isSilence = true)
                            timelineMs += interCueGapMs.toLong()
                        }
                    }
                }

                if (timedCues.isEmpty()) {
                    _srtBatchStatus.value = "FAILED // NO AUDIO PRODUCED"
                    showToast(R.string.toast_no_tts_cartridge_produced_audio)
                    return@launch
                }

                _srtBatchProgress.value = 0.96f
                _srtBatchStatus.value = "MASTERING WAV & TIMECODES..."
                val mastered = PurrDspProcessor.stitchAndMasterAudiobook(
                    segments = segments,
                    sampleRate = sampleRate,
                    normalizeLoudness = normalizeLoudness,
                    smoothTransitions = true
                )
                val safeBase = sanitizeFileBasename(title, "PURR_Captions")
                val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                val stem = "${safeBase}_$timestamp"
                val exportDir = File(app.filesDir, "exported_audio").apply { mkdirs() }

                val wavFile = File(exportDir, "$stem.wav")
                val pcm16 = PurrDspProcessor.float32ToPcm16Le(mastered)
                writePcm16MonoWav(wavFile, pcm16, pcm16.size, sampleRate)
                val wavDownloadPath = copyFileToPublicDownloads(wavFile, "$stem.wav", "audio/wav")

                val srtText = PurrSrtFormatter.renderSrt(timedCues)
                val vttText = PurrSrtFormatter.renderVtt(timedCues)
                val srtFile = File(exportDir, "$stem.srt").apply { writeText(srtText) }
                val vttFile = File(exportDir, "$stem.vtt").apply { writeText(vttText) }
                val srtDownloadPath = copyFileToPublicDownloads(srtFile, "$stem.srt", "text/plain")
                val vttDownloadPath = copyFileToPublicDownloads(vttFile, "$stem.vtt", "text/vtt")

                val durationSec = mastered.size.toFloat() / sampleRate.toFloat()
                val voiceLabel = allAvailableVoices()
                    .firstOrNull { it.id == activeProfile.primaryVoiceId }
                    ?.displayName ?: activeProfile.primaryVoiceId
                val audioRecord = ExportedAudioFile(
                    id = "srt_${System.currentTimeMillis()}",
                    title = title.trim().ifEmpty { safeBase },
                    fileName = "$stem.wav",
                    localPath = wavFile.absolutePath,
                    publicDownloadPath = wavDownloadPath,
                    durationSec = durationSec,
                    sizeBytes = wavFile.length(),
                    chunkCount = timedCues.size,
                    voiceLabel = voiceLabel,
                    createdAtEpochMs = System.currentTimeMillis()
                )
                repository.registerExportedAudio(audioRecord)

                _srtBatchOutput.value = SrtBatchOutput(
                    wavFile = audioRecord,
                    srtText = srtText,
                    vttText = vttText,
                    srtDownloadPath = srtDownloadPath,
                    vttDownloadPath = vttDownloadPath,
                    cueCount = timedCues.size,
                    totalDurationMs = timelineMs
                )
                _srtBatchProgress.value = 1f
                _srtBatchStatus.value = "READY // ${timedCues.size} CUES (${"%.1f".format(durationSec)}s)"
                showToast(R.string.toast_exported_stem_wav_srt_vtt, timedCues.size, stem)
            } catch (err: Exception) {
                _srtBatchStatus.value = "ERROR: ${err.message}"
                showToast(R.string.toast_srt_batch_failed_err_message, err.message)
            } finally {
                _isRunningSrtBatch.value = false
                backendRouter.markIdle()
            }
        }
    }

    fun cancelSrtBatch() {
        activeSrtBatchJob?.cancel()
        _isRunningSrtBatch.value = false
        _srtBatchProgress.value = 0f
        _srtBatchStatus.value = "CANCELLED // READY"
        backendRouter.markIdle()
    }

    // =========================================================================
    // ✨ TOOL-11: MANGA DUB & MOTION-COMIC STUDIO ACTIONS
    // =========================================================================

    fun selectMangaProject(projectId: String) = mangaDubManager.selectProject(projectId)

    fun deleteMangaProject(projectId: String) {
        mangaDubManager.deleteProject(projectId)
        showToast(R.string.toast_deleted_manga_project)
    }

    fun deleteMangaChapter(projectId: String, chapterId: String) {
        mangaDubManager.deleteChapter(projectId, chapterId)
        showToast(R.string.toast_deleted_manga_chapter)
    }

    fun deleteAllMangaProjects() {
        mangaDubManager.deleteAllProjects()
        showToast(R.string.toast_cleared_all_manga_projects)
    }

    val selectedMangaVisionModel: StateFlow<MangaVisionModelTier>
        get() = mangaDubManager.selectedVisionModel

    val selectedMangaOpenAiEngineId: StateFlow<String>
        get() = mangaDubManager.selectedOpenAiVisionEngineId

    val mangaExpectedCharacterCount: StateFlow<Int>
        get() = mangaDubManager.expectedCharacterCount

    val selectedMangaReadingOrder: StateFlow<MangaReadingOrder>
        get() = mangaDubManager.selectedReadingOrder

    val includeMangaNonBubbleText: StateFlow<Boolean>
        get() = mangaDubManager.includeNonBubbleText

    val lockMangaVoicesViaCloning: StateFlow<Boolean>
        get() = mangaDubManager.lockVoicesViaCloning

    val mangaNarratorEnabled: StateFlow<Boolean>
        get() = mangaDubManager.mangaNarratorEnabled

    val mangaKvCacheEnabled: StateFlow<Boolean>
        get() = mangaDubManager.mangaKvCacheEnabled

    fun selectMangaVisionModel(tier: MangaVisionModelTier) {
        mangaDubManager.setSelectedVisionModel(tier)
    }

    fun selectMangaOpenAiVisionEngine(engineId: String) {
        mangaDubManager.setSelectedOpenAiVisionEngine(engineId)
    }

    fun setMangaExpectedCharacterCount(count: Int) {
        mangaDubManager.setExpectedCharacterCount(count)
    }

    fun saveOpenAiVisionEngine(
        existingId: String?,
        name: String,
        provider: OpenAiVisionProviderPreset,
        endpointUrl: String,
        apiKey: String,
        modelId: String
    ) {
        val now = System.currentTimeMillis()
        val id = existingId?.takeIf { it.isNotBlank() } ?: "oai_${now}_${name.hashCode().toUInt()}"
        val prev = repository.state.value.savedOpenAiVisionEngines.firstOrNull { it.id == id }
        val normalizedUrl = OpenAiEndpointUtils.normalizeChatCompletionsUrl(endpointUrl)
        val entry = SavedOpenAiVisionEngine(
            id = id,
            name = name.trim(),
            provider = provider,
            endpointUrl = normalizedUrl,
            apiKey = OpenAiEndpointUtils.sanitizeBearerApiKey(apiKey),
            modelId = modelId.trim(),
            createdAtEpochMs = prev?.createdAtEpochMs ?: now,
            updatedAtEpochMs = now
        )
        repository.upsertOpenAiVisionEngine(entry)
        showToast(if (existingId.isNullOrBlank()) R.string.toast_saved_openai_vision_engine_entry else R.string.toast_updated_engine_entry_name, entry.name)
    }

    fun deleteOpenAiVisionEngine(engineId: String) {
        repository.deleteOpenAiVisionEngine(engineId)
        if (mangaDubManager.selectedOpenAiVisionEngineId.value == engineId) {
            mangaDubManager.setSelectedOpenAiVisionEngine("")
        }
        showToast(R.string.toast_deleted_saved_openai_vision_engine)
    }

    fun testOpenAiVisionEngine(
        endpointUrl: String,
        apiKey: String,
        modelId: String,
        onResult: (Result<String>) -> Unit
    ) {
        viewModelScope.launch {
            val res = mangaDubManager.visionEngine.testOpenAiEndpointConnection(endpointUrl, apiKey, modelId)
            onResult(res)
        }
    }

    fun fetchOpenAiVisionModels(
        endpointUrl: String,
        apiKey: String,
        provider: OpenAiVisionProviderPreset,
        onResult: (Result<List<String>>) -> Unit
    ) {
        viewModelScope.launch {
            val res = mangaDubManager.visionEngine.fetchOpenAiEndpointModels(endpointUrl, apiKey, provider)
            onResult(res)
        }
    }

    fun selectMangaReadingOrder(order: MangaReadingOrder) {
        mangaDubManager.setSelectedReadingOrder(order)
    }

    fun setMangaIncludeNonBubbleText(include: Boolean) {
        mangaDubManager.setIncludeNonBubbleText(include)
    }

    fun setMangaLockVoicesViaCloning(lock: Boolean) {
        mangaDubManager.setLockVoicesViaCloning(lock)
    }

    // ✨ v2.5.1 COOK DEFAULTS: persisted user cook settings (auto-cook ON, pause-flags OFF)
    fun getMangaAutoCookFullMp4Default(): Boolean = mangaDubManager.getMangaAutoCookFullMp4Default()

    fun setMangaAutoCookFullMp4Default(enabled: Boolean) {
        mangaDubManager.setMangaAutoCookFullMp4Default(enabled)
    }

    fun getMangaPauseOnFlagsDefault(): Boolean = mangaDubManager.getMangaPauseOnFlagsDefault()

    fun setMangaPauseOnFlagsDefault(enabled: Boolean) {
        mangaDubManager.setMangaPauseOnFlagsDefault(enabled)
    }

    fun setMangaNarratorEnabled(enabled: Boolean) {
        mangaDubManager.setMangaNarratorEnabled(enabled)
    }

    fun setMangaKvCacheEnabled(enabled: Boolean) {
        mangaDubManager.setMangaKvCacheEnabled(enabled)
    }

    val mangaLocalFallbackEnabled: StateFlow<Boolean>
        get() = mangaDubManager.mangaLocalFallbackEnabled

    fun setMangaLocalFallbackEnabled(enabled: Boolean) {
        mangaDubManager.setMangaLocalFallbackEnabled(enabled)
    }

    // ✨ v2.5.0 PAUSE/RESUME/RETRY
    val isMangaPaused: StateFlow<Boolean>
        get() = mangaDubManager.isMangaPaused

    fun pauseMangaDub() {
        mangaDubManager.pauseMangaDub()
    }

    fun resumeMangaDub() {
        mangaDubManager.resumeMangaDub()
    }

    fun retryFailedMangaChapter(projectId: String, chapterId: String) {
        mangaDubManager.produceDubbedChapterMp4(projectId, chapterId) { msg ->
            showToast(msg)
        }
    }

    val mangaMaxPanelsPerPage: StateFlow<Int>
        get() = mangaDubManager.mangaMaxPanelsPerPage

    fun setMangaMaxPanelsPerPage(maxPanels: Int) {
        mangaDubManager.setMangaMaxPanelsPerPage(maxPanels)
    }

    // ✨ v2.4.2 SMART IMPORTER: one entry for .cbz/.zip/.cbt archives AND loose image files —
    // the manager routes by file type.
    fun importMangaFiles(
        uris: List<Uri>,
        targetProjectId: String?,
        seriesTitleInput: String,
        readingOrder: MangaReadingOrder,
        autoProduceMp4: Boolean = false,
        pauseOnFlags: Boolean = true,
        videoAspect: MangaVideoAspect? = null,
        burnInSubtitles: Boolean? = null,
        videoQuality: MangaVideoQuality? = null,
        includeNonBubbleText: Boolean? = null,
        lockVoicesViaCloning: Boolean? = null,
        narratorEnabled: Boolean? = null,
        preferredVisionModel: MangaVisionModelTier? = null,
        expectedCharacterCount: Int? = null,
        selectedOpenAiVisionEngineId: String? = null,
        directorNotes: String = ""
    ) {
        mangaDubManager.importMangaFiles(
            uris = uris,
            targetProjectId = targetProjectId,
            seriesTitleInput = seriesTitleInput,
            readingOrder = readingOrder,
            autoProduceMp4 = autoProduceMp4,
            pauseOnFlags = pauseOnFlags,
            videoAspect = videoAspect,
            burnInSubtitles = burnInSubtitles,
            videoQuality = videoQuality,
            includeNonBubbleText = includeNonBubbleText,
            lockVoicesViaCloning = lockVoicesViaCloning,
            narratorEnabled = narratorEnabled,
            preferredVisionModel = preferredVisionModel,
            expectedCharacterCount = expectedCharacterCount,
            selectedOpenAiVisionEngineId = selectedOpenAiVisionEngineId,
            directorNotes = directorNotes
        ) { msg ->
            showToast(msg)
        }
    }

    fun autoResolveAndProduceMangaMp4(projectId: String, chapterId: String) {
        mangaDubManager.autoResolveDecisionsAndProduce(projectId, chapterId) { msg ->
            showToast(msg)
        }
    }

    fun createSampleMangaProject() {
        mangaDubManager.createSampleMangaProject { msg -> showToast(msg) }
    }

    fun resolveMangaDecision(
        projectId: String,
        chapterId: String,
        pageIndex: Int,
        panelId: String,
        lineId: String,
        characterId: String
    ) = mangaDubManager.resolvePanelDecision(projectId, chapterId, pageIndex, panelId, lineId, characterId)

    fun assignMangaCharacterVoice(
        projectId: String,
        characterId: String,
        voiceId: String,
        voiceLabel: String,
        voiceDesignPrompt: String? = null,
        speedScale: Float? = null,
        pitchScale: Float? = null
    ) = mangaDubManager.assignVoiceToCharacter(
        projectId = projectId,
        characterId = characterId,
        voiceId = voiceId,
        voiceLabel = voiceLabel,
        voiceDesignPrompt = voiceDesignPrompt,
        speedScale = speedScale,
        pitchScale = pitchScale
    )

    fun addCustomMangaCharacter(
        projectId: String,
        name: String,
        gender: VoiceGender,
        voiceDesignPrompt: String
    ) {
        mangaDubManager.addCustomCharacter(projectId, name, gender, voiceDesignPrompt)
        showToast(R.string.toast_added_character_name_trim_uppercase, name.trim().uppercase())
    }

    fun updateMangaLineText(
        projectId: String,
        chapterId: String,
        pageIndex: Int,
        panelId: String,
        lineId: String,
        newText: String
    ) = mangaDubManager.updateLineText(projectId, chapterId, pageIndex, panelId, lineId, newText)

    fun addMangaLineToPanel(
        projectId: String,
        chapterId: String,
        pageIndex: Int,
        panelId: String,
        speakerId: String,
        text: String
    ) = mangaDubManager.addLineToPanel(projectId, chapterId, pageIndex, panelId, speakerId, text)

    fun updateMangaPanelAtmosphere(
        projectId: String,
        chapterId: String,
        pageIndex: Int,
        panelId: String,
        atmosphere: MangaAtmospherePreset
    ) = mangaDubManager.updatePanelAtmosphere(projectId, chapterId, pageIndex, panelId, atmosphere)

    fun updateMangaPanelCameraEffect(
        projectId: String,
        chapterId: String,
        pageIndex: Int,
        panelId: String,
        cameraEffect: MangaPanelCameraEffect
    ) = mangaDubManager.updatePanelCameraEffect(projectId, chapterId, pageIndex, panelId, cameraEffect)

    fun updateMangaCharacterGender(
        projectId: String,
        characterId: String,
        gender: VoiceGender
    ) = mangaDubManager.updateCharacterGender(projectId, characterId, gender)

    fun updateMangaStorySummary(
        projectId: String,
        storySummary: String
    ) = mangaDubManager.updateStorySummary(projectId, storySummary)

    fun applyMangaCharacterCountBaseline(
        projectId: String,
        chapterId: String,
        expectedCount: Int
    ) {
        mangaDubManager.applyCharacterCountBaselineNow(projectId, chapterId, expectedCount)
        showToast(
            if (expectedCount <= 0) "Character count set to AUTO"
            else "Applied character count baseline ($expectedCount)"
        )
    }

    fun updateMangaProjectConfig(
        projectId: String,
        readingOrder: MangaReadingOrder? = null,
        videoAspect: MangaVideoAspect? = null,
        burnInSubtitles: Boolean? = null,
        videoQuality: MangaVideoQuality? = null,
        enableAtmosphereFx: Boolean? = null,
        includeNonBubbleText: Boolean? = null,
        lockVoicesViaCloning: Boolean? = null,
        narratorEnabled: Boolean? = null,
        powerUserVisionUrl: String? = null,
        preferredVisionModel: MangaVisionModelTier? = null,
        expectedCharacterCount: Int? = null,
        selectedOpenAiVisionEngineId: String? = null,
        autoCookFullMp4: Boolean? = null,
        pauseOnFlaggedDecisions: Boolean? = null
    ) = mangaDubManager.updateProjectConfig(
        projectId = projectId,
        readingOrder = readingOrder,
        videoAspect = videoAspect,
        burnInSubtitles = burnInSubtitles,
        videoQuality = videoQuality,
        enableAtmosphereFx = enableAtmosphereFx,
        includeNonBubbleText = includeNonBubbleText,
        lockVoicesViaCloning = lockVoicesViaCloning,
        narratorEnabled = narratorEnabled,
        powerUserVisionUrl = powerUserVisionUrl,
        preferredVisionModel = preferredVisionModel,
        expectedCharacterCount = expectedCharacterCount,
        selectedOpenAiVisionEngineId = selectedOpenAiVisionEngineId,
        autoCookFullMp4 = autoCookFullMp4,
        pauseOnFlaggedDecisions = pauseOnFlaggedDecisions
    )

    fun reanalyzeMangaChapter(projectId: String, chapterId: String) {
        mangaDubManager.reanalyzeChapterWithVision(projectId, chapterId) { msg -> showToast(msg) }
    }

    fun produceMangaChapterMp4(projectId: String, chapterId: String) {
        mangaDubManager.produceDubbedChapterMp4(projectId, chapterId) { msg -> showToast(msg) }
    }

    fun cancelMangaWork() {
        mangaDubManager.cancelActiveWork()
        showToast(R.string.toast_cancelled_manga_studio_task)
    }

    fun setMangaCloneHandoff(target: MangaCloneHandoffTarget) {
        _pendingMangaCloneTarget.value = target
    }

    fun clearMangaCloneHandoff() {
        _pendingMangaCloneTarget.value = null
    }

    fun auditionVoiceDescriptor(voice: VoiceDescriptor) {
        auditionText(overrideVoice = voice)
    }

    fun auditionMangaCharacter(character: MangaCharacterProfile) {
        val voices = allAvailableVoices(includeMangaClones = true)
        val resolved = mangaDubManager.resolveSynthesisProfileForCharacter(
            baseProfile = repository.currentProfile,
            character = character,
            availableVoices = voices
        )
        val sampleLine = MangaTextBender.prepareSingleBubbleSpeechText(
            "Listen closely! This is ${character.name} checking in for manga dub pre-production."
        )
        viewModelScope.launch(Dispatchers.IO) {
            val out = backendRouter.synthesizeSpeechChunk(
                chunk = PurrChunk.Speech(
                    text = sampleLine,
                    role = SegmentRole.DIALOGUE,
                    targetVoiceId = resolved.primaryVoiceId,
                    speakingRate = resolved.baseSpeed,
                    pitch = resolved.basePitch,
                    volumeGain = 1.0f,
                    sentiment = SentimentResult(),
                    singleChunkOnly = true
                ),
                profile = resolved
            )
            if (out.pcmFloat24k.isNotEmpty()) {
                val conditioned = PurrDspProcessor.conditionDubClipOnset(out.pcmFloat24k, PurrDspProcessor.SAMPLE_RATE_HZ)
                val tempWav = File(app.cacheDir, "manga_char_audition.wav")
                val pcm = PurrDspProcessor.float32ToPcm16Le(conditioned)
                writePcm16MonoWav(tempWav, pcm, pcm.size, PurrDspProcessor.SAMPLE_RATE_HZ)
                playWavFileInternal(tempWav, "[MANGA] ${character.name}", out.engineSummary)
            } else {
                showToast(R.string.toast_no_voice_engine_produced_audio, character.name)
            }
        }
    }

    private fun sanitizeFileBasename(rawTitle: String, fallback: String): String = rawTitle.trim()
        .ifEmpty { fallback }
        .replace(Regex("[^a-zA-Z0-9._-]+"), "_")
        .trim('_')
        .ifEmpty { fallback }
        .take(36)

    private fun copyWavToPublicDownloads(wavFile: File, fileName: String): String =
        copyFileToPublicDownloads(wavFile, fileName, "audio/wav")

    private fun copyFileToPublicDownloads(sourceFile: File, fileName: String, mimeType: String): String {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, mimeType)
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/PURR-TTS")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = app.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { out ->
                        FileInputStream(sourceFile).use { input -> input.copyTo(out) }
                    }
                    values.clear()
                    values.put(MediaStore.Downloads.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    return@runCatching "Downloads/PURR-TTS/$fileName"
                }
            }
            @Suppress("DEPRECATION")
            val downloadsDir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                "PURR-TTS"
            ).apply { mkdirs() }
            val dest = File(downloadsDir, fileName)
            sourceFile.copyTo(dest, overwrite = true)
            "Downloads/PURR-TTS/$fileName"
        }.getOrElse { "" }
    }

    private fun createSyntheticPlaceholderRefWav(label: String): String {
        val outDir = File(app.filesDir, "cloned_refs").apply { mkdirs() }
        val file = File(outDir, "seed_${label.hashCode()}.wav")
        if (!file.exists()) {
            val pcm = ByteArray(24000 * 2)
            writePcm16MonoWav(file, pcm, pcm.size, 24000)
        }
        return file.absolutePath
    }

    private fun writePcm16MonoWav(file: File, pcmData: ByteArray, dataLength: Int, sampleRate: Int) {
        FileOutputStream(file).use { fos ->
            val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
            header.put("RIFF".toByteArray(Charsets.US_ASCII))
            header.putInt(36 + dataLength)
            header.put("WAVE".toByteArray(Charsets.US_ASCII))
            header.put("fmt ".toByteArray(Charsets.US_ASCII))
            header.putInt(16)
            header.putShort(1.toShort())
            header.putShort(1.toShort())
            header.putInt(sampleRate)
            header.putInt(sampleRate * 2)
            header.putShort(2.toShort())
            header.putShort(16.toShort())
            header.put("data".toByteArray(Charsets.US_ASCII))
            header.putInt(dataLength)
            fos.write(header.array())
            fos.write(pcmData, 0, dataLength)
        }
    }
}
