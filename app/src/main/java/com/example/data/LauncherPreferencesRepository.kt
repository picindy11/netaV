package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(name = "neta_launcher_prefs")

class LauncherPreferencesRepository(private val context: Context) {

    private object Keys {
        val VEHICLE_NAME = stringPreferencesKey("vehicle_name")
        val VEHICLE_SUBLABEL = stringPreferencesKey("vehicle_sublabel")
        val ACCENT_THEME = stringPreferencesKey("accent_theme")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val BACKDROP_STYLE = stringPreferencesKey("backdrop_style")
        val LANGUAGE = stringPreferencesKey("language")
        val USE_24H_CLOCK = booleanPreferencesKey("use_24h_clock")
        val SPEED_WARNING_KMH = intPreferencesKey("speed_warning_kmh")
        val SCREEN_DIM_LEVEL = floatPreferencesKey("screen_dim_level")
        val HUD_MIRRORED = booleanPreferencesKey("hud_mirrored")
        val HOME_PINNED = stringPreferencesKey("home_pinned_pkgs")
        val DOCK_PINNED = stringPreferencesKey("dock_pinned_pkgs")
        val INITIALIZED_DEFAULTS = booleanPreferencesKey("initialized_defaults")
        val PREFERRED_NAV = stringPreferencesKey("preferred_nav_pkg")
        val PREFERRED_MUSIC = stringPreferencesKey("preferred_music_pkg")
        val CAR_SETTINGS_PKG = stringPreferencesKey("car_settings_pkg")
        val ACTIVE_PRESET_ID = stringPreferencesKey("active_preset_id")
        val PRESETS_JSON = stringPreferencesKey("presets_json")
        val THEME_V3_GRAPHITE = booleanPreferencesKey("theme_v3_graphite")
        val CAR_BATTERY_PCT = intPreferencesKey("car_battery_pct")
        val FULL_CHARGE_RANGE_KM = intPreferencesKey("full_charge_range_km")
        val DRIVE_EFF_MODE = stringPreferencesKey("drive_eff_mode")
        val APP_LAUNCH_COUNTS = stringPreferencesKey("app_launch_counts")
        val PRESETS_V2_FULL_NETA = booleanPreferencesKey("presets_v2_full_neta")
        val TARGET_CHARGE_PCT = intPreferencesKey("target_charge_pct")
        val CHARGER_POWER_KW = floatPreferencesKey("charger_power_kw")
        val ELECTRICITY_RATE_THB = floatPreferencesKey("electricity_rate_thb")
        val AUTO_DAY_NIGHT_SUN = booleanPreferencesKey("auto_day_night_sun")
        val FAVORITE_PLACES_JSON = stringPreferencesKey("favorite_places_json")
        val LAST_OBD_ADDRESS = stringPreferencesKey("last_obd_address")
        val LAST_OBD_NAME = stringPreferencesKey("last_obd_name")
    }

