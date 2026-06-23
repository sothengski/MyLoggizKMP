# MyLoggizKMP

A Kotlin Multiplatform (KMP) project targeting **Android** and **iOS**, built with Compose Multiplatform and shared UI logic.

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin 2.4.0 |
| UI | Compose Multiplatform 1.11.1 |
| Architecture | ViewModel + Lifecycle (Androidx) |
| Android min SDK | 24 |
| Android target SDK | 36 |
| iOS targets | iosArm64, iosSimulatorArm64 |

## Project Structure

```
MyLoggizKMP/
├── androidApp/         # Android application entry point
├── iosApp/             # iOS application entry point (Xcode project)
└── shared/             # Shared KMP module
    └── src/
        ├── commonMain/ # Shared code for all platforms
        ├── androidMain/ # Android-specific implementations
        ├── iosMain/    # iOS-specific implementations
        ├── commonTest/ # Shared tests
        └── androidHostTest/ # Android host tests
```

## Getting Started

### Prerequisites

- [Android Studio](https://developer.android.com/studio) (Hedgehog or later)
- [Xcode](https://developer.apple.com/xcode/) 15+ (for iOS)
- JDK 11+
- Kotlin Multiplatform plugin installed in Android Studio

### Run the Android App

```bash
./gradlew :androidApp:assembleDebug
```

Or use the run configuration in Android Studio.

### Run the iOS App

Open `iosApp/iosApp.xcodeproj` in Xcode and run the target on a simulator or device.

## Running Tests

```bash
# Android (host) tests
./gradlew :shared:testAndroidHostTest

# iOS simulator tests
./gradlew :shared:iosSimulatorArm64Test
```

## Learn More

- [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)
- [Compose Multiplatform](https://www.jetbrains.com/lp/compose-multiplatform/)
