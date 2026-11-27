# MyLoggiz — agent guide

> `CLAUDE.md` is a symlink to this file. Edit `AGENTS.md` only.

## What we are building

MyLoggiz is a **local-first Markdown notes app for Android and iOS**. People write notes in Markdown, read them formatted, and find any note fast through search. It is fully offline: no account, no server, no sync. Notes live on the device and can be imported or exported one at a time as plain `.md` files.

Four feature areas: **managing notes** (create, autosave, list sorted by last edited, pin, delete with confirmation), **writing in Markdown** (raw editor, formatting toolbar, edit/preview toggle, tickable checklists and tappable links in preview), **search** (full-text, title matches rank first, highlighted snippets), and **import/export** (single `.md` file in, single `.md` file out). Three screens (Notes list, Note, Search) and one dialog (Delete confirmation).

**The feature specification is the source of truth for behaviour:**
- Local: [`MyLoggiz-Feature-Specification.md`](MyLoggiz-Feature-Specification.md)
- Pinned version: <https://github.com/sothengski/MyLoggizKMP/blob/2e0064b6007243ddf881312d88604adf92e73f9c/MyLoggiz-Feature-Specification.md>

Read the spec before starting any feature. Its **Out of scope** list (sync, tags, folders, attachments, wiki links, version history, bulk import/export, encryption, …) is binding. Don't build any of it unless we ask.

> ⚠️ **Stale material.** `README.md` and `context/sessions.md` describe an earlier task-manager scaffold that has since been deleted. They do **not** describe this app. When they disagree with the spec or this file, the spec and this file win.

---

## Never assume. Surface every assumption.

- **Never invent product behaviour, UI, copy or scope.** If the spec, the designs or this file don't answer a question, stop and ask.
- If you must make an assumption to keep moving (a small, reversible technical choice), make it, then report it.
- **Every response that involved an assumption ends with an `## Assumptions` section.** List each one as: *what I assumed* · *why* · *what changes if you disagree*. Keep it separate from the summary so we can intervene. Challenge us there too if something in our request looks wrong.
- Don't bury assumptions in code comments or commit messages only.

---

## Design is the single source of truth for UI

All UI comes from the local design files in [`design/`](design/). **Never make up UI.** Never drop in a default-styled Material 3 component where a designed one belongs.

| Where | What it is |
| --- | --- |
| [`design/pocket/pocket.js`](design/pocket/pocket.js) | **Token tables** (colour, type, spacing, radius, elevation). These win over everything else if values differ. Also builds `window.Pocket`: the HTML component builders and the clickable phone prototype, styled by [`pocket.css`](design/pocket/pocket.css). |
| [`design/pocket/README.md`](design/pocket/README.md) | The **MyLoggiz Pocket** design system: principles, content and voice, fonts, type scale, colours (light and dark), spacing, states, iconography, and how to map it to Compose. |
| [`design/pocket/tokens.json`](design/pocket/tokens.json) / [`tokens.css`](design/pocket/tokens.css) | Machine-readable tokens. |
| `design/pocket/components/<Name>/README.md` + `preview.html` | One folder per component (anatomy, every state, rules, the Compose base to use). Components: Button, ChecklistItem, Dialog, EditPreviewToggle, EmptyState, Fab, FormattingToolbar, Icon, IconButton, MarkdownEditor, MarkdownPreview, Menu, NoteCard, NoteMeta, PinnedTile, SearchField, SearchResult, SectionLabel, Snackbar, TopBars. (`Cover` has a preview but no README.) |
| [`design/pocket/index.html`](design/pocket/index.html) | The browsable design docs. Top bar: **Design system** (`index.html`: README sections, token visuals, every component with a live preview), **Notes list** (`notes-list.html`), **Note** (`note.html`) and **Search** (`search.html`): clickable prototypes of every screen and state. Each page has a sidebar of `#` anchors (e.g. `index.html#typography`, `index.html#note-card`, `note.html#write-mode`). Open in a browser. `ds-data.js` is a snapshot of the README and component files for `file://` viewing; the source files win. `site.css` / `site.js` are page chrome only. |
| [`design/brand/`](design/brand/) | Logo and app icon. |
| [`design/directions.html`](design/directions.html) | **Rejected** design directions (Margin, Highlighter) plus Pocket. Only **Pocket** is canonical. Never take anything from Margin or Highlighter. |

