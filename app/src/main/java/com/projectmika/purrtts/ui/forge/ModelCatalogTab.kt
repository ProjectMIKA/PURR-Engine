package com.projectmika.purrtts.ui.forge

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.projectmika.purrtts.R
import com.projectmika.purrtts.core.purr.CartridgeCategory
import com.projectmika.purrtts.core.purr.languageEndonym
import com.projectmika.purrtts.core.purr.matchesLanguageFilter
import com.projectmika.purrtts.core.purr.specLanguages
import com.projectmika.purrtts.core.purr.CartridgeFilterMode
import com.projectmika.purrtts.core.purr.CartridgeSortMode
import com.projectmika.purrtts.core.purr.DownloadState
import com.projectmika.purrtts.core.purr.PurrDefaultPresets
import com.projectmika.purrtts.core.purr.ModelBundleSpec
import com.projectmika.purrtts.core.purr.ModelBundleState
import com.projectmika.purrtts.core.purr.PurrForgeState
import com.projectmika.purrtts.core.purr.PurrNativeGates
import com.projectmika.purrtts.ui.theme.CyberIconType
import com.projectmika.purrtts.ui.theme.MikaColors
import com.projectmika.purrtts.ui.theme.MikaCyberIcon
import com.projectmika.purrtts.ui.theme.MikaGlowPanel
import com.projectmika.purrtts.ui.theme.MikaTagPill
import com.projectmika.purrtts.ui.theme.localizedSpecDescription
import com.projectmika.purrtts.ui.theme.localizedSpecSubtitle

