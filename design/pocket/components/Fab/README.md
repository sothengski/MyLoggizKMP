# Fab

The extended floating action button that creates a note; it is the one primary action on the notes list.

**Anatomy:** pencil icon (24dp) + label "New note". 56dp tall, `r-lg` corners, `c-primary` container, `c-onPrimary` content, `e-2` shadow. Pinned bottom-right with `s-4` insets; on the notes list the snackbar sits 88dp up so it never covers it.

**States:** hovered 8 %, pressed 10 % state layer in `c-onPrimary`; focused adds a 2dp `c-onPrimary` ring inside the edge; disabled uses `c-disabledContainer` / `c-disabledContent` and drops the shadow (only shown for completeness: the app never disables it).

**Rules:** one per screen, notes list only. Never shorten the label to an icon: "Writing comes first" means the label stays readable.

**Compose:** `ExtendedFloatingActionButton(containerColor = colorScheme.primary, shape = RoundedCornerShape(20.dp))`.
