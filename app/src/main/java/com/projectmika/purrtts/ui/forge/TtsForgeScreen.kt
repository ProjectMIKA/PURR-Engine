package com.projectmika.purrtts.ui.forge

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import android.app.Activity
import android.view.WindowManager
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.projectmika.purrtts.R
import com.projectmika.purrtts.core.purr.ActionHandlingMode
import com.projectmika.purrtts.core.purr.CartridgeCategory
import com.projectmika.purrtts.core.purr.DownloadState
import com.projectmika.purrtts.core.purr.AcademyEntry
import com.projectmika.purrtts.core.purr.HardwareStatusBadge
import com.projectmika.purrtts.core.purr.ModelBundleSpec
import com.projectmika.purrtts.core.purr.PurrProfile
import com.projectmika.purrtts.core.purr.PurrUpdateGate
import com.projectmika.purrtts.core.purr.PurrForgeState
import com.projectmika.purrtts.core.purr.PurrProxyPresets
import com.projectmika.purrtts.core.purr.TUTORIAL_VERSION
import com.projectmika.purrtts.core.purr.VramResidencyPolicy
import com.projectmika.purrtts.engine.TtsBackendRouter
import androidx.compose.material3.HorizontalDivider
import com.projectmika.purrtts.ui.theme.CartridgeSlamOverlay
import com.projectmika.purrtts.ui.theme.CyberIconType
import com.projectmika.purrtts.ui.theme.ExpandableTerminalSection
import com.projectmika.purrtts.ui.theme.LiveWaveformMonitor
import com.projectmika.purrtts.ui.theme.MikaAcademyOverlay
import com.projectmika.purrtts.ui.theme.MikaSettingsSheet
import com.projectmika.purrtts.ui.theme.MikaBottomHudBar
import com.projectmika.purrtts.ui.theme.MikaColors
import com.projectmika.purrtts.ui.theme.MikaCyberIcon
import com.projectmika.purrtts.ui.theme.MikaGlowPanel
import com.projectmika.purrtts.ui.theme.MikaStatusBadge
import com.projectmika.purrtts.ui.theme.MikaTagPill
import com.projectmika.purrtts.ui.theme.MikaTerminalStage
import com.projectmika.purrtts.ui.theme.MikaVoiceDropdownSelector
import com.projectmika.purrtts.ui.theme.localizedSpecSubtitle
import com.projectmika.purrtts.ui.theme.TerminalToastBanner
import com.projectmika.purrtts.ui.theme.bringIntoViewWithIme
import kotlin.math.roundToInt

