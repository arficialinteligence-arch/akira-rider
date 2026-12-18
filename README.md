# Akira Rider - Royal Enfield Companion App

A modern, Akira-themed Android app for Royal Enfield motorcycles that fixes all the connectivity, GPS, and background tracking issues of the official app.

## 🎯 Project Overview

**Akira Rider** is a complete rewrite of the Royal Enfield companion app with:
- **Rock-solid BLE connectivity** with exponential backoff reconnection
- **Multi-navigator support** (Google Maps, Waze, OsmAnd, Offline)
- **True background tracking** with Foreground Services
- **Akira anime aesthetic** with cyberpunk neon theme
- **OEM-compatible diagnostics** preserving original bike recognition

## 🏗️ Architecture

```
AkiraRider/
├── app/                    # Main application module
├── core/
│   ├── data/              # Room DB, DataStore, Repositories
│   ├── domain/            # Use Cases, Repository Interfaces
│   └── presentation/      # Compose UI Components, Theme
└── features/
    ├── connectivity/      # BLE Connection Management
    ├── navigation/        # Multi-navigator + Background GPS
    ├── trips/             # Trip Recording & History
    ├── diagnostics/       # OEM Bike Diagnostics
    └── theming/           # Akira Theme System
```

## 🛠️ Tech Stack

| Layer | Technology |
|-------|------------|
| **Language** | Kotlin 2.0 |
| **UI** | Jetpack Compose + Material3 |
| **Architecture** | Clean Architecture + MVVM |
| **DI** | Hilt |
| **Database** | Room + SQLDelight |
| **Async** | Coroutines + Flow |
| **Network** | Retrofit + OkHttp + Ktor |
| **BLE** | Android Bluetooth APIs |
| **Location** | FusedLocationProvider |
| **Serialization** | Kotlinx Serialization + Protobuf |
| **Image Loading** | Coil |
| **Testing** | JUnit5 + MockK + Turbine + Compose Test |

## ✨ Key Features

### 🔗 BLE Connectivity (Fixed)
- Exponential backoff reconnection (1s → 2s → 4s → 8s... max 30s)
- Max 10 reconnection attempts before giving up
- Preserves original OEM UUIDs and handshake protocol
- Foreground service for persistent connection
- Boot receiver auto-restart

### 🗺️ Navigation (Multi-Provider)
- **Google Maps** (online + offline maps)
- **Waze** (community alerts, traffic)
- **OsmAnd** (fully offline, OpenStreetMap)
- **Offline-only mode** (cached maps)
- Background GPS with screen off
- Configurable update intervals (1-30s)
- Avoid tolls/highways options

### 🏍️ Trip Recording
- Foreground service for uninterrupted recording
- GPS track + telemetry snapshots
- Offline-first with WiFi sync
- Export to JSON/GPX
- Statistics dashboard

### 🔧 Diagnostics (OEM Compatible)
- Real-time engine, electrical, brakes, suspension
- Preserves original bike recognition (same UUIDs)
- OEM command protocol intact
- Error code reading/clearing
- Health scoring system

### 🎨 Akira Theme
- Dark cyberpunk aesthetic
- 6 neon accent colors (Red, Cyan, Green, Amber, Pink, Purple)
- Custom animations with reduced motion support
- Font scaling (80%-140%)
- Material3 compliant

## 🚀 Getting Started

### Prerequisites
- Android Studio Koala+ (2024.1+)
- JDK 17
- Android SDK 34
- Royal Enfield motorcycle with BLE

### Build
```bash
./gradlew assembleDebug
```

### Run Tests
```bash
./gradlew test
./gradlew connectedAndroidTest
```

## 📱 Permissions Required

```xml
<!-- Bluetooth -->
<uses-permission android:name="android.permission.BLUETOOTH_CONNECT" />
<uses-permission android:name="android.permission.BLUETOOTH_SCAN" />

<!-- Location -->
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_BACKGROUND_LOCATION" />

<!-- Foreground Services -->
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_LOCATION" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_BLUETOOTH" />

<!-- Others -->
<uses-permission android:name="android.permission.WAKE_LOCK" />
<uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
```

## 🏗️ Project Structure Details

### Core Data Layer
- `BikeProfileEntity` - Bike info + BLE config
- `BikeTelemetryEntity` - Real-time sensor data
- `TripEntity` - Complete trip records
- `TripWaypointEntity` - GPS waypoints
- Room DAOs with Flow observables

### Domain Layer (Use Cases)
- `ConnectivityUseCase` - BLE connection management
- `NavigationUseCase` - Multi-provider navigation
- `TripTrackingUseCase` - Trip recording lifecycle
- `BikeDiagnosticsUseCase` - Real-time health monitoring
- `ThemingUseCase` - Akira theme preferences

### Presentation Layer
- `AkiraTheme` - Material3 theme with cyberpunk colors
- `CyberCard` - Glowing card component
- `GlowButton` / `OutlinedGlowButton` - Neon buttons
- `NeonProgressRing` - Animated progress indicator
- `StatusIndicator` - Pulsing status dots

### Services
- `BleConnectionService` - Persistent BLE connection
- `LocationTrackingService` - Background GPS
- `TripRecordingService` - Trip recording

## 🎨 Customization

### Theme Colors
Edit `ThemingUseCase.kt` to modify the Akira palette:
```kotlin
val AKIRA_RED = Color(0xFFFF0033)
val NEON_CYAN = Color(0xFF00FFFF)
// ... etc
```

### BLE UUIDs
Configure in `BikeProfile` entity or via bike pairing flow.

## 📄 License

MIT License - Open source, modify freely.

## 🤝 Contributing

1. Fork the repo
2. Create feature branch
3. Follow Clean Architecture patterns
4. Add tests for new features
5. Submit PR

---

**Built with 💙 for Royal Enfield riders who want their bike app to actually work.**

*"La máquina no miente. Solo dice la verdad que no quieres oír."* — AKIRA