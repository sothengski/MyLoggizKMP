# SearchField

The pill-shaped search input on the search screen; it is focused as soon as the screen opens.

**Anatomy:** 52dp tall, `r-full`, `c-surface` fill. 20dp search icon in `c-onSurfaceVariant`, text in `bodyLarge`, placeholder "Search notes" in `c-onSurfaceVariant`, and a small Clear icon button that appears only when there is a query.

**States:** empty, focused (2dp inset `c-primary` ring and caret), filled (Clear visible), focused + filled. Disabled does not occur in the app.

**Rules:** search runs on every keystroke; no submit button. Clearing keeps focus in the field. Keyboard action is "search" (`enterkeyhint="search"`, `ImeAction.Search`).
