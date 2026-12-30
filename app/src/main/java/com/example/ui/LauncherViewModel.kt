package com.example.ui

import android.app.Application
import android.content.Intent
import android.location.Geocoder
import android.net.Uri
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccentTheme
import com.example.data.AppEntry
import com.example.data.AppLanguage
import com.example.data.BackdropStyle
import com.example.data.CarSettingPreset
import com.example.data.ChargerFinderState
import com.example.data.ChargingStationRepository
import com.example.data.CockpitScreen
import com.example.data.DriveEfficiencyMode
import com.example.data.FavoritePlace
import com.example.data.GpsState
import com.example.data.InstalledAppsRepository
import com.example.data.LauncherPrefs
import com.example.data.LauncherPreferencesRepository
import com.example.data.NewsFeedState
import com.example.data.NewsRepository
import com.example.data.Obd2Manager
import com.example.data.ObdState
import com.example.data.PairedBtDevice
import com.example.data.SolarCalculator
import com.example.data.SystemStatus
import com.example.data.TelemetryState
import com.example.data.VehicleTelemetryManager
import com.example.data.WeatherRepository
import com.example.data.WeatherState
import com.example.service.MacroUiState
import com.example.service.NetaSettingsMacroService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = LauncherPreferencesRepository(application)
    private val appsRepo = InstalledAppsRepository(application)
    private val telemetryManager = VehicleTelemetryManager(application)
    private val weatherRepo = WeatherRepository()
    private val chargerRepo = ChargingStationRepository()
    private val newsRepo = NewsRepository()
    private val obd2Manager = Obd2Manager(application)

    val prefs: StateFlow<LauncherPrefs> = prefsRepo.prefsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = LauncherPrefs(),
    )

    val telemetry: StateFlow<TelemetryState> = telemetryManager.telemetry
    val systemStatus: StateFlow<SystemStatus> = telemetryManager.systemStatus

    private val _installedApps = MutableStateFlow<List<AppEntry>>(emptyList())
    val installedApps: StateFlow<List<AppEntry>> = _installedApps.asStateFlow()

    private val _isLoadingApps = MutableStateFlow(true)
    val isLoadingApps: StateFlow<Boolean> = _isLoadingApps.asStateFlow()

    private val _weatherState = MutableStateFlow<WeatherState>(WeatherState.WaitingForGps)
    val weatherState: StateFlow<WeatherState> = _weatherState.asStateFlow()

    private val _chargerState = MutableStateFlow<ChargerFinderState>(ChargerFinderState.Idle)
    val chargerState: StateFlow<ChargerFinderState> = _chargerState.asStateFlow()

    private val _showChargerSheet = MutableStateFlow(false)
    val showChargerSheet: StateFlow<Boolean> = _showChargerSheet.asStateFlow()

    private val _currentScreen = MutableStateFlow(CockpitScreen.HOME)
    val currentScreen: StateFlow<CockpitScreen> = _currentScreen.asStateFlow()

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _appliedPresetSheet = MutableStateFlow<CarSettingPreset?>(null)
    val appliedPresetSheet: StateFlow<CarSettingPreset?> = _appliedPresetSheet.asStateFlow()

    private val _isAccessibilityEnabled = MutableStateFlow(
        NetaSettingsMacroService.isAccessibilityEnabled(application)
    )
    val isAccessibilityEnabled: StateFlow<Boolean> = _isAccessibilityEnabled.asStateFlow()

    val macroUiState: StateFlow<MacroUiState> = NetaSettingsMacroService.uiState

    val obdState: StateFlow<ObdState> = obd2Manager.state
    val pairedBtDevices: StateFlow<List<PairedBtDevice>> = obd2Manager.pairedDevices

    private val _showChargeCalcSheet = MutableStateFlow(false)
    val showChargeCalcSheet: StateFlow<Boolean> = _showChargeCalcSheet.asStateFlow()

    private val _showObdSheet = MutableStateFlow(false)
    val showObdSheet: StateFlow<Boolean> = _showObdSheet.asStateFlow()

    private val _editingPlace = MutableStateFlow<FavoritePlace?>(null)
    val editingPlace: StateFlow<FavoritePlace?> = _editingPlace.asStateFlow()

    private val _newsState = MutableStateFlow<NewsFeedState>(NewsFeedState.Loading)
    val newsState: StateFlow<NewsFeedState> = _newsState.asStateFlow()

    private val _showNewsSheet = MutableStateFlow(false)
    val showNewsSheet: StateFlow<Boolean> = _showNewsSheet.asStateFlow()

    private var lastNewsLang: AppLanguage? = null
    private var lastNewsFetchMs: Long = 0L

    private var lastWeatherLat: Double? = null
    private var lastWeatherLon: Double? = null
    private var lastWeatherFetchMs: Long = 0L
    private var lastGeocodeLat: Double? = null
    private var lastGeocodeLon: Double? = null

    init {
        telemetryManager.startMonitoring()
        refreshInstalledApps()
        startClockAndStatusTicker()
        observeGpsForWeatherAndAddress()
        observeLanguageForNews()
    }

    override fun onCleared() {
        telemetryManager.stopMonitoring()
        obd2Manager.release()
        super.onCleared()
    }

    fun navigateTo(screen: CockpitScreen) {
        _currentScreen.value = screen
    }

    fun onLocationPermissionResult(granted: Boolean) {
        if (granted) telemetryManager.startGpsIfPermitted() else telemetryManager.refreshGpsStatus()
    }

    fun onResumeRefresh() {
        telemetryManager.refreshGpsStatus()
        telemetryManager.refreshSystemStatus()
        _isAccessibilityEnabled.value = NetaSettingsMacroService.isAccessibilityEnabled(getApplication())
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            _isLoadingApps.value = true
            val loaded = appsRepo.loadLaunchableApps()
            _installedApps.value = loaded
            val currentPrefs = prefsRepo.prefsFlow.first()
            if (!currentPrefs.hasInitializedDefaults && loaded.isNotEmpty()) {
                val defaults = appsRepo.pickSmartDefaults(loaded)
                prefsRepo.initializeDefaultsIfNeeded(
                    homeDefaults = defaults.homePinned,
                    dockDefaults = defaults.dockPinned,
                    navDefault = defaults.navPackage,
                    musicDefault = defaults.musicPackage,
                )
            }
            _isLoadingApps.value = false
        }
    }

    private fun startClockAndStatusTicker() {
        viewModelScope.launch {
            var tick = 0
            while (true) {
                _nowMillis.value = System.currentTimeMillis()
                tick++
                if (tick % 3 == 0) telemetryManager.refreshSystemStatus()
                if (tick % 60 == 1) syncAutoDayNightIfEnabled()
                if (tick % 1800 == 0) refreshNews(force = false)
                delay(1000L)
            }
        }
    }

    private fun observeLanguageForNews() {
        viewModelScope.launch {
            prefs
                .map { it.language }
                .distinctUntilChanged()
                .collect { lang ->
                    refreshNews(force = true, languageOverride = lang)
                }
        }
    }

    fun refreshNews(force: Boolean = true, languageOverride: AppLanguage? = null) {
        val lang = languageOverride ?: prefs.value.language
        if (!force && _newsState.value is NewsFeedState.Loading) return
        lastNewsLang = lang
        lastNewsFetchMs = System.currentTimeMillis()
        viewModelScope.launch {
            _newsState.value = NewsFeedState.Loading
            val result = newsRepo.fetchHeadlines(lang, maxItems = 12)
            if (lastNewsLang == lang) {
                _newsState.value = result
            }
        }
    }

    fun openNewsSheet() { _showNewsSheet.value = true }
    fun dismissNewsSheet() { _showNewsSheet.value = false }

    fun openNewsUrl(url: String) {
        val clean = url.trim()
        if (!clean.startsWith("https://") && !clean.startsWith("http://")) return
        val ok = runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(clean)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            getApplication<Application>().startActivity(intent)
        }.isSuccess
        if (!ok) {
            showToast(
                if (prefs.value.language == AppLanguage.TH) "ไม่พบเบราว์เซอร์สำหรับเปิดลิงก์ข่าว"
                else "No browser found to open article"
            )
        }
    }

    private fun syncAutoDayNightIfEnabled() {
        val currentPrefs = prefs.value
        if (!currentPrefs.autoDayNightBySun) return
        val t = telemetry.value
        val sched = SolarCalculator.compute(
            latitude = t.latitude ?: 13.7563,
            longitude = t.longitude ?: 100.5018,
            nowMillis = System.currentTimeMillis(),
        )
        val shouldBeDark = !sched.isDaylight
        if (currentPrefs.darkTheme != shouldBeDark) {
            viewModelScope.launch { prefsRepo.setDarkTheme(shouldBeDark) }
        }
    }

    fun getSunScheduleText(): String {
        val t = telemetry.value
        val sched = SolarCalculator.compute(
            latitude = t.latitude ?: 13.7563,
            longitude = t.longitude ?: 100.5018,
            nowMillis = _nowMillis.value,
        )
        val rise = SolarCalculator.formatMinutes(sched.sunriseMinutesOfDay)
        val set = SolarCalculator.formatMinutes(sched.sunsetMinutesOfDay)
        return if (prefs.value.language == AppLanguage.TH) "ขึ้น $rise · ตก $set" else "Rise $rise · Set $set"
    }

    private fun observeGpsForWeatherAndAddress() {
        viewModelScope.launch {
            telemetry.collect { t ->
                val lat = t.latitude
                val lon = t.longitude
                if (t.gpsState == GpsState.ACTIVE && lat != null && lon != null) {
                    val now = System.currentTimeMillis()
                    val movedWeather = lastWeatherLat == null || lastWeatherLon == null ||
                        abs(lat - lastWeatherLat!!) > 0.03 || abs(lon - lastWeatherLon!!) > 0.03
                    if (movedWeather || (now - lastWeatherFetchMs > 15 * 60 * 1000L)) {
                        fetchWeather(lat, lon)
                    }

                    val movedGeo = lastGeocodeLat == null || lastGeocodeLon == null ||
                        abs(lat - lastGeocodeLat!!) > 0.002 || abs(lon - lastGeocodeLon!!) > 0.002
                    if (movedGeo) {
                        resolveAddress(lat, lon)
                    }
                }
            }
        }
    }

    private fun resolveAddress(lat: Double, lon: Double) {
        lastGeocodeLat = lat
        lastGeocodeLon = lon
        viewModelScope.launch {
            val address = withContext(Dispatchers.IO) {
                runCatching {
                    val locale = if (prefs.value.language == AppLanguage.TH) {
                        Locale.forLanguageTag("th-TH")
                    } else Locale.US
                    val geocoder = Geocoder(getApplication(), locale)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        null // Use fallback getFromLocation safely via legacy path below inside catch
                    } else {
                        @Suppress("DEPRECATION")
                        val list = geocoder.getFromLocation(lat, lon, 1)
                        formatAddress(list?.firstOrNull())
                    }
                }.getOrNull()
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                runCatching {
                    val locale = if (prefs.value.language == AppLanguage.TH) {
                        Locale.forLanguageTag("th-TH")
                    } else Locale.US
                    val geocoder = Geocoder(getApplication(), locale)
                    geocoder.getFromLocation(lat, lon, 1) { list ->
                        val text = formatAddress(list.firstOrNull())
                        if (text.isNotBlank()) telemetryManager.updateAddressText(text)
                    }
                }
            } else if (!address.isNullOrBlank()) {
                telemetryManager.updateAddressText(address)
            }
        }
    }

    private fun formatAddress(addr: android.location.Address?): String {
        if (addr == null) return ""
        return listOfNotNull(
            addr.thoroughfare?.takeIf { it.isNotBlank() },
            addr.subLocality?.takeIf { it.isNotBlank() },
            addr.locality?.takeIf { it.isNotBlank() },
            addr.adminArea?.takeIf { it.isNotBlank() },
        ).distinct().take(3).joinToString(" · ")
    }

    fun retryWeather() {
        val lat = telemetry.value.latitude
        val lon = telemetry.value.longitude
        if (lat != null && lon != null) fetchWeather(lat, lon, force = true)
    }

    private fun fetchWeather(lat: Double, lon: Double, force: Boolean = false) {
        if (!force && _weatherState.value is WeatherState.Loading) return
        viewModelScope.launch {
            _weatherState.value = WeatherState.Loading
            lastWeatherLat = lat
            lastWeatherLon = lon
            lastWeatherFetchMs = System.currentTimeMillis()
            _weatherState.value = weatherRepo.fetchCurrentWeather(lat, lon)
        }
    }

    // Nearby EV Charging Station Finder
    fun openChargerFinder() {
        _showChargerSheet.value = true
        val lat = telemetry.value.latitude
        val lon = telemetry.value.longitude
        if (lat != null && lon != null) {
            fetchChargers(lat, lon)
        } else {
            _chargerState.value = ChargerFinderState.Idle
        }
    }

    fun refreshChargers() {
        val lat = telemetry.value.latitude
        val lon = telemetry.value.longitude
        if (lat != null && lon != null) fetchChargers(lat, lon)
    }

    fun dismissChargerSheet() {
        _showChargerSheet.value = false
    }

    private fun fetchChargers(lat: Double, lon: Double) {
        viewModelScope.launch {
            _chargerState.value = ChargerFinderState.Loading
            _chargerState.value = chargerRepo.findNearbyChargers(lat, lon, radiusMeters = 15000)
        }
    }

    fun navigateToStationInHereWeGo(lat: Double, lon: Double, name: String) {
        val ok = appsRepo.launchGeoInHereWeGo(
            lat = lat,
            lon = lon,
            query = name,
            fallbackNavPackage = prefs.value.preferredNavPackage,
        )
        if (!ok) showToast(if (prefs.value.language == AppLanguage.TH) "ไม่สามารถเปิดแอปนำทางได้" else "Cannot open map app")
    }

    fun searchChargersInHereWeGo() {
        val t = telemetry.value
        val ok = appsRepo.launchGeoInHereWeGo(
            lat = t.latitude,
            lon = t.longitude,
            query = "EV charging station",
            fallbackNavPackage = prefs.value.preferredNavPackage,
        )
        if (!ok) showToast(if (prefs.value.language == AppLanguage.TH) "ไม่สามารถเปิด HERE WeGo ได้" else "Cannot open HERE WeGo")
    }

    fun launchPreferredNav() {
        val t = telemetry.value
        val ok = appsRepo.launchGeoInHereWeGo(
            lat = t.latitude,
            lon = t.longitude,
            query = null,
            fallbackNavPackage = prefs.value.preferredNavPackage,
        )
        if (ok) {
            viewModelScope.launch { prefsRepo.recordAppLaunch(prefs.value.preferredNavPackage) }
        } else {
            navigateTo(CockpitScreen.APPS)
            showToast(if (prefs.value.language == AppLanguage.TH) "ไม่พบ HERE WeGo กรุณาเลือกแอปนำทาง" else "Choose a navigation app")
        }
    }

    // EV Battery & Range Calculator
    fun setCarBatteryPercent(percent: Int) = viewModelScope.launch {
        prefsRepo.setCarBatteryPercent(percent)
    }

    fun stepCarBattery(delta: Int) = viewModelScope.launch {
        val next = (prefs.value.carBatteryPercent + delta).coerceIn(1, 100)
        prefsRepo.setCarBatteryPercent(next)
    }

    fun setFullChargeRangeKm(km: Int) = viewModelScope.launch {
        prefsRepo.setFullChargeRangeKm(km)
    }

    fun setDriveEfficiencyMode(mode: DriveEfficiencyMode) = viewModelScope.launch {
        prefsRepo.setDriveEfficiencyMode(mode)
    }

    // EV Charge Time & Cost Calculator
    fun openChargeCalcSheet() { _showChargeCalcSheet.value = true }
    fun dismissChargeCalcSheet() { _showChargeCalcSheet.value = false }
    fun saveChargeCalculator(targetPct: Int, powerKw: Float, rateThb: Float) = viewModelScope.launch {
        prefsRepo.setChargeCalculator(targetPct, powerKw, rateThb)
    }

    // Auto Day/Night by Sunrise/Sunset
    fun setAutoDayNightBySun(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setAutoDayNightBySun(enabled)
        if (enabled) syncAutoDayNightIfEnabled()
    }

    // Favorite Places -> HERE WeGo
    fun openEditPlace(place: FavoritePlace) { _editingPlace.value = place }
    fun dismissEditPlace() { _editingPlace.value = null }
    fun saveFavoritePlace(place: FavoritePlace) = viewModelScope.launch {
        prefsRepo.saveFavoritePlace(place)
        val th = prefs.value.language == AppLanguage.TH
        showToast(if (th) "บันทึก \"${place.label}\" แล้ว" else "Saved \"${place.label}\"")
    }

    fun navigateToFavoritePlace(place: FavoritePlace) {
        if (!place.hasCoords) {
            _editingPlace.value = place
            return
        }
        val ok = appsRepo.launchGeoInHereWeGo(
            lat = place.lat,
            lon = place.lon,
            query = place.label,
            fallbackNavPackage = prefs.value.preferredNavPackage,
        )
        if (!ok) showToast(if (prefs.value.language == AppLanguage.TH) "ไม่สามารถเปิด HERE WeGo ได้" else "Cannot open HERE WeGo")
    }

    // Real Bluetooth OBD2 (ELM327)
    fun openObdSheet() {
        obd2Manager.refreshPairedDevices()
        _showObdSheet.value = true
    }

    fun dismissObdSheet() { _showObdSheet.value = false }
    fun refreshObdDevices() = obd2Manager.refreshPairedDevices()
    fun connectObd(device: PairedBtDevice) {
        obd2Manager.connect(device.address, device.name)
        viewModelScope.launch { prefsRepo.setLastObdDevice(device.address, device.name) }
    }

    fun disconnectObd() = obd2Manager.disconnect()

    // One-Tap Car Settings Preset execution (both ตั้งค่ารถ + ช่วยขับขี่)
    fun applyCarPreset(preset: CarSettingPreset, openChecklist: Boolean = true) {
        viewModelScope.launch {
            prefsRepo.applyPreset(preset)
            if (preset.mediaVolumePercent in 0..100) {
                val maxVol = systemStatus.value.volumeMax.coerceAtLeast(1)
                val target = ((preset.mediaVolumePercent / 100f) * maxVol).roundToInt()
                telemetryManager.setMediaVolume(target)
            }
            val macroReady = NetaSettingsMacroService.isAccessibilityEnabled(getApplication())
            _isAccessibilityEnabled.value = macroReady
            val th = prefs.value.language == AppLanguage.TH
            if (macroReady && !openChecklist) {
                NetaSettingsMacroService.startMacro(preset)
                showToast(
                    if (th) "กำลังกดตั้งค่าทั้ง 2 หน้า (${preset.name}) อัตโนมัติ..."
                    else "Auto-applying \"${preset.name}\" across both tabs..."
                )
                openCarSettings()
            } else if (macroReady) {
                NetaSettingsMacroService.startMacro(preset)
                showToast(
                    if (th) "เริ่มทำงาน 1-TAP: กำลังเปิดหน้าตั้งค่ารถ Neta..."
                    else "1-TAP started: Opening Neta Car Settings..."
                )
                openCarSettings()
            } else {
                _appliedPresetSheet.value = preset
            }
        }
    }

    fun openChecklistForPreset(preset: CarSettingPreset) {
        _appliedPresetSheet.value = preset
    }

    fun openAccessibilitySettings() = appsRepo.openAccessibilitySettings()

    fun dismissAppliedPresetSheet() { _appliedPresetSheet.value = null }

    fun upsertPreset(preset: CarSettingPreset) {
        viewModelScope.launch {
            prefsRepo.upsertPreset(preset)
            val th = prefs.value.language == AppLanguage.TH
            showToast(if (th) "บันทึกพรีเซ็ต \"${preset.name}\" แล้ว" else "Saved \"${preset.name}\"")
        }
    }

    fun deletePreset(presetId: String) = viewModelScope.launch { prefsRepo.deletePreset(presetId) }

    fun setCarSettingsPackage(packageName: String) {
        viewModelScope.launch {
            prefsRepo.setCarSettingsPackage(packageName)
            val th = prefs.value.language == AppLanguage.TH
            showToast(if (th) "ตั้งแอปตั้งค่ารถแล้ว" else "Car settings app updated")
        }
    }

    fun openCarSettings() {
        val pkg = prefs.value.carSettingsPackage
        if (pkg.isNotBlank() && appsRepo.launchApp(pkg)) return
        val oemCandidate = _installedApps.value.firstOrNull { app ->
            val p = app.packageName.lowercase()
            val l = app.label.lowercase()
            p.contains("hozon") || p.contains("neta") || p.contains("carsetting") ||
                p.contains("vehicle") || l.contains("ตั้งค่ารถ") || l.contains("car setting")
        }
        if (oemCandidate != null && appsRepo.launchApp(oemCandidate.packageName)) return
        appsRepo.openSystemSettings()
    }

    fun launchApp(packageName: String) {
        val ok = appsRepo.launchApp(packageName)
        if (ok) {
            viewModelScope.launch { prefsRepo.recordAppLaunch(packageName) }
        } else {
            showToast(if (prefs.value.language == AppLanguage.TH) "ไม่สามารถเปิดแอปได้" else "Cannot launch app")
        }
    }

    fun launchPreferredMusic() {
        val pkg = prefs.value.preferredMusicPackage
        if (pkg.isNotBlank() && appsRepo.launchApp(pkg)) {
            viewModelScope.launch { prefsRepo.recordAppLaunch(pkg) }
            return
        }
        val fallback = _installedApps.value.firstOrNull {
            it.packageName.contains("spotify", ignoreCase = true) ||
                it.packageName.contains("music", ignoreCase = true) ||
                it.packageName.contains("youtube", ignoreCase = true)
        }
        if (fallback != null && appsRepo.launchApp(fallback.packageName)) {
            viewModelScope.launch { prefsRepo.recordAppLaunch(fallback.packageName) }
            return
        }
        navigateTo(CockpitScreen.APPS)
        showToast(if (prefs.value.language == AppLanguage.TH) "กรุณาเลือกแอปเพลง" else "Choose a music app")
    }

    fun launchVoiceAssistant() {
        if (!appsRepo.openVoiceAssistant()) {
            showToast(
                if (prefs.value.language == AppLanguage.TH) "ไม่พบบริการสั่งงานเสียงบนอุปกรณ์"
                else "Voice assistant unavailable on this device"
            )
        }
    }

    fun openAppInfo(packageName: String) = appsRepo.openAppInfo(packageName)
    fun openSystemSettings() = appsRepo.openSystemSettings()
    fun openLocationSettings() = appsRepo.openLocationSettings()
    fun openHomeLauncherPicker() = appsRepo.openHomeLauncherPicker()

    fun resetTrip() = telemetryManager.resetTrip()
    fun setMediaVolume(value: Int) = telemetryManager.setMediaVolume(value)
    fun toggleMute() = telemetryManager.toggleMute()
    fun mediaPlayPause() = telemetryManager.mediaPlayPause()
    fun mediaNext() = telemetryManager.mediaNext()
    fun mediaPrevious() = telemetryManager.mediaPrevious()

    fun setVehicleProfile(name: String, sublabel: String) = viewModelScope.launch {
        prefsRepo.setVehicleProfile(name, sublabel)
    }

    fun setAccentTheme(theme: AccentTheme) = viewModelScope.launch { prefsRepo.setAccentTheme(theme) }
    fun setDarkTheme(isDark: Boolean) = viewModelScope.launch { prefsRepo.setDarkTheme(isDark) }
    fun setBackdropStyle(style: BackdropStyle) = viewModelScope.launch { prefsRepo.setBackdropStyle(style) }
    fun setLanguage(language: AppLanguage) = viewModelScope.launch { prefsRepo.setLanguage(language) }
    fun setUse24HourClock(use24h: Boolean) = viewModelScope.launch { prefsRepo.setUse24HourClock(use24h) }
    fun setSpeedWarningKmh(kmh: Int) = viewModelScope.launch { prefsRepo.setSpeedWarningKmh(kmh) }
    fun setScreenDimLevel(level: Float) = viewModelScope.launch { prefsRepo.setScreenDimLevel(level) }

    fun toggleNightDimQuick() = viewModelScope.launch {
        val target = if (prefs.value.screenDimLevel < 0.7f) 1.0f else 0.35f
        prefsRepo.setScreenDimLevel(target)
    }

    fun toggleHudMirrored() = viewModelScope.launch { prefsRepo.setHudMirrored(!prefs.value.hudMirrored) }
    fun toggleHomePinned(packageName: String) = viewModelScope.launch { prefsRepo.toggleHomePinned(packageName) }
    fun toggleDockPinned(packageName: String) = viewModelScope.launch { prefsRepo.toggleDockPinned(packageName) }

    fun setPreferredNavPackage(packageName: String) = viewModelScope.launch {
        prefsRepo.setPreferredNavPackage(packageName)
        showToast(if (prefs.value.language == AppLanguage.TH) "ตั้งเป็นแอปนำทางแล้ว" else "Navigation app updated")
    }

    fun setPreferredMusicPackage(packageName: String) = viewModelScope.launch {
        prefsRepo.setPreferredMusicPackage(packageName)
        showToast(if (prefs.value.language == AppLanguage.TH) "ตั้งเป็นแอปเพลงแล้ว" else "Music app updated")
    }

    fun consumeToast() = _toastMessage.update { null }
    private fun showToast(msg: String) { _toastMessage.value = msg }
}
