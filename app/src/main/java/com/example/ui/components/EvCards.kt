package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.EvStation
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GpsNotFixed
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.AppLanguage
import java.text.SimpleDateFormat
import java.util.Date
import com.example.data.ChargerFinderState
import com.example.data.ChargingStation
import com.example.data.CockpitStrings
import com.example.data.DriveEfficiencyMode
import com.example.data.FavoritePlace
import com.example.data.FavoritePlaceType
import com.example.data.GpsState
import com.example.data.LauncherPrefs
import com.example.data.ObdConnectionStatus
import com.example.data.ObdState
import com.example.data.TelemetryState
import com.example.data.WeatherState
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.LocalCockpitPalette
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusAmberWarn
import com.example.ui.theme.StatusDangerRed
import com.example.ui.theme.StatusEcoGreen
import java.util.Locale
import kotlin.math.PI
import kotlin.math.asinh
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.tan

@Composable
fun SplitCarMapCard(
    nowMillis: Long,
    prefs: LauncherPrefs,
    telemetry: TelemetryState,
    weatherState: WeatherState,
    strings: CockpitStrings,
    onRequestGps: () -> Unit,
    onRetryWeather: () -> Unit,
    onOpenHereWeGo: () -> Unit,
    onFindChargers: () -> Unit,
    onClickPlace: (FavoritePlace) -> Unit,
    onEditPlace: (FavoritePlace) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCockpitPalette.current
    val cardShape = RoundedCornerShape(22.dp)
    val context = LocalContext.current

    val locale = if (prefs.language == AppLanguage.TH) Locale.forLanguageTag("th-TH") else Locale.US
    val timePattern = if (prefs.use24HourClock) "HH:mm" else "h:mm"
    val datePattern = if (prefs.language == AppLanguage.TH) "EEE d MMM" else "EEE, d MMM"
    val now = Date(nowMillis)
    val timeText = SimpleDateFormat(timePattern, locale).format(now)
    val secText = SimpleDateFormat("ss", locale).format(now)
    val dateText = SimpleDateFormat(datePattern, locale).format(now)

    val carPreviewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_neta_user_car)
    } else null

    val infiniteTransition = rememberInfiniteTransition(label = "split_holo_stage")
    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(24000, easing = LinearEasing)),
        label = "split_ring_spin",
    )
    val glowBreath by infiniteTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Reverse),
        label = "split_glow_breath",
    )

    val darkMapFilter = remember(palette.isDark) {
        if (palette.isDark) {
            ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        -0.82f, 0f, 0f, 0f, 225f,
                        0f, -0.82f, 0f, 0f, 228f,
                        0f, 0f, -0.80f, 0f, 232f,
                        0f, 0f, 0f, 1f, 0f,
                    )
                )
            )
        } else null
    }

    val lat = telemetry.latitude
    val lon = telemetry.longitude
    val hasCoords = telemetry.gpsState == GpsState.ACTIVE && lat != null && lon != null

    Surface(
        color = palette.glassCard,
        shape = cardShape,
        modifier = modifier
            .fillMaxWidth()
            .testTag("split_car_map_card")
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        palette.accent.copy(alpha = 0.55f),
                        palette.border.copy(alpha = 0.65f),
                        palette.accentSecondary.copy(alpha = 0.45f),
                    )
                ),
                shape = cardShape,
            ),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 50/50 split hero area: Left = Clock + Weather + Neta V II Car, Right = Live Map
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(194.dp),
            ) {
                // LEFT HALF: Clock + Weather + Purple Neta V II cutout
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(
                            Brush.verticalGradient(
                                colors = if (palette.isDark) {
                                    listOf(
                                        Color(0xFF1A1D22).copy(alpha = 0.96f),
                                        Color(0xFF0E1014).copy(alpha = 0.98f),
                                    )
                                } else {
                                    listOf(Color.White.copy(alpha = 0.96f), Color(0xFFE7EFFA).copy(alpha = 0.96f))
                                }
                            )
                        )
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        // Top compact clock + date + weather chip
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.Start,
                        ) {
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = timeText,
                                        fontFamily = DisplayFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 26.sp,
                                        lineHeight = 26.sp,
                                        letterSpacing = (-1).sp,
                                        color = palette.textPrimary,
                                    )
                                    Spacer(Modifier.width(2.dp))
                                    Text(
                                        text = secText,
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = palette.accent,
                                        modifier = Modifier.padding(bottom = 3.dp),
                                    )
                                }
                                Text(
                                    text = dateText,
                                    fontFamily = MonoFontFamily,
                                    fontSize = 9.sp,
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(bottom = 3.dp),
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            WeatherChip(
                                weatherState = weatherState,
                                strings = strings,
                                onClick = {
                                    when (weatherState) {
                                        is WeatherState.WaitingForGps -> onRequestGps()
                                        else -> onRetryWeather()
                                    }
                                },
                            )
                        }

                        // Center: User's purple Neta V II cutout on subtle rotating halo
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(34.dp)
                                    .align(Alignment.BottomCenter),
                            ) {
                                val cx = size.width / 2f
                                val cy = size.height * 0.62f
                                val rx = size.width * 0.45f
                                val ry = size.height * 0.34f
                                drawOval(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            palette.accent.copy(alpha = 0.25f * glowBreath),
                                            Color.Transparent,
                                        ),
                                        center = Offset(cx, cy),
                                        radius = rx,
                                    ),
                                    topLeft = Offset(cx - rx, cy - ry * 1.3f),
                                    size = Size(rx * 2f, ry * 2.6f),
                                )
                                withTransform({
                                    scale(scaleX = 1f, scaleY = 0.34f, pivot = Offset(cx, cy))
                                    rotate(degrees = ringRotation, pivot = Offset(cx, cy))
                                }) {
                                    drawCircle(
                                        color = palette.accent.copy(alpha = 0.45f),
                                        radius = rx * 0.85f,
                                        center = Offset(cx, cy),
                                        style = Stroke(
                                            width = 1.8.dp.toPx(),
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f)),
                                        ),
                                    )
                                }
                            }
                            AsyncImage(
                                model = R.drawable.img_neta_user_car,
                                contentDescription = prefs.vehicleName,
                                placeholder = carPreviewPainter,
                                error = carPreviewPainter,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 2.dp)
                                    .aspectRatio(850f / 497f),
                            )
                        }

                        // Bottom plate/label centered cleanly without clipping
                        if (prefs.plateOrSublabel.isNotBlank() || prefs.vehicleName.isNotBlank()) {
                            Text(
                                text = listOf(prefs.vehicleName, prefs.plateOrSublabel)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" · "),
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }

                // Crisp vertical center divider matching user's red line
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(palette.border.copy(alpha = 0.85f)),
                )

                // RIGHT HALF: Full-height Live Map Viewport (HERE WeGo preview / GPS radar)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(if (palette.isDark) Color(0xFF12151A) else Color(0xFFDCE2E8))
                        .testTag("live_map_card")
                        .clickable {
                            if (hasCoords) onOpenHereWeGo() else onRequestGps()
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    if (hasCoords) {
                        val zoom = 15
                        val tileX = lonToTileX(lon!!, zoom)
                        val tileY = latToTileY(lat!!, zoom)
                        val centerRequest = ImageRequest.Builder(context)
                            .data("https://tile.openstreetmap.org/$zoom/$tileX/$tileY.png")
                            .addHeader("User-Agent", "NetaLauncher/1.0 (Android EV Head Unit)")
                            .crossfade(true)
                            .build()

                        AsyncImage(
                            model = centerRequest,
                            contentDescription = "Live Map",
                            contentScale = ContentScale.Crop,
                            colorFilter = darkMapFilter,
                            modifier = Modifier.fillMaxSize(),
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            Color.Transparent,
                                            palette.bg.copy(alpha = if (palette.isDark) 0.42f else 0.12f),
                                        )
                                    )
                                )
                        )

                        // Center vehicle reticle
                        Box(contentAlignment = Alignment.Center) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(palette.accent.copy(alpha = 0.22f))
                                    .border(1.2.dp, palette.accent.copy(alpha = 0.75f), CircleShape),
                            )
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(palette.accent)
                                    .border(2.dp, palette.bg, CircleShape),
                            )
                        }

                        // Bottom address / coords overlay
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .background(palette.bg.copy(alpha = 0.82f))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = telemetry.addressText.ifBlank { strings.addressUnknown },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = String.format(Locale.US, "%.4f, %.4f", lat, lon),
                                fontFamily = MonoFontFamily,
                                fontSize = 9.sp,
                                color = palette.textSecondary,
                                maxLines = 1,
                            )
                        }
                    } else {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val step = 24.dp.toPx()
                            val gridColor = palette.border.copy(alpha = 0.42f)
                            var x = 0f
                            while (x <= size.width) {
                                drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                                x += step
                            }
                            var y = 0f
                            while (y <= size.height) {
                                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                                y += step
                            }
                            val c = Offset(size.width / 2f, size.height / 2f)
                            drawCircle(palette.accent.copy(alpha = 0.14f), 46.dp.toPx(), c)
                            drawCircle(
                                palette.accent.copy(alpha = 0.34f),
                                24.dp.toPx(),
                                c,
                                style = Stroke(1.2.dp.toPx()),
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(12.dp),
                        ) {
                            Icon(
                                imageVector = if (telemetry.gpsState == GpsState.SEARCHING) Icons.Rounded.GpsNotFixed else Icons.Rounded.GpsFixed,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(26.dp),
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (telemetry.gpsState == GpsState.SEARCHING) strings.mapSearchingGps else strings.mapWaitingGps,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary,
                                textAlign = TextAlign.Center,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    // Top floating map header pill + accuracy / over-speed badge
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .fillMaxWidth()
                            .padding(horizontal = 7.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(palette.bg.copy(alpha = 0.78f))
                                .border(0.7.dp, palette.border, RoundedCornerShape(8.dp))
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = palette.accent, modifier = Modifier.size(11.dp))
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = "HERE WeGo",
                                    fontFamily = MonoFontFamily,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                )
                            }
                        }

                        if (telemetry.gpsState == GpsState.ACTIVE) {
                            val overSpeed = telemetry.speedKmh >= prefs.speedWarningKmh
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (overSpeed) StatusDangerRed.copy(alpha = 0.25f) else palette.bg.copy(alpha = 0.78f))
                                    .border(0.7.dp, if (overSpeed) StatusDangerRed else StatusEcoGreen.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 5.dp, vertical = 3.dp),
                            ) {
                                Text(
                                    text = if (overSpeed) "${telemetry.speedKmh.roundToInt()} km/h" else "±${telemetry.accuracyMeters?.roundToInt() ?: 0}m",
                                    fontFamily = MonoFontFamily,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (overSpeed) StatusDangerRed else StatusEcoGreen,
                                )
                            }
                        }
                    }
                }
            }

            // Hairline divider separating split stage from action controls
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(palette.border.copy(alpha = 0.85f)),
            )

            // Action buttons row: Launch HERE WeGo + Find EV Chargers
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onOpenHereWeGo,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = palette.onAccent,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.25f)
                        .height(48.dp)
                        .testTag("open_here_wego_button"),
                ) {
                    Icon(Icons.Rounded.Navigation, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.openHereWeGo, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onFindChargers,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("map_find_chargers_button"),
                ) {
                    Icon(Icons.Rounded.EvStation, contentDescription = null, tint = StatusEcoGreen, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(strings.findChargers, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            // Compact 1-Tap Favorite Places row (Home / Work / Favorite Charger -> HERE WeGo)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 10.dp, bottom = 9.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                prefs.favoritePlaces.take(3).forEach { place ->
                    val icon = when (place.type) {
                        FavoritePlaceType.HOME -> Icons.Rounded.Home
                        FavoritePlaceType.WORK -> Icons.Rounded.Work
                        FavoritePlaceType.CHARGER -> Icons.Rounded.EvStation
                    }
                    Surface(
                        color = if (place.hasCoords) palette.cardElevated else palette.surface.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                0.8.dp,
                                if (place.hasCoords) palette.accent.copy(alpha = 0.45f) else palette.border.copy(alpha = 0.6f),
                                RoundedCornerShape(10.dp),
                            )
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                if (place.hasCoords) onClickPlace(place) else onEditPlace(place)
                            }
                            .testTag("fav_place_${place.type.key}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = place.label,
                                tint = if (place.hasCoords) palette.accent else palette.textMuted,
                                modifier = Modifier.size(13.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = place.label,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (place.hasCoords) palette.textPrimary else palette.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LiveMapLocationCard(
    telemetry: TelemetryState,
    speedWarningKmh: Int,
    favoritePlaces: List<FavoritePlace>,
    strings: CockpitStrings,
    onRequestGps: () -> Unit,
    onOpenHereWeGo: () -> Unit,
    onFindChargers: () -> Unit,
    onClickPlace: (FavoritePlace) -> Unit,
    onEditPlace: (FavoritePlace) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCockpitPalette.current
    val cardShape = RoundedCornerShape(22.dp)
    val context = LocalContext.current

    // Dark matte graphite invert filter so OpenStreetMap tiles blend seamlessly with grey-black UI!
    val darkMapFilter = remember(palette.isDark) {
        if (palette.isDark) {
            ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        -0.82f, 0f, 0f, 0f, 225f,
                        0f, -0.82f, 0f, 0f, 228f,
                        0f, 0f, -0.80f, 0f, 232f,
                        0f, 0f, 0f, 1f, 0f,
                    )
                )
            )
        } else null
    }

    Surface(
        color = palette.glassCard,
        shape = cardShape,
        modifier = modifier
            .fillMaxWidth()
            .testTag("live_map_card")
            .border(1.dp, palette.border, cardShape),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = strings.mapCardTitle,
                        fontFamily = MonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (telemetry.gpsState == GpsState.ACTIVE) {
                    val overSpeed = telemetry.speedKmh >= speedWarningKmh
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (overSpeed) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(StatusDangerRed.copy(alpha = 0.22f))
                                    .border(0.8.dp, StatusDangerRed, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Speed, null, tint = StatusDangerRed, modifier = Modifier.size(11.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text("${telemetry.speedKmh.roundToInt()} km/h", fontFamily = MonoFontFamily, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = StatusDangerRed)
                                }
                            }
                        }
                        Text(
                            text = "±${telemetry.accuracyMeters?.roundToInt() ?: 0}m",
                            fontFamily = MonoFontFamily,
                            fontSize = 10.sp,
                            color = StatusEcoGreen,
                        )
                    }
                }
            }

            // Map Viewport (real OSM tile centered on GPS, or clean graphite radar fallback)
            val lat = telemetry.latitude
            val lon = telemetry.longitude
            val hasCoords = telemetry.gpsState == GpsState.ACTIVE && lat != null && lon != null

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
                    .padding(horizontal = 10.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (palette.isDark) Color(0xFF14171C) else Color(0xFFDCE2E8))
                    .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                    .clickable {
                        if (hasCoords) onOpenHereWeGo() else onRequestGps()
                    },
                contentAlignment = Alignment.Center,
            ) {
                if (hasCoords) {
                    val zoom = 15
                    val tileX = lonToTileX(lon!!, zoom)
                    val tileY = latToTileY(lat!!, zoom)
                    val centerRequest = ImageRequest.Builder(context)
                        .data("https://tile.openstreetmap.org/$zoom/$tileX/$tileY.png")
                        .addHeader("User-Agent", "NetaLauncher/1.0 (Android EV Head Unit)")
                        .crossfade(true)
                        .build()

                    AsyncImage(
                        model = centerRequest,
                        contentDescription = "Live Map",
                        contentScale = ContentScale.Crop,
                        colorFilter = darkMapFilter,
                        modifier = Modifier.fillMaxSize(),
                    )

                    // Subtle vignette overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        Color.Transparent,
                                        palette.bg.copy(alpha = if (palette.isDark) 0.45f else 0.12f),
                                    )
                                )
                            )
                    )

                    // Center vehicle marker reticle
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(palette.accent.copy(alpha = 0.22f))
                                .border(1.2.dp, palette.accent.copy(alpha = 0.7f), CircleShape),
                        )
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(palette.accent)
                                .border(2.dp, palette.bg, CircleShape),
                        )
                    }

                    // Bottom coordinate/address glass strip over map
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .background(palette.bg.copy(alpha = 0.80f))
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                    ) {
                        Text(
                            text = telemetry.addressText.ifBlank { strings.addressUnknown },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = String.format(Locale.US, "%.5f, %.5f", lat, lon),
                            fontFamily = MonoFontFamily,
                            fontSize = 10.sp,
                            color = palette.textSecondary,
                        )
                    }
                } else {
                    // Clean stealth graphite tactical radar grid when GPS not yet active
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val step = 28.dp.toPx()
                        val gridColor = palette.border.copy(alpha = 0.45f)
                        var x = 0f
                        while (x <= size.width) {
                            drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                            x += step
                        }
                        var y = 0f
                        while (y <= size.height) {
                            drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                            y += step
                        }
                        val c = Offset(size.width / 2f, size.height / 2f)
                        drawCircle(palette.accent.copy(alpha = 0.16f), 54.dp.toPx(), c)
                        drawCircle(palette.accent.copy(alpha = 0.35f), 28.dp.toPx(), c, style = androidx.compose.ui.graphics.drawscope.Stroke(1.2.dp.toPx()))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                        Icon(
                            imageVector = if (telemetry.gpsState == GpsState.SEARCHING) Icons.Rounded.GpsNotFixed else Icons.Rounded.GpsFixed,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(28.dp),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (telemetry.gpsState == GpsState.SEARCHING) strings.mapSearchingGps else strings.mapWaitingGps,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary,
                        )
                    }
                }
            }

            // Action buttons row: Launch HERE WeGo + Find EV Chargers
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onOpenHereWeGo,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = palette.onAccent,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.25f)
                        .height(48.dp)
                        .testTag("open_here_wego_button"),
                ) {
                    Icon(Icons.Rounded.Navigation, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.openHereWeGo, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onFindChargers,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("map_find_chargers_button"),
                ) {
                    Icon(Icons.Rounded.EvStation, contentDescription = null, tint = StatusEcoGreen, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(strings.findChargers, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            // Compact 1-Tap Favorite Places row (Home / Work / Favorite Charger -> HERE WeGo)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 10.dp, bottom = 9.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                favoritePlaces.take(3).forEach { place ->
                    val icon = when (place.type) {
                        FavoritePlaceType.HOME -> Icons.Rounded.Home
                        FavoritePlaceType.WORK -> Icons.Rounded.Work
                        FavoritePlaceType.CHARGER -> Icons.Rounded.EvStation
                    }
                    Surface(
                        color = if (place.hasCoords) palette.cardElevated else palette.surface.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                0.8.dp,
                                if (place.hasCoords) palette.accent.copy(alpha = 0.45f) else palette.border.copy(alpha = 0.6f),
                                RoundedCornerShape(10.dp),
                            )
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                if (place.hasCoords) onClickPlace(place) else onEditPlace(place)
                            }
                            .testTag("fav_place_${place.type.key}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = place.label,
                                tint = if (place.hasCoords) palette.accent else palette.textMuted,
                                modifier = Modifier.size(13.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = place.label,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (place.hasCoords) palette.textPrimary else palette.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EvBatteryRangeCard(
    prefs: LauncherPrefs,
    weatherState: WeatherState,
    obdState: ObdState,
    strings: CockpitStrings,
    onSetBatteryPct: (Int) -> Unit,
    onStepBattery: (Int) -> Unit,
    onSelectEfficiency: (DriveEfficiencyMode) -> Unit,
    onOpenChargeCalc: () -> Unit,
    onOpenObdSheet: () -> Unit,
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
                strings.weatherRainHint
            weatherState.tempC >= 35 -> strings.weatherHotHint
            else -> null
        }
        else -> null
    }

    Surface(
        color = palette.glassCard,
        shape = shape,
        modifier = modifier
            .fillMaxWidth()
            .testTag("ev_battery_card")
            .border(1.dp, if (pct <= 20) StatusDangerRed.copy(alpha = 0.7f) else palette.border, shape),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, tint = batteryColor, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = String.format(Locale.US, "%.1f/36.1 kWh", energyKwh),
                        fontFamily = MonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    val obdConnected = obdState.status == ObdConnectionStatus.CONNECTED
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (obdConnected) StatusEcoGreen.copy(alpha = 0.16f) else palette.cardElevated)
                            .border(0.8.dp, if (obdConnected) StatusEcoGreen else palette.border, RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenObdSheet)
                            .padding(horizontal = 7.dp, vertical = 4.dp)
                            .testTag("open_obd_pill"),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (obdConnected) Icons.Rounded.BluetoothConnected else Icons.Rounded.Bluetooth,
                                contentDescription = strings.obdBtn,
                                tint = if (obdConnected) StatusEcoGreen else palette.textSecondary,
                                modifier = Modifier.size(12.dp),
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = if (obdConnected && obdState.auxVoltageV != null) String.format(Locale.US, "%.1fV", obdState.auxVoltageV) else strings.obdBtn,
                                fontFamily = MonoFontFamily,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (obdConnected) StatusEcoGreen else palette.textSecondary,
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(palette.accentSoft)
                            .border(0.8.dp, palette.accent.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenChargeCalc)
                            .padding(horizontal = 7.dp, vertical = 4.dp)
                            .testTag("open_charge_calc_pill"),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Schedule, null, tint = palette.accent, modifier = Modifier.size(12.dp))
                            Spacer(Modifier.width(3.dp))
                            Text(strings.chargeCalcBtn, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                        }
                    }
                }
            }

            if (weatherHint != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = weatherHint,
                    fontSize = 10.sp,
                    color = StatusAmberWarn,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.height(4.dp))

            // Compact SOC% + Estimated Range km
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$pct",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        lineHeight = 36.sp,
                        color = palette.textPrimary,
                    )
                    Text(
                        text = "%",
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = batteryColor,
                        modifier = Modifier.padding(start = 2.dp, bottom = 5.dp),
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (pct <= 20) strings.lowBatteryWarn else strings.rangeRemaining,
                        fontFamily = MonoFontFamily,
                        fontSize = 9.sp,
                        color = if (pct <= 20) StatusDangerRed else palette.textMuted,
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "~$rangeKm",
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            lineHeight = 28.sp,
                            color = batteryColor,
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "km",
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            color = palette.textSecondary,
                            modifier = Modifier.padding(bottom = 3.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // Segmented digital EV battery bar (10 cells)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                for (cell in 1..10) {
                    val threshold = cell * 10
                    val filled = pct >= threshold - 4
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (filled) batteryColor else palette.border.copy(alpha = 0.45f)),
                    )
                }
            }

            // Quick -5% / slider / +5% controls
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                IconButton(
                    onClick = { onStepBattery(-5) },
                    modifier = Modifier.testTag("battery_minus_button"),
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = "-5%", tint = palette.textPrimary)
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
                    modifier = Modifier.weight(1f).testTag("battery_soc_slider"),
                )
                IconButton(
                    onClick = { onStepBattery(5) },
                    modifier = Modifier.testTag("battery_plus_button"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "+5%", tint = palette.textPrimary)
                }
            }

            // Efficiency Mode Selector + compact Charger button on one crisp row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DriveEfficiencyMode.entries.forEach { mode ->
                    val selected = prefs.driveEfficiencyMode == mode
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) palette.accentSoft else palette.cardElevated)
                            .border(1.dp, if (selected) palette.accent else palette.border, RoundedCornerShape(10.dp))
                            .clickable { onSelectEfficiency(mode) },
                    ) {
                        Text(
                            text = if (prefs.language == AppLanguage.TH) mode.labelTh else mode.labelEn,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) palette.accent else palette.textSecondary,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NearbyChargersSheet(
    telemetry: TelemetryState,
    estimatedRangeKm: Int,
    chargerState: ChargerFinderState,
    strings: CockpitStrings,
    onRefresh: () -> Unit,
    onRequestGps: () -> Unit,
    onNavigateStation: (ChargingStation) -> Unit,
    onSearchInHereWeGo: () -> Unit,
) {
    val palette = LocalCockpitPalette.current
    var filterReachableOnly by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.EvStation, contentDescription = null, tint = StatusEcoGreen, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(8.dp))
                Text(strings.chargersSheetTitle, style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
            }
            if (telemetry.gpsState == GpsState.ACTIVE) {
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = palette.accent)
                }
            }
        }

        // Reliable one-tap fallback/direct launch in HERE WeGo
        Button(
            onClick = onSearchInHereWeGo,
            colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("sheet_search_chargers_here_button"),
        ) {
            Icon(Icons.Rounded.Navigation, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(strings.searchInHereWeGo)
        }

        // Reachable range filter pills
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            listOf(false to strings.filterAll, true to "${strings.filterReachable} (≤ $estimatedRangeKm km)").forEach { (onlyReachable, label) ->
                val selected = filterReachableOnly == onlyReachable
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) StatusEcoGreen.copy(alpha = 0.2f) else palette.cardElevated)
                        .border(1.dp, if (selected) StatusEcoGreen else palette.border, RoundedCornerShape(10.dp))
                        .clickable { filterReachableOnly = onlyReachable },
                ) {
                    Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (selected) StatusEcoGreen else palette.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        when {
            telemetry.gpsState != GpsState.ACTIVE -> {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(Icons.Rounded.GpsFixed, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(36.dp))
                    Spacer(Modifier.height(8.dp))
                    Text(strings.chargersNeedGps, color = palette.textSecondary)
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(onClick = onRequestGps) { Text(strings.gpsNoPerm) }
                }
            }
            chargerState is ChargerFinderState.Loading -> {
                Box(modifier = Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = palette.accent)
                        Spacer(Modifier.height(10.dp))
                        Text(strings.chargersLoading, color = palette.textSecondary, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            chargerState is ChargerFinderState.Error -> {
                Text(
                    text = chargerState.message,
                    color = StatusAmberWarn,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
            }
            chargerState is ChargerFinderState.Loaded -> {
                val filtered = if (filterReachableOnly) {
                    chargerState.stations.filter { it.distanceKm <= estimatedRangeKm }
                } else chargerState.stations

                if (filtered.isEmpty()) {
                    Text(
                        text = strings.chargersEmpty,
                        color = palette.textSecondary,
                        modifier = Modifier.padding(vertical = 16.dp),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().height(260.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(filtered, key = { it.id }) { st ->
                            val reachColor = when {
                                st.distanceKm <= estimatedRangeKm * 0.85 -> StatusEcoGreen
                                st.distanceKm <= estimatedRangeKm -> StatusAmberWarn
                                else -> StatusDangerRed
                            }
                            val reachText = when {
                                st.distanceKm <= estimatedRangeKm * 0.85 -> strings.reachableOk
                                st.distanceKm <= estimatedRangeKm -> strings.reachableTight
                                else -> strings.reachableFar
                            }
                            Surface(
                                color = palette.cardElevated,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onNavigateStation(st) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                        Text(st.name, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        val meta = listOfNotNull(
                                            st.operator.takeIf { it.isNotBlank() },
                                            st.socketInfo.takeIf { it.isNotBlank() },
                                        ).joinToString(" · ")
                                        if (meta.isNotBlank()) {
                                            Text(meta, style = MaterialTheme.typography.labelSmall, color = palette.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = String.format(Locale.US, "%.1f km", st.distanceKm),
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = reachColor,
                                            fontSize = 12.sp,
                                        )
                                        Text(
                                            text = "$reachText · ${strings.navigateHere}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = reachColor,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            else -> Unit
        }
    }
}

private fun lonToTileX(lon: Double, zoom: Int): Int {
    val n = 2.0.pow(zoom)
    return floor((lon + 180.0) / 360.0 * n).toInt().coerceIn(0, n.toInt() - 1)
}

private fun latToTileY(lat: Double, zoom: Int): Int {
    val clamped = lat.coerceIn(-85.0511, 85.0511)
    val rad = clamped * PI / 180.0
    val n = 2.0.pow(zoom)
    return floor((1.0 - asinh(tan(rad)) / PI) / 2.0 * n).toInt().coerceIn(0, n.toInt() - 1)
}