Rules:
- **Material 3 is the implementation base, the design is the look.** Per `kmp-compose-components`, design-system composables wrap the M3 component named in the design's component README (e.g. Fab → `ExtendedFloatingActionButton`). Colours, shapes, type, spacing, states and copy come from the Pocket design, never from M3 defaults.
- Screens use only design-system composables from the design-system module. They don't use raw M3 or hand-built UI. 
- Material 3 is allowed only as the internal base of :core:designsystem components, restyled to match the designs exactly.
- **Icons:** custom line icons from the design's Icon component only. Don't fall back silently to Material Icons, even though the components skill allows it. If an icon is missing, ask.
- UI copy follows the design's *Content and voice* rules (sentence case, curly quotes around note names, verbs on buttons, no emoji).
- **If a screen, component, state, icon, string or token you need isn't in `design/`, stop. Say exactly what's missing and ask how to proceed.** Don't approximate it.

---

## Where things live

The layout follows the `kmp-module-structure` skill. Read it before adding a module. All modules exist. Most are still empty skeletons waiting for their first code.

| Module | Contains | Convention plugin |
|---|---|---|
| `:composeApp` | App shell: `App()`, Koin start (`di/InitKoin.kt`), nav host and theme wiring (later), iOS `MainViewController`. Builds the static `ComposeApp` framework for iosApp | `cmp.application` |
| `:androidApp` | Thin Android shell: `MainActivity`, `MyLoggizApplication` (starts Koin), manifest, launcher icons | `android.application.compose` |
| `iosApp/` | Xcode entry point only (`iOSApp.swift` starts Koin) | — |
| `:core:domain` | Shared models, repository interfaces, `Result` / `EmptyResult` / `Error` / `DataError` | `kmp.library` |
| `:core:database` | Room database (`MyLoggizDatabase`, the `notes` table), entities, DAOs, migrations; exported schemas in `schemas/` | `kmp.library` + `room` |
| `:core:data` | Repository implementations, mappers | `kmp.library` |
| `:core:files` | General-purpose file open/save as Compose launchers (`rememberFilePicker`, `rememberFileSaver`): Storage Access Framework on Android, `UIDocumentPickerViewController` on iOS. Knows nothing about Markdown; callers pass filters and limits | `cmp.library` |
| `:core:presentation` | `UiText`, `ObserveAsEvents`, shared UI helpers | `cmp.library` |
| `:core:designsystem` | Pocket theme, tokens, fonts, icon object, all reusable components, Markdown rendering components, shared error → `UiText` mappings (`error/DataErrorText.kt`, next to the strings they use). Brand logo in `composeResources/drawable/` | `cmp.library` |
| `:feature:myloggiz:{domain,data,presentation}` | Notes list, note screen (edit/preview, toolbar), pin, delete, import/export | `kmp.library` / `kmp.library` / `cmp.feature` |
| `:feature:search:{domain,data,presentation}` | Search screen | `kmp.library` / `kmp.library` / `cmp.feature` |

`:core:files` is its own module on purpose: it is reusable logic a library could provide, but we want full control over it. Features use it only through its interface.

**Build setup:**
- Convention plugins live in [`build-logic/convention/`](build-logic/convention/). Module build files only apply a plugin and list project dependencies.
- `cmp.feature` already adds `:core:domain`, `:core:presentation`, `:core:designsystem`, Koin, lifecycle, saved state and navigation.
- Every KMP module targets Android (minSdk 26) plus `iosArm64` and `iosSimulatorArm64`. There is no x86_64 simulator, desktop or web target.
- `convention.room` (`RoomConventionPlugin`) adds Room, the bundled SQLite driver and KSP for Android, `iosArm64` and `iosSimulatorArm64`. Apply it together with `kmp.library` to a module that owns a Room database.

**Packages:**
- Every module's package and Android namespace is `com.sothengski.myloggiz` + the module path, e.g. `:core:domain` → `com.sothengski.myloggiz.core.domain`, `:feature:search:presentation` → `com.sothengski.myloggiz.feature.search.presentation`.
- A module's Compose `Res` class lives in `<that package>.generated.resources`.
- Inside a module, add sub-packages by concern (`model/`, `repository/`, `components/`, `di/`, …) only when they hold something.

Rules:
- Feature-first, then layer: `presentation` → `domain` ← `data`. Domain depends on nothing but `:core:domain`. Features never depend on each other. Code shared by 2+ features moves to `:core:*`.
- Composables for Pocket components → design-system module, `…/designsystem/components/`
- Theme, colours, `MyLoggizColors`, Strings, drawables, typography, shapes, icons, fonts are Compose Multiplatform resources in the owning design-system module's `composeResources/`. No hardcoded user-facing text. Screen copy lives there too: `:core:designsystem` makes its `Res` class public (`publicResClass = true`) so feature screens can read it.
- Screens (`<Feature>Root` + `<Feature>Screen`), ViewModel, State, Action, Event → that feature's `presentation`
- Repository interfaces, domain models, errors → `domain`. Room entities, DAOs, mappers → `data` / `database`
- Unit tests → `commonTest` of the module under test

