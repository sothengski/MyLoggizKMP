
# MyLoggiz Pocket

Pocket is the design system for MyLoggiz, a local-first Markdown notes app for Android and iOS built with Compose Multiplatform on Material 3. It is soft and tactile: pinned notes become coloured tiles, everything else sits on rounded cards, and a large New note button keeps writing one tap away.

Every value here comes from the Pocket token tables (`design/pocket/pocket.js`), which also drive the clickable screen prototypes. If a value here and in the app differ, the token table wins.

## Principles

- **Writing comes first.** New note is the one filled, elevated control on the home screen. Nothing asks the user to organise before they write.
- **Formatting lives in the text.** The editor shows Markdown symbols tinted in `c-primary` instead of hiding them; the toolbar only types the same symbols.
- **Colour separates, shadow lifts.** Cards, tiles and fields sit flat on `c-background`; only things that float (New note, toolbar, menus, dialogs, snackbars) get a shadow.
- **Soft, never cute.** Large radii (`r-lg` 20dp for cards, `r-xl` 24dp for tiles, pills for controls) and pastel tiles, but no illustrations or mascots.

## Content and voice

Write like a helpful person, in sentence case, with curly quotes around note names.

| Do | Don't |
| --- | --- |
| No notes yet | Nothing here! 🎉 |
| Tap New note to start writing, or bring in a .md file with the import button. | Get started by creating your first note. |
| Couldn't import "Recipes.md". The file isn't readable text. | Oops! Something went wrong. |
| Delete "Weekend checklist"? | Are you sure? |
| Edited 35 min ago | Last modified: 2026-11-23 09:06 |

Buttons are verbs ("Delete", "Export"), never "OK". Errors say what failed and why, without apologising. No emoji in UI text.

## Fonts

Three Google Fonts families. All are open source (OFL) and free to bundle in the app as resources.

| Role | Family | Weights the app uses | Weights and styles available | Fallback |
| --- | --- | --- | --- | --- |
| Display: screen and note titles, Markdown headings, dialog and empty-state titles | **Bricolage Grotesque** | 600 SemiBold, 700 Bold | 200–800 upright, optical size axis 12–96. **No italic.** | Figtree, system-ui |
| Text: everything else | **Figtree** | 400 Regular, 400 Italic, 500 Medium, 600 SemiBold, 700 Bold | 300–900, upright and italic | system-ui |
| Code: inline code and code blocks | **JetBrains Mono** | 400 Regular | 100–800, upright and italic | ui-monospace |

Figtree Italic 400 is required: Markdown `*italic*` and "No text yet" use it, and without the real face the platform draws a slanted fake. Bricolage is never set in italic.

**Web / prototypes:** `https://fonts.googleapis.com/css2?family=Bricolage+Grotesque:opsz,wght@12..96,600;12..96,700&family=Figtree:ital,wght@0,400;0,500;0,600;0,700;1,400&family=JetBrains+Mono:wght@400&display=swap`

**Compose:** put the `.ttf` files in `composeResources/font/` and build three `FontFamily`s with exactly the weights above; map them into a Material 3 `Typography` with the styles below.

## Type scale

Twelve styles, named after their Material 3 `Typography` slots. Sizes are sp in Compose, px on web.

| Style | Family | Weight | Size / line | Tracking | Used for |
| --- | --- | --- | --- | --- | --- |
| displaySmall | Bricolage | 700 | 34 / 40 | −0.8 | "Notes" title on the list |
| headlineMedium | Bricolage | 700 | 30 / 36 | −0.6 | Note title |
| headlineSmall | Bricolage | 700 | 24 / 30 | −0.3 | Markdown `#` |
| titleLarge | Bricolage | 600 | 20 / 26 | −0.2 | Markdown `##`, dialog and empty-state titles |
| titleMedium | Bricolage | 600 | 17 / 22 | −0.1 | Pinned tile title |
| titleSmall | Figtree | 600 | 16 / 22 | 0 | Card and result titles, Markdown `###` |
| bodyLarge | Figtree | 400 | 17 / 27 | 0 | Note text (edit and preview), search input |
| bodyMedium | Figtree | 400 | 14 / 20 | 0.1 | Card previews, snippets, dialog and snackbar text |
| labelLarge | Figtree | 600 | 15 / 20 | 0.1 | Buttons, New note, toggle, menu items |
| labelMedium | Figtree | 600 | 14 / 18 | 0.1 | Section labels |
| labelSmall | Figtree | 500 | 12 / 16 | 0.2 | Timestamps, edited status, chips |
| code | JetBrains Mono | 400 | 13 / 20 | 0 | Inline code and code blocks |

