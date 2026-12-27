package com.projectmika.purrtts.core.purr

import android.content.Context
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * ✨ MIKA'S PURR PROFILE, CARTRIDGE BUS & VOICE REPOSITORY ✨
 * Thread-safe JSON persistence backed by `filesDir/purr_forge_state.json`.
 * Tracks active vibe presets, slotted ROM cartridges, discovered device OS voices, and cloned voices.
 */
class PurrProfileRepository(filesDir: File) {

    constructor(context: Context) : this(context.filesDir)

    private val stateFile = File(filesDir, "purr_forge_state.json")
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    // ✨ INIT-ORDER LAW: these legacy JSON keys are read by migrateLegacyEnhancerFlags(), which
    // runs DURING construction (`_state` below initializes via loadInitialState()). Kotlin
    // initializes properties in DECLARATION ORDER — declared after `_state`, this set was still
    // null when the migration read it: NPE inside runCatching → migration silently no-oped →
    // every flag fell back to its data-class default (caught by PurrProfileRepositoryMigrationTest
    // in the v1.8.3 CI run). It MUST stay declared before `_state`.
    private val legacyProfileKeys = setOf(
        "enableSlangAndHonorifics",
        "slangDuringNeuralPure",
        "qwen3GpuOffload"
    )

    private val _discoveredSystemVoices = MutableStateFlow<List<VoiceDescriptor>>(emptyList())
    val discoveredSystemVoices: StateFlow<List<VoiceDescriptor>> = _discoveredSystemVoices.asStateFlow()

    private val _state = MutableStateFlow(loadInitialState())
    val state: StateFlow<PurrForgeState> = _state.asStateFlow()

    val currentProfile: PurrProfile
        get() {
            val s = _state.value
            return s.profiles.firstOrNull { it.id == s.activeProfileId } ?: s.profiles.first()
        }

    // PROFILE ENGINE SNAPSHOT (v2.9.3): returns true when the selected voice-setup profile's
    // engine cartridge had to be re-slotted into the bay (installed but ejected) so the UI can
    // say so out loud instead of leaving the user to wonder why the engine never switched.
    fun selectProfile(profileId: String): Boolean {
        var reSlottedEngine = false
        updateState { s ->
            if (s.profiles.any { it.id == profileId }) {
                // ✨ VOICE-SETUP SNAPSHOTS (v2.9.0): a profile saved with INCLUDE VOICES
                // restores its OWN stored engine + primary/dialogue voices + dual-split setup " + DASH +
                // that is the whole point of saving a split-voice setup. Built-in vibe presets keep
                // the legacy carry-over behavior below so a vibe swap never yanks the engine away.
                val target = s.profiles.first { it.id == profileId }
                if (target.carriesVoiceSetup) {
                    // PROFILE ENGINE SNAPSHOT (v2.9.3): selecting a saved profile must actually
                    // SWITCH to the saved engine. The bay is global hardware state; the profile
                    // is the setup. Re-slot the snapshot's engine cartridge when the model is
                    // installed but ejected, and re-light the snapshot's LiteRT lane chips, so
                    // the saved engine (not the bay's current mood) drives synthesis. Missing
                    // downloads stay fail-loud via the restore toast, never auto-healed.
                    var nextSlotted = s.slottedCartridges
                    var nextSubs = s.enabledSubCartridges
                    val engineId = target.selectedCartridgeId
                    val engineSpec = PurrDefaultPresets.modelCatalog().firstOrNull { it.id == engineId }
                    val engineInstalled = s.modelStates[engineId]?.state == DownloadState.INSTALLED
                    when {
                        engineSpec == null -> Unit
                        engineSpec.isSubCartridge -> {
                            if (engineInstalled && engineId !in nextSubs) {
                                nextSubs = nextSubs + engineId
                                reSlottedEngine = true
                            }
                            val parentId = engineSpec.parentCartridgeId
                            if (!parentId.isNullOrBlank() &&
                                s.modelStates[parentId]?.state == DownloadState.INSTALLED &&
                                parentId !in nextSlotted
                            ) {
                                nextSlotted = nextSlotted + parentId
                                reSlottedEngine = true
                            }
                        }
                        else -> if (engineInstalled && engineId !in nextSlotted) {
                            nextSlotted = nextSlotted + engineId
                            reSlottedEngine = true
                        }
                    }
                    if (target.prefersLitertGpu == true &&
                        s.modelStates["rom_kokoro_litert"]?.state == DownloadState.INSTALLED &&
                        "rom_kokoro_litert" !in nextSubs
                    ) {
                        nextSubs = nextSubs + "rom_kokoro_litert"
                    }
                    if (target.prefersNpuG2p == true &&
                        s.modelStates["rom_kokoro_npu_g2p"]?.state == DownloadState.INSTALLED &&
                        "rom_kokoro_npu_g2p" !in nextSubs
                    ) {
                        nextSubs = nextSubs + "rom_kokoro_npu_g2p"
                    }
                    s.copy(
                        activeProfileId = profileId,
                        slottedCartridges = nextSlotted,
                        enabledSubCartridges = nextSubs
                    )
                } else {
                    // Preserve user's selected engine/voice choice when switching PURR vibe presets
                    val prev = s.profiles.firstOrNull { it.id == s.activeProfileId }
                    val updatedProfiles = if (prev != null) {
                        s.profiles.map { p ->
                            if (p.id == profileId) {
                                p.copy(
                                    selectedCartridgeId = prev.selectedCartridgeId,
                                    preferredBackend = prev.preferredBackend,
                                    sherpaFamily = prev.sherpaFamily,
                                    primaryVoiceId = prev.primaryVoiceId,
                                    dialogueVoiceId = prev.dialogueVoiceId,
                                    enableDualVoiceSplit = prev.enableDualVoiceSplit
                                )
                            } else {
                                p
                            }
                        }
                    } else {
                        s.profiles
                    }
                    s.copy(activeProfileId = profileId, profiles = updatedProfiles)
                }
            } else {
                s
            }
        }
        return reSlottedEngine
    }

    fun updateActiveProfile(transform: (PurrProfile) -> PurrProfile) {
        updateState { s ->
            val updatedProfiles = s.profiles.map { profile ->
                if (profile.id == s.activeProfileId) transform(profile) else profile
            }
            s.copy(profiles = updatedProfiles)
        }
    }

    // ✨ PERSISTED CARTRIDGE BAY & THEME CONTROLS (v1.8.6)
    fun setCatalogSortMode(mode: CartridgeSortMode) {
        updateState { s -> s.copy(catalogSortMode = mode) }
    }

    fun setCatalogFilterMode(mode: CartridgeFilterMode) {
        updateState { s -> s.copy(catalogFilterMode = mode) }
    }

    // ✨ LANG FILTER (v2.13.02): persisted bay language filter ("ALL" or ISO 639 prefix).
    fun setCatalogLanguageFilter(tag: String) {
        updateState { s -> s.copy(catalogLanguageFilter = tag) }
    }