---

## Skills: which to invoke when

Project skills live in [`.claude/skills/`](.claude/skills/). They hold our conventions. Invoke the matching skill **before** writing that kind of code, and follow it.

| When you are… | Use |
| --- | --- |
| Adding or moving a module, touching Gradle, the version catalog, convention plugins, CMP setup or Android previews | `kmp-module-structure` |
| Building any composable that isn't a Root/Screen (design-system components, cards, toolbars, dialogs, …) | `kmp-compose-components` |
| Creating a screen, ViewModel, State/Action/Event, UiText mapping, or handling process death | `kmp-presentation-mvi` |
| Structuring a screen for recomposition, state ownership, side effects, lazy lists, TextField state | `kmp-compose-architecture` |
| Writing a repository, data source, Room entity/DAO, mapper or migration | `kmp-data-layer` |
| Defining `Result`, error types, or success/failure flows anywhere | `kmp-error-handling` |
| Setting up Koin, adding a DI module, injecting a ViewModel or dependency | `kmp-di-koin` |
| Adding routes, nav graphs, or cross-feature navigation | `kmp-navigation` |
| Writing or reviewing unit tests (every change with logic) | `kmp-unit-testing` |
| Committing | `git-commit-message` (global skill, see *Committing*) |

The skills mention other skills that **don't exist in this project**: `kmp-integration-testing`, `kmp-ui-testing`, `kmp-kover-setup`, `kotlin-mutation-testing`, `figma-to-android-vector`, `android-background`, `compose-adaptive-layouts`. Don't look for or invoke them. Integration and UI testing are out of scope. Icons come from `design/`, not Figma.

---

## Tech stack

Versions live only in [`gradle/libs.versions.toml`](gradle/libs.versions.toml). Never hard-code a version in a build file.

**Agreed with us:**
- Kotlin Multiplatform, targets **Android + iOS**
- **Compose Multiplatform** for all UI, shared in `commonMain`, with Material 3 as the component base
- **JetBrains Markdown** (`org.jetbrains:markdown`) for Markdown parsing. Don't use any other Markdown parser or renderer library.
- **kotlinx-datetime** for relative times ("Edited 35 min ago") and any calendar-aware formatting.
- **File picking for import/export:** no library. Hand-written `expect`/`actual` behind a common interface: Android Storage Access Framework, iOS `UIDocumentPickerViewController`.
- **Fonts are bundled** as Compose resources in `:core:designsystem` (`composeResources/font/`): static Google Fonts instances of Bricolage Grotesque 600/700, Figtree 400/400 italic/500/600/700 and JetBrains Mono 400. Their OFL licences live in `core/designsystem/licenses/`.
- **Extra colours use one CompositionLocal.** Pocket colours without a Material 3 slot (pinned tiles, inverse error, selection, disabled, shadow tints) live in `MyLoggizColors`, provided only by `MyLoggizTheme` and read as `MyLoggizTheme.colors`. This is the single agreed exception to the "no custom `CompositionLocal`s" rule in `kmp-compose-architecture`. Don't add other locals.
- **Search uses plain queries over the `notes` table, no FTS table.** It matches any part of a word and works for scripts written without spaces (Khmer, Thai), which FTS can't split.
- **Search matches in Kotlin over Markdown-stripped text.** The search screen strips every note once per notes change (`markdownPlainText`) and matches the trimmed query as one phrase in titles and that text, ignoring case char by char (stdlib `indexOf(…, ignoreCase = true)`) so highlight ranges stay exact. No SQL `LIKE`: bundled SQLite only folds ASCII case and would match Markdown syntax and link URLs. Unicode normalisation (NFC vs NFD) is not handled. The matcher is `searchNotes` in `:feature:search:domain`.
- **Theme toggle on the notes list.** The app follows the system theme until the user taps the sun/moon button after Import; from then on it keeps the chosen light or dark theme, also after a restart. The choice is `ThemeSettings` (`:core:domain`), stored by `StoredThemeSettings` (`:core:data`) in SharedPreferences / NSUserDefaults through hand-written `expect`/`actual` stores, no library. `SystemUiTheme` keeps the system bars (and on iOS the keyboard and system sheets) in step with a forced theme. This extends the spec's "follows the system setting".
- **Error copy is agreed.** The `DataError.Local` messages and `export_failed` in `core/designsystem/.../strings.xml` (no design text exists for them) are confirmed as written.

**From the project skills (only what the current spec needs):**

