package com.example.data

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/**
 * Pure-Kotlin NOAA approximate sunrise/sunset calculation from real GPS lat/lon and date.
 * Used for automatic Day/Night cockpit switching with zero network dependency.
 */
object SolarCalculator {

    data class SunSchedule(
        val sunriseMinutesOfDay: Int,
        val sunsetMinutesOfDay: Int,
        val isDaylight: Boolean,
    )

    fun compute(
        latitude: Double = 13.7563,   // Default Bangkok if GPS not yet locked
        longitude: Double = 100.5018,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): SunSchedule {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val nowMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val tzOffsetHours = timeZone.getOffset(nowMillis) / 3_600_000.0

        val sunriseUtc = calcSunEventUtcMinutes(dayOfYear, latitude, longitude, isSunrise = true)
        val sunsetUtc = calcSunEventUtcMinutes(dayOfYear, latitude, longitude, isSunrise = false)

        val sunriseLocal = wrapMinutes((sunriseUtc + tzOffsetHours * 60.0).toInt())
        val sunsetLocal = wrapMinutes((sunsetUtc + tzOffsetHours * 60.0).toInt())

        val isDay = if (sunriseLocal <= sunsetLocal) {
            nowMinutes in sunriseLocal until sunsetLocal
        } else {
            nowMinutes >= sunriseLocal || nowMinutes < sunsetLocal
        }

        return SunSchedule(
            sunriseMinutesOfDay = sunriseLocal,
            sunsetMinutesOfDay = sunsetLocal,
            isDaylight = isDay,
        )
    }

    fun formatMinutes(minutesOfDay: Int): String {
        val wrapped = wrapMinutes(minutesOfDay)
        val h = wrapped / 60
        val m = wrapped % 60
        return String.format(Locale.US, "%02d:%02d", h, m)
    }

    private fun wrapMinutes(min: Int): Int {
        var r = min % 1440
        if (r < 0) r += 1440
        return r
    }

    private fun calcSunEventUtcMinutes(
        dayOfYear: Int,
        lat: Double,
        lon: Double,
        isSunrise: Boolean,
    ): Double {
        val lngHour = lon / 15.0
        val t = if (isSunrise) {
            dayOfYear + ((6.0 - lngHour) / 24.0)
        } else {
            dayOfYear + ((18.0 - lngHour) / 24.0)
        }

        val m = (0.9856 * t) - 3.289
        val mRad = Math.toRadians(m)
        var l = m + (1.916 * sin(mRad)) + (0.020 * sin(2 * mRad)) + 282.634
        l = ((l % 360.0) + 360.0) % 360.0

        val lRad = Math.toRadians(l)
        var ra = Math.toDegrees(kotlin.math.atan(0.91764 * tan(lRad)))
        ra = ((ra % 360.0) + 360.0) % 360.0

        val lQuadrant = floor(l / 90.0) * 90.0
        val raQuadrant = floor(ra / 90.0) * 90.0
        ra = (ra + (lQuadrant - raQuadrant)) / 15.0

        val sinDec = 0.39782 * sin(lRad)
        val cosDec = cos(kotlin.math.asin(sinDec))
        val zenith = Math.toRadians(90.833)
        val latRad = Math.toRadians(lat)
        val cosH = (cos(zenith) - (sinDec * sin(latRad))) / (cosDec * cos(latRad))

        if (cosH > 1.0) return 12.0 * 60.0
        if (cosH < -1.0) return 6.0 * 60.0

        val hDeg = if (isSunrise) {
            360.0 - Math.toDegrees(acos(cosH))
        } else {
            Math.toDegrees(acos(cosH))
        }
        val hHours = hDeg / 15.0
        val localMeanTime = hHours + ra - (0.06571 * t) - 6.622
        var utcHours = localMeanTime - lngHour
        utcHours = ((utcHours % 24.0) + 24.0) % 24.0
        return utcHours * 60.0
    }
}
