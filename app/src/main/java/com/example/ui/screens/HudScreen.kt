package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GpsNotFixed
import androidx.compose.material.icons.rounded.GpsOff
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CockpitStrings
import com.example.data.GpsState
import com.example.data.LauncherPrefs
import com.example.data.TelemetryState
import com.example.ui.components.CompassDialCanvas
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.LocalCockpitPalette
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusAmberWarn
import com.example.ui.theme.StatusEcoGreen
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun HudScreen(
    telemetry: TelemetryState,
    prefs: LauncherPrefs,
    strings: CockpitStrings,
    onBack: () -> Unit,
    onToggleMirror: () -> Unit,
    onResetTrip: () -> Unit,
    onRequestGps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCockpitPalette.current
    val overLimit = telemetry.gpsState == GpsState.ACTIVE && telemetry.speedKmh >= prefs.speedWarningKmh
    val hudAccent = if (overLimit) StatusAmberWarn else palette.accent

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(if (prefs.hudMirrored) Color.Black else Color.Transparent)
            .padding(horizontal = 18.dp),
    ) {
        // Controls header (not mirrored so user can easily tap!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("hud_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = strings.homeTab,
                        tint = if (prefs.hudMirrored) Color.White else palette.textPrimary,
                    )
                }
                Column {
                    Text(
                        text = strings.hudTab,
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (prefs.hudMirrored) Color.White else palette.textPrimary,
                    )
                    Text(
                        text = if (prefs.hudMirrored) strings.mirrorActive else prefs.vehicleName,
                        fontFamily = MonoFontFamily,
                        fontSize = 11.sp,
                        color = hudAccent,
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    color = if (prefs.hudMirrored) hudAccent else palette.glassCard,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .testTag("hud_mirror_button")
                        .border(1.dp, hudAccent.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onToggleMirror),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Flip,
                            contentDescription = strings.mirrorHud,
                            tint = if (prefs.hudMirrored) Color.Black else hudAccent,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.mirrorHud,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (prefs.hudMirrored) Color.Black else palette.textPrimary,
                        )
                    }
                }
            }
        }

        // Mirrorable HUD body
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .graphicsLayer {
                    scaleX = if (prefs.hudMirrored) -1f else 1f
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Spacer(Modifier.height(6.dp))

            // Huge Speed Readout
            Surface(
                color = if (prefs.hudMirrored) Color.Black else palette.glassCard,
                shape = RoundedCornerShape(32.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (overLimit) 2.dp else 1.2.dp,
                        color = hudAccent.copy(alpha = if (overLimit) 0.9f else 0.4f),
                        shape = RoundedCornerShape(32.dp),
                    ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp, horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = if (telemetry.gpsState == GpsState.ACTIVE)
                            telemetry.speedKmh.roundToInt().toString()
                        else "--",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 116.sp,
                        lineHeight = 112.sp,
                        letterSpacing = (-4).sp,
                        color = if (overLimit) StatusAmberWarn else if (prefs.hudMirrored) Color.White else palette.textPrimary,
                    )
                    Text(
                        text = strings.speedUnit,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        letterSpacing = 3.sp,
                        color = hudAccent,
                    )
                    Spacer(Modifier.height(10.dp))

                    val (gpsIcon, gpsText, gpsColor) = when (telemetry.gpsState) {
                        GpsState.ACTIVE -> Triple(
                            Icons.Rounded.GpsFixed,
                            if (overLimit) "${strings.speedExceeded} (${prefs.speedWarningKmh} km/h)"
                            else "${strings.gpsActive} ±${telemetry.accuracyMeters?.roundToInt() ?: 0}m",
                            if (overLimit) StatusAmberWarn else StatusEcoGreen,
                        )
                        GpsState.SEARCHING -> Triple(Icons.Rounded.GpsNotFixed, strings.gpsSearching, StatusAmberWarn)
                        GpsState.PROVIDER_DISABLED -> Triple(Icons.Rounded.GpsOff, strings.gpsTapSettings, StatusAmberWarn)
                        GpsState.NO_PERMISSION -> Triple(Icons.Rounded.GpsFixed, strings.gpsTapEnable, hudAccent)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(gpsColor.copy(alpha = 0.16f))
                            .clickable(
                                enabled = telemetry.gpsState == GpsState.NO_PERMISSION || telemetry.gpsState == GpsState.PROVIDER_DISABLED,
                                onClick = onRequestGps,
                            )
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                    ) {
                        Icon(gpsIcon, contentDescription = null, tint = gpsColor, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(gpsText, style = MaterialTheme.typography.labelLarge, color = gpsColor)
                    }
                }
            }

            // Compass + Trip stats row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = if (prefs.hudMirrored) Color.Black else palette.glassCard,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .border(1.dp, palette.border, RoundedCornerShape(24.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier.size(116.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CompassDialCanvas(
                                headingDeg = telemetry.headingDeg,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = telemetry.headingLabel,
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                    color = if (prefs.hudMirrored) Color.White else palette.textPrimary,
                                )
                                Text(
                                    text = "${telemetry.headingDeg.roundToInt()}°",
                                    fontFamily = MonoFontFamily,
                                    fontSize = 11.sp,
                                    color = hudAccent,
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1.1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HudMetricCard(
                        label = strings.tripDist,
                        value = "${String.format(Locale.US, "%.2f", telemetry.tripDistanceKm)} km",
                        mirrored = prefs.hudMirrored,
                    )
                    HudMetricCard(
                        label = strings.tripTime,
                        value = formatDurationCompact(telemetry.tripElapsedSec),
                        mirrored = prefs.hudMirrored,
                    )
                    HudMetricCard(
                        label = "${strings.tripMax} / ${strings.tripAvg}",
                        value = "${telemetry.maxSpeedKmh.roundToInt()} / ${telemetry.avgSpeedKmh.roundToInt()} km/h",
                        mirrored = prefs.hudMirrored,
                    )
                }
            }

            // Altitude & Coordinates card
            Surface(
                color = if (prefs.hudMirrored) Color.Black else palette.glassCard,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, palette.border, RoundedCornerShape(20.dp)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = strings.altitude,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textMuted,
                        )
                        Text(
                            text = if (telemetry.gpsState == GpsState.ACTIVE) "${telemetry.altitudeMeters.roundToInt()} m" else "--",
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = if (prefs.hudMirrored) Color.White else palette.textPrimary,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = strings.coordinates,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textMuted,
                        )
                        val coordText = if (telemetry.latitude != null && telemetry.longitude != null) {
                            String.format(Locale.US, "%.4f, %.4f", telemetry.latitude, telemetry.longitude)
                        } else "--"
                        Text(
                            text = coordText,
                            fontFamily = MonoFontFamily,
                            fontSize = 13.sp,
                            color = if (prefs.hudMirrored) Color.White else palette.textSecondary,
                            textAlign = TextAlign.End,
                        )
                    }
                }
            }

            Button(
                onClick = onResetTrip,
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.cardElevated,
                    contentColor = if (prefs.hudMirrored) Color.White else palette.textPrimary,
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("hud_reset_trip_button")
                    .border(1.dp, palette.border, RoundedCornerShape(16.dp)),
            ) {
                Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(strings.reset, style = MaterialTheme.typography.titleMedium)
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun HudMetricCard(
    label: String,
    value: String,
    mirrored: Boolean,
) {
    val palette = LocalCockpitPalette.current
    Surface(
        color = if (mirrored) Color.Black else palette.glassCard,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, palette.border, RoundedCornerShape(18.dp)),
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textMuted,
            )
            Text(
                text = value,
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = if (mirrored) Color.White else palette.textPrimary,
            )
        }
    }
}
