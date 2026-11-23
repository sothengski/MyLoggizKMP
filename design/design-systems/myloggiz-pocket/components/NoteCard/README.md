# NoteCard

The card for an unpinned note in the Recent section of the notes list.

**Anatomy:** full-width `c-surface` card, `r-lg`, 14/16dp padding. Title in `titleSmall` (one line, ellipsis) with the relative time in `labelSmall` on the same baseline; below it a two-line preview in `bodyMedium` `c-onSurfaceVariant`, with Markdown symbols stripped.

**States:** default, hovered, pressed, focused. Content states: untitled ("Untitled" in `c-onSurfaceVariant`), no text ("No text yet" in italic).

**Time format:** "Just now", "12 min ago", "3 h ago", "Yesterday", weekday within a week, then "Nov 2".

**Rules:** cards stack with an `s-2` gap inside an `s-4` gutter; no dividers, no shadows. The list ends with a count of all notes ("5 notes", "1 note") in `labelSmall` `c-onSurfaceVariant`, centred between two `s-8` hairlines in `c-outlineVariant`.
