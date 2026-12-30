package com.example.data

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID

data class PairedBtDevice(
    val name: String,
    val address: String,
)

enum class ObdConnectionStatus {
    NO_PERMISSION,
    BLUETOOTH_OFF,
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    ERROR,
}

data class ObdState(
    val status: ObdConnectionStatus = ObdConnectionStatus.DISCONNECTED,
    val deviceName: String = "",
    val deviceAddress: String = "",
    val auxVoltageV: Float? = null,
    val speedKmh: Int? = null,
    val lastRawResponse: String = "",
    val errorMessage: String = "",
)

/**
 * Real Bluetooth Classic SPP (ELM327) OBD2 reader.
 * Polls actual adapter voltage (ATRV) and standard speed PID (010D) when connected.
 * Never returns simulated values.
 */
class Obd2Manager(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var socket: BluetoothSocket? = null
    private var pollJob: Job? = null

    private val _state = MutableStateFlow(ObdState())
    val state: StateFlow<ObdState> = _state.asStateFlow()

    private val _pairedDevices = MutableStateFlow<List<PairedBtDevice>>(emptyList())
    val pairedDevices: StateFlow<List<PairedBtDevice>> = _pairedDevices.asStateFlow()

    private val bluetoothAdapter: BluetoothAdapter?
        get() = context.getSystemService(BluetoothManager::class.java)?.adapter

    fun hasBluetoothPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.BLUETOOTH_CONNECT,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    @SuppressLint("MissingPermission")
    fun refreshPairedDevices() {
        if (!hasBluetoothPermission()) {
            _state.value = _state.value.copy(status = ObdConnectionStatus.NO_PERMISSION)
            _pairedDevices.value = emptyList()
            return
        }
        val adapter = bluetoothAdapter
        if (adapter == null || !adapter.isEnabled) {
            _state.value = _state.value.copy(status = ObdConnectionStatus.BLUETOOTH_OFF)
            _pairedDevices.value = emptyList()
            return
        }
        if (_state.value.status == ObdConnectionStatus.NO_PERMISSION ||
            _state.value.status == ObdConnectionStatus.BLUETOOTH_OFF
        ) {
            _state.value = _state.value.copy(status = ObdConnectionStatus.DISCONNECTED)
        }
        val devices = runCatching {
            adapter.bondedDevices.orEmpty().map { d ->
                PairedBtDevice(
                    name = d.name?.takeIf { it.isNotBlank() } ?: d.address,
                    address = d.address,
                )
            }.sortedByDescending {
                val n = it.name.lowercase()
                n.contains("obd") || n.contains("elm") || n.contains("vgate") || n.contains("car")
            }
        }.getOrDefault(emptyList())
        _pairedDevices.value = devices
    }

    @SuppressLint("MissingPermission")
    fun connect(address: String, name: String) {
        if (!hasBluetoothPermission()) {
            _state.value = ObdState(status = ObdConnectionStatus.NO_PERMISSION)
            return
        }
        val adapter = bluetoothAdapter
        if (adapter == null || !adapter.isEnabled) {
            _state.value = ObdState(status = ObdConnectionStatus.BLUETOOTH_OFF)
            return
        }

        disconnectInternal()
        _state.value = ObdState(
            status = ObdConnectionStatus.CONNECTING,
            deviceName = name,
            deviceAddress = address,
        )

        pollJob = scope.launch {
            runCatching {
                val device: BluetoothDevice = adapter.getRemoteDevice(address)
                runCatching { adapter.cancelDiscovery() }
                val sock = device.createRfcommSocketToServiceRecord(SPP_UUID)
                sock.connect()
                socket = sock

                val out = sock.outputStream
                val inp = sock.inputStream

                // Real ELM327 initialization sequence
                sendCommand(out, inp, "ATZ", delayMs = 600L)
                sendCommand(out, inp, "ATE0")
                sendCommand(out, inp, "ATL0")
                sendCommand(out, inp, "ATS0")
                sendCommand(out, inp, "ATSP0")

                _state.value = _state.value.copy(
                    status = ObdConnectionStatus.CONNECTED,
                    deviceName = name,
                    deviceAddress = address,
                    errorMessage = "",
                )

                var consecutiveEmptyReads = 0
                while (isActive && sock.isConnected) {
                    val voltRaw = sendCommand(out, inp, "ATRV")
                    val voltage = parseVoltage(voltRaw)

                    val speedRaw = sendCommand(out, inp, "010D")
                    val speed = parseSpeedPid(speedRaw)

                    if (voltRaw.isBlank() && speedRaw.isBlank()) {
                        consecutiveEmptyReads++
                        if (consecutiveEmptyReads >= 3) {
                            throw IOException("OBD2 adapter stopped responding")
                        }
                    } else {
                        consecutiveEmptyReads = 0
                    }

                    _state.value = _state.value.copy(
                        status = ObdConnectionStatus.CONNECTED,
                        auxVoltageV = voltage ?: _state.value.auxVoltageV,
                        speedKmh = speed ?: _state.value.speedKmh,
                        lastRawResponse = listOfNotNull(
                            voltRaw.takeIf { it.isNotBlank() }?.let { "V:$it" },
                            speedRaw.takeIf { it.isNotBlank() && !it.contains("NO DATA", true) }?.let { "SPD:$it" },
                        ).joinToString(" | ").take(64),
                    )
                    delay(4000L)
                }
            }.onFailure { err ->
                disconnectInternal()
                _state.value = ObdState(
                    status = ObdConnectionStatus.ERROR,
                    deviceName = name,
                    deviceAddress = address,
                    errorMessage = err.message?.take(80) ?: "Connection failed",
                )
            }
        }
    }

    fun disconnect() {
        disconnectInternal()
        _state.value = ObdState(status = ObdConnectionStatus.DISCONNECTED)
    }

    fun release() {
        disconnectInternal()
        scope.cancel()
    }

    private fun disconnectInternal() {
        pollJob?.cancel()
        pollJob = null
        runCatching { socket?.close() }
        socket = null
    }

    private suspend fun sendCommand(
        out: OutputStream,
        inp: InputStream,
        cmd: String,
        delayMs: Long = 220L,
    ): String = withContext(Dispatchers.IO) {
        try {
            out.write("$cmd\r".toByteArray(Charsets.US_ASCII))
            out.flush()
            delay(delayMs)
            val sb = StringBuilder()
            val buf = ByteArray(256)
            val deadline = System.currentTimeMillis() + 900L
            while (System.currentTimeMillis() < deadline) {
                if (inp.available() > 0) {
                    val read = inp.read(buf)
                    if (read <= 0) break
                    val chunk = String(buf, 0, read, Charsets.US_ASCII)
                    sb.append(chunk)
                    if (chunk.contains('>')) break
                } else {
                    delay(40L)
                }
            }
            sb.toString().replace(">", "").replace("\r", " ").replace("\n", " ").trim()
        } catch (_: IOException) {
            ""
        }
    }

    private fun parseVoltage(raw: String): Float? {
        val match = Regex("""(\d{1,2}\.\d{1,2})\s*V?""").find(raw)
        return match?.groupValues?.getOrNull(1)?.toFloatOrNull()?.takeIf { it in 5f..20f }
    }

    private fun parseSpeedPid(raw: String): Int? {
        val cleaned = raw.replace(" ", "").uppercase()
        val idx = cleaned.indexOf("410D")
        if (idx < 0 || cleaned.length < idx + 6) return null
        return cleaned.substring(idx + 4, idx + 6).toIntOrNull(16)?.takeIf { it in 0..255 }
    }

    companion object {
        private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    }
}
