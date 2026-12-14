package com.freebuff.terminalweather

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Holds the weather, the loading flag and the last error for the screens. */
class WeatherState(
    private val context: Context,
    private val settings: SettingsStore,
    private val scope: CoroutineScope,
) {
    var weather by mutableStateOf(WeatherCache.load(context))
        private set

    var loading by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    fun refresh() {
        if (loading) return
        scope.launch {
            loading = true
            error = null
            runCatching { WeatherRepository.fetch(context, settings.city) }
                .onSuccess { fresh ->
                    weather = fresh
                    WeatherCache.save(context, fresh)
                    WeatherWidgetProvider.updateAll(context)
                }
                .onFailure { failure ->
                    error = failure.message ?: "Could not get weather"
                }
            loading = false
        }
    }
}
