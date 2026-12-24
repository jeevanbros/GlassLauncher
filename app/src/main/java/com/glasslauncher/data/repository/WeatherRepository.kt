package com.glasslauncher.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class WeatherRepository {
    suspend fun fetchSimpleWeather(
        latitude: Double = 28.6139,
        longitude: Double = 77.2090
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val endpoint =
                "https://api.open-meteo.com/v1/forecast?latitude=$latitude&longitude=$longitude&current=temperature_2m,weather_code"
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                connectTimeout = 6_000
                readTimeout = 6_000
            }
            if (conn.responseCode !in 200..299) error("HTTP ${conn.responseCode}")
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val current = JSONObject(text).getJSONObject("current")
            val temp = current.optDouble("temperature_2m", Double.NaN)
            val code = current.optInt("weather_code", -1)
            val desc = when (code) {
                0 -> "Clear"
                1, 2, 3 -> "Partly cloudy"
                45, 48 -> "Fog"
                51, 53, 55, 61, 63, 65 -> "Rain"
                71, 73, 75 -> "Snow"
                95, 96, 99 -> "Storm"
                else -> "Outdoor"
            }
            if (temp.isNaN()) desc else "${temp.toInt()}° · $desc"
        }
    }
}
