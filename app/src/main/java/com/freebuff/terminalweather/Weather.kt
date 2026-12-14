package com.freebuff.terminalweather

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/** One weather reading for one place at one time. */
data class Weather(
    val placeName: String,
    val temperature: Double,
    val apparent: Double,
    val humidity: Int,
    val windSpeed: Double,
    val code: Int,
    val isDay: Boolean,
    val fetchedAt: Long,
) {
    val description: String get() = describeCode(code)
}

/** WMO weather code to plain words. */
fun describeCode(code: Int): String = when (code) {
    0 -> "Clear sky"
    1 -> "Mainly clear"
    2 -> "Partly cloudy"
    3 -> "Overcast"
    45, 48 -> "Fog"
    51 -> "Light drizzle"
    53 -> "Drizzle"
    55 -> "Heavy drizzle"
    56, 57 -> "Freezing drizzle"
    61 -> "Light rain"
    63 -> "Rain"
    65 -> "Heavy rain"
    66, 67 -> "Freezing rain"
    71 -> "Light snow"
    73 -> "Snow"
    75 -> "Heavy snow"
    77 -> "Snow grains"
    80 -> "Light showers"
    81 -> "Showers"
    82 -> "Heavy showers"
    85, 86 -> "Snow showers"
    95 -> "Thunderstorm"
    96, 99 -> "Thunderstorm with hail"
    else -> "Unknown sky"
}

/** The unit the user picked for temperatures. The data always comes in Celsius. */
enum class TempUnit(val symbol: String, val label: String, val short: String) {
    CELSIUS("°C", "Celsius", "°C"),
    FAHRENHEIT("°F", "Fahrenheit", "°F");

    fun fromCelsius(celsius: Double): Double =
        if (this == FAHRENHEIT) celsius * 9.0 / 5.0 + 32.0 else celsius

    companion object {
        fun from(raw: String?): TempUnit = entries.firstOrNull { it.name == raw } ?: CELSIUS
    }
}

fun formatTemp(celsius: Double, unit: TempUnit = TempUnit.CELSIUS): String =
    "${unit.fromCelsius(celsius).roundToInt()}°"

fun formatTempWithUnit(celsius: Double, unit: TempUnit = TempUnit.CELSIUS): String =
    "${unit.fromCelsius(celsius).roundToInt()}${unit.symbol}"

fun formatTime(millis: Long): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(millis))
