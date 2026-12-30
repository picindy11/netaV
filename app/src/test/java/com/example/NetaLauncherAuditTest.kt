package com.example

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import com.example.data.AccentTheme
import com.example.data.AppLanguage
import com.example.data.CarFinderMode
import com.example.data.CockpitStrings
import com.example.data.DefaultFavoritePlaces
import com.example.data.DefaultPresets
import com.example.data.DriveEfficiencyMode
import com.example.data.FcwSensitivity
import com.example.data.LauncherPrefs
import com.example.data.PedestrianSoundMode
import com.example.data.SolarCalculator
import com.example.data.formatNewsRelativeTime
import com.example.service.MacroStatus
import com.example.service.NetaSettingsMacroService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NetaLauncherAuditTest {

    @Test
    fun `ev range and energy match Neta V II 36_1 kWh pack`() {
        val base = LauncherPrefs(
            carBatteryPercent = 80,
            fullChargeRangeKm = 290,
            driveEfficiencyMode = DriveEfficiencyMode.NORMAL,
        )
        assertEquals(232, base.estimatedRangeKm)
        assertEquals(28.88f, base.estimatedEnergyKwh, 0.05f)

        val eco = base.copy(driveEfficiencyMode = DriveEfficiencyMode.ECO)
        val sport = base.copy(driveEfficiencyMode = DriveEfficiencyMode.SPORT)
        assertTrue("Eco should exceed Normal", eco.estimatedRangeKm > base.estimatedRangeKm)
        assertTrue("Sport should be below Normal", sport.estimatedRangeKm < base.estimatedRangeKm)
    }

    @Test
    fun `charge calculator applies LFP taper above 80 percent and calculates cost`() {
        val dc20To80 = LauncherPrefs(
            carBatteryPercent = 20,
            targetChargePercent = 80,
            chargerPowerKw = 45f,
            electricityRateThb = 7.5f,
        )
        assertEquals(21.66f, dc20To80.energyNeededKwh, 0.05f)
        assertEquals(162.45f, dc20To80.estimatedChargeCostThb, 0.5f)
        assertTrue("20-80 DC 45kW should take ~30-40 min", dc20To80.estimatedChargeMinutes in 25..45)

        val dc80To100 = dc20To80.copy(carBatteryPercent = 80, targetChargePercent = 100)
        val minPerPctBelow80 = dc20To80.estimatedChargeMinutes / 60.0
        val minPerPctAbove80 = dc80To100.estimatedChargeMinutes / 20.0
        assertTrue("LFP DC charging above 80% must be slower per %", minPerPctAbove80 > minPerPctBelow80)

        val reached = dc20To80.copy(carBatteryPercent = 90, targetChargePercent = 80)
        assertEquals(0, reached.estimatedChargeMinutes)
        assertEquals(0f, reached.energyNeededKwh, 0.001f)
    }

    @Test
    fun `solar calculator returns realistic Bangkok sunrise sunset and daylight flags`() {
        val bkkTz = TimeZone.getTimeZone("Asia/Bangkok")
        val noonCal = Calendar.getInstance(bkkTz).apply {
            set(2026, Calendar.JUNE, 15, 12, 0, 0)
        }
        val noon = SolarCalculator.compute(13.7563, 100.5018, noonCal.timeInMillis, bkkTz)
        assertTrue("Bangkok noon must be daylight", noon.isDaylight)
        assertTrue("Sunrise expected 05:30-07:00", noon.sunriseMinutesOfDay in 330..420)
        assertTrue("Sunset expected 17:45-19:15", noon.sunsetMinutesOfDay in 1065..1155)

        val nightCal = Calendar.getInstance(bkkTz).apply {
            set(2026, Calendar.JUNE, 15, 23, 0, 0)
        }
        val night = SolarCalculator.compute(13.7563, 100.5018, nightCal.timeInMillis, bkkTz)
        assertFalse("Bangkok 23:00 must be night", night.isDaylight)
        assertTrue(SolarCalculator.formatMinutes(noon.sunriseMinutesOfDay).matches(Regex("\\d{2}:\\d{2}")))
    }

    @Test
    fun `default Neta V II preset matches both user screenshots`() {
        val myPreset = DefaultPresets.all.first()
        assertEquals("preset_my_neta", myPreset.id)
        // Photo 2: ตั้งค่ารถ
        assertTrue(myPreset.autoLockOnDrive)
        assertTrue(myPreset.lockSoundEnabled)
        assertEquals(PedestrianSoundMode.OFF, myPreset.pedestrianSoundMode)
        assertEquals(CarFinderMode.LIGHT_SOUND, myPreset.carFinderMode)
        assertEquals(5, myPreset.carFinderDurationSec)
        assertFalse(myPreset.wirelessChargingEnabled)
        // Photo 1: ช่วยขับขี่
        assertTrue(myPreset.fcwEnabled)
        assertEquals(FcwSensitivity.HIGH, myPreset.fcwSensitivity)
        assertFalse(myPreset.ldwEnabled)
        assertTrue(myPreset.fvsaEnabled)
        assertTrue(myPreset.hbaEnabled)
        assertFalse(myPreset.aebEnabled)
        assertEquals(AccentTheme.GRAPHITE, myPreset.accentTheme)
    }

    @Test
    fun `macro service startMacro syncs totalCount cleanly`() {
        val preset = DefaultPresets.all.first()
        NetaSettingsMacroService.startMacro(preset)
        val state = NetaSettingsMacroService.uiState.value
        assertEquals(MacroStatus.RUNNING, state.status)
        assertEquals(12, state.totalCount)
        assertEquals(0, state.matchedCount)
        NetaSettingsMacroService.clearMacro()
        assertEquals(MacroStatus.IDLE, NetaSettingsMacroService.uiState.value.status)
    }

    @Test
    fun `news relative time and bilingual strings work cleanly`() {
        val now = 1_000_000_000L
        assertEquals("เมื่อสักครู่", formatNewsRelativeTime(now - 10_000L, now, AppLanguage.TH))
        assertEquals("5 น.", formatNewsRelativeTime(now - 5 * 60_000L, now, AppLanguage.TH))
        assertEquals("2 ชม.", formatNewsRelativeTime(now - 2 * 3_600_000L, now, AppLanguage.TH))
        assertEquals("5m", formatNewsRelativeTime(now - 5 * 60_000L, now, AppLanguage.EN))
        assertEquals("2h", formatNewsRelativeTime(now - 2 * 3_600_000L, now, AppLanguage.EN))

        val th = CockpitStrings(AppLanguage.TH)
        val en = CockpitStrings(AppLanguage.EN)
        assertNotEquals(th.obdConnect, en.obdConnect)
        assertTrue(th.newsCardTitle.isNotBlank())
        assertTrue(en.newsCardTitle.isNotBlank())
        assertEquals(3, DefaultFavoritePlaces.all.size)
    }

    @Test
    fun `manifest declares launcher home category and required permissions`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val pm = context.packageManager

        val appInfo = pm.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
        val perms = appInfo.requestedPermissions?.toSet().orEmpty()
        assertTrue(perms.contains(android.Manifest.permission.INTERNET))
        assertTrue(perms.contains(android.Manifest.permission.ACCESS_FINE_LOCATION))
        assertTrue(perms.contains(android.Manifest.permission.BLUETOOTH_CONNECT))

        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            setPackage(context.packageName)
        }
        val homeHandlers = pm.queryIntentActivities(homeIntent, 0)
        assertTrue("Activity must declare CATEGORY_HOME", homeHandlers.isNotEmpty())
    }
}
