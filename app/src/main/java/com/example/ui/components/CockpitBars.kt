package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brightness4
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GpsOff
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppEntry
import com.example.data.CockpitScreen
import com.example.data.CockpitStrings
import com.example.data.GpsState
import com.example.data.SystemStatus
import com.example.ui.theme.LocalCockpitPalette
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusAmberWarn
import com.example.ui.theme.StatusEcoGreen

@Composable
fun CockpitTopStatusBar(
    gpsState: GpsState,
    systemStatus: SystemStatus,
    isDimmed: Boolean,
    strings: CockpitStrings,
    onToggleDim: () -> Unit,
    onOpenPresets: () -> Unit,
    onOpenRelax: () -> Unit,
    onOpenHud: () -> Unit,
    onOpenSettings: () -> Unit,
    onTapGps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCockpitPalette.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Left cluster: GPS + Network + Device Battery
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val gpsColor = when (gpsState) {
                GpsState.ACTIVE -> StatusEcoGreen
                GpsState.SEARCHING -> StatusAmberWarn
                GpsState.NO_PERMISSION, GpsState.PROVIDER_DISABLED -> palette.textMuted
            }
            val gpsText = when (gpsState) {
                GpsState.ACTIVE -> strings.gpsActive
                GpsState.SEARCHING -> "GPS..."
                GpsState.PROVIDER_DISABLED -> strings.gpsOff
                GpsState.NO_PERMISSION -> strings.gpsNoPerm
            }
            Surface(
                color = palette.glassCard,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .testTag("status_gps_chip")
                    .border(1.dp, gpsColor.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onTapGps),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (gpsState == GpsState.ACTIVE || gpsState == GpsState.SEARCHING)
                            Icons.Rounded.GpsFixed else Icons.Rounded.GpsOff,
                        contentDescription = gpsText,
                        tint = gpsColor,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = gpsText,
                        fontFamily = MonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (gpsState == GpsState.ACTIVE) palette.textPrimary else palette.textSecondary,
                    )
                }
            }

            Surface(
                color = palette.glassCard,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.border(1.dp, palette.border, RoundedCornerShape(12.dp)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Icon(
                        imageVector = if (systemStatus.isWifiConnected || systemStatus.isNetworkConnected)
                            Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                        contentDescription = "Network",
                        tint = if (systemStatus.isWifiConnected || systemStatus.isNetworkConnected)
                            palette.accent else palette.textMuted,
                        modifier = Modifier.size(13.dp),
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = when {
                                systemStatus.isCharging -> Icons.Rounded.BatteryChargingFull
                                systemStatus.batteryPercent >= 90 -> Icons.Rounded.BatteryFull
                                else -> Icons.Rounded.BatteryStd
                            },
                            contentDescription = strings.deviceBattery,
                            tint = if (systemStatus.isCharging) StatusEcoGreen
                            else if (systemStatus.batteryPercent <= 20) StatusAmberWarn
                            else palette.textSecondary,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = "${systemStatus.batteryPercent}%",
                            fontFamily = MonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary,
                        )
                    }
                }
            }
        }

        // Right cluster: Presets Bolt, Dimmer, HUD, Settings (all 48.dp touch targets!)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onOpenPresets,
                modifier = Modifier.testTag("top_open_presets_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = strings.presetsTab,
                    tint = palette.accentSecondary,
                    modifier = Modifier.size(22.dp),
                )
            }
            IconButton(
                onClick = onToggleDim,
                modifier = Modifier.testTag("toggle_dim_button"),
            ) {
                Icon(
                    imageVector = if (isDimmed) Icons.Rounded.Brightness4 else Icons.Rounded.BrightnessHigh,
                    contentDescription = strings.nightDim,
                    tint = if (isDimmed) StatusAmberWarn else palette.textSecondary,
                    modifier = Modifier.size(20.dp),
                )
            }
            IconButton(
                onClick = onOpenRelax,
                modifier = Modifier.testTag("open_relax_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.NightlightRound,
                    contentDescription = strings.relaxModeTitle,
                    tint = palette.textSecondary,
                    modifier = Modifier.size(19.dp),
                )
            }
            IconButton(
                onClick = onOpenHud,
                modifier = Modifier.testTag("open_hud_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Speed,
                    contentDescription = strings.hudTab,
                    tint = palette.accent,
                    modifier = Modifier.size(21.dp),
                )
            }
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("open_settings_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = strings.settingsTab,
                    tint = palette.textPrimary,
                    modifier = Modifier.size(21.dp),
                )
            }
        }
    }
}

