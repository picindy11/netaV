package com.example.data

import androidx.compose.ui.graphics.ImageBitmap

enum class AccentTheme(val key: String, val labelTh: String, val labelEn: String) {
    GRAPHITE("graphite", "เทาดำ", "Graphite"),
    PHANTOM("phantom", "ม่วงเรดไลน์", "Phantom"),
    CYAN("cyan", "ไซแอน", "Cyan"),
    REDLINE("redline", "เรดไลน์", "Redline"),
    SKY("sky", "สกายบลู", "Sky"),
    EMERALD("emerald", "อีโคกรีน", "Eco"),
    AMBER("amber", "แอมเบอร์", "Amber");

    companion object {
        fun fromKey(key: String?): AccentTheme =
            entries.firstOrNull { it.key == key } ?: GRAPHITE
    }
}

enum class BackdropStyle(val key: String, val labelTh: String, val labelEn: String) {
    HERO_CAR("hero_car", "โชว์รูมรถ", "Showroom"),
    AMBIENT_HORIZON("horizon", "ฮอไรซอน", "Horizon"),
    MINIMAL_GRID("minimal", "กริดเทาดำ", "Grid");

    companion object {
        fun fromKey(key: String?): BackdropStyle =
            entries.firstOrNull { it.key == key } ?: HERO_CAR
    }
}

enum class AppLanguage(val key: String, val label: String) {
    TH("th", "ไทย"),
    EN("en", "EN");

    companion object {
        fun fromKey(key: String?): AppLanguage =
            entries.firstOrNull { it.key == key } ?: TH
    }
}

enum class CockpitScreen {
    HOME,
    APPS,
    PRESETS,
    HUD,
    RELAX,
    SETTINGS,
}

enum class AppCategory(val labelTh: String, val labelEn: String) {
    ALL("ทั้งหมด", "All"),
    PINNED("ปักหมุด", "Pinned"),
    DRIVE_MEDIA("นำทาง & สื่อ", "Nav & Media"),
    SYSTEM("ระบบ", "System"),
}

enum class DriveEfficiencyMode(
    val key: String,
    val labelTh: String,
    val labelEn: String,
    val factor: Float,
) {
    ECO("eco", "ประหยัด", "Eco", 1.10f),
    NORMAL("normal", "ปกติ", "Normal", 1.00f),
    SPORT("sport", "ซิ่ง/ทางด่วน", "Sport", 0.84f);

    companion object {
        fun fromKey(key: String?): DriveEfficiencyMode =
            entries.firstOrNull { it.key == key } ?: NORMAL
    }
}

enum class FcwSensitivity(val key: String, val labelTh: String, val labelEn: String) {
    HIGH("high", "สูง", "High"),
    MEDIUM("medium", "กลาง", "Med"),
    LOW("low", "ต่ำ", "Low");

    companion object {
        fun fromKey(key: String?): FcwSensitivity =
            entries.firstOrNull { it.key == key } ?: HIGH
    }
}

enum class PedestrianSoundMode(val key: String, val labelTh: String, val labelEn: String) {
    OFF("off", "ปิด", "Off"),
    TECH("tech", "เทคโนโลยี", "Tech"),
    ENGINE("engine", "เครื่องยนต์", "Engine");

    companion object {
        fun fromKey(key: String?): PedestrianSoundMode =
            entries.firstOrNull { it.key == key } ?: OFF
    }
}

enum class CarFinderMode(val key: String, val labelTh: String, val labelEn: String, val shortTh: String) {
    LIGHT("light", "ไฟเตือน", "Light", "ไฟเตือน"),
    LIGHT_SOUND("light_sound", "ไฟเตือน + เสียง", "Light + Sound", "ไฟ+เสียง");

    companion object {
        fun fromKey(key: String?): CarFinderMode =
            entries.firstOrNull { it.key == key } ?: LIGHT_SOUND
    }
}

enum class CarFinderDuration(val seconds: Int, val label: String) {
    S5(5, "5s"),
    S10(10, "10s"),
    S20(20, "20s"),
    S30(30, "30s");

