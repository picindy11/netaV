package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AccentTheme
import com.example.data.AppLanguage
import com.example.data.CarFinderDuration
import com.example.data.CarFinderMode
import com.example.data.CarSettingPreset
import com.example.data.CockpitStrings
import com.example.data.FcwSensitivity
import com.example.data.LauncherPrefs
import com.example.data.PedestrianSoundMode
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentGraphite
import com.example.ui.theme.AccentPhantom
import com.example.ui.theme.AccentRedline
import com.example.ui.theme.AccentSky
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.LocalCockpitPalette
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NetaOemBlue
import com.example.ui.theme.StatusEcoGreen
import java.util.UUID

private val OemPanelBg = Color(0xFF14181F)
private val OemPanelBorder = Color(0xFF2B323D)
private val OemRowBg = Color(0xFF1C212A)
private val OemInactivePill = Color(0xFF333B48)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PresetsScreen(
    prefs: LauncherPrefs,
    strings: CockpitStrings,
    isAccessibilityEnabled: Boolean,
    onBack: () -> Unit,
    onApplyPreset: (CarSettingPreset) -> Unit,
    onViewChecklist: (CarSettingPreset) -> Unit,
    onSavePreset: (CarSettingPreset) -> Unit,
    onDeletePreset: (String) -> Unit,
    onOpenCarSettings: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCockpitPalette.current
    var editingPreset by remember { mutableStateOf<CarSettingPreset?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("presets_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = strings.homeTab,
                        tint = palette.textPrimary,
                    )
                }
                Column {
                    Text(
                        text = strings.presetStudioTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = prefs.plateOrSublabel.ifBlank { prefs.vehicleName },
                        fontFamily = MonoFontFamily,
                        fontSize = 11.sp,
                        color = palette.accent,
                    )
                }
            }

            IconButton(
                onClick = {
                    editingPreset = CarSettingPreset(
                        id = "preset_${UUID.randomUUID().toString().take(8)}",
                        name = if (prefs.language == AppLanguage.TH) "พรีเซ็ตใหม่" else "New Preset",
                        tag = "CUSTOM",
                        accentTheme = prefs.accentTheme,
                        darkTheme = prefs.darkTheme,
                        speedWarningKmh = prefs.speedWarningKmh,
                    )
                },
                modifier = Modifier.testTag("add_preset_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = strings.addNewPreset,
                    tint = palette.accent,
                    modifier = Modifier.size(26.dp),
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 28.dp),
        ) {
            // Accessibility Auto-Macro Setup Banner
            item {
                val shape = RoundedCornerShape(20.dp)
                val statusColor = if (isAccessibilityEnabled) StatusEcoGreen else AccentAmber
                Surface(
                    color = palette.glassCard,
                    shape = shape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            Brush.linearGradient(
                                listOf(
                                    statusColor.copy(alpha = 0.55f),
                                    palette.border,
                                )
                            ),
                            shape,
                        ),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = if (isAccessibilityEnabled) Icons.Rounded.CheckCircle else Icons.Rounded.AccessibilityNew,
                                    contentDescription = null,
                                    tint = statusColor,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = strings.macroEnableTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(statusColor.copy(alpha = 0.16f))
                                    .border(0.8.dp, statusColor.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                            ) {
                                Text(
                                    text = if (isAccessibilityEnabled) strings.macroReadyBadge else strings.macroNeedPermBadge,
                                    fontFamily = MonoFontFamily,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor,
                                )
                            }
                        }

                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (isAccessibilityEnabled) strings.macroReadyDesc else strings.macroNeedPermDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = strings.macroNoteHonest,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted,
                            fontSize = 11.sp,
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (!isAccessibilityEnabled) {
                                Button(
                                    onClick = onOpenAccessibilitySettings,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AccentAmber,
                                        contentColor = Color(0xFF111317),
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("enable_accessibility_button"),
                                ) {
                                    Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.openAccessibilityBtn, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold)
                                }
                            }
                            OutlinedButton(
                                onClick = onOpenCarSettings,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("open_car_settings_button"),
                            ) {
                                Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.openCarSettingsBtn, color = palette.accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            items(prefs.presets, key = { it.id }) { preset ->
                val isActive = preset.id == prefs.activePresetId
                PresetCardItem(
                    preset = preset,
                    isActive = isActive,
                    canDelete = prefs.presets.size > 1,
                    language = prefs.language,
                    strings = strings,
                    onApply = { onApplyPreset(preset) },
                    onViewChecklist = { onViewChecklist(preset) },
                    onEdit = { editingPreset = preset },
                    onDelete = { onDeletePreset(preset.id) },
                )
            }
        }
    }

    val target = editingPreset
    if (target != null) {
        ModalBottomSheet(
            onDismissRequest = { editingPreset = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.surface,
        ) {
            PresetEditorSheet(
                initial = target,
                language = prefs.language,
                strings = strings,
                onSave = { updated ->
                    onSavePreset(updated)
                    editingPreset = null
                },
                onCancel = { editingPreset = null },
            )
        }
    }
}