private enum class PurrTab(val title: String) {
    VOICE("VOICE"),
    MODULES("MODULES"),
    CARTRIDGE_BAY("CARTRIDGE BAY")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TtsForgeScreen(
    viewModel: TtsForgeViewModel,
    initialTabIndex: Int = 0,
    onOpenSystemTtsSettings: () -> Unit
) {
    val forgeState by viewModel.forgeState.collectAsState()
    MikaColors.applyTheme(forgeState.themeConfig)
    val discoveredSystemVoices by viewModel.discoveredSystemVoices.collectAsState()
    val telemetry by viewModel.telemetry.collectAsState()
    val residency by viewModel.residencyState.collectAsState()
    val vramSec = residency.remainingSeconds
    val toastMsg by viewModel.toastMessage.collectAsState()
    val cartridgeAnim by viewModel.cartridgeAnim.collectAsState()
    val testText by viewModel.testInputText.collectAsState()
    val isPlaying by viewModel.isPlayingPreview.collectAsState()
    val auditionProgress by viewModel.auditionProgress.collectAsState()
    val isRecordingClone by viewModel.isRecordingClone.collectAsState()
    val recordingProgress by viewModel.recordingProgress.collectAsState()
    val lastRecordedWav by viewModel.lastRecordedWavPath.collectAsState()
    val updateCheckInFlight by viewModel.updateCheckInFlight.collectAsState()
    val isMangaBusy by viewModel.isMangaBusy.collectAsState()
    val isBuildingAudiobook by viewModel.isBuildingAudiobook.collectAsState()
    val isCombiningAudiobook by viewModel.isCombiningAudiobook.collectAsState()
    val isExportingAudio by viewModel.isExportingAudio.collectAsState()
    val isRunningScriptStudio by viewModel.isRunningScriptStudio.collectAsState()
    val isRunningBenchmark by viewModel.isRunningBenchmark.collectAsState()
    val isRunningSrtBatch by viewModel.isRunningSrtBatch.collectAsState()
    val isAnyDownloadBusy = forgeState.modelStates.values.any {
        it.state == DownloadState.DOWNLOADING ||
            it.state == DownloadState.EXTRACTING ||
            it.state == DownloadState.VERIFYING
    }
    val keepScreenAwake = isMangaBusy ||
        isBuildingAudiobook ||
        isCombiningAudiobook ||
        isExportingAudio ||
        isRunningScriptStudio ||
        isRunningBenchmark ||
        isRunningSrtBatch ||
        isPlaying ||
        isRecordingClone ||
        isAnyDownloadBusy

    val view = LocalView.current
    val hostActivity = LocalContext.current as? Activity
    DisposableEffect(keepScreenAwake, view, hostActivity) {
        if (keepScreenAwake) {
            view.keepScreenOn = true
            hostActivity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            view.keepScreenOn = false
            hostActivity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    val activeProfile = forgeState.profiles.firstOrNull { it.id == forgeState.activeProfileId }
        ?: forgeState.profiles.first()
    val allVoices = remember(
        forgeState.clonedVoices,
        discoveredSystemVoices,
        forgeState.enabledSubCartridges,
        forgeState.modelStates
    ) {
        viewModel.allAvailableVoices()
    }

    var activeTab by remember {
        mutableIntStateOf(initialTabIndex.coerceIn(0, PurrTab.entries.lastIndex))
    }
    var cartridgeBayCategory by remember { mutableStateOf(CartridgeCategory.TTS) }
    var showSaveProfileDialog by remember { mutableStateOf(false) }
    // ✨ v2.9.0: enhancements kill-switch dialog + pending profile delete confirm.
    var showEnhancementsBypassDialog by remember { mutableStateOf(false) }
    var pendingDeleteProfileId by remember { mutableStateOf<String?>(null) }
    var showCloneStudio by remember { mutableStateOf(false) }
    var showAdvancedProxy by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showQuickFlushDialog by remember { mutableStateOf(false) }
    var showAcademy by remember { mutableStateOf(false) }
    var academyPatchnotesOnly by remember { mutableStateOf(false) }
    var requestedOsToolId by remember { mutableStateOf<String?>(null) }

    // ✨ MIKA'S ACADEMY GATE (v1.5.0): first launch => full walkthrough; returning user on
    // older tutorial content => patchnotes popup once per TUTORIAL_VERSION bump.
    LaunchedEffect(forgeState.seenTutorialVersion) {
        when (PurrUpdateGate.resolveEntry(forgeState.seenTutorialVersion)) {
            AcademyEntry.FULL_TUTORIAL -> {
                academyPatchnotesOnly = false
                showAcademy = true
            }
            AcademyEntry.PATCHNOTES_ONLY -> {
                academyPatchnotesOnly = true
                showAcademy = true
            }
            AcademyEntry.NONE -> Unit
        }
    }

    val activeCartridgeId = activeProfile.selectedCartridgeId
    val voicesForSelectedEngine = remember(allVoices, activeCartridgeId) {
        allVoices.filter { v -> v.cartridgeId == activeCartridgeId }
    }

    val previewChunks = remember(
        testText,
        activeProfile,
        forgeState.customPhoneticRules,
        forgeState.slottedCartridges
    ) {
        viewModel.previewChunks(testText, activeProfile, forgeState.customPhoneticRules)
    }

    val slottedSpecs = remember(forgeState.slottedCartridges, viewModel.mainCartridgeCatalog) {
        viewModel.mainCartridgeCatalog.filter { it.id in forgeState.slottedCartridges }
    }
    val activeToolCount = remember(forgeState.slottedCartridges, viewModel.toolCartridgeCatalog) {
        viewModel.toolCartridgeCatalog.count { it.id in forgeState.slottedCartridges }
    }
    val (headerTargetLabel, headerCanWarmTarget) = remember(
        activeProfile,
        forgeState.modelStates,
        forgeState.clonedVoices
    ) {
        viewModel.backendRouter.selectedEngineTargetLabel(activeProfile, forgeState)
    }
    // PROFILE ENGINE SNAPSHOT (v2.9.3): the engine tray must show the lane the ACTIVE profile
    // will actually drive (pin wins over bay), not raw bay chips - a CPU-pinned profile must
    // never advertise acceleration it will not get (v2.9.2 badge-truth law, extended to trays).
    val (kokoroLaneNpu, kokoroLaneGpu) = remember(
        activeProfile,
        forgeState.enabledSubCartridges,
        forgeState.modelStates,
        forgeState.smartHardwareOffload
    ) {
        viewModel.effectiveKokoroLane()
    }

    val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    MikaTerminalStage {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
            ) {
                // Pinned Top HUD Header across the entire Cyberdeck OS.
                // ✨ FIXED-SIZE SLOT LAW (v1.3.3 scar): every dynamic element in this header
                // (hardware badge labels `[IDLE]..[NPU ACTIVE]` + VRAM countdown) must live in a
                // fixed-width slot and single-line text, or the title column re-wraps and the
                // whole page below shifts on every synthesis state change.
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .heightIn(min = 56.dp)
                        .background(MikaColors.PanelBg.copy(alpha = 0.92f))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "> PURR_TTS // ENGINE",
                            color = MikaColors.TerminalGreen,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            letterSpacing = 1.0.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val purrActive = "tool_purr_engine" in forgeState.slottedCartridges
                        val vramModuleSlotted = VramResidencyPolicy.TOOL_ID in forgeState.slottedCartridges
                        val openResidencyControls: () -> Unit = {
                            if (vramModuleSlotted) {
                                requestedOsToolId = VramResidencyPolicy.TOOL_ID
                                activeTab = PurrTab.MODULES.ordinal
                            } else {
                                showQuickFlushDialog = true
                            }
                        }
                        HeaderResidencyBar(
                            purrActive = purrActive,
                            residency = residency,
                            targetLabel = headerTargetLabel,
                            onClick = openResidencyControls
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        val headerBadge = if (telemetry.badge != HardwareStatusBadge.IDLE) {
                            telemetry.badge
                        } else {
                            residency.residentBadge
                        }
                        MikaStatusBadge(
                            badge = headerBadge,
                            vramCountdownSec = vramSec,
                            modifier = Modifier
                                .width(70.dp)
                                .height(26.dp)
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .height(26.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(MikaColors.NeonCyan.copy(alpha = 0.14f))
                                .border(1.dp, MikaColors.NeonCyan.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                .clickable(onClick = onOpenSystemTtsSettings)
                                .padding(horizontal = 8.dp)
                        ) {
                            Text(
                                text = "SET_OS_TTS",
                                color = MikaColors.NeonCyan,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp
                            )
                        }
                        // ✨ SETTINGS COG (v1.5.0) — System Settings, Academy replay & links.
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .width(26.dp)
                                .height(26.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(MikaColors.DimText.copy(alpha = 0.12f))
                                .border(1.dp, MikaColors.DimText.copy(alpha = 0.55f), RoundedCornerShape(4.dp))
                                .clickable { showSettingsSheet = true }
                        ) {
                            MikaCyberIcon(type = CyberIconType.SETTINGS_COG, tint = MikaColors.CyanWhite, size = 13.dp)
                        }
                    }
                }

                // Phasing Page Viewport: VOICE | MODULES | CARTRIDGE BAY
                AnimatedContent(
                    targetState = activeTab,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    transitionSpec = {
                        val dir = if (targetState > initialState) 1 else -1
                        (fadeIn(tween(240)) +
                            scaleIn(initialScale = 0.965f, animationSpec = tween(240)) +
                            slideInHorizontally(tween(240)) { width -> dir * (width / 16) })
                            .togetherWith(
                                fadeOut(tween(150)) +
                                    scaleOut(targetScale = 1.015f, animationSpec = tween(150)) +
                                    slideOutHorizontally(tween(150)) { width -> -dir * (width / 24) }
                            )
                    },
                    label = "purrTabPhasing"
                ) { targetTabIndex ->
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 14.dp,
                            end = 14.dp,
                            top = 10.dp,
                            bottom = if (isImeVisible) 28.dp else 92.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (PurrTab.entries[targetTabIndex]) {
                            PurrTab.VOICE -> {
                                // Live Waveform + Voice Test Bench (dedicated to Voice tab)
                                item {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        LiveWaveformMonitor(
                                            waveformBins = telemetry.waveformBins,
                                            activeChunkLabel = telemetry.activeChunkLabel,
                                            engineSummary = telemetry.lastEngineSummary,
                                            sentimentLabel = telemetry.activeSentimentLabel
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            OutlinedTextField(
                                                value = testText,
                                                onValueChange = { viewModel.updateTestInputText(it) },
                                                placeholder = {
                                                    Text(
                                                        "Type anything to test the selected voice...",
                                                        fontFamily = FontFamily.Monospace,
                                                        fontSize = 10.sp,
                                                        color = MikaColors.DimText
                                                    )
                                                },
                                                maxLines = 2,
                                                textStyle = TextStyle(
                                                    color = MikaColors.CyanWhite,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontSize = 11.sp
                                                ),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = MikaColors.NeonCyan,
                                                    unfocusedBorderColor = MikaColors.NeonCyan.copy(alpha = 0.35f),
                                                    focusedContainerColor = MikaColors.PanelBg,
                                                    unfocusedContainerColor = MikaColors.PanelBg
                                                ),
                                                modifier = Modifier.weight(1f)
                                            )
                                            Row(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(
                                                        if (isPlaying) MikaColors.DangerRed.copy(alpha = 0.22f)
                                                        else MikaColors.TerminalGreen.copy(alpha = 0.18f)
                                                    )
                                                    .border(
                                                        1.dp,
                                                        if (isPlaying) MikaColors.DangerRed else MikaColors.TerminalGreen,
                                                        RoundedCornerShape(6.dp)
                                                    )
                                                    .clickable {
                                                        if (isPlaying) viewModel.stopAudition() else viewModel.auditionText()
                                                    }
                                                    .padding(horizontal = 12.dp, vertical = 14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                MikaCyberIcon(
                                                    type = if (isPlaying) CyberIconType.STOP else CyberIconType.PLAY,
                                                    tint = if (isPlaying) MikaColors.DangerRed else MikaColors.TerminalGreen,
                                                    size = 11.dp
                                                )
                                                Text(
                                                    text = if (isPlaying) "STOP" else "TEST",
                                                    color = if (isPlaying) MikaColors.DangerRed else MikaColors.TerminalGreen,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 11.sp
                                                )
                                            }
                                        }
                                        if (isPlaying && auditionProgress != null) {
                                            // ✨ TRUST RENEWAL UX (v1.8.1): live per-chunk audition progress —
                                            // slow neural engines (Qwen3 ≈ 30s/clip) never look frozen mid-test.
                                            Text(
                                                text = auditionProgress ?: "",
                                                color = MikaColors.NeonCyan,
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 9.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                // ✨ MIKA'S ACTIVE VOICE PROFILE QUICK-SWITCH BAR (v2.9.0): the main
                                // page now owns profiles — switch, save, delete. The Rulebook keeps the
                                // deep vibe tuning; this bar answers "what setup am I running right now?"
                                item {
                                    MikaGlowPanel(accent = MikaColors.NeonPurple) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                MikaCyberIcon(type = CyberIconType.DUAL_MASKS, tint = MikaColors.NeonPurple, size = 14.dp)
                                                Text(
                                                    text = "> ACTIVE_VOICE_PROFILE",
                                                    color = MikaColors.NeonPurple,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 11.sp
                                                )
                                            }
                                            Text(
                                                text = "+ SAVE_PROFILE",
                                                color = MikaColors.TerminalGreen,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 9.sp,
                                                modifier = Modifier.clickable { showSaveProfileDialog = true }
                                            )
                                        }
                                        ProfileDropdownRow(
                                            profiles = forgeState.profiles,
                                            activeProfile = activeProfile,
                                            onSelect = { viewModel.selectProfile(it) },
                                            onUpdate = { viewModel.updateProfileSnapshot(it) },
                                            onRequestDelete = { pendingDeleteProfileId = it }
                                        )
                                    }
                                }

                                // Step 1: Engine Picker (Slotted TTS Cartridges + LAN Proxy)
                                item {
                                    MikaGlowPanel(accent = MikaColors.NeonCyan) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "> 1. CHOOSE_TTS_ENGINE",
                                                color = MikaColors.NeonCyan,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 11.sp
                                            )
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                // ✨ v2.9.0 ENHANCEMENTS MASTER BYPASS: the glowing wand sits where
                                                // the eye already lands — right beside CHOOSE_TTS_ENGINE. Gold pulse
                                                // while enhancements run; steady red while raw mode is engaged.
                                                // Fixed 26.dp slot per the FIXED-SIZE SLOT LAW.
                                                val bypassActive = forgeState.enhancementsMasterBypass
                                                val wandTransition = rememberInfiniteTransition(label = "enhWandPulse")
                                                val wandGlow by wandTransition.animateFloat(
                                                    initialValue = 0.45f,
                                                    targetValue = 1f,
                                                    animationSpec = infiniteRepeatable(
                                                        animation = tween(durationMillis = 900, easing = LinearEasing),
                                                        repeatMode = RepeatMode.Reverse
                                                    ),
                                                    label = "wandGlow"
                                                )
                                                val wandAccent = if (bypassActive) MikaColors.DangerRed else MikaColors.SsrGold
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier
                                                        .size(26.dp)
                                                        .clip(RoundedCornerShape(5.dp))
                                                        .background(wandAccent.copy(alpha = if (bypassActive) 0.18f else 0.08f + 0.10f * wandGlow))
                                                        .border(1.dp, wandAccent.copy(alpha = if (bypassActive) 0.85f else 0.35f + 0.45f * wandGlow), RoundedCornerShape(5.dp))
                                                        .clickable { showEnhancementsBypassDialog = true }
                                                ) {
                                                    MikaCyberIcon(
                                                        type = CyberIconType.WAND_SPARK,
                                                        tint = wandAccent.copy(alpha = if (bypassActive) 0.95f else 0.5f + 0.5f * wandGlow),
                                                        size = 14.dp
                                                    )
                                                }
                                                Text(
                                                    text = "+ CARTRIDGE BAY (${slottedSpecs.size}/${viewModel.mainCartridgeCatalog.size})",
                                                    color = MikaColors.TerminalGreen,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 9.sp,
                                                    modifier = Modifier.clickable {
                                                        cartridgeBayCategory = CartridgeCategory.TTS
                                                        activeTab = PurrTab.CARTRIDGE_BAY.ordinal
                                                    }
                                                )
                                            }
                                        }
                                        Text(
                                            text = stringResource(R.string.engine_step_hint),
                                            color = MikaColors.DimText,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 9.5.sp,
                                            modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
                                        )

                                        // ✨ SLEEK ENGINE DROPDOWN (v1.5.0) — replaces the pill wall.
                                        EngineDropdownSelector(
                                            slottedSpecs = slottedSpecs,
                                            activeCartridgeId = activeCartridgeId,
                                            forgeState = forgeState,
                                            kokoroLaneNpu = kokoroLaneNpu,
                                            kokoroLaneGpu = kokoroLaneGpu,
                                            onSelect = { viewModel.selectEngineCartridge(it) }
                                        )

                                        if (slottedSpecs.isEmpty()) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(MikaColors.MikaAmber.copy(alpha = 0.14f))
                                                    .border(1.dp, MikaColors.MikaAmber, RoundedCornerShape(6.dp))
                                                    .clickable {
                                                        cartridgeBayCategory = CartridgeCategory.TTS
                                                        activeTab = PurrTab.CARTRIDGE_BAY.ordinal
                                                    }
                                                    .padding(10.dp),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                MikaCyberIcon(type = CyberIconType.ALERT_TRIANGLE, tint = MikaColors.MikaAmber, size = 13.dp)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = stringResource(R.string.engine_all_ejected),
                                                    color = MikaColors.MikaAmber,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 10.sp
                                                )
                                            }
                                        }
                                    }
                                }

