package com.freebuff.terminalweather

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class Place(val latitude: Double, val longitude: Double, val name: String)

fun hasLocationPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED

/**
 * Reads current weather from Open-Meteo. No API key is needed.
 * Uses the device location when allowed, else the city from the settings.
 */
object WeatherRepository {

    suspend fun fetch(context: Context, city: String): Weather = withContext(Dispatchers.IO) {
        val place = resolvePlace(context, city)
        val url = "https://api.open-meteo.com/v1/forecast?latitude=${place.latitude}" +
            "&longitude=${place.longitude}" +
            "&current=temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,wind_speed_10m" +
            "&timezone=auto"
        val current = JSONObject(httpGet(url)).getJSONObject("current")
        Weather(
            placeName = place.name,
            temperature = current.getDouble("temperature_2m"),
            apparent = current.optDouble("apparent_temperature", Double.NaN).let {
                if (it.isNaN()) current.getDouble("temperature_2m") else it
            },
            humidity = current.optInt("relative_humidity_2m", 0),
            windSpeed = current.optDouble("wind_speed_10m", 0.0),
            code = current.optInt("weather_code", 0),
            isDay = current.optInt("is_day", 1) == 1,
            fetchedAt = System.currentTimeMillis(),
        )
    }

    private fun resolvePlace(context: Context, city: String): Place {
        if (hasLocationPermission(context)) {
            lastKnownLocation(context)?.let { return it }
        }
        if (city.isNotBlank()) {
            geocode(city)?.let { return it }
            throw IOException("City not found: $city")
        }
        throw IOException("No location. Allow location access or set a city.")
    }

    private fun lastKnownLocation(context: Context): Place? {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
        )
        var best: Location? = null
        for (provider in providers) {
            val found = try {
                manager.getLastKnownLocation(provider)
            } catch (_: SecurityException) {
                null
            } catch (_: IllegalArgumentException) {
                null
            }
            if (found != null && (best == null || found.time > best.time)) best = found
        }
        return best?.let { Place(it.latitude, it.longitude, "Current location") }
    }

    private fun geocode(name: String): Place? {
        val query = URLEncoder.encode(name, "UTF-8")
        val url = "https://geocoding-api.open-meteo.com/v1/search?name=$query&count=1&language=en&format=json"
        val results = JSONObject(httpGet(url)).optJSONArray("results") ?: return null
        if (results.length() == 0) return null
        val first = results.getJSONObject(0)
        return Place(
            latitude = first.getDouble("latitude"),
            longitude = first.getDouble("longitude"),
            name = first.optString("name", name),
        )
    }

    private fun httpGet(url: String): String {
        val connection = URL(url).openConnection() as HttpURLConnection
        return try {
            connection.connectTimeout = 15_000
            connection.readTimeout = 15_000
            connection.setRequestProperty("User-Agent", "TerminalWeather/1.0")
            val status = connection.responseCode
            if (status !in 200..299) throw IOException("Weather service returned $status")
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }
}