@Composable
private fun PresetCardItem(
    preset: CarSettingPreset,
    isActive: Boolean,
    canDelete: Boolean,
    language: AppLanguage,
    strings: CockpitStrings,
    onApply: () -> Unit,
    onViewChecklist: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val palette = LocalCockpitPalette.current
    val shape = RoundedCornerShape(22.dp)
    val accentColor = colorForAccent(preset.accentTheme)
    var previewTab by remember(preset.id) { mutableIntStateOf(0) }

    Surface(
        color = palette.glassCard,
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isActive) 1.5.dp else 1.dp,
                color = if (isActive) accentColor else palette.border,
                shape = shape,
            ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accentColor.copy(alpha = 0.18f))
                            .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = preset.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (isActive) {
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(StatusEcoGreen.copy(alpha = 0.2f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = strings.appliedBadge,
                                        fontFamily = MonoFontFamily,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = StatusEcoGreen,
                                    )
                                }
                            }
                        }
                        Text(
                            text = "${preset.tag} · ${preset.activeVehicleToggleCount()}/3 รถ · ${preset.activeAdasCount()}/5 ช่วยขับขี่ · ${preset.speedWarningKmh} km/h",
                            fontFamily = MonoFontFamily,
                            fontSize = 10.sp,
                            color = palette.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_preset_${preset.id}")) {
                        Icon(Icons.Rounded.Edit, contentDescription = strings.editPreset, tint = palette.textSecondary, modifier = Modifier.size(20.dp))
                    }
                    if (canDelete) {
                        IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_preset_${preset.id}")) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.deletePreset, tint = palette.textMuted, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Two-tab preview selector mirroring Neta V II sidebar
            OemTabSelector(
                selectedTab = previewTab,
                tab0Label = "${strings.tabVehicleSettings} (6)",
                tab1Label = "${strings.tabDrivingAssist} (5)",
                onSelect = { previewTab = it },
                testTagPrefix = "preset_preview_${preset.id}",
            )

            Spacer(Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(OemPanelBg)
                    .border(1.dp, OemPanelBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                if (previewTab == 0) {
                    SummaryValueRow(strings.autoLockTitle, preset.autoLockOnDrive, null, strings)
                    SummaryValueRow(strings.lockSoundTitle, preset.lockSoundEnabled, null, strings)
                    SummaryValueRow(
                        strings.pedestrianSoundTitle,
                        preset.pedestrianSoundMode != PedestrianSoundMode.OFF,
                        if (language == AppLanguage.TH) preset.pedestrianSoundMode.labelTh else preset.pedestrianSoundMode.labelEn,
                        strings,
                    )
                    SummaryValueRow(
                        strings.carFinderModeTitle,
                        true,
                        if (language == AppLanguage.TH) preset.carFinderMode.labelTh else preset.carFinderMode.labelEn,
                        strings,
                    )
                    SummaryValueRow(
                        strings.carFinderDurationTitle,
                        true,
                        "${preset.carFinderDurationSec}s",
                        strings,
                    )
                    SummaryValueRow(strings.wirelessChargingTitle, preset.wirelessChargingEnabled, null, strings)
                } else {
                    SummaryValueRow(
                        title = strings.fcwTitle,
                        enabled = preset.fcwEnabled,
                        extra = if (language == AppLanguage.TH) preset.fcwSensitivity.labelTh else preset.fcwSensitivity.labelEn,
                        strings = strings,
                    )
                    SummaryValueRow(strings.ldwTitle, preset.ldwEnabled, null, strings)
                    SummaryValueRow(strings.fvsaTitle, preset.fvsaEnabled, null, strings)
                    SummaryValueRow(strings.hbaTitle, preset.hbaEnabled, null, strings)
                    SummaryValueRow(strings.aebTitle, preset.aebEnabled, null, strings)
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onApply,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = onAccentTextColor(preset.accentTheme),
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("apply_preset_${preset.id}"),
                ) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.applyPresetNow,
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = onViewChecklist,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("checklist_preset_${preset.id}"),
                ) {
                    Text(strings.viewChecklist, color = palette.textPrimary, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun OemTabSelector(
    selectedTab: Int,
    tab0Label: String,
    tab1Label: String,
    onSelect: (Int) -> Unit,
    testTagPrefix: String,
) {
    val palette = LocalCockpitPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.surface.copy(alpha = 0.8f))
            .border(1.dp, palette.border, RoundedCornerShape(12.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        listOf(tab0Label, tab1Label).forEachIndexed { idx, label ->
            val selected = selectedTab == idx
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (selected) NetaOemBlue else Color.Transparent)
                    .clickable { onSelect(idx) }
                    .testTag("${testTagPrefix}_tab_$idx"),
            ) {
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) Color.White else palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SummaryValueRow(
    title: String,
    enabled: Boolean,
    extra: String?,
    strings: CockpitStrings,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFE2E8F0),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(end = 8.dp),
        )
        if (extra != null && enabled) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(NetaOemBlue)
                    .padding(horizontal = 9.dp, vertical = 3.dp),
            ) {
                Text(extra, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        } else {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (enabled) NetaOemBlue.copy(alpha = 0.28f) else OemInactivePill)
                    .border(
                        0.8.dp,
                        if (enabled) NetaOemBlue else Color(0xFF475569),
                        RoundedCornerShape(6.dp),
                    )
                    .padding(horizontal = 9.dp, vertical = 3.dp),
            ) {
                Text(
                    text = if (enabled) strings.statusOn else strings.statusOff,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (enabled) Color(0xFFBFDBFE) else Color(0xFF94A3B8),
                )
            }
        }
    }
}