    companion object {
        fun fromSeconds(sec: Int): CarFinderDuration =
            entries.firstOrNull { it.seconds == sec } ?: S5
    }
}

data class CarSettingPreset(
    val id: String,
    val name: String,
    val tag: String,
    // Tab 1: ตั้งค่ารถ (Vehicle Settings - Photo 2)
    val autoLockOnDrive: Boolean = true,
    val lockSoundEnabled: Boolean = true,
    val pedestrianSoundMode: PedestrianSoundMode = PedestrianSoundMode.OFF,
    val carFinderMode: CarFinderMode = CarFinderMode.LIGHT_SOUND,
    val carFinderDurationSec: Int = 5,
    val wirelessChargingEnabled: Boolean = false,
    // Tab 2: ช่วยขับขี่ (Driving Assist / ADAS - Photo 1)
    val fcwEnabled: Boolean = true,
    val fcwSensitivity: FcwSensitivity = FcwSensitivity.HIGH,
    val ldwEnabled: Boolean = false,
    val fvsaEnabled: Boolean = true,
    val hbaEnabled: Boolean = true,
    val aebEnabled: Boolean = false,
    // Launcher-controllable settings
    val accentTheme: AccentTheme = AccentTheme.GRAPHITE,
    val darkTheme: Boolean = true,
    val screenDimPercent: Int = 100,
    val speedWarningKmh: Int = 120,
    val mediaVolumePercent: Int = -1,
    val isPinnedOnHome: Boolean = true,
) {
    fun activeAdasCount(): Int = listOf(
        fcwEnabled, ldwEnabled, fvsaEnabled, hbaEnabled, aebEnabled
    ).count { it }

    fun activeVehicleToggleCount(): Int = listOf(
        autoLockOnDrive, lockSoundEnabled, wirelessChargingEnabled
    ).count { it }
}

object DefaultPresets {
    val all = listOf(
        CarSettingPreset(
            id = "preset_my_neta",
            name = "ค่าประจำ 5ขว 6807",
            tag = "MY SETUP",
            // Exact Photo 2: ตั้งค่ารถ
            autoLockOnDrive = true,
            lockSoundEnabled = true,
            pedestrianSoundMode = PedestrianSoundMode.OFF,
            carFinderMode = CarFinderMode.LIGHT_SOUND,
            carFinderDurationSec = 5,
            wirelessChargingEnabled = false,
            // Exact Photo 1: ช่วยขับขี่
            fcwEnabled = true,
            fcwSensitivity = FcwSensitivity.HIGH,
            ldwEnabled = false,
            fvsaEnabled = true,
            hbaEnabled = true,
            aebEnabled = false,
            accentTheme = AccentTheme.GRAPHITE,
            darkTheme = true,
            screenDimPercent = 100,
            speedWarningKmh = 120,
            mediaVolumePercent = -1,
            isPinnedOnHome = true,
        ),
        CarSettingPreset(
            id = "preset_highway_night",
            name = "ทางด่วน / กลางคืน",
            tag = "HIGHWAY",
            autoLockOnDrive = true,
            lockSoundEnabled = true,
            pedestrianSoundMode = PedestrianSoundMode.OFF,
            carFinderMode = CarFinderMode.LIGHT_SOUND,
            carFinderDurationSec = 10,
            wirelessChargingEnabled = true,
            fcwEnabled = true,
            fcwSensitivity = FcwSensitivity.HIGH,
            ldwEnabled = true,
            fvsaEnabled = true,
            hbaEnabled = true,
            aebEnabled = true,
            accentTheme = AccentTheme.GRAPHITE,
            darkTheme = true,
            screenDimPercent = 45,
            speedWarningKmh = 110,
            mediaVolumePercent = -1,
            isPinnedOnHome = true,
        ),
        CarSettingPreset(
            id = "preset_city_day",
            name = "ในเมือง / ประหยัด",
            tag = "CITY ECO",
            autoLockOnDrive = true,
            lockSoundEnabled = false,
            pedestrianSoundMode = PedestrianSoundMode.TECH,
            carFinderMode = CarFinderMode.LIGHT,
            carFinderDurationSec = 5,
            wirelessChargingEnabled = false,
            fcwEnabled = true,
            fcwSensitivity = FcwSensitivity.MEDIUM,
            ldwEnabled = false,
            fvsaEnabled = true,
            hbaEnabled = false,
            aebEnabled = true,
            accentTheme = AccentTheme.EMERALD,
            darkTheme = false,
            screenDimPercent = 100,
            speedWarningKmh = 80,
            mediaVolumePercent = -1,
            isPinnedOnHome = false,
        ),
    )
}