/**
 * ✨ TAB 3: RETRO CYBERDECK CARTRIDGE BAY (TTS MODULES & TOOL MODULES) ✨
 * Mirrors GachaSwipe's `> EXPANSION_BAY // ROM_CARTRIDGES` design:
 * - Dual Category Switcher (`TTS MODULES` vs `TOOLS`)
 * - Interactive Cyberdeck Motherboard Pin Rack Visualizer
 * - Physical Molded Cartridges with nested Expansion Sub-Cartridges (`SUB-02A/B` & `SUB-05A..F`)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ModelCatalogTab(
    forgeState: PurrForgeState,
    modelCatalog: List<ModelBundleSpec>,
    selectedCategory: CartridgeCategory,
    onSelectCategory: (CartridgeCategory) -> Unit,
    viewModel: TtsForgeViewModel,
    onJumpToVoiceSelector: (String) -> Unit,
    onOpenCloneStudio: () -> Unit,
    onOpenModulesTab: () -> Unit
) {
    val mainCatalog = remember(modelCatalog) { modelCatalog.filter { !it.isSubCartridge } }
    // ✨ TAXONOMY LAW (v2.7.1): a spec appears in a tab when it IS its primary category OR it
    // opted into the tab via additionalCategories (cross-listing — ids/state stay single).
    fun specsFor(category: CartridgeCategory): List<ModelBundleSpec> = mainCatalog.filter {
        it.category == category || category in it.additionalCategories
    }
    val ttsCatalog = remember(mainCatalog) { specsFor(CartridgeCategory.TTS) }
    val cloningCatalog = remember(mainCatalog) { specsFor(CartridgeCategory.CLONING) }
    val appsCatalog = remember(mainCatalog) { specsFor(CartridgeCategory.APPS) }
    val toolsCatalog = remember(mainCatalog) { specsFor(CartridgeCategory.TOOLS) }
    val categoryCatalog = remember(ttsCatalog, cloningCatalog, appsCatalog, toolsCatalog, selectedCategory) {
        when (selectedCategory) {
            CartridgeCategory.TTS -> ttsCatalog
            CartridgeCategory.CLONING -> cloningCatalog
            CartridgeCategory.APPS -> appsCatalog
            CartridgeCategory.TOOLS -> toolsCatalog
        }
    }
    val subCartridgesByParent = remember(modelCatalog) {
        modelCatalog.filter { it.isSubCartridge && !it.parentCartridgeId.isNullOrBlank() }
            .groupBy { it.parentCartridgeId!! }
    }
    // ✨ TAXONOMY LAW (v2.7.1): cross-listed chips whose PARENT hub lives in another tab render
    // standalone in this one (SUB-18C ZONOS3 Clone Chip in CLONE) — one spec, one home, no dupes.
    val foreignCrossListedSubs = remember(modelCatalog, selectedCategory) {
        modelCatalog.filter { sub ->
            sub.isSubCartridge &&
                selectedCategory in sub.additionalCategories &&
                modelCatalog.none { parent ->
                    parent.id == sub.parentCartridgeId && parent.category == selectedCategory
                }
        }
    }
    fun isSpecOrStandaloneSubInstalled(spec: ModelBundleSpec): Boolean {
        if (spec.isBuiltInOsCartridge || forgeState.modelStates[spec.id]?.state == DownloadState.INSTALLED) {
            return true
        }
        val childSubs = subCartridgesByParent[spec.id].orEmpty()
        return childSubs.any { sub ->
            sub.id !in setOf("rom_kokoro_npu_g2p", "rom_kokoro_litert") &&
                forgeState.modelStates[sub.id]?.state == DownloadState.INSTALLED
        }
    }
    val sortMode = forgeState.catalogSortMode
    val filterMode = forgeState.catalogFilterMode
    // ✨ LANG FILTER (v2.13.02): "ALL" or an ISO 639 prefix. Languages are DERIVED from
    // the built-in voice catalog (hub containers inherit sub-cartridges; CORE_OS is
    // universal) — see languagePrefix/specLanguages/matchesLanguageFilter in PurrModels.
    val languageFilter = forgeState.catalogLanguageFilter
    val languageFilterActive = languageFilter != "ALL"
    val builtInVoices = remember { PurrDefaultPresets.builtInVoices() }
    val specLanguageMap = remember(categoryCatalog, builtInVoices) {
        categoryCatalog.associate { it.id to specLanguages(it, categoryCatalog, builtInVoices) }
    }
    val visibleCatalog = remember(categoryCatalog, sortMode, filterMode, languageFilter, specLanguageMap, forgeState.modelStates, forgeState.slottedCartridges) {
        val filtered = categoryCatalog.filter { spec ->
            val installed = isSpecOrStandaloneSubInstalled(spec)
            val slotted = installed && spec.id in forgeState.slottedCartridges
            val filterOk = when (filterMode) {
                CartridgeFilterMode.ALL -> true
                CartridgeFilterMode.DOWNLOADED -> installed
                CartridgeFilterMode.NOT_DOWNLOADED -> !installed
                CartridgeFilterMode.SLOTTED -> slotted
            }
            filterOk && matchesLanguageFilter(spec, specLanguageMap[spec.id].orEmpty(), languageFilter)
        }
        when (sortMode) {
            CartridgeSortMode.BAY_ORDER -> filtered
            CartridgeSortMode.NAME -> filtered.sortedBy { it.name.lowercase() }
            CartridgeSortMode.SIZE -> filtered.sortedBy { it.approximateSizeMb }
            CartridgeSortMode.NEWEST -> filtered.sortedByDescending { it.releaseOrder }
        }
    }
    // Collapsible sub-modules: only main cartridges show initially; users tap a parent's obvious
    // expansion drawer to reveal and manage its nested sub-modules.
    // v2.10.2: MIKA-1's voice-tier drawer starts OPEN - her tiers are the point of the card.
    var expandedSubMenus by remember { mutableStateOf(setOf(PurrDefaultPresets.MIKA_VOICE_MODULE_ID)) }
    val slottedCount = visibleCatalog.count { it.id in forgeState.slottedCartridges }
    val busLoadPct = if (visibleCatalog.isNotEmpty()) (slottedCount * 100) / visibleCatalog.size else 0
    val categoryAccent = when (selectedCategory) {
        CartridgeCategory.TTS -> MikaColors.NeonCyan
        CartridgeCategory.CLONING -> MikaColors.NeonPurple
        CartridgeCategory.APPS -> MikaColors.SsrGold
        CartridgeCategory.TOOLS -> MikaColors.NeonPink
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {

        // 0. 4-Category Switcher: TTS | CLONE | APPS | TOOLS
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            val categoryTabs = listOf(
                Triple(CartridgeCategory.TTS, "TTS (${ttsCatalog.size})", CyberIconType.MIC_WAVE to MikaColors.TerminalGreen),
                Triple(CartridgeCategory.CLONING, "CLONE (${cloningCatalog.size})", CyberIconType.DNA_CLONE to MikaColors.NeonPurple),
                Triple(CartridgeCategory.APPS, "APPS (${appsCatalog.size})", CyberIconType.WINDOW_FRAME to MikaColors.SsrGold),
                Triple(CartridgeCategory.TOOLS, "TOOLS (${toolsCatalog.size})", CyberIconType.WRENCH_TOOL to MikaColors.NeonPink)
            )
            categoryTabs.forEach { (cat, label, iconAndAccent) ->
                val isSelected = selectedCategory == cat
                val (icon, activeColor) = iconAndAccent
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isSelected) activeColor.copy(alpha = 0.16f) else MikaColors.PanelBg)
                        .border(1.5.dp, if (isSelected) activeColor else MikaColors.SubtleBorder, RoundedCornerShape(6.dp))
                        .clickable { onSelectCategory(cat) }
                        .padding(horizontal = 4.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MikaCyberIcon(type = icon, tint = if (isSelected) activeColor else MikaColors.DimText, size = 11.dp)
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = label,
                        color = if (isSelected) activeColor else MikaColors.DimText,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        fontSize = 8.5.sp,
                        letterSpacing = 0.2.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 1. Cyberdeck Motherboard Pin Rack Visualizer
        MikaGlowPanel(accent = categoryAccent) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MikaCyberIcon(
                        type = when (selectedCategory) {
                            CartridgeCategory.TTS -> CyberIconType.BUS_PLUG
                            CartridgeCategory.CLONING -> CyberIconType.DNA_CLONE
                            CartridgeCategory.APPS -> CyberIconType.WINDOW_FRAME
                            CartridgeCategory.TOOLS -> CyberIconType.WRENCH_TOOL
                        },
                        tint = categoryAccent,
                        size = 12.dp
                    )
                    Text(
                        text = when (selectedCategory) {
                            CartridgeCategory.TTS -> "TTS_BUS // ${categoryCatalog.size}-BAY RACK"
                            CartridgeCategory.CLONING -> "CLONE_BUS // ${categoryCatalog.size}-BAY RACK"
                            CartridgeCategory.APPS -> "APP_BUS // ${categoryCatalog.size}-STUDIO RACK"
                            CartridgeCategory.TOOLS -> "TOOL_BUS // ${categoryCatalog.size}-MODULE RACK"
                        },
                        color = categoryAccent,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp
                    )
                }
                Text(
                    text = stringResource(R.string.catalog_bus_counter, slottedCount, visibleCatalog.size, busLoadPct),
                    color = if (slottedCount > 0) MikaColors.TerminalGreen else MikaColors.DimText,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Interactive Multi-Row Motherboard Bay Rack (max 8 bays per row)
            val rackRows = remember(visibleCatalog) { visibleCatalog.chunked(8) }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(MikaColors.DeepWellBg)
                    .border(1.dp, MikaColors.SubtleBorder, RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                rackRows.forEachIndexed { rowIdx, rowSpecs ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        rowSpecs.forEachIndexed { colIdx, spec ->
                            val globalIdx = rowIdx * 8 + colIdx
                            val isInstalled = isSpecOrStandaloneSubInstalled(spec)
                            val isSlotted = spec.id in forgeState.slottedCartridges
                            val accent = MikaColors.resolveAccent(Color(spec.accentHex))

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        if (isSlotted) accent.copy(alpha = 0.22f)
                                        else MikaColors.PrimaryText.copy(alpha = 0.04f)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isSlotted) accent else if (isInstalled) accent.copy(alpha = 0.35f) else MikaColors.SubtleBorder,
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                    .clickable {
                                        if (isInstalled) {
                                            viewModel.toggleCartridgeSlotted(spec, !isSlotted)
                                        } else {
                                            viewModel.showToast("${spec.romCode}: Tap DOWNLOAD below first!")
                                        }
                                    }
                                    .padding(vertical = 4.dp, horizontal = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(10.dp)
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(if (isSlotted) accent else MikaColors.DimText.copy(alpha = 0.3f))
                                )
                                Text(
                                    text = when (selectedCategory) {
                                        CartridgeCategory.TTS -> "%02d".format(globalIdx + 1)
                                        CartridgeCategory.CLONING -> "C${globalIdx + 1}"
                                        CartridgeCategory.APPS -> "A${globalIdx + 1}"
                                        CartridgeCategory.TOOLS -> "T${globalIdx + 1}"
                                    },
                                    color = if (isSlotted) MikaColors.PrimaryText else MikaColors.DimText,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 8.sp
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.7f)
                                        .height(3.dp)
                                        .background(if (isSlotted) MikaColors.SsrGold else MikaColors.SubtleBorder.copy(alpha = 0.45f))
                                )
                            }
                        }
                        if (rackRows.size > 1 && rowSpecs.size < 8) {
                            repeat(8 - rowSpecs.size) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(MikaColors.PrimaryText.copy(alpha = 0.02f))
                                        .border(1.dp, MikaColors.SubtleBorder.copy(alpha = 0.45f), RoundedCornerShape(4.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "--",
                                        color = MikaColors.DimText.copy(alpha = 0.4f),
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 8.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = when (selectedCategory) {
                    CartridgeCategory.TTS -> stringResource(R.string.category_tts_desc)
                    CartridgeCategory.CLONING -> stringResource(R.string.category_cloning_desc)
                    CartridgeCategory.APPS -> stringResource(R.string.category_apps_desc)
                    CartridgeCategory.TOOLS -> stringResource(R.string.category_tools_desc)
                },
                color = MikaColors.DimText,
                fontFamily = FontFamily.Monospace,
                fontSize = 9.5.sp,
                lineHeight = 14.sp
            )
        }

        // 1b. Sleek Single-Row Cyberdeck HUD Bar for Filter & Sort Dropdowns (persisted)
        var filterMenuOpen by remember { mutableStateOf(false) }
        var sortMenuOpen by remember { mutableStateOf(false) }
        var langMenuOpen by remember { mutableStateOf(false) }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 40.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MikaColors.PanelBg)
                .border(1.dp, categoryAccent.copy(alpha = 0.42f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(categoryAccent.copy(alpha = 0.14f))
                    .border(0.8.dp, categoryAccent.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${visibleCatalog.size}/${categoryCatalog.size}",
                    color = categoryAccent,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    fontSize = 9.sp,
                    maxLines = 1
                )
            }

            // FILTER HUD Dropdown
            Box(modifier = Modifier.weight(1f)) {
                val filterActive = filterMode != CartridgeFilterMode.ALL
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 32.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (filterActive) categoryAccent.copy(alpha = 0.14f) else MikaColors.DeepWellBg)
                        .border(
                            width = 1.dp,
                            color = if (filterActive) categoryAccent else MikaColors.SubtleBorder,
                            shape = RoundedCornerShape(5.dp)
                        )
                        .clickable { filterMenuOpen = true }
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "FLT: ${filterMode.label}",
                        color = if (filterActive) categoryAccent else MikaColors.PrimaryText,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    MikaCyberIcon(
                        type = if (filterMenuOpen) CyberIconType.CHEVRON_UP else CyberIconType.CHEVRON_DOWN,
                        tint = if (filterActive) categoryAccent else MikaColors.DimText,
                        size = 10.dp
                    )
                }
                DropdownMenu(
                    expanded = filterMenuOpen,
                    onDismissRequest = { filterMenuOpen = false },
                    modifier = Modifier
                        .background(MikaColors.PanelBg)
                        .border(1.dp, categoryAccent.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                ) {
                    CartridgeFilterMode.entries.forEach { mode ->
                        val selected = mode == filterMode
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (selected) "✓ ${mode.label}" else mode.label,
                                    color = if (selected) categoryAccent else MikaColors.PrimaryText,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = if (selected) FontWeight.Black else FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            },
                            onClick = {
                                viewModel.setCatalogFilterMode(mode)
                                filterMenuOpen = false
                            }
                        )
                    }
                }
            }

                // ✨ LANG FILTER (v2.13.02) — third HUD rail control: ALL or an ISO 639
                // prefix. Options derive from languages actually present in this category,
                // labeled with ENDONYMS (self-translating, never localized).
                Box(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 32.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(if (languageFilterActive) MikaColors.TerminalGreen.copy(alpha = 0.14f) else MikaColors.DeepWellBg)
                            .border(
                                width = 1.dp,
                                color = if (languageFilterActive) MikaColors.TerminalGreen else MikaColors.SubtleBorder,
                                shape = RoundedCornerShape(5.dp)
                            )
                            .clickable { langMenuOpen = true }
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "LANG: ${if (languageFilterActive) languageEndonym(languageFilter) else "ALL"}",
                            color = if (languageFilterActive) MikaColors.TerminalGreen else MikaColors.PrimaryText,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        MikaCyberIcon(
                            type = if (langMenuOpen) CyberIconType.CHEVRON_UP else CyberIconType.CHEVRON_DOWN,
                            tint = if (languageFilterActive) MikaColors.TerminalGreen else MikaColors.DimText,
                            size = 10.dp
                        )
                    }
                    DropdownMenu(
                        expanded = langMenuOpen,
                        onDismissRequest = { langMenuOpen = false },
                        modifier = Modifier
                            .background(MikaColors.PanelBg)
                            .border(1.dp, MikaColors.TerminalGreen.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (!languageFilterActive) "✓ ALL" else "ALL",
                                    color = if (!languageFilterActive) MikaColors.TerminalGreen else MikaColors.PrimaryText,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = if (!languageFilterActive) FontWeight.Black else FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            },
                            onClick = {
                                viewModel.setCatalogLanguageFilter("ALL")
                                langMenuOpen = false
                            }
                        )
                        val availableLanguages = specLanguageMap.values.flatten().toSet().sorted()
                        availableLanguages.forEach { code ->
                            val selected = code == languageFilter
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = if (selected) "✓ ${languageEndonym(code)}" else languageEndonym(code),
                                        color = if (selected) MikaColors.TerminalGreen else MikaColors.PrimaryText,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = if (selected) FontWeight.Black else FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                },
                                onClick = {
                                    viewModel.setCatalogLanguageFilter(code)
                                    langMenuOpen = false
                                }
                            )
                        }
                    }
                }
            // SORT HUD Dropdown
            Box(modifier = Modifier.weight(1f)) {
                val sortActive = sortMode != CartridgeSortMode.BAY_ORDER
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 32.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (sortActive) MikaColors.SsrGold.copy(alpha = 0.14f) else MikaColors.DeepWellBg)
                        .border(
                            width = 1.dp,
                            color = if (sortActive) MikaColors.SsrGold else MikaColors.SubtleBorder,
                            shape = RoundedCornerShape(5.dp)
                        )
                        .clickable { sortMenuOpen = true }
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SRT: ${sortMode.label}",
                        color = if (sortActive) MikaColors.SsrGold else MikaColors.PrimaryText,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    MikaCyberIcon(
                        type = if (sortMenuOpen) CyberIconType.CHEVRON_UP else CyberIconType.CHEVRON_DOWN,
                        tint = if (sortActive) MikaColors.SsrGold else MikaColors.DimText,
                        size = 10.dp
                    )
                }
                DropdownMenu(
                    expanded = sortMenuOpen,
                    onDismissRequest = { sortMenuOpen = false },
                    modifier = Modifier
                        .background(MikaColors.PanelBg)
                        .border(1.dp, MikaColors.SsrGold.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                ) {
                    CartridgeSortMode.entries.forEach { mode ->
                        val selected = mode == sortMode
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (selected) "✓ ${mode.label}" else mode.label,
                                    color = if (selected) MikaColors.SsrGold else MikaColors.PrimaryText,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = if (selected) FontWeight.Black else FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            },
                            onClick = {
                                viewModel.setCatalogSortMode(mode)
                                sortMenuOpen = false
                            }
                        )
                    }
                }
            }

            if (filterMode != CartridgeFilterMode.ALL || sortMode != CartridgeSortMode.BAY_ORDER || languageFilterActive) {
                Box(
                    modifier = Modifier
                        .heightIn(min = 32.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(MikaColors.MikaAmber.copy(alpha = 0.14f))
                        .border(1.dp, MikaColors.MikaAmber.copy(alpha = 0.6f), RoundedCornerShape(5.dp))
                        .clickable {
                            viewModel.setCatalogFilterMode(CartridgeFilterMode.ALL)
                            viewModel.setCatalogSortMode(CartridgeSortMode.BAY_ORDER)
                            viewModel.setCatalogLanguageFilter("ALL")
                        }
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "×",
                        color = MikaColors.MikaAmber,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // ✨ SYSTEM ENGINE TIP (v2.13.02): the free international reach — RHVoice (ru/tt/ky/
        // ka…) and eSpeak-NG (~140 langs) are Android SYSTEM engines; CORE_OS discovers their
        // voices automatically through the existing bridge.
        if (languageFilterActive) {
            Text(
                text = stringResource(R.string.catalog_system_engine_tip),
                color = MikaColors.DimText,
                fontFamily = FontFamily.Monospace,
                fontSize = 8.5.sp,
                lineHeight = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (visibleCatalog.isEmpty()) {
            MikaGlowPanel(accent = MikaColors.MikaAmber) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "// No cartridges match filter [${filterMode.label}].",
                        color = MikaColors.DimText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.5.sp,
                        modifier = Modifier.weight(1f)
                    )
                    MikaTagPill(
                        label = "SHOW ALL",
                        selected = true,
                        activeColor = MikaColors.MikaAmber,
                        onClick = { viewModel.setCatalogFilterMode(CartridgeFilterMode.ALL) }
                    )
                }
            }
        }

        // 2. Physical Molded Cartridge Cards for Active Category
        visibleCatalog.forEach { spec ->
            // ✨ v2.10.2: MIKA-1 renders through the STANDARD main-card path like every
            // other cartridge. Her only specials: the RGB signature border (draw-phase),
            // the pawprint glyph in her code chip, and voice-tier chips in her drawer.
            val isMikaModule = spec.id == PurrDefaultPresets.MIKA_VOICE_MODULE_ID
            val bundleState = forgeState.modelStates[spec.id] ?: ModelBundleState(specId = spec.id)
            val childSubs = subCartridgesByParent[spec.id].orEmpty()
            val standaloneSubInstalled = childSubs.any { sub ->
                sub.id !in setOf("rom_kokoro_npu_g2p", "rom_kokoro_litert") &&
                    forgeState.modelStates[sub.id]?.state == DownloadState.INSTALLED
            }
            val isInstalled = spec.isBuiltInOsCartridge ||
                bundleState.state == DownloadState.INSTALLED ||
                standaloneSubInstalled
            val isSlotted = isInstalled && spec.id in forgeState.slottedCartridges
            val isAppCartridge = spec.isBuiltInOsCartridge && spec.category == CartridgeCategory.APPS
            val isToolCartridge = spec.isBuiltInOsCartridge && (
                spec.category == CartridgeCategory.TOOLS ||
                    spec.category == CartridgeCategory.APPS ||
                    spec.id == "tool_clone_studio"
                )
            val isCloningCartridge = spec.category == CartridgeCategory.CLONING
            val accent = MikaColors.resolveAccent(Color(spec.accentHex))
            val sizeLabel = when {
                isToolCartridge -> "OS_MODULE"
                spec.isBuiltInOsCartridge -> "BUILT-IN"
                spec.isHubContainer -> "MULTI-ENGINE HUB"
                else -> "${spec.approximateSizeMb}MB"
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Molded Cartridge Chassis
                val chassisShape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 3.dp, bottomEnd = 3.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (isMikaModule) Modifier.mikaRgbSignatureBorder() else Modifier)
                        .clip(chassisShape)
                        .background(
                            Brush.verticalGradient(
                                if (isSlotted || isMikaModule) listOf(MikaColors.HousingTop, MikaColors.CardViolet, MikaColors.PanelBg)
                                else listOf(MikaColors.RaisedCardBg, MikaColors.PanelBg)
                            )
                        )
                        .border(
                            width = if (isMikaModule) 1.dp else if (isSlotted) 2.dp else 1.5.dp,
                            color = if (isMikaModule) accent.copy(alpha = 0.45f) else if (isSlotted) accent else MikaColors.SubtleBorder,
                            shape = chassisShape
                        )
                        .padding(start = 12.dp, end = 12.dp, top = 10.dp)
                ) {
                    // Grip Ridges + Screw Boss
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(MikaColors.PanelBg)
                                .border(1.dp, MikaColors.SubtleBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            MikaCyberIcon(type = CyberIconType.SCREW_BOSS, tint = MikaColors.DimText, size = 9.dp)
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(if (isSlotted) accent.copy(alpha = 0.35f) else MikaColors.SubtleBorder))
                            Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(if (isSlotted) accent.copy(alpha = 0.22f) else MikaColors.SubtleBorder.copy(alpha = 0.6f)))
                            Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(if (isSlotted) accent.copy(alpha = 0.35f) else MikaColors.SubtleBorder))
                        }
                        Text(
                            text = when {
                                isToolCartridge -> "M.I.K.A.-OS"
                                isCloningCartridge -> "M.I.K.A.-CLN"
                                else -> "M.I.K.A.-ROM"
                            },
                            color = if (isSlotted) accent else MikaColors.DimText,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 8.sp,
                            letterSpacing = 1.0.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Recessed Glossy Cartridge Sticker Label
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSlotted) accent.copy(alpha = 0.12f) else MikaColors.DeepWellBg)
                            .border(
                                1.dp,
                                if (isSlotted) accent else MikaColors.SubtleBorder,
                                RoundedCornerShape(6.dp)
                            )
                    ) {
                        // Metallic Top Header Band
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isSlotted) accent.copy(alpha = 0.85f) else MikaColors.PrimaryText.copy(alpha = 0.06f))
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(if (isSlotted) MikaColors.PrimaryText.copy(alpha = 0.9f) else MikaColors.VoidBg.copy(alpha = 0.55f))
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    // ✨ v2.10.2: her signature pawprint replaces a bay-number
                                    // badge - there is only one of her.
                                    if (isMikaModule) {
                                        MikaCyberIcon(
                                            type = CyberIconType.PAW_PRINT,
                                            tint = if (isSlotted) MikaColors.VoidBg else accent,
                                            size = 10.dp
                                        )
                                    }
                                    Text(
                                        text = spec.romCode,
                                        color = if (isSlotted) MikaColors.VoidBg else MikaColors.PrimaryText.copy(alpha = 0.78f),
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 10.sp
                                    )
                                }
                                Text(
                                    text = "// ${spec.badge} • $sizeLabel",
                                    color = if (isSlotted) MikaColors.VoidBg else MikaColors.DimText,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(MikaColors.DeepWellBg)
                                    .border(1.dp, if (isSlotted) MikaColors.TerminalGreen else MikaColors.SubtleBorder, RoundedCornerShape(3.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (isSlotted) MikaColors.TerminalGreen else if (isInstalled) MikaColors.MikaAmber else MikaColors.DimText.copy(alpha = 0.45f))
                                )
                                Text(
                                    text = when {
                                        isSlotted -> stringResource(R.string.status_slotted)
                                        isInstalled -> stringResource(R.string.status_ejected)
                                        else -> stringResource(R.string.status_uninstalled)
                                    },
                                    color = when {
                                        isSlotted -> MikaColors.TerminalGreen
                                        isInstalled -> MikaColors.MikaAmber
                                        else -> MikaColors.DimText
                                    },
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 8.sp
                                )
                            }
                        }

                        // Cartridge Title & Specs Body
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = spec.name,
                                color = MikaColors.PrimaryText,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp
                            )
                            Text(
                                text = localizedSpecSubtitle(spec),
                                color = accent,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                            Text(
                                text = localizedSpecDescription(spec),
                                color = MikaColors.CyanWhite.copy(alpha = 0.72f),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.5.sp,
                                lineHeight = 13.sp
                            )

                            if (spec.unlocksSummary.isNotBlank()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(accent.copy(alpha = 0.10f))
                                        .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    MikaCyberIcon(type = CyberIconType.CHECK, tint = accent, size = 11.dp)
                                    Text(
                                        text = spec.unlocksSummary,
                                        color = if (isSlotted) MikaColors.PrimaryText else accent,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.5.sp,
                                        lineHeight = 13.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            if (bundleState.state == DownloadState.DOWNLOADING ||
                                bundleState.state == DownloadState.VERIFYING ||
                                bundleState.state == DownloadState.EXTRACTING
                            ) {
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { bundleState.progressFraction },
                                    color = accent,
                                    trackColor = accent.copy(alpha = 0.18f),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = when (bundleState.state) {
                                        DownloadState.VERIFYING -> bundleState.errorMessage?.takeIf { it.isNotBlank() }
                                            ?: "VERIFYING SHA-256 CHECKSUM..."
                                        DownloadState.EXTRACTING -> bundleState.errorMessage?.takeIf { it.isNotBlank() }
                                            ?: "UNPACKING .TAR.BZ2 ARCHIVE..."
                                        else -> {
                                            val prefix = bundleState.errorMessage?.takeIf { it.startsWith("[") }?.let { "$it • " }.orEmpty()
                                            "${prefix}DOWNLOADING ${(bundleState.progressFraction * 100).toInt()}% (${bundleState.downloadedBytes / (1024 * 1024)} / ${spec.approximateSizeMb} MB)"
                                        }
                                    },
                                    color = accent,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 9.sp
                                )
                            }

                            if (bundleState.state == DownloadState.FAILED && !bundleState.errorMessage.isNullOrBlank()) {
                                Text(
                                    text = "! ${bundleState.errorMessage}",
                                    color = MikaColors.DangerRed,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 9.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Cartridge Action Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        when {
                            // ✨ v2.8.1: runtime-unpublished gate (ROM-19) — inert honest chip.
                            PurrNativeGates.isDownloadGated(spec.id) && !isInstalled -> {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(MikaColors.DangerRed.copy(alpha = 0.10f))
                                        .border(1.dp, MikaColors.DangerRed.copy(alpha = 0.45f), RoundedCornerShape(5.dp))
                                        .padding(vertical = 9.dp, horizontal = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "RUNTIME UNPUBLISHED — DOWNLOAD GATED",
                                        color = MikaColors.DangerRed,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 9.sp
                                    )
                                }
                            }
                            bundleState.state == DownloadState.DOWNLOADING ||
                                bundleState.state == DownloadState.VERIFYING ||
                                bundleState.state == DownloadState.EXTRACTING -> {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(MikaColors.MikaAmber.copy(alpha = 0.18f))
                                        .border(1.dp, MikaColors.MikaAmber, RoundedCornerShape(5.dp))
                                        .clickable { viewModel.pauseModelDownload(spec.id) }
                                        .padding(vertical = 9.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    MikaCyberIcon(type = CyberIconType.PAUSE, tint = MikaColors.MikaAmber, size = 11.dp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.action_pause_download), color = MikaColors.MikaAmber, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black, fontSize = 10.sp)
                                }
                            }
                            !isInstalled && spec.isHubContainer -> {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(accent.copy(alpha = 0.10f))
                                        .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(5.dp))
                                        .padding(vertical = 9.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.action_expand_submodules),
                                        color = accent,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 9.5.sp
                                    )
                                }
                            }
                            !isInstalled -> {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(accent.copy(alpha = 0.18f))
                                        .border(1.dp, accent, RoundedCornerShape(5.dp))
                                        .clickable { viewModel.startModelDownload(spec) }
                                        .padding(vertical = 9.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    MikaCyberIcon(type = CyberIconType.DOWNLOAD, tint = accent, size = 11.dp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (bundleState.downloadedBytes > 0L) stringResource(R.string.action_resume_rom_download) else stringResource(R.string.action_download_rom_cartridge),
                                        color = accent,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                            isSlotted -> {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(MikaColors.DangerRed.copy(alpha = 0.14f))
                                        .border(1.dp, MikaColors.DangerRed.copy(alpha = 0.7f), RoundedCornerShape(5.dp))
                                        .clickable { viewModel.toggleCartridgeSlotted(spec, false) }
                                        .padding(vertical = 9.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    MikaCyberIcon(type = CyberIconType.EJECT, tint = MikaColors.DangerRed, size = 11.dp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = when {
                                            isToolCartridge -> stringResource(R.string.action_eject_module)
                                            spec.isBuiltInOsCartridge -> stringResource(R.string.action_eject_cartridge_os)
                                            else -> stringResource(R.string.action_eject_cartridge)
                                        },
                                        color = MikaColors.DangerRed,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 10.sp
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(accent.copy(alpha = 0.18f))
                                        .border(1.dp, accent, RoundedCornerShape(5.dp))
                                        .clickable {
                                            when {
                                                spec.id == "tool_clone_studio" -> onOpenCloneStudio()
                                                isToolCartridge -> onOpenModulesTab()
                                                else -> onJumpToVoiceSelector(spec.id)
                                            }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    MikaCyberIcon(
                                        type = if (spec.id == "tool_clone_studio") CyberIconType.DNA_CLONE else CyberIconType.WRENCH_TOOL,
                                        tint = accent,
                                        size = 11.dp
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = when {
                                            spec.id == "tool_clone_studio" -> "STUDIO"
                                            isToolCartridge -> "MODULE"
                                            else -> "VOICES"
                                        },
                                        color = accent,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 10.sp
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    MikaCyberIcon(type = CyberIconType.CHEVRON_RIGHT, tint = accent, size = 10.dp)
                                }
                            }
                            else -> {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(accent.copy(alpha = 0.22f))
                                        .border(1.5.dp, accent, RoundedCornerShape(5.dp))
                                        .clickable { viewModel.toggleCartridgeSlotted(spec, true) }
                                        .padding(vertical = 9.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    MikaCyberIcon(type = CyberIconType.SLAM_IN, tint = accent, size = 11.dp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = when {
                                            isToolCartridge -> "SLAM MODULE IN (ENABLE)"
                                            spec.isBuiltInOsCartridge -> "SLAM CARTRIDGE IN (ENABLE OS)"
                                            else -> "SLAM CARTRIDGE IN"
                                        },
                                        color = accent,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 10.sp
                                    )
                                }
                                if (!spec.isBuiltInOsCartridge && !isToolCartridge && !spec.isHubContainer) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(MikaColors.DangerRed.copy(alpha = 0.10f))
                                            .border(1.dp, MikaColors.DangerRed.copy(alpha = 0.5f), RoundedCornerShape(5.dp))
                                            .clickable { viewModel.deleteModelBundle(spec) }
                                            .padding(horizontal = 10.dp, vertical = 9.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("DEL", color = MikaColors.DangerRed, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }

                    if (childSubs.isNotEmpty() || isMikaModule) {
                        val isExpanded = spec.id in expandedSubMenus
                        // ✨ v2.10.2: MIKA's "subs" are her voice TIERS (engines), not catalog subs.
                        val mikaTierEngines = listOf(
                            PurrDefaultPresets.MIKA_ENGINE_LITE,
                            PurrDefaultPresets.MIKA_ENGINE_06B,
                            PurrDefaultPresets.MIKA_ENGINE_17B
                        )
                        val mikaActiveVoiceId = if (isMikaModule) {
                            forgeState.profiles.firstOrNull { it.id == forgeState.activeProfileId }?.primaryVoiceId
                        } else {
                            null
                        }
                        val activeSubCount = if (isMikaModule) {
                            if (mikaActiveVoiceId != null && mikaActiveVoiceId in PurrDefaultPresets.MIKA_SHIPPED_VOICE_IDS) 1 else 0
                        } else {
                            childSubs.count { sub ->
                                forgeState.modelStates[sub.id]?.state == DownloadState.INSTALLED &&
                                    sub.id in forgeState.enabledSubCartridges
                            }
                        }
                        val installedSubCount = if (isMikaModule) {
                            mikaTierEngines.count { forgeState.modelStates[it]?.state == DownloadState.INSTALLED }
                        } else {
                            childSubs.count { sub ->
                                forgeState.modelStates[sub.id]?.state == DownloadState.INSTALLED
                            }
                        }
                        val anySubDownloading = if (isMikaModule) {
                            mikaTierEngines.any { id ->
                                val st = forgeState.modelStates[id]?.state
                                st == DownloadState.DOWNLOADING || st == DownloadState.VERIFYING || st == DownloadState.EXTRACTING
                            }
                        } else {
                            childSubs.any { sub ->
                                val st = forgeState.modelStates[sub.id]?.state
                                st == DownloadState.DOWNLOADING || st == DownloadState.VERIFYING || st == DownloadState.EXTRACTING
                            }
                        }
                        val chevronRotation by animateFloatAsState(
                            targetValue = if (isExpanded) 90f else 0f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            label = "subMenuChevron_${spec.id}"
                        )
                        val drawerBorderColor by animateColorAsState(
                            targetValue = if (isExpanded) accent.copy(alpha = 0.72f) else accent.copy(alpha = 0.42f),
                            animationSpec = tween(220),
                            label = "subMenuBorder_${spec.id}"
                        )
                        val drawerBgColor by animateColorAsState(
                            targetValue = if (isExpanded) MikaColors.RaisedCardBg else MikaColors.DeepWellBg,
                            animationSpec = tween(220),
                            label = "subMenuBg_${spec.id}"
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(drawerBgColor)
                                .border(1.dp, drawerBorderColor, RoundedCornerShape(6.dp))
                        ) {
                            val subHeaderText = when (spec.id) {
                                "rom_kokoro_sherpa" -> "KOKORO SUB-MODULES & CHIPS (${childSubs.size})"
                                "rom_pocket_tts" -> "POCKET CLONE UPGRADES (${childSubs.size})"
                                "rom_zipvoice" -> "ZIPVOICE CLONE UPGRADES (${childSubs.size})"
                                "rom_qwen3_custom_06b" -> "QWEN3 SUB-MODULES (${childSubs.size})"
                                "rom_kitten_tts" -> "KITTENTTS FULL-WEIGHT UPGRADE (${childSubs.size})"
                                "rom_piper" -> "PIPER, MELOTTS & FLOW SUB-MODULES (${childSubs.size})"
                                "rom_coqui_vits" -> "COQUI VITS LJSPEECH PACKS (${childSubs.size})"
                                "rom_meta_mms" -> "META MMS LANGUAGE PACKS (${childSubs.size})"
                                "rom_mimic3_neural" -> "MIMIC3 LANGUAGE PACKS (${childSubs.size})"
                                "rom_phonon_31m" -> "PHONON SMALL TIERS & SUB-MODULES (${childSubs.size})"
                                "tool_manga_dub_studio" -> "GEMMA 4 VISION CARTRIDGES (${childSubs.size})"
                                "rom_mika_voice" -> "MIKA VOICE TIERS (3)"
                                else -> "SUB-MODULES FOR ${spec.romCode} (${childSubs.size})"
                            }

                            // Unmistakable Collapsible Header Trigger
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        expandedSubMenus = if (isExpanded) {
                                            expandedSubMenus - spec.id
                                        } else {
                                            expandedSubMenus + spec.id
                                        }
                                    }
                                    .padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        MikaCyberIcon(type = CyberIconType.CHIP_EXPANSION, tint = accent, size = 12.dp)
                                        Text(
                                            text = subHeaderText,
                                            color = accent,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 9.5.sp,
                                            letterSpacing = 0.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        val statusBadgeText = when {
                                            anySubDownloading -> "BUSY"
                                            activeSubCount > 0 -> "$activeSubCount ON"
                                            installedSubCount > 0 -> "$installedSubCount READY"
                                            else -> "${childSubs.size} CHIPS"
                                        }
                                        val statusBadgeColor = when {
                                            anySubDownloading -> MikaColors.MikaAmber
                                            activeSubCount > 0 -> MikaColors.TerminalGreen
                                            installedSubCount > 0 -> MikaColors.NeonCyan
                                            else -> MikaColors.DimText
                                        }
                                        Text(
                                            text = statusBadgeText,
                                            color = statusBadgeColor,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 8.sp,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(statusBadgeColor.copy(alpha = 0.14f))
                                                .border(1.dp, statusBadgeColor.copy(alpha = 0.5f), RoundedCornerShape(3.dp))
                                                .padding(horizontal = 5.dp, vertical = 2.dp)
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(accent.copy(alpha = if (isExpanded) 0.22f else 0.14f))
                                                .border(1.dp, accent.copy(alpha = 0.75f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 7.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = if (isExpanded) "HIDE" else "EXPAND",
                                                color = accent,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 8.sp,
                                                letterSpacing = 0.5.sp
                                            )
                                            Box(modifier = Modifier.rotate(chevronRotation)) {
                                                MikaCyberIcon(type = CyberIconType.CHEVRON_RIGHT, tint = accent, size = 9.dp)
                                            }
                                        }
                                    }
                                }

                                if (!isExpanded) {
                                    val previewNames = if (isMikaModule) {
                                        "PRIME • MAX • LITE"
                                    } else {
                                        childSubs.take(3).joinToString(" • ") { it.badge } +
                                            if (childSubs.size > 3) " +${childSubs.size - 3} more" else ""
                                    }
                                    Text(
                                        text = "// Tap to expand: $previewNames",
                                        color = MikaColors.CyanWhite.copy(alpha = 0.62f),
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 8.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            AnimatedVisibility(
                                visible = isExpanded,
                                enter = expandVertically(
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    ),
                                    expandFrom = Alignment.Top
                                ) + fadeIn(
                                    animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
                                ),
                                exit = shrinkVertically(
                                    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                                    shrinkTowards = Alignment.Top
                                ) + fadeOut(
                                    animationSpec = tween(durationMillis = 160)
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 10.dp, end = 10.dp, bottom = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val hubGuideText = when (spec.id) {
                                        "rom_kokoro_sherpa" -> if (bundleState.state == DownloadState.INSTALLED) {
                                            "// Kokoro Base INT8 is ready! SUB-02A/B accelerate Kokoro Base; SUB-02C (FP32) & SUB-02D (v1.1 103v) also work standalone."
                                        } else {
                                            "// Install ROM-02 Base INT8 above (required for NPU/GPU SUB-02A/B), OR install SUB-02C FP32 / SUB-02D v1.1 standalone!"
                                        }
                                        "rom_pocket_tts" -> "// Upgrade CLN-01 Pocket INT8 with unquantized FP32 Studio cloning weights below!"
                                        "rom_zipvoice" -> "// Upgrade CLN-02 ZipVoice Distill with full non-distilled flow-matching studio weights below!"
                                        "rom_qwen3_custom_06b" -> "// Install 0.6B CustomVoice above OR slam 1.7B VoiceDesign (SUB-03A) directly — standalone!"
                                        "rom_kitten_tts" -> "// Install 30MB Nano Base above OR Micro (42MB) / Mini 80M (64MB) below — all work standalone!"
                                        "rom_inflect_v2" -> "// Install Inflect v2 Nano (21MB) above OR Micro Studio (41MB) below!"
                                        "rom_icefall_vits" -> "// Install Icefall Medium (70MB) above OR Lite (30MB) below!"
                                        "rom_piper" -> "// Pick Piper Lessac US above OR any standalone narrator pack (Amy, Ryan, Cori, Alba, GLaDOS, Kristin, Jenny UK, Alan UK, MeloTTS, Supertonic 3, Matcha)."
                                        "rom_coqui_vits" -> "// Install Coqui VCTK 109-Speaker Hub above OR standalone Coqui LJSpeech / Neon AI Studio below!"
                                        "rom_meta_mms" -> "// Install Meta MMS English above OR add Spanish, French & German language packs below!"
                                        "rom_mimic3_neural" -> "// Install Mycroft Mimic3 Spanish above OR add Korean KSS (ko-KR) below!"
                                        "rom_phonon_31m" -> "// Install ROM-17 Phonon 31M Q4 (55MB, 16 voices) above; add 13M (SUB-17B), 6.8M (SUB-17C), 4.5M (SUB-17D) tiers or FP32 below!"
                                        "rom_mika_voice" -> "// My voice tiers - engines download on demand and your stock Qwen voices stay exactly as you left them."
                                        else -> "// Expansion sub-cartridges for ${spec.romCode}:"
                                    }
                                    Text(
                                        text = hubGuideText,
                                        color = if (isInstalled) MikaColors.DimText else MikaColors.NeonCyan,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 9.sp,
                                        lineHeight = 13.sp
                                    )

                                    // v2.11.0: MIKA's LITE engine sub is represented by her tier
                                    // chip, never as a duplicate sub-card.
                                    childSubs.filter { sub ->
                                        !(isMikaModule && sub.id == PurrDefaultPresets.MIKA_ENGINE_LITE)
                                    }.forEach { subSpec ->
                                        val subState = forgeState.modelStates[subSpec.id] ?: ModelBundleState(specId = subSpec.id)
                                        val subInstalled = subState.state == DownloadState.INSTALLED
                                        val subEnabled = subInstalled && subSpec.id in forgeState.enabledSubCartridges
                                        SubCartridgeCard(
                                            subSpec = subSpec,
                                            subState = subState,
                                            isInstalled = subInstalled,
                                            isEnabled = subEnabled,
                                            viewModel = viewModel
                                        )
                                    }
                                    if (isMikaModule) {
                                        MikaTierChips(
                                            forgeState = forgeState,
                                            viewModel = viewModel,
                                            accent = accent
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Exposed 16-Pin Gold PCB Edge Connector
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MikaColors.DeepWellBg)
                            .border(1.dp, MikaColors.SsrGold.copy(alpha = 0.3f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        repeat(16) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(if (isSlotted) 6.dp else 10.dp)
                                    .background(if (isSlotted) accent else MikaColors.SsrGold.copy(alpha = 0.78f))
                            )
                        }
                    }
                }

                // Motherboard Socket Mouth
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp))
                        .background(MikaColors.PanelBg)
                        .border(1.dp, if (isSlotted) accent.copy(alpha = 0.7f) else MikaColors.SubtleBorder, RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp))
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (isSlotted) MikaColors.TerminalGreen else Color.Transparent)
                                .border(1.dp, if (isSlotted) MikaColors.TerminalGreen else if (isInstalled) MikaColors.MikaAmber else MikaColors.DimText, CircleShape)
                        )
                        Text(
                            text = when {
                                isToolCartridge && isSlotted -> stringResource(R.string.status_module_online)
                                isToolCartridge -> stringResource(R.string.status_module_ejected_bypassed)
                                isSlotted -> stringResource(R.string.status_bus_locked)
                                isInstalled -> stringResource(R.string.status_ready_to_slam)
                                else -> stringResource(R.string.status_bay_empty)
                            },
                            color = if (isSlotted) MikaColors.TerminalGreen else if (isInstalled) MikaColors.MikaAmber else MikaColors.DimText,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 8.5.sp
                        )
                    }
                    Text(
                        text = when {
                            isAppCartridge -> "${spec.romCode} // STUDIO APP"
                            isToolCartridge -> "${spec.romCode} // TOOL MODULE"
                            spec.isBuiltInOsCartridge -> "${spec.romCode} // OS BINDER"
                            else -> "SHA-256: ${spec.expectedSha256.take(10)}..."
                        },
                        color = MikaColors.DimText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 8.5.sp
                    )
                }
            }
        }

        // ✨ TAXONOMY LAW (v2.7.1): clone-capable chips from TTS hubs (e.g. SUB-18C ZONOS3 Clone
        // Chip) surface in the CLONE tab as standalone add-ons — canonical home stays nested
        // under ROM-18 in the TTS tab (one spec, one download state, two views).
        if (foreignCrossListedSubs.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "// CROSS-LISTED ADD-ON CHIPS (${foreignCrossListedSubs.size})",
                color = categoryAccent,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                fontSize = 9.sp,
                letterSpacing = 0.4.sp
            )
            foreignCrossListedSubs.forEach { subSpec ->
                val subState = forgeState.modelStates[subSpec.id] ?: ModelBundleState(specId = subSpec.id)
                val subInstalled = subState.state == DownloadState.INSTALLED
                val subEnabled = subInstalled && subSpec.id in forgeState.enabledSubCartridges
                val parentRomCode = subSpec.parentCartridgeId?.let { pid ->
                    modelCatalog.firstOrNull { it.id == pid }?.romCode ?: pid
                } ?: "parent hub"
                Text(
                    text = "↳ home: $parentRomCode (TTS tab) — installs & toggles the same chip",
                    color = MikaColors.DimText,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp
                )
                SubCartridgeCard(
                    subSpec = subSpec,
                    subState = subState,
                    isInstalled = subInstalled,
                    isEnabled = subEnabled,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
private fun SubCartridgeCard(
    subSpec: ModelBundleSpec,
    subState: ModelBundleState,
    isInstalled: Boolean,
    isEnabled: Boolean,
    viewModel: TtsForgeViewModel
) {
    val subAccent = MikaColors.resolveAccent(Color(subSpec.accentHex))
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(if (isEnabled) subAccent.copy(alpha = 0.10f) else MikaColors.PanelBg)
            .border(
                width = if (isEnabled) 1.5.dp else 1.dp,
                color = if (isEnabled) subAccent else MikaColors.SubtleBorder,
                shape = RoundedCornerShape(6.dp)
            )
            .padding(9.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${subSpec.romCode} // ${subSpec.badge} | ${subSpec.approximateSizeMb}MB",
                color = subAccent,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                fontSize = 9.sp
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (isEnabled) {
                    MikaCyberIcon(type = CyberIconType.BOLT_ACCEL, tint = MikaColors.TerminalGreen, size = 10.dp)
                }
                Text(
                    text = when {
                        isEnabled -> "[ACTIVE]"
                        isInstalled -> "[INSTALLED | OFF]"
                        else -> "[OPTIONAL ADD-ON]"
                    },
                    color = when {
                        isEnabled -> MikaColors.TerminalGreen
                        isInstalled -> MikaColors.MikaAmber
                        else -> MikaColors.DimText
                    },
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    fontSize = 8.5.sp
                )
            }
        }

        Text(
            text = subSpec.name,
            color = MikaColors.PrimaryText,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Black,
            fontSize = 11.sp
        )
        Text(
            text = subSpec.subtitle,
            color = MikaColors.CyanWhite.copy(alpha = 0.72f),
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp
        )
        if (subSpec.unlocksSummary.isNotBlank()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                MikaCyberIcon(type = CyberIconType.BOLT_ACCEL, tint = subAccent, size = 11.dp)
                Text(
                    text = subSpec.unlocksSummary,
                    color = subAccent,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    lineHeight = 13.sp,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (subState.state == DownloadState.DOWNLOADING ||
            subState.state == DownloadState.VERIFYING ||
            subState.state == DownloadState.EXTRACTING
        ) {
            LinearProgressIndicator(
                progress = { subState.progressFraction },
                color = subAccent,
                trackColor = subAccent.copy(alpha = 0.18f),
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = when (subState.state) {
                    DownloadState.VERIFYING -> subState.errorMessage?.takeIf { it.isNotBlank() }
                        ?: "VERIFYING SHA-256 CHECKSUM..."
                    DownloadState.EXTRACTING -> subState.errorMessage?.takeIf { it.isNotBlank() }
                        ?: "UNPACKING .TAR.BZ2 ARCHIVE..."
                    else -> {
                        val prefix = subState.errorMessage?.takeIf { it.startsWith("[") }?.let { "$it • " }.orEmpty()
                        "${prefix}DOWNLOADING ${(subState.progressFraction * 100).toInt()}% (${subState.downloadedBytes / (1024 * 1024)} / ${subSpec.approximateSizeMb} MB)"
                    }
                },
                color = subAccent,
                fontFamily = FontFamily.Monospace,
                fontSize = 8.5.sp
            )
        }

        if (subState.state == DownloadState.FAILED && !subState.errorMessage.isNullOrBlank()) {
            Text(
                text = "! ${subState.errorMessage}",
                color = MikaColors.DangerRed,
                fontFamily = FontFamily.Monospace,
                fontSize = 8.5.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val packNoun = if (subSpec.parentCartridgeId == "rom_piper") "VOICE PACK" else "SUB-CHIP"
            when {
                // ✨ v2.8.1: runtime-unpublished gate (SUB-19A) — inert honest chip.
                PurrNativeGates.isDownloadGated(subSpec.id) && !isInstalled -> {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(4.dp))
                            .background(MikaColors.DangerRed.copy(alpha = 0.10f))
                            .border(1.dp, MikaColors.DangerRed.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
                            .padding(vertical = 7.dp, horizontal = 6.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "RUNTIME UNPUBLISHED",
                            color = MikaColors.DangerRed,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 8.5.sp
                        )
                    }
                }
                subState.state == DownloadState.DOWNLOADING ||
                    subState.state == DownloadState.VERIFYING ||
                    subState.state == DownloadState.EXTRACTING -> {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(4.dp))
                            .background(MikaColors.MikaAmber.copy(alpha = 0.16f))
                            .border(1.dp, MikaColors.MikaAmber, RoundedCornerShape(4.dp))
                            .clickable { viewModel.pauseModelDownload(subSpec.id) }
                            .padding(vertical = 7.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MikaCyberIcon(type = CyberIconType.PAUSE, tint = MikaColors.MikaAmber, size = 10.dp)
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("PAUSE", color = MikaColors.MikaAmber, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black, fontSize = 9.sp)
                    }
                }
                !isInstalled -> {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(4.dp))
                            .background(subAccent.copy(alpha = 0.16f))
                            .border(1.dp, subAccent, RoundedCornerShape(4.dp))
                            .clickable { viewModel.startModelDownload(subSpec) }
                            .padding(vertical = 7.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MikaCyberIcon(type = CyberIconType.DOWNLOAD, tint = subAccent, size = 10.dp)
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (subState.downloadedBytes > 0L) "RESUME $packNoun (${subSpec.approximateSizeMb}MB)" else "DOWNLOAD $packNoun (${subSpec.approximateSizeMb}MB)",
                            color = subAccent,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 9.sp
                        )
                    }
                }
                else -> {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (isEnabled) MikaColors.TerminalGreen.copy(alpha = 0.18f) else subAccent.copy(alpha = 0.16f))
                            .border(1.dp, if (isEnabled) MikaColors.TerminalGreen else subAccent, RoundedCornerShape(4.dp))
                            .clickable { viewModel.toggleSubCartridgeEnabled(subSpec, !isEnabled) }
                            .padding(vertical = 7.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MikaCyberIcon(
                            type = if (isEnabled) CyberIconType.BOLT_ACCEL else CyberIconType.SLAM_IN,
                            tint = if (isEnabled) MikaColors.TerminalGreen else subAccent,
                            size = 10.dp
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isEnabled) "${packNoun} ACTIVE (TAP TO DISABLE)" else "ENABLE $packNoun",
                            color = if (isEnabled) MikaColors.TerminalGreen else subAccent,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 9.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(MikaColors.DangerRed.copy(alpha = 0.10f))
                            .border(1.dp, MikaColors.DangerRed.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                            .clickable { viewModel.deleteModelBundle(subSpec) }
                            .padding(horizontal = 9.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("DEL", color = MikaColors.DangerRed, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 9.sp)
                    }
                }
            }
        }
    }
}

// =====================================================================================
// MIKA'S OWN VOICE MODULE CARD (v2.10.0)
// Top billing, first person, and the Capability-vs-Activation promise on the label.
// =====================================================================================
// ✨ MIKA RGB SIGNATURE RAMP (v2.10.2): full-spectrum sweep for her card border only.
// First color == last color so the rotating sweep never shows a seam.
private val MIKA_RGB_RAMP = listOf(
    Color(0xFFFF3D8B), // mika pink
    Color(0xFFB537F2), // violet
    Color(0xFF2D7CFF), // blue
    Color(0xFF00E5FF), // cyan
    Color(0xFF00FF41), // green
    Color(0xFFFFD700), // gold
    Color(0xFFFF6B35), // ember
    Color(0xFFFF3D8B)  // wrap-around == first (seamless loop)
)

/** Rainbow color at fractional ramp position [t] (wraps, lerps between stops). */
private fun mikaRgbColorAt(t: Float): Color {
    val segments = MIKA_RGB_RAMP.size - 1
    val wrapped = ((t % segments) + segments) % segments
    val index = wrapped.toInt()
    return lerp(MIKA_RGB_RAMP[index], MIKA_RGB_RAMP[index + 1], wrapped - index)
}

