// Shared code for every page: API calls, login state, theme, header and small helpers.

const store = {
  get token() { return localStorage.getItem('umu-token'); },
  get user() { try { return JSON.parse(localStorage.getItem('umu-user')); } catch (e) { return null; } },
  save(res) { localStorage.setItem('umu-token', res.token); localStorage.setItem('umu-user', JSON.stringify(res.user)); },
  clear() { localStorage.removeItem('umu-token'); localStorage.removeItem('umu-user'); },
};

/** Calls the backend. Returns parsed JSON (or null for 204). Throws Error(message) on failure. */
async function api(path, method = 'GET', body) {
  const headers = {};
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  if (store.token) headers.Authorization = 'Bearer ' + store.token;
  const res = await fetch('/api' + path, { method, headers, body: body === undefined ? undefined : JSON.stringify(body) });
  if (res.status === 401 && store.token) { store.clear(); }
  if (res.status === 204) return null;
  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(data.error || (res.status === 401 ? 'Please sign in first' : res.status === 403 ? 'You are not allowed to do that' : 'Something went wrong'));
  return data;
}

const $ = (id) => document.getElementById(id);
const param = (name) => new URLSearchParams(location.search).get(name);
const esc = (s) => String(s ?? '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const date = (iso) => iso ? new Date(iso).toLocaleDateString(undefined, { day: 'numeric', month: 'short', year: 'numeric' }) : '';
const isWriter = () => store.user && store.user.role === 'WRITER';
const typeLabel = (t) => t === 'FANFIC' ? 'Fan fiction' : 'Original novel';
const stars = (n) => '<span class="star-text" aria-label="' + n + ' out of 5">' + '★'.repeat(n) + '<span style="color:var(--line)">' + '★'.repeat(5 - n) + '</span></span>';

function showError(id, e) { const el = $(id); el.textContent = e.message; el.classList.remove('hidden'); }
function clearError(id) { $(id).classList.add('hidden'); }

/** Sends the visitor to the login page and back here afterwards. */
function requireLogin() {
  if (store.token) return true;
  location.href = '/login.html?next=' + encodeURIComponent(location.pathname + location.search);
  return false;
}

/** A story card for grids. */
function storyCard(s, extra = '') {
  const cover = s.coverUrl ? ` style="background-image:url('${esc(s.coverUrl)}')"` : '';
  return `<a class="card" href="/book.html?id=${s.id}"><div class="cover"${cover}>${s.coverUrl ? '' : 'Cover'}${extra}</div>`
    + `<div class="t">${esc(s.title)}</div><div class="s">${esc(s.author.name)}</div></a>`;
}

// ---------- theme ----------
function applyTheme(dark) { document.documentElement.dataset.theme = dark ? 'dark' : 'light'; }
applyTheme((localStorage.getItem('umu-theme') || 'dark') !== 'light');

// ---------- header and footer ----------
const ICON = {
  pen: '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M12 20h9"/><path d="M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4Z"/></svg>',
  search: '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/></svg>',
  sun: '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><circle cx="12" cy="12" r="4"/><path d="M12 2v2M12 20v2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M2 12h2M20 12h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4"/></svg>',
  moon: '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M21 12.8A9 9 0 1 1 11.2 3a7 7 0 0 0 9.8 9.8Z"/></svg>',
};

/** Draws the header into <header id="header">. active: 'library' | 'create' | 'profile' | ''. */
function renderHeader(active = '') {
  const u = store.user;
  const dark = document.documentElement.dataset.theme === 'dark';
  $('header').className = 'site-header';
  $('header').innerHTML = `<div>
    <a class="logo" href="/" aria-label="UmuStudios home">U</a>
    <a class="nav-link ${active === 'library' ? 'active' : ''}" href="/library.html">Library</a>
    <a class="create-link ${active === 'create' ? 'active' : ''}" href="/write.html">${ICON.pen}Create</a>
    <form class="search" id="search-form" role="search">${ICON.search}<input id="search-input" type="search" placeholder="Search novels" aria-label="Search novels" value="${esc(param('q') || '')}"></form>
    <button type="button" class="icon-btn" id="theme-btn" aria-label="Switch between dark and light theme">${dark ? ICON.sun : ICON.moon}</button>
    <a class="icon-btn profile-btn ${active === 'profile' ? 'active' : ''}" href="${u ? '/profile.html' : '/login.html'}" aria-label="${u ? 'Your profile' : 'Sign in'}">${u ? esc(u.name.charAt(0).toUpperCase()) : '→'}</a>
  </div>`;
  $('theme-btn').onclick = () => {
    const nowDark = document.documentElement.dataset.theme !== 'dark';
    localStorage.setItem('umu-theme', nowDark ? 'dark' : 'light');
    applyTheme(nowDark);
    $('theme-btn').innerHTML = nowDark ? ICON.sun : ICON.moon;
  };
  $('search-form').onsubmit = (e) => {
    e.preventDefault();
    location.href = '/browse.html?q=' + encodeURIComponent($('search-input').value.trim());
  };
  const footer = document.createElement('footer');
  footer.className = 'site-footer';
  footer.textContent = 'UmuStudios · novels and fan fiction';
  document.body.appendChild(footer);
}
