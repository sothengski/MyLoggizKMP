<p align="center">
  <img src="design/brand/myloggiz-logo.png" alt="MyLoggiz" width="320">
</p>

# MyLoggiz

A **local-first Markdown notes app** for Android and iOS, built with Kotlin Multiplatform and Compose Multiplatform.

Write notes in Markdown, read them formatted, and find any note fast through search. MyLoggiz runs fully offline: no account, no server, no sync. Notes live on the device and can be imported or exported one at a time as plain `.md` files.

[![CI](https://github.com/sothengski/MyLoggizKMP/actions/workflows/ci.yml/badge.svg)](https://github.com/sothengski/MyLoggizKMP/actions/workflows/ci.yml)

---

## Screenshots

### Android

<table>
  <tr>
    <th>Notes list</th><th>Edit</th><th>Preview</th><th>Search</th><th>Delete</th>
  </tr>
  <tr>
    <td><img src="docs/screenshots/android/light/notes-list.png" alt="Android notes list, light theme" width="160"></td>
    <td><img src="docs/screenshots/android/light/note-edit.png" alt="Android note in edit mode with the formatting toolbar, light theme" width="160"></td>
    <td><img src="docs/screenshots/android/light/note-preview.png" alt="Android note in preview mode with a checklist, light theme" width="160"></td>
    <td><img src="docs/screenshots/android/light/search.png" alt="Android search results with highlighted matches, light theme" width="160"></td>
    <td><img src="docs/screenshots/android/light/delete-dialog.png" alt="Android delete confirmation dialog, light theme" width="160"></td>
  </tr>
</table>

<details>
<summary>Dark theme</summary>

<table>
  <tr>
    <th>Notes list</th><th>Edit</th><th>Preview</th><th>Search</th><th>Delete</th>
  </tr>
  <tr>
    <td><img src="docs/screenshots/android/dark/notes-list.png" alt="Android notes list, dark theme" width="160"></td>
    <td><img src="docs/screenshots/android/dark/note-edit.png" alt="Android note in edit mode with the formatting toolbar, dark theme" width="160"></td>
    <td><img src="docs/screenshots/android/dark/note-preview.png" alt="Android note in preview mode with a checklist, dark theme" width="160"></td>
    <td><img src="docs/screenshots/android/dark/search.png" alt="Android search results with highlighted matches, dark theme" width="160"></td>
    <td><img src="docs/screenshots/android/dark/delete-dialog.png" alt="Android delete confirmation dialog, dark theme" width="160"></td>
  </tr>
</table>

</details>

### iOS

<table>
  <tr>
    <th>Notes list</th><th>Edit</th><th>Preview</th><th>Search</th><th>Delete</th>
  </tr>
  <tr>
    <td><img src="docs/screenshots/ios/light/notes-list.png" alt="iOS notes list with pinned tiles, light theme" width="160"></td>
    <td><img src="docs/screenshots/ios/light/note-edit.png" alt="iOS note in edit mode with the formatting toolbar, light theme" width="160"></td>
    <td><img src="docs/screenshots/ios/light/note-preview.png" alt="iOS note in preview mode with a checklist, light theme" width="160"></td>
    <td><img src="docs/screenshots/ios/light/search.png" alt="iOS search results with a highlighted title match, light theme" width="160"></td>
    <td><img src="docs/screenshots/ios/light/delete-dialog.png" alt="iOS delete confirmation dialog, light theme" width="160"></td>
  </tr>
</table>

<details>
<summary>Dark theme</summary>

<table>
  <tr>
    <th>Notes list</th><th>Edit</th><th>Preview</th><th>Search</th><th>Delete</th>
  </tr>
  <tr>
    <td><img src="docs/screenshots/ios/dark/notes-list.png" alt="iOS notes list with pinned tiles, dark theme" width="160"></td>
    <td><img src="docs/screenshots/ios/dark/note-edit.png" alt="iOS note in edit mode with the formatting toolbar, dark theme" width="160"></td>
    <td><img src="docs/screenshots/ios/dark/note-preview.png" alt="iOS note in preview mode with a checklist, dark theme" width="160"></td>
    <td><img src="docs/screenshots/ios/dark/search.png" alt="iOS search results with a highlighted title match, dark theme" width="160"></td>
    <td><img src="docs/screenshots/ios/dark/delete-dialog.png" alt="iOS delete confirmation dialog, dark theme" width="160"></td>
  </tr>
</table>

</details>

---

## Features

| Area | What it does |
| --- | --- |
| **Managing notes** | Create a note in one tap · autosave while typing (no save button) · list sorted by last edited · pin notes to the top · delete with a confirmation that names the note |
| **Writing in Markdown** | Raw Markdown editor (headings, bold, italic, lists, checklists, quotes, code blocks, web links) · formatting toolbar above the keyboard that wraps the selection where it applies · edit / preview toggle · tickable checklists and tappable links in preview |
| **Search** | Full-text search over titles and note text · title matches rank first · snippets with the matches highlighted |
| **Import / export** | Import a single `.md` file from the notes list as a new note · export any note as a single `.md` file named after its title |
| **General** | Sample notes on first launch · light and dark theme (follows the system until you pick one with the sun/moon button on the notes list) · helpful empty states |

The app has three screens (Notes list, Note, Search) and one dialog (Delete confirmation).

The full behaviour, including what is deliberately **out of scope** (sync, tags, folders, attachments, wiki links, version history, bulk import/export, encryption, …), is in the **[feature specification](MyLoggiz-Feature-Specification.md)**.

---

## Tech stack

Versions live only in [`gradle/libs.versions.toml`](gradle/libs.versions.toml).

| Concern | Library |
| --- | --- |
| Language & targets | Kotlin Multiplatform — Android (minSdk 26, target/compile SDK 36) and iOS (`iosArm64`, `iosSimulatorArm64`) |
| UI | Compose Multiplatform, Material 3 as the component base, restyled to the Pocket design system |
| Architecture | MVI (State / Action / Event + ViewModel), feature-first modules with `presentation` → `domain` ← `data` |
| DI | Koin |
| Lifecycle & navigation | JetBrains multiplatform lifecycle, saved state and type-safe `navigation-compose` |
| Local database | Room KMP with the bundled SQLite driver (KSP) |
| Markdown | JetBrains Markdown (`org.jetbrains:markdown`) |
| Time | `kotlin.time.Clock` and kotlinx-datetime |
| Serialization | KotlinX Serialization |
| Async | Coroutines + Flow |
| Resources | Compose Multiplatform resources (strings, bundled fonts, drawables) |
| File import / export | No library: hand-written `expect`/`actual` over Android's Storage Access Framework and iOS's `UIDocumentPickerViewController` |
| Testing | `kotlin.test`, AssertK, Turbine, `kotlinx-coroutines-test` (all in `commonTest`) |
| Build | Gradle 9, AGP KMP library plugin, convention plugins in `build-logic/` |

---

## Project structure

```
MyLoggizKMP/
├── androidApp/                 Thin Android shell: MainActivity, Application (starts Koin), manifest, launcher icons
├── composeApp/                 App shell: App(), Koin start, nav host, theme wiring, iOS MainViewController
├── iosApp/                     Xcode entry point (iOSApp.swift starts Koin)
├── core/
│   ├── domain/                 Shared models, repository interfaces, Result / DataError
│   ├── database/               Room database (notes table), entities, DAOs, migrations, exported schemas
│   ├── data/                   Repository implementations, mappers, stored theme setting
│   ├── files/                  File open / save launchers (SAF on Android, document picker on iOS)
│   ├── presentation/           UiText, ObserveAsEvents, shared UI helpers
│   └── designsystem/           Pocket theme, tokens, fonts, icons, components, Markdown rendering
├── feature/
│   ├── myloggiz/{domain,data,presentation}   Notes list, note screen, pin, delete, import / export
│   └── search/{domain,data,presentation}     Search screen and matcher
├── build-logic/convention/     Gradle convention plugins
├── design/                     Pocket design system, clickable prototypes, brand assets
└── MyLoggiz-Feature-Specification.md
```

Packages follow `com.sothengski.myloggiz` + the module path, e.g. `:feature:search:presentation` → `com.sothengski.myloggiz.feature.search.presentation`.

---

## Design

All UI comes from the **MyLoggiz Pocket** design system in [`design/pocket/`](design/pocket/).

**Browse it online:**

| Page | What it shows |
| --- | --- |
| [Design system](https://sothengski.github.io/MyLoggizKMP/index.html) | Principles, tokens and every component with a live preview |
| [Notes list](https://sothengski.github.io/MyLoggizKMP/notes-list.html) | Clickable prototypes of the notes list and its states |
| [Note](https://sothengski.github.io/MyLoggizKMP/note.html) | Clickable prototypes of the note screen (write and read modes) |
| [Search](https://sothengski.github.io/MyLoggizKMP/search.html) | Clickable prototypes of the search screen and its states |

In the repository:

- [`design/pocket/README.md`](design/pocket/README.md) — principles, content and voice, type, colour, spacing, iconography and how it maps to Compose.
- `design/pocket/components/<Name>/` — one folder per component with its anatomy, states and rules.
- [`design/pocket/index.html`](design/pocket/index.html) — the same docs and prototypes, to open locally in a browser.
- [`design/brand/`](design/brand/) — logo and app icon.

<table>
  <tr>
    <th>Design-system docs</th><th>Clickable screen prototypes</th>
  </tr>
  <tr>
    <td><a href="https://sothengski.github.io/MyLoggizKMP/index.html"><img src="docs/screenshots/design-system.png" alt="MyLoggiz Pocket design-system docs: overview and principles" width="420"></a></td>
    <td><a href="https://sothengski.github.io/MyLoggizKMP/notes-list.html"><img src="docs/screenshots/design-prototype.png" alt="Notes list prototypes in the design docs" width="420"></a></td>
  </tr>
</table>

---

## Getting started

### Prerequisites

- JDK 17+
- Android SDK with API 36
- Xcode 26+ for iOS builds (Compose Multiplatform 1.11 links against the iOS 26 SDK; the app's deployment target is iOS 18.2)
- An Apple Silicon Mac for the iOS simulator (only the `arm64` simulator is built)

No API keys or `.env` file are needed: the app has no backend.

### Android

```bash
./gradlew :androidApp:assembleDebug
./gradlew :androidApp:installDebug   # install on a connected device or emulator
```

### iOS

```bash
# Fast check: link the shared framework for the simulator
./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64

# Full build of the Xcode project
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -configuration Debug \
  -sdk iphonesimulator -destination 'generic/platform=iOS Simulator' ARCHS=arm64 \
  CODE_SIGNING_ALLOWED=NO build -quiet
```

Or open `iosApp/iosApp.xcodeproj` in Xcode and run. To run on a device, create `iosApp/Configuration/Config.local.xcconfig` (gitignored) with your Apple Developer Team ID:

```
DEVELOPMENT_TEAM = <your team ID>
```

[`Config.xcconfig`](iosApp/Configuration/Config.xcconfig) includes it when present. Set the team there rather than in Xcode's *Signing & Capabilities* tab, which writes it into the committed `project.pbxproj`.

---

## Tests

Local unit tests live in each module's `commonTest` and run on the Android host JVM and the iOS simulator:

```bash
./gradlew testAndroidHostTest iosSimulatorArm64Test
```

UI, instrumented, integration and end-to-end tests are out of scope for this project.

---

## CI

[`.github/workflows/ci.yml`](.github/workflows/ci.yml) runs on every push and pull request to `main` and `develop`:

| Job | Runner | What it does |
| --- | --- | --- |
| `test-unit` | ubuntu | Unit tests on the Android host JVM |
| `build-android` | ubuntu | Builds the debug APK |
| `build-ios` | macos-26 | Links the iOS simulator framework and runs the unit tests on the iOS simulator |
| `lint-android` | ubuntu | Android Lint on the debug build |

[`.github/workflows/release.yml`](.github/workflows/release.yml) runs only by hand and builds the signed Play bundle (see [Releasing](#releasing-google-play)).

---

## Releasing (Google Play)

Release builds are shrunk with R8, have Android backup and device transfer turned off (notes stay on the device), and are signed with your **upload key**. Google Play App Signing holds the key that signs what users install.

### One-time setup

1. Create the upload key outside the repo and back it up. If you lose it, you have to ask Google to reset it.
   ```bash
   keytool -genkeypair -v -keystore ~/keys/myloggiz-upload.jks -alias upload \
     -keyalg RSA -keysize 2048 -validity 10000
   ```
2. Copy [`keystore.properties.example`](keystore.properties.example) to `keystore.properties` (gitignored) and fill in the path and passwords.
3. For CI, add these repository secrets: `ANDROID_KEYSTORE_BASE64` (`base64 -i ~/keys/myloggiz-upload.jks | pbcopy`), `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`.

Without `keystore.properties` or those environment variables, release builds still build, but unsigned.

### Each release

1. Bump `projectVersionCode` (and `projectVersionName` if it changes) in [`gradle/libs.versions.toml`](gradle/libs.versions.toml). Play rejects a version code it has already seen.
2. Install the release build on a device or emulator and go through every flow, because R8 can break code that only runs on release builds:
   ```bash
   ./gradlew :androidApp:installRelease
   ```
3. Build the bundle, locally or with the **Release (Android)** workflow in GitHub Actions:
   ```bash
   ./gradlew :androidApp:bundleRelease
   ```
   This produces `androidApp/build/outputs/bundle/release/androidApp-release.aab` and the R8 mapping file at `androidApp/build/outputs/mapping/release/mapping.txt`.
4. In Play Console, upload the `.aab` to a testing track first, and upload `mapping.txt` with it (*App bundle explorer → Downloads → ReTrace mapping file*) so crash reports stay readable.

---

## Contributing

Agent and contributor conventions (module rules, design rules, skills, definition of done, commit style) are in [`AGENTS.md`](AGENTS.md).

## Acknowledgements

MyLoggiz was built with help from [Claude](https://claude.ai), Anthropic's AI assistant.

## Licences

MyLoggiz is released under the [MIT License](LICENSE). Copyright © 2026 Sotheng Ski.

The bundled fonts (Bricolage Grotesque, Figtree, JetBrains Mono) are under the SIL Open Font License; their licence files are in [`core/designsystem/licenses/`](core/designsystem/licenses/).
