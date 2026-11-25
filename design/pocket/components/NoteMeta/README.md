# NoteMeta

The line under a note's title: a "Pinned" chip when pinned, and the edited time or a "Saved" confirmation while typing.

**Chip:** 24dp, `r-full`, `c-primaryContainer` with `c-onPrimaryContainer`, 16dp pin icon, `labelSmall` at 600.

**Edited status:** `labelSmall` in `c-onSurfaceVariant`: "Edited 35 min ago", "Edited yesterday", "Edited on Tuesday". While typing it switches to a `c-primary` check and "Saved" for about four seconds after the last keystroke (autosave, so there is no save button).
