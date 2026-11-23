# MarkdownEditor

The edit-mode text area: plain Markdown with the syntax characters tinted so the structure stays visible.

**Anatomy:** `bodyLarge` in `c-onSurface`, same metrics as Preview so switching modes doesn't jump. Markdown symbols (`#`, `**`, `-`, `>`, fences, link brackets), heading lines and link text use `c-primary`; ticked checklist lines and code lines use `c-onSurfaceVariant`. Caret is `c-primary`; selection is `c-selection`.

**Empty state:** placeholder "Start writing. Markdown works here." in `c-onSurfaceVariant`.

**Rules:** no autocorrect of Markdown characters, spellcheck off. Text saves as you type.