## Colour

Light is the primary theme; dark follows the system setting. Every token is named `c-<name>` and maps to a Material 3 `ColorScheme` slot or a custom `MyLoggizColors` value (noted in each token's usage).

### Surfaces

| Token | Light | Dark | Use |
| --- | --- | --- | --- |
| c-background | `#EEF6F7` | `#0E171C` | Screen background behind everything |
| c-surface | `#FFFFFF` | `#17232A` | Cards, results, checklist rows, tonal icon buttons, toggle track, search field, toolbar |
| c-surfaceContainerHigh | `#E1EDF1` | `#213039` | Code blocks and inline code |
| c-surfaceContainerHighest | `#FFFFFF` | `#293A44` | Menus and dialogs (always with `e-3`) |

### Content

| Token | Light | Dark | Use |
| --- | --- | --- | --- |
| c-onSurface | `#14232B` | `#E2EDF2` | Titles and note text |
| c-onSurfaceVariant | `#50646E` | `#A3B6C0` | Previews, timestamps, labels, placeholders, inactive toggle |
| c-outline | `#7D909A` | `#6F848F` | Unchecked checklist ring |
| c-outlineVariant | `#D6E3E8` | `#2A3A44` | Hairlines where a divider is unavoidable |

### Accent

| Token | Light | Dark | Use |
| --- | --- | --- | --- |
| c-primary | `#2B6A90` | `#94CBEE` | New note, links, Markdown symbols, toolbar icons, checked boxes, focus ring, caret |
| c-onPrimary | `#FFFFFF` | `#00344F` | Content on primary |
| c-primaryContainer | `#D3E9F7` | `#1D4B68` | Selected toggle, pinned chip, search highlight, empty-state art |
| c-onPrimaryContainer | `#0B3550` | `#D3E9F7` | Content on primary container |

### Feedback

| Token | Light | Dark | Use |
| --- | --- | --- | --- |
| c-error | `#B3261E` | `#F2B8B5` | Delete button and Delete menu item |
| c-onError | `#FFFFFF` | `#601410` | Content on error |
| c-inverseSurface | `#26343C` | `#E2EDF2` | Snackbar container |
| c-inverseOnSurface | `#EBF3F6` | `#14232B` | Snackbar text |
| c-inversePrimary | `#94CBEE` | `#2B6A90` | Snackbar success icon |
| c-inverseError | `#F2B8B5` | `#B3261E` | Snackbar error icon |

### Pinned tiles

Tiles take these colours in pin order (1st peach, 2nd sage, 3rd sky, 4th butter, then repeat). The colour marks position only; it never carries meaning.

| Token | Light | Dark | Also used for |
| --- | --- | --- | --- |
| c-pinPeach | `#FFE2D1` | `#46302A` | |
| c-pinSage | `#D6EFDD` | `#243D2D` | Quote panels in notes |
| c-pinSky | `#D3E9F7` | `#22394A` | |
| c-pinButter | `#FCEFB8` | `#433B1E` | |

### Overlays and states

| Token | Light | Dark | Use |
| --- | --- | --- | --- |
| c-scrim | `#00000052` (black 32 %) | `#00000080` (black 50 %) | Behind dialogs and sheets |
| c-selection | `#2B6A903D` (primary 24 %) | `#94CBEE4D` (primary 30 %) | Selected text in the editor |
| c-disabledContent | `#14232B61` (onSurface 38 %) | `#E2EDF261` | Text and icons of disabled controls |
| c-disabledContainer | `#14232B1F` (onSurface 12 %) | `#E2EDF21F` | Containers of disabled controls |

### Contrast (WCAG 2.x, checked against the token values)

All text pairs pass AA (4.5:1) in both themes. Lowest pairs: `c-primary` on `c-primaryContainer` 4.70 (light), `c-onSurfaceVariant` on `c-pinSky` 4.95 (light) and `c-inversePrimary` on `c-inverseSurface` 4.94 (dark). `c-outline` on `c-surface` is 3.32 / 4.10: enough for the checklist ring (non-text, 3:1) but never use it for text. Disabled content at 38 % is exempt by design and must not carry information.

## Spacing, radius, elevation, sizes

- **Spacing (4dp grid):** `s-1` 4 · `s-2` 8 · `s-3` 12 · `s-4` 16 · `s-5` 20 · `s-6` 24 · `s-8` 32 · `s-12` 48. Screen gutter `s-4`; card gap `s-2`; tile gap `s-3`; note body padding `s-6`.
- **Radius:** `r-xs` 6 (inline code, highlights) · `r-sm` 12 (formatting toolbar and its buttons) · `r-md` 16 (checklist rows, code blocks, menus, snackbars) · `r-lg` 20 (cards, results, New note, quotes) · `r-xl` 24 (pinned tiles) · `r-xxl` 28 (dialogs, empty-state art) · `r-full` (pills: buttons, icon buttons, toggle, search field, chips).
- **Elevation:** `e-0` none (cards, tiles, fields) · `e-1` toolbar · `e-2` New note · `e-3` menus, dialogs, snackbars. Light shadows are tinted blue; dark shadows are black.
- **Sizes:** touch target 48 · buttons and icon buttons 44 · New note 56 · search field 52 · icons 24 (20 in controls, 16 in chips, 40 in empty states) · pinned tile min height 156.

## Interaction states

Every tappable component shares one state model (the `.pk-sl` state layer):

| State | Treatment |
| --- | --- |
| Enabled | Base colours |
| Hovered (web, desktop) | Content colour at 8 % over the container |
| Pressed | Content colour at 10 % |
| Focused (keyboard) | 10 % layer plus a 2dp ring drawn inside the edge, so the component keeps its size: `c-primary`, or `c-onPrimary` on a `c-primary` container (Filled button, New note) |
| Disabled | Content `c-disabledContent`, container `c-disabledContainer`, no shadow |
| Selected / checked | Component-specific: `c-primaryContainer` segment, `c-primary` checkbox |

## Iconography

Custom line icons on a 24dp grid, 1.8dp stroke, round caps and joins, `currentColor`. No filled icons and no emoji. Back is platform-specific: a chevron on iOS, an arrow on Android. See the Icon component for the full set.

## Components

Actions: Fab, Button, IconButton, FormattingToolbar, EditPreviewToggle · Inputs: SearchField, ChecklistItem · Notes: NoteCard, PinnedTile, SearchResult, SectionLabel, NoteMeta · Overlays: Menu, Dialog, Snackbar, EmptyState · Content: MarkdownPreview, MarkdownEditor · Navigation: TopBars · Foundations: Icon.

Each preview shows every state the component can be in. The previews are live: hover, press, tab to focus, tick checklists and type in fields.

## Using it in code

- **Compose (app):** build `lightColorScheme` / `darkColorScheme` from the colour tables, a `Typography` from the type scale, and a `Shapes` from the radii; put the pinned-tile, inverse-error, selection and disabled colours in a `MyLoggizColors` CompositionLocal.
- **Web prototypes:** load `pocket.css` and `pocket.js`; `pocket.js` generates the token custom properties and defines `window.Pocket` with the HTML builders (`Pocket.ui.card(note)`, `Pocket.ui.btn('Delete', {kind: 'danger'})`, …) and `Pocket.Phone`, the clickable prototype.