    fun updateThemeConfig(transform: (PurrThemeConfig) -> PurrThemeConfig) {
        updateState { s -> s.copy(themeConfig = transform(s.themeConfig)) }
    }

    // ✨ SMART HARDWARE OFFLOAD (v1.8.5): experimental device-level toggle — auto-selects
    // Adreno OpenCL, Hexagon NPU / NNAPI FP16, or XNNPACK per SoC with safe CPU fallback.
    fun setSmartHardwareOffload(enabled: Boolean) {
        updateState { s -> s.copy(smartHardwareOffload = enabled) }
    }

    // ✨ HARDWARE OFFLOAD (v1.8.3): global device-level accelerator state (Settings ▸
    // HARDWARE_OFFLOAD). Deliberately NOT per-vibe-preset — hardware doesn't change when you
    // switch personas; the Qwen3 engine re-mounts on the next synthesis after a flip.
    fun setQwen3GpuOffload(enabled: Boolean) {
        updateState { s -> s.copy(qwen3GpuOffload = enabled) }
    }

    fun updateVramResidency(transform: (VramResidencyConfig) -> VramResidencyConfig) {
        updateState { s -> s.copy(vramResidency = transform(s.vramResidency)) }
    }

    /**
     * PROFILE ENGINE SNAPSHOT (v2.9.3): materialize the LiteRT lane the user is actually on
     * into a voice-setup snapshot. An explicit pin on the source profile wins (the active
     * custom live-tracks the bay); otherwise the bay chip state + experimental smart offload
     * is captured as saved INTENT. The router's hard readiness gates still decide what runs.
     */
    private fun snapshotLanePrefs(source: PurrProfile, state: PurrForgeState): Pair<Boolean, Boolean> = Pair(
        source.prefersNpuG2p
            ?: ("rom_kokoro_npu_g2p" in state.enabledSubCartridges || state.smartHardwareOffload),
        source.prefersLitertGpu
            ?: ("rom_kokoro_litert" in state.enabledSubCartridges || state.smartHardwareOffload)
    )

    /**
     * ✨ v2.9.1 LOCK-IN LAW: saving under an existing CUSTOM profile name UPDATES that
     * profile in place (stable id, no duplicates) — "lock in what I have right now".
     * Returns true when a NEW profile was created, false when an existing one was updated.
     */
    fun saveAsNewProfile(name: String, includeVoiceSetup: Boolean = true): Boolean {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return false
        val newId = "custom_${cleanName.lowercase().replace(Regex("[^a-z0-9]+"), "_")}_${System.currentTimeMillis() % 10000}"
        var created = true
        updateState { s ->
            val existing = s.profiles.firstOrNull {
                it.badgeTag == "CUSTOM" && it.name.equals(cleanName, ignoreCase = true)
            }
            // PROFILE ENGINE SNAPSHOT (v2.9.3): a voice-setup save pins the LiteRT lane the
            // user is ACTUALLY on right now; vibe-only saves keep AUTO (null).
            val lanePrefs: Pair<Boolean?, Boolean?> = if (includeVoiceSetup) {
                snapshotLanePrefs(currentProfile, s)
            } else {
                null to null
            }
            if (existing != null) {
                created = false
                val merged = currentProfile.copy(
                    prefersNpuG2p = lanePrefs.first,
                    prefersLitertGpu = lanePrefs.second,
                    id = existing.id,
                    name = existing.name,
                    badgeTag = existing.badgeTag,
                    summary = if (includeVoiceSetup) {
                        "User-saved PURR voice profile (engine + voices + split setup)"
                    } else {
                        "User-saved PURR profile"
                    },
                    carriesVoiceSetup = includeVoiceSetup
                )
                s.copy(
                    activeProfileId = existing.id,
                    profiles = s.profiles.map { if (it.id == existing.id) merged else it }
                )
            } else {
                val clone = currentProfile.copy(
                    prefersNpuG2p = lanePrefs.first,
                    prefersLitertGpu = lanePrefs.second,
                    id = newId,
                    name = cleanName,
                    badgeTag = "CUSTOM",
                    summary = if (includeVoiceSetup) {
                        "User-saved PURR voice profile (engine + voices + split setup)"
                    } else {
                        "User-saved PURR profile"
                    },
                    carriesVoiceSetup = includeVoiceSetup
                )
                s.copy(
                    activeProfileId = newId,
                    profiles = s.profiles + clone
                )
            }
        }
        return created
    }

    /**
     * ✨ v2.9.1 LOCK-IN LAW: pushes the CURRENT active setup (the entire PurrProfile)
     * into an existing CUSTOM profile — configure anywhere, tap UPDATE, it is locked.
     * The active profile stays active; a custom that is ALREADY active live-tracks every edit and
     * needs no snapshot. Built-in vibe presets are refused (curated defaults, not user data).
     */
    fun updateProfileSnapshot(profileId: String): Boolean {
        var updated = false
        updateState { s ->
            val target = s.profiles.firstOrNull { it.id == profileId } ?: return@updateState s
            if (target.badgeTag != "CUSTOM") return@updateState s
            if (profileId == s.activeProfileId) return@updateState s
            val current = s.profiles.firstOrNull { it.id == s.activeProfileId } ?: return@updateState s
            // PROFILE ENGINE SNAPSHOT (v2.9.3): UPDATE locks in the current lane too.
            val lanePrefs = snapshotLanePrefs(current, s)
            val snapshot = current.copy(
                prefersNpuG2p = lanePrefs.first,
                prefersLitertGpu = lanePrefs.second,
                id = target.id,
                name = target.name,
                badgeTag = target.badgeTag,
                summary = "User-saved PURR voice profile (engine + voices + split setup)",
                carriesVoiceSetup = true
            )
            updated = true
            s.copy(profiles = s.profiles.map { if (it.id == profileId) snapshot else it })
        }
        return updated
    }

    /**
     * ✨ v2.9.1 OS ECHO MEMO: records the default voice name handed to the framework so
     * a stale cached echo can never override a saved profile's narrator voice (PurrVoiceEchoGuard).
     */
    fun noteDefaultVoiceIssued(voiceId: String) {
        if (voiceId.isBlank()) return
        updateState { s ->
            if (s.lastIssuedDefaultVoiceName == voiceId) s else s.copy(lastIssuedDefaultVoiceName = voiceId)
        }
    }

    /**
     * ✨ v2.9.1: stored voice ids that are NOT currently available — lets the UI
     * fail LOUD on restore instead of letting a silent healer rewrite the snapshot.
     * OS/system and LAN-proxy pseudo-voices are always available.
     */
    fun unavailableVoiceIds(profile: PurrProfile): List<String> {
        val available = allAvailableVoices().map { it.id }.toSet()
        fun missing(id: String): Boolean =
            id.isNotBlank() &&
                !id.startsWith("core_os") &&
                !id.startsWith("proxy_") &&
                id !in available
        return listOf(profile.primaryVoiceId, profile.dialogueVoiceId).filter(::missing)
    }

