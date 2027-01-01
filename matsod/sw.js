// Keeps the whole game on the phone, so it opens and runs with no internet.
const V = 'matsod-2', F = ['index.html', 'style.css', 'app.js', 'core.js', 'net.js', 'ar.js', 'voice.js', 'c1.webp', 'vendor/three.module.min.js', 'vendor/three.core.min.js', 'vendor/qrcode.js', 'vendor/jsQR.js', 'vendor/karantina-hebrew-700-normal.woff2', 'vendor/karantina-latin-700-normal.woff2', 'vendor/rubik-hebrew-wght-normal.woff2', 'vendor/rubik-latin-wght-normal.woff2'];
const key = f => new URL(f, registration.scope).href, NAME = V + registration.scope;
self.addEventListener('install', e => e.waitUntil((async () => {
  const c = await caches.open(NAME);
  await Promise.all(F.map(async f => {
    const r = await fetch(key(f), { cache: 'reload', credentials: 'include' }); if (!r.ok) throw Error(f);
    const b = await r.blob(); if (f === 'index.html' && !(await b.text()).includes('id="hud"')) throw Error('notice page'); // the host's "open the page" notice is not the game
    await c.put(key(f), new Response(b, { headers: { 'content-type': r.headers.get('content-type') || b.type } }));
  })); self.skipWaiting();
})()));
self.addEventListener('activate', e => e.waitUntil((async () => { for (const k of await caches.keys()) if (k.startsWith('matsod-') && k.endsWith(registration.scope) && k !== NAME) await caches.delete(k); await clients.claim(); })()));
self.addEventListener('fetch', e => {
  const u = e.request.url.split(/[?#]/)[0]; if (e.request.method !== 'GET' || !u.startsWith(registration.scope)) return;
  const k = u === registration.scope ? key('index.html') : u;
  e.respondWith(caches.open(NAME).then(c => c.match(k)).then(r => r || fetch(e.request)));
});