    val prefsFlow: Flow<LauncherPrefs> = context.launcherDataStore.data
        .catch { e ->
            if (e is IOException) emit(androidx.datastore.preferences.core.emptyPreferences()) else throw e
        }
        .map { p ->
            val v3Migrated = p[Keys.THEME_V3_GRAPHITE] ?: false
            val savedAccent = if (v3Migrated) p[Keys.ACCENT_THEME] else AccentTheme.GRAPHITE.key
            val savedDark = if (v3Migrated) (p[Keys.DARK_THEME] ?: true) else true
            val presets = decodePresets(p[Keys.PRESETS_JSON]).ifEmpty { DefaultPresets.all }

            LauncherPrefs(
                vehicleName = p[Keys.VEHICLE_NAME] ?: "NETA V II",
                plateOrSublabel = p[Keys.VEHICLE_SUBLABEL] ?: "5ขว 6807 · กทม",
                accentTheme = AccentTheme.fromKey(savedAccent),
                darkTheme = savedDark,
                backdropStyle = BackdropStyle.fromKey(p[Keys.BACKDROP_STYLE]),
                language = AppLanguage.fromKey(p[Keys.LANGUAGE]),
                use24HourClock = p[Keys.USE_24H_CLOCK] ?: true,
                speedWarningKmh = (p[Keys.SPEED_WARNING_KMH] ?: 120).coerceIn(60, 180),
                screenDimLevel = (p[Keys.SCREEN_DIM_LEVEL] ?: 1.0f).coerceIn(0.15f, 1.0f),
                hudMirrored = p[Keys.HUD_MIRRORED] ?: false,
                homePinnedPackages = decodeList(p[Keys.HOME_PINNED]),
                dockPinnedPackages = decodeList(p[Keys.DOCK_PINNED]),
                hasInitializedDefaults = p[Keys.INITIALIZED_DEFAULTS] ?: false,
                preferredNavPackage = p[Keys.PREFERRED_NAV]?.ifBlank { InstalledAppsRepository.HERE_WEGO_PACKAGE }
                    ?: InstalledAppsRepository.HERE_WEGO_PACKAGE,
                preferredMusicPackage = p[Keys.PREFERRED_MUSIC] ?: "",
                carSettingsPackage = p[Keys.CAR_SETTINGS_PKG] ?: "",
                activePresetId = p[Keys.ACTIVE_PRESET_ID] ?: presets.first().id,
                presets = presets,
                carBatteryPercent = (p[Keys.CAR_BATTERY_PCT] ?: 80).coerceIn(1, 100),
                fullChargeRangeKm = (p[Keys.FULL_CHARGE_RANGE_KM] ?: 290).coerceIn(180, 400),
                driveEfficiencyMode = DriveEfficiencyMode.fromKey(p[Keys.DRIVE_EFF_MODE]),
                targetChargePercent = (p[Keys.TARGET_CHARGE_PCT] ?: 80).coerceIn(10, 100),
                chargerPowerKw = (p[Keys.CHARGER_POWER_KW] ?: 45f).coerceIn(1.5f, 120f),
                electricityRateThb = (p[Keys.ELECTRICITY_RATE_THB] ?: 7.5f).coerceIn(1f, 20f),
                autoDayNightBySun = p[Keys.AUTO_DAY_NIGHT_SUN] ?: false,
                favoritePlaces = decodePlaces(p[Keys.FAVORITE_PLACES_JSON]).ifEmpty { DefaultFavoritePlaces.all },
                lastObdAddress = p[Keys.LAST_OBD_ADDRESS] ?: "",
                lastObdName = p[Keys.LAST_OBD_NAME] ?: "",
                appLaunchCounts = decodeCounts(p[Keys.APP_LAUNCH_COUNTS]),
            )
        }

    suspend fun initializeDefaultsIfNeeded(
        homeDefaults: List<String>,
        dockDefaults: List<String>,
        navDefault: String,
        musicDefault: String,
    ) {
        context.launcherDataStore.edit { p ->
            if (p[Keys.INITIALIZED_DEFAULTS] != true) {
                p[Keys.HOME_PINNED] = encodeList(homeDefaults)
                p[Keys.DOCK_PINNED] = encodeList(dockDefaults)
                if (navDefault.isNotBlank()) p[Keys.PREFERRED_NAV] = navDefault
                if (musicDefault.isNotBlank()) p[Keys.PREFERRED_MUSIC] = musicDefault
                p[Keys.INITIALIZED_DEFAULTS] = true
            }
            if (p[Keys.THEME_V3_GRAPHITE] != true) {
                p[Keys.ACCENT_THEME] = AccentTheme.GRAPHITE.key
                p[Keys.DARK_THEME] = true
                if (p[Keys.PREFERRED_NAV].isNullOrBlank()) {
                    p[Keys.PREFERRED_NAV] = InstalledAppsRepository.HERE_WEGO_PACKAGE
                }
                p[Keys.THEME_V3_GRAPHITE] = true
            }
            if (p[Keys.PRESETS_JSON].isNullOrBlank()) {
                p[Keys.PRESETS_JSON] = encodePresets(DefaultPresets.all)
                p[Keys.ACTIVE_PRESET_ID] = DefaultPresets.all.first().id
                p[Keys.PRESETS_V2_FULL_NETA] = true
            } else if (p[Keys.PRESETS_V2_FULL_NETA] != true) {
                val existing = decodePresets(p[Keys.PRESETS_JSON]).toMutableList()
                val updatedMyNeta = DefaultPresets.all.first()
                val idx = existing.indexOfFirst { it.id == updatedMyNeta.id }
                if (idx >= 0) existing[idx] = updatedMyNeta else existing.add(0, updatedMyNeta)
                p[Keys.PRESETS_JSON] = encodePresets(existing)
                p[Keys.PRESETS_V2_FULL_NETA] = true
            }
        }
    }