    // ✨ MIKA'S FAVORITE VOICES (v2.9.0): GLOBAL heart set — survives vibe swaps " + DASH +
    // rendered as the pinned gold section on top of every voice dropdown tray.
    fun toggleFavoriteVoice(voiceId: String) {
        if (voiceId.isBlank()) return
        updateState { s ->
            val next = if (voiceId in s.favoriteVoiceIds) s.favoriteVoiceIds - voiceId else s.favoriteVoiceIds + voiceId
            s.copy(favoriteVoiceIds = next)
        }
    }

    // ✨ v2.9.0: user-saved profiles are deletable; built-in vibe presets are protected " + DASH +
    // the state is never left profileless, and deleting the active profile falls back to the first.
    fun deleteProfile(profileId: String): Boolean {
        var removed = false
        updateState { s ->
            val target = s.profiles.firstOrNull { it.id == profileId } ?: return@updateState s
            if (target.badgeTag != "CUSTOM") return@updateState s
            val remaining = s.profiles.filterNot { it.id == profileId }
            if (remaining.isEmpty()) return@updateState s
            removed = true
            val nextActive = if (s.activeProfileId == profileId) remaining.first().id else s.activeProfileId
            s.copy(profiles = remaining, activeProfileId = nextActive)
        }
        return removed
    }

    // ✨ ENHANCEMENTS MASTER BYPASS (v2.9.0): one global flag, two gates (PurrTtsService
    // text bender + TtsBackendRouter DSP rack). Toggling is instant — the next utterance is raw.
    fun setEnhancementsMasterBypass(enabled: Boolean) {
        updateState { s ->
            if (s.enhancementsMasterBypass == enabled) s else s.copy(enhancementsMasterBypass = enabled)
        }
    }

    fun setCartridgeSlotted(cartridgeId: String, slotted: Boolean) {
        updateState { s ->
            val nextSlotted = if (slotted) s.slottedCartridges + cartridgeId else s.slottedCartridges - cartridgeId
            val ttsCatalogIds = PurrDefaultPresets.modelCatalog()
                .filter { !it.isSubCartridge && (it.category == CartridgeCategory.TTS || (it.category == CartridgeCategory.CLONING && !it.isBuiltInOsCartridge)) }
                .map { it.id }
                .toSet()
            val fallbackCart = nextSlotted.firstOrNull { it in ttsCatalogIds }
            val fallbackSpec = fallbackCart?.let { id ->
                PurrDefaultPresets.modelCatalog().firstOrNull { it.id == id }
            }
            val availableVoices = computeAvailableVoices(
                s.copy(slottedCartridges = nextSlotted)
            )
            val fallbackVoice = if (fallbackCart != null) {
                availableVoices.firstOrNull {
                    it.cartridgeId == fallbackCart
                } ?: PurrDefaultPresets.builtInVoices().firstOrNull { it.cartridgeId == fallbackCart }
            } else {
                null
            }
            val nextProfiles = s.profiles.map { p ->
                // ✨ v2.9.1 LOCK-IN LAW: saved voice-setup profiles are immune to engine
                // slot/eject healing — the snapshot keeps its engine even while ejected (the
                // router fails soft to CORE_OS until it is re-slotted).
                if (p.carriesVoiceSetup) return@map p
                val needsSwitchOnEject = !slotted && p.selectedCartridgeId == cartridgeId
                val resolvedFallback = if (needsSwitchOnEject) fallbackCart else null
                val needsSubHeal = slotted && p.selectedCartridgeId == cartridgeId &&
                    availableVoices.none { it.id == p.primaryVoiceId }
                if (resolvedFallback != null) {
                    val nextPrimary = fallbackVoice?.id ?: p.primaryVoiceId
                    val voicesForFallback = availableVoices.filter { it.cartridgeId == resolvedFallback }
                    p.copy(
                        selectedCartridgeId = resolvedFallback,
                        preferredBackend = fallbackVoice?.engine ?: fallbackSpec?.backend ?: p.preferredBackend,
                        sherpaFamily = fallbackVoice?.sherpaFamily ?: fallbackSpec?.sherpaFamily ?: p.sherpaFamily,
                        primaryVoiceId = nextPrimary,
                        dialogueVoiceId = pickDialogueVoiceForCartridge(voicesForFallback, nextPrimary, p.dialogueVoiceId)
                    )
                } else if (needsSubHeal) {
                    val healed = availableVoices.firstOrNull { it.cartridgeId == cartridgeId }
                    if (healed != null) {
                        val voicesForCart = availableVoices.filter { it.cartridgeId == cartridgeId }
                        p.copy(
                            preferredBackend = healed.engine,
                            sherpaFamily = healed.sherpaFamily ?: p.sherpaFamily,
                            primaryVoiceId = healed.id,
                            dialogueVoiceId = pickDialogueVoiceForCartridge(voicesForCart, healed.id, p.dialogueVoiceId)
                        )
                    } else p
                } else {
                    p
                }
            }
            s.copy(slottedCartridges = nextSlotted, profiles = nextProfiles)
        }
    }

    fun isCartridgeSlotted(cartridgeId: String): Boolean =
        cartridgeId == "proxy_lan" || cartridgeId in _state.value.slottedCartridges

    fun isPurrEngineModuleActive(): Boolean = isCartridgeSlotted("tool_purr_engine")

    fun isDspModuleActive(): Boolean = isCartridgeSlotted("tool_dsp_rack")

    fun isSymbolShieldModuleActive(): Boolean = isCartridgeSlotted("tool_symbol_shield")

    fun isCloneStudioModuleActive(): Boolean = isCartridgeSlotted("tool_clone_studio")

    fun isAudioExporterModuleActive(): Boolean = isCartridgeSlotted("tool_audio_exporter")

    fun isVoiceDesignModuleActive(): Boolean = isCartridgeSlotted("tool_voice_design")

    fun isAudiobookConstructorModuleActive(): Boolean = isCartridgeSlotted("tool_audiobook_constructor")

    fun isScriptStudioModuleActive(): Boolean = isCartridgeSlotted("tool_script_studio")

    fun isVoiceBenchmarkModuleActive(): Boolean = isCartridgeSlotted("tool_voice_benchmark")

    fun isSrtBatchModuleActive(): Boolean = isCartridgeSlotted("tool_srt_batch_studio")

    fun isMangaDubStudioModuleActive(): Boolean = isCartridgeSlotted("tool_manga_dub_studio")

    fun isOpenAiVisionModuleActive(): Boolean = isCartridgeSlotted("tool_openai_vision_api")

    fun isVramResidencyModuleActive(): Boolean = isCartridgeSlotted(VramResidencyPolicy.TOOL_ID)

