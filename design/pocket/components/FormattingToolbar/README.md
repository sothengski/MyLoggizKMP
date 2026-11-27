# FormattingToolbar

The floating toolbar above the keyboard in edit mode; each button inserts the Markdown a user could type by hand.

**Buttons, in order:** Heading (`## `), Bold (`**…**`), Italic (`*…*`), Bulleted list (`- `), Checklist (`- [ ] `), Quote (`> `), Code block (fenced), Link (`[text](https://)`). Line-start syntax goes at the start of the current line, after its indentation (so a nested item stays nested); wrapping syntax wraps the selection or inserts a placeholder that stays selected.

**Anatomy:** `c-surface` bar, `r-sm` (the same radius as its buttons), `e-1` shadow, `s-1` padding, `s-2` margin from screen edges. Buttons are 44dp squares with `r-sm` corners and `c-primary` icons.

**States (tool button):** hovered, pressed, focused (2dp `c-primary` ring inside the edge) as everywhere; disabled icons use `c-disabledContent` (e.g. while the title, not the body, has focus the whole toolbar is hidden instead).

**Rules:** only visible in edit mode while the body has focus. Never add tools that produce non-Markdown formatting.
