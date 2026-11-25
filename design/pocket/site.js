/* ==========================================================================
   MyLoggiz Pocket · documentation site chrome
   Top bar (Design system · Notes list · Note · Search), theme and platform
   toggles, the per-page sidebar with scroll-spy, and the screen-page renderer.
   Load in <head> so the theme is applied before the first paint.
   ========================================================================== */
(function (global) {
'use strict';

const PAGES = [
  ['design-system', 'index.html', 'Design system'],
  ['notes-list', 'notes-list.html', 'Notes list'],
  ['note', 'note.html', 'Note'],
  ['search', 'search.html', 'Search'],
];

/* Per-viewer conveniences only; the pages work without storage. */
const store = {
  get(k) { try { return localStorage.getItem(k); } catch (e) { return null; } },
  set(k, v) { try { localStorage.setItem(k, v); } catch (e) {} },
};
const esc = s => String(s ?? '').replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');
const slug = s => String(s).replace(/([a-z0-9])([A-Z])/g, '$1-$2').toLowerCase().replace(/[^a-z0-9]+/g, '-').replace(/^-|-$/g, '');

/* ---------- Theme: follow the system until the viewer picks one ---------- */
const root = document.documentElement;
const mq = global.matchMedia('(prefers-color-scheme: dark)');
let themeChoice = store.get('pocket-theme');
if (themeChoice !== 'light' && themeChoice !== 'dark') themeChoice = null;
const themeListeners = [];
const theme = () => themeChoice || (mq.matches ? 'dark' : 'light');
function applyTheme() {
  const t = theme();
  root.setAttribute('data-theme', t);
  document.querySelectorAll('[data-theme-v]').forEach(b => b.setAttribute('aria-pressed', String(b.dataset.themeV === t)));
  themeListeners.forEach(f => f(t));
}
mq.addEventListener('change', () => { if (!themeChoice) applyTheme(); });
applyTheme();

/* ---------- Platform (screen pages) ---------- */
let platform = store.get('pocket-platform') === 'android' ? 'android' : 'ios';
function applyPlatform() {
  document.querySelectorAll('[data-plat-v]').forEach(b => b.setAttribute('aria-pressed', String(b.dataset.platV === platform)));
  if (global.Pocket) global.Pocket.setPlatform(platform);
}

/* ---------- Top bar ---------- */
function topBar(page, withPlatform) {
  const tabs = PAGES.map(([k, href, label]) => `<a href="${href}"${k === page ? ' aria-current="page"' : ''}>${label}</a>`).join('');
  const seg = (attr, label, opts) => `<span class="st-ctl"><span>${label}</span><span class="st-seg" role="group" aria-label="${label}">${opts.map(([v, l]) => `<button class="btnreset" type="button" ${attr}="${v}" aria-pressed="false">${l}</button>`).join('')}</span></span>`;
  const el = document.createElement('header');
  el.className = 'st-top';
  el.innerHTML = `<div class="in">
    <a class="st-brand" href="index.html"><img src="../brand/myloggiz-icon-512.png" alt="">MyLoggiz Pocket</a>
    <nav class="st-tabs" aria-label="Design">${tabs}</nav>
    <div class="st-ctls">${withPlatform ? seg('data-plat-v', 'Platform', [['ios', 'iOS'], ['android', 'Android']]) : ''}${seg('data-theme-v', 'Theme', [['light', 'Light'], ['dark', 'Dark']])}</div>
  </div>`;
  document.body.prepend(el);
  el.addEventListener('click', e => {
    const t = e.target.closest('[data-theme-v]');
    if (t) { themeChoice = t.dataset.themeV; store.set('pocket-theme', themeChoice); applyTheme(); return; }
    const p = e.target.closest('[data-plat-v]');
    if (p) { platform = p.dataset.platV; store.set('pocket-platform', platform); applyPlatform(); }
  });
  /* The bar is sticky on wide screens only; anchors offset by its height */
  const measure = () => root.style.setProperty('--top-h', (getComputedStyle(el).position === 'sticky' ? el.offsetHeight : 0) + 'px');
  new ResizeObserver(measure).observe(el);
  global.addEventListener('resize', measure);
  measure();
  applyTheme();
  applyPlatform();
}

/* ---------- Sidebar + scroll-spy ----------
   items: { hd: 'Heading' } | { gh: 'Group label' } | { id, label, sub? } */
function sidebar(items) {
  const side = document.getElementById('side');
  side.innerHTML = items.map(it => it.hd ? `<div class="hd">${esc(it.hd)}</div>`
    : it.gh ? `<div class="gh">${esc(it.gh)}</div>`
    : `<a href="#${esc(it.id)}"${it.sub ? ' class="sub"' : ''}>${esc(it.label)}</a>`).join('');
  const links = [...side.querySelectorAll('a')].map(a => [a, document.getElementById(a.getAttribute('href').slice(1))]).filter(([, t]) => t);
  let current = null, queued = false;
  function setCurrent(a) {
    if (a === current) return;
    if (current) current.removeAttribute('aria-current');
    current = a;
    if (!a) return;
    a.setAttribute('aria-current', 'location');
    /* keep the active link in view inside the sidebar without scrolling the page */
    const r = a.getBoundingClientRect(), sr = side.getBoundingClientRect(), pad = 48;
    if (side.scrollHeight > side.clientHeight) {
      const top = r.top - sr.top + side.scrollTop;
      if (top < side.scrollTop + pad) side.scrollTop = top - pad;
      else if (top + r.height > side.scrollTop + side.clientHeight - pad) side.scrollTop = top + r.height - side.clientHeight + pad;
    }
    if (side.scrollWidth > side.clientWidth) {
      const left = r.left - sr.left + side.scrollLeft;
      if (left < side.scrollLeft || left + r.width > side.scrollLeft + side.clientWidth) side.scrollLeft = left - 16;
    }
  }
  function spy() {
    queued = false;
    const line = (parseFloat(getComputedStyle(root).getPropertyValue('--top-h')) || 0) + 48;
    let active = links[0];
    for (const l of links) { if (l[1].getBoundingClientRect().top <= line) active = l; }
    const atEnd = global.innerHeight + global.scrollY >= document.documentElement.scrollHeight - 2;
    if (atEnd) { for (const l of links) { if (l[1].getBoundingClientRect().top < global.innerHeight - 40) active = l; } }
    setCurrent(active && active[0]);
  }
  const onScroll = () => { if (!queued) { queued = true; requestAnimationFrame(spy); } };
  global.addEventListener('scroll', onScroll, { passive: true });
  global.addEventListener('resize', onScroll);
  spy();
}

/* Content is rendered by script, so the browser's own jump to #hash happens
   too early. Jump again once the content (and the fonts) are in place. */
function goToHash() {
  const id = decodeURIComponent(location.hash.slice(1));
  if (!id) return;
  const jump = () => { const el = document.getElementById(id); if (el) el.scrollIntoView({ behavior: 'instant', block: 'start' }); };
  jump();
  let userScrolled = false;
  const mark = () => { userScrolled = true; };
  ['wheel', 'touchstart', 'keydown'].forEach(ev => global.addEventListener(ev, mark, { once: true, passive: true }));
  if (document.fonts && document.fonts.ready) document.fonts.ready.then(() => { if (!userScrolled) jump(); });
  /* previews above the target grow as they load: follow the target for a few seconds */
  const main = document.getElementById('main');
  if (main) {
    const ro = new ResizeObserver(() => { if (!userScrolled) jump(); });
    ro.observe(main);
    setTimeout(() => ro.disconnect(), 4000);
  }
}

/* ---------- Screen pages ----------
   feature: { page, title, intro, spec[], live, groups: [{ id?, h, p, v: [[title, caption, phoneOpts]] }], foot } */
function screenPage(f) {
  const P = global.Pocket;
  topBar(f.page, true);
  const ids = new Set(['overview', 'try-it']);
  const uid = s => { const b = slug(s); let i = b, n = 2; while (ids.has(i)) i = `${b}-${n++}`; ids.add(i); return i; };
  f.groups.forEach(g => { g.id = g.id && !ids.has(g.id) ? (ids.add(g.id), g.id) : uid(g.h); g.v.forEach(v => { v.id = uid(v[0]); }); });

  const main = document.getElementById('main');
  main.innerHTML = `<header class="sc-head" id="overview">
      <div><h1 class="st-h1">${esc(f.title)}</h1><p class="st-lede">${esc(f.intro)}</p></div>
      <ul class="sc-spec">${f.spec.map(s => `<li>${esc(s)}</li>`).join('')}</ul>
    </header>
    <div class="sc-layout">
      <aside class="sc-live" id="try-it"><h2>Try it</h2><p>The whole prototype, starting here. Every screen is reachable.</p><div class="sc-frame" data-frame="live"></div><button class="btnreset sc-reset" type="button" data-reset="live">Reset</button></aside>
      <div class="sc-groups">${f.groups.map((g, gi) => `<section class="sc-group" id="${g.id}"><h2>${esc(g.h)}</h2><p>${esc(g.p)}</p><div class="sc-grid">${g.v.map((v, vi) => `
        <figure class="sc-v" id="${v.id}"><figcaption><div class="t"><b>${esc(v[0])}</b><button class="btnreset sc-reset" type="button" data-reset="${gi}-${vi}" aria-label="Reset ${esc(v[0])}">Reset</button></div><span>${esc(v[1])}</span></figcaption><div class="sc-frame" data-frame="${gi}-${vi}"></div></figure>`).join('')}</div></section>`).join('')}</div>
    </div>
    ${f.foot ? `<footer class="st-foot">${esc(f.foot)}</footer>` : ''}`;

  /* Scale each 413×872 phone to its frame */
  const ro = new ResizeObserver(entries => entries.forEach(en => en.target.style.setProperty('--k', en.contentRect.width / 413)));
  const optsFor = key => key === 'live' ? f.live : f.groups[+key.split('-')[0]].v[+key.split('-')[1]][2];
  function mount(key) {
    const frame = main.querySelector(`[data-frame="${key}"]`);
    frame.innerHTML = '';
    const host = document.createElement('div'); host.className = 'host';
    frame.appendChild(host);
    const { notes, ...rest } = optsFor(key);
    new P.Phone(host, { notes: notes || 'inuse', ...rest });
    ro.observe(frame);
  }
  main.querySelectorAll('[data-frame]').forEach(fr => mount(fr.dataset.frame));
  main.addEventListener('click', e => { const r = e.target.closest('[data-reset]'); if (r) mount(r.dataset.reset); });

  sidebar([
    { hd: f.title },
    { id: 'overview', label: 'Overview' },
    { id: 'try-it', label: 'Try it' },
    ...f.groups.flatMap(g => [{ id: g.id, label: g.h }, ...g.v.map(v => ({ id: v.id, label: v[0], sub: true }))]),
  ]);
  goToHash();
}

global.Site = { topBar, sidebar, goToHash, screenPage, slug, esc, theme, onTheme: f => themeListeners.push(f) };
})(window);