    fun selectEngineCartridge(cartridgeId: String) {
        val spec = PurrDefaultPresets.modelCatalog().firstOrNull { it.id == cartridgeId }
        val normalizedId = if (cartridgeId == "core_os") "rom_core_os" else cartridgeId
        val voicesForCart = allAvailableVoices(includeMangaClones = false).filter { it.cartridgeId == normalizedId }
        val defaultVoice = voicesForCart.firstOrNull()

        updateActiveProfile { p ->
            when (normalizedId) {
                "rom_core_os" -> {
                    val nextPrimary = voicesForCart.firstOrNull { it.id == p.primaryVoiceId }?.id
                        ?: defaultVoice?.id
                        ?: "core_os_auto"
                    val nextDialogue = pickDialogueVoiceForCartridge(voicesForCart, nextPrimary, p.dialogueVoiceId)
                    p.copy(
                        selectedCartridgeId = "rom_core_os",
                        preferredBackend = BackendType.CORE_OS,
                        primaryVoiceId = nextPrimary,
                        dialogueVoiceId = nextDialogue
                    )
                }
                "proxy_lan" -> p.copy(
                    selectedCartridgeId = "proxy_lan",
                    preferredBackend = BackendType.EXTERNAL_PROXY,
                    primaryVoiceId = "proxy_openai_endpoint",
                    dialogueVoiceId = "proxy_openai_endpoint"
                )
                else -> {
                    val chosen = voicesForCart.firstOrNull { it.id == p.primaryVoiceId } ?: defaultVoice
                    val nextPrimary = chosen?.id ?: p.primaryVoiceId
                    val nextDialogue = pickDialogueVoiceForCartridge(voicesForCart, nextPrimary, p.dialogueVoiceId)
                    p.copy(
                        selectedCartridgeId = normalizedId,
                        preferredBackend = chosen?.engine ?: spec?.backend ?: BackendType.SHERPA_ONNX,
                        sherpaFamily = chosen?.sherpaFamily ?: spec?.sherpaFamily ?: p.sherpaFamily,
                        primaryVoiceId = nextPrimary,
                        dialogueVoiceId = nextDialogue
                    )
                }
            }
        }
    }

    /** ✨ ACADEMY (v1.5.0): persist the last-seen tutorial content version after finish/dismiss. */
    fun markTutorialSeen(version: Int) {
        updateState { s ->
            if (s.seenTutorialVersion >= version) s else s.copy(seenTutorialVersion = version)
        }
    }

    /**
     * MIKA'S OWN VOICE (v2.10.0) - Capability-vs-Activation law: registering the bundled
     * shipped clones grants CAPABILITY only. It never slots/enables engine cartridges,
     * never touches the active profile, and never disturbs the user's Qwen bay state.
     * Idempotent: a shipped clone deleted by the user is re-registered on the next boot.
     */
    fun ensureShippedClones(voices: List<ClonedVoiceProfile>) {
        val existing = _state.value.clonedVoices.map { it.id }.toSet()
        val missing = voices.filter { it.id !in existing }
        if (missing.isEmpty()) return
        updateState { s -> s.copy(clonedVoices = s.clonedVoices + missing) }
    }

    fun updateDiscoveredSystemVoices(voices: List<VoiceDescriptor>) {
        _discoveredSystemVoices.value = voices
    }

    fun toggleVoiceWhitelist(voiceId: String, whitelisted: Boolean) {
        updateActiveProfile { profile ->
            val newWhite = if (whitelisted) profile.whitelist + voiceId else profile.whitelist - voiceId
            val newBlack = if (whitelisted) profile.blacklist - voiceId else profile.blacklist
            profile.copy(whitelist = newWhite, blacklist = newBlack)
        }
    }

    fun toggleVoiceBlacklist(voiceId: String, blacklisted: Boolean) {
        updateActiveProfile { profile ->
            val newBlack = if (blacklisted) profile.blacklist + voiceId else profile.blacklist - voiceId
            val newWhite = if (blacklisted) profile.whitelist - voiceId else profile.whitelist
            profile.copy(whitelist = newWhite, blacklist = newBlack)
        }
    }

    fun bulkSetWhitelist(voiceIds: Collection<String>, whitelisted: Boolean) {
        updateActiveProfile { profile ->
            val idSet = voiceIds.toSet()
            if (whitelisted) {
                profile.copy(whitelist = profile.whitelist + idSet, blacklist = profile.blacklist - idSet)
            } else {
                profile.copy(whitelist = profile.whitelist - idSet, blacklist = profile.blacklist + idSet)
            }
        }
    }

    fun toggleCustomVoiceTag(voiceId: String, tag: String) {
        updateActiveProfile { profile ->
            val existing = profile.customVoiceTags[voiceId].orEmpty()
            val updated = if (tag in existing) existing - tag else existing + tag
            val nextMap = profile.customVoiceTags.toMutableMap()
            if (updated.isEmpty()) nextMap.remove(voiceId) else nextMap[voiceId] = updated
            profile.copy(customVoiceTags = nextMap)
        }
    }

    fun addOrUpdatePhoneticRule(rule: PhoneticRule) {
        updateState { s ->
            val filtered = s.customPhoneticRules.filterNot { it.id == rule.id }
            s.copy(customPhoneticRules = listOf(rule) + filtered)
        }
    }

    fun togglePhoneticRule(ruleId: String) {
        updateState { s ->
            s.copy(
                customPhoneticRules = s.customPhoneticRules.map {
                    if (it.id == ruleId) it.copy(enabled = !it.enabled) else it
                }
            )
        }
    }

    fun deletePhoneticRule(ruleId: String) {
        updateState { s ->
            s.copy(customPhoneticRules = s.customPhoneticRules.filterNot { it.id == ruleId })
        }
    }

    private fun resolveCloneTargetCartridge(engineId: String): String =
        PurrCloneEngineMap.targetCartridge(engineId)

    fun registerClonedVoice(voice: ClonedVoiceProfile) {
        val engineId = voice.resolvedCloneEngineId
        val targetCart = resolveCloneTargetCartridge(engineId)
        val targetBackend = PurrCloneEngineMap.targetBackend(engineId)
        updateState { s ->
            val updatedClones = s.clonedVoices.filterNot { it.id == voice.id } + voice
            val requiredSub = PurrCloneEngineMap.requiredSubCartridge(engineId)
            val nextEnabledSubs = if (requiredSub != null) {
                s.enabledSubCartridges + requiredSub
            } else {
                s.enabledSubCartridges
            }
            val nextSlotted = s.slottedCartridges + targetCart
            val targetVoices = computeAvailableVoices(
                s.copy(
                    clonedVoices = updatedClones,
                    slottedCartridges = nextSlotted,
                    enabledSubCartridges = nextEnabledSubs
                ),
                includeMangaClones = false
            ).filter { it.cartridgeId == targetCart }
            val updatedProfiles = s.profiles.map { p ->
                if (p.id == s.activeProfileId) {
                    p.copy(
                        selectedCartridgeId = targetCart,
                        primaryVoiceId = voice.id,
                        dialogueVoiceId = pickDialogueVoiceForCartridge(targetVoices, voice.id, p.dialogueVoiceId),
                        preferredBackend = targetBackend,
                        sherpaFamily = voice.family
                    )
                } else {
                    p
                }
            }
            s.copy(
                clonedVoices = updatedClones,
                profiles = updatedProfiles,
                slottedCartridges = nextSlotted,
                enabledSubCartridges = nextEnabledSubs
            )
        }
    }