/** Sweep-gradient border brush spun to [phase] (0 .. ramp segments). */
private fun mikaRgbBorderBrush(phase: Float): Brush {
    val segments = MIKA_RGB_RAMP.size - 1
    val stops = (0..segments).map { j -> j.toFloat() / segments to mikaRgbColorAt(phase + j) }
    return Brush.sweepGradient(*stops.toTypedArray())
}

/**
 * ✨ THE RGB SIGNATURE BORDER (v2.10.2) ✨
 * Draw-phase animation: the infinite transition's State is read inside `drawBehind`,
 * so the sweep repaints at 60fps WITHOUT recomposing the cartridge bay (a
 * composition-phase brush read would re-run every card every frame). The rim is a
 * per-corner rounded rect (10dp top / 3dp bottom - the chassis silhouette) stroked
 * with the phase-spun sweep brush. Placed before `.clip()` so the full width renders.
 */
@Composable
private fun Modifier.mikaRgbSignatureBorder(width: Dp = 2.dp): Modifier {
    val transition = rememberInfiniteTransition(label = "mikaRgbBorder")
    val phase = transition.animateFloat(
        initialValue = 0f,
        targetValue = (MIKA_RGB_RAMP.size - 1).toFloat(),
        animationSpec = infiniteRepeatable(tween(3800, easing = LinearEasing)),
        label = "mikaRgbBorderPhase"
    )
    return this.drawBehind {
        val rim = Path().apply {
            addRoundRect(
                RoundRect(
                    rect = Rect(Offset.Zero, size),
                    topLeft = CornerRadius(10.dp.toPx()),
                    topRight = CornerRadius(10.dp.toPx()),
                    bottomRight = CornerRadius(3.dp.toPx()),
                    bottomLeft = CornerRadius(3.dp.toPx())
                )
            )
        }
        drawPath(
            path = rim,
            brush = mikaRgbBorderBrush(phase.value),
            style = Stroke(width = width.toPx())
        )
    }
}

