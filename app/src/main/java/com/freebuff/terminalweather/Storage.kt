package com.freebuff.terminalweather

import android.content.Context
import com.freebuff.terminalweather.ui.ThemeId

/** Theme choice and city, kept between app starts. */
class SettingsStore(context: Context) {

    private val prefs =
        context.applicationContext.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var theme: ThemeId
        get() = ThemeId.from(prefs.getString(KEY_THEME, null))
        set(value) {
            prefs.edit().putString(KEY_THEME, value.name).apply()
        }

    var city: String
        get() = prefs.getString(KEY_CITY, DEFAULT_CITY) ?: DEFAULT_CITY
        set(value) {
            prefs.edit().putString(KEY_CITY, value.trim().ifBlank { DEFAULT_CITY }).apply()
        }

    /** Celsius or Fahrenheit, for the app and the widget. */
    var unit: TempUnit
        get() = TempUnit.from(prefs.getString(KEY_UNIT, null))
        set(value) {
            prefs.edit().putString(KEY_UNIT, value.name).apply()
        }

    companion object {
        private const val KEY_THEME = "theme"
        private const val KEY_CITY = "city"
        private const val KEY_UNIT = "unit"
        const val DEFAULT_CITY = "New York"
    }
}

/** The last weather reading, also used by the widget when the app is closed. */
object WeatherCache {

    private const val PREFS = "weather_cache"

    fun save(context: Context, weather: Weather) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("place", weather.placeName)
            .putFloat("temperature", weather.temperature.toFloat())
            .putFloat("apparent", weather.apparent.toFloat())
            .putInt("humidity", weather.humidity)
            .putFloat("wind", weather.windSpeed.toFloat())
            .putInt("code", weather.code)
            .putBoolean("isDay", weather.isDay)
            .putLong("fetchedAt", weather.fetchedAt)
            .apply()
    }

    fun load(context: Context): Weather? {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!prefs.contains("fetchedAt")) return null
        return Weather(
            placeName = prefs.getString("place", "") ?: "",
            temperature = (prefs.getFloat("temperature", 0f)).toDouble(),
            apparent = (prefs.getFloat("apparent", 0f)).toDouble(),
            humidity = prefs.getInt("humidity", 0),
            windSpeed = (prefs.getFloat("wind", 0f)).toDouble(),
            code = prefs.getInt("code", 0),
            isDay = prefs.getBoolean("isDay", true),
            fetchedAt = prefs.getLong("fetchedAt", 0L),
        )
    }
}