    /**
     * Registers or updates a cloned voice profile in the background without disturbing
     * the user's currently selected Tab 1 speaking profile or voice.
     * Manga-only clones never auto-slot cloning cartridges into the global TTS rack.
     */
    fun upsertBackgroundClonedVoice(voice: ClonedVoiceProfile) {
        val engineId = voice.resolvedCloneEngineId
        val targetCart = resolveCloneTargetCartridge(engineId)
        updateState { s ->
            val updatedClones = s.clonedVoices.filterNot { it.id == voice.id } + voice
            val nextEnabledSubs = if (!voice.isMangaOnly) {
                val requiredSub = PurrCloneEngineMap.requiredSubCartridge(engineId)
                if (requiredSub != null) s.enabledSubCartridges + requiredSub else s.enabledSubCartridges
            } else {
                s.enabledSubCartridges
            }
            val nextSlotted = if (voice.isMangaOnly) {
                s.slottedCartridges
            } else {
                s.slottedCartridges + targetCart
            }
            s.copy(
                clonedVoices = updatedClones,
                slottedCartridges = nextSlotted,
                enabledSubCartridges = nextEnabledSubs
            )
        }
    }

    fun removeClonedVoice(voiceId: String) {
        updateState { s ->
            s.copy(clonedVoices = s.clonedVoices.filterNot { it.id == voiceId })
        }
    }

    fun registerExportedAudio(entry: ExportedAudioFile) {
        updateState { s ->
            val filtered = s.exportedAudioFiles.filterNot { it.id == entry.id }
            s.copy(exportedAudioFiles = (listOf(entry) + filtered).take(40))
        }
    }

    fun removeExportedAudio(entryId: String) {
        updateState { s ->
            s.copy(exportedAudioFiles = s.exportedAudioFiles.filterNot { it.id == entryId })
        }
    }

    fun saveVoiceDesign(design: SavedVoiceDesign) {
        updateState { s ->
            val filtered = s.savedVoiceDesigns.filterNot { it.id == design.id }
            s.copy(savedVoiceDesigns = (listOf(design) + filtered).take(40))
        }
    }

    fun deleteVoiceDesign(designId: String) {
        updateState { s ->
            s.copy(savedVoiceDesigns = s.savedVoiceDesigns.filterNot { it.id == designId })
        }
    }

    fun upsertOpenAiVisionEngine(engine: SavedOpenAiVisionEngine) {
        updateState { s ->
            val existingIdx = s.savedOpenAiVisionEngines.indexOfFirst { it.id == engine.id }
            val updated = if (existingIdx >= 0) {
                s.savedOpenAiVisionEngines.mapIndexed { idx, cur -> if (idx == existingIdx) engine else cur }
            } else {
                listOf(engine) + s.savedOpenAiVisionEngines
            }.take(40)
            s.copy(savedOpenAiVisionEngines = updated)
        }
    }

    fun deleteOpenAiVisionEngine(engineId: String) {
        updateState { s ->
            s.copy(savedOpenAiVisionEngines = s.savedOpenAiVisionEngines.filterNot { it.id == engineId })
        }
    }

    fun setSubCartridgeEnabled(subSpecId: String, enabled: Boolean) {
        updateState { s ->
            val nextEnabled = if (enabled) s.enabledSubCartridges + subSpecId else s.enabledSubCartridges - subSpecId
            // PROFILE ENGINE SNAPSHOT (v2.9.3): the LiteRT lane chips ARE engine selection for
            // Kokoro voices. While a saved voice-setup profile is active, a chip toggle
            // live-tracks into that profile's snapshot (the active custom live-tracks every
            // edit, v2.9.1 law) so the bay and the saved engine can never disagree. Built-in
            // vibe presets stay AUTO (null) and keep following the bay byte-for-byte.
            // Install-time auto-enables (updateModelState) deliberately do NOT mirror:
            // downloading hardware must never rewrite a saved setup.
            val activeCarriesSetup = s.profiles.firstOrNull { it.id == s.activeProfileId }?.carriesVoiceSetup == true
            val isLaneChip = subSpecId == "rom_kokoro_npu_g2p" || subSpecId == "rom_kokoro_litert"
            val nextProfiles = if (activeCarriesSetup && isLaneChip) {
                s.profiles.map { p ->
                    if (p.id == s.activeProfileId) {
                        when (subSpecId) {
                            "rom_kokoro_npu_g2p" -> p.copy(prefersNpuG2p = enabled)
                            else -> p.copy(prefersLitertGpu = enabled)
                        }
                    } else {
                        p
                    }
                }
            } else {
                s.profiles
            }
            s.copy(enabledSubCartridges = nextEnabled, profiles = nextProfiles)
        }
    }

    fun isSubCartridgeEnabled(subSpecId: String): Boolean =
        subSpecId in _state.value.enabledSubCartridges &&
            _state.value.modelStates[subSpecId]?.state == DownloadState.INSTALLED

