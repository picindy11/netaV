package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EvStation
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.ChargerPowerOption
import com.example.data.CockpitStrings
import com.example.data.FavoritePlace
import com.example.data.FavoritePlaceType
import com.example.data.LauncherPrefs
import com.example.data.ObdConnectionStatus
import com.example.data.ObdState
import com.example.data.PairedBtDevice
import com.example.data.TelemetryState
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.LocalCockpitPalette
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusAmberWarn
import com.example.ui.theme.StatusDangerRed
import com.example.ui.theme.StatusEcoGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Interactive EV Charge Time & Cost Calculator Sheet tailored for Neta V II (36.1 kWh LFP).
 */
@Composable
fun ChargeCalculatorSheet(
    prefs: LauncherPrefs,
    nowMillis: Long,
    strings: CockpitStrings,
    onSave: (targetPct: Int, powerKw: Float, rateThb: Float) -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalCockpitPalette.current
    var targetPct by remember(prefs.targetChargePercent) { mutableIntStateOf(prefs.targetChargePercent) }
    var powerKw by remember(prefs.chargerPowerKw) { mutableFloatStateOf(prefs.chargerPowerKw) }
    var rateThb by remember(prefs.electricityRateThb) { mutableFloatStateOf(prefs.electricityRateThb) }

    val tempPrefs = prefs.copy(
        targetChargePercent = targetPct,
        chargerPowerKw = powerKw,
        electricityRateThb = rateThb,
    )
    val neededKwh = tempPrefs.energyNeededKwh
    val totalMin = tempPrefs.estimatedChargeMinutes
    val costThb = tempPrefs.estimatedChargeCostThb
    val finishTimeText = remember(nowMillis, totalMin) {
        SimpleDateFormat("HH:mm", Locale.US).format(Date(nowMillis + totalMin * 60_000L))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, tint = StatusEcoGreen, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(8.dp))
            Text(strings.chargeCalcTitle, style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
        }

        // Big numeric summary card
        Surface(
            color = palette.cardElevated,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, palette.border, RoundedCornerShape(18.dp)),
        ) {
            if (totalMin <= 0) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(Icons.Rounded.CheckCircle, null, tint = StatusEcoGreen, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.alreadyReachedTarget, color = StatusEcoGreen, fontWeight = FontWeight.Medium)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    CalcMetric(
                        label = strings.estTimeLabel,
                        value = formatMinutesPretty(totalMin, prefs.language),
                        accent = StatusEcoGreen,
                        modifier = Modifier.weight(1f),
                    )
                    CalcMetric(
                        label = strings.finishAtLabel,
                        value = finishTimeText,
                        accent = palette.accent,
                        modifier = Modifier.weight(1f),
                    )
                    CalcMetric(
                        label = strings.estCostLabel,
                        value = "฿${costThb.roundToInt()}",
                        accent = StatusAmberWarn,
                        modifier = Modifier.weight(0.9f),
                    )
                }
            }
        }

        Text(
            text = "${strings.energyNeededLabel}: ${String.format(Locale.US, "%.1f", neededKwh)} kWh (${prefs.carBatteryPercent}% → $targetPct%)",
            fontFamily = MonoFontFamily,
            fontSize = 11.sp,
            color = palette.textSecondary,
        )

        // Target SOC slider
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(strings.targetSocLabel, color = palette.textPrimary)
            Text("$targetPct%", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, color = palette.accent)
        }
        Slider(
            value = targetPct.toFloat().coerceIn(20f, 100f),
            onValueChange = { targetPct = it.roundToInt() },
            valueRange = 20f..100f,
            colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = StatusEcoGreen),
            modifier = Modifier.testTag("charge_target_slider"),
        )

        // Charger Power preset chips matched to Neta V II
        Text(strings.chargerPowerLabel, color = palette.textPrimary, style = MaterialTheme.typography.titleSmall)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ChargerPowerOption.entries.chunked(3).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { opt ->
                        val selected = kotlin.math.abs(powerKw - opt.kw) < 0.5f
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) palette.accentSoft else palette.cardElevated)
                                .border(1.dp, if (selected) palette.accent else palette.border, RoundedCornerShape(12.dp))
                                .clickable {
                                    powerKw = opt.kw
                                    rateThb = opt.defaultRateThb
                                },
                        ) {
                            Text(
                                text = opt.label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) palette.accent else palette.textSecondary,
                                maxLines = 1,
                            )
                        }
                    }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }

        // Electricity rate slider (THB/kWh)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(strings.tariffLabel, color = palette.textPrimary)
            Text(String.format(Locale.US, "฿%.1f/kWh", rateThb), fontFamily = MonoFontFamily, color = palette.accent)
        }
        Slider(
            value = rateThb,
            onValueChange = { rateThb = ((it * 2f).roundToInt() / 2f) },
            valueRange = 2.0f..12.0f,
            colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = StatusAmberWarn),
        )

        Button(
            onClick = {
                onSave(targetPct, powerKw, rateThb)
                onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_charge_calc_button"),
        ) {
            Icon(Icons.Rounded.Schedule, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(strings.save, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun CalcMetric(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCockpitPalette.current
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontFamily = MonoFontFamily, fontSize = 9.sp, color = palette.textMuted, maxLines = 1)
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Sheet to save or edit a 1-Tap Favorite Place (Home / Work / Favorite Charger) using real GPS.
 */
@Composable
fun FavoritePlaceSheet(
    place: FavoritePlace,
    telemetry: TelemetryState,
    strings: CockpitStrings,
    onSave: (FavoritePlace) -> Unit,
    onNavigate: (FavoritePlace) -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalCockpitPalette.current
    var name by remember(place.type) { mutableStateOf(place.label) }
    var lat by remember(place.type) { mutableStateOf(place.lat) }
    var lon by remember(place.type) { mutableStateOf(place.lon) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = when (place.type) {
                    FavoritePlaceType.HOME -> Icons.Rounded.Home
                    FavoritePlaceType.WORK -> Icons.Rounded.Work
                    FavoritePlaceType.CHARGER -> Icons.Rounded.EvStation
                },
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(place.label, style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it.take(24) },
            label = { Text(strings.placeNameLabel) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = palette.accent, unfocusedBorderColor = palette.border),
            modifier = Modifier.fillMaxWidth(),
        )

        Surface(
            color = palette.cardElevated,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().border(1.dp, palette.border, RoundedCornerShape(14.dp)),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                val hasCurrent = lat != null && lon != null
                Text(
                    text = if (hasCurrent) String.format(Locale.US, "%.5f, %.5f", lat, lon) else strings.placeNotSaved,
                    fontFamily = MonoFontFamily,
                    fontSize = 12.sp,
                    color = if (hasCurrent) StatusEcoGreen else palette.textMuted,
                )
            }
        }

        OutlinedButton(
            onClick = {
                if (telemetry.latitude != null && telemetry.longitude != null) {
                    lat = telemetry.latitude
                    lon = telemetry.longitude
                }
            },
            enabled = telemetry.latitude != null && telemetry.longitude != null,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_current_gps_button"),
        ) {
            Icon(Icons.Rounded.LocationOn, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(strings.saveCurrentGpsHere)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            if (lat != null && lon != null) {
                OutlinedButton(
                    onClick = {
                        onNavigate(place.copy(label = name.ifBlank { place.label }, lat = lat, lon = lon))
                        onDismiss()
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Text(strings.navigateHere, color = palette.accent)
                }
            }
            Button(
                onClick = {
                    onSave(place.copy(label = name.trim().ifBlank { place.label }, lat = lat, lon = lon))
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1.2f).height(48.dp).testTag("confirm_save_place_button"),
            ) {
                Text(strings.savePlaceBtn, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * Real Bluetooth Classic SPP ELM327 OBD2 Device Picker & Live Status Sheet.
 */
@Composable
fun Obd2ConnectionSheet(
    obdState: ObdState,
    pairedDevices: List<PairedBtDevice>,
    strings: CockpitStrings,
    onRequestPermission: () -> Unit,
    onRefresh: () -> Unit,
    onConnect: (PairedBtDevice) -> Unit,
    onDisconnect: () -> Unit,
) {
    val palette = LocalCockpitPalette.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (obdState.status == ObdConnectionStatus.CONNECTED) Icons.Rounded.BluetoothConnected else Icons.Rounded.Bluetooth,
                    contentDescription = null,
                    tint = if (obdState.status == ObdConnectionStatus.CONNECTED) StatusEcoGreen else palette.accent,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(strings.obdTitle, style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
            }
            IconButton(onClick = onRefresh) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = palette.accent)
            }
        }

        Text(strings.obdDesc, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)

        when (obdState.status) {
            ObdConnectionStatus.CONNECTED -> {
                Surface(
                    color = StatusEcoGreen.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, StatusEcoGreen.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${strings.obdConnected}: ${obdState.deviceName}", color = StatusEcoGreen, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text(
                                text = "${strings.obdVoltageLabel}: ${obdState.auxVoltageV?.let { String.format(Locale.US, "%.1f V", it) } ?: "--"}",
                                fontFamily = MonoFontFamily,
                                color = palette.textPrimary,
                            )
                            Text(
                                text = "${strings.obdSpeedLabel}: ${obdState.speedKmh?.let { "$it km/h" } ?: "--"}",
                                fontFamily = MonoFontFamily,
                                color = palette.textPrimary,
                            )
                        }
                        if (obdState.lastRawResponse.isNotBlank()) {
                            Text(obdState.lastRawResponse, fontFamily = MonoFontFamily, fontSize = 10.sp, color = palette.textMuted)
                        }
                    }
                }
                OutlinedButton(
                    onClick = onDisconnect,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Text(strings.obdDisconnect, color = StatusDangerRed)
                }
            }
            ObdConnectionStatus.NO_PERMISSION -> {
                Text(strings.obdNeedPerm, color = StatusAmberWarn)
                Button(
                    onClick = onRequestPermission,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Text(strings.obdAllowBt, fontWeight = FontWeight.Bold)
                }
            }
            ObdConnectionStatus.BLUETOOTH_OFF -> {
                Text(strings.obdBtOff, color = StatusAmberWarn)
            }
            else -> {
                if (obdState.status == ObdConnectionStatus.CONNECTING) {
                    Text("${strings.obdConnecting} ${obdState.deviceName}", color = palette.accent)
                } else if (obdState.status == ObdConnectionStatus.ERROR && obdState.errorMessage.isNotBlank()) {
                    Text(obdState.errorMessage, color = StatusDangerRed, fontSize = 12.sp)
                }

                if (pairedDevices.isEmpty()) {
                    Text(strings.obdNoDevices, color = palette.textMuted, modifier = Modifier.padding(vertical = 8.dp))
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(pairedDevices, key = { it.address }) { dev ->
                            Surface(
                                color = palette.cardElevated,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onConnect(dev) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier.size(34.dp).clip(CircleShape).background(palette.accentSoft),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(Icons.Rounded.Bluetooth, null, tint = palette.accent, modifier = Modifier.size(18.dp))
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(dev.name, color = palette.textPrimary, fontWeight = FontWeight.Medium)
                                            Text(dev.address, fontFamily = MonoFontFamily, fontSize = 10.sp, color = palette.textMuted)
                                        }
                                    }
                                    Text(
                                        text = strings.obdConnect,
                                        fontSize = 12.sp,
                                        color = palette.accent,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

fun formatMinutesPretty(totalMinutes: Int, lang: AppLanguage): String {
    val h = totalMinutes / 60
    val m = totalMinutes % 60
    return if (lang == AppLanguage.TH) {
        when {
            h > 0 && m > 0 -> "${h}ชม. ${m}น."
            h > 0 -> "${h}ชม."
            else -> "${m} นาที"
        }
    } else {
        when {
            h > 0 && m > 0 -> "${h}h ${m}m"
            h > 0 -> "${h}h"
            else -> "${m}m"
        }
    }
}
