/* ==========================================================================
   MyLoggiz · Pocket design system — tokens, components and the phone prototype
   The token tables below are the single source of truth: they generate the
   CSS custom properties, the documentation tables and the contrast checks.
   ========================================================================== */
(function (global) {
'use strict';

/* ---------------- Tokens ---------------- */
const FAMILIES = {
  display: { name: 'Bricolage Grotesque', stack: "'Bricolage Grotesque','Figtree',system-ui,sans-serif" },
  text:    { name: 'Figtree',             stack: "'Figtree',system-ui,sans-serif" },
  mono:    { name: 'JetBrains Mono',      stack: "'JetBrains Mono',ui-monospace,monospace" },
};

// [token, Material 3 ColorScheme slot, light, dark, use]  (alpha tokens: hex + percentage)
const COLORS = [
  { group: 'Surfaces', items: [
    ['background', 'background', '#EEF6F7', '#0E171C', 'Screen background behind everything'],
    ['surface', 'surfaceContainerLowest', '#FFFFFF', '#17232A', 'Note cards, search results, checklist rows, icon buttons, toggle track, search field, toolbar'],
    ['surfaceContainerHigh', 'surfaceContainerHigh', '#E1EDF1', '#213039', 'Code blocks and inline code'],
    ['surfaceContainerHighest', 'surfaceContainerHighest', '#FFFFFF', '#293A44', 'Menus and dialogs (always with elevation 3)'],
  ]},
  { group: 'Content', items: [
    ['onSurface', 'onSurface', '#14232B', '#E2EDF2', 'Titles and note text'],
    ['onSurfaceVariant', 'onSurfaceVariant', '#50646E', '#A3B6C0', 'Previews, timestamps, section labels, placeholders, inactive toggle'],
    ['outline', 'outline', '#7D909A', '#6F848F', 'Unchecked checklist ring'],
    ['outlineVariant', 'outlineVariant', '#D6E3E8', '#2A3A44', 'Hairlines where a divider is unavoidable'],
  ]},
  { group: 'Accent', items: [
    ['primary', 'primary', '#2B6A90', '#94CBEE', 'New note button, links, Markdown symbols while editing, toolbar icons, checked boxes, focus ring, caret'],
    ['onPrimary', 'onPrimary', '#FFFFFF', '#00344F', 'Content on primary'],
    ['primaryContainer', 'primaryContainer', '#D3E9F7', '#1D4B68', 'Selected toggle segment, pinned chip, search highlight, empty-state art'],
    ['onPrimaryContainer', 'onPrimaryContainer', '#0B3550', '#D3E9F7', 'Content on primary container'],
  ]},
  { group: 'Feedback', items: [
    ['error', 'error', '#B3261E', '#F2B8B5', 'Delete button and the delete menu item'],
    ['onError', 'onError', '#FFFFFF', '#601410', 'Content on error'],
    ['inverseSurface', 'inverseSurface', '#26343C', '#E2EDF2', 'Snackbar container'],
    ['inverseOnSurface', 'inverseOnSurface', '#EBF3F6', '#14232B', 'Snackbar text'],
    ['inversePrimary', 'inversePrimary', '#94CBEE', '#2B6A90', 'Snackbar icon'],
    ['inverseError', 'custom', '#F2B8B5', '#B3261E', 'Snackbar icon when something failed'],
  ]},
  { group: 'Pinned tiles', items: [
    ['pinPeach', 'custom', '#FFE2D1', '#46302A', 'Pinned tile 1, 5, 9…'],
    ['pinSage', 'custom', '#D6EFDD', '#243D2D', 'Pinned tile 2, 6…, and quote panels in notes'],
    ['pinSky', 'custom', '#D3E9F7', '#22394A', 'Pinned tile 3, 7…'],
    ['pinButter', 'custom', '#FCEFB8', '#433B1E', 'Pinned tile 4, 8…'],
  ]},
  { group: 'Overlays and states', items: [
    ['scrim', 'scrim', { hex: '#000000', a: 32 }, { hex: '#000000', a: 50 }, 'Behind dialogs and sheets'],
    ['selection', 'custom', { hex: '#2B6A90', a: 24 }, { hex: '#94CBEE', a: 30 }, 'Selected text in the editor'],
    ['disabledContent', 'onSurface @ 38 %', { hex: '#14232B', a: 38 }, { hex: '#E2EDF2', a: 38 }, 'Text and icons of disabled controls'],
    ['disabledContainer', 'onSurface @ 12 %', { hex: '#14232B', a: 12 }, { hex: '#E2EDF2', a: 12 }, 'Containers of disabled controls'],
  ]},
];

const TYPE = [
  { token: 'displaySmall',  slot: 'displaySmall',  role: 'Notes list title', fam: 'display', w: 700, size: 34, line: 40, track: -0.8, sample: 'Notes' },
  { token: 'headlineMedium',slot: 'headlineMedium',role: 'Note title', fam: 'display', w: 700, size: 30, line: 36, track: -0.6, sample: 'Weekend checklist' },
  { token: 'headlineSmall', slot: 'headlineSmall', role: 'Markdown heading 1 (#)', fam: 'display', w: 700, size: 24, line: 30, track: -0.3, sample: 'Your notes stay here' },
  { token: 'titleLarge',    slot: 'titleLarge',    role: 'Markdown heading 2 (##), dialog and empty-state titles', fam: 'display', w: 600, size: 20, line: 26, track: -0.2, sample: 'Saturday' },
  { token: 'titleMedium',   slot: 'titleMedium',   role: 'Pinned tile title', fam: 'display', w: 600, size: 17, line: 22, track: -0.1, sample: 'Welcome to MyLoggiz' },
  { token: 'titleSmall',    slot: 'titleSmall',    role: 'Card and result titles, Markdown heading 3 (###)', fam: 'text', w: 600, size: 16, line: 22, track: 0, sample: 'Q4 planning call' },
  { token: 'bodyLarge',     slot: 'bodyLarge',     role: 'Note text in preview and edit, search input', fam: 'text', w: 400, size: 17, line: 27, track: 0, sample: 'Tick items in Preview. The text changes too.' },
  { token: 'bodyMedium',    slot: 'bodyMedium',    role: 'Card previews, snippets, dialog and snackbar text', fam: 'text', w: 400, size: 14, line: 20, track: 0.1, sample: 'Owners for each launch need to be named by Friday.' },
  { token: 'labelLarge',    slot: 'labelLarge',    role: 'Buttons, New note, toggle, menu items', fam: 'text', w: 600, size: 15, line: 20, track: 0.1, sample: 'New note' },
  { token: 'labelMedium',   slot: 'labelMedium',   role: 'Section labels', fam: 'text', w: 600, size: 14, line: 18, track: 0.1, sample: 'Pinned' },
  { token: 'labelSmall',    slot: 'labelSmall',    role: 'Timestamps, edited status, chips', fam: 'text', w: 500, size: 12, line: 16, track: 0.2, sample: '35 min ago' },
  { token: 'code',          slot: 'custom',        role: 'Code blocks and inline code', fam: 'mono', w: 400, size: 13, line: 20, track: 0, sample: 'git reset --soft HEAD~1' },
];

const SPACE = [['s-1', 4], ['s-2', 8], ['s-3', 12], ['s-4', 16], ['s-5', 20], ['s-6', 24], ['s-8', 32], ['s-12', 48]];
const RADIUS = [
  ['r-xs', 6, 'Inline code, search highlight, link pressed'],
  ['r-sm', 12, 'Formatting toolbar and its buttons'],
  ['r-md', 16, 'Checklist rows, code blocks, menus, snackbars'],
  ['r-lg', 20, 'Note cards, results, New note button, quotes'],
  ['r-xl', 24, 'Pinned tiles'],
  ['r-xxl', 28, 'Dialogs, empty-state art'],
  ['r-full', 999, 'Icon buttons, toggle, search field, chips, buttons'],
];
const ELEVATION = [
  ['e-0', 'none', 'none', 'Cards, tiles, fields. Pocket separates surfaces with colour, not shadow.'],
  ['e-1', { y: 2, b: 10, s: -4, hex: '#15384F', a: 28 }, { y: 2, b: 10, s: -4, hex: '#000000', a: 60 }, 'Formatting toolbar'],
  ['e-2', { y: 8, b: 18, s: -6, hex: '#1E5578', a: 45 }, { y: 8, b: 18, s: -6, hex: '#000000', a: 60 }, 'New note button'],
  ['e-3', { y: 16, b: 36, s: -10, hex: '#000000', a: 35 }, { y: 16, b: 36, s: -10, hex: '#000000', a: 70 }, 'Menus, dialogs, snackbars'],
];

const hexA = (hex, a) => hex + Math.round(a * 2.55).toString(16).padStart(2, '0').toUpperCase();
const colorCss = v => typeof v === 'string' ? v : hexA(v.hex, v.a);
const shadowCss = v => v === 'none' ? 'none' : `0 ${v.y}px ${v.b}px ${v.s}px ${hexA(v.hex, v.a)}`;

function tokenCss() {
  const light = [], dark = [];
  COLORS.forEach(g => g.items.forEach(([t, , l, d]) => { light.push(`--c-${t}:${colorCss(l)}`); dark.push(`--c-${t}:${colorCss(d)}`); }));
  TYPE.forEach(t => light.push(`--t-${t.token}:${t.w} ${t.size}px/${t.line}px ${FAMILIES[t.fam].stack}`, `--ls-${t.token}:${t.track}px`));
  SPACE.forEach(([k, v]) => light.push(`--${k}:${v}px`));
  RADIUS.forEach(([k, v]) => light.push(`--${k}:${v}px`));
  ELEVATION.forEach(([k, l, d]) => { light.push(`--${k}:${shadowCss(l)}`); dark.push(`--${k}:${shadowCss(d)}`); });
  return `:root{${light.join(';')}}\nhtml[data-theme="dark"]{${dark.join(';')}}`;
}
const st = document.createElement('style'); st.id = 'pocket-tokens'; st.textContent = tokenCss();
document.head.appendChild(st);

/* Contrast (WCAG 2.x) */
function lum(hex) {
  const c = [1, 3, 5].map(i => parseInt(hex.slice(i, i + 2), 16) / 255).map(v => v <= 0.03928 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4));
  return 0.2126 * c[0] + 0.7152 * c[1] + 0.0722 * c[2];
}
function contrast(a, b) { const [x, y] = [lum(a), lum(b)].sort((p, q) => q - p); return (x + 0.05) / (y + 0.05); }
const tokenHex = (t, theme) => { for (const g of COLORS) for (const it of g.items) if (it[0] === t) return theme === 'dark' ? it[3] : it[2]; };

/* ---------------- Icons ---------------- */
const ICONS = {
  search: '<circle cx="11" cy="11" r="6.5"/><path d="M20 20l-4.2-4.2"/>',
  import: '<path d="M12 4v10.5M7.5 10l4.5 4.5 4.5-4.5M5 19.5h14"/>',
  pencil: '<path d="M4 20h4L19 9l-4-4L4 16z"/><path d="M13.5 6.5l4 4"/>',
  eye: '<path d="M2.5 12S6 5.5 12 5.5 21.5 12 21.5 12 18 18.5 12 18.5 2.5 12 2.5 12z"/><circle cx="12" cy="12" r="3"/>',
  pin: '<path d="M9 3.5h6l-.8 6.2L17.5 13h-11l3.3-3.3z"/><path d="M12 13v7.5"/>',
  unpin: '<path d="M9 3.5h6l-.8 6.2L17.5 13h-11l3.3-3.3z"/><path d="M12 13v7.5M3.5 3.5l17 17"/>',
  more: '<circle cx="12" cy="5.5" r="1.3" fill="currentColor"/><circle cx="12" cy="12" r="1.3" fill="currentColor"/><circle cx="12" cy="18.5" r="1.3" fill="currentColor"/>',
  back_ios: '<path d="M15 5l-7 7 7 7"/>',
  back_android: '<path d="M20 12H5M11 6l-6 6 6 6"/>',
  close: '<path d="M6 6l12 12M18 6L6 18"/>',
  export: '<path d="M12 15V4M7.5 8.5L12 4l4.5 4.5M5 13.5V19.5h14v-6"/>',
  trash: '<path d="M4 7h16M9.5 7V4.5h5V7M6.5 7l1 13h9l1-13"/>',
  check: '<path d="M5 12.5l4.5 4.5L19 7.5"/>',
  check_circle: '<circle cx="12" cy="12" r="8.5"/><path d="M8.3 12.3l2.6 2.6 4.9-5"/>',
  alert: '<circle cx="12" cy="12" r="8.5"/><path d="M12 7.5v5.5"/><circle cx="12" cy="16.3" r=".6" fill="currentColor"/>',
  note: '<path d="M6 3.5h8.5L19 8v12.5H6z"/><path d="M14 3.5V8.5h5M9 12.5h7M9 16h5"/>',
  search_off: '<circle cx="11" cy="11" r="6.5"/><path d="M20 20l-4.2-4.2M8.5 8.5l5 5M13.5 8.5l-5 5"/>',
  h: '<path d="M6 5v14M17 5v14M6 12h11"/>',
  b: '<path d="M7 5h5.5a3.5 3.5 0 010 7H7zM7 12h6.5a3.5 3.5 0 010 7H7z" stroke-width="2.1"/>',
  i: '<path d="M10.5 5h7M6.5 19h7M14 5l-4 14"/>',
  ul: '<path d="M10 6.5h10M10 12h10M10 17.5h10"/><circle cx="5" cy="6.5" r="1.1" fill="currentColor"/><circle cx="5" cy="12" r="1.1" fill="currentColor"/><circle cx="5" cy="17.5" r="1.1" fill="currentColor"/>',
  task: '<rect x="3.5" y="4.5" width="6" height="6" rx="3"/><path d="M4 16.5l1.8 1.8 3.2-3.3M13 7.5h7.5M13 16.5h7.5"/>',
  quote: '<path d="M5 5v14M9.5 8h10M9.5 12h10M9.5 16h6.5"/>',
  code: '<path d="M9 7.5L4.5 12 9 16.5M15 7.5l4.5 4.5-4.5 4.5"/>',
  link: '<path d="M10 14a4 4 0 005.7 0l3-3a4 4 0 00-5.7-5.7l-1 1"/><path d="M14 10a4 4 0 00-5.7 0l-3 3a4 4 0 005.7 5.7l1-1"/>',
  sun: '<circle cx="12" cy="12" r="4"/><path d="M12 3v2M12 19v2M3 12h2M19 12h2M5.6 5.6L7 7M17 17l1.4 1.4M5.6 18.4L7 17M17 7l1.4-1.4"/>',
  moon: '<path d="M20 13.2A8 8 0 1 1 10.8 4a7 7 0 0 0 9.2 9.2z"/>',
};
const ICON_NAMES = {
  search: 'Search', import: 'Import .md', pencil: 'New note, Edit', eye: 'Preview', pin: 'Pin, pinned', unpin: 'Unpin',
  more: 'More actions', back_ios: 'Back (iOS)', back_android: 'Back (Android)', close: 'Clear', export: 'Export .md', trash: 'Delete',
  check: 'Checked', check_circle: 'Saved, success', alert: 'Error', note: 'Empty notes', search_off: 'No results',
  h: 'Heading', b: 'Bold', i: 'Italic', ul: 'List', task: 'Checklist', quote: 'Quote', code: 'Code block', link: 'Link',
  sun: 'Switch to light theme', moon: 'Switch to dark theme',
};
const ic = (n, cls = '') => `<svg class="pk-ic ${cls}" viewBox="0 0 24 24" aria-hidden="true">${ICONS[n]}</svg>`;
const TOOLS = [['h', 'Heading'], ['b', 'Bold'], ['i', 'Italic'], ['ul', 'Bulleted list'], ['task', 'Checklist'], ['quote', 'Quote'], ['code', 'Code block'], ['link', 'Link']];

/* ---------------- Helpers ---------------- */
const esc = s => String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');
const MIN = 60000;
const WD = ['Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'];
const MO = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];
function ago(ts) {
  const m = Math.round((Date.now() - ts) / MIN);
  if (m < 1) return 'Just now';
  if (m < 60) return `${m} min ago`;
  const h = Math.floor(m / 60);
  if (h < 24) return `${h} h ago`;
  if (h < 48) return 'Yesterday';
  const d = new Date(ts);
  if (h < 24 * 7) return WD[d.getDay()];
  return `${MO[d.getMonth()]} ${d.getDate()}`;
}
function editedLabel(ts) {
  const a = ago(ts);
  if (a === 'Just now' || a === 'Yesterday') return `Edited ${a.toLowerCase()}`;
  if (WD.includes(a)) return `Edited on ${a}`;
  return `Edited ${a}`;
}
function plain(body) {
  return body.split('\n').filter(l => !/^\s*```/.test(l)).map(l => l
    .replace(/^#{1,6}\s+/, '').replace(/^>\s?/, '').replace(/^\s*(?:[-*]|\d+\.) \[[ xX]\]\s/, '').replace(/^\s*[-*]\s/, '').replace(/^\s*\d+\.\s/, '')
  ).join(' ').replace(/\*\*([^*]+)\*\*/g, '$1').replace(/\*([^*]+)\*/g, '$1').replace(/`([^`]+)`/g, '$1')
    .replace(/\[([^\]]+)\]\([^)]+\)/g, '$1').replace(/\s+/g, ' ').trim();
}
const reEsc = s => s.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');

