package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GpsNotFixed
import androidx.compose.material.icons.rounded.GpsOff
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppLanguage
import com.example.data.BackdropStyle
import com.example.data.CockpitStrings
import com.example.data.GpsState
import com.example.data.LauncherPrefs
import com.example.data.TelemetryState
import com.example.data.WeatherState
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.LocalCockpitPalette
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusAmberWarn
import com.example.ui.theme.StatusEcoGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun CockpitBackdrop(
    backdropStyle: BackdropStyle,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCockpitPalette.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_cockpit_backdrop)
    } else null

    val infiniteTransition = rememberInfiniteTransition(label = "bg_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Reverse),
        label = "ambient_pulse",
    )

    Box(modifier = modifier.fillMaxSize().background(palette.bg)) {
        if (backdropStyle != BackdropStyle.MINIMAL_GRID && palette.isDark) {
            AsyncImage(
                model = R.drawable.img_cockpit_backdrop,
                contentDescription = null,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                alpha = if (backdropStyle == BackdropStyle.AMBIENT_HORIZON) 0.56f else 0.28f,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Dual-tone Cyber Glow + Subtle Perspective Floor Grid
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Top-left primary violet/cyan glow
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.accent.copy(alpha = (if (palette.isDark) 0.22f else 0.10f) * pulse),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.28f, size.height * 0.18f),
                    radius = size.maxDimension * 0.56f,
                ),
            )
            // Mid-right secondary crimson/blue glow
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.accentSecondary.copy(alpha = (if (palette.isDark) 0.14f else 0.06f) * pulse),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.34f),
                    radius = size.maxDimension * 0.44f,
                ),
            )

            // Crisp micro-cyber grid
            val step = 38.dp.toPx()
            val gridAlpha = if (backdropStyle == BackdropStyle.MINIMAL_GRID) 0.24f else 0.07f
            val lineColor = palette.accent.copy(alpha = gridAlpha)
            var x = 0f
            while (x <= size.width) {
                drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 0.8f)
                x += step
            }
            var y = 0f
            while (y <= size.height) {
                drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 0.8f)
                y += step
            }

            // Soft vignette darkening on bottom
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Transparent,
                        palette.bg.copy(alpha = 0.72f),
                    ),
                ),
            )
        }
    }
}

