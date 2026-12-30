package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppEntry
import com.example.data.AppLanguage
import com.example.data.CarSettingPreset
import com.example.data.CockpitStrings
import com.example.data.DriveEfficiencyMode
import com.example.data.FavoritePlace
import com.example.data.LauncherPrefs
import com.example.data.NewsFeedState
import com.example.data.ObdState
import com.example.data.SystemStatus
import com.example.data.TelemetryState
import com.example.data.WeatherState
import com.example.ui.components.AppTileCard
import com.example.ui.components.CollapsibleMiniMediaBar
import com.example.ui.components.SplitBatteryAndNewsCard
import com.example.ui.components.SplitCarMapCard
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.LocalCockpitPalette
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusEcoGreen
import java.util.Locale

@Composable
fun HomeDashboardScreen(
    nowMillis: Long,
    prefs: LauncherPrefs,
    telemetry: TelemetryState,
    systemStatus: SystemStatus,
    weatherState: WeatherState,
    obdState: ObdState,
    newsState: NewsFeedState,
    frequentApps: List<AppEntry>,
    strings: CockpitStrings,
    onRequestGps: () -> Unit,
    onRetryWeather: () -> Unit,
    onOpenApps: () -> Unit,
    onOpenPresets: () -> Unit,
    onApplyPreset: (CarSettingPreset) -> Unit,
    onViewPresetChecklist: (CarSettingPreset) -> Unit,
    isAccessibilityEnabled: Boolean,
    onOpenHereWeGo: () -> Unit,
    onFindChargers: () -> Unit,
    onClickFavoritePlace: (FavoritePlace) -> Unit,
    onEditFavoritePlace: (FavoritePlace) -> Unit,
    onSetBatteryPct: (Int) -> Unit,
    onStepBattery: (Int) -> Unit,
    onSelectEfficiency: (DriveEfficiencyMode) -> Unit,
    onOpenChargeCalc: () -> Unit,
    onOpenObdSheet: () -> Unit,
    onRefreshNews: () -> Unit,
    onOpenNewsSheet: () -> Unit,
    onOpenNewsUrl: (String) -> Unit,
    onOpenMusicApp: () -> Unit,
    onMediaPrev: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaMute: () -> Unit,
    onMediaVolume: (Int) -> Unit,
    onLaunchApp: (String) -> Unit,
    onLongPressApp: (AppEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val homePresets = prefs.presets.filter { it.isPinnedOnHome }.ifEmpty { prefs.presets.take(1) }
    val activePreset = homePresets.firstOrNull { it.id == prefs.activePresetId } ?: homePresets.firstOrNull()

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 700.dp

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                LazyColumn(
                    modifier = Modifier.weight(1.02f).fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 10.dp),
                ) {
                    item {
                        SplitCarMapCard(
                            nowMillis = nowMillis,
                            prefs = prefs,
                            telemetry = telemetry,
                            weatherState = weatherState,
                            strings = strings,
                            onRequestGps = onRequestGps,
                            onRetryWeather = onRetryWeather,
                            onOpenHereWeGo = onOpenHereWeGo,
                            onFindChargers = onFindChargers,
                            onClickPlace = onClickFavoritePlace,
                            onEditPlace = onEditFavoritePlace,
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(0.98f).fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 10.dp),
                ) {
                    item {
                        SplitBatteryAndNewsCard(
                            nowMillis = nowMillis,
                            prefs = prefs,
                            weatherState = weatherState,
                            obdState = obdState,
                            newsState = newsState,
                            strings = strings,
                            onSetBatteryPct = onSetBatteryPct,
                            onStepBattery = onStepBattery,
                            onSelectEfficiency = onSelectEfficiency,
                            onOpenChargeCalc = onOpenChargeCalc,
                            onOpenObdSheet = onOpenObdSheet,
                            onRefreshNews = onRefreshNews,
                            onOpenNewsSheet = onOpenNewsSheet,
                            onOpenNewsUrl = onOpenNewsUrl,
                        )
                    }
                    if (activePreset != null) {
                        item {
                            CompactOneTapShortcutBar(
                                preset = activePreset,
                                language = prefs.language,
                                isAccessibilityEnabled = isAccessibilityEnabled,
                                strings = strings,
                                onApply = { onApplyPreset(activePreset) },
                                onViewChecklist = { onViewPresetChecklist(activePreset) },
                                onManageClick = onOpenPresets,
                            )
                        }
                    }
                    item {
                        CollapsibleMiniMediaBar(
                            systemStatus = systemStatus,
                            strings = strings,
                            onPrevious = onMediaPrev,
                            onPlayPause = onMediaPlayPause,
                            onNext = onMediaNext,
                            onToggleMute = onMediaMute,
                            onVolumeChange = onMediaVolume,
                            onOpenMusicApp = onOpenMusicApp,
                        )
                    }
                    item {
                        FrequentAppsSection(
                            apps = frequentApps,
                            prefs = prefs,
                            strings = strings,
                            maxApps = 8,
                            onManageClick = onOpenApps,
                            onLaunchApp = onLaunchApp,
                            onLongPressApp = onLongPressApp,
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 10.dp),
            ) {
                item {
                    SplitCarMapCard(
                        nowMillis = nowMillis,
                        prefs = prefs,
                        telemetry = telemetry,
                        weatherState = weatherState,
                        strings = strings,
                        onRequestGps = onRequestGps,
                        onRetryWeather = onRetryWeather,
                        onOpenHereWeGo = onOpenHereWeGo,
                        onFindChargers = onFindChargers,
                        onClickPlace = onClickFavoritePlace,
                        onEditPlace = onEditFavoritePlace,
                    )
                }

                item {
                    SplitBatteryAndNewsCard(
                        nowMillis = nowMillis,
                        prefs = prefs,
                        weatherState = weatherState,
                        obdState = obdState,
                        newsState = newsState,
                        strings = strings,
                        onSetBatteryPct = onSetBatteryPct,
                        onStepBattery = onStepBattery,
                        onSelectEfficiency = onSelectEfficiency,
                        onOpenChargeCalc = onOpenChargeCalc,
                        onOpenObdSheet = onOpenObdSheet,
                        onRefreshNews = onRefreshNews,
                        onOpenNewsSheet = onOpenNewsSheet,
                        onOpenNewsUrl = onOpenNewsUrl,
                    )
                }

                if (activePreset != null) {
                    item {
                        CompactOneTapShortcutBar(
                            preset = activePreset,
                            language = prefs.language,
                            isAccessibilityEnabled = isAccessibilityEnabled,
                            strings = strings,
                            onApply = { onApplyPreset(activePreset) },
                            onViewChecklist = { onViewPresetChecklist(activePreset) },
                            onManageClick = onOpenPresets,
                        )
                    }
                }

                item {
                    CollapsibleMiniMediaBar(
                        systemStatus = systemStatus,
                        strings = strings,
                        onPrevious = onMediaPrev,
                        onPlayPause = onMediaPlayPause,
                        onNext = onMediaNext,
                        onToggleMute = onMediaMute,
                        onVolumeChange = onMediaVolume,
                        onOpenMusicApp = onOpenMusicApp,
                    )
                }

                item {
                    FrequentAppsSection(
                        apps = frequentApps,
                        prefs = prefs,
                        strings = strings,
                        maxApps = 4,
                        onManageClick = onOpenApps,
                        onLaunchApp = onLaunchApp,
                        onLongPressApp = onLongPressApp,
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactOneTapShortcutBar(
    preset: CarSettingPreset,
    language: AppLanguage,
    isAccessibilityEnabled: Boolean,
    strings: CockpitStrings,
    onApply: () -> Unit,
    onViewChecklist: () -> Unit,
    onManageClick: () -> Unit,
) {
    val palette = LocalCockpitPalette.current
    val statusColor = if (isAccessibilityEnabled) StatusEcoGreen else AccentAmber
    val shape = RoundedCornerShape(18.dp)

    Surface(
        color = palette.glassCard,
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, palette.border, shape),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onManageClick)
                    .padding(end = 4.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(statusColor),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (language == AppLanguage.TH) "ทางลัดรถ · 11 ค่า" else "CAR SHORTCUT · 11",
                        fontFamily = MonoFontFamily,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        maxLines = 1,
                    )
                }
                Text(
                    text = preset.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            OutlinedButton(
                onClick = onViewChecklist,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("home_checklist_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Checklist,
                    contentDescription = strings.viewChecklist,
                    tint = palette.textPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }

            Button(
                onClick = onApply,
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accent,
                    contentColor = palette.onAccent,
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 14.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("home_run_1tap_button"),
            ) {
                Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "1-TAP",
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                )
            }
        }
    }
}

@Composable
private fun FrequentAppsSection(
    apps: List<AppEntry>,
    prefs: LauncherPrefs,
    strings: CockpitStrings,
    maxApps: Int,
    onManageClick: () -> Unit,
    onLaunchApp: (String) -> Unit,
    onLongPressApp: (AppEntry) -> Unit,
) {
    val palette = LocalCockpitPalette.current

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = strings.frequentAppsTitle,
                fontFamily = MonoFontFamily,
                fontSize = 10.sp,
                letterSpacing = 1.sp,
                color = palette.textSecondary,
            )
            Surface(
                color = palette.cardElevated,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .testTag("manage_pins_button")
                    .border(1.dp, palette.border, RoundedCornerShape(10.dp))
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onManageClick),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = strings.managePins, tint = palette.accent, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.managePins, style = MaterialTheme.typography.labelSmall, color = palette.textPrimary)
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        if (apps.isEmpty()) {
            Surface(
                color = palette.glassCard,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onManageClick),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(palette.accentSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = palette.accent)
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(strings.emptyPinned, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                }
            }
        } else {
            val rows = apps.take(maxApps).chunked(4)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rows.forEach { rowItems ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowItems.forEach { app ->
                            val badge = when (app.packageName) {
                                prefs.preferredNavPackage -> strings.navAssigned
                                prefs.preferredMusicPackage -> strings.musicAssigned
                                else -> null
                            }
                            AppTileCard(
                                app = app,
                                badgeText = badge,
                                onClick = { onLaunchApp(app.packageName) },
                                onLongClick = { onLongPressApp(app) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(4 - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

fun formatDurationCompact(totalSec: Long): String {
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return if (h > 0) String.format(Locale.US, "%d:%02d", h, m)
    else String.format(Locale.US, "%02d:%02d", m, s)
}