/* ---------------- Markdown → HTML (preview) ---------------- */
function inline(raw) {
  let s = esc(raw); const codes = [];
  s = s.replace(/`([^`]+)`/g, (m, c) => { codes.push(c); return `\u0000${codes.length - 1}\u0000`; });
  s = s.replace(/\[([^\]]+)\]\(([^)\s]+)\)/g, '<a href="$2" data-act="link" data-url="$2">$1</a>');
  s = s.replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>');
  s = s.replace(/(^|[^*])\*([^*\s][^*]*?)\*(?!\*)/g, '$1<em>$2</em>');
  s = s.replace(/\u0000(\d+)\u0000/g, (m, i) => `<code>${codes[i]}</code>`);
  return s;
}
/* o.quote: the body of a quote, whose line breaks are kept; o.base: the line the body starts on
   in the note, so checklist rows inside a quote still rewrite the right line. */
function md(body, o = {}) {
  const L = body.split('\n'), base = o.base || 0; let out = '', i = 0, m;
  while (i < L.length) {
    const l = L[i];
    if (/^```/.test(l)) {
      const lang = l.slice(3).trim(); const buf = []; i++;
      while (i < L.length && !/^```/.test(L[i])) buf.push(L[i++]);
      i++;
      out += `<pre${lang ? ` data-lang="${esc(lang)}"` : ''}><code>${esc(buf.join('\n'))}</code></pre>`;
      continue;
    }
    if (/^\s*$/.test(l)) { i++; continue; }
    if ((m = l.match(/^(#{1,3})\s+(.*)$/))) { const t = m[1].length + 1; out += `<h${t}>${inline(m[2])}</h${t}>`; i++; continue; }
    if (/^([-*]|\d+\.) /.test(l)) { const [html, next] = list(L, i, base); out += html; i = next; continue; }
    if (/^>/.test(l)) {
      // A quote holds Markdown of its own (paragraphs, lists, checklists, code); quotes inside it share its panel.
      const buf = [], first = i;
      while (i < L.length && /^>/.test(L[i])) buf.push(L[i++].replace(/^(?:> ?)+/, ''));
      out += `<blockquote>${md(buf.join('\n'), { quote: true, base: base + first })}</blockquote>`; continue;
    }
    const buf = [];
    while (i < L.length && !/^\s*$/.test(L[i]) && !/^(```|#{1,3}\s|[-*] |\d+\. |>)/.test(L[i])) buf.push(inline(L[i++]));
    out += `<p>${buf.join(o.quote ? '<br>' : ' ')}</p>`;
  }
  return out;
}

