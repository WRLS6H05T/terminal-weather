package com.freebuff.terminalweather.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freebuff.terminalweather.TempUnit
import com.freebuff.terminalweather.WeatherState
import com.freebuff.terminalweather.formatTemp
import com.freebuff.terminalweather.formatTempWithUnit
import com.freebuff.terminalweather.formatTime
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    palette: Palette,
    state: WeatherState,
    unit: TempUnit,
    onOpenSettings: () -> Unit,
) {
    val font = fontFor(palette)
    val weather = state.weather

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (palette.mono) "> WEATHER" else "Weather",
                color = palette.text,
                fontSize = 18.sp,
                fontFamily = font,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onOpenSettings) {
                Text(
                    text = "SETTINGS",
                    color = palette.accent,
                    fontSize = 12.sp,
                    fontFamily = font,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = palette.surface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, palette.border),
        ) {
            Column(Modifier.padding(20.dp)) {
                Text(
                    text = if (palette.mono) "> CURRENT" else "CURRENT",
                    color = palette.dim,
                    fontSize = 11.sp,
                    fontFamily = font,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = weather?.let { formatTemp(it.temperature, unit) } ?: "--°",
                        color = palette.text,
                        fontSize = 62.sp,
                        fontFamily = font,
                        fontWeight = FontWeight.Light,
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = weather?.description ?: "No data yet",
                        color = palette.dim,
                        fontSize = 14.sp,
                        fontFamily = font,
                        modifier = Modifier.padding(bottom = 12.dp),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = weather?.placeName ?: "—",
                    color = palette.accent,
                    fontSize = 14.sp,
                    fontFamily = font,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = weather?.let { "Updated ${formatTime(it.fetchedAt)}" } ?: "Not refreshed yet",
                    color = palette.dim,
                    fontSize = 12.sp,
                    fontFamily = font,
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = palette.surface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, palette.border),
        ) {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                DetailRow(
                    "FEELS LIKE",
                    weather?.let { formatTempWithUnit(it.apparent, unit) } ?: "—",
                    palette,
                )
                DetailRow("HUMIDITY", weather?.let { "${it.humidity}%" } ?: "—", palette)
                DetailRow("WIND", weather?.let { "${it.windSpeed.roundToInt()} km/h" } ?: "—", palette)
                DetailRow("SKY", weather?.let { if (it.isDay) "Day" else "Night" } ?: "—", palette)
            }
        }

        state.error?.let { message ->
            Spacer(Modifier.height(12.dp))
            Text(text = message, color = palette.accent, fontSize = 12.sp, fontFamily = font)
        }

        Spacer(Modifier.height(18.dp))

        Button(
            onClick = { state.refresh() },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.accent,
                contentColor = palette.onAccent,
            ),
        ) {
            Text(
                text = if (state.loading) "REFRESHING…" else "REFRESH",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = font,
            )
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = if (palette.mono) "> data: open-meteo.com" else "Data from open-meteo.com",
            color = palette.dim,
            fontSize = 11.sp,
            fontFamily = font,
        )
    }
}

@Composable
fun SettingsScreen(
    palette: Palette,
    selected: ThemeId,
    unit: TempUnit,
    city: String,
    onThemeChange: (ThemeId) -> Unit,
    onUnitChange: (TempUnit) -> Unit,
    onCityChange: (String) -> Unit,
    onSaveCity: () -> Unit,
    onBack: () -> Unit,
) {
    val font = fontFor(palette)
    var draft by remember(city) { mutableStateOf(city) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (palette.mono) "> SETTINGS" else "Settings",
                color = palette.text,
                fontSize = 18.sp,
                fontFamily = font,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onBack) {
                Text(
                    text = "BACK",
                    color = palette.accent,
                    fontSize = 12.sp,
                    fontFamily = font,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        SectionLabel("THEME", palette)

        ThemeId.entries.forEach { id ->
            ThemeRow(
                id = id,
                selected = selected == id,
                current = palette,
                onClick = { onThemeChange(id) },
            )
            Spacer(Modifier.height(8.dp))
        }

        Spacer(Modifier.height(18.dp))
        SectionLabel("DEGREES", palette)

        TempUnit.entries.forEach { choice ->
            OptionRow(
                label = "${choice.label} (${choice.short})",
                hint = if (choice == TempUnit.FAHRENHEIT) {
                    "Degrees Fahrenheit, the widget follows it too"
                } else {
                    "Degrees Celsius, the widget follows it too"
                },
                selected = unit == choice,
                palette = palette,
                onClick = { onUnitChange(choice) },
            )
            Spacer(Modifier.height(8.dp))
        }

        Spacer(Modifier.height(18.dp))
        SectionLabel("CITY", palette)
        Text(
            text = "Used when location access is off.",
            color = palette.dim,
            fontSize = 12.sp,
            fontFamily = font,
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = draft,
            onValueChange = { draft = it },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            textStyle = androidx.compose.ui.text.TextStyle(fontFamily = font, fontSize = 14.sp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = palette.text,
                unfocusedTextColor = palette.text,
                cursorColor = palette.accent,
                focusedBorderColor = palette.accent,
                unfocusedBorderColor = palette.border,
                focusedContainerColor = palette.surface,
                unfocusedContainerColor = palette.surface,
            ),
        )

        Spacer(Modifier.height(10.dp))

        Button(
            onClick = {
                onCityChange(draft)
                onSaveCity()
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.accent,
                contentColor = palette.onAccent,
            ),
        ) {
            Text(
                text = "SAVE AND REFRESH",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = font,
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String, palette: Palette) {
    Text(
        text = text,
        color = palette.dim,
        fontSize = 11.sp,
        fontFamily = fontFor(palette),
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 8.dp),
    )
}

@Composable
private fun OptionRow(
    label: String,
    hint: String,
    selected: Boolean,
    palette: Palette,
    onClick: () -> Unit,
) {
    val font = fontFor(palette)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        color = palette.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) palette.accent else palette.border,
        ),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = label,
                    color = palette.text,
                    fontSize = 14.sp,
                    fontFamily = font,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = hint,
                    color = palette.dim,
                    fontSize = 11.sp,
                    fontFamily = font,
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = if (selected) "●" else "○",
                color = if (selected) palette.accent else palette.dim,
                fontSize = 14.sp,
            )
        }
    }
}

@Composable
private fun ThemeRow(
    id: ThemeId,
    selected: Boolean,
    current: Palette,
    onClick: () -> Unit,
) {
    val font: FontFamily = fontFor(current)
    val preview = paletteFor(id)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        color = current.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) current.accent else current.border,
        ),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(preview.background),
            ) {
                Box(
                    modifier = Modifier
                        .offset(x = 8.dp, y = 8.dp)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(preview.text),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(
                    text = id.label,
                    color = current.text,
                    fontSize = 14.sp,
                    fontFamily = font,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = themeHint(id),
                    color = current.dim,
                    fontSize = 11.sp,
                    fontFamily = font,
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = if (selected) "●" else "○",
                color = if (selected) current.accent else current.dim,
                fontSize = 14.sp,
            )
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String, palette: Palette) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
    ) {
        Text(
            text = label,
            color = palette.dim,
            fontSize = 12.sp,
            fontFamily = fontFor(palette),
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = value,
            color = palette.text,
            fontSize = 13.sp,
            fontFamily = fontFor(palette),
            fontWeight = FontWeight.Medium,
        )
    }
}

private fun themeHint(id: ThemeId): String = when (id) {
    ThemeId.TERMINAL -> "Green on black, monospace"
    ThemeId.COLORED -> "Bright blue to purple"
    ThemeId.GREYSCALE -> "Grey shades only"
}
