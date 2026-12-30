package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.TimeUnit

class WeatherRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    suspend fun fetchCurrentWeather(lat: Double, lon: Double): WeatherState = withContext(Dispatchers.IO) {
        try {
            val url = String.format(
                Locale.US,
                "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&current=temperature_2m,relative_humidity_2m,is_day,weather_code,wind_speed_10m&timezone=auto",
                lat,
                lon,
            )
            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext WeatherState.Error("HTTP ${response.code}")
                }
                val body = response.body?.string() ?: return@withContext WeatherState.Error("Empty response")
                val current = JSONObject(body).getJSONObject("current")
                WeatherState.Loaded(
                    tempC = current.optDouble("temperature_2m", 0.0).toInt(),
                    weatherCode = current.optInt("weather_code", 0),
                    humidity = current.optInt("relative_humidity_2m", 0),
                    windKmh = current.optDouble("wind_speed_10m", 0.0).toInt(),
                    isDay = current.optInt("is_day", 1) == 1,
                    updatedAtMs = System.currentTimeMillis(),
                )
            }
        } catch (e: Exception) {
            WeatherState.Error(e.message ?: "Network error")
        }
    }
}