| Concern | Library |
| --- | --- |
| Build | Gradle 9 + AGP KMP library plugin (`com.android.kotlin.multiplatform.library`), `:build-logic` convention plugins |
| DI | Koin (`koin-core`, `koin-compose`, `koin-compose-viewmodel`, `koin-android`) |
| Presentation | JetBrains lifecycle multiplatform (`lifecycle-viewmodel`, `-viewmodel-compose`, `-runtime-compose`, `-viewmodel-savedstate`), MVI |
| Navigation | JetBrains `navigation-compose`, type-safe `@Serializable` routes |
| Serialization | KotlinX Serialization |
| Async | Coroutines + Flow |
| Local DB | Room KMP + `sqlite-bundled` (KSP) |
| Resources | Compose Multiplatform resources (strings, fonts, drawables) |
| Time | `kotlin.time.Clock` (injected, faked in tests) |
| Testing | `kotlin.test`, AssertK, Turbine, `kotlinx-coroutines-test` (all `commonTest`) |

**This table plus the list above is the complete stack.** The skills also show patterns for libraries this app doesn't use (networking, image loading, permissions, secrets, background work, …). Skip those parts. Never add a library that isn't listed here. If a spec feature truly needs one, propose it and wait for agreement.

---

## Testing scope

- Only local unit tests, written in `commonTest` following `kmp-unit-testing`, running on the Android host JVM and the iOS simulator.
- UI tests, instrumented tests, integration tests, and end-to-end tests are out of scope. Don't write them and don't set up their infrastructure.

---

## Definition of done

A unit of work is done only when **all** of these hold:

1. **Previews.** Every composable (components and screens) has a `@Preview` for each distinct state it can be in (for example empty, filled, pinned, light, dark). The user checks the UI through these previews. Automated visual checks against the designs are out of scope.
2. **Matches the spec and the designs.** No invented behaviour or UI. Every gap was raised as a question, and every assumption is listed in `## Assumptions`.
3. **Follows the relevant skills** (see the skills map).
4. **Android builds clean:** `./gradlew :androidApp:assembleDebug`
5. **iOS builds clean:** `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64` (fast check while iterating) and
   ```
   xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -configuration Debug \
     -sdk iphonesimulator -destination 'generic/platform=iOS Simulator' ARCHS=arm64 \
     CODE_SIGNING_ALLOWED=NO build -quiet
   ```
   Gradle only configures `iosArm64` and `iosSimulatorArm64`, so `iosApp/Configuration/Config.xcconfig` excludes `x86_64` for the simulator (`EXCLUDED_ARCHS[sdk=iphonesimulator*]`). Without it, Xcode's generic simulator destination fails with `Unknown iOS simulator arch: 'x86_64'`. `ARCHS=arm64` stays in the command as a belt-and-braces check.
6. **Local unit tests pass on both platforms:** new or changed logic has unit tests per `kmp-unit-testing`, and these are green for every module:
   ```
   ./gradlew testAndroidHostTest iosSimulatorArm64Test
   ```
   A module with no tests reports success too. Check that the module you changed shows up under `build/test-results/`.
7. **Committed** (see below).

**Unit tests only.** Don't write or run UI tests, Compose UI tests, instrumented/device tests, integration tests (real Room, file system, network) or end-to-end tests. They are out of scope for this project. Snapshot and screenshot tests are out of scope too. Mutation testing runs only when we ask.

Report the commands you ran and their result. If something fails, say so with the output. Never claim done on an unverified build.

---

## Committing

- When a unit of work meets the definition of done, **commit it automatically**. Don't wait to be asked. One logical change per commit.
- Use the conventions of the `git-commit-message` skill: small atomic commits, Conventional Commits messages (`feat(notes): …`, `fix(search): …`, scope `design` for `design/` files). Since committing is automatic here, **skip the skill's per-commit approval step**.
- **No `Co-Authored-By` or any AI attribution trailer.**
- Stage only the files that belong to the unit of work. Leave unrelated working-tree changes alone.
- Commit on the current branch, locally. **Never push** without asking.
- Don't commit a failing build or red tests. Don't commit secrets (`.env`, `local.properties`, keystores).

---

## Open decisions (agree with us before acting)

Ask about these when they become relevant. Once one is agreed, move the answer into the right section above and delete it here.

- **compileSdk 37.** Lifecycle 2.11.0 (stable) and navigation 2.10.x need compileSdk 37, which isn't installed. Until we move to 37, the catalog pins lifecycle `2.11.0-beta01` and navigation `2.9.2`. Don't bump them on your own.
- **CI** (`.github/workflows/ci.yml`) still runs Android lint, which isn't part of the definition of done: keep or drop.

---


