package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppEntry
import com.example.data.CockpitScreen
import com.example.data.CockpitStrings
import com.example.data.GpsState
import com.example.ui.LauncherViewModel
import com.example.ui.components.ChargeCalculatorSheet
import com.example.ui.components.CockpitBackdrop
import com.example.ui.components.CockpitTopStatusBar
import com.example.ui.components.FavoritePlaceSheet
import com.example.ui.components.NearbyChargersSheet
import com.example.ui.components.NewsReaderSheet
import com.example.ui.components.Obd2ConnectionSheet
import com.example.ui.components.QuickDockBar
import com.example.ui.screens.AppActionSheetContent
import com.example.ui.screens.AppDrawerScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.HudScreen
import com.example.ui.screens.PresetApplyChecklistSheet
import com.example.ui.screens.PresetsScreen
import com.example.ui.screens.RelaxModeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.LocalCockpitPalette
import com.example.ui.theme.NetaLauncherTheme

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val prefs by viewModel.prefs.collectAsStateWithLifecycle()

            LaunchedEffect(prefs.screenDimLevel) {
                val lp = window.attributes
                lp.screenBrightness = if (prefs.screenDimLevel >= 0.99f) {
                    WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                } else {
                    prefs.screenDimLevel.coerceIn(0.15f, 1.0f)
                }
                window.attributes = lp
            }

            LaunchedEffect(prefs.darkTheme) {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !prefs.darkTheme
                controller.isAppearanceLightNavigationBars = !prefs.darkTheme
            }

            NetaLauncherTheme(
                darkTheme = prefs.darkTheme,
                accentTheme = prefs.accentTheme,
            ) {
                NetaLauncherRoot(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResumeRefresh()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NetaLauncherRoot(viewModel: LauncherViewModel) {
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val systemStatus by viewModel.systemStatus.collectAsStateWithLifecycle()
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val isLoadingApps by viewModel.isLoadingApps.collectAsStateWithLifecycle()
    val weatherState by viewModel.weatherState.collectAsStateWithLifecycle()
    val chargerState by viewModel.chargerState.collectAsStateWithLifecycle()
    val showChargerSheet by viewModel.showChargerSheet.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val appliedPresetSheet by viewModel.appliedPresetSheet.collectAsStateWithLifecycle()
    val isAccessibilityEnabled by viewModel.isAccessibilityEnabled.collectAsStateWithLifecycle()
    val obdState by viewModel.obdState.collectAsStateWithLifecycle()
    val newsState by viewModel.newsState.collectAsStateWithLifecycle()
    val showNewsSheet by viewModel.showNewsSheet.collectAsStateWithLifecycle()
    val pairedBtDevices by viewModel.pairedBtDevices.collectAsStateWithLifecycle()
    val showChargeCalcSheet by viewModel.showChargeCalcSheet.collectAsStateWithLifecycle()
    val showObdSheet by viewModel.showObdSheet.collectAsStateWithLifecycle()
    val editingPlace by viewModel.editingPlace.collectAsStateWithLifecycle()

    val strings = remember(prefs.language) { CockpitStrings(prefs.language) }
    val palette = LocalCockpitPalette.current
    val snackbarHostState = remember { SnackbarHostState() }
    var homeLongPressedApp by remember { mutableStateOf<AppEntry?>(null) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        viewModel.onLocationPermissionResult(granted)
    }

    val btPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        viewModel.refreshObdDevices()
    }

    val handleGpsAction = {
        when (telemetry.gpsState) {
            GpsState.NO_PERMISSION -> locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                )
            )
            GpsState.PROVIDER_DISABLED -> viewModel.openLocationSettings()
            else -> viewModel.navigateTo(CockpitScreen.HUD)
        }
    }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeToast()
        }
    }

    BackHandler(enabled = currentScreen != CockpitScreen.HOME) {
        viewModel.navigateTo(CockpitScreen.HOME)
    }

    val appsByPkg by remember(installedApps) {
        derivedStateOf { installedApps.associateBy { it.packageName } }
    }
    val frequentApps by remember(prefs.homePinnedPackages, prefs.appLaunchCounts, installedApps, appsByPkg) {
        derivedStateOf {
            val mostUsed = prefs.appLaunchCounts.entries
                .sortedByDescending { it.value }
                .mapNotNull { appsByPkg[it.key] }
            val pinned = prefs.homePinnedPackages.mapNotNull { appsByPkg[it] }
            (mostUsed + pinned + installedApps)
                .distinctBy { it.packageName }
                .take(8)
        }
    }
    val dockApps by remember(prefs.dockPinnedPackages, appsByPkg) {
        derivedStateOf { prefs.dockPinnedPackages.mapNotNull { appsByPkg[it] } }
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            CockpitBackdrop(backdropStyle = prefs.backdropStyle)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars),
            ) {
                if (currentScreen == CockpitScreen.HOME) {
                    CockpitTopStatusBar(
                        gpsState = telemetry.gpsState,
                        systemStatus = systemStatus,
                        isDimmed = prefs.screenDimLevel < 0.7f,
                        strings = strings,
                        onToggleDim = viewModel::toggleNightDimQuick,
                        onOpenPresets = { viewModel.navigateTo(CockpitScreen.PRESETS) },
                        onOpenRelax = { viewModel.navigateTo(CockpitScreen.RELAX) },
                        onOpenHud = { viewModel.navigateTo(CockpitScreen.HUD) },
                        onOpenSettings = { viewModel.navigateTo(CockpitScreen.SETTINGS) },
                        onTapGps = handleGpsAction,
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {
                            (fadeIn(spring(stiffness = Spring.StiffnessMedium)) +
                                slideInVertically { it / 16 }) togetherWith
                                (fadeOut(spring(stiffness = Spring.StiffnessMedium)) +
                                    slideOutVertically { -it / 24 })
                        },
                        label = "cockpit_screen_transition",
                    ) { screen ->
                        when (screen) {
                            CockpitScreen.HOME -> HomeDashboardScreen(
                                nowMillis = nowMillis,
                                prefs = prefs,
                                telemetry = telemetry,
                                systemStatus = systemStatus,
                                weatherState = weatherState,
                                obdState = obdState,
                                newsState = newsState,
                                frequentApps = frequentApps,
                                strings = strings,
                                onRequestGps = handleGpsAction,
                                onRetryWeather = viewModel::retryWeather,
                                onOpenApps = { viewModel.navigateTo(CockpitScreen.APPS) },
                                onOpenPresets = { viewModel.navigateTo(CockpitScreen.PRESETS) },
                                onApplyPreset = { preset -> viewModel.applyCarPreset(preset, openChecklist = false) },
                                onViewPresetChecklist = viewModel::openChecklistForPreset,
                                isAccessibilityEnabled = isAccessibilityEnabled,
                                onOpenHereWeGo = viewModel::launchPreferredNav,
                                onFindChargers = viewModel::openChargerFinder,
                                onClickFavoritePlace = viewModel::navigateToFavoritePlace,
                                onEditFavoritePlace = viewModel::openEditPlace,
                                onSetBatteryPct = viewModel::setCarBatteryPercent,
                                onStepBattery = viewModel::stepCarBattery,
                                onSelectEfficiency = viewModel::setDriveEfficiencyMode,
                                onOpenChargeCalc = viewModel::openChargeCalcSheet,
                                onOpenObdSheet = viewModel::openObdSheet,
                                onRefreshNews = { viewModel.refreshNews(force = true) },
                                onOpenNewsSheet = viewModel::openNewsSheet,
                                onOpenNewsUrl = viewModel::openNewsUrl,
                                onOpenMusicApp = viewModel::launchPreferredMusic,
                                onMediaPrev = viewModel::mediaPrevious,
                                onMediaPlayPause = viewModel::mediaPlayPause,
                                onMediaNext = viewModel::mediaNext,
                                onMediaMute = viewModel::toggleMute,
                                onMediaVolume = viewModel::setMediaVolume,
                                onLaunchApp = viewModel::launchApp,
                                onLongPressApp = { homeLongPressedApp = it },
                            )

                            CockpitScreen.APPS -> AppDrawerScreen(
                                apps = installedApps,
                                isLoading = isLoadingApps,
                                prefs = prefs,
                                strings = strings,
                                onBack = { viewModel.navigateTo(CockpitScreen.HOME) },
                                onRefresh = viewModel::refreshInstalledApps,
                                onLaunchApp = viewModel::launchApp,
                                onToggleHomePin = viewModel::toggleHomePinned,
                                onToggleDockPin = viewModel::toggleDockPinned,
                                onSetNavApp = viewModel::setPreferredNavPackage,
                                onSetMusicApp = viewModel::setPreferredMusicPackage,
                                onOpenAppInfo = viewModel::openAppInfo,
                            )

                            CockpitScreen.PRESETS -> PresetsScreen(
                                prefs = prefs,
                                strings = strings,
                                isAccessibilityEnabled = isAccessibilityEnabled,
                                onBack = { viewModel.navigateTo(CockpitScreen.HOME) },
                                onApplyPreset = { preset -> viewModel.applyCarPreset(preset, openChecklist = false) },
                                onViewChecklist = viewModel::openChecklistForPreset,
                                onSavePreset = viewModel::upsertPreset,
                                onDeletePreset = viewModel::deletePreset,
                                onOpenCarSettings = viewModel::openCarSettings,
                                onOpenAccessibilitySettings = viewModel::openAccessibilitySettings,
                                modifier = Modifier.navigationBarsPadding(),
                            )

                            CockpitScreen.HUD -> HudScreen(
                                telemetry = telemetry,
                                prefs = prefs,
                                strings = strings,
                                onBack = { viewModel.navigateTo(CockpitScreen.HOME) },
                                onToggleMirror = viewModel::toggleHudMirrored,
                                onResetTrip = viewModel::resetTrip,
                                onRequestGps = handleGpsAction,
                                modifier = Modifier.navigationBarsPadding(),
                            )

                            CockpitScreen.RELAX -> RelaxModeScreen(
                                nowMillis = nowMillis,
                                prefs = prefs,
                                strings = strings,
                                onChangeDimLevel = viewModel::setScreenDimLevel,
                                onOpenMusic = viewModel::launchPreferredMusic,
                                onOpenChargers = viewModel::openChargerFinder,
                                onExit = { viewModel.navigateTo(CockpitScreen.HOME) },
                                modifier = Modifier.navigationBarsPadding(),
                            )

                            CockpitScreen.SETTINGS -> SettingsScreen(
                                prefs = prefs,
                                installedApps = installedApps,
                                strings = strings,
                                onBack = { viewModel.navigateTo(CockpitScreen.HOME) },
                                onSaveVehicleProfile = viewModel::setVehicleProfile,
                                onSelectAccent = viewModel::setAccentTheme,
                                onSelectDarkTheme = viewModel::setDarkTheme,
                                onToggleAutoDayNight = viewModel::setAutoDayNightBySun,
                                sunScheduleText = viewModel.getSunScheduleText(),
                                onSelectBackdrop = viewModel::setBackdropStyle,
                                onSelectLanguage = viewModel::setLanguage,
                                onSelect24Hour = viewModel::setUse24HourClock,
                                onChangeDimLevel = viewModel::setScreenDimLevel,
                                onChangeSpeedLimit = viewModel::setSpeedWarningKmh,
                                onChangeFullRangeKm = viewModel::setFullChargeRangeKm,
                                onSelectNavApp = viewModel::setPreferredNavPackage,
                                onSelectMusicApp = viewModel::setPreferredMusicPackage,
                                onSelectCarSettingsApp = viewModel::setCarSettingsPackage,
                                onOpenHomePicker = viewModel::openHomeLauncherPicker,
                                modifier = Modifier.navigationBarsPadding(),
                            )
                        }
                    }
                }

                if (currentScreen == CockpitScreen.HOME || currentScreen == CockpitScreen.APPS) {
                    QuickDockBar(
                        dockApps = dockApps,
                        currentScreen = currentScreen,
                        strings = strings,
                        onLaunchApp = viewModel::launchApp,
                        onHomeClick = { viewModel.navigateTo(CockpitScreen.HOME) },
                        onAppsClick = { viewModel.navigateTo(CockpitScreen.APPS) },
                    )
                }
            }
        }
    }

    // Nearby EV Charging Stations Sheet (Overpass API + HERE WeGo deep links)
    if (showChargerSheet) {
        ModalBottomSheet(
            onDismissRequest = viewModel::dismissChargerSheet,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.surface,
        ) {
            NearbyChargersSheet(
                telemetry = telemetry,
                estimatedRangeKm = prefs.estimatedRangeKm,
                chargerState = chargerState,
                strings = strings,
                onRefresh = viewModel::refreshChargers,
                onRequestGps = handleGpsAction,
                onNavigateStation = { st ->
                    viewModel.dismissChargerSheet()
                    viewModel.navigateToStationInHereWeGo(st.lat, st.lon, st.name)
                },
                onSearchInHereWeGo = {
                    viewModel.dismissChargerSheet()
                    viewModel.searchChargersInHereWeGo()
                },
            )
        }
    }

    // EV Charge Time & Cost Calculator Sheet
    if (showChargeCalcSheet) {
        ModalBottomSheet(
            onDismissRequest = viewModel::dismissChargeCalcSheet,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.surface,
        ) {
            ChargeCalculatorSheet(
                prefs = prefs,
                nowMillis = nowMillis,
                strings = strings,
                onSave = viewModel::saveChargeCalculator,
                onDismiss = viewModel::dismissChargeCalcSheet,
            )
        }
    }

    // Favorite Place Editor Sheet (save real GPS coordinates for HERE WeGo 1-Tap)
    val placeToEdit = editingPlace
    if (placeToEdit != null) {
        ModalBottomSheet(
            onDismissRequest = viewModel::dismissEditPlace,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.surface,
        ) {
            FavoritePlaceSheet(
                place = placeToEdit,
                telemetry = telemetry,
                strings = strings,
                onSave = viewModel::saveFavoritePlace,
                onNavigate = viewModel::navigateToFavoritePlace,
                onDismiss = viewModel::dismissEditPlace,
            )
        }
    }

    // Bluetooth OBD2 (ELM327) Connection Sheet
    if (showObdSheet) {
        ModalBottomSheet(
            onDismissRequest = viewModel::dismissObdSheet,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.surface,
        ) {
            Obd2ConnectionSheet(
                obdState = obdState,
                pairedDevices = pairedBtDevices,
                strings = strings,
                onRequestPermission = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        btPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.BLUETOOTH_CONNECT,
                                Manifest.permission.BLUETOOTH_SCAN,
                            )
                        )
                    } else {
                        viewModel.refreshObdDevices()
                    }
                },
                onRefresh = viewModel::refreshObdDevices,
                onConnect = viewModel::connectObd,
                onDisconnect = viewModel::disconnectObd,
            )
        }
    }

    // Live Today's News Reader Sheet
    if (showNewsSheet) {
        ModalBottomSheet(
            onDismissRequest = viewModel::dismissNewsSheet,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.surface,
        ) {
            NewsReaderSheet(
                nowMillis = nowMillis,
                language = prefs.language,
                newsState = newsState,
                strings = strings,
                onRefresh = { viewModel.refreshNews(force = true) },
                onOpenArticle = { url ->
                    viewModel.dismissNewsSheet()
                    viewModel.openNewsUrl(url)
                },
            )
        }
    }

    // One-Tap Applied Preset Checklist Sheet (mirrors exact Neta V II ช่วยขับขี่ toggles!)
    val activePreset = appliedPresetSheet
    if (activePreset != null) {
        ModalBottomSheet(
            onDismissRequest = viewModel::dismissAppliedPresetSheet,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.surface,
        ) {
            PresetApplyChecklistSheet(
                preset = activePreset,
                language = prefs.language,
                strings = strings,
                isAccessibilityEnabled = isAccessibilityEnabled,
                onOpenAccessibilitySettings = viewModel::openAccessibilitySettings,
                onOpenCarSettings = viewModel::openCarSettings,
                onDismiss = viewModel::dismissAppliedPresetSheet,
            )
        }
    }

    val sheetApp = homeLongPressedApp
    if (sheetApp != null) {
        ModalBottomSheet(
            onDismissRequest = { homeLongPressedApp = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.surface,
        ) {
            AppActionSheetContent(
                app = sheetApp,
                isHomePinned = sheetApp.packageName in prefs.homePinnedPackages,
                isDockPinned = sheetApp.packageName in prefs.dockPinnedPackages,
                strings = strings,
                onOpen = {
                    homeLongPressedApp = null
                    viewModel.launchApp(sheetApp.packageName)
                },
                onToggleHomePin = {
                    viewModel.toggleHomePinned(sheetApp.packageName)
                    homeLongPressedApp = null
                },
                onToggleDockPin = {
                    viewModel.toggleDockPinned(sheetApp.packageName)
                    homeLongPressedApp = null
                },
                onSetNav = {
                    viewModel.setPreferredNavPackage(sheetApp.packageName)
                    homeLongPressedApp = null
                },
                onSetMusic = {
                    viewModel.setPreferredMusicPackage(sheetApp.packageName)
                    homeLongPressedApp = null
                },
                onOpenInfo = {
                    viewModel.openAppInfo(sheetApp.packageName)
                    homeLongPressedApp = null
                },
            )
        }
    }
}