    suspend fun setVehicleProfile(name: String, sublabel: String) {
        context.launcherDataStore.edit { p ->
            p[Keys.VEHICLE_NAME] = name.trim().ifBlank { "NETA V II" }.take(24)
            p[Keys.VEHICLE_SUBLABEL] = sublabel.trim().take(28)
        }
    }

    suspend fun setAccentTheme(theme: AccentTheme) {
        context.launcherDataStore.edit {
            it[Keys.ACCENT_THEME] = theme.key
            it[Keys.THEME_V3_GRAPHITE] = true
        }
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.launcherDataStore.edit {
            it[Keys.DARK_THEME] = isDark
            it[Keys.THEME_V3_GRAPHITE] = true
        }
    }

    suspend fun setBackdropStyle(style: BackdropStyle) {
        context.launcherDataStore.edit { it[Keys.BACKDROP_STYLE] = style.key }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.launcherDataStore.edit { it[Keys.LANGUAGE] = language.key }
    }

    suspend fun setUse24HourClock(use24h: Boolean) {
        context.launcherDataStore.edit { it[Keys.USE_24H_CLOCK] = use24h }
    }

    suspend fun setSpeedWarningKmh(kmh: Int) {
        context.launcherDataStore.edit { it[Keys.SPEED_WARNING_KMH] = kmh.coerceIn(60, 180) }
    }

    suspend fun setScreenDimLevel(level: Float) {
        context.launcherDataStore.edit { it[Keys.SCREEN_DIM_LEVEL] = level.coerceIn(0.15f, 1.0f) }
    }

    suspend fun setHudMirrored(mirrored: Boolean) {
        context.launcherDataStore.edit { it[Keys.HUD_MIRRORED] = mirrored }
    }

    suspend fun setCarBatteryPercent(percent: Int) {
        context.launcherDataStore.edit { it[Keys.CAR_BATTERY_PCT] = percent.coerceIn(1, 100) }
    }

    suspend fun setFullChargeRangeKm(km: Int) {
        context.launcherDataStore.edit { it[Keys.FULL_CHARGE_RANGE_KM] = km.coerceIn(180, 400) }
    }

    suspend fun setDriveEfficiencyMode(mode: DriveEfficiencyMode) {
        context.launcherDataStore.edit { it[Keys.DRIVE_EFF_MODE] = mode.key }
    }

    suspend fun setChargeCalculator(targetPct: Int, powerKw: Float, rateThb: Float) {
        context.launcherDataStore.edit {
            it[Keys.TARGET_CHARGE_PCT] = targetPct.coerceIn(10, 100)
            it[Keys.CHARGER_POWER_KW] = powerKw.coerceIn(1.5f, 120f)
            it[Keys.ELECTRICITY_RATE_THB] = rateThb.coerceIn(1f, 20f)
        }
    }

    suspend fun setAutoDayNightBySun(enabled: Boolean) {
        context.launcherDataStore.edit { it[Keys.AUTO_DAY_NIGHT_SUN] = enabled }
    }

    suspend fun saveFavoritePlace(place: FavoritePlace) {
        context.launcherDataStore.edit { p ->
            val list = decodePlaces(p[Keys.FAVORITE_PLACES_JSON]).ifEmpty { DefaultFavoritePlaces.all }.toMutableList()
            val idx = list.indexOfFirst { it.type == place.type }
            if (idx >= 0) list[idx] = place else list.add(place)
            p[Keys.FAVORITE_PLACES_JSON] = encodePlaces(list)
        }
    }

    suspend fun setLastObdDevice(address: String, name: String) {
        context.launcherDataStore.edit {
            it[Keys.LAST_OBD_ADDRESS] = address
            it[Keys.LAST_OBD_NAME] = name
        }
    }

