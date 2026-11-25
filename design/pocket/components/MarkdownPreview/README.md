# MarkdownPreview

How a note's Markdown renders in Preview mode.

| Markdown | Renders as | Tokens |
| --- | --- | --- |
| `# ` | headline | `headlineSmall` (Bricolage 700 24/30) |
| `## ` | section heading | `titleLarge` (Bricolage 600 20/26) |
| `### ` | sub-heading | `titleSmall` |
| paragraph | body | `bodyLarge` (Figtree 400 17/27), 14dp after |
| `**bold**` / `*italic*` | Figtree 700 / Figtree italic | |
| `- ` / `1. ` | lists, markers in `c-primary` | 22dp indent |
| `- [ ]` | ChecklistItem rows | |
| `> ` | quote panel | `c-pinSage`, `r-lg` |
| `` `code` `` / fenced | inline chip / block with language label | `code` (JetBrains Mono 13/20) on `c-surfaceContainerHigh` |
| `[text](url)` | link | `c-primary`, 1.5dp underline; pressed = `c-primaryContainer` |

Links open in the system browser; checklist rows can be ticked.