@Composable
fun MediaControlBar(
    systemStatus: SystemStatus,
    strings: CockpitStrings,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onToggleMute: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onOpenMusicApp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCockpitPalette.current
    val shape = RoundedCornerShape(22.dp)

    Surface(
        color = palette.glassCard,
        shape = shape,
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(listOf(palette.accent.copy(alpha = 0.4f), palette.border, palette.accentSecondary.copy(alpha = 0.35f))),
                shape = shape,
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenMusicApp)
                        .padding(end = 8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(palette.accent.copy(alpha = 0.25f), palette.accentSecondary.copy(alpha = 0.2f))
                                )
                            )
                            .border(1.dp, palette.accent.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (systemStatus.isMusicActive) Icons.Rounded.LibraryMusic
                            else Icons.Rounded.MusicNote,
                            contentDescription = strings.openMusic,
                            tint = palette.accent,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = strings.mediaTitle,
                            fontFamily = MonoFontFamily,
                            fontSize = 10.sp,
                            letterSpacing = 1.sp,
                            color = palette.accent,
                        )
                        Text(
                            text = if (systemStatus.isMusicActive) strings.playing else strings.standby,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary,
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onPrevious, modifier = Modifier.testTag("media_prev_button")) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = palette.textPrimary, modifier = Modifier.size(26.dp))
                    }
                    Surface(
                        onClick = onPlayPause,
                        shape = CircleShape,
                        color = Color.Transparent,
                        modifier = Modifier
                            .testTag("media_play_pause_button")
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(palette.accent, palette.accentSecondary))),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (systemStatus.isMusicActive) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = palette.onAccent,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                    IconButton(onClick = onNext, modifier = Modifier.testTag("media_next_button")) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = palette.textPrimary, modifier = Modifier.size(26.dp))
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onToggleMute, modifier = Modifier.testTag("media_mute_button")) {
                    Icon(
                        imageVector = if (systemStatus.isMuted || systemStatus.volumeCurrent == 0)
                            Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = strings.volume,
                        tint = if (systemStatus.isMuted) StatusAmberWarn else palette.textSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Slider(
                    value = systemStatus.volumeCurrent.toFloat(),
                    onValueChange = { onVolumeChange(it.toInt()) },
                    valueRange = 0f..systemStatus.volumeMax.coerceAtLeast(1).toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = palette.accent,
                        activeTrackColor = palette.accent,
                        inactiveTrackColor = palette.border,
                    ),
                    modifier = Modifier.weight(1f).testTag("media_volume_slider"),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${((systemStatus.volumeCurrent * 100f) / systemStatus.volumeMax.coerceAtLeast(1)).toInt()}%",
                    fontFamily = MonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.accent,
                    modifier = Modifier.width(36.dp),
                    textAlign = TextAlign.End,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppTileCard(
    app: AppEntry,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
) {
    val palette = LocalCockpitPalette.current
    val shape = RoundedCornerShape(18.dp)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(shape)
            .background(palette.glassCard)
            .border(1.dp, palette.border.copy(alpha = 0.85f), shape)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 6.dp, vertical = 11.dp),
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            if (app.icon != null) {
                Image(
                    bitmap = app.icon,
                    contentDescription = app.label,
                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.accentSoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Apps, contentDescription = app.label, tint = palette.accent, modifier = Modifier.size(24.dp))
                }
            }
            if (!badgeText.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(palette.accent)
                        .padding(horizontal = 4.dp, vertical = 1.dp),
                ) {
                    Text(badgeText, fontFamily = MonoFontFamily, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = palette.onAccent)
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = app.label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun QuickDockBar(
    dockApps: List<AppEntry>,
    currentScreen: CockpitScreen,
    strings: CockpitStrings,
    onLaunchApp: (String) -> Unit,
    onHomeClick: () -> Unit,
    onAppsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCockpitPalette.current
    val dockShape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)

    Surface(
        color = palette.surface.copy(alpha = 0.94f),
        shadowElevation = 16.dp,
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.2.dp,
                brush = Brush.horizontalGradient(
                    listOf(
                        palette.border.copy(alpha = 0.35f),
                        palette.accent.copy(alpha = 0.85f),
                        palette.accentSecondary.copy(alpha = 0.85f),
                        palette.border.copy(alpha = 0.35f),
                    )
                ),
                shape = dockShape,
            )
            .clip(dockShape),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val leftApps = dockApps.take(2)
            val rightApps = dockApps.drop(2).take(2)

            if (leftApps.isEmpty()) {
                DockNavButton(Icons.Rounded.Home, strings.homeTab, currentScreen == CockpitScreen.HOME, onHomeClick, "dock_home_button")
            } else {
                leftApps.forEach { app -> DockAppSlot(app = app, onClick = { onLaunchApp(app.packageName) }) }
            }

            // Signature Cyber Glowing Center Button
            Surface(
                onClick = if (currentScreen == CockpitScreen.APPS) onHomeClick else onAppsClick,
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .testTag("dock_apps_button")
                    .height(52.dp)
                    .width(72.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        if (currentScreen == CockpitScreen.APPS) {
                            Brush.linearGradient(listOf(palette.accent, palette.accentSecondary))
                        } else {
                            Brush.linearGradient(listOf(palette.accent.copy(alpha = 0.24f), palette.accentSecondary.copy(alpha = 0.18f)))
                        }
                    )
                    .border(
                        width = 1.3.dp,
                        brush = Brush.linearGradient(listOf(palette.accent, palette.accentSecondary)),
                        shape = RoundedCornerShape(18.dp),
                    ),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (currentScreen == CockpitScreen.APPS) Icons.Rounded.Home else Icons.Rounded.Apps,
                        contentDescription = if (currentScreen == CockpitScreen.APPS) strings.homeTab else strings.appsTab,
                        tint = if (currentScreen == CockpitScreen.APPS) palette.onAccent else palette.accent,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }

            rightApps.forEach { app -> DockAppSlot(app = app, onClick = { onLaunchApp(app.packageName) }) }

            if (rightApps.isEmpty()) {
                DockNavButton(Icons.Rounded.Apps, strings.appsTab, currentScreen == CockpitScreen.APPS, onAppsClick, "dock_apps_fallback_button")
            }
        }
    }
}