    fun updateModelState(specId: String, bundleState: ModelBundleState) {
        val spec = PurrDefaultPresets.modelCatalog().firstOrNull { it.id == specId }
        val isSub = spec?.isSubCartridge == true
        updateState { s ->
            val nextMap = s.modelStates.toMutableMap()
            nextMap[specId] = bundleState
            var nextSlotted = s.slottedCartridges
            var nextEnabledSubs = s.enabledSubCartridges

            when (bundleState.state) {
                DownloadState.INSTALLED -> {
                    if (isSub) {
                        nextEnabledSubs = nextEnabledSubs + specId
                        nextSlotted = nextSlotted - specId
                        val parentId = spec.parentCartridgeId
                        if (!parentId.isNullOrBlank()) {
                            nextSlotted = nextSlotted + parentId
                        }
                    } else {
                        nextSlotted = nextSlotted + specId
                    }
                }
                DownloadState.NOT_INSTALLED -> {
                    nextSlotted = nextSlotted - specId
                    nextEnabledSubs = nextEnabledSubs - specId
                }
                else -> Unit
            }

            val provisional = s.copy(
                modelStates = nextMap,
                slottedCartridges = nextSlotted,
                enabledSubCartridges = nextEnabledSubs
            )
            if (bundleState.state == DownloadState.INSTALLED && spec?.category == CartridgeCategory.TTS) {
                val targetHub = spec.parentCartridgeId?.takeIf { it.isNotBlank() } ?: specId
                val avail = computeAvailableVoices(provisional, includeMangaClones = false)
                val voicesForHub = avail.filter { it.cartridgeId == targetHub }
                val preferredForBundle = avail.filter { it.requiredSubCartridgeId == specId }
                    .ifEmpty { voicesForHub }
                val healedProfiles = provisional.profiles.map { p ->
                    // ✨ v2.9.1: custom voice-setup profiles never auto-heal voice fields.
                    if (p.id == provisional.activeProfileId &&
                        !p.carriesVoiceSetup &&
                        p.selectedCartridgeId == targetHub &&
                        (p.primaryVoiceId == "core_os_auto" || avail.none { it.id == p.primaryVoiceId })
                    ) {
                        val pick = preferredForBundle.firstOrNull()
                        if (pick != null) {
                            p.copy(
                                preferredBackend = pick.engine,
                                sherpaFamily = pick.sherpaFamily ?: p.sherpaFamily,
                                primaryVoiceId = pick.id,
                                dialogueVoiceId = pickDialogueVoiceForCartridge(voicesForHub, pick.id, p.dialogueVoiceId)
                            )
                        } else p
                    } else p
                }
                provisional.copy(profiles = healedProfiles)
            } else {
                provisional
            }
        }
    }

    fun userClonedVoices(): List<ClonedVoiceProfile> =
        _state.value.clonedVoices.filterNot { it.isMangaOnly }

    private fun pickDialogueVoiceForCartridge(
        voicesForCart: List<VoiceDescriptor>,
        primaryId: String,
        currentDialogueId: String
    ): String {
        if (currentDialogueId.isNotBlank() && voicesForCart.any { it.id == currentDialogueId }) {
            return currentDialogueId
        }
        return voicesForCart.firstOrNull { it.id != primaryId }?.id
            ?: voicesForCart.firstOrNull()?.id
            ?: primaryId
    }

    fun allAvailableVoices(includeMangaClones: Boolean = false): List<VoiceDescriptor> =
        computeAvailableVoices(_state.value, includeMangaClones)

    private fun computeAvailableVoices(
        state: PurrForgeState,
        includeMangaClones: Boolean = false
    ): List<VoiceDescriptor> {
        val catalog = PurrDefaultPresets.modelCatalog()
        val catalogById = catalog.associateBy { it.id }
        val addOnChipIds = setOf("rom_kokoro_npu_g2p", "rom_kokoro_litert")
        val hubCartridgesWithStandaloneSubs = setOf(
            "rom_kokoro_sherpa", "rom_piper", "rom_kitten_tts", "rom_qwen3_custom_06b",
            "rom_pocket_tts", "rom_zipvoice", "rom_inflect_v2",
            "rom_icefall_vits", "rom_coqui_vits", "rom_meta_mms",
            "rom_mimic3_neural"
        )
        val base = PurrDefaultPresets.builtInVoices().filter { v ->
            val subOk = if (v.requiredSubCartridgeId == null) {
                true
            } else {
                val reqId = v.requiredSubCartridgeId
                val installed = state.modelStates[reqId]?.state == DownloadState.INSTALLED
                val reqSpec = catalogById[reqId]
                if (reqSpec?.isSubCartridge == true) {
                    installed && reqId in state.enabledSubCartridges
                } else {
                    installed
                }
            }
            val baseHubOk = if (v.requiredSubCartridgeId != null) {
                true
            } else if (v.cartridgeId in hubCartridgesWithStandaloneSubs) {
                val baseInstalled = state.modelStates[v.cartridgeId]?.state == DownloadState.INSTALLED
                val anyStandaloneSubInstalled = catalog.any { sub ->
                    sub.parentCartridgeId == v.cartridgeId &&
                        sub.id !in addOnChipIds &&
                        state.modelStates[sub.id]?.state == DownloadState.INSTALLED
                }
                baseInstalled || !anyStandaloneSubInstalled
            } else {
                true
            }
            subOk && baseHubOk
        }
        val sysVoices = _discoveredSystemVoices.value
        val cloned = state.clonedVoices
            .filter { includeMangaClones || !it.isMangaOnly }
            // MIKA (v2.10.0): shipped voice tiers surface only when their engine is
            // installed - the voice list must never advertise a voice that cannot speak.
            .filter { c ->
                if (c.id !in PurrDefaultPresets.MIKA_SHIPPED_VOICE_IDS) {
                    true
                } else {
                    state.modelStates[c.resolvedCloneEngineId]?.state == DownloadState.INSTALLED
                }
            }
            .map { c ->
                val engineId = c.resolvedCloneEngineId
                // ✨ v2.7.2: resolve through ONE map so new engines can never drift into Pocket.
                // ✨ v2.10.2 HOME LAW: MIKA's shipped tiers belong to HER module card - without
                // this re-home the preferred-voice picker filtered them out entirely
                // (cartridgeId pointed at the Qwen hub) and the UI showed "No voices found".
                // Custom user clones of the same engines still group under the Qwen hub.
                val cartId = if (c.id in PurrDefaultPresets.MIKA_SHIPPED_VOICE_IDS) {
                    PurrDefaultPresets.MIKA_VOICE_MODULE_ID
                } else {
                    PurrCloneEngineMap.targetCartridge(engineId)
                }
                val requiredSub = PurrCloneEngineMap.requiredSubCartridge(engineId)
                val backend = PurrCloneEngineMap.targetBackend(engineId)
                val engineTag = PurrCloneEngineMap.engineLabel(engineId, c.family)
                VoiceDescriptor(
                    id = c.id,
                    displayName = "Clone ($engineTag) // ${c.displayName}",
                    engine = backend,
                    cartridgeId = cartId,
                    requiredSubCartridgeId = requiredSub,
                    sherpaFamily = c.family,
                    gender = c.gender,
                    languageCode = c.languageCode,
                    nativeTags = c.tags + listOf(c.gender.tag, "cloned"),
                    isCloned = true,
                    isMangaOnly = c.isMangaOnly
                )
            }
        return sysVoices + cloned + base
    }

    private fun updateState(block: (PurrForgeState) -> PurrForgeState) {
        synchronized(this) {
            _state.update(block)
            persistState(_state.value)
        }
    }

