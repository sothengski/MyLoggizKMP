# PinnedTile

A coloured tile for a pinned note. Pinned tiles sit in one row at the top of the notes list that scrolls sideways.

**Anatomy:** `r-xl` corners, `s-4` padding, 156dp wide and at least 156dp tall. Title in `titleMedium` (two lines max) with a 16dp pin icon top-right, a three-line preview in `bodyMedium`, and the time pinned to the bottom.

**Colours rotate in pin order:** `c-pinPeach`, `c-pinSage`, `c-pinSky`, `c-pinButter`, then repeat. Colour marks position, never meaning, so users don't have to pick one.

**States:** default, hovered, pressed, focused; untitled and empty content as on NoteCard.

**Row:** tiles keep their 156dp width and an `s-3` gap inside the `s-4` gutter, and the row scrolls sideways (no scroll bar). On a phone two tiles and the start of a third are visible, which shows there are more. All tiles in the row share the height of the tallest.