    suspend fun recordAppLaunch(packageName: String) {
        if (packageName.isBlank()) return
        context.launcherDataStore.edit { p ->
            val counts = decodeCounts(p[Keys.APP_LAUNCH_COUNTS]).toMutableMap()
            counts[packageName] = (counts[packageName] ?: 0) + 1
            p[Keys.APP_LAUNCH_COUNTS] = encodeCounts(counts)
        }
    }

    suspend fun applyPreset(preset: CarSettingPreset) {
        context.launcherDataStore.edit { p ->
            p[Keys.ACTIVE_PRESET_ID] = preset.id
            p[Keys.ACCENT_THEME] = preset.accentTheme.key
            p[Keys.DARK_THEME] = preset.darkTheme
            p[Keys.SCREEN_DIM_LEVEL] = (preset.screenDimPercent / 100f).coerceIn(0.15f, 1.0f)
            p[Keys.SPEED_WARNING_KMH] = preset.speedWarningKmh.coerceIn(60, 180)
            p[Keys.THEME_V3_GRAPHITE] = true
        }
    }

    suspend fun upsertPreset(preset: CarSettingPreset) {
        context.launcherDataStore.edit { p ->
            val current = decodePresets(p[Keys.PRESETS_JSON]).ifEmpty { DefaultPresets.all }.toMutableList()
            val idx = current.indexOfFirst { it.id == preset.id }
            if (idx >= 0) current[idx] = preset else current.add(0, preset)
            p[Keys.PRESETS_JSON] = encodePresets(current)
        }
    }

    suspend fun deletePreset(presetId: String) {
        context.launcherDataStore.edit { p ->
            val current = decodePresets(p[Keys.PRESETS_JSON]).ifEmpty { DefaultPresets.all }.toMutableList()
            if (current.size <= 1) return@edit
            current.removeAll { it.id == presetId }
            p[Keys.PRESETS_JSON] = encodePresets(current)
            if (p[Keys.ACTIVE_PRESET_ID] == presetId) {
                p[Keys.ACTIVE_PRESET_ID] = current.first().id
            }
        }
    }

    suspend fun setCarSettingsPackage(packageName: String) {
        context.launcherDataStore.edit { it[Keys.CAR_SETTINGS_PKG] = packageName }
    }

    suspend fun toggleHomePinned(packageName: String) {
        context.launcherDataStore.edit { p ->
            val current = decodeList(p[Keys.HOME_PINNED]).toMutableList()
            if (current.contains(packageName)) current.remove(packageName)
            else if (current.size < 8) current.add(packageName)
            else {
                current.removeAt(0)
                current.add(packageName)
            }
            p[Keys.HOME_PINNED] = encodeList(current)
        }
    }

    suspend fun toggleDockPinned(packageName: String) {
        context.launcherDataStore.edit { p ->
            val current = decodeList(p[Keys.DOCK_PINNED]).toMutableList()
            if (current.contains(packageName)) current.remove(packageName)
            else if (current.size < 4) current.add(packageName)
            else {
                current.removeAt(0)
                current.add(packageName)
            }
            p[Keys.DOCK_PINNED] = encodeList(current)
        }
    }

    suspend fun setPreferredNavPackage(packageName: String) {
        context.launcherDataStore.edit { it[Keys.PREFERRED_NAV] = packageName }
    }

    suspend fun setPreferredMusicPackage(packageName: String) {
        context.launcherDataStore.edit { it[Keys.PREFERRED_MUSIC] = packageName }
    }

    private fun encodeList(list: List<String>): String =
        list.filter { it.isNotBlank() }.distinct().joinToString("|")

    private fun decodeList(raw: String?): List<String> =
        if (raw.isNullOrBlank()) emptyList() else raw.split("|").filter { it.isNotBlank() }

