# Dialog

The delete confirmation, the app's only dialog; it names the note so the user knows exactly what goes.

**Anatomy:** max 312dp wide, `c-surfaceContainerHighest`, `r-xxl`, `e-3`, `s-6` padding, over `c-scrim`. Title in `titleLarge`: Delete "‹note title›"?; body in `bodyMedium`: "This note will be removed from this device. You can't undo this." Actions right-aligned: text Cancel, danger Delete.

**States:** button states as in Button. Untitled notes read Delete "Untitled"?

**Rules:** Cancel and scrim tap dismiss; Delete removes the note, returns to the list and shows "Note deleted".
