package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Brightness4
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SettingsApplications
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AccentTheme
import com.example.data.AppEntry
import com.example.data.AppLanguage
import com.example.data.BackdropStyle
import com.example.data.CockpitStrings
import com.example.data.LauncherPrefs
import com.example.ui.theme.LocalCockpitPalette
import com.example.ui.theme.MonoFontFamily
import kotlin.math.roundToInt

private enum class AppPickerTarget { NAV, MUSIC, CAR_SETTINGS }

@Composable
fun SettingsScreen(
    prefs: LauncherPrefs,
    installedApps: List<AppEntry>,
    strings: CockpitStrings,
    onBack: () -> Unit,
    onSaveVehicleProfile: (String, String) -> Unit,
    onSelectAccent: (AccentTheme) -> Unit,
    onSelectDarkTheme: (Boolean) -> Unit,
    onToggleAutoDayNight: (Boolean) -> Unit,
    sunScheduleText: String,
    onSelectBackdrop: (BackdropStyle) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelect24Hour: (Boolean) -> Unit,
    onChangeDimLevel: (Float) -> Unit,
    onChangeSpeedLimit: (Int) -> Unit,
    onChangeFullRangeKm: (Int) -> Unit,
    onSelectNavApp: (String) -> Unit,
    onSelectMusicApp: (String) -> Unit,
    onSelectCarSettingsApp: (String) -> Unit,
    onOpenHomePicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCockpitPalette.current
    var nameInput by remember(prefs.vehicleName) { mutableStateOf(prefs.vehicleName) }
    var sublabelInput by remember(prefs.plateOrSublabel) { mutableStateOf(prefs.plateOrSublabel) }
    var pickerTarget by remember { mutableStateOf<AppPickerTarget?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("settings_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = strings.homeTab,
                    tint = palette.textPrimary,
                )
            }
            Text(
                text = strings.settingsTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = palette.textPrimary,
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 28.dp),
        ) {
            item {
                SettingsSectionCard(title = strings.defaultLauncherSection, icon = Icons.Rounded.Home) {
                    Text(strings.defaultLauncherHint, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onOpenHomePicker,
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("set_default_launcher_button"),
                    ) {
                        Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.defaultLauncherBtn, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            item {
                SettingsSectionCard(title = strings.vehicleProfile, icon = Icons.Rounded.DirectionsCar) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text(strings.vehicleNameLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.accent,
                            unfocusedBorderColor = palette.border,
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary,
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("settings_vehicle_name_input"),
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = sublabelInput,
                        onValueChange = { sublabelInput = it },
                        label = { Text(strings.vehicleSublabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.accent,
                            unfocusedBorderColor = palette.border,
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary,
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("settings_vehicle_sublabel_input"),
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(strings.fullRangeLabel, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                        Text("${prefs.fullChargeRangeKm} km", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, color = palette.accent)
                    }
                    Slider(
                        value = prefs.fullChargeRangeKm.toFloat(),
                        onValueChange = { onChangeFullRangeKm(it.roundToInt()) },
                        valueRange = 200f..382f,
                        colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent, inactiveTrackColor = palette.border),
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { onSaveVehicleProfile(nameInput, sublabelInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accentSoft, contentColor = palette.accent),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .border(1.dp, palette.accent.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                            .testTag("settings_save_vehicle_button"),
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.save, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            item {
                SettingsSectionCard(title = strings.appearance, icon = Icons.Rounded.Palette) {
                    Text(strings.themeMode, style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SelectableTogglePill(strings.nightMode, prefs.darkTheme, { onSelectDarkTheme(true) }, Modifier.weight(1f), Icons.Rounded.Brightness4)
                        SelectableTogglePill(strings.dayMode, !prefs.darkTheme, { onSelectDarkTheme(false) }, Modifier.weight(1f), Icons.Rounded.WbSunny)
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(strings.autoSunLabel, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                            Text(sunScheduleText, fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall, color = palette.textMuted)
                        }
                        Switch(
                            checked = prefs.autoDayNightBySun,
                            onCheckedChange = onToggleAutoDayNight,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = palette.onAccent,
                                checkedTrackColor = palette.accent,
                            ),
                            modifier = Modifier.testTag("auto_sun_switch"),
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                    Text(strings.accentColor, style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        AccentTheme.entries.forEach { accent ->
                            val swatchColor = colorForAccent(accent)
                            val selected = prefs.accentTheme == accent
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .testTag("accent_swatch_${accent.key}")
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectAccent(accent) }
                                    .padding(6.dp),
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                        .border(if (selected) 3.dp else 1.dp, if (selected) palette.textPrimary else Color.Transparent, CircleShape),
                                ) {
                                    if (selected) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = if (prefs.language == AppLanguage.TH) accent.labelTh else accent.labelEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) palette.textPrimary else palette.textMuted,
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Text(strings.backdropStyle, style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BackdropStyle.entries.forEach { style ->
                            SelectableTogglePill(
                                label = if (prefs.language == AppLanguage.TH) style.labelTh else style.labelEn,
                                selected = prefs.backdropStyle == style,
                                onClick = { onSelectBackdrop(style) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Text(strings.languageLabel, style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            SelectableTogglePill(lang.label, prefs.language == lang, { onSelectLanguage(lang) }, Modifier.weight(1f), Icons.Rounded.Language)
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Text(strings.clockFormat, style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SelectableTogglePill("24H", prefs.use24HourClock, { onSelect24Hour(true) }, Modifier.weight(1f), Icons.Rounded.Schedule)
                        SelectableTogglePill("12H", !prefs.use24HourClock, { onSelect24Hour(false) }, Modifier.weight(1f), Icons.Rounded.Schedule)
                    }
                }
            }

            item {
                SettingsSectionCard(title = strings.drivePrefs, icon = Icons.Rounded.Speed) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(strings.speedLimitLabel, style = MaterialTheme.typography.bodyLarge, color = palette.textPrimary)
                        Text("${prefs.speedWarningKmh} km/h", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, color = palette.accent)
                    }
                    Slider(
                        value = prefs.speedWarningKmh.toFloat(),
                        onValueChange = { onChangeSpeedLimit(it.roundToInt()) },
                        valueRange = 60f..160f,
                        steps = 19,
                        colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent, inactiveTrackColor = palette.border),
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(strings.dimLevelLabel, style = MaterialTheme.typography.bodyLarge, color = palette.textPrimary)
                        Text(
                            text = if (prefs.screenDimLevel >= 0.98f) strings.brightnessNormal else "${(prefs.screenDimLevel * 100).roundToInt()}%",
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = palette.accent,
                        )
                    }
                    Slider(
                        value = prefs.screenDimLevel,
                        onValueChange = onChangeDimLevel,
                        valueRange = 0.2f..1.0f,
                        colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent, inactiveTrackColor = palette.border),
                    )
                }
            }

            item {
                val navLabel = installedApps.firstOrNull { it.packageName == prefs.preferredNavPackage }?.label ?: strings.notSet
                val musicLabel = installedApps.firstOrNull { it.packageName == prefs.preferredMusicPackage }?.label ?: strings.notSet
                val carSettingsLabel = installedApps.firstOrNull { it.packageName == prefs.carSettingsPackage }?.label ?: strings.notSet
                SettingsSectionCard(title = strings.preferredAppsSection, icon = Icons.Rounded.Navigation) {
                    ShortcutPickerRow(Icons.Rounded.SettingsApplications, strings.carSettingsAppLabel, carSettingsLabel) {
                        pickerTarget = AppPickerTarget.CAR_SETTINGS
                    }
                    Spacer(Modifier.height(8.dp))
                    ShortcutPickerRow(Icons.Rounded.Navigation, strings.openNav, navLabel) {
                        pickerTarget = AppPickerTarget.NAV
                    }
                    Spacer(Modifier.height(8.dp))
                    ShortcutPickerRow(Icons.Rounded.LibraryMusic, strings.openMusic, musicLabel) {
                        pickerTarget = AppPickerTarget.MUSIC
                    }
                }
            }
        }
    }

    val currentTarget = pickerTarget
    if (currentTarget != null) {
        AlertDialog(
            onDismissRequest = { pickerTarget = null },
            containerColor = palette.surface,
            title = {
                Text(
                    text = when (currentTarget) {
                        AppPickerTarget.NAV -> strings.setNavApp
                        AppPickerTarget.MUSIC -> strings.setMusicApp
                        AppPickerTarget.CAR_SETTINGS -> strings.carSettingsAppLabel
                    },
                    color = palette.textPrimary,
                )
            },
            text = {
                LazyColumn(modifier = Modifier.height(320.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(installedApps, key = { it.packageName }) { app ->
                        val selected = when (currentTarget) {
                            AppPickerTarget.NAV -> app.packageName == prefs.preferredNavPackage
                            AppPickerTarget.MUSIC -> app.packageName == prefs.preferredMusicPackage
                            AppPickerTarget.CAR_SETTINGS -> app.packageName == prefs.carSettingsPackage
                        }
                        Surface(
                            color = if (selected) palette.accentSoft else palette.cardElevated,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    when (currentTarget) {
                                        AppPickerTarget.NAV -> onSelectNavApp(app.packageName)
                                        AppPickerTarget.MUSIC -> onSelectMusicApp(app.packageName)
                                        AppPickerTarget.CAR_SETTINGS -> onSelectCarSettingsApp(app.packageName)
                                    }
                                    pickerTarget = null
                                },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = app.label,
                                    color = if (selected) palette.accent else palette.textPrimary,
                                    style = MaterialTheme.typography.bodyLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                if (selected) Icon(Icons.Rounded.Check, null, tint = palette.accent, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickerTarget = null }) { Text(strings.close, color = palette.accent) }
            },
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit,
) {
    val palette = LocalCockpitPalette.current
    val shape = RoundedCornerShape(24.dp)
    Surface(
        color = palette.glassCard,
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                Brush.linearGradient(listOf(palette.border, palette.accent.copy(alpha = 0.3f))),
                shape,
            ),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 12.dp)) {
                Box(
                    modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(palette.accentSoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(10.dp))
                Text(title, style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
            }
            content()
        }
    }
}

@Composable
private fun SelectableTogglePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    val palette = LocalCockpitPalette.current
    val shape = RoundedCornerShape(14.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .height(48.dp)
            .clip(shape)
            .background(if (selected) palette.accentSoft else palette.cardElevated)
            .border(1.dp, if (selected) palette.accent else palette.border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
    ) {
        if (icon != null) {
            Icon(icon, null, tint = if (selected) palette.accent else palette.textSecondary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
        }
        Text(label, style = MaterialTheme.typography.labelLarge, color = if (selected) palette.accent else palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun ShortcutPickerRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val palette = LocalCockpitPalette.current
    val shape = RoundedCornerShape(14.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.cardElevated)
            .border(1.dp, palette.border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Icon(icon, null, tint = palette.accent, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
