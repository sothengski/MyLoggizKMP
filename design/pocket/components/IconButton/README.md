# IconButton

Round icon-only buttons for bar actions (import, theme, back, more) and the clear button in the search field.

**Variants:** tonal (default: `c-surface` disc on `c-background`), standard (no container, used for Back on the search screen) and small (40dp, used for Clear inside the search field). Icon 24dp in `c-onSurface`.

**States:** hovered 8 %, pressed 10 %, focused (2dp `c-primary` ring inside the edge), disabled icon `c-disabledContent` (tonal container `c-disabledContainer`).

**Theme toggle (notes list):** a tonal icon button that switches the app between light and dark. It shows what a tap switches to: a moon labelled "Switch to dark theme" while the app is light, a sun labelled "Switch to light theme" while it is dark. The app follows the system setting until the toggle is first tapped; after that it keeps the chosen theme, also after a restart.

**Rules:** every icon button needs an `aria-label` / `contentDescription` naming the action ("Import a .md file", "Back to notes"). Keep the 48dp touch target even for the 40dp small size.