    private fun encodeCounts(map: Map<String, Int>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    private fun decodeCounts(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { key -> put(key, obj.optInt(key, 0)) }
            }
        }.getOrDefault(emptyMap())
    }

    private fun encodePresets(list: List<CarSettingPreset>): String {
        val arr = JSONArray()
        list.forEach { pr ->
            arr.put(
                JSONObject().apply {
                    put("id", pr.id)
                    put("name", pr.name)
                    put("tag", pr.tag)
                    put("autoLockOnDrive", pr.autoLockOnDrive)
                    put("lockSoundEnabled", pr.lockSoundEnabled)
                    put("pedestrianSoundMode", pr.pedestrianSoundMode.key)
                    put("carFinderMode", pr.carFinderMode.key)
                    put("carFinderDurationSec", pr.carFinderDurationSec)
                    put("wirelessChargingEnabled", pr.wirelessChargingEnabled)
                    put("fcwEnabled", pr.fcwEnabled)
                    put("fcwSensitivity", pr.fcwSensitivity.key)
                    put("ldwEnabled", pr.ldwEnabled)
                    put("fvsaEnabled", pr.fvsaEnabled)
                    put("hbaEnabled", pr.hbaEnabled)
                    put("aebEnabled", pr.aebEnabled)
                    put("accentTheme", pr.accentTheme.key)
                    put("darkTheme", pr.darkTheme)
                    put("screenDimPercent", pr.screenDimPercent)
                    put("speedWarningKmh", pr.speedWarningKmh)
                    put("mediaVolumePercent", pr.mediaVolumePercent)
                    put("isPinnedOnHome", pr.isPinnedOnHome)
                }
            )
        }
        return arr.toString()
    }

    private fun decodePresets(raw: String?): List<CarSettingPreset> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        CarSettingPreset(
                            id = o.optString("id", "preset_$i"),
                            name = o.optString("name", "Preset"),
                            tag = o.optString("tag", "CUSTOM"),
                            autoLockOnDrive = o.optBoolean("autoLockOnDrive", true),
                            lockSoundEnabled = o.optBoolean("lockSoundEnabled", true),
                            pedestrianSoundMode = PedestrianSoundMode.fromKey(o.optString("pedestrianSoundMode")),
                            carFinderMode = CarFinderMode.fromKey(o.optString("carFinderMode")),
                            carFinderDurationSec = o.optInt("carFinderDurationSec", 5),
                            wirelessChargingEnabled = o.optBoolean("wirelessChargingEnabled", false),
                            fcwEnabled = o.optBoolean("fcwEnabled", true),
                            fcwSensitivity = FcwSensitivity.fromKey(o.optString("fcwSensitivity")),
                            ldwEnabled = o.optBoolean("ldwEnabled", false),
                            fvsaEnabled = o.optBoolean("fvsaEnabled", true),
                            hbaEnabled = o.optBoolean("hbaEnabled", true),
                            aebEnabled = o.optBoolean("aebEnabled", false),
                            accentTheme = AccentTheme.fromKey(o.optString("accentTheme")),
                            darkTheme = o.optBoolean("darkTheme", true),
                            screenDimPercent = o.optInt("screenDimPercent", 100).coerceIn(20, 100),
                            speedWarningKmh = o.optInt("speedWarningKmh", 120).coerceIn(60, 180),
                            mediaVolumePercent = o.optInt("mediaVolumePercent", -1).coerceIn(-1, 100),
                            isPinnedOnHome = o.optBoolean("isPinnedOnHome", true),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodePlaces(list: List<FavoritePlace>): String {
        val arr = JSONArray()
        list.forEach { pl ->
            arr.put(
                JSONObject().apply {
                    put("type", pl.type.key)
                    put("label", pl.label)
                    if (pl.lat != null) put("lat", pl.lat)
                    if (pl.lon != null) put("lon", pl.lon)
                }
            )
        }
        return arr.toString()
    }

    private fun decodePlaces(raw: String?): List<FavoritePlace> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val lat = if (o.has("lat") && !o.isNull("lat")) o.optDouble("lat", Double.NaN).takeIf { !it.isNaN() } else null
                    val lon = if (o.has("lon") && !o.isNull("lon")) o.optDouble("lon", Double.NaN).takeIf { !it.isNaN() } else null
                    val type = FavoritePlaceType.fromKey(o.optString("type"))
                    add(
                        FavoritePlace(
                            type = type,
                            label = o.optString("label", type.defaultTh),
                            lat = lat,
                            lon = lon,
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
