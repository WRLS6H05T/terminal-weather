package com.freebuff.terminalweather.ui

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.freebuff.terminalweather.R

enum class ThemeId(val label: String) {
    TERMINAL("Terminal"),
    COLORED("Colored"),
    GREYSCALE("Greyscale");

    companion object {
        fun from(raw: String?): ThemeId = entries.firstOrNull { it.name == raw } ?: COLORED
    }
}

/** All colors and type choices for one theme. */
data class Palette(
    val id: ThemeId,
    val background: Brush,
    val surface: Color,
    val border: Color,
    val text: Color,
    val dim: Color,
    val accent: Color,
    val onAccent: Color,
    val mono: Boolean,
    val statusBar: Color,
    val lightSystemBars: Boolean,
    val widgetBackground: Int,
    val widgetText: Color,
    val widgetDim: Color,
)

private val Terminal = Palette(
    id = ThemeId.TERMINAL,
    background = Brush.verticalGradient(listOf(Color(0xFF050805), Color(0xFF07130A))),
    surface = Color(0xFF0A160C),
    border = Color(0xFF1D5A2A),
    text = Color(0xFF3BFF7A),
    dim = Color(0xFF1FA34B),
    accent = Color(0xFF9DFFB8),
    onAccent = Color(0xFF04140A),
    mono = true,
    statusBar = Color(0xFF050805),
    lightSystemBars = false,
    widgetBackground = R.drawable.widget_bg_terminal,
    widgetText = Color(0xFF3BFF7A),
    widgetDim = Color(0xFF1FA34B),
)

private val Colored = Palette(
    id = ThemeId.COLORED,
    background = Brush.verticalGradient(listOf(Color(0xFF12306B), Color(0xFF5A1E68))),
    surface = Color(0x33FFFFFF),
    border = Color(0x55FFFFFF),
    text = Color(0xFFFFFFFF),
    dim = Color(0xFFC9D2F2),
    accent = Color(0xFFFFB32E),
    onAccent = Color(0xFF201031),
    mono = false,
    statusBar = Color(0xFF12306B),
    lightSystemBars = false,
    widgetBackground = R.drawable.widget_bg_colored,
    widgetText = Color(0xFFFFFFFF),
    widgetDim = Color(0xFFE3E6FF),
)

private val Greyscale = Palette(
    id = ThemeId.GREYSCALE,
    background = Brush.verticalGradient(listOf(Color(0xFFF4F4F4), Color(0xFFD6D6D6))),
    surface = Color(0xFFFDFDFD),
    border = Color(0xFFB9B9B9),
    text = Color(0xFF151515),
    dim = Color(0xFF6B6B6B),
    accent = Color(0xFF2A2A2A),
    onAccent = Color(0xFFF7F7F7),
    mono = false,
    statusBar = Color(0xFFF4F4F4),
    lightSystemBars = true,
    widgetBackground = R.drawable.widget_bg_greyscale,
    widgetText = Color(0xFF151515),
    widgetDim = Color(0xFF6B6B6B),
)

fun paletteFor(id: ThemeId): Palette = when (id) {
    ThemeId.TERMINAL -> Terminal
    ThemeId.COLORED -> Colored
    ThemeId.GREYSCALE -> Greyscale
}

fun fontFor(palette: Palette): FontFamily =
    if (palette.mono) FontFamily.Monospace else FontFamily.SansSerif
