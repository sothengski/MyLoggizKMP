# EditPreviewToggle

A two-segment switch in the note bar that moves between editing raw Markdown and reading the formatted note.

**Anatomy:** `c-surface` track, `r-full`, no inset, 44dp tall overall (the same as a button). Each segment fills the track's height (44dp) with a 20dp icon (pencil, eye) and a `labelLarge` label. The selected segment fills with `c-primaryContainer` and `c-onPrimaryContainer`; the other uses `c-onSurfaceVariant`.

**States:** selected / unselected, plus hovered, pressed and focused on either segment. There is no disabled state: both modes are always available, even for an empty note.

**Rules:** notes open in Preview; New note opens in Edit. Uses `aria-pressed`; in Compose use `SingleChoiceSegmentedButtonRow` styled to these tokens.
