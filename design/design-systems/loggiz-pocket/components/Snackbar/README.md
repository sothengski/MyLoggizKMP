# Snackbar

A short message at the bottom of the screen confirming an action or reporting a failed import.

**Anatomy:** `c-inverseSurface` with `c-inverseOnSurface` text in `bodyMedium`, `r-md`, `e-3`, 14×16dp padding, 20dp icon. Success uses a check in `c-inversePrimary`; error uses an alert icon in `c-inverseError`.

**Messages in the app:** Imported "Ideas" · Couldn't import "Recipes.md". The file isn't readable text. · Exported "Weekend checklist.md" · Pinned to the top of your notes · Unpinned · Note deleted · Opening commonmark.org in your browser.

**Rules:** shows for 3.5 s, no action button. On the notes list it sits 88dp up, above New note. Errors say what failed and why, without apologising.