                                // Step 2: Stylized Voice Dropdown (Single Preferred Voice when Dual-Voice Split is off)
                                if (!activeProfile.enableDualVoiceSplit) {
                                    item {
                                        val engineLabel = slottedSpecs.firstOrNull { it.id == activeCartridgeId }?.name
                                            ?: if (activeCartridgeId == "proxy_lan") "LAN PROXY" else "NO ENGINE"
                                        val selectedPrimary = voicesForSelectedEngine.firstOrNull { it.id == activeProfile.primaryVoiceId }
                                            ?: voicesForSelectedEngine.firstOrNull()

                                        MikaGlowPanel(accent = MikaColors.TerminalGreen) {
                                            MikaVoiceDropdownSelector(
                                                label = "> 2. PREFERRED_VOICE // $engineLabel (${voicesForSelectedEngine.size})",
                                                voices = voicesForSelectedEngine,
                                                selectedVoice = selectedPrimary,
                                                onSelectVoice = { v -> viewModel.selectPrimaryVoice(v) },
                                                onSampleVoice = { v -> viewModel.auditionText(overrideVoice = v) },
                                                accent = MikaColors.TerminalGreen,
                                                favoriteVoiceIds = forgeState.favoriteVoiceIds,
                                                hardwareBadges = viewModel.hardwareVoiceBadges(),
                                                onToggleFavorite = { v -> viewModel.toggleFavoriteVoice(v.id) },
                                                onRefreshAction = if (activeCartridgeId == "rom_core_os") {
                                                    { viewModel.refreshSystemVoices() }
                                                } else {
                                                    null
                                                },
                                                    emptyHint = if (slottedSpecs.isEmpty()) {
                                                        stringResource(R.string.voice_no_cartridge_hint)
                                                    } else {
                                                        stringResource(R.string.voice_none_for_engine, engineLabel)
                                                    }
                                            )

                                            AnimatedVisibility(
                                                visible = selectedPrimary?.id == "qwen3_design_custom" ||
                                                    activeProfile.primaryVoiceId == "qwen3_design_custom"
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(top = 10.dp),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = "> QWEN3_1.7B_VOICEDESIGN_PROMPT",
                                                        color = MikaColors.NeonPink,
                                                        fontFamily = FontFamily.Monospace,
                                                        fontWeight = FontWeight.Black,
                                                        fontSize = 10.sp
                                                    )
                                                    OutlinedTextField(
                                                        value = activeProfile.voiceDesignPrompt,
                                                        onValueChange = { viewModel.updateVoiceDesignPrompt(it) },
                                                        minLines = 2,
                                                        placeholder = {
                                                            Text(
                                                                "Describe pitch, warmth, age, cadence...",
                                                                fontSize = 10.sp,
                                                                fontFamily = FontFamily.Monospace
                                                            )
                                                        },
                                                        textStyle = TextStyle(
                                                            color = MikaColors.WarmCream,
                                                            fontFamily = FontFamily.Monospace,
                                                            fontSize = 11.sp
                                                        ),
                                                        colors = OutlinedTextFieldDefaults.colors(
                                                            focusedBorderColor = MikaColors.NeonPink,
                                                            unfocusedBorderColor = MikaColors.NeonPink.copy(alpha = 0.35f),
                                                            focusedContainerColor = MikaColors.DeepWellBg,
                                                            unfocusedContainerColor = MikaColors.DeepWellBg
                                                        ),
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                    FlowRow(
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        listOf(
                                                            "Warm Anime" to "Warm, expressive young woman with crisp close-mic clarity and playful cadence",
                                                            "Cinema Narrator" to "Deep, resonant baritone narrator with calm studio warmth and slow deliberate pacing",
                                                            "Soft ASMR" to "Soft breathy female whisper near microphone, gentle soothing intonation"
                                                        ).forEach { (chipLabel, chipPrompt) ->
                                                            MikaTagPill(
                                                                label = chipLabel,
                                                                selected = activeProfile.voiceDesignPrompt == chipPrompt,
                                                                activeColor = MikaColors.NeonPink,
                                                                onClick = { viewModel.updateVoiceDesignPrompt(chipPrompt) }
                                                            )
                                                        }
                                                        MikaTagPill(
                                                            label = "OPEN VOICEDESIGN STUDIO",
                                                            selected = true,
                                                            activeColor = MikaColors.NeonCyan,
                                                            leadingIcon = CyberIconType.WRENCH_TOOL,
                                                            onClick = {
                                                                viewModel.repository.setCartridgeSlotted("tool_voice_design", true)
                                                                requestedOsToolId = "tool_voice_design"
                                                                activeTab = PurrTab.MODULES.ordinal
                                                            }
                                                        )
                                                    }
                                                }
                                            }

                                            HorizontalDivider(
                                                modifier = Modifier.padding(vertical = 10.dp),
                                                color = MikaColors.TerminalGreen.copy(alpha = 0.22f)
                                            )

                                            VoicePacingPitchSection(
                                                activeProfile = activeProfile,
                                                viewModel = viewModel
                                            )
                                        }
                                    }
                                }

                                // Optional Feature: Dual Narrator & "Dialogue" Voices
                                item {
                                    MikaGlowPanel(accent = MikaColors.NeonPurple) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    MikaCyberIcon(type = CyberIconType.DUAL_MASKS, tint = MikaColors.NeonPurple, size = 14.dp)
                                                    Text(
                                                        text = "SPLIT NARRATOR & \"DIALOGUE\" VOICES",
                                                        color = MikaColors.NeonPurple,
                                                        fontFamily = FontFamily.Monospace,
                                                        fontWeight = FontWeight.Black,
                                                        fontSize = 11.sp
                                                    )
                                                }
                                                Text(
                                                    text = "Optional: use one voice for narration and a second character voice inside \"quotes\".",
                                                    color = MikaColors.DimText,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontSize = 9.5.sp
                                                )
                                            }
                                            Switch(
                                                checked = activeProfile.enableDualVoiceSplit,
                                                onCheckedChange = { enabled ->
                                                    viewModel.updateActiveProfile { p -> p.copy(enableDualVoiceSplit = enabled) }
                                                },
                                                colors = SwitchDefaults.colors(
                                                    checkedThumbColor = MikaColors.VoidBg,
                                                    checkedTrackColor = MikaColors.NeonPurple
                                                )
                                            )
                                        }

                                        AnimatedVisibility(visible = activeProfile.enableDualVoiceSplit) {
                                            Column(
                                                modifier = Modifier.padding(top = 10.dp),
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                val engineLabel = slottedSpecs.firstOrNull { it.id == activeCartridgeId }?.name
                                                    ?: if (activeCartridgeId == "proxy_lan") "LAN PROXY" else "NO ENGINE"
                                                val emptyVoiceHint = if (slottedSpecs.isEmpty()) {
                                                    stringResource(R.string.voice_no_cartridge_hint)
                                                } else {
                                                    stringResource(R.string.voice_none_for_engine, engineLabel)
                                                }
                                                val primaryVoiceObj = voicesForSelectedEngine.firstOrNull { it.id == activeProfile.primaryVoiceId }
                                                    ?: voicesForSelectedEngine.firstOrNull()
                                                val dialogueVoiceObj = voicesForSelectedEngine.firstOrNull { it.id == activeProfile.dialogueVoiceId }
                                                    ?: voicesForSelectedEngine.firstOrNull()

                                                MikaVoiceDropdownSelector(
                                                    label = "> 1. NARRATOR_VOICE // $engineLabel (${voicesForSelectedEngine.size})",
                                                    voices = voicesForSelectedEngine,
                                                    selectedVoice = primaryVoiceObj,
                                                    onSelectVoice = { v -> viewModel.selectPrimaryVoice(v) },
                                                    onSampleVoice = { v -> viewModel.auditionText(overrideVoice = v) },
                                                    accent = MikaColors.NeonCyan,
                                                    favoriteVoiceIds = forgeState.favoriteVoiceIds,
                                                    hardwareBadges = viewModel.hardwareVoiceBadges(),
                                                    onToggleFavorite = { v -> viewModel.toggleFavoriteVoice(v.id) },
                                                    onRefreshAction = if (activeCartridgeId == "rom_core_os") {
                                                        { viewModel.refreshSystemVoices() }
                                                    } else {
                                                        null
                                                    },
                                                    emptyHint = emptyVoiceHint
                                                )

                                                MikaVoiceDropdownSelector(
                                                    label = "> 2. DIALOGUE_VOICE // $engineLabel (${voicesForSelectedEngine.size})",
                                                    voices = voicesForSelectedEngine,
                                                    selectedVoice = dialogueVoiceObj,
                                                    onSelectVoice = { v -> viewModel.selectDialogueVoice(v) },
                                                    onSampleVoice = { v -> viewModel.auditionText(overrideVoice = v) },
                                                    accent = MikaColors.NeonPink,
                                                    favoriteVoiceIds = forgeState.favoriteVoiceIds,
                                                    hardwareBadges = viewModel.hardwareVoiceBadges(),
                                                    onToggleFavorite = { v -> viewModel.toggleFavoriteVoice(v.id) },
                                                    emptyHint = emptyVoiceHint
                                                )

                                                Text(
                                                    text = "*ACTION* BLOCKS:",
                                                    color = MikaColors.NeonPurple,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 9.sp
                                                )
                                                FlowRow(
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    ActionHandlingMode.entries.forEach { mode ->
                                                        MikaTagPill(
                                                            label = mode.label,
                                                            selected = activeProfile.actionHandlingMode == mode,
                                                            activeColor = MikaColors.NeonPurple,
                                                            onClick = {
                                                                viewModel.updateActiveProfile { p -> p.copy(actionHandlingMode = mode) }
                                                            }
                                                        )
                                                    }
                                                }

                                                HorizontalDivider(
                                                    modifier = Modifier.padding(vertical = 4.dp),
                                                    color = MikaColors.NeonPurple.copy(alpha = 0.25f)
                                                )

                                                // v2.12.04 PER-VOICE MIX: one collapsible mixer per voice
                                                DualVoiceMixerSection(
                                                    activeProfile = activeProfile,
                                                    viewModel = viewModel
                                                )
                                            }
                                        }
                                    }
                                }

                                // Expandable LAN Proxy Endpoint (Advanced Voice Network)
                                item {
                                    ExpandableTerminalSection(
                                        title = "ADVANCED: LAN OPENAI / HEAVY-MODEL PROXY",
                                        subtitle = "Optional remote network endpoint URL",
                                        expanded = showAdvancedProxy,
                                        onToggle = { showAdvancedProxy = !showAdvancedProxy },
                                        accent = MikaColors.NeonCyan
                                    ) {
                                        var proxyUrl by remember(activeProfile.id) { mutableStateOf(activeProfile.proxyConfig.openAiBaseUrl) }

                                        // ✨ HEAVY-MODEL PRESETS (v1.6.0): one tap fills endpoint/model/voice.
                                        Text(
                                            text = "> HEAVY_MODEL_PRESETS // TAP_TO_APPLY",
                                            color = MikaColors.NeonPurple,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp
                                        )
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            PurrProxyPresets.PRESETS.forEach { preset ->
                                                MikaTagPill(
                                                    label = preset.label,
                                                    selected = proxyUrl == preset.baseUrl,
                                                    activeColor = MikaColors.NeonPurple,
                                                    onClick = {
                                                        proxyUrl = preset.baseUrl
                                                        viewModel.updateActiveProfile { p ->
                                                            p.copy(
                                                                proxyConfig = p.proxyConfig.copy(
                                                                    openAiBaseUrl = preset.baseUrl,
                                                                    openAiModel = preset.model,
                                                                    openAiVoice = preset.voice,
                                                                    useOpenAiEndpoint = true
                                                                )
                                                            )
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                        Text(
                                            text = "// ${PurrProxyPresets.PRESETS.first().note} — edit URL/voice below to fit your server.",
                                            color = MikaColors.DimText,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 8.5.sp
                                        )

                                        OutlinedTextField(
                                            value = proxyUrl,
                                            onValueChange = {
                                                proxyUrl = it
                                                viewModel.updateActiveProfile { p -> p.copy(proxyConfig = p.proxyConfig.copy(openAiBaseUrl = it, useOpenAiEndpoint = true)) }
                                            },
                                            label = { Text("LAN OPENAI / KOKORO-FASTAPI URL", fontSize = 9.sp, fontFamily = FontFamily.Monospace) },
                                            singleLine = true,
                                            textStyle = TextStyle(color = MikaColors.CyanWhite, fontFamily = FontFamily.Monospace, fontSize = 11.sp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = MikaColors.NeonPurple,
                                                unfocusedBorderColor = MikaColors.NeonPurple.copy(alpha = 0.3f),
                                                focusedContainerColor = MikaColors.DeepWellBg,
                                                unfocusedContainerColor = MikaColors.DeepWellBg
                                            ),
                                            modifier = Modifier.fillMaxWidth().bringIntoViewWithIme()
                                        )
                                    }
                                }
                            }

                            PurrTab.MODULES -> {
                                item {
                                    PurrRulebookTab(
                                        forgeState = forgeState,
                                        activeProfile = activeProfile,
                                        previewChunks = previewChunks,
                                        isPlayingPreview = isPlaying,
                                        viewModel = viewModel,
                                        onOpenSaveDialog = { showSaveProfileDialog = true },
                                        onOpenCloneStudio = {
                                            viewModel.clearMangaCloneHandoff()
                                            showCloneStudio = true
                                        },
                                        onLaunchCloneForMangaCharacter = { target ->
                                            viewModel.setMangaCloneHandoff(target)
                                            showCloneStudio = true
                                        },
                                        onOpenCartridgeBayApps = {
                                            cartridgeBayCategory = CartridgeCategory.APPS
                                            activeTab = PurrTab.CARTRIDGE_BAY.ordinal
                                        },
                                        onOpenCartridgeBayTools = {
                                            cartridgeBayCategory = CartridgeCategory.TOOLS
                                            activeTab = PurrTab.CARTRIDGE_BAY.ordinal
                                        },
                                        onOpenCartridgeBayTts = {
                                            cartridgeBayCategory = CartridgeCategory.TTS
                                            activeTab = PurrTab.CARTRIDGE_BAY.ordinal
                                        },
                                        requestedToolId = requestedOsToolId,
                                        onConsumeRequestedTool = { requestedOsToolId = null }
                                    )
                                }
                            }

                            PurrTab.CARTRIDGE_BAY -> {
                                item {
                                    ModelCatalogTab(
                                        forgeState = forgeState,
                                        modelCatalog = viewModel.modelCatalog,
                                        selectedCategory = cartridgeBayCategory,
                                        onSelectCategory = { cartridgeBayCategory = it },
                                        viewModel = viewModel,
                                        onJumpToVoiceSelector = { cartridgeId ->
                                            viewModel.selectEngineCartridge(cartridgeId)
                                            activeTab = PurrTab.VOICE.ordinal
                                        },
                                        onOpenCloneStudio = { showCloneStudio = true },
                                        onOpenModulesTab = { activeTab = PurrTab.MODULES.ordinal }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Floating Glassmorphic Icon-Only Bottom HUD Capsule (auto-hides when soft keyboard is up)
            AnimatedVisibility(
                visible = !isImeVisible,
                enter = fadeIn(tween(140)) + slideInVertically { it / 2 },
                exit = fadeOut(tween(110)) + slideOutVertically { it / 2 },
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                MikaBottomHudBar(
                    activeTab = activeTab,
                    activeToolCount = activeToolCount,
                    slottedTtsCount = slottedSpecs.size,
                    onSelectTab = { activeTab = it }
                )
            }

            // Dramatic ROM Cartridge Slot / Eject HUD Overlay
            CartridgeSlamOverlay(
                spec = cartridgeAnim?.spec,
                isInsert = cartridgeAnim?.isInsert ?: true,
                onDismiss = { viewModel.dismissCartridgeAnim() }
            )

            // Floating Top TerminalToastBanner
            TerminalToastBanner(
                message = toastMsg,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 8.dp)
            )
        }

        if (showSaveProfileDialog) {
            SaveProfileDialog(
                onSave = { name, includeVoiceSetup ->
                    viewModel.saveAsNewProfile(name, includeVoiceSetup)
                    showSaveProfileDialog = false
                },
                onDismiss = { showSaveProfileDialog = false }
            )
        }

        // ✨ v2.9.0 ENHANCEMENTS MASTER BYPASS — MIKA explains the switch in her own voice.
        if (showEnhancementsBypassDialog) {
            EnhancementsBypassDialog(
                bypassActive = forgeState.enhancementsMasterBypass,
                onToggle = { viewModel.setEnhancementsMasterBypass(!forgeState.enhancementsMasterBypass) },
                onDismiss = { showEnhancementsBypassDialog = false }
            )
        }

        // ✨ v2.9.0 DELETE PROFILE confirm — a destructive tap on custom saves gets a guard.
        pendingDeleteProfileId?.let { targetId ->
            val targetName = forgeState.profiles.firstOrNull { it.id == targetId }?.name ?: "Profile"
            ConfirmDeleteProfileDialog(
                profileName = targetName,
                onConfirm = {
                    viewModel.deleteProfile(targetId)
                    pendingDeleteProfileId = null
                },
                onDismiss = { pendingDeleteProfileId = null }
            )
        }

        if (showQuickFlushDialog) {
            QuickResidencyFlushDialog(
                residency = residency,
                targetLabel = headerTargetLabel,
                canWarmTarget = headerCanWarmTarget,
                onWarm = { viewModel.warmSelectedEngine() },
                onFlush = { viewModel.evictAllVramNow() },
                onDismiss = { showQuickFlushDialog = false }
            )
        }

        if (showCloneStudio) {
            val cloneImportStatus by viewModel.cloneImportStatus.collectAsState()
            val isImportingClone by viewModel.isImportingClone.collectAsState()
            val importedCloneWav by viewModel.importedCloneWavPath.collectAsState()
            val cleanImportedAudio by viewModel.cleanImportedAudio.collectAsState()
            val pendingMangaCloneTarget by viewModel.pendingMangaCloneTarget.collectAsState()
            val installedEngineIds = remember(forgeState.modelStates) {
                forgeState.modelStates
                    .filterValues { it.state == DownloadState.INSTALLED }
                    .keys
            }
            VoiceCloneStudioSheet(
                installedEngineIds = installedEngineIds,
                isRecording = isRecordingClone,
                recordingProgress = recordingProgress,
                lastRecordedWavPath = lastRecordedWav,
                isImporting = isImportingClone,
                importStatus = cloneImportStatus,
                importedWavPath = importedCloneWav,
                cleanAudio = cleanImportedAudio,
                onToggleCleanAudio = { viewModel.toggleCleanImportedAudio(it) },
                onImportClip = { uri -> viewModel.importCloneClip(uri) },
                onRecordFiveSeconds = { viewModel.recordFiveSecondReferenceSample() },
                onRegisterClone = { name, family, gender, transcript, tags, cloneEngineId ->
                    viewModel.registerClonedVoice(
                        displayName = name,
                        family = family,
                        gender = gender,
                        transcript = transcript,
                        tagsRaw = tags,
                        cloneEngineId = cloneEngineId
                    )
                },
                mangaCloneTarget = pendingMangaCloneTarget,
                onDismiss = {
                    viewModel.clearMangaCloneHandoff()
                    showCloneStudio = false
                }
            )
        }

        // ✨ SYSTEM SETTINGS SHEET (v1.5.0) — opened from the header cog.
        if (showSettingsSheet) {
            val vramModuleSlotted = VramResidencyPolicy.TOOL_ID in forgeState.slottedCartridges
            MikaSettingsSheet(
                versionName = com.projectmika.purrtts.BuildConfig.VERSION_NAME,
                versionCode = com.projectmika.purrtts.BuildConfig.VERSION_CODE,
                updateCheckInFlight = updateCheckInFlight,
                onCheckForUpdates = { viewModel.checkForAppUpdates() },
                smartHardwareOffload = forgeState.smartHardwareOffload,
                onSmartHardwareOffloadToggle = { viewModel.setSmartHardwareOffload(it) },
                hardwareSummary = "${viewModel.hardwareProfile.socLabel} • ${viewModel.hardwareProfile.recommendedStrategyLabel}",
                qwen3GpuOffload = forgeState.qwen3GpuOffload,
                onQwen3GpuOffloadToggle = { viewModel.setQwen3GpuOffload(it) },
                basicKeepWarmEnabled = forgeState.vramResidency.basicKeepWarmEnabled,
                onBasicKeepWarmToggle = { viewModel.setBasicKeepWarmEnabled(it) },
                vramModuleSlotted = vramModuleSlotted,
                effectiveKeepWarmSummary = VramResidencyPolicy.effectivePolicySummary(
                    config = forgeState.vramResidency,
                    moduleSlotted = vramModuleSlotted
                ),
                onOpenVramModuleOrBay = {
                    if (vramModuleSlotted) {
                        requestedOsToolId = VramResidencyPolicy.TOOL_ID
                        activeTab = PurrTab.MODULES.ordinal
                    } else {
                        cartridgeBayCategory = CartridgeCategory.TOOLS
                        activeTab = PurrTab.CARTRIDGE_BAY.ordinal
                    }
                },
                onReplayTutorial = {
                    academyPatchnotesOnly = false
                    showAcademy = true
                },
                onDismiss = { showSettingsSheet = false }
            )
        }

        // ✨ MIKA'S ACADEMY OVERLAY (v1.5.0) — full-screen walkthrough / patchnotes popup.
        if (showAcademy) {
            MikaAcademyOverlay(
                versionName = com.projectmika.purrtts.BuildConfig.VERSION_NAME,
                startAtPatchnotes = academyPatchnotesOnly,
                onFinish = {
                    showAcademy = false
                    viewModel.markTutorialSeen()
                }
            )
        }
    }
}

/**
 * ✨ SLEEK ENGINE DROPDOWN SELECTOR (v1.5.0) ✨
 * Collapsed row = the active engine (ROM code + name + NPU/GPU/Piper suffix), expanding into a
 * color-coded tray of every slotted cartridge + LAN PROXY. Replaces the old selectable pill wall.
 */
@Composable
private fun EngineDropdownSelector(
    slottedSpecs: List<ModelBundleSpec>,
    activeCartridgeId: String?,
    forgeState: PurrForgeState,
    kokoroLaneNpu: Boolean,
    kokoroLaneGpu: Boolean,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    fun chipSuffixFor(spec: ModelBundleSpec): String = when (spec.id) {
        "rom_kokoro_sherpa" -> {
            // PROFILE ENGINE SNAPSHOT (v2.9.3): suffix = the effective lane for the ACTIVE
            // profile, so a CPU-pinned snapshot never shows a [GPU] it will not use.
            val npuActive = kokoroLaneNpu
            val gpuActive = kokoroLaneGpu
            when {
                npuActive && gpuActive -> " [NPU+GPU]"
                npuActive -> " [NPU]"
                gpuActive -> " [GPU]"
                else -> ""
            }
        }
        "rom_piper" -> {
            val extraPiperCount = forgeState.enabledSubCartridges.count {
                it.startsWith("sub_piper_") && forgeState.modelStates[it]?.state == DownloadState.INSTALLED
            }
            if (extraPiperCount > 0) " [+$extraPiperCount]" else ""
        }
        else -> ""
    }

    val selectedSpec = slottedSpecs.firstOrNull { it.id == activeCartridgeId }
    val selectedIsProxy = activeCartridgeId == "proxy_lan"
    val selectedAccent = when {
        selectedIsProxy -> MikaColors.NeonPurple
        selectedSpec != null -> MikaColors.resolveAccent(Color(selectedSpec.accentHex))
        else -> MikaColors.DimText
    }
    val selectedLabel = when {
        selectedIsProxy -> "LAN PROXY"
        selectedSpec != null -> "${selectedSpec.romCode}: ${selectedSpec.name}${chipSuffixFor(selectedSpec)}"
        else -> "NO_ENGINE_SELECTED"
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        // Collapsed row: the active engine.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(selectedAccent.copy(alpha = 0.14f))
                .border(1.dp, selectedAccent, RoundedCornerShape(6.dp))
                .clickable { expanded = !expanded }
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MikaCyberIcon(type = CyberIconType.BUS_PLUG, tint = selectedAccent, size = 14.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = selectedLabel,
                    color = selectedAccent,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when {
                        selectedIsProxy -> stringResource(R.string.engine_lan_subtitle)
                        selectedSpec != null -> "// ${selectedSpec.subtitle}"
                        else -> stringResource(R.string.engine_slot_hint)
                    },
                    color = MikaColors.DimText,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            MikaCyberIcon(
                type = if (expanded) CyberIconType.CHEVRON_DOWN else CyberIconType.CHEVRON_RIGHT,
                tint = selectedAccent,
                size = 12.dp
            )
        }

        // Expanded tray: every slotted engine + LAN PROXY.
        if (expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(MikaColors.DeepWellBg)
                    .border(1.dp, MikaColors.NeonCyan.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                    .padding(vertical = 4.dp)
            ) {
                slottedSpecs.forEach { spec ->
                    val specAccent = MikaColors.resolveAccent(Color(spec.accentHex))
                    val isSelected = activeCartridgeId == spec.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isSelected) specAccent.copy(alpha = 0.16f) else Color.Transparent)
                            .clickable {
                                onSelect(spec.id)
                                expanded = false
                            }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MikaCyberIcon(
                            type = if (isSelected) CyberIconType.CHECK else CyberIconType.BUS_PLUG,
                            tint = specAccent,
                            size = 12.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${spec.romCode}: ${spec.name}${chipSuffixFor(spec)}",
                                color = if (isSelected) specAccent else MikaColors.CyanWhite,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "// ${localizedSpecSubtitle(spec)}",
                                color = MikaColors.DimText,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 8.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (isSelected) {
                            Text(
                                text = stringResource(R.string.status_active),
                                color = specAccent,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Black,
                                fontSize = 8.5.sp,
                                letterSpacing = 1.0.sp
                            )
                        }
                    }
                }
                // LAN PROXY tray row.
                val proxySelected = activeCartridgeId == "proxy_lan"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (proxySelected) MikaColors.NeonPurple.copy(alpha = 0.16f) else Color.Transparent)
                        .clickable {
                            onSelect("proxy_lan")
                            expanded = false
                        }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MikaCyberIcon(
                        type = if (proxySelected) CyberIconType.CHECK else CyberIconType.BUS_PLUG,
                        tint = MikaColors.NeonPurple,
                        size = 12.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "LAN PROXY",
                            color = if (proxySelected) MikaColors.NeonPurple else MikaColors.CyanWhite,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp
                        )
                        Text(
                            text = stringResource(R.string.engine_lan_subtitle),
                            color = MikaColors.DimText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 8.5.sp
                        )
                    }
                    if (proxySelected) {
                        Text(
                            text = stringResource(R.string.status_active),
                            color = MikaColors.NeonPurple,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 8.5.sp,
                            letterSpacing = 1.0.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VoicePacingPitchSection(
    activeProfile: PurrProfile,
    viewModel: TtsForgeViewModel
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "> VOICE_PACING_&_PITCH",
                color = MikaColors.NeonCyan,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                fontSize = 10.sp
            )
            MikaTagPill(
                label = "RESET (1.00x)",
                selected = true,
                activeColor = MikaColors.MikaAmber,
                leadingIcon = CyberIconType.REFRESH,
                onClick = {
                    viewModel.updateActiveProfile {
                        it.copy(baseSpeed = 1.0f, basePitch = 1.0f)
                    }
                }
            )
        }

        SteppedSliderRow(
            label = "PACING (SPEED)",
            icon = CyberIconType.SPEED_GAUGE,
            valueText = "${"%.2f".format(activeProfile.baseSpeed)}x",
            value = activeProfile.baseSpeed,
            // v2.12.04: full-range dial — half-speed bedtime stories to chipmunk-speed 2.5x chaos
            range = 0.50f..2.50f,
            step = 0.05f,
            accent = MikaColors.NeonCyan,
            onChange = { v -> viewModel.updateActiveProfile { it.copy(baseSpeed = v) } }
        )

        SteppedSliderRow(
            label = "PITCH",
            icon = CyberIconType.PITCH_TUNER,
            valueText = "${"%.2f".format(activeProfile.basePitch)}x",
            value = activeProfile.basePitch,
            range = 0.88f..1.12f,
            step = 0.02f,
            accent = MikaColors.NeonPink,
            onChange = { v -> viewModel.updateActiveProfile { it.copy(basePitch = v) } }
        )

    }
}

@Composable
private fun DualVoiceMixerSection(
    activeProfile: PurrProfile,
    viewModel: TtsForgeViewModel
) {
    // ✨ PER-VOICE MIX (v2.12.04): with SPLIT NARRATOR & "DIALOGUE" VOICES on, each lane
    // becomes an independent instrument — its own collapsible PACING / PITCH / VOLUME mixer
    // with a per-lane RESET. The narrator lane resets to the engine's designed soft-narration
    // defaults (0.92x / 1.00 / 0.78); the dialogue lane resets to full neutral (1.00x).
    var narratorExpanded by remember { mutableStateOf(true) }
    var dialogueExpanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ExpandableTerminalSection(
            title = "NARRATOR_VOICE_MIX",
            subtitle = "// narrator pacing · pitch · volume",
            expanded = narratorExpanded,
            onToggle = { narratorExpanded = !narratorExpanded },
            accent = MikaColors.NeonCyan
        ) {
            MikaTagPill(
                label = "RESET (0.92x / 1.00 / 0.78)",
                selected = true,
                activeColor = MikaColors.MikaAmber,
                leadingIcon = CyberIconType.REFRESH,
                onClick = {
                    viewModel.updateActiveProfile {
                        it.copy(
                            narrationRateMultiplier = 0.92f,
                            narratorPitch = 1.0f,
                            narrationVolumeMultiplier = 0.78f
                        )
                    }
                }
            )
            Spacer(modifier = Modifier.height(6.dp))
            SteppedSliderRow(
                label = "PACING (SPEED)",
                icon = CyberIconType.SPEED_GAUGE,
                valueText = "${"%.2f".format(activeProfile.narrationRateMultiplier)}x",
                value = activeProfile.narrationRateMultiplier,
                range = 0.50f..2.50f,
                step = 0.05f,
                accent = MikaColors.NeonCyan,
                onChange = { v -> viewModel.updateActiveProfile { it.copy(narrationRateMultiplier = v) } }
            )
            SteppedSliderRow(
                label = "PITCH",
                icon = CyberIconType.PITCH_TUNER,
                valueText = "${"%.2f".format(activeProfile.narratorPitch)}x",
                value = activeProfile.narratorPitch,
                range = 0.88f..1.12f,
                step = 0.02f,
                accent = MikaColors.NeonPink,
                onChange = { v -> viewModel.updateActiveProfile { it.copy(narratorPitch = v) } }
            )
            SteppedSliderRow(
                label = "VOLUME",
                icon = CyberIconType.BOOK_NARRATOR,
                valueText = "${(activeProfile.narrationVolumeMultiplier * 100).roundToInt()}%",
                value = activeProfile.narrationVolumeMultiplier,
                range = 0.50f..1.25f,
                step = 0.05f,
                accent = MikaColors.NeonCyan,
                onChange = { v -> viewModel.updateActiveProfile { it.copy(narrationVolumeMultiplier = v) } }
            )
        }

        ExpandableTerminalSection(
            title = "DIALOGUE_VOICE_MIX",
            subtitle = "// dialogue pacing · pitch · volume",
            expanded = dialogueExpanded,
            onToggle = { dialogueExpanded = !dialogueExpanded },
            accent = MikaColors.NeonPink
        ) {
            MikaTagPill(
                label = "RESET (1.00x / 1.00 / 1.00)",
                selected = true,
                activeColor = MikaColors.MikaAmber,
                leadingIcon = CyberIconType.REFRESH,
                onClick = {
                    viewModel.updateActiveProfile {
                        it.copy(
                            dialogueRateMultiplier = 1.0f,
                            dialoguePitch = 1.0f,
                            dialogueVolumeMultiplier = 1.0f
                        )
                    }
                }
            )
            Spacer(modifier = Modifier.height(6.dp))
            SteppedSliderRow(
                label = "PACING (SPEED)",
                icon = CyberIconType.SPEED_GAUGE,
                valueText = "${"%.2f".format(activeProfile.dialogueRateMultiplier)}x",
                value = activeProfile.dialogueRateMultiplier,
                range = 0.50f..2.50f,
                step = 0.05f,
                accent = MikaColors.NeonPink,
                onChange = { v -> viewModel.updateActiveProfile { it.copy(dialogueRateMultiplier = v) } }
            )
            SteppedSliderRow(
                label = "PITCH",
                icon = CyberIconType.PITCH_TUNER,
                valueText = "${"%.2f".format(activeProfile.dialoguePitch)}x",
                value = activeProfile.dialoguePitch,
                range = 0.88f..1.12f,
                step = 0.02f,
                accent = MikaColors.NeonPink,
                onChange = { v -> viewModel.updateActiveProfile { it.copy(dialoguePitch = v) } }
            )
            SteppedSliderRow(
                label = "VOLUME",
                icon = CyberIconType.BOOK_NARRATOR,
                valueText = "${(activeProfile.dialogueVolumeMultiplier * 100).roundToInt()}%",
                value = activeProfile.dialogueVolumeMultiplier,
                range = 0.50f..1.25f,
                step = 0.05f,
                accent = MikaColors.NeonPink,
                onChange = { v -> viewModel.updateActiveProfile { it.copy(dialogueVolumeMultiplier = v) } }
            )
        }
    }
}