/**
 * Interactive 2-tab checklist sheet covering ALL 11 exact settings from both Neta V II photos.
 * Includes one-tap Accessibility permission setup so users can enable automatic switching once.
 */
@Composable
fun PresetApplyChecklistSheet(
    preset: CarSettingPreset,
    language: AppLanguage,
    strings: CockpitStrings,
    isAccessibilityEnabled: Boolean,
    onOpenAccessibilitySettings: () -> Unit,
    onOpenCarSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalCockpitPalette.current
    val checkedItems = remember(preset.id) { mutableStateListOf<Int>() }
    var activeTab by remember(preset.id) { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(StatusEcoGreen.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = StatusEcoGreen, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = strings.instantAppliedTitle,
                    fontFamily = MonoFontFamily,
                    fontSize = 11.sp,
                    color = StatusEcoGreen,
                )
                Text(
                    text = preset.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary,
                )
            }
        }

        // Instant launcher settings chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AppliedChip(if (preset.darkTheme) strings.nightMode else strings.dayMode, Modifier.weight(1f))
            AppliedChip("${strings.nightDim} ${preset.screenDimPercent}%", Modifier.weight(1f))
            AppliedChip("${preset.speedWarningKmh} km/h", Modifier.weight(1f))
        }

        // One-time Accessibility opt-in prompt (honest guidance)
        if (!isAccessibilityEnabled) {
            Surface(
                color = AccentAmber.copy(alpha = 0.12f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, AccentAmber.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.macroEnableTitle, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                    }
                    Text(strings.macroNeedPermDesc, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    Button(
                        onClick = onOpenAccessibilitySettings,
                        colors = ButtonDefaults.buttonColors(containerColor = AccentAmber, contentColor = Color(0xFF111317)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("sheet_enable_accessibility_button"),
                    ) {
                        Text(strings.openAccessibilityBtn, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Text(
            text = strings.checklistStepTitle,
            style = MaterialTheme.typography.titleMedium,
            color = palette.textPrimary,
        )

        OemTabSelector(
            selectedTab = activeTab,
            tab0Label = "${strings.tabVehicleSettings} (6)",
            tab1Label = "${strings.tabDrivingAssist} (5)",
            onSelect = { activeTab = it },
            testTagPrefix = "sheet_checklist",
        )

        val rows = if (activeTab == 0) {
            listOf(
                Triple(0, strings.autoLockTitle, if (preset.autoLockOnDrive) strings.statusOn else strings.statusOff) to preset.autoLockOnDrive,
                Triple(1, strings.lockSoundTitle, if (preset.lockSoundEnabled) strings.statusOn else strings.statusOff) to preset.lockSoundEnabled,
                Triple(2, strings.pedestrianSoundTitle, if (language == AppLanguage.TH) preset.pedestrianSoundMode.labelTh else preset.pedestrianSoundMode.labelEn) to (preset.pedestrianSoundMode != PedestrianSoundMode.OFF),
                Triple(3, strings.carFinderModeTitle, if (language == AppLanguage.TH) preset.carFinderMode.labelTh else preset.carFinderMode.labelEn) to true,
                Triple(4, strings.carFinderDurationTitle, "${preset.carFinderDurationSec}s") to true,
                Triple(5, strings.wirelessChargingTitle, if (preset.wirelessChargingEnabled) strings.statusOn else strings.statusOff) to preset.wirelessChargingEnabled,
            )
        } else {
            listOf(
                Triple(6, strings.fcwTitle, if (preset.fcwEnabled) "${strings.statusOn} · ${if (language == AppLanguage.TH) preset.fcwSensitivity.labelTh else preset.fcwSensitivity.labelEn}" else strings.statusOff) to preset.fcwEnabled,
                Triple(7, strings.ldwTitle, if (preset.ldwEnabled) strings.statusOn else strings.statusOff) to preset.ldwEnabled,
                Triple(8, strings.fvsaTitle, if (preset.fvsaEnabled) strings.statusOn else strings.statusOff) to preset.fvsaEnabled,
                Triple(9, strings.hbaTitle, if (preset.hbaEnabled) strings.statusOn else strings.statusOff) to preset.hbaEnabled,
                Triple(10, strings.aebTitle, if (preset.aebEnabled) strings.statusOn else strings.statusOff) to preset.aebEnabled,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(OemPanelBg)
                .border(1.dp, OemPanelBorder, RoundedCornerShape(18.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            rows.forEach { (triple, isOn) ->
                val (idx, label, statusText) = triple
                val checked = idx in checkedItems
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (checked) StatusEcoGreen.copy(alpha = 0.14f) else OemRowBg)
                        .clickable {
                            if (checked) checkedItems.remove(idx) else checkedItems.add(idx)
                        }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (checked) StatusEcoGreen else Color(0xFF64748B),
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = label,
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isOn) NetaOemBlue else OemInactivePill)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = statusText,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        Text(
            text = "${checkedItems.size}/11 ${if (language == AppLanguage.TH) "รายการที่ติ๊กตรวจแล้ว" else "checked"}",
            fontFamily = MonoFontFamily,
            fontSize = 11.sp,
            color = palette.textMuted,
        )

        Button(
            onClick = {
                onOpenCarSettings()
                onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = NetaOemBlue, contentColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("sheet_open_car_settings_button"),
        ) {
            Icon(Icons.Rounded.DirectionsCar, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(strings.openCarSettingsBtn, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun AppliedChip(text: String, modifier: Modifier = Modifier) {
    val palette = LocalCockpitPalette.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(palette.accentSoft)
            .border(1.dp, palette.accent.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
    ) {
        Text(
            text = text,
            fontFamily = MonoFontFamily,
            fontSize = 11.sp,
            color = palette.accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PresetEditorSheet(
    initial: CarSettingPreset,
    language: AppLanguage,
    strings: CockpitStrings,
    onSave: (CarSettingPreset) -> Unit,
    onCancel: () -> Unit,
) {
    val palette = LocalCockpitPalette.current
    var name by remember(initial.id) { mutableStateOf(initial.name) }
    var tag by remember(initial.id) { mutableStateOf(initial.tag) }
    var editorTab by remember(initial.id) { mutableIntStateOf(0) }

    // Tab 1: ตั้งค่ารถ (Photo 2)
    var autoLock by remember(initial.id) { mutableStateOf(initial.autoLockOnDrive) }
    var lockSound by remember(initial.id) { mutableStateOf(initial.lockSoundEnabled) }
    var pedSound by remember(initial.id) { mutableStateOf(initial.pedestrianSoundMode) }
    var finderMode by remember(initial.id) { mutableStateOf(initial.carFinderMode) }
    var finderDur by remember(initial.id) { mutableIntStateOf(initial.carFinderDurationSec) }
    var wirelessChg by remember(initial.id) { mutableStateOf(initial.wirelessChargingEnabled) }

    // Tab 2: ช่วยขับขี่ (Photo 1)
    var fcw by remember(initial.id) { mutableStateOf(initial.fcwEnabled) }
    var fcwSens by remember(initial.id) { mutableStateOf(initial.fcwSensitivity) }
    var ldw by remember(initial.id) { mutableStateOf(initial.ldwEnabled) }
    var fvsa by remember(initial.id) { mutableStateOf(initial.fvsaEnabled) }
    var hba by remember(initial.id) { mutableStateOf(initial.hbaEnabled) }
    var aeb by remember(initial.id) { mutableStateOf(initial.aebEnabled) }

    var accent by remember(initial.id) { mutableStateOf(initial.accentTheme) }
    var dark by remember(initial.id) { mutableStateOf(initial.darkTheme) }
    var dimPct by remember(initial.id) { mutableIntStateOf(initial.screenDimPercent) }
    var speedWarn by remember(initial.id) { mutableIntStateOf(initial.speedWarningKmh) }
    var pinHome by remember(initial.id) { mutableStateOf(initial.isPinnedOnHome) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Tune, contentDescription = null, tint = palette.accent)
            Spacer(Modifier.width(8.dp))
            Text(strings.editPreset, style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(strings.presetNameLabel) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = palette.accent, unfocusedBorderColor = palette.border),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = tag,
            onValueChange = { tag = it.take(12).uppercase() },
            label = { Text(strings.presetTagLabel) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = palette.accent, unfocusedBorderColor = palette.border),
            modifier = Modifier.fillMaxWidth(),
        )

        OemTabSelector(
            selectedTab = editorTab,
            tab0Label = strings.tabVehicleSettings,
            tab1Label = strings.tabDrivingAssist,
            onSelect = { editorTab = it },
            testTagPrefix = "preset_editor",
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(OemPanelBg)
                .border(1.dp, OemPanelBorder, RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (editorTab == 0) {
                Text(strings.doorLockSection, fontSize = 11.sp, color = Color(0xFF94A3B8), fontWeight = FontWeight.SemiBold)
                NetaOemSwitchRow(strings.autoLockTitle, autoLock) { autoLock = it }
                NetaOemSwitchRow(strings.lockSoundTitle, lockSound) { lockSound = it }

                Text(strings.otherSection, fontSize = 11.sp, color = Color(0xFF94A3B8), fontWeight = FontWeight.SemiBold)
                OemSegmentedRow(
                    label = strings.pedestrianSoundTitle,
                    options = PedestrianSoundMode.entries.map {
                        it to (if (language == AppLanguage.TH) it.labelTh else it.labelEn)
                    },
                    selected = pedSound,
                    onSelect = { pedSound = it },
                )
                OemSegmentedRow(
                    label = strings.carFinderModeTitle,
                    options = CarFinderMode.entries.map {
                        it to (if (language == AppLanguage.TH) it.labelTh else it.labelEn)
                    },
                    selected = finderMode,
                    onSelect = { finderMode = it },
                )
                OemSegmentedRow(
                    label = strings.carFinderDurationTitle,
                    options = CarFinderDuration.entries.map { it.seconds to it.label },
                    selected = finderDur,
                    onSelect = { finderDur = it },
                )
                NetaOemSwitchRow(strings.wirelessChargingTitle, wirelessChg) { wirelessChg = it }
            } else {
                NetaOemSwitchRow(strings.fcwTitle, fcw) { fcw = it }
                if (fcw) {
                    OemSegmentedRow(
                        label = strings.fcwSensitivityTitle,
                        options = FcwSensitivity.entries.map {
                            it to (if (language == AppLanguage.TH) it.labelTh else it.labelEn)
                        },
                        selected = fcwSens,
                        onSelect = { fcwSens = it },
                    )
                }
                NetaOemSwitchRow(strings.ldwTitle, ldw) { ldw = it }
                NetaOemSwitchRow(strings.fvsaTitle, fvsa) { fvsa = it }
                NetaOemSwitchRow(strings.hbaTitle, hba) { hba = it }
                NetaOemSwitchRow(strings.aebTitle, aeb) { aeb = it }
            }
        }

        // Accent swatch selector
        Text(strings.accentColor, style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            AccentTheme.entries.forEach { a ->
                val c = colorForAccent(a)
                val sel = accent == a
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(c)
                        .border(if (sel) 3.dp else 0.dp, palette.textPrimary, CircleShape)
                        .clickable { accent = a },
                ) {
                    if (sel) Icon(Icons.Rounded.Check, contentDescription = null, tint = onAccentTextColor(a), modifier = Modifier.size(18.dp))
                }
            }
        }

        NetaOemSwitchRow(if (dark) strings.nightMode else strings.dayMode, dark) { dark = it }
        NetaOemSwitchRow(strings.pinOnHomeToggle, pinHome) { pinHome = it }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(strings.dimLevelLabel, color = palette.textPrimary)
            Text("$dimPct%", fontFamily = MonoFontFamily, color = palette.accent)
        }
        Slider(
            value = dimPct.toFloat(),
            onValueChange = { dimPct = it.toInt() },
            valueRange = 20f..100f,
            colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent),
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(strings.speedLimitLabel, color = palette.textPrimary)
            Text("$speedWarn km/h", fontFamily = MonoFontFamily, color = palette.accent)
        }
        Slider(
            value = speedWarn.toFloat(),
            onValueChange = { speedWarn = it.toInt() },
            valueRange = 60f..180f,
            colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent),
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = onCancel, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f).height(50.dp)) {
                Text(strings.cancel)
            }
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            name = name.trim().ifBlank { initial.name },
                            tag = tag.trim().ifBlank { "CUSTOM" },
                            autoLockOnDrive = autoLock,
                            lockSoundEnabled = lockSound,
                            pedestrianSoundMode = pedSound,
                            carFinderMode = finderMode,
                            carFinderDurationSec = finderDur,
                            wirelessChargingEnabled = wirelessChg,
                            fcwEnabled = fcw,
                            fcwSensitivity = fcwSens,
                            ldwEnabled = ldw,
                            fvsaEnabled = fvsa,
                            hbaEnabled = hba,
                            aebEnabled = aeb,
                            accentTheme = accent,
                            darkTheme = dark,
                            screenDimPercent = dimPct,
                            speedWarningKmh = speedWarn,
                            isPinnedOnHome = pinHome,
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1.3f).height(50.dp).testTag("save_preset_button"),
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.save)
            }
        }
    }
}

@Composable
private fun <T> OemSegmentedRow(
    label: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, color = Color(0xFFCBD5E1), style = MaterialTheme.typography.bodyMedium)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(OemRowBg)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            options.forEach { (value, text) ->
                val isSelected = value == selected
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) NetaOemBlue else Color.Transparent)
                        .clickable { onSelect(value) }
                        .padding(horizontal = 4.dp),
                ) {
                    Text(
                        text = text,
                        color = if (isSelected) Color.White else Color(0xFF94A3B8),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun NetaOemSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = Color(0xFFF1F5F9),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f).padding(end = 10.dp),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = NetaOemBlue,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFF475569),
            ),
        )
    }
}

fun colorForAccent(accent: AccentTheme): Color = when (accent) {
    AccentTheme.GRAPHITE -> AccentGraphite
    AccentTheme.PHANTOM -> AccentPhantom
    AccentTheme.CYAN -> AccentCyan
    AccentTheme.REDLINE -> AccentRedline
    AccentTheme.SKY -> AccentSky
    AccentTheme.EMERALD -> AccentEmerald
    AccentTheme.AMBER -> AccentAmber
}

private fun onAccentTextColor(accent: AccentTheme): Color = when (accent) {
    AccentTheme.GRAPHITE, AccentTheme.CYAN, AccentTheme.EMERALD, AccentTheme.AMBER -> Color(0xFF0E1115)
    AccentTheme.PHANTOM, AccentTheme.REDLINE, AccentTheme.SKY -> Color.White
}
