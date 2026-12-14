package com.freebuff.terminalweather

import android.Manifest
import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.freebuff.terminalweather.ui.HomeScreen
import com.freebuff.terminalweather.ui.SettingsScreen
import com.freebuff.terminalweather.ui.ThemeId
import com.freebuff.terminalweather.ui.paletteFor

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WeatherWidgetProvider.updateAll(this)
        setContent { WeatherApp() }
    }
}

@Composable
private fun WeatherApp() {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val settings = remember { SettingsStore(context) }
    val state = remember { WeatherState(context, settings, scope) }

    var themeId by remember { mutableStateOf(settings.theme) }
    var unit by remember { mutableStateOf(settings.unit) }
    var city by remember { mutableStateOf(settings.city) }
    var showSettings by remember { mutableStateOf(false) }

    val palette = paletteFor(themeId)

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted -> if (granted) state.refresh() }

    LaunchedEffect(Unit) {
        if (!hasLocationPermission(context)) {
            permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
        state.refresh()
    }

    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        @Suppress("DEPRECATION")
        window.statusBarColor = palette.statusBar.toArgb()
        @Suppress("DEPRECATION")
        window.navigationBarColor = palette.statusBar.toArgb()
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars =
            palette.lightSystemBars
        WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars =
            palette.lightSystemBars
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background),
    ) {
        if (showSettings) {
            SettingsScreen(
                palette = palette,
                selected = themeId,
                unit = unit,
                city = city,
                onThemeChange = { chosen: ThemeId ->
                    themeId = chosen
                    settings.theme = chosen
                    WeatherWidgetProvider.updateAll(context)
                },
                onUnitChange = { chosen: TempUnit ->
                    unit = chosen
                    settings.unit = chosen
                    WeatherWidgetProvider.updateAll(context)
                },
                onCityChange = { input: String ->
                    settings.city = input
                    city = settings.city
                },
                onSaveCity = {
                    state.refresh()
                    showSettings = false
                },
                onBack = { showSettings = false },
            )
        } else {
            HomeScreen(
                palette = palette,
                state = state,
                unit = unit,
                onOpenSettings = { showSettings = true },
            )
        }
    }
}
