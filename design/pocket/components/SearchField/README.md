# SearchField

The pill-shaped search input on the search screen; it is focused as soon as the screen opens. The notes list shows the same pill as an **entry** that opens search.

**Anatomy:** 52dp tall, `r-full`, `c-surface` fill. 20dp search icon in `c-onSurfaceVariant`, text in `bodyLarge`, placeholder "Search notes" in `c-onSurfaceVariant`, and a small Clear icon button that appears only when there is a query.

**States:** empty, focused (2dp inset `c-primary` ring and caret), filled (Clear visible), focused + filled. Disabled does not occur in the app.

**Rules:** search runs on every keystroke; no submit button. Clearing keeps focus in the field. Keyboard action is "search" (`enterkeyhint="search"`, `ImeAction.Search`).

**Entry (notes list):** the empty field's anatomy (icon and "Search notes" placeholder, no Clear button, no caret), but it is a button, not an input: tapping it opens the search screen. States: default, hovered, pressed, focused (the shared state layer, with the 2dp inset ring).

**Motion:** opening search morphs the entry into the search screen's field: position, width and shape move together over 250ms with standard easing (`cubic-bezier(.2,0,0,1)`). Back fades in beside the field and the list fades out as the results area fades in, over the same 250ms. Going back plays it in reverse.