@Composable
fun EvHeroStageCard(
    nowMillis: Long,
    prefs: LauncherPrefs,
    weatherState: WeatherState,
    strings: CockpitStrings,
    onRequestGps: () -> Unit,
    onRetryWeather: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCockpitPalette.current
    val locale = if (prefs.language == AppLanguage.TH) Locale.forLanguageTag("th-TH") else Locale.US
    val timePattern = if (prefs.use24HourClock) "HH:mm" else "h:mm"
    val amPmPattern = if (prefs.use24HourClock) "" else "a"
    val datePattern = if (prefs.language == AppLanguage.TH) "EEEE d MMM yyyy" else "EEEE, d MMM yyyy"

    val now = Date(nowMillis)
    val timeText = SimpleDateFormat(timePattern, locale).format(now)
    val secText = SimpleDateFormat("ss", locale).format(now)
    val amPmText = if (amPmPattern.isNotEmpty()) SimpleDateFormat(amPmPattern, Locale.US).format(now) else ""
    val dateText = SimpleDateFormat(datePattern, locale).format(now)

    val carPreviewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_neta_user_car)
    } else null

    // Holographic rotating turntable animation
    val infiniteTransition = rememberInfiniteTransition(label = "holo_stage")
    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(24000, easing = LinearEasing)),
        label = "ring_spin",
    )
    val glowBreath by infiniteTransition.animateFloat(
        initialValue = 0.75f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Reverse),
        label = "glow_breath",
    )

    val cardShape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(
                Brush.horizontalGradient(
                    colors = if (palette.isDark) {
                        listOf(
                            Color(0xFF1A1D22).copy(alpha = 0.96f),
                            Color(0xFF101216).copy(alpha = 0.98f),
                            Color(0xFF16191E).copy(alpha = 0.96f),
                        )
                    } else {
                        listOf(
                            Color.White.copy(alpha = 0.96f),
                            Color(0xFFE7EFFA).copy(alpha = 0.96f),
                        )
                    }
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        palette.accent.copy(alpha = 0.65f),
                        palette.border.copy(alpha = 0.55f),
                        palette.accentSecondary.copy(alpha = 0.50f),
                    )
                ),
                shape = cardShape,
            ),
    ) {
        // Subtle HUD corner reticle brackets
        Canvas(modifier = Modifier.matchParentSize()) {
            val bracketLen = 12.dp.toPx()
            val inset = 8.dp.toPx()
            val bStroke = 1.6.dp.toPx()
            val c1 = palette.accent.copy(alpha = 0.75f)
            val c2 = palette.accentSecondary.copy(alpha = 0.65f)

            drawLine(c1, Offset(inset, inset), Offset(inset + bracketLen, inset), bStroke, StrokeCap.Round)
            drawLine(c1, Offset(inset, inset), Offset(inset, inset + bracketLen), bStroke, StrokeCap.Round)
            drawLine(c2, Offset(size.width - inset, inset), Offset(size.width - inset - bracketLen, inset), bStroke, StrokeCap.Round)
            drawLine(c2, Offset(size.width - inset, inset), Offset(size.width - inset, inset + bracketLen), bStroke, StrokeCap.Round)
            drawLine(c2, Offset(inset, size.height - inset), Offset(inset + bracketLen, size.height - inset), bStroke, StrokeCap.Round)
            drawLine(c2, Offset(inset, size.height - inset), Offset(inset, size.height - inset - bracketLen), bStroke, StrokeCap.Round)
            drawLine(c1, Offset(size.width - inset, size.height - inset), Offset(size.width - inset - bracketLen, size.height - inset), bStroke, StrokeCap.Round)
            drawLine(c1, Offset(size.width - inset, size.height - inset), Offset(size.width - inset, size.height - inset - bracketLen), bStroke, StrokeCap.Round)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Left: Compact digital clock + date + weather chip
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = timeText,
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        lineHeight = 36.sp,
                        letterSpacing = (-1.2).sp,
                        color = palette.textPrimary,
                    )
                    Spacer(Modifier.width(4.dp))
                    Column(modifier = Modifier.padding(bottom = 4.dp)) {
                        if (amPmText.isNotEmpty()) {
                            Text(
                                text = amPmText,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                color = palette.accentSecondary,
                            )
                        }
                        Text(
                            text = secText,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = palette.accent,
                        )
                    }
                }
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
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

            Spacer(Modifier.width(8.dp))

            // Right: Right-sized user purple Neta V II cutout on subtle rotating halo
            Column(horizontalAlignment = Alignment.End) {
                Box(
                    modifier = Modifier
                        .width(136.dp)
                        .height(80.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp)
                            .align(Alignment.BottomCenter),
                    ) {
                        val cx = size.width / 2f
                        val cy = size.height * 0.65f
                        val rx = size.width * 0.46f
                        val ry = size.height * 0.34f

                        drawOval(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    palette.accent.copy(alpha = 0.28f * glowBreath),
                                    Color.Transparent,
                                ),
                                center = Offset(cx, cy),
                                radius = rx,
                            ),
                            topLeft = Offset(cx - rx, cy - ry * 1.4f),
                            size = Size(rx * 2f, ry * 2.8f),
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
                                    width = 2.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f)),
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
                            .aspectRatio(850f / 497f),
                    )
                }

                if (prefs.plateOrSublabel.isNotBlank()) {
                    Text(
                        text = "${prefs.vehicleName} · ${prefs.plateOrSublabel}",
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun WeatherChip(
    weatherState: WeatherState,
    strings: CockpitStrings,
    onClick: () -> Unit,
) {
    val palette = LocalCockpitPalette.current
    Surface(
        color = palette.cardElevated.copy(alpha = 0.82f),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .testTag("weather_chip")
            .border(1.dp, palette.accent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
    ) {
        when (weatherState) {
            is WeatherState.Loaded -> {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = weatherIconForCode(weatherState.weatherCode, weatherState.isDay),
                        contentDescription = strings.weatherLabel(weatherState.weatherCode),
                        tint = palette.accent,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "${weatherState.tempC}°C",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = palette.textPrimary,
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Rounded.WaterDrop, null, tint = palette.textMuted, modifier = Modifier.size(10.dp))
                    Text("${weatherState.humidity}%", fontFamily = MonoFontFamily, fontSize = 10.sp, color = palette.textSecondary)
                }
            }
            is WeatherState.Loading -> {
                Row(Modifier.padding(horizontal = 9.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Cloud, null, tint = palette.accent, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(strings.weatherLoading, fontFamily = MonoFontFamily, fontSize = 10.sp, color = palette.textSecondary)
                }
            }
            is WeatherState.WaitingForGps -> {
                Row(Modifier.padding(horizontal = 9.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.GpsNotFixed, null, tint = palette.accent, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(strings.weatherWaitGps, fontFamily = MonoFontFamily, fontSize = 10.sp, color = palette.textSecondary)
                }
            }
            is WeatherState.Error -> {
                Row(Modifier.padding(horizontal = 9.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Cloud, null, tint = StatusAmberWarn, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(strings.weatherRetry, fontFamily = MonoFontFamily, fontSize = 10.sp, color = StatusAmberWarn)
                }
            }
        }
    }
}

private fun weatherIconForCode(code: Int, isDay: Boolean): ImageVector = when (code) {
    0 -> if (isDay) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay
    1, 2, 3, 45, 48 -> Icons.Rounded.Cloud
    51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> Icons.Rounded.Grain
    95, 96, 99 -> Icons.Rounded.Thunderstorm
    else -> Icons.Rounded.Cloud
}

@Composable
fun SpeedometerGaugeCard(
    telemetry: TelemetryState,
    speedWarningKmh: Int,
    strings: CockpitStrings,
    onTapGpsAction: () -> Unit,
    onOpenHud: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCockpitPalette.current
    val overLimit = telemetry.speedKmh >= speedWarningKmh && telemetry.gpsState == GpsState.ACTIVE
    val targetFraction = (telemetry.speedKmh / 160f).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = 0.8f),
        label = "speed_arc",
    )

    val arcBrush = if (overLimit) {
        Brush.sweepGradient(listOf(StatusAmberWarn, palette.accentSecondary))
    } else {
        Brush.linearGradient(listOf(palette.accent, palette.accentSecondary))
    }
    val cardShape = RoundedCornerShape(24.dp)

    Surface(
        color = palette.glassCard,
        shape = cardShape,
        modifier = modifier
            .testTag("speedometer_card")
            .border(
                width = if (overLimit) 1.6.dp else 1.dp,
                brush = if (overLimit) Brush.linearGradient(listOf(StatusAmberWarn, palette.accentSecondary))
                else Brush.linearGradient(listOf(palette.accent.copy(alpha = 0.55f), palette.border)),
                shape = cardShape,
            )
            .clip(cardShape)
            .clickable {
                if (telemetry.gpsState == GpsState.NO_PERMISSION || telemetry.gpsState == GpsState.PROVIDER_DISABLED) {
                    onTapGpsAction()
                } else {
                    onOpenHud()
                }
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.06f),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                    val strokeWidth = 9.dp.toPx()
                    val diameter = size.minDimension - strokeWidth
                    val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                    val arcSize = Size(diameter, diameter)
                    val startAngle = 145f
                    val sweepMax = 250f
                    val center = Offset(size.width / 2f, size.height / 2f)

                    // Inner faint cyber dashed ring
                    drawCircle(
                        color = palette.accent.copy(alpha = 0.25f),
                        radius = diameter / 2f - 16.dp.toPx(),
                        center = center,
                        style = Stroke(
                            width = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 10f)),
                        ),
                    )

                    // Base track arc
                    drawArc(
                        color = palette.border.copy(alpha = 0.65f),
                        startAngle = startAngle,
                        sweepAngle = sweepMax,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )

                    // Outer segmented telemetry ticks
                    val outerR = diameter / 2f - strokeWidth * 0.9f
                    val innerR = outerR - 6.dp.toPx()
                    for (i in 0..20) {
                        val angleDeg = startAngle + (sweepMax / 20f) * i
                        val rad = angleDeg * (PI / 180.0)
                        val isMajor = i % 5 == 0
                        val r0 = if (isMajor) innerR - 4.dp.toPx() else innerR
                        val isRedline = i * 8 >= speedWarningKmh
                        drawLine(
                            color = if (isRedline) palette.accentSecondary.copy(alpha = 0.85f)
                            else palette.accent.copy(alpha = if (isMajor) 0.85f else 0.35f),
                            start = Offset((center.x + r0 * cos(rad)).toFloat(), (center.y + r0 * sin(rad)).toFloat()),
                            end = Offset((center.x + outerR * cos(rad)).toFloat(), (center.y + outerR * sin(rad)).toFloat()),
                            strokeWidth = if (isMajor) 2.2.dp.toPx() else 1.2.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }

                    // Active sweep glow + crisp dual-tone arc
                    if (animatedFraction > 0.005f) {
                        drawArc(
                            color = if (overLimit) StatusAmberWarn.copy(alpha = 0.30f) else palette.accent.copy(alpha = 0.30f),
                            startAngle = startAngle,
                            sweepAngle = sweepMax * animatedFraction,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth + 7.dp.toPx(), cap = StrokeCap.Round),
                        )
                        drawArc(
                            brush = arcBrush,
                            startAngle = startAngle,
                            sweepAngle = sweepMax * animatedFraction,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = when (telemetry.gpsState) {
                            GpsState.ACTIVE -> telemetry.speedKmh.roundToInt().toString()
                            else -> "00"
                        },
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 44.sp,
                        lineHeight = 44.sp,
                        color = if (overLimit) StatusAmberWarn
                        else if (telemetry.gpsState == GpsState.ACTIVE) palette.textPrimary
                        else palette.textMuted.copy(alpha = 0.65f),
                    )
                    Text(
                        text = strings.speedUnit,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 1.5.sp,
                        color = palette.accent,
                    )
                }
            }

            val (statusIcon, statusLabel, statusColor) = when (telemetry.gpsState) {
                GpsState.ACTIVE -> Triple(
                    Icons.Rounded.Explore,
                    if (overLimit) strings.speedExceeded else "${telemetry.headingLabel} ${telemetry.headingDeg.roundToInt()}°",
                    if (overLimit) StatusAmberWarn else palette.accent,
                )
                GpsState.SEARCHING -> Triple(Icons.Rounded.GpsNotFixed, strings.gpsSearching, StatusAmberWarn)
                GpsState.PROVIDER_DISABLED -> Triple(Icons.Rounded.GpsOff, strings.gpsTapSettings, StatusAmberWarn)
                GpsState.NO_PERMISSION -> Triple(Icons.Rounded.GpsFixed, strings.gpsTapEnable, palette.accent)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(statusColor.copy(alpha = 0.14f))
                    .border(0.75.dp, statusColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp, vertical = 5.dp),
            ) {
                Icon(statusIcon, contentDescription = null, tint = statusColor, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(5.dp))
                Text(
                    text = statusLabel,
                    fontFamily = MonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = statusColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun CompassDialCanvas(
    headingDeg: Float,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCockpitPalette.current
    val animatedHeading by animateFloatAsState(
        targetValue = headingDeg,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "compass_heading",
    )

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension / 2f - 8.dp.toPx()

        drawCircle(
            brush = Brush.sweepGradient(listOf(palette.accent, palette.accentSecondary, palette.accent)),
            radius = radius,
            center = center,
            style = Stroke(width = 2.dp.toPx()),
        )

        for (deg in 0 until 360 step 15) {
            val rad = (deg - 90) * (PI / 180.0)
            val isCardinal = deg % 90 == 0
            val inner = radius - if (isCardinal) 12.dp.toPx() else 6.dp.toPx()
            drawLine(
                color = if (deg == 0) palette.accentSecondary else palette.textMuted.copy(alpha = if (isCardinal) 0.9f else 0.4f),
                start = Offset((center.x + inner * cos(rad)).toFloat(), (center.y + inner * sin(rad)).toFloat()),
                end = Offset((center.x + radius * cos(rad)).toFloat(), (center.y + radius * sin(rad)).toFloat()),
                strokeWidth = if (isCardinal) 2.5.dp.toPx() else 1.2.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }

        val needleRad = (animatedHeading - 90f) * (PI / 180.0)
        val tip = Offset(
            (center.x + (radius - 16.dp.toPx()) * cos(needleRad)).toFloat(),
            (center.y + (radius - 16.dp.toPx()) * sin(needleRad)).toFloat(),
        )
        drawLine(palette.accent, center, tip, strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)
        drawCircle(palette.accentSecondary, radius = 5.dp.toPx(), center = center)
    }
}
