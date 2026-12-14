package com.freebuff.terminalweather

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.compose.ui.graphics.toArgb
import com.freebuff.terminalweather.ui.Palette
import com.freebuff.terminalweather.ui.ThemeId
import com.freebuff.terminalweather.ui.paletteFor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Shows the temperature, the sky and the time of the last refresh. */
class WeatherWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        render(context, appWidgetManager, appWidgetIds)
        refreshInBackground(context, appWidgetManager)
    }

    private fun refreshInBackground(context: Context, manager: AppWidgetManager) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val fresh = WeatherRepository.fetch(context, SettingsStore(context).city)
                WeatherCache.save(context, fresh)
                withContext(Dispatchers.Main) {
                    render(context, manager, ids(context))
                }
            } catch (_: Throwable) {
                // Keep the cached values in the widget.
            } finally {
                pending.finish()
            }
        }
    }

    companion object {

        /** Repaints every placed widget, for example after a theme change. */
        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            render(context, manager, ids(context))
        }

        private fun ids(context: Context): IntArray =
            AppWidgetManager.getInstance(context)
                .getAppWidgetIds(ComponentName(context, WeatherWidgetProvider::class.java))

        private fun render(context: Context, manager: AppWidgetManager, ids: IntArray) {
            if (ids.isEmpty()) return
            val weather = WeatherCache.load(context)
            val settings = SettingsStore(context)
            val palette = paletteFor(settings.theme)
            val unit = settings.unit
            for (id in ids) {
                manager.updateAppWidget(id, buildViews(context, weather, palette, unit))
            }
        }

        private fun buildViews(
            context: Context,
            weather: Weather?,
            palette: Palette,
            unit: TempUnit,
        ): RemoteViews {
            val layout = if (palette.mono) R.layout.widget_weather_mono else R.layout.widget_weather
            val views = RemoteViews(context.packageName, layout)

            val openApp = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            views.setOnClickPendingIntent(R.id.widget_root, openApp)
            views.setInt(R.id.widget_root, "setBackgroundResource", palette.widgetBackground)
            views.setImageViewResource(
                R.id.widget_icon,
                iconRes(context, skyIconFor(weather?.code ?: -1), palette.id),
            )
            views.setTextColor(R.id.widget_temp, palette.widgetText.toArgb())
            views.setTextColor(R.id.widget_condition, palette.widgetText.toArgb())
            views.setTextColor(R.id.widget_updated, palette.widgetDim.toArgb())

            views.setTextViewText(
                R.id.widget_temp,
                weather?.let { formatTempWithUnit(it.temperature, unit) } ?: "--${unit.symbol}",
            )
            views.setTextViewText(R.id.widget_condition, weather?.description ?: "Tap to load")
            views.setTextViewText(
                R.id.widget_updated,
                listOfNotNull(
                    weather?.placeName?.takeIf { it.isNotBlank() },
                    weather?.let { "Updated ${formatTime(it.fetchedAt)}" },
                ).joinToString(" · ").ifBlank { "No data yet" },
            )
            return views
        }

        /** Icon drawable for one sky group in the color of the current theme. */
        private fun iconRes(context: Context, icon: SkyIcon, theme: ThemeId): Int {
            val variant = when (theme) {
                ThemeId.TERMINAL -> "green"
                ThemeId.COLORED -> "light"
                ThemeId.GREYSCALE -> "dark"
            }
            val name = "ic_wx_${icon.name.lowercase()}_$variant"
            return context.resources.getIdentifier(name, "drawable", context.packageName)
        }
    }
}
