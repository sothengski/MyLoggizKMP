# PinnedTile

A coloured tile for a pinned note, laid out two per row at the top of the notes list.

**Anatomy:** `r-xl` corners, `s-4` padding, minimum 156dp tall. Title in `titleMedium` (two lines max) with a 16dp pin icon top-right, a three-line preview in `bodyMedium`, and the time pinned to the bottom.

**Colours rotate in pin order:** `c-pinPeach`, `c-pinSage`, `c-pinLilac`, `c-pinButter`, then repeat. Colour marks position, never meaning, so users don't have to pick one.

**States:** default, hovered, pressed, focused; untitled and empty content as on NoteCard.
