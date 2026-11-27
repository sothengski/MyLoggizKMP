# ChecklistItem

A tappable row that renders a Markdown checklist item (`- [ ]` / `- [x]`) in preview; tapping it rewrites the Markdown.

**Anatomy:** 48dp minimum height, `c-surface`, `r-md`, 10×14dp padding. A 22dp round box with a 2dp `c-outline` ring; checked fills with `c-primary` and shows a 16dp check in `c-onPrimary`. Checked text turns `c-onSurfaceVariant` with a strikethrough.

**States:** unchecked, checked, hovered, pressed, focused. Long text wraps onto as many lines as it needs; the box stays vertically centred on the whole text, and the row grows with the text (10dp top and bottom padding stay).

**Rules:** role `checkbox` with `aria-checked`; Space and Enter toggle it. The change saves immediately and updates the note's edited time.

**Nested:** a checklist inside a list item, or under another checklist item, uses the same rows indented with that item (see MarkdownPreview).