data class ChargingStation(
    val id: String,
    val name: String,
    val operator: String,
    val lat: Double,
    val lon: Double,
    val distanceKm: Double,
    val socketInfo: String,
)

sealed interface ChargerFinderState {
    data object Idle : ChargerFinderState
    data object Loading : ChargerFinderState
    data class Loaded(val stations: List<ChargingStation>) : ChargerFinderState
    data class Error(val message: String) : ChargerFinderState
}

data class AppEntry(
    val packageName: String,
    val label: String,
    val icon: ImageBitmap?,
    val category: AppCategory,
    val isSystemApp: Boolean,
)

enum class FavoritePlaceType(val key: String, val defaultTh: String, val defaultEn: String) {
    HOME("home", "บ้าน", "Home"),
    WORK("work", "ที่ทำงาน", "Work"),
    CHARGER("charger", "ตู้ชาร์จประจำ", "Charger");

    companion object {
        fun fromKey(key: String?): FavoritePlaceType =
            entries.firstOrNull { it.key == key } ?: HOME
    }
}

data class FavoritePlace(
    val type: FavoritePlaceType,
    val label: String,
    val lat: Double? = null,
    val lon: Double? = null,
) {
    val hasCoords: Boolean get() = lat != null && lon != null
}

object DefaultFavoritePlaces {
    val all = listOf(
        FavoritePlace(FavoritePlaceType.HOME, "บ้าน"),
        FavoritePlace(FavoritePlaceType.WORK, "ที่ทำงาน"),
        FavoritePlace(FavoritePlaceType.CHARGER, "ตู้ชาร์จประจำ"),
    )
}

enum class ChargerPowerOption(
    val kw: Float,
    val label: String,
    val defaultRateThb: Float,
    val isDc: Boolean,
) {
    AC_3_3(3.3f, "AC 3.3 kW", 4.2f, false),
    AC_6_6(6.6f, "AC 6.6 kW", 4.2f, false),
    DC_30(30f, "DC 30 kW", 6.5f, true),
    DC_45(45f, "DC 45 kW", 7.5f, true),
    DC_60(60f, "DC 60 kW", 7.5f, true);

    companion object {
        fun fromKw(kw: Float): ChargerPowerOption =
            entries.minByOrNull { kotlin.math.abs(it.kw - kw) } ?: DC_45
    }
}

enum class GpsState {
    NO_PERMISSION,
    PROVIDER_DISABLED,
    SEARCHING,
    ACTIVE,
}

data class TelemetryState(
    val gpsState: GpsState = GpsState.NO_PERMISSION,
    val speedKmh: Float = 0f,
    val maxSpeedKmh: Float = 0f,
    val avgSpeedKmh: Float = 0f,
    val tripDistanceKm: Double = 0.0,
    val tripElapsedSec: Long = 0L,
    val headingDeg: Float = 0f,
    val altitudeMeters: Double = 0.0,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val accuracyMeters: Float? = null,
    val addressText: String = "",
) {
    val headingLabel: String
        get() {
            val dirs = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
            val index = (((headingDeg % 360f) + 360f) % 360f + 22.5f).toInt() / 45 % 8
            return dirs[index]
        }
}

sealed interface WeatherState {
    data object WaitingForGps : WeatherState
    data object Loading : WeatherState
    data class Loaded(
        val tempC: Int,
        val weatherCode: Int,
        val humidity: Int,
        val windKmh: Int,
        val isDay: Boolean,
        val updatedAtMs: Long,
    ) : WeatherState
    data class Error(val message: String) : WeatherState
}

