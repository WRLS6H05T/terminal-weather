<div align="center">

  <h1>Terminal Weather</h1>

  <p><b>Android weather app and home screen widget with three themes: terminal, colored and greyscale.</b></p>

  <p>
    <a href="https://github.com/WRLS6H05T/terminal-weather/releases/download/build-1/terminal-weather-1.0.apk"><b>Download APK</b></a> &nbsp;·&nbsp; <a href="#themes">Themes</a> &nbsp;·&nbsp; <a href="#widget">Widget</a> &nbsp;·&nbsp; <a href="#build-it-yourself">Build</a>
  </p>

</div>

---

## Download

**Release link (tag `build-1`), open it on the phone or right-click → Save link as:**

<https://github.com/WRLS6H05T/terminal-weather/releases/download/build-1/terminal-weather-1.0.apk>

**Raw link from the repo:**

<https://github.com/WRLS6H05T/terminal-weather/raw/main/dist/terminal-weather-1.0.apk>

Same file, other paths:

- `https://raw.githubusercontent.com/WRLS6H05T/terminal-weather/main/dist/terminal-weather-1.0.apk`
- Release page: <https://github.com/WRLS6H05T/terminal-weather/releases/tag/build-1>
- Repo page: <https://github.com/WRLS6H05T/terminal-weather>
- File in the repo: [`dist/terminal-weather-1.0.apk`](dist/terminal-weather-1.0.apk)

> `terminal-weather-1.0.apk` · signed · Android 7.0+ · package `com.freebuff.terminalweather` · 5.7 MB
> SHA-256 `96431b5cc4f5065db57fcb466ef25ef770879fc7f6cd07ed84dc558a421b9ef8` — compare the file before you install it: `sha256sum terminal-weather-1.0.apk`, or `certutil -hashfile terminal-weather-1.0.apk SHA256` on Windows.

Or copy the file to the phone and open it. Android asks once to allow installs from this source.

With a cable:

```bash
adb install dist/terminal-weather-1.0.apk
```

The debug build has a different signature. If you installed that one first, remove the app before you install this APK.

## What it does

- Shows the current temperature, the condition, the place, the felt temperature, the humidity and the wind speed.
- Pulls the weather from [Open-Meteo](https://open-meteo.com) — no key, no account, no cloud login.
- Uses the phone's location if you allow it, else the city you type in Settings.
- Refreshes when you open the app, when you tap **Refresh**, and every 30 minutes from the widget.
- Works offline with the last data it saved, and says when that data is from.

## Themes

Open **Settings** and tap a theme:

| Theme | Look |
| --- | --- |
| **Terminal** | Green on black, monospace text, `> ` prompts and a cursor. Like an old terminal. |
| **Colored** | Blue sky panel, white cards, rounded corners, normal text. |
| **Greyscale** | Grey paper, black text, no color at all, monospace labels. |

The setting is saved, so the app opens in the same theme. The widget follows the same theme.

## Widget

Long-press the home screen → **Widgets** → **Terminal Weather** → drag it out. It is 4×2.

The widget shows only two things:

1. The weather: temperature, condition and place.
2. The time it was last refreshed, for example `Updated 20:27`.

The colors and the font follow the theme in the app. The widget refreshes with the app, and on its own every 30 minutes.

## Files

```
app/src/main/java/com/freebuff/terminalweather/   Kotlin sources (UI, weather, settings, widget)
app/src/main/res/layout/                          widget layouts (one for the mono theme)
app/src/main/res/drawable/                        widget backgrounds
dist/terminal-weather-1.0.apk                     signed, installable build
keystore/terminalweather.jks                      signing key (alias and passwords: terminalweather)
site/                                             small download page (optional)
```

## Build it yourself

You need the Android SDK (platform 34) and JDK 17 or 21. AGP 8.7 does not run on JDK 25.
`gradle.properties` points Gradle at the JDK 21 install on this PC. Change `org.gradle.java.home` if yours is elsewhere.

```bash
./gradlew assembleRelease
cp app/build/outputs/apk/release/app-release.apk dist/terminal-weather-1.0.apk
```

`keystore/terminalweather.jks` signs the APK. Keep it if you want later builds to install over this one.

## Limits

- The weather comes from one free service. If Open-Meteo is down, the app shows the last saved data.
- The phone's location needs the location permission. Without it the app uses the city in Settings.
- Android sets the 30 minute widget update. The system can delay it when the phone is asleep.

## Note

Personal project. The data belongs to Open-Meteo.