@Composable
private fun SteppedSliderRow(
    label: String,
    icon: CyberIconType? = null,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    step: Float,
    accent: Color,
    onChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                if (icon != null) {
                    MikaCyberIcon(type = icon, tint = accent, size = 12.dp)
                }
                Text(label, color = MikaColors.CyanWhite, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 10.sp)
            }
            val stepLabel = "%.2f".format(step)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                MikaTagPill(
                    label = "-$stepLabel",
                    selected = false,
                    activeColor = accent,
                    inactiveColor = accent,
                    onClick = { onChange((value - step).coerceIn(range.start, range.endInclusive)) }
                )
                Text(valueText, color = accent, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black, fontSize = 10.sp)
                MikaTagPill(
                    label = "+$stepLabel",
                    selected = false,
                    activeColor = accent,
                    inactiveColor = accent,
                    onClick = { onChange((value + step).coerceIn(range.start, range.endInclusive)) }
                )
            }
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = accent.copy(alpha = 0.22f)
            )
        )
    }
}

@Composable
private fun SaveProfileDialog(
    onSave: (String, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    // ✨ v2.9.0: INCLUDE VOICES turns the save into a full voice-setup snapshot
    // (engine + primary/dialogue voices + dual-split mode) instead of a vibe-only preset.
    var includeVoiceSetup by remember { mutableStateOf(true) }
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MikaColors.PanelBg)
                .border(1.dp, MikaColors.NeonPink, RoundedCornerShape(12.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "> SAVE_VIBE_PRESET",
                color = MikaColors.NeonPink,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                fontSize = 12.sp
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text("e.g. Late Night Storytime", fontFamily = FontFamily.Monospace, fontSize = 11.sp) },
                singleLine = true,
                textStyle = TextStyle(color = MikaColors.CyanWhite, fontFamily = FontFamily.Monospace, fontSize = 12.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MikaColors.NeonPink,
                    unfocusedBorderColor = MikaColors.NeonPink.copy(alpha = 0.4f),
                    focusedContainerColor = MikaColors.DeepWellBg,
                    unfocusedContainerColor = MikaColors.DeepWellBg
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MikaTagPill(
                    label = if (includeVoiceSetup) "VOICES + SPLIT: INCLUDED" else "VOICES + SPLIT: TEXT ONLY",
                    selected = includeVoiceSetup,
                    activeColor = if (includeVoiceSetup) MikaColors.NeonPurple else MikaColors.DimText,
                    onClick = { includeVoiceSetup = !includeVoiceSetup }
                )
            }
            Text(
                text = if (includeVoiceSetup) {
                    "// Locks EVERYTHING speech: engine, primary + dialogue voices, split mode, pacing, pitch, narrator balance, benders, DSP rack, symbol shield and pause timing. Switching back restores all of it."
                } else {
                    "// Text-bender preset only: your current engine and voices carry over when you switch to it."
                },
                color = MikaColors.DimText,
                fontFamily = FontFamily.Monospace,
                fontSize = 8.5.sp,
                lineHeight = 12.sp
            )
            Text(
                text = "// Reusing an existing profile name updates it in place — no duplicates.",
                color = MikaColors.DimText,
                fontFamily = FontFamily.Monospace,
                fontSize = 8.5.sp,
                lineHeight = 12.sp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                MikaTagPill(label = "CANCEL", selected = true, activeColor = MikaColors.DimText, onClick = onDismiss)
                Spacer(modifier = Modifier.width(8.dp))
                MikaTagPill(label = "SAVE", selected = true, activeColor = MikaColors.NeonPink, onClick = { onSave(name, includeVoiceSetup) })
            }
        }
    }
}