/* A bulleted, numbered or checklist list starting at line i, with whatever is nested inside
   its items: another list of any kind, or a fenced code block. Nested content is indented
   deeper than its item (2 spaces under "- " and "- [ ] ", 3 under "1. "). A line that is
   less indented, isn't a list item, or switches kind (bullets, numbers, checklist) at the
   same depth ends the list; blank lines inside a list are allowed.
   Returns [html, next line]. */
const LIST_ITEM = /^(\s*)([-*]|\d+\.) (?:\[([ xX])\] )?(.*)$/;
const FENCE = /^(\s*)```(.*)$/;
const listKind = m => m[3] !== undefined ? 'tasks' : /\d/.test(m[2]) ? 'ol' : 'ul';
function list(L, i, base = 0) {
  const first = L[i].match(LIST_ITEM), indent = first[1].length, kind = listKind(first);
  let html = '';
  const intoLastItem = inner => { html = html.replace(/<\/li>$/, inner + '</li>'); };
  const nestedFence = line => { const f = line.match(FENCE); return f && f[1].length > indent ? f : null; };
  while (i < L.length) {
    const l = L[i];
    if (/^\s*$/.test(l)) {
      let j = i; while (j < L.length && /^\s*$/.test(L[j])) j++;
      const next = j < L.length ? L[j].match(LIST_ITEM) : null;
      if ((next && next[1].length >= indent) || (j < L.length && nestedFence(L[j]))) { i = j; continue; }
      break;
    }
    const fence = html ? nestedFence(l) : null;
    if (fence) {
      const pad = fence[1].length, lang = fence[2].trim(), buf = []; i++;
      while (i < L.length && !/^\s*```/.test(L[i])) { const line = L[i++]; buf.push(line.slice(Math.min(pad, line.match(/^ */)[0].length))); }
      i++;
      intoLastItem(`<pre${lang ? ` data-lang="${esc(lang)}"` : ''}><code>${esc(buf.join('\n'))}</code></pre>`);
      continue;
    }
    const m = l.match(LIST_ITEM);
    if (!m || m[1].length < indent) break;
    if (m[1].length > indent) { const [sub, next] = list(L, i, base); intoLastItem(sub); i = next; continue; }
    if (listKind(m) !== kind) break;
    html += kind === 'tasks' ? `<li>${ui.task(inline(m[4]), m[3] !== ' ', { line: base + i })}</li>` : `<li>${inline(m[4])}</li>`;
    i++;
  }
  const open = kind === 'tasks' ? '<ul class="tasks">' : `<${kind}>`;
  return [`${open}${html}</${kind === 'tasks' ? 'ul' : kind}>`, i];
}