@Composable
private fun DockAppSlot(app: AppEntry, onClick: () -> Unit) {
    val palette = LocalCockpitPalette.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .testTag("dock_app_${app.packageName}")
            .size(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(palette.cardElevated.copy(alpha = 0.78f))
            .border(1.dp, palette.border.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
    ) {
        if (app.icon != null) {
            Image(bitmap = app.icon, contentDescription = app.label, modifier = Modifier.size(34.dp).clip(RoundedCornerShape(9.dp)))
        } else {
            Icon(Icons.Rounded.Apps, contentDescription = app.label, tint = palette.textPrimary, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
private fun DockNavButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val palette = LocalCockpitPalette.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .testTag(testTag)
            .size(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) palette.accentSoft else Color.Transparent)
            .clickable(onClick = onClick),
    ) {
        Icon(icon, contentDescription = label, tint = if (selected) palette.accent else palette.textSecondary, modifier = Modifier.size(24.dp))
    }
}

/**
 * Ultra-compact collapsible media control strip so Home stays single-screen without clutter.
 */
@Composable
fun CollapsibleMiniMediaBar(
    systemStatus: SystemStatus,
    strings: CockpitStrings,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onToggleMute: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onOpenMusicApp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCockpitPalette.current
    var expanded by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(16.dp)

    Surface(
        color = palette.glassCard,
        shape = shape,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, palette.border, shape),
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onOpenMusicApp)
                        .padding(vertical = 4.dp),
                ) {
                    Icon(
                        imageVector = if (systemStatus.isMusicActive) Icons.Rounded.LibraryMusic else Icons.Rounded.MusicNote,
                        contentDescription = strings.openMusic,
                        tint = palette.accent,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (systemStatus.isMusicActive) strings.playing else strings.standby,
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onPlayPause, modifier = Modifier.testTag("mini_media_play_button")) {
                        Icon(
                            imageVector = if (systemStatus.isMusicActive) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play/Pause",
                            tint = palette.accent,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    IconButton(onClick = { expanded = !expanded }, modifier = Modifier.testTag("mini_media_expand_button")) {
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Expand Media",
                            tint = palette.textSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            if (expanded) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(onClick = onPrevious) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = palette.textPrimary)
                    }
                    IconButton(onClick = onToggleMute) {
                        Icon(
                            imageVector = if (systemStatus.isMuted || systemStatus.volumeCurrent == 0)
                                Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = strings.volume,
                            tint = if (systemStatus.isMuted) StatusAmberWarn else palette.textSecondary,
                        )
                    }
                    Slider(
                        value = systemStatus.volumeCurrent.toFloat(),
                        onValueChange = { onVolumeChange(it.toInt()) },
                        valueRange = 0f..systemStatus.volumeMax.coerceAtLeast(1).toFloat(),
                        colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent),
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onNext) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = palette.textPrimary)
                    }
                }
            }
        }
    }
}
