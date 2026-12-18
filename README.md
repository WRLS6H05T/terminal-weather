<div align="center">

  <h1>Terminal Weather</h1>

  <p><b>Android weather app and home screen widget with three themes: terminal, colored and greyscale.</b></p>

  <p>
    <a href="https://github.com/WRLS6H05T/terminal-weather/releases/download/build-5/terminal-weather-1.4.apk"><b>Download APK</b></a> &nbsp;·&nbsp; <a href="#themes">Themes</a> &nbsp;·&nbsp; <a href="#degrees">Degrees</a> &nbsp;·&nbsp; <a href="#widget">Widget</a> &nbsp;·&nbsp; <a href="#build-it-yourself">Build</a>
  </p>

</div>

---

## Download

**Release link (tag `build-5`), open it on the phone or right-click → Save link as:**

<https://github.com/WRLS6H05T/terminal-weather/releases/download/build-5/terminal-weather-1.4.apk>

**Raw link from the repo:**

<https://github.com/WRLS6H05T/terminal-weather/raw/main/dist/terminal-weather-1.4.apk>

Same file, other paths:

- `https://raw.githubusercontent.com/WRLS6H05T/terminal-weather/main/dist/terminal-weather-1.4.apk`
- Release page: <https://github.com/WRLS6H05T/terminal-weather/releases/tag/build-5>
- Repo page: <https://github.com/WRLS6H05T/terminal-weather>
- File in the repo: [`dist/terminal-weather-1.4.apk`](dist/terminal-weather-1.4.apk)

> `terminal-weather-1.4.apk` · version 1.4 (build 5) · signed · Android 7.0+ · package `com.freebuff.terminalweather` · 5.6 MB
> SHA-256 `6e10928baf1f2132601cea72fa1ae2f2bb95b78c0abe57fada7bc6444c842408` — compare the file before you install it: `sha256sum terminal-weather-1.4.apk`, or `certutil -hashfile terminal-weather-1.4.apk SHA256` on Windows.

Or copy the file to the phone and open it. Android asks once to allow installs from this source.

With a cable:

```bash
adb install dist/terminal-weather-1.4.apk
```

If you have an older build installed, this file installs over it. The debug build has a different signature. If you installed that one first, remove the app before you install this APK.

## What it does

- Shows the current temperature, the condition, the place, the felt temperature, the humidity and the wind speed.
- Pulls the weather from [Open-Meteo](https://open-meteo.com) — no key, no account, no cloud login.
- Uses the phone's location if you allow it, else the city you type in Settings.
- Refreshes when you open the app, when you tap **Refresh**, when you tap the widget, and every 30 minutes.
- Works offline with the last data it saved, and says when that data is from.

## Themes

Open **Settings** and tap a theme:

| Theme | Look |
| --- | --- |
| **Terminal** | Green on black, monospace text, `> ` prompts and a cursor. Like an old terminal. |
| **Colored** | Blue sky panel, white cards, rounded corners, normal text. |
| **Greyscale** | Grey paper, black text, no color at all, monospace labels. |

The setting is saved, so the app opens in the same theme. The widget follows the same theme.

## Degrees

Open **Settings** and pick **DEGREES**:

| Choice | What you see |
| --- | --- |
| **Celsius (°C)** | 16°, feels like 13°C |
| **Fahrenheit (°F)** | 60°, feels like 56°F |

The widget shows the same unit, for example `60°F`. The setting is saved. Wind stays in km/h.

## Widget

Long-press the home screen → **Widgets** → **Terminal Weather** → drag it out. It is 4×1: four cells wide and one cell tall.

The widget shows three things:

1. An icon for the sky: sun, sun with cloud, cloud, rain, snow or storm. It is 42dp tall.
2. The weather: the temperature with its unit in large text.
3. On the right side: the condition and the time it was last refreshed, for example `Updated 12:52`.

The icon uses the color of the theme.

The colors and the font follow the theme in the app. Tap the widget to refresh the weather. It shows `Updating…` while it loads the new data. The widget also refreshes with the app, and on its own every 30 minutes.

## Files

```
app/src/main/java/com/freebuff/terminalweather/   Kotlin sources (UI, weather, settings, widget)
app/src/main/res/layout/                          widget layouts (one for the mono theme)
app/src/main/res/drawable/                        widget backgrounds and weather icons
dist/terminal-weather-1.4.apk                     signed, installable build
keystore/terminalweather.jks                      signing key (alias and passwords: terminalweather)
site/                                             small download page (optional)
```

## Build it yourself

You need the Android SDK (platform 34) and JDK 17 or 21. AGP 8.7 does not run on JDK 25.
`gradle.properties` points Gradle at the JDK 21 install on this PC. Change `org.gradle.java.home` if yours is elsewhere.

```bash
./gradlew assembleRelease
cp app/build/outputs/apk/release/app-release.apk dist/terminal-weather-1.4.apk
```

`keystore/terminalweather.jks` signs the APK. Keep it if you want later builds to install over this one.

## Old builds

- `build-4`: version 1.3, larger widget icon and temperature, words moved to the right.
- `build-3`: version 1.2, the 4×1 widget with weather icons.
- `build-2`: version 1.1, adds Fahrenheit. It stays in [Releases](https://github.com/WRLS6H05T/terminal-weather/releases).
- `build-1`: version 1.0, Celsius only. It stays in [Releases](https://github.com/WRLS6H05T/terminal-weather/releases).

## Limits

- The weather comes from one free service. If Open-Meteo is down, the app shows the last saved data.
- The phone's location needs the location permission. Without it the app uses the city in Settings.
- Android sets the 30 minute widget update. The system can delay it when the phone is asleep.

## Note

Personal project. The data belongs to Open-Meteo.
