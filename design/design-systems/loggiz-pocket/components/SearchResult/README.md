# SearchResult

A search result showing the note title and a snippet around the first match, with every match highlighted.

**Anatomy:** as NoteCard (`c-surface`, `r-lg`), title in `titleSmall`, two-line snippet in `bodyMedium`. Matches are wrapped in a `c-primaryContainer` highlight with `c-onPrimaryContainer` text and `r-xs` corners. The snippet starts up to 30 characters before the match, with an ellipsis.

**Ordering:** results group under "In titles" first, then "In note text"; each group is sorted by last edited.

**States:** default, hovered, pressed, focused.
