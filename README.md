# Find Fish (கடல் டைடு)

Native Android app built with **Kotlin + Jetpack Compose + Material 3** for planning fishing trips in advance using **100% free, zero-API-key services**.

## Features

- **Low Tide & High Tide Forecast (`டைடு`):**
  - Hourly sea-level tide curve (`Open-Meteo Marine API`) with detected High/Low tide times & heights
  - 7-day forecast selector strip
  - Daily **Fishing Activity Score (0–100%)** combining Moon/Solunar phase (35%), Tide range & flow (30%), Wind/Waves (25%), and Barometric pressure trend (10%)
  - Major & Minor **Solunar feeding windows** shaded right on the tide chart
- **Satellite Map, Saved Points & Animated Wind Arrows (`மேப்`):**
  - **Esri World Imagery Satellite View** default (with 1-tap switch to OpenStreetMap Street view)
  - **Animated directional wind flow arrows** moving from exact wind origin → destination, scaled by speed & color-coded by strength
  - Live wind direction badge (e.g., `14 km/h • NE → SW`)
  - Search any coastal town/beach (`Open-Meteo Geocoding API`)
  - Tap or long-press anywhere to drop a pin, save it with a **name, category (Beach / Harbour / Rocks / Deep Sea / River), and notes**, and see all saved fishing points directly as map pins
  - Built-in **Side Navigation Drawer** (`☰` or swipe from left edge) listing all saved fishing points with quick jump-to-map & delete
  - **Horizontal swipe navigation** between `டைடு ⇄ மேப் ⇄ காற்று ⇄ சந்திரன்` (auto-locks swipe while panning inside the Map tab)
- **Wind, Waves & Sea Safety (`காற்று`):**
  - Live wind compass, max wind & gusts, wave height, barometric pressure, safety status (`Safe / Moderate / Caution`), 24h wind chart, and hourly breakdown
- **30-Day Moon Calendar (`சந்திரன்`):**
  - Full monthly lunar calendar drawn locally (no API key needed) with moon phase disc, illumination %, moonrise/moonset, and ranked **Best Fishing Days This Month** (combining live tide+wind score for the next 7 days and lunar/solunar forecast for the rest of the month)
- **Fishing Gear & Trip Checklist (`கியர்`):**
  - Smart gear tips matched automatically to live wind speed, tide swing, wave height, and moon phase
  - Persistent fishing trip checklist (add custom items, check off packed gear, reset for the next trip)
- **Bilingual UI:** One-tap **தமிழ் / EN** toggle in the top bar

## Free APIs / Services Used (No API Keys Required)

- [Open-Meteo Marine API](https://open-meteo.com/en/docs/marine-weather-api) (`sea_level_height_msl`, `wave_height`, `wave_period`, `wave_direction`)
- [Open-Meteo Weather Forecast API](https://open-meteo.com/en/docs) (`wind_speed_10m`, `wind_direction_10m`, `wind_gusts_10m`, `pressure_msl`, `temperature_2m`, `sunrise`, `sunset`)
- [Open-Meteo Geocoding API](https://open-meteo.com/en/docs/geocoding-api)
- **OSMDroid** with **Esri World Imagery** satellite tiles & **OpenStreetMap** street tiles

> **Note:** Open-Meteo's `sea_level_height_msl` is a global ocean model (approx. coastal tide curve). Exact local harbour chart-datum heights may vary slightly from official port tide tables.

## How to Build & Download the APK

### Option 1: Build APK in the Cloud (No Android Studio Needed)
This project includes a ready-made GitHub Actions workflow (`.github/workflows/build-apk.yml`).
1. Create a free repository on GitHub and push/upload this folder (`Project Hunt`).
2. Open the **Actions** tab on GitHub — **Build Fine Fish APK** runs automatically (or click **Run workflow**).
3. Once green, download **`FineFish-debug-apk`** (`app-debug.apk`) and install it on your Android phone.

### Option 2: Build Locally in Android Studio
1. Install **Android Studio** (includes JDK 17+ and Android SDK 35).
2. Open this folder (`/Users/annadurai/Downloads/Project Hunt`).
3. Wait for Gradle Sync to finish (it downloads Gradle 8.9 and dependencies automatically).
4. Run on an Android phone or emulator (API 26+), or generate an APK via **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
