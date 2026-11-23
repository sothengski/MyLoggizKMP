# Menu

The overflow menu on the note screen with Pin or Unpin, Export as .md and Delete note.

**Anatomy:** at least 224dp wide, `c-surfaceContainerHighest`, `r-md`, `e-3`. Items are 48dp tall with a 24dp icon in `c-onSurfaceVariant` and a `labelLarge` label. Delete uses `c-error` for icon and label, and comes last.

**States:** item default, hovered, pressed, focused. The pin item reads "Pin to top" or "Unpin" to match the note.

**Rules:** opens from the More button anchored top-right; tapping outside closes it. Delete never acts directly: it opens the Dialog.
