package com.example.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import android.os.SystemClock
import android.view.KeyEvent
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.max

class VehicleTelemetryManager(private val context: Context) {

    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val _telemetry = MutableStateFlow(TelemetryState())
    val telemetry: StateFlow<TelemetryState> = _telemetry.asStateFlow()

    private val _systemStatus = MutableStateFlow(SystemStatus())
    val systemStatus: StateFlow<SystemStatus> = _systemStatus.asStateFlow()

    private var isListeningGps = false
    private var lastLocation: Location? = null
    private var tripStartElapsedMs: Long = 0L
    private var maxSpeedKmh: Float = 0f
    private var tripDistanceMeters: Double = 0.0
    private var speedSamplesSum: Double = 0.0
    private var speedSamplesCount: Long = 0L

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            updateBatteryFromIntent(intent)
        }
    }

    private val locationListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            handleNewLocation(location)
        }

        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit

        override fun onProviderEnabled(provider: String) {
            refreshGpsStatus()
        }

        override fun onProviderDisabled(provider: String) {
            refreshGpsStatus()
        }
    }

    fun startMonitoring() {
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val sticky = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(batteryReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                context.registerReceiver(batteryReceiver, filter)
            }
        }.getOrNull()
        updateBatteryFromIntent(sticky)
        refreshSystemStatus()
        startGpsIfPermitted()
    }

    fun stopMonitoring() {
        runCatching { context.unregisterReceiver(batteryReceiver) }
        stopGps()
    }

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    fun startGpsIfPermitted() {
        if (!hasLocationPermission()) {
            _telemetry.update { it.copy(gpsState = GpsState.NO_PERMISSION) }
            return
        }

        val gpsEnabled = runCatching { locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
        val netEnabled = runCatching { locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)
        if (!gpsEnabled && !netEnabled) {
            _telemetry.update { it.copy(gpsState = GpsState.PROVIDER_DISABLED) }
            return
        }

        if (isListeningGps) return

        _telemetry.update { it.copy(gpsState = GpsState.SEARCHING) }

        if (gpsEnabled) {
            runCatching {
                locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    750L,
                    0f,
                    locationListener,
                    Looper.getMainLooper(),
                )
            }
            runCatching { locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER) }
                .getOrNull()
                ?.let { handleNewLocation(it, countTrip = false) }
        }

        if (netEnabled) {
            runCatching {
                locationManager.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    3000L,
                    5f,
                    locationListener,
                    Looper.getMainLooper(),
                )
            }
            if (lastLocation == null) {
                runCatching { locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) }
                    .getOrNull()
                    ?.let { handleNewLocation(it, countTrip = false) }
            }
        }
        isListeningGps = true
    }

    fun stopGps() {
        if (isListeningGps) {
            runCatching { locationManager.removeUpdates(locationListener) }
            isListeningGps = false
        }
    }

    fun refreshGpsStatus() {
        if (!hasLocationPermission()) {
            _telemetry.update { it.copy(gpsState = GpsState.NO_PERMISSION) }
            return
        }
        val gpsEnabled = runCatching { locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
        val netEnabled = runCatching { locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)
        if (!gpsEnabled && !netEnabled) {
            stopGps()
            _telemetry.update { it.copy(gpsState = GpsState.PROVIDER_DISABLED) }
        } else if (!isListeningGps) {
            startGpsIfPermitted()
        }
    }

    private fun handleNewLocation(location: Location, countTrip: Boolean = true) {
        val speedKmh = if (location.hasSpeed()) {
            max(0f, location.speed * 3.6f)
        } else {
            val prev = lastLocation
            if (prev != null && countTrip) {
                val dtSec = (location.time - prev.time) / 1000.0
                val distM = prev.distanceTo(location)
                if (dtSec > 0.3 && distM > 1.5f) {
                    ((distM / dtSec) * 3.6).toFloat().coerceAtMost(240f)
                } else 0f
            } else 0f
        }

        if (countTrip) {
            if (tripStartElapsedMs == 0L && speedKmh >= 1.5f) {
                tripStartElapsedMs = SystemClock.elapsedRealtime()
            }
            val prev = lastLocation
            if (prev != null) {
                val delta = prev.distanceTo(location)
                val maxAccuracy = max(location.accuracy, prev.accuracy)
                if (delta >= 2.0f && delta < 500f && maxAccuracy <= 60f) {
                    tripDistanceMeters += delta
                }
            }
            if (speedKmh > maxSpeedKmh) maxSpeedKmh = speedKmh
            if (speedKmh >= 1.0f) {
                speedSamplesSum += speedKmh
                speedSamplesCount++
            }
        }

        val elapsedSec = if (tripStartElapsedMs > 0L) {
            (SystemClock.elapsedRealtime() - tripStartElapsedMs) / 1000L
        } else 0L

        val avgSpeed = if (speedSamplesCount > 0L) {
            (speedSamplesSum / speedSamplesCount).toFloat()
        } else 0f

        val heading = if (location.hasBearing()) location.bearing else _telemetry.value.headingDeg

        lastLocation = location
        _telemetry.value = TelemetryState(
            gpsState = GpsState.ACTIVE,
            speedKmh = if (speedKmh < 0.8f) 0f else speedKmh,
            maxSpeedKmh = maxSpeedKmh,
            avgSpeedKmh = avgSpeed,
            tripDistanceKm = tripDistanceMeters / 1000.0,
            tripElapsedSec = elapsedSec,
            headingDeg = heading,
            altitudeMeters = if (location.hasAltitude()) location.altitude else 0.0,
            latitude = location.latitude,
            longitude = location.longitude,
            accuracyMeters = if (location.hasAccuracy()) location.accuracy else null,
            addressText = _telemetry.value.addressText,
        )
    }

    fun updateAddressText(address: String) {
        _telemetry.update { it.copy(addressText = address) }
    }

    fun resetTrip() {
        tripStartElapsedMs = 0L
        maxSpeedKmh = 0f
        tripDistanceMeters = 0.0
        speedSamplesSum = 0.0
        speedSamplesCount = 0L
        _telemetry.update {
            it.copy(
                maxSpeedKmh = 0f,
                avgSpeedKmh = 0f,
                tripDistanceKm = 0.0,
                tripElapsedSec = 0L,
            )
        }
    }

    fun refreshSystemStatus() {
        val network = connectivityManager.activeNetwork
        val caps = network?.let { connectivityManager.getNetworkCapabilities(it) }
        val isWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val hasNet = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true

        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val isMuted = curVol == 0 || audioManager.isStreamMute(AudioManager.STREAM_MUSIC)
        val isMusicPlaying = audioManager.isMusicActive

        _systemStatus.update {
            it.copy(
                isWifiConnected = isWifi,
                isNetworkConnected = hasNet,
                volumeCurrent = curVol,
                volumeMax = maxVol,
                isMuted = isMuted,
                isMusicActive = isMusicPlaying,
            )
        }
    }

    private fun updateBatteryFromIntent(intent: Intent?) {
        if (intent == null) return
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        val pct = if (level >= 0) (level * 100 / scale) else 100
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        _systemStatus.update {
            it.copy(batteryPercent = pct.coerceIn(0, 100), isCharging = charging)
        }
    }

    fun setMediaVolume(value: Int) {
        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val target = value.coerceIn(0, maxVol)
        runCatching {
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        }
        refreshSystemStatus()
    }

    fun toggleMute() {
        runCatching {
            audioManager.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                AudioManager.ADJUST_TOGGLE_MUTE,
                0,
            )
        }
        refreshSystemStatus()
    }

    fun dispatchMediaKey(keyCode: Int) {
        runCatching {
            val down = KeyEvent(KeyEvent.ACTION_DOWN, keyCode)
            val up = KeyEvent(KeyEvent.ACTION_UP, keyCode)
            audioManager.dispatchMediaKeyEvent(down)
            audioManager.dispatchMediaKeyEvent(up)
        }
        refreshSystemStatus()
    }

    fun mediaPlayPause() = dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
    fun mediaNext() = dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
    fun mediaPrevious() = dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
}
