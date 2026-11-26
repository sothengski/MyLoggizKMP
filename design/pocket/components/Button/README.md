# Button

Pill-shaped text buttons for dialogs and confirmations, in three kinds: filled, danger and text.

**Anatomy:** 44dp tall inside a 48dp touch target, `r-full`, label in `labelLarge` (Figtree 600 15/20), optional 20dp leading icon. Side padding 20dp (text kind 14dp).

| Kind | Container | Content | Use |
| --- | --- | --- | --- |
| filled | `c-primary` | `c-onPrimary` | A confirming action that is not destructive |
| danger | `c-error` | `c-onError` | Delete, the only destructive action |
| text | none | `c-primary` | Cancel and other dismissive actions |

**States:** hovered 8 %, pressed 10 % state layer in the content colour; focused adds a 2dp ring inside the edge (`c-onPrimary` on Filled, `c-primary` on Danger and Text), so the button keeps its size; disabled = `c-disabledContainer` + `c-disabledContent` (text kind: content only).

**Rules:** at most one filled or danger button per dialog, placed last (right). Labels are verbs: "Delete", not "OK".
