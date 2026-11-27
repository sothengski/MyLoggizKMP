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
| indented `- ` / `1. ` under an item | nested list inside that item | 22dp more indent per level, 4dp above the nested list |
| `- [ ]` | ChecklistItem rows | |
| `> ` | quote panel | `c-pinSage`, `r-lg` |
| `` `code` `` / fenced | inline chip / block with language label | `code` (JetBrains Mono 13/20) on `c-surfaceContainerHigh` |
| `[text](url)` | link | `c-primary`, 1.5dp underline; pressed = `c-primaryContainer` |

Links open in the system browser; checklist rows can be ticked.

**Nested lists:** a list item can hold a list, written by indenting the next line under it (two spaces under `- `, three under `1. `). Bullets and numbers can be mixed at any level. The marker follows the depth, whatever the list above it is:

| Depth | Bullet | Number |
| --- | --- | --- |
| 1 | ● filled disc | 1. 2. 3. |
| 2 | ○ ring | a. b. c. |
| 3 and deeper | ■ square | i. ii. iii. |

Every level indents 22dp more and keeps `bodyLarge`; items keep their 4dp gap, and a nested list ends without the 14dp paragraph gap. Checklists stay top-level rows.