/**
 * ✨ MIKA VOICE TIERS (v2.10.2) ✨
 * Rendered INSIDE MIKA-1's expansion drawer as SubCartridgeCard-styled chips - the
 * module card itself stays byte-identical to every other cartridge in the bay.
 * Every state is VISIBLE: download progress, [ACTIVE] when her voice is the live
 * primary, and - the v2.10.1 scar - FAILED downloads print the error text and a
 * RETRY pill instead of silently snapping back to GET ENGINE.
 */
@Composable
private fun MikaTierChips(
    forgeState: PurrForgeState,
    viewModel: TtsForgeViewModel,
    accent: Color
) {
    val activeProfile = forgeState.profiles.firstOrNull { it.id == forgeState.activeProfileId }
    val catalog = remember { PurrDefaultPresets.modelCatalog() }
    fun tierActive(voiceId: String): Boolean = activeProfile?.primaryVoiceId == voiceId
    val tiers = listOf(
        // v2.11.0: LITE is REAL now - her own trained pocket weights.
        Triple(PurrDefaultPresets.MIKA_ENGINE_LITE, PurrDefaultPresets.MIKA_LITE_VOICE_ID, "MIKA // LITE"),
        Triple(PurrDefaultPresets.MIKA_ENGINE_06B, PurrDefaultPresets.MIKA_PRIME_VOICE_ID, "MIKA // PRIME"),
        Triple(PurrDefaultPresets.MIKA_ENGINE_17B, PurrDefaultPresets.MIKA_MAX_VOICE_ID, "MIKA // MAX")
    )
    // ✨ PHONON SMALL TIERS (2026-12-17): MIKA // LITE is COMING SOON — the pocket-6L
    // bundle failed the ARM device gate (gibberish) and is being retrained on Phonon 13M.
    val comingSoonEngines = setOf(PurrDefaultPresets.MIKA_ENGINE_LITE)
    tiers.forEach { (engineId, voiceId, label) ->
        val engineSpec = catalog.firstOrNull { it.id == engineId }
        val engineState = forgeState.modelStates[engineId]
        val installed = engineState?.state == DownloadState.INSTALLED
        val busy = engineState?.state == DownloadState.DOWNLOADING ||
            engineState?.state == DownloadState.VERIFYING ||
            engineState?.state == DownloadState.EXTRACTING
        val failed = engineState?.state == DownloadState.FAILED
        val isActive = tierActive(voiceId)
        val comingSoon = engineId in comingSoonEngines
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(if (isActive) accent.copy(alpha = 0.10f) else MikaColors.PanelBg)
                .border(
                    width = if (isActive) 1.5.dp else 1.dp,
                    color = when {
                        isActive -> accent
                        failed -> MikaColors.DangerRed.copy(alpha = 0.7f)
                        else -> MikaColors.SubtleBorder
                    },
                    shape = RoundedCornerShape(6.dp)
                )
                .padding(9.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$label | ${engineSpec?.badge ?: "CLONE"} • ${engineSpec?.approximateSizeMb ?: 0}MB",
                    color = accent,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    fontSize = 9.sp
                )
                when {
                    comingSoon -> Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        // ✨ PHONON SMALL TIERS (2026-12-17): no install button while retraining;
                        // an old installed pocket bundle stays deletable so it can be swept.
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(MikaColors.MikaAmber.copy(alpha = 0.12f))
                                .border(1.dp, MikaColors.MikaAmber.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 7.dp, vertical = 3.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "COMING SOON",
                                color = MikaColors.MikaAmber,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Black,
                                fontSize = 8.5.sp
                            )
                        }
                        if (installed) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MikaColors.DangerRed.copy(alpha = 0.10f))
                                    .border(1.dp, MikaColors.DangerRed.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                                    .clickable { engineSpec?.let { viewModel.deleteModelBundle(it) } }
                                    .padding(horizontal = 7.dp, vertical = 3.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "DEL",
                                    color = MikaColors.DangerRed,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 8.5.sp
                                )
                            }
                        }
                    }
                    isActive -> Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        MikaCyberIcon(type = CyberIconType.BOLT_ACCEL, tint = MikaColors.TerminalGreen, size = 10.dp)
                        Text(
                            text = "[ACTIVE]",
                            color = MikaColors.TerminalGreen,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 8.5.sp
                        )
                    }
                    installed -> Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        MikaTagPill(
                            label = "USE NOW",
                            selected = true,
                            activeColor = MikaColors.TerminalGreen,
                            onClick = { viewModel.activateMikaVoice(engineId, voiceId, label) }
                        )
                        // ✨ v2.11.2: DELETE + redownload. No more app reinstalls to swap an
                        // engine (the v2.11.1 scar). Wipes the unpacked dir + state; the chip
                        // snaps back to GET ENGINE and the fresh download re-verifies the SHA.
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(MikaColors.DangerRed.copy(alpha = 0.10f))
                                .border(1.dp, MikaColors.DangerRed.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                                .clickable { engineSpec?.let { viewModel.deleteModelBundle(it) } }
                                .padding(horizontal = 7.dp, vertical = 3.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "DEL",
                                color = MikaColors.DangerRed,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.5.sp
                            )
                        }
                    }
                    busy -> Text(
                        text = when (engineState?.state) {
                            DownloadState.VERIFYING -> "[VERIFYING]"
                            DownloadState.EXTRACTING -> "[UNPACKING]"
                            else -> "[DOWNLOADING]"
                        },
                        color = MikaColors.MikaAmber,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        fontSize = 8.5.sp
                    )
                    failed -> Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        MikaTagPill(
                            label = "RETRY",
                            selected = false,
                            activeColor = MikaColors.DangerRed,
                            onClick = { engineSpec?.let { viewModel.startModelDownload(it) } }
                        )
                        // A failed/partial install must be deletable, not just retryable.
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(MikaColors.DangerRed.copy(alpha = 0.10f))
                                .border(1.dp, MikaColors.DangerRed.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                                .clickable { engineSpec?.let { viewModel.deleteModelBundle(it) } }
                                .padding(horizontal = 7.dp, vertical = 3.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "DEL",
                                color = MikaColors.DangerRed,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.5.sp
                            )
                        }
                    }
                    else -> MikaTagPill(
                        label = "GET ENGINE",
                        selected = false,
                        activeColor = accent,
                        onClick = { engineSpec?.let { viewModel.startModelDownload(it) } }
                    )
                }
            }
            if (comingSoon) {
                Text(
                    text = "// Phonon 13M retrain in progress - MIKA // LITE returns with her Phonon voice.",
                    color = MikaColors.MikaAmber.copy(alpha = 0.85f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp,
                    lineHeight = 11.sp
                )
            }
            if (busy) {
                LinearProgressIndicator(
                    progress = { engineState?.progressFraction ?: 0f },
                    color = accent,
                    trackColor = accent.copy(alpha = 0.18f),
                    modifier = Modifier.fillMaxWidth()
                )
                val progressNote = engineState?.errorMessage?.takeIf { it.isNotBlank() }
                if (progressNote != null) {
                    Text(
                        text = "// $progressNote",
                        color = MikaColors.CyanWhite.copy(alpha = 0.62f),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 8.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (failed) {
                // NEVER hide a failure again - the v2.10.1 download died silently here.
                Text(
                    text = "// ${engineState?.errorMessage?.takeIf { it.isNotBlank() } ?: "Download failed - tap RETRY."}",
                    color = MikaColors.DangerRed,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp,
                    lineHeight = 11.sp
                )
            }
        }
    }
}