    // ✨ v1.8.3 THREE-WAY BENDER + GLOBAL OFFLOAD MIGRATION ✨
    // Old state files carry the combined `enableSlangAndHonorifics` bender flag, the
    // `slangDuringNeuralPure` flagship carve-out, and a per-profile `qwen3GpuOffload`. The new
    // contracts split the bender into `enableSlang` / `enableHonorifics` / `enableStutters`
    // (each seeded from the old combined flag so no preset silently changes personality) and
    // hoist the GPU offload into GLOBAL `PurrForgeState.qwen3GpuOffload` (hardware outlives
    // vibe presets). This raw-JSON pass runs BEFORE decoding: with `ignoreUnknownKeys = true`
    // the old flags would otherwise be dropped and every new flag would default to ON —
    // flipping clean-prose presets (Audiobook / Light Novel, Clean & Fast) into slang mode.
    // `slangDuringNeuralPure` has no successor: the v1.8.3 law is SLANG-ONLY survival on
    // flagship voices, so the old per-context carve-out toggle is retired. Users who had it
    // OFF (explicit full-v1.8.0 Neural Pure) START WITH SLANG OFF everywhere — their expressed
    // preference was clean speech on heavy engines, and one tap re-enables it everywhere
    // (Master's call). Everyone else seeds the Slang toggle from the old combined flag.
    private fun migrateLegacyEnhancerFlags(raw: String): String {
        return runCatching {
            val root = Json.parseToJsonElement(raw) as? JsonObject ?: return@runCatching raw
            val profilesElement = root["profiles"] as? JsonArray ?: return@runCatching raw
            var hoistedGpuOffload = false
            val migratedProfiles = profilesElement.map { element ->
                val obj = element as? JsonObject ?: return@map element
                if ((obj["qwen3GpuOffload"] as? JsonPrimitive)?.booleanOrNull == true) {
                    hoistedGpuOffload = true
                }
                val legacyCombined = (obj["enableSlangAndHonorifics"] as? JsonPrimitive)?.booleanOrNull
                val legacySlangOnFlagship = (obj["slangDuringNeuralPure"] as? JsonPrimitive)?.booleanOrNull
                // Seed order: a user who explicitly disabled the old flagship carve-out wanted
                // FULL v1.8.0 Neural Pure → they start with Slang OFF everywhere (Master's call);
                // otherwise the legacy combined flag wins; else an already-migrated value is
                // kept; else the data-class default (true) applies via explicit put.
                val legacySlang = if (legacyCombined != null && legacySlangOnFlagship == false) {
                    false
                } else {
                    legacyCombined
                        ?: (obj["enableSlang"] as? JsonPrimitive)?.booleanOrNull
                        ?: true
                }
                buildJsonObject {
                    obj.forEach { (key, value) ->
                        if (key !in legacyProfileKeys) put(key, value)
                    }
                    put("enableSlang", JsonPrimitive(legacySlang))
                    put("enableHonorifics", JsonPrimitive(legacyCombined
                        ?: (obj["enableHonorifics"] as? JsonPrimitive)?.booleanOrNull ?: true))
                    put("enableStutters", JsonPrimitive(legacyCombined
                        ?: (obj["enableStutters"] as? JsonPrimitive)?.booleanOrNull ?: true))
                }
            }
            val migrated = buildJsonObject {
                root.forEach { (key, value) ->
                    if (key != "profiles" && key != "qwen3GpuOffload") put(key, value)
                }
                put("profiles", JsonArray(migratedProfiles))
                if (hoistedGpuOffload) put("qwen3GpuOffload", JsonPrimitive(true))
            }
            migrated.toString()
        }.onFailure { throwable ->
            // ✨ LOUD-FAILURE LAW: a silently skipped migration re-defaults every new flag to
            // ON — clean-prose presets would flip into slang mode and nobody would ever know why.
            println("[PURR_REPO][MIGRATE_ERR] Legacy state migration failed; loading raw state: ${throwable.message}")
        }.getOrDefault(raw)
    }