/* ---------------- Raw Markdown highlighting (edit) ---------------- */
function hlInline(raw) {
  let s = esc(raw); const codes = [];
  s = s.replace(/`([^`]+)`/g, (m, c) => { codes.push(c); return `\u0000${codes.length - 1}\u0000`; });
  s = s.replace(/\[([^\]]+)\]\(([^)\s]+)\)/g, '<span class="mk">[</span><span class="lk">$1</span><span class="mk">]($2)</span>');
  s = s.replace(/\*\*([^*]+)\*\*/g, '<span class="mk">**</span>$1<span class="mk">**</span>');
  s = s.replace(/(^|[^*>])\*([^*\s][^*]*?)\*(?!\*)/g, '$1<span class="mk">*</span>$2<span class="mk">*</span>');
  s = s.replace(/\u0000(\d+)\u0000/g, (m, i) => `<span class="mk">\`</span>${codes[i]}<span class="mk">\`</span>`);
  return s;
}
function hl(body) {
  let inCode = false;
  return body.split('\n').map(l => {
    if (/^\s*```/.test(l)) { inCode = !inCode; return `<span class="mk">${esc(l)}</span>`; }
    if (inCode) return `<span class="codeln">${esc(l)}</span>`;
    let m, lead = '', pre = '', rest = l, cls = '';
    if ((m = l.match(/^(#{1,3}\s)(.*)$/))) { pre = m[1]; rest = m[2]; cls = 'h'; }
    else if ((m = l.match(/^(\s*)((?:[-*]|\d+\.) \[[ xX]\] )(.*)$/))) { lead = m[1]; pre = m[2]; rest = m[3]; cls = /x/i.test(m[2]) ? 'done' : ''; }
    else if ((m = l.match(/^(> ?)(.*)$/))) { pre = m[1]; rest = m[2]; }
    else if ((m = l.match(/^(\s*)([-*] |\d+\. )(.*)$/))) { lead = m[1]; pre = m[2]; rest = m[3]; }
    return `<span class="${cls}">${esc(lead)}${pre ? `<span class="mk">${esc(pre)}</span>` : ''}${hlInline(rest)}</span>`;
  }).join('\n') + '\n ';
}

/* ---------------- Components ----------------
   Every component takes an optional `state`: '', 'is-pressed', 'is-focused'
   and `disabled`. The phones and the documentation use these same builders. */
const TILE_COLORS = ['peach', 'sage', 'sky', 'butter'];
const attr = (o = {}) => `${o.act ? ` data-act="${o.act}"` : ''}${o.id ? ` data-id="${esc(o.id)}"` : ''}${o.disabled ? ' disabled' : ''}`;
const ui = {
  fab: (o = {}) => `<button class="pk-fab pk-sl ${o.state || ''}"${attr({ act: 'new', ...o })}>${ic('pencil')}New note</button>`,
  btn: (label, o = {}) => `<button class="pk-btn pk-sl ${o.kind || 'filled'} ${o.state || ''}"${attr(o)}>${o.icon ? ic(o.icon, 's20') : ''}${esc(label)}</button>`,
  iconBtn: (icon, label, o = {}) => `<button class="pk-iconbtn pk-sl ${o.tonal === false ? '' : 'tonal'} ${o.cls || ''} ${o.state || ''}"${attr(o)} aria-label="${esc(label)}">${ic(icon)}</button>`,
  tbtn: (k, label, o = {}) => `<button class="pk-tbtn pk-sl ${o.state || ''}" data-act="tool" data-k="${k}" aria-label="${label}" title="${label}"${o.disabled ? ' disabled' : ''}>${ic(k)}</button>`,
  toolbar: () => `<div class="pk-toolbar" role="toolbar" aria-label="Formatting">${TOOLS.map(([k, l]) => ui.tbtn(k, l)).join('')}</div>`,
  toggle: (mode, o = {}) => `<div class="pk-toggle" role="group" aria-label="Edit or preview">
      <button class="pk-sl ${o.pressed === 'edit' ? 'is-pressed' : ''} ${o.focused === 'edit' ? 'is-focused' : ''}" data-act="mode" data-m="edit" aria-pressed="${mode === 'edit'}">${ic('pencil', 's20')}Edit</button>
      <button class="pk-sl ${o.pressed === 'preview' ? 'is-pressed' : ''} ${o.focused === 'preview' ? 'is-focused' : ''}" data-act="mode" data-m="preview" aria-pressed="${mode === 'preview'}">${ic('eye', 's20')}Preview</button></div>`,
  field: (query, o = {}) => {
    const inner = o.static
      ? (query ? `<span class="val">${esc(query)}</span>` : `${o.state === 'is-focused' ? '<i class="pk-caret"></i>' : ''}<span class="ph">Search notes</span>`)
      : `${o.caret ? '<i class="pk-caret" style="position:absolute;left:50px"></i>' : ''}<input type="search" placeholder="Search notes" value="${esc(query)}" aria-label="Search notes" enterkeyhint="search">`;
    return `<label class="pk-field ${o.state || ''}">${ic('search', 's20')}${inner}<button class="pk-iconbtn sm clear pk-sl" data-act="clear" aria-label="Clear search" ${query ? '' : 'hidden'} style="background:none">${ic('close', 's20')}</button></label>`;
  },
  // Theme toggle on the notes list: shows what a tap switches to (moon while light, sun while dark).
  themeBtn: (dark, o = {}) => ui.iconBtn(dark ? 'sun' : 'moon', dark ? 'Switch to light theme' : 'Switch to dark theme', { act: 'theme', ...o }),
  // The search field's look as a button: on the notes list it opens search.
  entry: (o = {}) => `<button class="pk-field pk-entry pk-sl ${o.state || ''}" data-act="search" aria-label="Search notes">${ic('search', 's20')}<span class="ph">Search notes</span></button>`,
  label: t => `<div class="pk-label">${esc(t)}</div>`,
  count: n => `<p class="pk-count">${n} ${n === 1 ? 'note' : 'notes'}</p>`,
  card: (n, o = {}) => {
    const p = plain(n.body);
    return `<button class="pk-card pk-sl ${o.state || ''}" data-act="open" data-id="${esc(n.id)}"><div class="top"><span class="ttl${n.title ? '' : ' untitled'}">${esc(n.title || 'Untitled')}</span><time>${ago(n.edited)}</time></div><div class="pv${p ? '' : ' empty'}">${esc(p) || 'No text yet'}</div></button>`;
  },
  tile: (n, i, o = {}) => {
    const p = plain(n.body);
    return `<button class="pk-tile pk-sl ${TILE_COLORS[i % 4]} ${o.state || ''}" data-act="open" data-id="${esc(n.id)}"><span class="ttl${n.title ? '' : ' untitled'}">${esc(n.title || 'Untitled')}</span><span class="pin" aria-label="Pinned">${ic('pin', 's16')}</span><span class="pv${p ? '' : ' empty'}">${esc(p) || 'No text yet'}</span><time>${ago(n.edited)}</time></button>`;
  },
  result: (n, q, o = {}) => {
    const text = plain(n.body), ql = q.toLowerCase(), idx = text.toLowerCase().indexOf(ql);
    let snip;
    if (idx >= 0) { const a = Math.max(0, idx - 30); snip = (a > 0 ? '…' : '') + text.slice(a, idx + q.length + 70) + (idx + q.length + 70 < text.length ? '…' : ''); }
    else snip = text.slice(0, 96) + (text.length > 96 ? '…' : '');
    const re = new RegExp(reEsc(esc(q)), 'gi');
    const mark = s => esc(s).replace(re, m => `<mark>${m}</mark>`);
    return `<button class="pk-result pk-sl ${o.state || ''}" data-act="open" data-id="${esc(n.id)}"><span class="ttl">${mark(n.title || 'Untitled')}</span><span class="sn">${mark(snip) || 'No text yet'}</span></button>`;
  },
  task: (html, checked, o = {}) => `<div class="pk-task pk-sl ${o.state || ''}" role="checkbox" tabindex="0" aria-checked="${checked}" data-act="check"${o.line != null ? ` data-line="${o.line}"` : ''}><span class="pk-box">${ic('check', 's16')}</span><span class="tt">${html}</span></div>`,
  meta: (n, o = {}) => `<div class="pk-meta">${n.pinned ? `<span class="pk-chip">${ic('pin', 's16')}Pinned</span>` : ''}${o.saved ? `<span class="saved mt">${ic('check_circle', 's16')}Saved</span>` : `<span class="mt">${editedLabel(n.edited)}</span>`}</div>`,
  menu: (pinned, o = {}) => `<div class="pk-menu" role="menu">
      <button class="pk-mi pk-sl ${o.pressed === 0 ? 'is-pressed' : ''}" role="menuitem" data-act="pin">${ic(pinned ? 'unpin' : 'pin')}${pinned ? 'Unpin' : 'Pin to top'}</button>
      <button class="pk-mi pk-sl ${o.pressed === 1 ? 'is-pressed' : ''}" role="menuitem" data-act="export">${ic('export')}Export as .md</button>
      <button class="pk-mi pk-sl danger ${o.pressed === 2 ? 'is-pressed' : ''}" role="menuitem" data-act="ask-delete">${ic('trash')}Delete note</button></div>`,
  dialog: (title, o = {}) => `<div class="pk-dialog" role="alertdialog" aria-label="Delete note"><h3>Delete “${esc(title || 'Untitled')}”?</h3><p>This note will be removed from this device. You can’t undo this.</p><div class="acts">${ui.btn('Cancel', { kind: 'text', act: 'close', state: o.cancelState })}${ui.btn('Delete', { kind: 'danger', act: 'delete', state: o.deleteState })}</div></div>`,
  snack: (text, o = {}) => `<div class="pk-snack ${o.error ? 'error' : ''}" role="status">${ic(o.error ? 'alert' : 'check_circle', 's20')}<span>${text}</span></div>`,
  empty: (kind, q = '') => {
    const E = {
      notes: ['note', 'No notes yet', 'Tap New note to start writing, or bring in a .md file with the import button.'],
      start: ['search', 'Search your notes', 'Type a word to look through every title and note.'],
      none: ['search_off', `No notes match “${esc(q)}”`, 'Check the spelling, or try a shorter word.'],
    }[kind];
    return `<div class="pk-empty"><div class="art">${ic(E[0], 's40')}</div><h3>${E[1]}</h3><p>${E[2]}</p></div>`;
  },
};

/* ---------------- Sample data ---------------- */
const NOW = Date.now();
const BASE = {
  welcome: { id: 'welcome', title: 'Welcome to MyLoggiz', pinned: true, ago: 4 * 24 * 60, body:
`MyLoggiz keeps your notes as plain **Markdown**. Type the symbols as you write, then switch to *Preview* to read the note formatted.

## The basics
- Start a line with \`#\` to make a heading
- Wrap words in \`**\` for **bold** or \`*\` for *italic*
- Start a line with \`- \` for a list, or \`- [ ] \` for a checklist

## Your notes stay here
Every note lives on this device, with no account and no sync. Export any note as a \`.md\` file and open it in another editor. More about the format at [commonmark.org](https://commonmark.org).` },
  weekend: { id: 'weekend', title: 'Weekend checklist', pinned: true, ago: 35, body:
`Tick items in **Preview**. The text changes too, so the note still makes sense in any editor.

## Saturday
- [x] Farmers market before 10
- [ ] Return library books
- [ ] Call grandma

## Sunday
- [ ] Bike tune-up at *Spoke & Chain*
- [ ] Prep lunches for the week
- [x] Water the plants

> Leave Sunday evening empty.` },
  snippets: { id: 'snippets', title: 'Snippets & quotes', pinned: false, ago: 120, body:
`## Undo the last commit
Keeps your changes and removes only the commit:

\`\`\`bash
git reset --soft HEAD~1
\`\`\`

## Worth keeping
> The faintest ink is better than the best memory.
> *Chinese proverb*

Reading list:
1. *A Pattern Language* by Christopher Alexander
2. *The Elements of Typographic Style*
3. [The Markdown guide](https://www.markdownguide.org)` },
  q4: { id: 'q4', title: 'Q4 planning call', pinned: false, ago: 26 * 60, body:
`Owners for each launch need to be named by **Friday**.
- Budget review moves to the 12th
- Ask Dana for the hiring plan` },
  gifts: { id: 'gifts', title: 'Gift ideas', pinned: false, ago: 3 * 24 * 60, body:
`- [ ] Mum: the blue ceramic planter
- [ ] Theo: climbing day pass
- [x] Sam: *Piranesi*, hardback` },
  sourdough: { id: 'sourdough', title: 'Sourdough timings', pinned: false, ago: 6 * 24 * 60, body:
`Feed starter at 8, mix at 12. Bulk ferment about **5 hours** at 24°C, then shape and cold proof overnight.` },
  ideas: { id: 'ideas', title: 'Ideas', pinned: false, ago: 12 * 24 * 60, body:
`- A pocket field guide to city trees
- Recipe cards written in Markdown` },
  move: { id: 'move', title: 'Apartment move', pinned: false, ago: 25 * 24 * 60, body:
`## Before
- Book the van for the 30th
- Change address at the bank

## After
- Measure the hallway for the bookcase` },
  imported: { id: 'ideas-2', title: 'Ideas', pinned: false, ago: 0, body:
`## From my old editor
- Weekly review template
- Learn to bind a notebook by hand` },
  blank: { id: 'blank', title: '', pinned: false, ago: 0, body: '' },
  release: { id: 'release', title: 'Release day', pinned: false, ago: 20, body:
`Checklists and code blocks can sit inside a list item too. Indent them under the item, like a nested list.

## Ship 2.4
- [x] Freeze the branch
- [ ] Run the checks
  - [x] Unit tests on both platforms
  - [ ] Build the iOS app from Xcode, install it on a real phone and walk through every screen once before tagging
  \`\`\`bash
  ./gradlew testAndroidHostTest iosSimulatorArm64Test
  \`\`\`
- [ ] Tag the release
  1. Write the release notes
  2. Push the tag
     \`\`\`bash
     git tag v2.4 && git push --tags
     \`\`\`

> Before you tag, in a quote:
> - [ ] Read the changelog once more
> - [ ] Check the version number

## After the launch
- Support
  - [x] Answer the questions that came in overnight, starting with the ones about importing notes from other editors
  - [ ] Thank the beta testers` },
  trip: { id: 'trip', title: 'Lisbon trip', pinned: false, ago: 50, body:
`Lists nest when you indent an item under the one above: two spaces under \`- \`, three under \`1. \`.

## Before we go
1. Book the flights
2. Reserve the flat in Alfama
   1. Ask about late check-in
   2. Confirm the deposit
      1. Card, not cash
3. Packing
   - Light jacket
   - Walking shoes

## Ideas for the evenings
- Food
  - Fado dinner
    - Book a table for Friday
  - Time Out Market
- Views
  1. Miradouro da Senhora do Monte
  2. Santa Luzia at sunset` },
};
const mk = (k, over = {}) => { const b = BASE[k]; return { id: b.id, title: b.title, pinned: b.pinned, body: b.body, edited: NOW - b.ago * MIN, ...over }; };
const IN_USE = ['welcome', 'weekend', 'snippets', 'q4', 'gifts', 'sourdough', 'ideas', 'move'];
const DATASETS = {
  first: () => [mk('welcome', { edited: NOW }), mk('weekend', { pinned: false, edited: NOW - 1000 }), mk('snippets', { edited: NOW - 2000 })],
  inuse: () => IN_USE.map(k => mk(k)),
  unpinned: () => IN_USE.map(k => mk(k, { pinned: false })),
  manyPinned: () => IN_USE.map(k => mk(k, ['q4', 'gifts', 'sourdough'].includes(k) ? { pinned: true } : {})),
  none: () => [],
  imported: () => [...IN_USE.map(k => mk(k)), mk('imported')],
  deleted: () => IN_USE.filter(k => k !== 'snippets').map(k => mk(k)),
  withBlank: () => [...IN_USE.map(k => mk(k)), mk('blank')],
};
const sortNotes = ns => [...ns].sort((a, b) => (b.pinned - a.pinned) || (b.edited - a.edited));

/* ---------------- Phone chrome ---------------- */
const env = { platform: 'ios' };
function statusBar() {
  const ios = env.platform === 'ios';
  const sig = ios
    ? '<svg width="19" height="12" viewBox="0 0 19 12" fill="currentColor"><rect x="0" y="8" width="3.2" height="4" rx=".7"/><rect x="5.2" y="5.5" width="3.2" height="6.5" rx=".7"/><rect x="10.4" y="3" width="3.2" height="9" rx=".7"/><rect x="15.6" y="0" width="3.2" height="12" rx=".7"/></svg>'
    : '<svg width="15" height="15" viewBox="0 0 14 14" fill="currentColor"><path d="M14 0v14H0z"/></svg>';
  const wifi = '<svg width="17" height="12" viewBox="0 0 16 12" fill="currentColor"><path d="M8 12l-2.4-3a3.4 3.4 0 014.8 0zM3.6 6.5a6.3 6.3 0 018.8 0l1.4-1.6a8.5 8.5 0 00-11.6 0zM.4 3.3a10.9 10.9 0 0115.2 0L16 2.8A11.7 11.7 0 000 2.8z"/></svg>';
  const bat = ios
    ? '<svg width="27" height="13" viewBox="0 0 26 12"><rect x=".5" y=".5" width="22" height="11" rx="3.2" fill="none" stroke="currentColor" opacity=".4"/><rect x="2" y="2" width="17" height="8" rx="2" fill="currentColor"/><path d="M24 4v4a2 2 0 000-4z" fill="currentColor" opacity=".45"/></svg>'
    : '<svg width="10" height="15" viewBox="0 0 9 14" fill="currentColor"><rect x="2.5" y="0" width="4" height="1.5"/><rect x="0" y="1.5" width="9" height="12.5" rx="1.5"/></svg>';
  return `<div class="pk-status"><span>9:41</span>${ios ? '<span class="pk-island"></span>' : '<span class="pk-punch"></span>'}<span class="icons">${sig}${wifi}${bat}</span></div>`;
}
function keyboard() {
  const ios = env.platform === 'ios', row = s => [...s].map(k => `<i>${k}</i>`).join('');
  return `<div class="pk-kb" aria-hidden="true">
    <div class="pk-kr">${row('qwertyuiop')}</div><div class="pk-kr r2">${row('asdfghjkl')}</div>
    <div class="pk-kr"><i class="fn">⇧</i>${row('zxcvbnm')}<i class="fn">⌫</i></div>
    <div class="pk-kr"><i class="fn w">${ios ? '123' : '?123'}</i>${ios ? '' : '<i class="fn">,</i>'}<i class="sp">${ios ? 'space' : ''}</i>${ios ? '' : '<i class="fn">.</i>'}<i class="fn w ret">${ios ? 'return' : '↵'}</i></div></div>`;
}

/* ---------------- Phone (one running copy of the app) ---------------- */
const registry = new Set();
class Phone {
  constructor(host, o = {}) {
    this.host = host;
    const { notes, ...rest } = o;
    this.notes = (typeof notes === 'function' ? notes : DATASETS[notes || 'inuse'])();
    Object.assign(this, { screen: 'list', noteId: null, mode: 'preview', menu: false, dialog: false, sheet: false, snack: null, query: '', kb: false, focus: null, menuPressed: null }, rest);
    host.addEventListener('click', e => this.onClick(e));
    host.addEventListener('input', e => this.onInput(e));
    host.addEventListener('keydown', e => { if ((e.key === 'Enter' || e.key === ' ') && e.target.matches('[data-act="check"]')) { e.preventDefault(); this.onClick(e); } });
    host.addEventListener('mousedown', e => { if (e.target.closest('.pk-tbtn')) e.preventDefault(); });
    host.addEventListener('focusin', () => this.dropStatic());
    host.addEventListener('paste', e => { if (e.target.matches('.pk-title')) { e.preventDefault(); document.execCommand('insertText', false, (e.clipboardData || window.clipboardData).getData('text').replace(/\n/g, ' ')); } });
    registry.add(this);
    this.render();
  }
  get note() { return this.notes.find(n => n.id === this.noteId); }
  dropStatic() {
    if (!this.focus) return;
    this.focus = null;
    this.host.querySelectorAll('.is-editing,.is-caret,.pk-field.is-focused').forEach(el => el.classList.remove('is-editing', 'is-caret', 'is-focused'));
    this.host.querySelectorAll('.pk-field .pk-caret').forEach(el => el.remove());
    this.host.querySelector('.pk-screen').classList.remove('title-editing');
  }

  listView() {
    const all = sortNotes(this.notes), pinned = all.filter(n => n.pinned), rest = all.filter(n => !n.pinned);
    return `<header class="pk-listbar"><h1>Notes</h1><div class="acts">${ui.iconBtn('import', 'Import a .md file', { act: 'import' })}${ui.themeBtn(document.documentElement.getAttribute('data-theme') === 'dark')}</div></header><div class="pk-listsearch">${ui.entry()}</div>
      <div class="pk-scroll">${pinned.length ? ui.label('Pinned') + `<div class="pk-tiles">${pinned.map((n, i) => ui.tile(n, i)).join('')}</div>` : ''}
      ${rest.length ? ui.label('Recent') + `<div class="pk-cards">${rest.map(n => ui.card(n)).join('')}</div>` : ''}
      ${all.length ? ui.count(all.length) : ui.empty('notes')}<div style="height:96px"></div></div>${ui.fab()}`;
  }
  noteView() {
    const n = this.note; if (!n) { this.screen = 'list'; return this.listView(); }
    const edit = this.mode === 'edit';
    const back = ui.iconBtn(env.platform === 'ios' ? 'back_ios' : 'back_android', 'Back to notes', { act: 'back' });
    const header = `<header class="pk-notebar">${back}${ui.toggle(this.mode)}${ui.iconBtn('more', 'More actions', { act: 'menu' })}</header>`;
    const titleCls = this.focus === 'title' ? ' is-editing' : '';
    const body = edit
      ? `<div class="pk-editor${this.focus === 'body' && !n.body ? ' is-caret' : ''}"><pre aria-hidden="true">${hl(n.body)}</pre><textarea spellcheck="false" placeholder="Start writing. Markdown works here." aria-label="Note text">${esc(n.body)}</textarea></div>`
      : (n.body.trim() ? `<article class="pk-md">${md(n.body)}</article>` : `<p class="pk-empty-note">This note is empty. Switch to Edit to start writing.</p>`);
    return `${header}<div class="pk-scroll"><div class="pk-note"><div class="pk-title${titleCls}" contenteditable="true" spellcheck="false" role="textbox" aria-label="Note title" data-field="title">${esc(n.title)}</div>${ui.meta(n, { saved: edit && Date.now() - n.edited < 4000 })}${body}</div></div>${edit ? ui.toolbar() : ''}`;
  }
  searchView() {
    const back = ui.iconBtn(env.platform === 'ios' ? 'back_ios' : 'back_android', 'Back to notes', { act: 'back', tonal: false });
    return `<header class="pk-searchbar">${back}${ui.field(this.query, { state: this.focus === 'search' ? 'is-focused' : '', caret: this.focus === 'search' && !this.query })}</header>
      <div class="pk-scroll"><div class="results">${this.results()}</div><div style="height:24px"></div></div>`;
  }
  results() {
    const q = this.query.trim();
    if (!q) return ui.empty('start');
    const ql = q.toLowerCase(), hits = [];
    this.notes.forEach(n => {
      const t = (n.title || '').toLowerCase().includes(ql), x = plain(n.body).toLowerCase().includes(ql);
      if (t || x) hits.push({ n, t });
    });
    if (!hits.length) return ui.empty('none', q);
    hits.sort((a, b) => (b.t - a.t) || (b.n.edited - a.n.edited));
    const tm = hits.filter(h => h.t), xm = hits.filter(h => !h.t);
    const list = arr => `<div class="pk-cards">${arr.map(h => ui.result(h.n, q)).join('')}</div>`;
    return (tm.length ? ui.label('In titles') + list(tm) : '') + (xm.length ? ui.label('In note text') + list(xm) : '');
  }
  overlays() {
    let o = '';
    const n = this.note;
    if (this.menu && n) o += `<div class="pk-catch" data-act="close"></div>${ui.menu(n.pinned, { pressed: this.menuPressed })}`;
    if (this.dialog && n) o += `<div class="pk-scrim">${ui.dialog(n.title)}</div>`;
    if (this.sheet) o += `<div class="pk-sys" data-act="dismiss"><div class="sheet"><div class="grab"></div>
      <div class="hd"><span>Choose a file</span><button data-act="dismiss">Cancel</button></div>
      <button class="file" data-act="pick" data-file="ok"><span class="doc">MD</span><span>Ideas.md<small>Downloads, 2 KB</small></span></button>
      <button class="file" data-act="pick" data-file="bad"><span class="doc">MD</span><span>Recipes.md<small>Downloads, 4.1 MB</small></span></button>
      <div class="note">System file picker, drawn here as a stand-in. Only .md files can be picked.</div></div></div>`;
    if (this.snack) o += ui.snack(this.snack.text, { error: this.snack.error });
    return o;
  }
  render(refocus) {
    const content = this.screen === 'list' ? this.listView() : this.screen === 'search' ? this.searchView() : this.noteView();
    const kbOn = (this.screen === 'note' && (this.mode === 'edit' || this.focus === 'title')) || (this.screen === 'search' && this.kb);
    this.host.innerHTML = `<div class="pk pk-phone ${env.platform}"><div class="pk-screen${kbOn ? ' kb-on' : ''}${this.focus === 'title' ? ' title-editing' : ''}" data-screen="${this.screen}">${statusBar()}<div class="pk-main">${content}${this.overlays()}</div>${this.screen !== 'list' ? keyboard() : ''}<div class="pk-home"><i></i></div></div></div>`;
    if (this.scrollTop) { const s = this.host.querySelector('.pk-scroll'); if (s) s.scrollTop = this.scrollTop; this.scrollTop = 0; }
    if (refocus) { const el = this.host.querySelector(refocus); if (el) el.focus({ preventScroll: true }); }
  }
  toast(text, error) {
    clearTimeout(this.t); this.snack = { text, error }; this.render();
    this.t = setTimeout(() => { this.snack = null; const s = this.host.querySelector('.pk-snack'); if (s) s.remove(); }, 3500);
  }
  onClick(e) {
    const t = e.target.closest('[data-act]'); if (!t || !this.host.contains(t)) return;
    const act = t.dataset.act, n = this.note;
    if (act === 'link') { e.preventDefault(); return this.toast(`Opening ${esc(t.dataset.url.replace(/^https?:\/\//, '').replace(/\/$/, ''))} in your browser`); }
    if (act === 'dismiss' && t !== e.target && !e.target.closest('button[data-act="dismiss"]')) return;
    this.focus = null; this.menuPressed = null;
    switch (act) {
      case 'open': this.noteId = t.dataset.id; this.screen = 'note'; this.mode = 'preview'; this.snack = null; this.render(); break;
      case 'back': this.screen = 'list'; this.menu = this.dialog = false; this.query = ''; this.kb = false; this.snack = null; this.render(); break;
      case 'search': this.screen = 'search'; this.kb = true; this.snack = null; this.render('.pk-field input'); break;
      case 'new': {
        const nn = { id: 'n' + Date.now(), title: '', body: '', pinned: false, edited: Date.now() };
        this.notes.push(nn); this.noteId = nn.id; this.screen = 'note'; this.mode = 'edit'; this.snack = null;
        this.render('.pk-editor textarea'); break;
      }
      case 'import': this.sheet = true; this.snack = null; this.render(); break;
      case 'theme': {
        // Flip the page theme through the site's Light/Dark control, so the choice is remembered.
        const next = document.documentElement.getAttribute('data-theme') === 'dark' ? 'light' : 'dark';
        const ctl = document.querySelector(`[data-theme-v="${next}"]`);
        if (ctl) ctl.click(); else document.documentElement.setAttribute('data-theme', next);
        this.render(); break;
      }
      case 'dismiss': this.sheet = false; this.render(); break;
      case 'pick':
        this.sheet = false;
        if (t.dataset.file === 'ok') { this.notes.push({ ...mk('imported'), id: 'imp' + Date.now(), edited: Date.now() }); this.toast('Imported “Ideas”'); }
        else this.toast('Couldn’t import “Recipes.md”. The file isn’t readable text.', true);
        break;
      case 'mode': this.mode = t.dataset.m; this.render(this.mode === 'edit' ? '.pk-editor textarea' : null); break;
      case 'menu': this.menu = true; this.render(); break;
      case 'close': this.menu = false; this.dialog = false; this.render(); break;
      case 'pin': if (n) { n.pinned = !n.pinned; this.menu = false; this.toast(n.pinned ? 'Pinned to the top of your notes' : 'Unpinned'); } break;
      case 'export': if (n) { this.menu = false; this.toast(`Exported “${esc(n.title || 'Untitled')}.md”`); } break;
      case 'ask-delete': this.menu = false; this.dialog = true; this.render(); break;
      case 'delete': this.notes = this.notes.filter(x => x !== n); this.dialog = false; this.screen = 'list'; this.toast('Note deleted'); break;
      case 'clear': this.query = ''; this.render('.pk-field input'); break;
      case 'check': {
        if (!n) break;
        const L = n.body.split('\n'), i = +t.dataset.line;
        L[i] = L[i].replace(/^((?:\s*>)*\s*(?:[-*]|\d+\.) )\[([ xX])\]/, (all, pre, box) => pre + (box === ' ' ? '[x]' : '[ ]'));
        n.body = L.join('\n'); n.edited = Date.now();
        this.scrollTop = this.host.querySelector('.pk-scroll').scrollTop; this.render(); break;
      }
      case 'tool': this.applyTool(t.dataset.k); break;
    }
  }
  onInput(e) {
    const n = this.note;
    if (e.target.matches('.pk-editor textarea') && n) {
      n.body = e.target.value; n.edited = Date.now();
      e.target.parentElement.classList.remove('is-caret');
      this.host.querySelector('.pk-editor pre').innerHTML = hl(n.body);
      const mt = this.host.querySelector('.pk-meta .mt');
      if (mt && !mt.classList.contains('saved')) { mt.outerHTML = `<span class="saved mt">${ic('check_circle', 's16')}Saved</span>`; }
    } else if (e.target.matches('.pk-title') && n) {
      n.title = e.target.textContent.replace(/\n/g, ' '); n.edited = Date.now();
    } else if (e.target.matches('.pk-field input')) {
      this.query = e.target.value;
      this.host.querySelector('.results').innerHTML = this.results();
      const c = this.host.querySelector('.pk-field .clear'); if (c) c.hidden = !this.query;
    }
  }
  applyTool(k) {
    const ta = this.host.querySelector('.pk-editor textarea'); if (!ta) return;
    const v = ta.value, s = ta.selectionStart, e = ta.selectionEnd, sel = v.slice(s, e);
    const lineStart = v.lastIndexOf('\n', s - 1) + 1;
    const prefix = { h: '## ', ul: '- ', task: '- [ ] ', quote: '> ' }[k];
    let nv, ns, ne;
    // Line syntax goes after the line's indentation, so a nested item stays nested.
    const at = lineStart + v.slice(lineStart).match(/^[ \t]*/)[0].length;
    if (prefix) { nv = v.slice(0, at) + prefix + v.slice(at); ns = Math.max(s, at) + prefix.length; ne = Math.max(e, at) + prefix.length; }
    else if (k === 'b' || k === 'i') {
      const w = k === 'b' ? '**' : '*', inner = sel || (k === 'b' ? 'bold' : 'italic');
      nv = v.slice(0, s) + w + inner + w + v.slice(e); ns = s + w.length; ne = ns + inner.length;
    } else if (k === 'code') {
      const inner = sel || 'code', before = (s > 0 && v[s - 1] !== '\n') ? '\n' : '';
      nv = v.slice(0, s) + before + '```\n' + inner + '\n```\n' + v.slice(e); ns = s + before.length + 4; ne = ns + inner.length;
    } else if (k === 'link') {
      const txt = sel || 'link text';
      nv = v.slice(0, s) + `[${txt}](https://)` + v.slice(e);
      if (sel) { ns = s + txt.length + 3; ne = ns + 8; } else { ns = s + 1; ne = ns + txt.length; }
    }
    ta.value = nv; ta.focus({ preventScroll: true }); ta.setSelectionRange(ns, ne);
    ta.dispatchEvent(new Event('input', { bubbles: true }));
  }
}
function setPlatform(p) { env.platform = p; registry.forEach(ph => { if (ph.host.isConnected) ph.render(); else registry.delete(ph); }); }

global.Pocket = { FAMILIES, COLORS, TYPE, SPACE, RADIUS, ELEVATION, ICONS, ICON_NAMES, TOOLS, hexA, colorCss, shadowCss, contrast, tokenHex, ic, ui, md, hl, esc, BASE, mk, DATASETS, Phone, env, setPlatform, registry };
})(window);

/* Documentation helpers used by the design-system previews (not part of the app) */
(function (P) {
  const STATES = [['Enabled', {}], ['Hovered', { state: 'is-hovered' }], ['Pressed', { state: 'is-pressed' }], ['Focused', { state: 'is-focused' }], ['Disabled', { disabled: true }]];
  const cell = (label, html, cls = '') => `<figure class="pkd-cell ${cls}"><div class="pkd-stage">${html}</div><figcaption>${label}</figcaption></figure>`;
  const row = (title, cells, cls = '') => `<section class="pkd-row">${title ? `<h4>${title}</h4>` : ''}<div class="pkd-cells ${cls}">${cells.map(c => cell(c[0], c[1], c[2])).join('')}</div></section>`;
  const states = (make, only) => (only ? STATES.filter(s => only.includes(s[0])) : STATES).map(([l, o]) => [l, make(o)]);
  const mount = (rows, id = 'root') => { const el = document.getElementById(id); el.classList.add('pk', 'pkd'); el.innerHTML = rows.join(''); };
  P.doc = { STATES, cell, row, states, mount };
})(window.Pocket);
