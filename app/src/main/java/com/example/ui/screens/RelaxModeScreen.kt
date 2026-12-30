package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EvStation
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.CockpitStrings
import com.example.data.LauncherPrefs
import com.example.ui.components.formatMinutesPretty
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusAmberWarn
import com.example.ui.theme.StatusDangerRed
import com.example.ui.theme.StatusEcoGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Calm AMOLED dark Relax & Charge Mode screen for waiting at an EV charger or resting inside the car.
 */
@Composable
fun RelaxModeScreen(
    nowMillis: Long,
    prefs: LauncherPrefs,
    strings: CockpitStrings,
    onChangeDimLevel: (Float) -> Unit,
    onOpenMusic: () -> Unit,
    onOpenChargers: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val locale = if (prefs.language == AppLanguage.TH) Locale.forLanguageTag("th-TH") else Locale.US
    val timeText = SimpleDateFormat(if (prefs.use24HourClock) "HH:mm" else "h:mm", locale).format(Date(nowMillis))
    val dateText = SimpleDateFormat(if (prefs.language == AppLanguage.TH) "EEEE d MMM yyyy" else "EEEE, d MMM yyyy", locale).format(Date(nowMillis))
    val batteryColor = when {
        prefs.carBatteryPercent <= 20 -> StatusDangerRed
        prefs.carBatteryPercent <= 35 -> StatusAmberWarn
        else -> StatusEcoGreen
    }
    val estMin = prefs.estimatedChargeMinutes

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF040507))
            .padding(horizontal = 24.dp, vertical = 20.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.NightlightRound, null, tint = Color(0xFF94A3B8), modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(strings.relaxModeTitle, fontFamily = MonoFontFamily, fontSize = 12.sp, color = Color(0xFF94A3B8))
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = timeText,
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 84.sp,
                    lineHeight = 84.sp,
                    color = Color(0xFFE2E8F0),
                )
                Spacer(Modifier.height(4.dp))
                Text(text = dateText, color = Color(0xFF64748B), style = MaterialTheme.typography.titleMedium)

                Spacer(Modifier.height(24.dp))

                Surface(
                    color = Color(0xFF0D1015),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.border(1.dp, Color(0xFF1F242D), RoundedCornerShape(20.dp)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Icon(Icons.Rounded.BatteryChargingFull, null, tint = batteryColor, modifier = Modifier.size(28.dp))
                        Column {
                            Text(
                                text = "${prefs.carBatteryPercent}%  ·  ~${prefs.estimatedRangeKm} km",
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = batteryColor,
                            )
                            if (estMin > 0) {
                                Text(
                                    text = "${strings.targetSocLabel} ${prefs.targetChargePercent}% · ~${formatMinutesPretty(estMin, prefs.language)}",
                                    fontFamily = MonoFontFamily,
                                    fontSize = 11.sp,
                                    color = Color(0xFF94A3B8),
                                )
                            }
                        }
                    }
                }
            }

            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // Dimness control
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(strings.relaxDimLabel, color = Color(0xFF94A3B8), fontSize = 12.sp)
                        Text("${(prefs.screenDimLevel * 100).toInt()}%", fontFamily = MonoFontFamily, color = Color(0xFFCBD5E1), fontSize = 12.sp)
                    }
                    Slider(
                        value = prefs.screenDimLevel,
                        onValueChange = onChangeDimLevel,
                        valueRange = 0.15f..1.0f,
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFFE2E8F0),
                            activeTrackColor = Color(0xFF94A3B8),
                            inactiveTrackColor = Color(0xFF1F242D),
                        ),
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onOpenMusic,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) {
                        Icon(Icons.Rounded.MusicNote, null, tint = Color(0xFFCBD5E1), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.openMusic, color = Color(0xFFCBD5E1))
                    }
                    OutlinedButton(
                        onClick = onOpenChargers,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) {
                        Icon(Icons.Rounded.EvStation, null, tint = StatusEcoGreen, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.findChargers, color = Color(0xFFCBD5E1), maxLines = 1)
                    }
                }

                Button(
                    onClick = onExit,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF222730), contentColor = Color(0xFFE2E8F0)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("exit_relax_mode_button"),
                ) {
                    Icon(Icons.Rounded.Close, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.relaxExitBtn, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