    private fun loadInitialState(): PurrForgeState {
        if (!stateFile.exists()) return PurrForgeState()
        return runCatching {
            val decoded = json.decodeFromString<PurrForgeState>(migrateLegacyEnhancerFlags(stateFile.readText()))
            if (decoded.profiles.isEmpty()) return@runCatching PurrForgeState()
            val normalizedModelStates = decoded.modelStates.toMutableMap().apply {
                for (spec in PurrDefaultPresets.modelCatalog().filter { it.isBuiltInOsCartridge }) {
                    put(
                        spec.id,
                        ModelBundleState(
                            specId = spec.id,
                            state = DownloadState.INSTALLED,
                            sha256Verified = true,
                            localPath = spec.downloadUrl
                        )
                    )
                }
            }
            val premiumPrefixByCartridge = mapOf(
                "rom_kokoro_fp32" to "fp32_",
                "rom_kokoro_v11" to "v11_"
            )
            // ✨ v1.7.0 HUB MIGRATION + v1.8.5 CLONING CATEGORY PROMOTION:
            val legacyCartridgeToHub = mapOf(
                "rom_kokoro_fp32" to "rom_kokoro_sherpa",
                "rom_kokoro_v11" to "rom_kokoro_sherpa",
                "rom_supertonic3" to "rom_piper",
                "rom_matcha_zh_en" to "rom_piper"
            )
            val topLevelCloningIds = setOf(
                "rom_pocket_tts",
                "rom_zipvoice",
                "sub_chatterbox_turbo",
                "sub_qwen3_base_06b"
            )
            val catalogById = PurrDefaultPresets.modelCatalog().associateBy { it.id }
            val nextEnabledSubs = decoded.enabledSubCartridges.toMutableSet()
            val nextSlotted = decoded.slottedCartridges.toMutableSet()
            // Auto-slot newly introduced v1.8.0 & v1.8.6 OS modules once when upgrading.
            val isNewToolCatalogV2 = decoded.knownToolCatalogVersion < 2 ||
                ("tool_voice_design" !in decoded.modelStates && "tool_audiobook_constructor" !in decoded.modelStates)
            if (isNewToolCatalogV2) {
                nextSlotted += "tool_voice_design"
                nextSlotted += "tool_audiobook_constructor"
            }
            if (decoded.knownToolCatalogVersion < 3 || "tool_theme_engine" !in decoded.modelStates) {
                nextSlotted += "tool_theme_engine"
            }
            if (decoded.knownToolCatalogVersion < 4 || "tool_script_studio" !in decoded.modelStates) {
                nextSlotted += "tool_script_studio"
                nextSlotted += "tool_voice_benchmark"
                nextSlotted += "tool_srt_batch_studio"
            }
            if (decoded.knownToolCatalogVersion < 5 || "tool_manga_dub_studio" !in decoded.modelStates) {
                nextSlotted += "tool_manga_dub_studio"
            }
            for ((legacyId, hubId) in legacyCartridgeToHub) {
                val isLegacyTopLevel = legacyId in decoded.slottedCartridges ||
                    decoded.profiles.any { it.selectedCartridgeId == legacyId }
                if (isLegacyTopLevel && normalizedModelStates[legacyId]?.state == DownloadState.INSTALLED) {
                    nextEnabledSubs += legacyId
                    if (nextSlotted.remove(legacyId) || catalogById[legacyId]?.parentCartridgeId == hubId) {
                        nextSlotted += hubId
                    }
                }
            }
            // Promote cloning engines out of retired rom_clone_hub & rom_qwen3_custom_06b into CLONING bay once
            val migratingLegacyCloneHub = "rom_clone_hub" in decoded.slottedCartridges ||
                topLevelCloningIds.any { it in decoded.enabledSubCartridges }
            nextSlotted.remove("rom_clone_hub")
            if (migratingLegacyCloneHub) {
                for (cloningId in topLevelCloningIds) {
                    if (normalizedModelStates[cloningId]?.state == DownloadState.INSTALLED) {
                        nextSlotted += cloningId
                        nextEnabledSubs.remove(cloningId)
                    }
                }
            }
            if (normalizedModelStates["sub_pocket_fp32"]?.state == DownloadState.INSTALLED) {
                if (migratingLegacyCloneHub) nextSlotted += "rom_pocket_tts"
                nextEnabledSubs += "sub_pocket_fp32"
            }
            if (normalizedModelStates["sub_zipvoice_full"]?.state == DownloadState.INSTALLED) {
                if (migratingLegacyCloneHub) nextSlotted += "rom_zipvoice"
                nextEnabledSubs += "sub_zipvoice_full"
            }
            val clonedById = decoded.clonedVoices.associateBy { it.id }
            val provisionalForVoices = decoded.copy(
                modelStates = normalizedModelStates,
                slottedCartridges = nextSlotted,
                enabledSubCartridges = nextEnabledSubs
            )
            val nonMangaVoices = computeAvailableVoices(provisionalForVoices, includeMangaClones = false)
            val remappedProfiles = decoded.profiles.map { profile ->
                val prefix = premiumPrefixByCartridge[profile.selectedCartridgeId]
                val prefixFixed = if (prefix == null) {
                    profile
                } else {
                    val needsPrimary = !profile.primaryVoiceId.startsWith(prefix) &&
                        PurrDefaultPresets.builtInVoices().any { it.id == prefix + profile.primaryVoiceId }
                    val needsDialogue = profile.dialogueVoiceId.isNotBlank() &&
                        !profile.dialogueVoiceId.startsWith(prefix) &&
                        PurrDefaultPresets.builtInVoices().any { it.id == prefix + profile.dialogueVoiceId }
                    if (needsPrimary || needsDialogue) {
                        profile.copy(
                            primaryVoiceId = if (needsPrimary) prefix + profile.primaryVoiceId else profile.primaryVoiceId,
                            dialogueVoiceId = if (needsDialogue) prefix + profile.dialogueVoiceId else profile.dialogueVoiceId
                        )
                    } else {
                        profile
                    }
                }
                val migratedHub = legacyCartridgeToHub[prefixFixed.selectedCartridgeId]
                val hubFixed = if (migratedHub != null) {
                    prefixFixed.copy(selectedCartridgeId = migratedHub)
                } else {
                    prefixFixed
                }
                val clonedMatch = clonedById[hubFixed.primaryVoiceId]
                val cloneFixed = when {
                    clonedMatch != null && !clonedMatch.isMangaOnly -> {
                        val targetCart = when (clonedMatch.resolvedCloneEngineId) {
                            "sub_qwen3_base_06b" -> "sub_qwen3_base_06b"
                            "sub_chatterbox_turbo" -> "sub_chatterbox_turbo"
                            "rom_zipvoice", "sub_zipvoice_full" -> "rom_zipvoice"
                            else -> "rom_pocket_tts"
                        }
                        if (hubFixed.selectedCartridgeId != targetCart) hubFixed.copy(selectedCartridgeId = targetCart) else hubFixed
                    }
                    hubFixed.selectedCartridgeId == "rom_clone_hub" -> {
                        val targetCart = when {
                            hubFixed.primaryVoiceId.startsWith("chatterbox") -> "sub_chatterbox_turbo"
                            hubFixed.primaryVoiceId.startsWith("zipvoice") -> "rom_zipvoice"
                            else -> "rom_pocket_tts"
                        }
                        hubFixed.copy(selectedCartridgeId = targetCart)
                    }
                    hubFixed.selectedCartridgeId == "rom_qwen3_custom_06b" &&
                        hubFixed.primaryVoiceId == "qwen3_base_clone_default" -> {
                        hubFixed.copy(selectedCartridgeId = "sub_qwen3_base_06b")
                    }
                    else -> hubFixed
                }

                // Isolate primary & dialogue voices strictly to cloneFixed.selectedCartridgeId (and heal Manga Cast bleed)
                val cartVoices = nonMangaVoices.filter { it.cartridgeId == cloneFixed.selectedCartridgeId }
                    .ifEmpty { PurrDefaultPresets.builtInVoices().filter { it.cartridgeId == cloneFixed.selectedCartridgeId } }
                // ✨ v2.9.1 LOCK-IN LAW: a user-SAVED voice-setup profile is never silently
                // rewritten at boot. Its stored engine/voices are sacred; an unavailable pack surfaces
                // as the honest restore warning (TtsForgeViewModel) instead of silent drift.
                if (cloneFixed.carriesVoiceSetup || cartVoices.isEmpty()) {
                    cloneFixed
                } else {
                    val isCoreOsSysPrimary = cloneFixed.selectedCartridgeId == "rom_core_os" &&
                        cloneFixed.primaryVoiceId.startsWith("core_os_sys:")
                    val primaryValid = isCoreOsSysPrimary || cartVoices.any { it.id == cloneFixed.primaryVoiceId }
                    val healedPrimary = if (primaryValid) null else cartVoices.first()
                    val finalPrimaryId = healedPrimary?.id ?: cloneFixed.primaryVoiceId

                    val isCoreOsSysDialogue = cloneFixed.selectedCartridgeId == "rom_core_os" &&
                        cloneFixed.dialogueVoiceId.startsWith("core_os_sys:")
                    val finalDialogueId = if (isCoreOsSysDialogue) {
                        cloneFixed.dialogueVoiceId
                    } else {
                        pickDialogueVoiceForCartridge(cartVoices, finalPrimaryId, cloneFixed.dialogueVoiceId)
                    }

                    cloneFixed.copy(
                        primaryVoiceId = finalPrimaryId,
                        dialogueVoiceId = finalDialogueId,
                        preferredBackend = healedPrimary?.engine ?: cloneFixed.preferredBackend,
                        sherpaFamily = healedPrimary?.sherpaFamily ?: cloneFixed.sherpaFamily
                    )
                }
            }
            decoded.copy(
                modelStates = normalizedModelStates,
                profiles = remappedProfiles,
                slottedCartridges = nextSlotted,
                enabledSubCartridges = nextEnabledSubs,
                knownToolCatalogVersion = 5
            )
        }.getOrElse {
            PurrForgeState()
        }
    }

    private fun persistState(state: PurrForgeState) {
        runCatching {
            stateFile.parentFile?.mkdirs()
            stateFile.writeText(json.encodeToString(state))
        }
    }
}
