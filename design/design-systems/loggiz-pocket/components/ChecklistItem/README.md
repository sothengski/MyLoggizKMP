# ChecklistItem

A tappable row that renders a Markdown checklist item (`- [ ]` / `- [x]`) in preview; tapping it rewrites the Markdown.

**Anatomy:** 48dp minimum height, `c-surface`, `r-md`, 10×14dp padding. A 22dp round box with a 2dp `c-outline` ring; checked fills with `c-primary` and shows a 16dp check in `c-onPrimary`. Checked text turns `c-onSurfaceVariant` with a strikethrough.

**States:** unchecked, checked, hovered, pressed, focused. Long text wraps; the box stays top-aligned to the first line's centre.

**Rules:** role `checkbox` with `aria-checked`; Space and Enter toggle it. The change saves immediately and updates the note's edited time.