/**
 * ✨ v2.9.0 PROFILE QUICK-SWITCH DROPDOWN ✨
 * Same collapsed-row / expanded-tray shape as the engine selector, but for voice-setup
 * profiles: the active setup (engine + voices + split), every saved profile, ACTIVE badge,
 * and a delete affordance restricted to user-created CUSTOM profiles.
 */
@Composable
private fun ProfileDropdownRow(
    profiles: List<PurrProfile>,
    activeProfile: PurrProfile,
    onSelect: (String) -> Unit,
    onUpdate: (String) -> Unit,
    onRequestDelete: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(MikaColors.NeonPurple.copy(alpha = 0.14f))
                .border(1.dp, MikaColors.NeonPurple, RoundedCornerShape(6.dp))
                .clickable { expanded = !expanded }
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MikaCyberIcon(type = CyberIconType.DUAL_MASKS, tint = MikaColors.NeonPurple, size = 14.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${activeProfile.name} [${activeProfile.badgeTag}]",
                    color = MikaColors.NeonPurple,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (activeProfile.carriesVoiceSetup) {
                        "// voice-setup snapshot: engine + voices + split restore with it"
                    } else {
                        "// vibe preset: voices carry over from your current setup"
                    },
                    color = MikaColors.DimText,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            MikaCyberIcon(
                type = if (expanded) CyberIconType.CHEVRON_DOWN else CyberIconType.CHEVRON_RIGHT,
                tint = MikaColors.NeonPurple,
                size = 12.dp
            )
        }

        if (expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(MikaColors.DeepWellBg)
                    .border(1.dp, MikaColors.NeonPurple.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                    .padding(vertical = 4.dp)
            ) {
                // ✨ v2.9.1: the bar lists ONLY the built-in DEFAULT baseline + the user's
                // own saved voice profiles. Vibe presets keep living in the Rulebook where they act
                // as text-bender personalities.
                val defaultSelected = activeProfile.id == DEFAULT_PROFILE_ID
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (defaultSelected) MikaColors.NeonPurple.copy(alpha = 0.16f) else Color.Transparent)
                        .clickable {
                            onSelect(DEFAULT_PROFILE_ID)
                            expanded = false
                        }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MikaCyberIcon(
                        type = if (defaultSelected) CyberIconType.CHECK else CyberIconType.DUAL_MASKS,
                        tint = MikaColors.NeonPurple,
                        size = 12.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "DEFAULT",
                            color = if (defaultSelected) MikaColors.NeonPurple else MikaColors.CyanWhite,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "// built-in baseline benders, your current voices carry over",
                            color = MikaColors.DimText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 8.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (defaultSelected) {
                        Text(
                            text = stringResource(R.string.status_active),
                            color = MikaColors.NeonPurple,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 8.5.sp,
                            letterSpacing = 1.0.sp
                        )
                    }
                }
                val customProfiles = profiles.filter { it.badgeTag == "CUSTOM" }
                if (customProfiles.isEmpty()) {
                    Text(
                        text = "// No saved voice profiles yet — tap + SAVE_PROFILE to lock in your current setup.",
                        color = MikaColors.DimText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 8.5.sp,
                        lineHeight = 12.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                customProfiles.forEach { profile ->
                    val isSelected = profile.id == activeProfile.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isSelected) MikaColors.NeonPurple.copy(alpha = 0.16f) else Color.Transparent)
                            .clickable {
                                onSelect(profile.id)
                                expanded = false
                            }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MikaCyberIcon(
                            type = if (isSelected) CyberIconType.CHECK else CyberIconType.DUAL_MASKS,
                            tint = MikaColors.NeonPurple,
                            size = 12.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${profile.name} [${profile.badgeTag}]",
                                color = if (isSelected) MikaColors.NeonPurple else MikaColors.CyanWhite,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (profile.carriesVoiceSetup) "// restores saved engine + voices + split" else "// vibe preset",
                                color = MikaColors.DimText,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 8.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (!isSelected) {
                            // ✨ v2.9.1 LOCK-IN: pushes the CURRENT setup into this profile.
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .border(1.dp, MikaColors.TerminalGreen.copy(alpha = 0.55f), RoundedCornerShape(4.dp))
                                    .clickable { onUpdate(profile.id) }
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "UPDATE",
                                    color = MikaColors.TerminalGreen,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 8.sp,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                        if (profile.badgeTag == "CUSTOM" && !isSelected) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .border(1.dp, MikaColors.DangerRed.copy(alpha = 0.55f), RoundedCornerShape(4.dp))
                                    .clickable { onRequestDelete(profile.id) }
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                MikaCyberIcon(type = CyberIconType.CLOSE, tint = MikaColors.DangerRed, size = 10.dp)
                            }
                        }
                        if (isSelected) {
                            Text(
                                text = stringResource(R.string.status_active),
                                color = MikaColors.NeonPurple,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Black,
                                fontSize = 8.5.sp,
                                letterSpacing = 1.0.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * ✨ v2.9.0 ENHANCEMENTS MASTER BYPASS DIALOG ✨
 * MIKA's own voice explains exactly what the wand mutes, what stays protected, and points at
 * saving the raw read as a voice profile if it is a preference rather than an escape hatch.
 */
@Composable
private fun EnhancementsBypassDialog(
    bypassActive: Boolean,
    onToggle: () -> Unit,
    onDismiss: () -> Unit
) {
    val accent = if (bypassActive) MikaColors.DangerRed else MikaColors.SsrGold
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MikaColors.PanelBg)
                .border(1.dp, accent, RoundedCornerShape(12.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MikaCyberIcon(type = CyberIconType.WAND_SPARK, tint = accent, size = 15.dp)
                Text(
                    text = "> ENHANCEMENTS_MASTER_BYPASS",
                    color = accent,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp
                )
            }
            Text(
                text = "Master, this switch mutes every OPTIONAL speech enhancer in one tap: the slang translator, honorifics, organic stutters, sentiment acting, MIKASTOP dramatic pauses, and the whole DSP rack (EQ, reverb, effects). Your voice model itself is untouched. What you hear becomes the raw, unmodified read.",
                color = MikaColors.CyanWhite.copy(alpha = 0.88f),
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                lineHeight = 14.sp
            )
            Text(
                text = "The protective hygiene stays on: emoji stripping, the symbol shield, and punctuation repair. Nothing hallucinates; it just stops performing.",
                color = MikaColors.CyanWhite.copy(alpha = 0.88f),
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                lineHeight = 14.sp
            )
            Text(
                text = "// Tip: if you simply prefer the un-enhanced sound, SAVE it as a voice profile instead. Raw mode and full P.U.R.R. mode sit one tap apart, and your setup round-trips.",
                color = MikaColors.SsrGold,
                fontFamily = FontFamily.Monospace,
                fontSize = 9.5.sp,
                lineHeight = 13.sp
            )
            Text(
                text = if (bypassActive) "STATE: ACTIVE // raw voice mode is ON" else "STATE: OFF // full P.U.R.R. experience",
                color = accent,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                fontSize = 9.sp,
                letterSpacing = 0.8.sp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                MikaTagPill(label = "CLOSE", selected = true, activeColor = MikaColors.DimText, onClick = onDismiss)
                Spacer(modifier = Modifier.width(8.dp))
                if (bypassActive) {
                    MikaTagPill(label = "RESTORE ENHANCEMENTS", selected = true, activeColor = MikaColors.TerminalGreen, onClick = {
                        onToggle()
                        onDismiss()
                    })
                } else {
                    MikaTagPill(label = "BYPASS ALL", selected = true, activeColor = MikaColors.DangerRed, onClick = {
                        onToggle()
                        onDismiss()
                    })
                }
            }
        }
    }
}

/**
 * ✨ v2.9.0 DELETE PROFILE CONFIRM ✨ custom saves only; built-ins never reach this dialog.
 */
@Composable
private fun ConfirmDeleteProfileDialog(
    profileName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MikaColors.PanelBg)
                .border(1.dp, MikaColors.DangerRed, RoundedCornerShape(12.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "> DELETE_PROFILE?",
                color = MikaColors.DangerRed,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                fontSize = 12.sp
            )
            Text(
                text = "Delete the saved profile [$profileName]? Your voices and engine choice stay untouched; only this custom save is removed.",
                color = MikaColors.CyanWhite.copy(alpha = 0.88f),
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                lineHeight = 14.sp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                MikaTagPill(label = "CANCEL", selected = true, activeColor = MikaColors.DimText, onClick = onDismiss)
                Spacer(modifier = Modifier.width(8.dp))
                MikaTagPill(label = "DELETE", selected = true, activeColor = MikaColors.DangerRed, onClick = onConfirm)
            }
        }
    }
}

@Composable
private fun HeaderResidencyBar(
    purrActive: Boolean,
    residency: TtsBackendRouter.ResidencySnapshot,
    targetLabel: String,
    onClick: () -> Unit
) {
    val coldSlate = Color(0xFF6E8496)
    val rowModifier = Modifier
        .fillMaxWidth()
        .height(16.dp)
        .clip(RoundedCornerShape(4.dp))
        .clickable(onClick = onClick)

    when {
        !purrActive -> {
            Row(
                modifier = rowModifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(5.5.dp)
                        .clip(CircleShape)
                        .border(1.dp, coldSlate.copy(alpha = 0.50f), CircleShape)
                )
                Text(
                    text = "COLD: PURR Bypassed",
                    color = coldSlate.copy(alpha = 0.68f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        residency.isWarming -> {
            val warmingAnim = rememberInfiniteTransition(label = "warmingEngineHeat")
            val heatPulse by warmingAnim.animateFloat(
                initialValue = 0.55f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 550, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "heatPulse"
            )
            val warmGlow = MikaColors.MikaAmber.copy(alpha = 0.80f * heatPulse)
            Row(
                modifier = rowModifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(MikaColors.MikaAmber.copy(alpha = heatPulse))
                )
                Text(
                    text = "WARMING: ${residency.warmingLabel ?: targetLabel}…",
                    style = TextStyle(
                        color = MikaColors.MikaAmber.copy(alpha = 0.82f + 0.18f * heatPulse),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp,
                        shadow = Shadow(
                            color = warmGlow,
                            offset = Offset.Zero,
                            blurRadius = 6f + 6f * heatPulse
                        )
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        residency.residentLabel != null -> {
            val timerText = when {
                residency.remainingSeconds < 0 -> "PIN∞"
                residency.remainingSeconds > 0 -> "%d:%02d".format(
                    residency.remainingSeconds / 60,
                    residency.remainingSeconds % 60
                )
                else -> "0:00"
            }
            val fireTransition = rememberInfiniteTransition(label = "hotEngineFire")
            val flameMix by fireTransition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 860, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "flameMix"
            )
            val emberPulse by fireTransition.animateFloat(
                initialValue = 0.45f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 540, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "emberPulse"
            )
            val flameTextColor = lerp(Color(0xFFFF6D1C), Color(0xFFFFDF73), flameMix)
            val flameGlowColor = lerp(Color(0xFFFF2A00), Color(0xFFFF9100), flameMix)
                .copy(alpha = 0.90f * emberPulse)

            Row(
                modifier = rowModifier
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFFFF3D00).copy(alpha = 0.16f * emberPulse),
                                Color(0xFFFF9100).copy(alpha = 0.06f * flameMix),
                                Color.Transparent
                            )
                        )
                    )
                    .padding(horizontal = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier.size(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFFFF6D00).copy(alpha = 0.85f * emberPulse),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFF3B0))
                    )
                }
                Text(
                    text = "HOT: ${residency.residentLabel} ($timerText)",
                    style = TextStyle(
                        color = flameTextColor,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        fontSize = 9.5.sp,
                        letterSpacing = 0.3.sp,
                        shadow = Shadow(
                            color = flameGlowColor,
                            offset = Offset.Zero,
                            blurRadius = 7f + 13f * emberPulse
                        )
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        else -> {
            Row(
                modifier = rowModifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(5.5.dp)
                        .clip(CircleShape)
                        .border(1.dp, coldSlate.copy(alpha = 0.55f), CircleShape)
                )
                Text(
                    text = "COLD: $targetLabel",
                    color = coldSlate.copy(alpha = 0.68f),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Normal,
                    fontSize = 9.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun QuickResidencyFlushDialog(
    residency: TtsBackendRouter.ResidencySnapshot,
    targetLabel: String,
    canWarmTarget: Boolean,
    onWarm: () -> Unit,
    onFlush: () -> Unit,
    onDismiss: () -> Unit
) {
    val isHot = residency.residentLabel != null
    val borderAccent = if (isHot) Color(0xFFFF6D1C) else MikaColors.NeonCyan.copy(alpha = 0.55f)
    val timerText = when {
        residency.remainingSeconds < 0 -> "PIN∞"
        residency.remainingSeconds > 0 -> "%d:%02d".format(
            residency.remainingSeconds / 60,
            residency.remainingSeconds % 60
        )
        else -> "0:00"
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MikaColors.PanelBg)
                .border(1.dp, borderAccent, RoundedCornerShape(12.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (isHot) "> FLUSH_RAM_/_VRAM?" else "> ENGINE_MEMORY // COLD",
                color = if (isHot) Color(0xFFFF9E40) else MikaColors.NeonCyan,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                fontSize = 12.sp
            )
            Text(
                text = if (isHot) {
                    "HOT: ${residency.residentLabel} ($timerText)"
                } else {
                    "COLD: $targetLabel"
                },
                color = if (isHot) Color(0xFFFFD166) else Color(0xFF7B93A6),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (isHot) {
                    "Flush loaded neural TTS weights from device RAM / GPU VRAM now?"
                } else {
                    "No neural weights are holding RAM/VRAM right now. Want to run a clean memory flush anyway?"
                },
                color = MikaColors.CyanWhite.copy(alpha = 0.85f),
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                lineHeight = 14.sp
            )
            Text(
                text = "// Tip: Slam TOOL-06 in Cartridge Bay for custom timers & Always-Hot mode.",
                color = MikaColors.DimText,
                fontFamily = FontFamily.Monospace,
                fontSize = 8.5.sp,
                lineHeight = 12.sp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MikaTagPill(
                    label = "CANCEL",
                    selected = false,
                    activeColor = MikaColors.DimText,
                    onClick = onDismiss
                )
                if (!isHot && canWarmTarget) {
                    MikaTagPill(
                        label = "WARM",
                        selected = true,
                        activeColor = MikaColors.TerminalGreen,
                        onClick = {
                            onWarm()
                            onDismiss()
                        }
                    )
                }
                MikaTagPill(
                    label = "FLUSH RAM/VRAM",
                    selected = true,
                    activeColor = MikaColors.DangerRed,
                    onClick = {
                        onFlush()
                        onDismiss()
                    }
                )
            }
        }
    }
}

// ✨ v2.9.1: the built-in baseline profile the DEFAULT row maps to.
private const val DEFAULT_PROFILE_ID = "gachaswipe_default"
