# MyLoggiz KMP

A production-ready **Kotlin Multiplatform** task-management app targeting **Android** and **iOS**, built with Compose Multiplatform and fully shared UI logic.

[![CI](https://github.com/your-org/MyLoggizKMP/actions/workflows/ci.yml/badge.svg)](https://github.com/your-org/MyLoggizKMP/actions/workflows/ci.yml)

---

## Features

| Feature      | Details                                                                                                                                                             |
| ------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Auth         | Sign In · Sign Up · Forgot Password                                                                                                                                 |
| Tasks        | Create · Edit · Detail · Delete · Toggle complete · Search · Multi-category filter · Status filter (All / Pending / Completed) · Reminder + notification preference |
| Categories   | Create · Edit · Detail · Delete · Search · Custom color · Custom emoji icon                                                                                         |
| Settings     | User profile (name, email, initials avatar, edit dialog) · Theme (System / Light / Dark) · Language (English / French / Khmer)                                      |
| Navigation   | State-based backstack · Deep links (`myloggiz://login`, `myloggiz://home`)                                                                                          |
| Responsive   | Adaptive layout (compact < 600 dp · medium < 840 dp · expanded ≥ 840 dp)                                                                                            |
| i18n         | English · Français · ខ្មែរ                                                                                                                                          |
| Environments | Dev · Staging · Production — values loaded from `.env`, injected via `BuildConfig`                                                                                  |

---

## Tech Stack

| Layer              | Technology                                                       |
| ------------------ | ---------------------------------------------------------------- |
| Language           | Kotlin 2.4.0                                                     |
| UI                 | Compose Multiplatform 1.11.1                                     |
| Design system      | Material 3 1.11.0-alpha07                                        |
| Architecture       | MVI + Clean Architecture                                         |
| State management   | `StateFlow` / `SharedFlow` + `ViewModel`                         |
| DI                 | Manual `AppModule` singleton                                     |
| Local DB           | In-memory repositories (interface-ready for SQLDelight)          |
| Time               | `kotlin.time.Clock.System` (multiplatform, no platform bridging) |
| Tests              | `kotlin.test` + `kotlinx-coroutines-test`                        |
| CI                 | GitHub Actions                                                   |
| Android min SDK    | 24                                                               |
| Android target SDK | 36                                                               |
| iOS targets        | `iosArm64` · `iosSimulatorArm64`                                 |

---

## Architecture

```
┌─────────────────────────────────────────────────────┐
│                     UI Layer (MVI)                  │
│  State  ◄──  ViewModel  ◄──  Intent                 │
└───────────────────┬─────────────────────────────────┘
                    │ use cases
┌───────────────────▼─────────────────────────────────┐
│                   Domain Layer                      │
│  Model  (BaseModel · Task · Category · User)        │
│  Repository interfaces                              │
│  Use cases  (one class per operation)               │
└───────────────────┬─────────────────────────────────┘
                    │ implementations
┌───────────────────▼─────────────────────────────────┐
│                   Data Layer                        │
│  TaskRepositoryImpl      (in-memory → SQLDelight)   │
│  CategoryRepositoryImpl                             │
│  UserRepositoryImpl                                 │
└─────────────────────────────────────────────────────┘
```

### MVI Flow

```
User action  →  dispatch(Intent)  →  ViewModel reduces  →  new State  →  UI recomposes
                                                    └──►  one-shot effect via SharedFlow
```

---

## Credential & Environment Pipeline

Secrets never live in source code. The chain is:

```
.env  (gitignored)
  └─ DEV_API_BASE_URL / DEV_API_KEY / …
       │
       │  build.gradle.kts reads .env at Gradle sync
       ▼
  BuildConfig  (generated, never committed)
       │
       │  MainActivity.kt reads BuildConfig on app launch
       ▼
  AppConfig  (shared KMP object, read anywhere in shared code)
       └─ apiBaseUrl · apiKey · environment · isDebug
```

### `.env` keys

| Key                    | Used for                            |
| ---------------------- | ----------------------------------- |
| `DEV_API_BASE_URL`     | Dev flavor API base URL             |
| `STAGING_API_BASE_URL` | Staging flavor API base URL         |
| `PROD_API_BASE_URL`    | Production flavor API base URL      |
| `DEV_API_KEY`          | Dev API key                         |
| `STAGING_API_KEY`      | Staging API key                     |
| `PROD_API_KEY`         | Production API key                  |
| `KEYSTORE_PATH`        | Path to Android release keystore    |
| `KEYSTORE_PASSWORD`    | Keystore password                   |
| `KEY_ALIAS`            | Key alias inside the keystore       |
| `KEY_PASSWORD`         | Key password                        |
| `FCM_SERVER_KEY`       | Firebase Cloud Messaging server key |

Copy `.env.example` to `.env` and fill in real values. `.env` is gitignored; `.env.example` is committed with empty values as a template.

### Using `AppConfig` in shared code

```kotlin
// Read from anywhere in commonMain
val url  = AppConfig.apiBaseUrl       // "https://dev-api.myloggiz.com"
val key  = AppConfig.apiKey           // injected from .env
val dbg  = AppConfig.isDebug          // true unless env == "prod"
```

### iOS setup

Call this in `MainViewController.kt` before `App()`:

```kotlin
AppConfig.environment = "dev"   // or "staging" / "prod"
AppConfig.apiBaseUrl  = "https://dev-api.example.com"
AppConfig.apiKey      = "your_ios_api_key"
```

---

## Project Structure

```
MyLoggizKMP/
├── .env                            # Real secrets — gitignored
├── .env.example                    # Template — committed, empty values
├── .github/workflows/ci.yml        # CI pipeline (5 jobs)
├── androidApp/
│   ├── build.gradle.kts            # Reads .env → BuildConfig fields
│   └── src/main/kotlin/.../
│       └── MainActivity.kt         # Injects BuildConfig → AppConfig
├── iosApp/                         # Xcode project
└── shared/src/
    ├── androidMain/                # Android actuals (UUID)
    ├── iosMain/                    # iOS actuals (UUID via NSUUID)
    ├── commonMain/kotlin/.../
    │   ├── Platform.kt             # expect uuid(); currentTimeMillis() via kotlin.time.Clock
    │   ├── App.kt                  # Root composable, full screen graph
    │   ├── core/
    │   │   ├── config/AppConfig.kt # Runtime-injected environment config
    │   │   ├── i18n/Strings.kt     # 100+ localised strings (EN / FR / KH)
    │   │   ├── navigation/Screen.kt
    │   │   ├── responsive/WindowSize.kt
    │   │   └── theme/AppTheme.kt
    │   ├── domain/
    │   │   ├── model/              # BaseModel · Task · Category · User
    │   │   ├── repository/         # Pure Kotlin interfaces
    │   │   └── usecase/            # One class per operation (13 total)
    │   ├── data/repository/        # In-memory implementations
    │   ├── di/AppModule.kt         # Manual DI wiring + ViewModel factories
    │   └── ui/
    │       ├── auth/               # Login · Signup · ForgotPassword
    │       ├── components/         # AppTopBar · SearchBar · EmojiCard · ConfirmDeleteDialog · …
    │       └── home/
    │           ├── task/           # TaskScreen · TaskDetail · AddEditTask
    │           ├── category/       # CategoryScreen · CategoryDetail · AddEditCategory
    │           └── settings/       # SettingScreen (profile + theme + language)
    └── commonTest/                 # 15 unit tests across 3 test classes
```

---

## Domain Models

### BaseModel

```kotlin
data class BaseModel(
    val createdAt: Long = currentTimeMillis(),
    val updatedAt: Long = currentTimeMillis(),
    val deletedAt: Long? = null,            // null = active, non-null = soft-deleted
) {
    val isDeleted: Boolean get() = deletedAt != null
    fun markDeleted(): BaseModel = copy(deletedAt = currentTimeMillis(), updatedAt = currentTimeMillis())
    fun markUpdated(): BaseModel = copy(updatedAt = currentTimeMillis())
}
```

### Task

```kotlin
data class Task(
    val id: String = uuid(),
    val name: String,
    val description: String = "",
    val imageThumbnail: String? = null,
    val images: List<String> = emptyList(),
    val isActive: Boolean = true,
    val categoryIds: List<String> = emptyList(),
    val isComplete: Boolean = false,
    val reminderDateTime: Long? = null,
    val notificationMinutesBefore: Int? = null,
    val base: BaseModel = BaseModel(),
)
```

### Category

```kotlin
data class Category(
    val id: String = uuid(),
    val name: String,
    val description: String = "",
    val color: String = "#6200EE",      // hex string, parsed to Compose Color at UI layer
    val iconThumbnail: String = "📁",   // emoji
    val isActive: Boolean = true,
    val base: BaseModel = BaseModel(),
)
```

### User

```kotlin
data class User(
    val id: String = "local_user",
    val name: String = "",
    val email: String = "",
    val profilePictureUrl: String? = null,
)
```

---

## Environments

Three build flavours in `androidApp/build.gradle.kts`, all values sourced from `.env`:

| Flavour   | App ID suffix | `.env` URL key         |
| --------- | ------------- | ---------------------- |
| `dev`     | `.dev`        | `DEV_API_BASE_URL`     |
| `staging` | `.staging`    | `STAGING_API_BASE_URL` |
| `prod`    | _(none)_      | `PROD_API_BASE_URL`    |

---

## Getting Started

### Prerequisites

- Android Studio Meerkat or later
- Xcode 16+ (for iOS builds)
- JDK 17+
- Kotlin Multiplatform plugin

### 1 — Configure environment

```bash
cp .env.example .env
# Open .env and fill in your API URLs and keys
```

### 2 — Run Android (dev debug)

```bash
./gradlew :androidApp:assembleDevDebug
# Install directly on a connected device
./gradlew :androidApp:installDevDebug
```

### 3 — Run iOS

```bash
# Build shared framework
./gradlew :shared:linkDebugFrameworkIosSimulatorArm64
# Then open iosApp/iosApp.xcodeproj in Xcode and run
```

### Test Deep Links (Android)

```bash
adb shell am start -W \
  -a android.intent.action.VIEW \
  -d "myloggiz://home" \
  com.example.myloggizkmp.dev
```

---

## Running Tests

```bash
# All shared tests (Android JVM host + iOS simulator)
./gradlew :shared:allTests

# Android host tests only
./gradlew :shared:testAndroidHostTest

# iOS simulator tests only
./gradlew :shared:iosSimulatorArm64Test
```

### Test coverage

| Test class                | Tests | What it covers                                                      |
| ------------------------- | ----- | ------------------------------------------------------------------- |
| `TaskStateFilterTest`     | 8     | All / Pending / Completed filter, search, category filter, combined |
| `CategoryStateFilterTest` | 4     | Empty query, case-insensitive name, description search, no match    |
| `BaseModelTest`           | 3     | New not deleted, `markDeleted`, `markUpdated`                       |

---

## CI/CD

The GitHub Actions pipeline (`.github/workflows/ci.yml`) runs on every push and PR to `main` / `develop`:

| Job                         | Runner   | What it does                            |
| --------------------------- | -------- | --------------------------------------- |
| `test-shared`               | ubuntu   | Runs all `commonTest` unit tests        |
| `build-android`             | ubuntu   | Assembles `devDebug` APK                |
| `test-android-instrumented` | ubuntu   | Android host tests (push only)          |
| `build-ios`                 | macos-15 | Links debug framework for iOS simulator |
| `lint-android`              | ubuntu   | Android Lint on `devDebug`              |

Gradle caches are keyed on `**/*.gradle.kts` + `libs.versions.toml` hashes. In-progress runs are cancelled when a newer commit arrives on the same branch.

---

## Roadmap

- [ ] SQLDelight integration (replace in-memory repositories with persistent storage)
- [ ] REST API integration (Ktor client, connect to `AppConfig.apiBaseUrl`)
- [ ] Offline sync with conflict resolution
- [ ] Push notifications (AlarmManager on Android · UNUserNotificationCenter on iOS)
- [ ] Image picker (camera + gallery via `expect/actual`)
- [ ] Date/time picker for task reminders (Material3 `DatePickerDialog` + `TimePickerDialog`)
- [ ] `proguard-rules.pro` for release builds
- [ ] Web target (Compose for Web / WASM)

---

## Learn More

- [Kotlin Multiplatform docs](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)
- [Compose Multiplatform](https://www.jetbrains.com/lp/compose-multiplatform/)
- [Material 3](https://m3.material.io/)
