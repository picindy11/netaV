package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class ChargingStationRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val endpoints = listOf(
        "https://overpass-api.de/api/interpreter",
        "https://overpass.kumi.systems/api/interpreter",
    )

    suspend fun findNearbyChargers(
        lat: Double,
        lon: Double,
        radiusMeters: Int = 15000,
    ): ChargerFinderState = withContext(Dispatchers.IO) {
        val query = String.format(
            Locale.US,
            """[out:json][timeout:12];(node["amenity"="charging_station"](around:%d,%.5f,%.5f);way["amenity"="charging_station"](around:%d,%.5f,%.5f););out center 25;""",
            radiusMeters, lat, lon,
            radiusMeters, lat, lon,
        )
        val formBody = FormBody.Builder().add("data", query).build()
        var lastError = "Network error"

        for (endpoint in endpoints) {
            try {
                val request = Request.Builder()
                    .url(endpoint)
                    .header("User-Agent", "NetaLauncher/1.0 (Android EV Head Unit)")
                    .post(formBody)
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        lastError = "HTTP ${response.code}"
                        return@use
                    }
                    val body = response.body?.string() ?: run {
                        lastError = "Empty response"
                        return@use
                    }
                    val elements = JSONObject(body).optJSONArray("elements")
                        ?: return@withContext ChargerFinderState.Loaded(emptyList())

                    val stations = mutableListOf<ChargingStation>()
                    for (i in 0 until elements.length()) {
                        val el = elements.getJSONObject(i)
                        val sLat = if (el.has("lat")) el.optDouble("lat", Double.NaN)
                        else el.optJSONObject("center")?.optDouble("lat", Double.NaN) ?: Double.NaN
                        val sLon = if (el.has("lon")) el.optDouble("lon", Double.NaN)
                        else el.optJSONObject("center")?.optDouble("lon", Double.NaN) ?: Double.NaN
                        if (sLat.isNaN() || sLon.isNaN()) continue
                        val tags = el.optJSONObject("tags") ?: JSONObject()

                        val name = tags.optString("name").ifBlank {
                            tags.optString("name:th").ifBlank {
                                tags.optString("brand").ifBlank {
                                    tags.optString("operator").ifBlank { "EV Charging Station" }
                                }
                            }
                        }
                        val operator = tags.optString("operator").ifBlank { tags.optString("brand") }
                        val sockets = buildList {
                            if (tags.has("socket:type2")) add("Type 2")
                            if (tags.has("socket:type2_combo")) add("CCS2")
                            if (tags.has("socket:chademo")) add("CHAdeMO")
                            if (tags.has("capacity")) add("${tags.optString("capacity")} ช่อง")
                        }.joinToString(" · ")

                        stations.add(
                            ChargingStation(
                                id = "${el.optString("type")}_${el.optLong("id")}",
                                name = name,
                                operator = operator,
                                lat = sLat,
                                lon = sLon,
                                distanceKm = haversineKm(lat, lon, sLat, sLon),
                                socketInfo = sockets,
                            )
                        )
                    }

                    return@withContext ChargerFinderState.Loaded(stations.sortedBy { it.distanceKm }.take(15))
                }
            } catch (e: Exception) {
                lastError = e.message ?: "Network error"
            }
        }
        ChargerFinderState.Error(lastError)
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}
