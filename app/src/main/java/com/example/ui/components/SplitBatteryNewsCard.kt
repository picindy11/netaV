package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.CockpitStrings
import com.example.data.DriveEfficiencyMode
import com.example.data.LauncherPrefs
import com.example.data.NewsFeedState
import com.example.data.NewsItem
import com.example.data.ObdConnectionStatus
import com.example.data.ObdState
import com.example.data.WeatherState
import com.example.data.formatNewsRelativeTime
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.LocalCockpitPalette
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusAmberWarn
import com.example.ui.theme.StatusDangerRed
import com.example.ui.theme.StatusEcoGreen
import java.util.Locale
import kotlin.math.roundToInt

/**
 * 50/50 split card matching the user's sketch:
 * Left  = Compact EV Battery % & Range Calculator (Neta V II 36.1 kWh LFP)
 * Right = Live Today's News Feed (RSS headlines opening in browser)
 */
@Composable
fun SplitBatteryAndNewsCard(
    nowMillis: Long,
    prefs: LauncherPrefs,
    weatherState: WeatherState,
    obdState: ObdState,
    newsState: NewsFeedState,
    strings: CockpitStrings,
    onSetBatteryPct: (Int) -> Unit,
    onStepBattery: (Int) -> Unit,
    onSelectEfficiency: (DriveEfficiencyMode) -> Unit,
    onOpenChargeCalc: () -> Unit,
    onOpenObdSheet: () -> Unit,
    onRefreshNews: () -> Unit,
    onOpenNewsSheet: () -> Unit,
    onOpenNewsUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCockpitPalette.current
    val pct = prefs.carBatteryPercent
    val rangeKm = prefs.estimatedRangeKm
    val energyKwh = prefs.estimatedEnergyKwh
    val batteryColor = when {
        pct <= 20 -> StatusDangerRed
        pct <= 35 -> StatusAmberWarn
        else -> StatusEcoGreen
    }
    val shape = RoundedCornerShape(22.dp)

    val weatherHint = when (weatherState) {
        is WeatherState.Loaded -> when {
            weatherState.weatherCode in listOf(51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82, 95, 96, 99) ->
                if (prefs.language == AppLanguage.TH) "ฝนตก · ระยะลด ~5-8%" else "Rain · -5-8% range"
            weatherState.tempC >= 35 ->
                if (prefs.language == AppLanguage.TH) "ร้อนจัด · แอร์กินไฟเพิ่ม" else "Hot · extra AC draw"
            else -> null
        }
        else -> null
    }

    Surface(
        color = palette.glassCard,
        shape = shape,
        modifier = modifier
            .fillMaxWidth()
            .testTag("split_battery_news_card")
            .border(1.dp, if (pct <= 20) StatusDangerRed.copy(alpha = 0.7f) else palette.border, shape),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(216.dp),
        ) {
            // LEFT HALF: Compact EV Battery & Range Calculator
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("ev_battery_card")
                    .padding(horizontal = 7.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // Header: kWh + compact OBD2 & Charge Calc icon pills (zero clipping)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Rounded.BatteryChargingFull,
                            contentDescription = null,
                            tint = batteryColor,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = String.format(Locale.US, "%.1f kWh", energyKwh),
                            fontFamily = MonoFontFamily,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        val obdConnected = obdState.status == ObdConnectionStatus.CONNECTED
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .clip(RoundedCornerShape(7.dp))
                                .background(if (obdConnected) StatusEcoGreen.copy(alpha = 0.16f) else palette.cardElevated)
                                .border(0.7.dp, if (obdConnected) StatusEcoGreen else palette.border, RoundedCornerShape(7.dp))
                                .clickable(onClick = onOpenObdSheet)
                                .padding(horizontal = 5.dp, vertical = 4.dp)
                                .testTag("open_obd_pill"),
                        ) {
                            Icon(
                                imageVector = if (obdConnected) Icons.Rounded.BluetoothConnected else Icons.Rounded.Bluetooth,
                                contentDescription = strings.obdBtn,
                                tint = if (obdConnected) StatusEcoGreen else palette.textSecondary,
                                modifier = Modifier.size(12.dp),
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .clip(RoundedCornerShape(7.dp))
                                .background(palette.accentSoft)
                                .border(0.7.dp, palette.accent.copy(alpha = 0.5f), RoundedCornerShape(7.dp))
                                .clickable(onClick = onOpenChargeCalc)
                                .padding(horizontal = 5.dp, vertical = 4.dp)
                                .testTag("open_charge_calc_pill"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = strings.chargeCalcBtn,
                                tint = palette.accent,
                                modifier = Modifier.size(12.dp),
                            )
                        }
                    }
                }

                // Big SOC% & Estimated Range km
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "$pct",
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 30.sp,
                            lineHeight = 30.sp,
                            color = palette.textPrimary,
                        )
                        Text(
                            text = "%",
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = batteryColor,
                            modifier = Modifier.padding(start = 1.dp, bottom = 4.dp),
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = weatherHint ?: if (pct <= 20) strings.lowBatteryWarn else strings.rangeRemaining,
                            fontFamily = MonoFontFamily,
                            fontSize = 8.sp,
                            color = when {
                                pct <= 20 -> StatusDangerRed
                                weatherHint != null -> StatusAmberWarn
                                else -> palette.textMuted
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "~$rangeKm",
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp,
                                lineHeight = 22.sp,
                                color = batteryColor,
                            )
                            Text(
                                text = "km",
                                fontFamily = MonoFontFamily,
                                fontSize = 9.sp,
                                color = palette.textSecondary,
                                modifier = Modifier.padding(start = 2.dp, bottom = 2.dp),
                            )
                        }
                    }
                }

                // 10-cell segmented EV battery bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.5.dp),
                ) {
                    for (cell in 1..10) {
                        val filled = pct >= cell * 10 - 4
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(2.5.dp))
                                .background(if (filled) batteryColor else palette.border.copy(alpha = 0.45f)),
                        )
                    }
                }

                // Compact -5% / slider / +5%
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onStepBattery(-5) }
                            .testTag("battery_minus_button"),
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "-5%", tint = palette.textPrimary, modifier = Modifier.size(16.dp))
                    }
                    Slider(
                        value = pct.toFloat(),
                        onValueChange = { onSetBatteryPct(it.roundToInt()) },
                        valueRange = 1f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = palette.accent,
                            activeTrackColor = batteryColor,
                            inactiveTrackColor = palette.border,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("battery_soc_slider"),
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onStepBattery(5) }
                            .testTag("battery_plus_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "+5%", tint = palette.textPrimary, modifier = Modifier.size(16.dp))
                    }
                }

                // Compact 3-mode efficiency selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    DriveEfficiencyMode.entries.forEach { mode ->
                        val selected = prefs.driveEfficiencyMode == mode
                        val label = when {
                            prefs.language == AppLanguage.TH && mode == DriveEfficiencyMode.SPORT -> "ซิ่ง"
                            prefs.language == AppLanguage.TH -> mode.labelTh
                            else -> mode.labelEn
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (selected) palette.accentSoft else palette.cardElevated)
                                .border(1.dp, if (selected) palette.accent else palette.border, RoundedCornerShape(9.dp))
                                .clickable { onSelectEfficiency(mode) },
                        ) {
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) palette.accent else palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Vertical divider matching user's red line
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(palette.border.copy(alpha = 0.85f)),
            )

            // RIGHT HALF: Live Today's News Feed
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("live_news_card")
                    .padding(horizontal = 9.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // Header: News icon + Title + Refresh icon
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onOpenNewsSheet),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Newspaper,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = strings.newsCardTitle,
                            fontFamily = MonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(palette.cardElevated)
                            .border(0.7.dp, palette.border, RoundedCornerShape(7.dp))
                            .clickable(onClick = onRefreshNews)
                            .padding(horizontal = 5.dp, vertical = 4.dp)
                            .testTag("refresh_news_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = strings.newsRetry,
                            tint = palette.accent,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                }

                // Body: Loading / Error / 3 real headlines
                when (newsState) {
                    is NewsFeedState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(
                                    color = palette.accent,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = strings.newsLoading,
                                    fontSize = 9.5.sp,
                                    color = palette.textSecondary,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }

                    is NewsFeedState.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = newsState.message,
                                    fontSize = 9.5.sp,
                                    color = StatusAmberWarn,
                                    textAlign = TextAlign.Center,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                OutlinedButton(
                                    onClick = onRefreshNews,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.height(34.dp),
                                ) {
                                    Text(strings.newsRetry, fontSize = 10.sp, color = palette.accent)
                                }
                            }
                        }
                    }

                    is NewsFeedState.Loaded -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(vertical = 4.dp),
                            verticalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            newsState.items.take(3).forEachIndexed { idx, item ->
                                if (idx > 0) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(0.6.dp)
                                            .background(palette.border.copy(alpha = 0.65f)),
                                    )
                                }
                                CompactNewsRow(
                                    item = item,
                                    nowMillis = nowMillis,
                                    language = prefs.language,
                                    onClick = { onOpenNewsUrl(item.link) },
                                )
                            }
                        }
                    }
                }

                // Footer strip: source + "ดูทั้งหมด"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val srcLabel = (newsState as? NewsFeedState.Loaded)?.feedLabel ?: "RSS"
                    Text(
                        text = srcLabel,
                        fontFamily = MonoFontFamily,
                        fontSize = 8.5.sp,
                        color = palette.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(palette.accentSoft)
                            .border(0.7.dp, palette.accent.copy(alpha = 0.4f), RoundedCornerShape(7.dp))
                            .clickable(onClick = onOpenNewsSheet)
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                            .testTag("open_news_sheet_button"),
                    ) {
                        Text(
                            text = strings.newsSeeAll,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.accent,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactNewsRow(
    item: NewsItem,
    nowMillis: Long,
    language: AppLanguage,
    onClick: () -> Unit,
) {
    val palette = LocalCockpitPalette.current
    val ago = formatNewsRelativeTime(item.publishedAtMs, nowMillis, language)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 3.dp),
    ) {
        Text(
            text = item.title,
            fontSize = 10.5.sp,
            lineHeight = 13.sp,
            fontWeight = FontWeight.Medium,
            color = palette.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        val meta = listOfNotNull(item.source.takeIf { it.isNotBlank() }, ago.takeIf { it.isNotBlank() })
            .joinToString(" · ")
        if (meta.isNotBlank()) {
            Text(
                text = meta,
                fontFamily = MonoFontFamily,
                fontSize = 8.sp,
                color = palette.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Full scrollable sheet listing today's RSS headlines; tapping opens in car browser.
 */
@Composable
fun NewsReaderSheet(
    nowMillis: Long,
    language: AppLanguage,
    newsState: NewsFeedState,
    strings: CockpitStrings,
    onRefresh: () -> Unit,
    onOpenArticle: (String) -> Unit,
) {
    val palette = LocalCockpitPalette.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Newspaper, contentDescription = null, tint = palette.accent, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text(strings.newsSheetTitle, style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
            }
            IconButton(onClick = onRefresh) {
                Icon(Icons.Rounded.Refresh, contentDescription = strings.newsRetry, tint = palette.accent)
            }
        }

        Text(strings.newsTapHint, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)

        when (newsState) {
            is NewsFeedState.Loading -> {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = palette.accent)
                }
            }
            is NewsFeedState.Error -> {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(newsState.message, color = StatusAmberWarn, textAlign = TextAlign.Center)
                    OutlinedButton(onClick = onRefresh) { Text(strings.newsRetry) }
                }
            }
            is NewsFeedState.Loaded -> {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(newsState.items, key = { it.id }) { item ->
                        val ago = formatNewsRelativeTime(item.publishedAtMs, nowMillis, language)
                        Surface(
                            color = palette.cardElevated,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenArticle(item.link) },
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = palette.textPrimary,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    val meta = listOfNotNull(
                                        item.source.takeIf { it.isNotBlank() },
                                        ago.takeIf { it.isNotBlank() },
                                    ).joinToString(" · ")
                                    if (meta.isNotBlank()) {
                                        Text(
                                            text = meta,
                                            fontFamily = MonoFontFamily,
                                            fontSize = 10.sp,
                                            color = palette.textMuted,
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