data class SystemStatus(
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val isWifiConnected: Boolean = false,
    val isNetworkConnected: Boolean = false,
    val volumeCurrent: Int = 5,
    val volumeMax: Int = 15,
    val isMuted: Boolean = false,
    val isMusicActive: Boolean = false,
)

data class LauncherPrefs(
    val vehicleName: String = "NETA V II",
    val plateOrSublabel: String = "5ขว 6807 · กทม",
    val accentTheme: AccentTheme = AccentTheme.GRAPHITE,
    val darkTheme: Boolean = true,
    val backdropStyle: BackdropStyle = BackdropStyle.HERO_CAR,
    val language: AppLanguage = AppLanguage.TH,
    val use24HourClock: Boolean = true,
    val speedWarningKmh: Int = 120,
    val screenDimLevel: Float = 1.0f,
    val hudMirrored: Boolean = false,
    val homePinnedPackages: List<String> = emptyList(),
    val dockPinnedPackages: List<String> = emptyList(),
    val hasInitializedDefaults: Boolean = false,
    val preferredNavPackage: String = "com.here.app.maps",
    val preferredMusicPackage: String = "",
    val carSettingsPackage: String = "",
    val activePresetId: String = "preset_my_neta",
    val presets: List<CarSettingPreset> = DefaultPresets.all,
    // EV Battery & Range Calculator (Neta V II 36.1 kWh LFP pack)
    val carBatteryPercent: Int = 80,
    val fullChargeRangeKm: Int = 290, // Real-world km (NEDC 382 km; editable 220-382 km)
    val driveEfficiencyMode: DriveEfficiencyMode = DriveEfficiencyMode.NORMAL,
    // EV Charge Time & Cost Calculator
    val targetChargePercent: Int = 80,
    val chargerPowerKw: Float = 45f,
    val electricityRateThb: Float = 7.5f,
    // Auto Day/Night by Sunrise/Sunset
    val autoDayNightBySun: Boolean = false,
    // Favorite 1-Tap Places for HERE WeGo
    val favoritePlaces: List<FavoritePlace> = DefaultFavoritePlaces.all,
    // Last paired Bluetooth OBD2 device
    val lastObdAddress: String = "",
    val lastObdName: String = "",
    // Real usage counter for Frequent Apps
    val appLaunchCounts: Map<String, Int> = emptyMap(),
) {
    val estimatedRangeKm: Int
        get() = ((carBatteryPercent / 100f) * fullChargeRangeKm * driveEfficiencyMode.factor).toInt().coerceAtLeast(0)

    val estimatedEnergyKwh: Float
        get() = (carBatteryPercent / 100f) * 36.1f

    val energyNeededKwh: Float
        get() = ((targetChargePercent - carBatteryPercent).coerceAtLeast(0) / 100f) * 36.1f

    /** Estimates charging minutes including realistic LFP taper slowdown above 80%. */
    val estimatedChargeMinutes: Int
        get() {
            if (targetChargePercent <= carBatteryPercent || chargerPowerKw <= 0.1f) return 0
            val below80Pct = (minOf(targetChargePercent, 80) - carBatteryPercent).coerceAtLeast(0)
            val above80Pct = (targetChargePercent - maxOf(carBatteryPercent, 80)).coerceAtLeast(0)
            val efficiency = if (chargerPowerKw >= 20f) 0.92f else 0.88f
            val hoursBelow = ((below80Pct / 100f) * 36.1f) / (chargerPowerKw * efficiency)
            // LFP DC tapers significantly above 80%
            val taperFactor = if (chargerPowerKw >= 20f) 0.45f else 0.78f
            val hoursAbove = ((above80Pct / 100f) * 36.1f) / (chargerPowerKw * efficiency * taperFactor)
            return ((hoursBelow + hoursAbove) * 60f).toInt().coerceAtLeast(1)
        }

    val estimatedChargeCostThb: Float
        get() = energyNeededKwh * electricityRateThb
}
