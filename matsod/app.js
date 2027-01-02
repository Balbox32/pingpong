import * as C from './core.js';
import { Net } from './net.js';
import * as V from './voice.js';
import { L, isEn, setLang } from './lang.js';
const $ = s => document.querySelector(s), ui = $('#ui'), hud = $('#hud'), sheet = $('#sheet'), full = $('#full'), body = document.body;
const esc = s => String(s ?? '').replace(/[&<>"']/g, c => '&#' + c.charCodeAt(0) + ';');
const store = { get: k => { try { return JSON.parse(localStorage['mz_' + k] ?? 'null'); } catch { return null; } }, set: (k, v) => { try { localStorage['mz_' + k] = JSON.stringify(v); } catch { } } };
const clamp = (v, a, b) => Math.max(a, Math.min(b, v)), mmss = ms => { const s = Math.max(0, Math.ceil(ms / 1000)); return (s / 60 | 0) + ':' + String(s % 60).padStart(2, '0'); };
const rid = () => Math.random().toString(36).slice(2, 9), buzz = p => { try { navigator.vibrate?.(p); } catch { } };
const COLS = ['#ff8a5c', '#ffd23f', '#6df0a4', '#4fd8ff', '#b79bff', '#ff86cf'], TC = ['', 'var(--t1)', 'var(--t2)', 'var(--t3)'], THEX = ['', '#5ff0b8', '#ffc02e', '#ff5cc0'], TN = ['', 'קל', 'בינוני', 'קשה'];
const I = {
  compass: 'M12 2.5a9.5 9.5 0 1 0 0 19 9.5 9.5 0 0 0 0-19ZM15.5 8.5l-2 5-5 2 2-5Z', snap: 'M3 8h4l2-3h6l2 3h4v11H3ZM12 10a3.3 3.3 0 1 0 0 6.6 3.3 3.3 0 0 0 0-6.6Z', jam: 'M13 2 5 14h6l-1 8 9-13h-6Z',
  target: 'M12 5a7 7 0 1 0 0 14 7 7 0 0 0 0-14ZM12 1v6M12 17v6M1 12h6M17 12h6', eye: 'M2 12s3.6-7 10-7 10 7 10 7-3.6 7-10 7S2 12 2 12ZM12 9a3 3 0 1 0 0 6 3 3 0 0 0 0-6Z',
  ghost: 'M5 21V11a7 7 0 0 1 14 0v10l-2.4-2-2.3 2-2.3-2-2.3 2-2.3-2ZM9.5 11v1M14.5 11v1', decoy: 'M8 11a3 3 0 1 0 0-6 3 3 0 0 0 0 6ZM2.5 19c0-3.5 2.4-5.5 5.5-5.5s5.5 2 5.5 5.5M16 5.2a3 3 0 0 1 0 5.6M17.5 13.8c2.4.6 4 2.400 4 5.200',
  shield: 'M12 2.500 20 5.500v6c0 5-3.400 8.500-8 10-4.600-1.500-8-5-8-10v-6Z', freeze: 'M12 2v20M3.300 7l17.400 10M20.700 7 3.300 17M9.500 3.500 12 6l2.500-2.500M9.500 20.500 12 18l2.500 2.500',
  ear: 'M7 9.500a5 5 0 0 1 10 0c0 3.500-3.500 4-3.500 7.500a2.700 2.700 0 0 1-5.100 1.200M10 10a2 2 0 0 1 4 0c0 1.500-1.700 1.800-1.700 3.300M20 5.500a8 8 0 0 1 0 8',
  star: 'M12 2.500l2.900 6.200 6.600.800-4.900 4.600 1.300 6.700-5.900-3.400-5.900 3.400 1.300-6.700-4.900-4.600 6.600-.800Z', pass: 'M12 3a9 9 0 0 1 9 9M12 3a9 9 0 0 0-6.400 15.400M21 12a9 9 0 0 1-2.600 6.400M8.500 12.500l2.700 2.700 5-5.500', radio: 'M8 9h9v12H8ZM10 9V2.500M11 12.500h3M11 17h.01M14 17h.01', qr: 'M4 4h6v6H4ZM14 4h6v6h-6ZM4 14h6v6H4ZM14 14h2v2M20 14v2M14 20h2M18 18h2v2', cut: 'M4 4l16 16M5 12.500a10 10 0 0 1 4.500-2.600M14 9.700a10 10 0 0 1 5 2.800M8.500 16a5 5 0 0 1 7 0',
  sos: 'M12 3 2.500 20h19ZM12 9.500v5M12 17.200v.1', globe: 'M12 3a9 9 0 1 0 0 18 9 9 0 0 0 0-18ZM3 12h18M12 3c3 3 3 15 0 18M12 3c-3 3-3 15 0 18',
  wave: 'M12 11a1 1 0 1 0 0 2 1 1 0 0 0 0-2ZM8.500 15.500a5 5 0 0 1 0-7M15.500 8.500a5 5 0 0 1 0 7M5.500 18.500a9 9 0 0 1 0-13M18.500 5.500a9 9 0 0 1 0 13', mute: 'M4 9v6h4l5 4V5L8 9ZM16.500 9.500l5 5M21.500 9.500l-5 5', lock: 'M5 11h14v10H5ZM8 11V7.500a4 4 0 0 1 8 0V11M12 15v2', steps: 'M8 4c2 0 2.500 2.500 2 4.500l-.5 2H6.200L6 8.500C5.500 6 6 4 8 4ZM6.500 13h3M16 10c2 0 2.500 2.500 2 4.500l-.5 2h-3.300l-.2-2c-.5-2.500 0-4.500 2-4.500ZM14.500 19.500h3',
  mirror: 'M12 3v18M9 7 3 17h6ZM15 7l6 10h-6Z', smoke: 'M7 18a4 4 0 0 1-.5-8 5.500 5.500 0 0 1 10.500-1.500A4.800 4.800 0 0 1 17 18ZM6 21.500h9', again: 'M4 12a8 8 0 1 0 2.500-5.800M4 3.500V8h4.500M10.500 9l5 3-5 3Z', msg: 'M4 5h16v11H11l-4.500 4V16H4ZM8 10.500h.01M12 10.500h.01M16 10.500h.01', key: 'M8 11.500a4 4 0 1 0 0 8 4 4 0 0 0 0-8ZM11 12.500 20 3.500M16 7.500l3 3',
  me: 'M12 7.500a4.500 4.500 0 1 0 0 9 4.500 4.500 0 0 0 0-9ZM12 2v3M12 19v3M2 12h3M19 12h3', all: 'M4 9V4h5M20 9V4h-5M4 15v5h5M20 15v5h-5', pocket: 'M19.500 14.500A8 8 0 0 1 9.500 4.500a8 8 0 1 0 10 10Z', menu: 'M4 7h16M4 12h16M4 17h16', ok: 'M5 12.500 10 17.500 19.500 7', no: 'M6 6l12 12M18 6 6 18', share: 'M12 15V3M8 7l4-4 4 4M5 12v8h14v-8'
};
const ic = k => `<svg class="i" viewBox="0 0 24 24" aria-hidden="true"><path d="${I[k]}"/></svg>`;

/* ---------- state ---------- */
let saved = false, saveMsg = 'שומר את המשחק בטלפון…', S = 'home', G = null, net = null, code = '', off = 0, offs = [], sim = false, joinT = 0, links = 0;
const me = { id: store.get('id') || rid(), name: store.get('name') || '', col: store.get('col') ?? Math.floor(Math.random() * 6), ok: {} };
store.set('id', me.id); store.set('col', me.col);
const P = new Map([[me.id, me]]), now = () => Date.now() - off, host = () => G?.host === me.id;
const extra = id => G?.phase === 'lobby' && G.extra?.some(x => x.id === id);
const offl = p => p.id !== me.id && extra(p.id) && Date.now() - (p._at || 0) > 15000;
const fresh = p => p.id === me.id || p.bot || extra(p.id) || Date.now() - (p._at || 0) < 15000;
const ps = () => [...P.values()].map(p => !G || p.round === G.seed ? p : { ...p, tags: [], fx: [], rej: [], done: [], doing: null, self: 0, dead: 0, radio: 0, outSince: 0 });
const seat = () => { if (!G) return; const add = (id, name, col) => { if (!P.has(id)) P.set(id, { id, name, col, round: G.seed, ok: {}, tags: [], rej: [], fx: [], done: [], _at: 0 }); }; for (const id in G.who || {}) if (G.roles[id]) add(id, G.who[id].n, G.who[id].c); for (const x of G.extra || []) add(x.id, x.name, x.col); };
let emg = null, st = {}, snaps = {}, trail = {}, seenEv = {}, over = null, inv = [], task = null, arOn = false, pocket = false, playAt = 0;

/* ---------- sound ---------- */
let ac; const audio = () => { try { ac ||= new (window.AudioContext || window.webkitAudioContext)(); if (ac.state !== 'running') ac.resume(); } catch { } };
const tone = (f, t = 0, d = .15, type = 'triangle', v = .25, f2) => { if (!ac || ac.state !== 'running') return; const o = ac.createOscillator(), g = ac.createGain(), a = ac.currentTime + t; o.type = type; o.frequency.setValueAtTime(f, a); if (f2) o.frequency.exponentialRampToValueAtTime(f2, a + d); g.gain.setValueAtTime(.0001, a); g.gain.exponentialRampToValueAtTime(v, a + .012); g.gain.exponentialRampToValueAtTime(.0001, a + d); o.connect(g).connect(ac.destination); o.start(a); o.stop(a + d + .02); };
const SND = {
  siren() { for (let i = 0; i < 3; i++) { tone(420, i * .7, .36, 'sawtooth', .2, 880); tone(880, i * .7 + .35, .34, 'sawtooth', .2, 420); } buzz([300, 120, 300, 120, 500]); },
  good() { [523, 659, 784, 1046].forEach((f, i) => tone(f, i * .08, .2, 'triangle', .28)); buzz([40, 40, 80]); }, bad() { tone(220, 0, .5, 'sawtooth', .3, 70); buzz([200, 80, 400]); },
  tick() { tone(1100, 0, .05, 'square', .1); }, click(at) { if (!ac) return; const t = Math.max(0, (at || ac.currentTime) - ac.currentTime); tone(1900, t, .05, 'square', .09); tone(1300, t + .05, .05, 'square', .09); }, alarm() { for (let i = 0; i < 3; i++) { tone(960, i * .4, .19, 'square', .3); tone(640, i * .4 + .2, .19, 'square', .3); } buzz([400, 100, 400, 100, 400]); }, ping() { tone(1480, 0, .5, 'sine', .25, 1400); buzz(60); }, heart() { tone(70, 0, .12, 'sine', .9, 45); tone(60, .17, .14, 'sine', .7, 40); buzz([45, 90, 45]); }, pop() { tone(700, 0, .09, 'sine', .25, 1200); }
};
const toast = (t, c = '', ms = 3600) => { const d = document.createElement('div'); d.className = c; d.textContent = t; const box = $('#toasts'); box.append(d); while (box.children.length > 3) box.firstChild.remove(); setTimeout(() => d.remove(), ms); };

/* ---------- phone sensors ---------- */
let watch = 0, lock = null, mot = { n: 0, at: 0 }, simT = null;
const keepOn = async () => { try { if (!lock && document.visibilityState === 'visible') { lock = await navigator.wakeLock.request('screen'); lock.addEventListener('release', () => lock = null); } } catch { } };
const needLoc = () => S === 'play' && !over && !sim && document.visibilityState === 'visible' && (emg || !G?.roles[me.id] || st[me.id]?.role !== 'x');
function gpsOff() { if (watch) navigator.geolocation.clearWatch(watch); watch = 0; if (sim) return; for (const k of ['lat', 'lng', 'acc', 'hd']) delete me[k]; }
function gpsAsk() { // lobby: only asks for permission, then the reading is thrown away
  if (!navigator.geolocation) { me.ok.g = 0; return render(); }
  navigator.geolocation.getCurrentPosition(() => { me.ok.g = 1; push(); render(); }, e => { if (e.code === 1) me.ok.g = 0; else { me.ok.g = 1; } push(); render(); }, { enableHighAccuracy: true, maximumAge: 60000, timeout: 15000 });
}
function gps() {
  if (sim || !navigator.geolocation) { if (!sim) { me.ok.g = 0; render(); } return; }
  if (watch) navigator.geolocation.clearWatch(watch);
  watch = navigator.geolocation.watchPosition(p => {
    const c = p.coords, t = Date.now(); if (sim || !watch) return;
    if (c.accuracy > 70 && me.lat && t - me._g < 12000 && me.acc < c.accuracy) return;
    const n = { lat: c.latitude, lng: c.longitude }; if (me.lat && S === 'play') { const d = C.dist(me, n); if (d > 3 && d < 60 && c.accuracy < 30) me.odo = (me.odo || 0) + d; }
    const k = me.lat && t - me._g < 4000 ? clamp(.45 + (c.speed || 0) * .25, .45, 1) : 1;
    me.lat = me.lat ? me.lat + (n.lat - me.lat) * k : n.lat; me.lng = me.lng ? me.lng + (n.lng - me.lng) * k : n.lng; me.acc = Math.round(c.accuracy); me._g = t;
    if (c.heading != null && c.speed > 1 && !hdAbs) me.hd = c.heading; const was = me.ok.g; me.ok.g = 1; if (!was) render();
  }, e => { if (e.code === 1) { me.ok.g = 0; render(); } }, { enableHighAccuracy: true, maximumAge: 800, timeout: 25000 });
}
let hdAbs = false; const ori = e => { const h = e.webkitCompassHeading ?? (e.absolute && e.alpha != null ? (360 - e.alpha + (screen.orientation?.angle || 0)) % 360 : null); if (h != null) { me.hd = h; hdAbs = true; } };
addEventListener('deviceorientationabsolute', ori); addEventListener('deviceorientation', ori);
addEventListener('devicemotion', e => { const g = e.accelerationIncludingGravity; if (!g || g.x == null) return; mot.n++; mot.at = Date.now(); if (!me.ok.m) { me.ok.m = 1; if (S === 'lobby') render(); } task?.motion?.(e, g); });
async function prep() {
  audio(); me.ok.asked = 1; store.set('name', me.name);
  for (const E of [window.DeviceMotionEvent, window.DeviceOrientationEvent]) try { await E?.requestPermission?.(); } catch { }
  gpsAsk(); render();
}
document.addEventListener('visibilitychange', () => { if (document.visibilityState !== 'visible') { pttUp(); if (watch) { const keep = [me.lat, me.lng]; gpsOff(); push();[me.lat, me.lng] = keep; } return; } if (S === 'play') { keepOn(); if (needLoc()) gps(); } if (net) push(); });
addEventListener('pagehide', () => { gpsOff(); });

/* ---------- lobby sync ---------- */
const pub = () => { const o = {}; for (const k in me) if (k[0] !== '_') o[k] = me[k]; if (!watch && !sim) for (const k of ['lat', 'lng', 'acc', 'hd']) delete o[k]; return o; };
const push = () => net?.send('p', pub()), pushG = () => { if (!G) return; net?.send('g', G); store.set('g_' + code, { G, at: Date.now() }); };
const setG = f => { f(G); G.rev++; seat(); pushG(); render(); };
const num = (v, d, a, b) => Number.isFinite(v) ? clamp(v, a, b) : d, sid = v => String(v ?? '').slice(0, 24), arr = (v, n, f) => Array.isArray(v) ? v.slice(-n).map(f) : [], ll = o => ({ lat: num(+o?.lat, 0, -90, 90), lng: num(+o?.lng, 0, -180, 180) });
const cleanEnd = x => ({ id: sid(x?.id), r: sid(x?.r), s: num(x?.s, 0, 0, 9e15), e: num(x?.e, 0, 0, 9e15) });
function cleanP(d) {
  const o = { id: sid(d.id), name: String(d.name || '').slice(0, 12), col: num(d.col, 0, 0, 5) | 0, ok: { g: d.ok?.g === 1 ? 1 : d.ok?.g === 0 ? 0 : undefined }, round: sid(d.round), outSince: num(d.outSince, 0, 0, 9e15), self: num(d.self, 0, 0, 9e15), dead: num(d.dead, 0, 0, 9e15), radio: num(d.radio, 0, 0, 9e15), selfBy: sid(d.selfBy), odo: num(d.odo, 0, 0, 1e6),
    tags: arr(d.tags, 60, t => ({ id: sid(t?.id), target: sid(t?.target), t: num(t?.t, 0, 0, 9e15), un: t?.un ? 1 : 0 })), rej: arr(d.rej, 60, sid), done: arr(d.done, 200, x => ({ sp: sid(x?.sp), t: num(x?.t, 0, 0, 9e15) })),
    fx: arr(d.fx, 60, f => ({ id: sid(f?.id), k: sid(f?.k), t: num(f?.t, 0, 0, 9e15), target: sid(f?.target), ...(f?.pos ? { pos: ll(f.pos) } : {}) })).filter(f => Object.hasOwn(C.POWERS, f.k)), doing: d.doing ? { sp: sid(d.doing.sp), tier: num(d.doing.tier, 1, 1, 3) } : null };
  o.ack = sid(d.ack); o.sosx = arr(d.sosx, 20, cleanEnd); if (d.sos) o.sos = { id: sid(d.sos.id), t: num(d.sos.t, 0, 0, 9e15), r: sid(d.sos.r), why: num(d.sos.why, 2, 0, 3) | 0, at: sid(d.sos.at), n: String(d.sos.n || '').slice(0, 40), ...ll(d.sos) };
  if (Number.isFinite(d.lat) && Number.isFinite(d.lng)) Object.assign(o, ll(d), { acc: num(d.acc, 20, 0, 500) }); return o;
}
function cleanG(n) {
  const c = n.cfg || {}, D = C.DEF, roles = {}, force = {}; for (const k of Object.keys(n.roles || {}).slice(0, 30)) roles[sid(k)] = n.roles[k] === 'h' ? 'h' : 'r'; for (const k of Object.keys(c.force || {}).slice(0, 30)) force[sid(k)] = c.force[k] === 'h' ? 'h' : 'r';
  const cfg = { hunters: num(c.hunters, 1, 1, 30), interval: num(c.interval, 450, 20, 3600), shrinks: num(c.shrinks, 4, 1, 10) | 0, hide: num(c.hide, 120, 1, 900), radius: num(c.radius, 310, 50, 2000), center: ll(c.center || D.center), catch: c.catch === 'out' ? 'out' : 'infect', pu: num(c.pu, 2, 0, 3) | 0, force }; for (const k of ['ar', 'ping', 'pulse', 'deadly', 'last', 'chaos', 'radio']) cfg[k] = !!c[k];
  const who = {}; for (const k of Object.keys(n.who || {}).slice(0, 30)) who[sid(k)] = { n: String(n.who[k]?.n || '').slice(0, 12), c: num(n.who[k]?.c, 0, 0, 5) | 0 };
  return { shel: arr(n.shel, 20, x => ({ id: sid(x?.id), n: String(x?.n || '').slice(0, 24), ...ll(x) })), who, extra: arr(n.extra, 12, x => ({ id: sid(x?.id), name: String(x?.name || '').slice(0, 12), col: num(x?.col, 0, 0, 5) | 0 })), v: 1, rev: num(n.rev, 1, 1, 1e9), host: sid(n.host), phase: ['play', 'done'].includes(n.phase) ? n.phase : 'lobby', seed: sid(n.seed), cfg, roles, t0: num(n.t0, 0, 0, 9e15), stations: arr(n.stations, 40, s => ({ id: sid(s?.id), n: String(s?.n || '').slice(0, 40), k: Object.hasOwn(C.TASKS, s?.k) ? s.k : 'path', ...ll(s) })), over: n.over ? { win: n.over.win === 'h' ? 'h' : 'r', at: num(n.over.at, 0, 0, 9e15), stop: n.over.stop ? 1 : 0 } : null };
}
// Events only ever get added, so two copies of a player can always be joined without losing anything.
function join(o, d) {
  if (!o || o.round !== d.round) return d; const by = (a = [], b = [], k = 'id') => { const m = new Map(a.map(x => [x[k], x])); for (const x of b) { const y = m.get(x[k]); m.set(x[k], y ? { ...y, ...x, un: y.un || x.un || 0 } : x); } return [...m.values()]; };
  return { ...d, tags: by(o.tags, d.tags), fx: by(o.fx, d.fx), done: by(o.done, d.done, 'sp'), rej: [...new Set([...(o.rej || []), ...d.rej])], self: d.self || o.self || 0, selfBy: d.selfBy || o.selfBy || '', dead: d.dead || o.dead || 0, radio: d.radio || o.radio || 0 };
}
const EV = ['tags', 'rej', 'fx', 'done', 'self', 'selfBy', 'dead', 'radio'];
function hear(list) { // second-hand news about players who have no connection of their own
  let n = 0; for (const x of (Array.isArray(list) ? list : []).slice(0, 30)) { const d = cleanP(x || {}); if (!G || d.round !== G.seed || d.id === me.id || !G.roles[d.id]) continue; seat(); const o = P.get(d.id), a = JSON.stringify(EV.map(k => o?.[k])), q = join(o?.round === d.round ? o : null, d), z = { ...(o || d), round: d.round }; for (const k of EV) z[k] = q[k]; if (JSON.stringify(EV.map(k => z[k])) !== a) n++; P.set(d.id, z); } return n;
}
const gossip = () => { if (!G || G.phase === 'lobby') return; const l = [...P.values()].filter(p => p.id !== me.id && p.round === G.seed && !fresh(p) && (p.tags?.length || p.self || p.dead || p.fx?.length || p.radio)).map(p => { const o = { id: p.id, round: p.round, name: p.name, col: p.col }; for (const k of EV) o[k] = p[k]; return o; }); if (l.length) net?.send('r', l); };
function onMsg(m, at) {
  if (m.k === 'p') {
    if (!m.d || m.d.id !== m.f || P.size > 30) return; const had = P.has(m.f), d = cleanP(m.d); const old = P.get(m.f), q = join(old, d); q._at = at; if (q.lat && old?.lat) { q._x = old._x; q._y = old._y; } P.set(m.f, q);
    if (d.col === me.col && m.f < me.id && S !== 'play') { const use = [...P.values()].map(p => p.col); const c = COLS.findIndex((_, i) => !use.includes(i)); if (c >= 0) { me.col = c; push(); } }
    if (!had) { if (S === 'lobby') { SND.pop(); } render(); } else if (S === 'lobby' && (old.name !== d.name || old.col !== d.col || old.ok?.g !== d.ok?.g)) render();
  } else if (m.k === 'g') {
    if (m.d?.v !== 1) return; const n = cleanG(m.d); const first = !G;
    if (first || n.rev > G.rev || n.rev === G.rev && n.host < G.host) { const same = !first && n.seed === G.seed && n.phase === G.phase; n.pz = same ? G.pz : 0; G = n; seat(); store.set('g_' + code, { G, at: Date.now() }); if (!same || S === 'wait') route(); else if (S === 'lobby') render(); }
  } else if (m.k === 'hi') { setTimeout(() => { push(); if (G && (host() || !fresh(P.get(G.host) || {}))) pushG(); }, host() ? 50 : 400 + Math.random() * 600); setTimeout(gossip, 900); }
  else if (m.k === 'r') hear(m.d); else if (m.k === 'v') radioIn(m.f, m.d); else if (m.k === 'm') msgIn(m.f, m.d);
  else if (m.k === 'bye' && S === 'lobby') { P.delete(m.f); if (host() && extra(m.f)) A.rmextra(m.f); else render(); }
  if (G && m.f === G.host) { offs.push(at - m.ts); if (offs.length > 20) offs.shift(); const o = Math.min(...offs); if (Math.abs(o - off) > 120) off = o; }
}
async function enter(c, create, o = 0) {
  code = c; off = o; offs = []; for (const k of [...P.keys()]) if (k !== me.id) P.delete(k);
  history.replaceState(null, '', '#' + c); store.set('code', c); audio();
  const old = store.get('g_' + c), mine = store.get('me_' + c); G = null;
  if (mine && mine.me?.id === me.id && Date.now() - mine.at < 4 * 36e5) { const { name, col, ok } = me; Object.assign(me, mine.me, { id: me.id, name, col, ok }); inv = mine.inv || []; for (const k of ['lat', 'lng', 'acc', 'doing']) delete me[k]; }
  if (create) G = { v: 1, rev: 1, host: me.id, phase: 'lobby', seed: rid(), shel: store.get('shel') || [], cfg: { ...C.DEF, ...(store.get('cfg') || {}), force: {} }, roles: {}, stations: store.get('stations') || C.STATIONS };
  else if (old && Date.now() - old.at < 4 * 36e5) G = old.G;
  net = new Net(c, me.id, onMsg, n => { const was = links; links = n; if (!n) lostAt = Date.now(); if (!was && n) { net.send('hi', 1); push(); gossip(); if (host()) pushG(); } if (S === 'lobby' || S === 'wait') render(); });
  joinT = Date.now(); seat(); if (G) route(); else { S = 'wait'; render(); }
  try { await net.start(); } catch { toast('הדפדפן הזה לא תומך. תפתחו בכרום או בספארי', 'h', 8000); }
}
function leave() { gpsOff(); net?.send('bye', 1); const n = net; setTimeout(() => n?.close(), 300); net = null; G = null; links = 0; sim = false; trail = {}; snaps = {}; over = null; lock?.release?.(); store.set('code', null); history.replaceState(null, '', location.pathname); for (const k of [...P.keys()]) if (k !== me.id) P.delete(k); for (const k of ['lat', 'lng', 'acc']) delete me[k]; S = 'home'; closeAll(); cam.home = 1; render(); }
function route() {
  if (!G) return; if (G.kick?.includes(me.id)) { toast('המארח הוציא אותך מהלובי'); return leave(); }
  if (G.phase === 'lobby') { if (S !== 'edit') { S = 'lobby'; closeAll(); } over = null; render(); }
  else if (S !== 'play' && S !== 'end' || me.round !== G.seed) begin();
  else if (G.phase === 'done' && !over) finish(G.over);
}
function blank() { Object.assign(me, { round: G.seed, tags: [], rej: [], fx: [], done: [], doing: null, outSince: 0, sos: null, sosx: [], ack: '', self: 0, selfBy: '', dead: 0, radio: 0, spot: null, odo: 0, used: 0 }); inv = []; }
function begin() {
  seat();
  const back = me.round === G.seed; if (!back) blank(); snaps = {}; trail = {}; lastRx = null; over = null; task = null; playAt = Date.now();
  seenEv = { back: 1, tags: new Set(), fx: new Set(), role: '' }; S = body.dataset.s = 'play'; closeAll(); cam.follow = true; cam.fit = 1; tick(true); if (S !== 'play') return; ui.innerHTML = ''; drawHud(); keepOn(); if (!watch && needLoc()) gps();
  if (G.phase === 'done') return finish(G.over);
  if (G.roles[me.id] && now() < C.times(G).h0) roleCard(); else if (!G.roles[me.id]) toast('המשחק כבר רץ. המארח יכול לצרף אותך מהתפריט', '', 7000);
}
function start() {
  const ids = ps().filter(fresh).map(p => p.id), c = G.cfg, r = C.rng(rid()), nH = clamp(c.hunters, 1, ids.length - 1), roles = {};
  const f = id => c.force?.[id], H = ids.filter(i => f(i) === 'h'), rest = ids.filter(i => !f(i)).map(i => [r(), i]).sort((a, b) => a[0] - b[0]).map(a => a[1]), R = ids.filter(i => f(i) === 'r');
  const order = [...H, ...rest, ...R]; order.forEach((id, i) => roles[id] = i < nH ? 'h' : 'r');
  store.set('cfg', { ...c, force: {} }); setG(g => Object.assign(g, { roles, who: Object.fromEntries(ids.map(i => [i, { n: P.get(i)?.name || '', c: P.get(i)?.col | 0 }])), seed: rid(), phase: 'play', t0: now() + 4000, over: null })); route();
}

/* ---------- screens ---------- */
const MODES = { full: [450, 4, 120, 'מלא', '7:30 לזון'], short: [240, 4, 90, 'קצר', '4:00 לזון'], blitz: [120, 3, 60, 'בזק', '2:00 לזון'] };
const SPEC = [['ping', 'חשיפה בכל סגירה', 'כשהזון מתחיל להיסגר כל הראנרים נחשפים ל-10 שניות'], ['pulse', 'דופק', 'הטלפון של ראנר דופק כשהנטר מתקרב'], ['last', 'הניצול האחרון', 'ראנר אחרון שנשאר מקבל מגן במתנה'], ['radio', 'מכשירי קשר', 'לכל ראנר מחכה מכשיר במקום אקראי. מי שלא לקח אותו עד שהזון נסגר בפעם הראשונה נשאר בלי. להנטרים יש קשר משלהם כל המשחק'], ['deadly', 'זון קטלני', 'ראנר שנשאר 45 שניות מחוץ לזון נתפס'], ['chaos', 'כאוס', 'כל משימה יכולה לתת כל פאוור-אפ'], ['ar', 'תפיסה במצלמה', 'אחרי המשימה מחפשים את הפאוור-אפ בתלת-מימד']];
const SEC = s => s < 60 ? s + ' שנ׳' : mmss(s * 1000) + ' דק׳';
let draft = '';
function render() {
  body.dataset.s = S;
  if (S === 'home') {
    const last = store.get('code'); delete body.dataset.r;
    ui.innerHTML = `<div class="home"><button class="lang" data-a="lang">${ic('globe')}${isEn() ? 'עברית' : 'English'}</button><h1>מצוד</h1><p class="sub">מנהנט אמיתי בשכונת C1, עם זון שנסגר עליכם.</p>
    <input class="in" id="nm" maxlength="12" placeholder="איך קוראים לך?" value="${esc(me.name)}" autocomplete="off" aria-label="השם שלך">
    <div class="cols" role="group" aria-label="הצבע שלך">${COLS.map((c, i) => `<button data-a="col" data-v="${i}" style="--c:${c}" aria-label="צבע ${i + 1}" aria-pressed="${i === me.col}"></button>`).join('')}</div>
    <button class="btn hot big" data-a="create">פתח לובי</button>
    <div class="join"><input class="in" id="cd" maxlength="9" placeholder="קוד לובי" value="${esc(draft || last || '')}" autocomplete="off" autocapitalize="characters" aria-label="קוד לובי"><button class="btn w" data-a="join">הצטרף</button></div>
    <button class="btn" data-a="scan">${ic('qr')}אין לי אינטרנט, סרוק מהמארח</button><button class="link" data-a="practice">תרגול מול בוטים</button><small class="osm ${saved ? 'y' : ''}" dir="rtl" style="direction:rtl">${saveMsg}</small><small class="osm">מפה: © OpenStreetMap contributors</small></div>`; return;
  }
  if (S === 'wait') { const long = Date.now() - joinT > 12000; ui.innerHTML = `<div class="home"><h1 style="color:var(--ink);text-shadow:none">${esc(code)}</h1><p class="sub">${!links ? 'מתחבר לרשת…' : long ? 'אין אף אחד בלובי הזה. תבדקו שהקוד נכון ושהטלפון של המארח פתוח על המשחק.' : 'מחפש את הלובי…'}</p><button class="btn run" data-a="scan">${ic('qr')}אין לי אינטרנט, סרוק מהמארח</button><button class="btn" data-a="leave">חזרה</button></div>`; if (!long) setTimeout(() => S === 'wait' && render(), 3000); return; }
  if (S === 'lobby') return lobby(); if (S === 'edit') return edit(); if (S === 'play') drawHud();
}
function lobby() {
  const H = host(), c = G.cfg, L = ps().filter(fresh), n = L.length, hn = clamp(c.hunters, 1, Math.max(1, n - 1)), f = c.force || {}, tot = c.hide + c.interval * (c.shrinks + 1), y = ui.scrollTop, hostOn = fresh(P.get(G.host) || {});
  const mode = Object.keys(MODES).find(k => MODES[k][0] === c.interval && MODES[k][1] === c.shrinks && MODES[k][2] === c.hide), d = H ? '' : 'disabled', ck = (v, t) => `<span class="${v === 1 ? 'y' : v === 0 ? 'n' : ''}">${ic(v === 1 ? 'ok' : v === 0 ? 'no' : 'me')}${t}</span>`;
  if (document.activeElement?.type === 'range') return; // never rebuild under a moving thumb
  ui.innerHTML = `<div class="lob"><section class="code"><div><span>קוד הלובי</span><b>${esc(code.slice(0, 4))} ${esc(code.slice(4))}</b><div class="row"><button class="btn" data-a="share">${ic('share')}שלח לחברים</button></div></div><div class="qr">${qr()}</div></section>
  ${me.ok.g === 1 && me.ok.asked ? '' : `<section class="ready"><b>לפני שמתחילים</b><p>המשחק צריך אישור למיקום ולתנועה. המיקום כבוי עכשיו: הוא נדלק רק כשהסיבוב מתחיל ונכבה לבד כשהוא נגמר.</p><div class="chk">${ck(me.ok.g, 'מיקום')}${ck(me.ok.m, 'תנועה')}</div>${me.ok.g === 0 ? '<p class="bad">המיקום חסום. תפתח את הגדרות האתר בדפדפן, תאשר מיקום ותרענן.</p>' : ''}<button class="btn w" data-a="prep">${me.ok.asked && me.ok.g !== 0 ? 'בודק מיקום…' : 'הכן את הטלפון שלי'}</button></section>`}
  <section><h2>שחקנים <small>${n} מחוברים${links ? '' : ', אין רשת'}</small></h2><div class="pl">${L.map(p => `<div><span class="av" style="--c:${COLS[p.col % 6] || COLS[0]}">${esc((p.name || '?')[0])}</span><span class="nm">${esc(p.name || 'בלי שם')}${p.id === me.id ? ' (אתה)' : ''}<small>${p.id === G.host ? 'מארח, ' : ''}${offl(p) ? 'משחק בלי אינטרנט' : p.ok?.g === 1 ? 'מוכן' : '<span class="bad">אין עדיין מיקום</span>'}</small></span><button class="role ${f[p.id] || ''}" data-a="force" data-v="${esc(p.id)}" ${d}>${f[p.id] === 'h' ? 'הנטר' : f[p.id] === 'r' ? 'ראנר' : 'אקראי'}</button>${H && offl(p) ? `<button class="x" data-a="rmextra" data-v="${esc(p.id)}" aria-label="הסר">${ic('no')}</button>` : ''}</div>`).join('')}</div>${H ? '<button class="link" data-a="addextra">הוסף שחקן בלי אינטרנט</button>' : ''}</section>
  ${!hostOn && links ? `<button class="btn w" data-a="takehost">המארח התנתק. קח את הניהול</button>` : ''}
  <section class="set"><div class="ln"><h2 style="margin:0">חלוקה</h2><div class="step"><button data-a="hunt" data-v="-1" aria-label="פחות הנטרים" ${d}>−</button><span><i>${hn} ${hn === 1 ? 'הנטר' : 'הנטרים'}</i> מול <u>${Math.max(0, n - hn)} ${n - hn === 1 ? 'ראנר' : 'ראנרים'}</u></span><button data-a="hunt" data-v="1" aria-label="יותר הנטרים" ${d}>+</button></div></div>
  <div class="ln"><h2 style="margin:0">קצב <small>בערך ${Math.round(tot / 60)} דקות משחק</small></h2><div class="seg">${Object.entries(MODES).map(([k, m]) => `<button data-a="mode" data-v="${k}" aria-pressed="${k === mode}" ${d}>${m[3]}<small>${m[4]}</small></button>`).join('')}</div></div>
  ${rng('interval', 'הזון נסגר כל', c.interval, 60, 900, 30, SEC, d)}${rng('shrinks', 'כמה פעמים הוא נסגר', c.shrinks, 2, 6, 1, v => v, d)}${rng('hide', 'זמן לברוח בהתחלה', c.hide, 30, 300, 15, SEC, d)}
  <div class="ln"><h2 style="margin:0">אזור המשחק <small>רדיוס ${Math.round(c.radius)} מ׳</small></h2><button class="zoneprev" data-a="${H ? 'edit' : ''}"><canvas id="zp"></canvas>${H ? '<span>שנה אזור ותחנות</span>' : ''}</button></div>
  <div class="ln"><h2 style="margin:0">מי שנתפס</h2><div class="seg"><button data-a="set" data-k="catch" data-v="infect" aria-pressed="${c.catch === 'infect'}" ${d}>הופך להנטר</button><button data-a="set" data-k="catch" data-v="out" aria-pressed="${c.catch === 'out'}" ${d}>בחוץ, צופה</button></div></div>
  <div class="ln"><h2 style="margin:0">משימות על המפה</h2><div class="seg">${['בלי', 'מעט', 'רגיל', 'הרבה'].map((t, i) => `<button data-a="set" data-k="pu" data-v="${i}" aria-pressed="${c.pu === i}" ${d}>${t}</button>`).join('')}</div></div>
  <div><h2>מיוחדים</h2>${SPEC.map(s => `<button class="tog" data-a="tog" data-v="${s[0]}" aria-pressed="${!!c[s[0]]}" ${d}><span>${s[1]}<small>${s[2]}</small></span><i></i></button>`).join('')}</div></section>
  <button class="link" data-a="leave">לצאת מהלובי</button></div>
  <div class="foot">${H ? `<button class="btn hot big" data-a="start" ${n < 2 ? 'disabled' : ''}>${n < 2 ? 'מחכה לעוד שחקן' : 'מתחילים'}</button>` : !links && Date.now() - lostAt > 4000 ? `<button class="btn run big" data-a="scan">סרוק מהמארח</button><p class="nonet">אין לך אינטרנט. אחרי שהמארח מתחיל, סרוק את ה-QR מהמסך שלו.</p>` : `<div class="wait">${esc(P.get(G.host)?.name || 'המארח')} יתחיל את המשחק</div>`}</div>`;
  ui.scrollTop = y; const z = $('#zp'); if (z) { z.width = z.clientWidth * 2; z.height = z.clientHeight * 2; drawPrev(z); }
}
const rng = (k, t, v, a, b, s, f, d) => `<div class="ln"><label for="r_${k}">${t}<b id="v_${k}">${f(v)}</b></label><input type="range" id="r_${k}" data-k="${k}" min="${a}" max="${b}" step="${s}" value="${v}" ${d}></div>`;
const url = () => location.href.split('#')[0] + '#' + code;
const qr = () => { try { const q = qrcode(0, 'M'); q.addData(url()); q.make(); return q.createSvgTag({ cellSize: 4, margin: 0, scalable: true }); } catch { return ''; } };
let sel = null;
function edit() {
  ui.innerHTML = ''; const s = sel && G.stations.find(x => x.id === sel); hud.hidden = false;
  hud.innerHTML = `<div class="edit">${s ? `<h2 style="font-size:34px">${esc(s.n)}</h2><div class="two"><button class="btn w" data-a="sthere">תעביר לאן שאני עומד</button><button class="btn w" data-a="stcenter">תעביר למרכז המסך</button></div><div class="two"><button class="btn hot" data-a="stdel">מחק תחנה</button><button class="btn" data-a="stoff" style="background:#1a4649">סגור</button></div>` : `<p>גרור את המפה עד שהעיגול יושב טוב. לחיצה על תחנה מזיזה או מוחקת אותה.</p><div class="ln"><label for="er">רדיוס<b id="ev">${Math.round(G.cfg.radius)} מ׳</b></label><input type="range" id="er" min="100" max="600" step="10" value="${G.cfg.radius}"></div><button class="btn" data-a="addshel" style="background:#1d4fb0">הוסף מרחב מוגן במרכז העיגול</button><div class="two"><button class="btn" data-a="streset" style="background:#1a4649">איפוס</button><button class="btn run" data-a="editok">שמור</button></div>`}</div>`;
}

/* ---------- game loop ---------- */
/* ---------- emergency: pause the game and bring everyone to one place ---------- */
const WHY = ['מישהו נפצע', 'משהו לא בטוח', 'צריך להתאסף', 'אזעקה'], RUN = 60; // seconds to reach cover in Afula
function emergency(t) { // the pause length comes from the docs, so every phone stops and resumes the clock alike
  me.sosx ||= []; const ends = new Map(me.sosx.filter(x => x.r === G.seed).map(x => [x.id, x]));
  for (const p of P.values()) for (const x of p.sosx || []) if (x.r === G.seed) { const o = ends.get(x.id); if (!o || x.e < o.e) ends.set(x.id, x); }
  me.sosx = [...ends.values()]; let on = null; for (const p of P.values()) { const q = p.sos; if (q && q.r === G.seed && !ends.has(q.id) && (!on || (q.why === 3) - (on.why === 3) > 0 || ((q.why === 3) === (on.why === 3) && (q.t < on.t || (q.t === on.t && q.id < on.id))))) on = { ...q, by: p.id }; }
  const span = me.sosx.map(x => [x.s, x.e]); if (on) span.push([on.t, t]); span.sort((a, b) => a[0] - b[0]); let sum = 0, to = 0; for (const [a, b] of span) { const f = Math.max(a, to); if (b > f) { sum += b - f; to = b; } } G.pz = sum; if (on?.why === 3 && emg?.why === 3 && me.ack === emg.id) me.ack = on.id; emg = on;
}
const sosPos = e => { const p = P.get(e.by); return e.at === 'me' && p?.lat && (p === me || fresh(p)) ? p : e; }, sosName = e => e.at === 'me' ? P.get(e.by)?.name || '' : e.n;
let pick = { why: 2, at: 'me' }, rang = 0;
function sosSheet() {
  const sp = ['pitch', 'play1', 'round'].map(i => G.stations.find(s => s.id === i)).filter(Boolean); if (!me.lat && pick.at === 'me') pick.at = sp[0]?.id || 'me';
  const b = (k, v, t, on) => `<button data-a="sospick" data-k="${k}" data-v="${esc(v)}" aria-pressed="${on}">${esc(t)}</button>`;
  openSheet(`<h2 style="color:#ff8466">קריאת חירום</h2><p>כולם עוצרים ומגיעים למקום אחד. המשחק נעצר והטלפונים של כולם מצפצפים.</p><button class="btn big siren" data-a="siren">אזעקה! כולם למרחב מוגן</button><b>מה קרה?</b><div class="seg v">${WHY.slice(0, 3).map((w, i) => b('why', i, w, pick.why === i)).join('')}</div><b>לאן?</b><div class="seg v">${me.lat ? b('at', 'me', 'אליי', pick.at === 'me') : ''}${sp.map(s => b('at', s.id, s.n, pick.at === s.id)).join('')}</div><button class="btn big hold" style="--c:#ff4a26;color:#fff" data-hold="sos"><i></i><span>לחץ והחזק: קרא לכולם</span></button><button class="btn" style="background:#1a4649" data-a="closesheet">ביטול</button>`);
}
function sendSOS() { const s = G.stations.find(s => s.id === pick.at), q = s || me; if (!Number.isFinite(q.lat)) return toast('לא הצלחתי לקבל מיקום', 'h'); me.sos = { id: rid(), t: now(), r: G.seed, why: pick.why, at: s ? s.id : 'me', n: s?.n || '', lat: q.lat, lng: q.lng }; me.ack = me.sos.id; closeSheet(); push(); save(); tick(); }
function siren() { if (emg?.why === 3) return; if (emg) me.sosx.push({ id: emg.id, r: G.seed, s: emg.t, e: now() }); me.sos = { id: rid(), t: now(), r: G.seed, why: 3, at: 'siren', n: '', lat: 0, lng: 0 }; me.ack = ''; closeSheet(); push(); save(); tick(); }
// Only places the players saved themselves, and only if they can be reached in time.
const cover = () => { const n = me.lat && near(G.shel || []); return n && n.d <= 60 ? n : null; };
function sirenCard() {
  const e = emg; if (arOn) $('.ar-quit').click(); if (task) { task = null; me.doing = null; } pttUp(); closeSheet();
  openFull('sos', `<h1>אזעקה</h1><div class="cd" id="sc"></div><div id="sg"></div><ol class="steps"><li>היכנס עכשיו לבניין הכי קרוב. לא לאתר בנייה.</li><li>לך לחדר מדרגות פנימי בלי חלונות ושב על המדרגות, עם שתי קומות לפחות מעליך. לא בכניסה לבניין.</li><li>אין בניין שאפשר להגיע אליו? שכב על הקרקע והגן על הראש עם הידיים.</li><li>לא יוצאים עד שפיקוד העורף מודיע שמותר.</li></ol><div id="sack"></div><div id="swho" class="swho"></div>${PTT}<div class="tel two2"><a href="tel:104">פיקוד העורף<b>104</b></a><a href="tel:101">מד״א<b>101</b></a></div><button class="btn hold" style="--c:#fff" data-hold="sirenend"><i></i><span>לחץ והחזק: פיקוד העורף אישר לצאת</span></button>`, 'sos siren'); full._ = '';
}
function sirenEnd() { if (emg?.why !== 3) return; for (const p of P.values()) if (p.sos?.why === 3 && p.sos.r === G.seed && p.sos.id !== emg.id) me.sosx.push({ id: p.sos.id, r: G.seed, s: p.sos.t, e: now() }); endSOS(); finish({ win: 'r', at: now(), stop: 1 }); if (G.phase !== 'done') setG(x => { x.phase = 'done'; x.over = { win: 'r', at: now(), stop: 1 }; }); }
function sirenTick() {
  const e = emg; pttPaint(); const left = e.t + RUN * 1000 - now(), safe = me.ack === e.id; $('#sc').textContent = safe ? '' : left > 0 ? Math.ceil(left / 1000) : ''; const c = cover();
  const g = safe ? '<p class="safe">אתה מסומן כמוגן. תישאר שם.</p>' : left <= 0 ? '<p class="big">עוד בחוץ? שכב עכשיו והגן על הראש!</p>' : c ? `<div class="goto"><svg class="i" viewBox="0 0 24 24" style="transform:rotate(${Math.round(C.bearing(me, c.p) - (hdAbs ? me.hd || 0 : 0))}deg)"><path fill="currentColor" d="M12 3l6 17-6-4-6 4Z"/></svg><div><b>${esc(c.p.n)}</b><span>${Math.round(c.d)} מ׳</span><small>רק אם אין בניין קרוב יותר</small></div></div>` : ''; if ($('#sg')._ !== g) { $('#sg')._ = g; $('#sg').innerHTML = g; }
  const h = (e.by === me.id && !links && !sim ? '<p class="safe">אין לך אינטרנט, אז החברים לא קיבלו את זה. תתקשר אליהם כשאתה מוגן.</p>' : '') + (safe ? '' : '<button class="btn big w" data-a="sosack">אני במרחב מוגן</button>') + '|' + others().filter(p => st[p.id] || fresh(p)).map(p => `<div><b>${esc(p.name)}</b><span>${p.ack === e.id ? 'מוגן' : !fresh(p) ? 'לא מחובר' : 'עוד לא ענה'}</span></div>`).join('');
  if (full._ !== h) { full._ = h; const i = h.indexOf('|'); $('#sack').innerHTML = h.slice(0, i); $('#swho').innerHTML = h.slice(i + 1); }
}
function endSOS() { if (!emg) return; me.sosx.push({ id: emg.id, r: G.seed, s: emg.t, e: now() }); push(); save(); tick(); }
function sosCard() {
  const e = emg, mine = e.by === me.id; if (arOn) $('.ar-quit').click(); if (task) { task = null; me.doing = null; } pttUp(); closeSheet();
  openFull('sos', `<h1>חירום</h1><p class="big">${mine ? 'קראת לכולם' : `${esc(P.get(e.by)?.name)} קורא לכולם`}</p><p>${WHY[e.why]}</p>${mine && !links && !sim ? '<p class="safe">אין לך אינטרנט, אז הקריאה לא תגיע לאף אחד. תתקשר אליהם.</p>' : ''}<div class="goto"><svg class="i" id="sa" viewBox="0 0 24 24"><path fill="currentColor" d="M12 3l6 17-6-4-6 4Z"/></svg><div><b>${esc(sosName(e))}</b><span id="sd"></span></div></div>${PTT}<div id="sack"></div><div id="swho" class="swho"></div><button class="btn" data-a="sosmap">הראה במפה</button><div class="tel"><a href="tel:101">מד״א<b>101</b></a><a href="tel:100">משטרה<b>100</b></a><a href="tel:102">כיבוי אש<b>102</b></a></div><button class="btn hold" style="--c:#fff" data-hold="sosend"><i></i><span>לחץ והחזק: הכול בסדר, ממשיכים</span></button>${host() ? '<button class="btn" data-a="stop">סיים את המשחק לכולם</button>' : ''}`, 'sos'); full._ = '';
}
function sosTick() {
  const E = seenEv, e = emg; if (E.sos !== e.id) { E.sos = e.id; rang = 0; e.why === 3 ? sirenCard() : sosCard(); }
  if (!watch && needLoc()) gps(); if (me.ack !== e.id && !mic && !onAir().length && Date.now() - rang > 1500) { rang = Date.now(); SND.alarm(); }
  if (full.dataset.k !== 'sos') return; if (e.why === 3) return sirenTick(); pttPaint(); const q = sosPos(e), d = me.lat ? C.dist(me, q) : null; $('#sd').textContent = e.by === me.id && e.at === 'me' ? L('מחכה כאן') : d == null ? '' : d < 25 ? L('הגיע') : `${Math.round(d)} ${L('מ׳')}`; $('#sa').style.display = d == null || d < 25 || e.by === me.id && e.at === 'me' ? 'none' : ''; if (d != null) $('#sa').style.transform = `rotate(${Math.round(C.bearing(me, q) - (hdAbs ? me.hd || 0 : 0))}deg)`;
  const h = (me.ack === e.id ? '' : '<button class="btn big w" data-a="sosack">ראיתי, אני בדרך</button>') + '|' + others().filter(p => st[p.id] || fresh(p)).map(p => { const s = p.id === e.by && e.at === 'me' && fresh(p) ? 'מחכה כאן' : p.lat && fresh(p) && C.dist(p, q) < 30 ? 'הגיע' : !fresh(p) ? 'לא מחובר, תתקשרו אליו' : p.ack === e.id || p.bot ? 'בדרך' : 'עוד לא ראה'; return `<div><b>${esc(p.name)}</b><span>${s}</span></div>`; }).join('');
  if (full._ !== h) { full._ = h; const i = h.indexOf('|'); $('#sack').innerHTML = h.slice(0, i); $('#swho').innerHTML = h.slice(i + 1); }
}
const meSt = () => st[me.id] || { role: 'x' }, others = () => ps().filter(p => p.id !== me.id);
const foes = () => others().filter(p => p.lat && fresh(p) && st[p.id] && st[p.id].role !== 'x' && st[p.id].role !== meSt().role);
const near = l => l.reduce((b, p) => { const d = C.dist(me, p); return !b || d < b.d ? { p, d } : b; }, null);
const takenBy = id => ps().some(p => (p.done || []).some(d => d.sp === id));
const TEAM = ['heagle', 'reagle', 'snap', 'tracker', 'jam', 'freeze', 'silence', 'lock', 'trail', 'peek', 'rjam', 'mirror', 'smoke'];
let lostAt = Date.now(), ctx = {}, lastPush = 0, lastBeat = 0, lastTrail = 0;
function tick(quiet) {
  if (S !== 'play' || !G) return; const t = now(); emergency(t); const T = C.times(G), all = ps(); st = C.status(G, all, t); const mine = meSt(), role = mine.role, z = C.zoneAt(G, t), hunt = t >= T.h0, E = seenEv, nm = id => P.get(id)?.name || 'מישהו';
  if (sim) bots(t, z, hunt);
  const sp = C.spawns(G, t), free = role === 'h' && !hunt ? [] : sp.filter(s => !takenBy(s.id)), out = C.fxOn(me, 'pass', t) ? 0 : C.outside(me, z); ctx = { t, T, z, role, hunt, sp, free, out };
  body.dataset.r = role;
  if (watch && !needLoc()) { gpsOff(); push(); }
  if (watch && Date.now() - (me._g || 0) > 12000 && Date.now() - (me._q || 0) > 12000) { me._q = Date.now(); navigator.geolocation.getCurrentPosition(p => { if (!watch) return; me.lat = p.coords.latitude; me.lng = p.coords.longitude; me.acc = Math.round(p.coords.accuracy); me._g = Date.now(); }, () => { }, { enableHighAccuracy: true, maximumAge: 0, timeout: 11000 }); }
  if (emg) { me.outSince = 0; sosTick(); updHud(); return; }
  if (E.sos) { E.sos = ''; pttUp(); lastRx = null; if (full.dataset.k === 'sos') closeFull(); SND.good(); toast('החירום הסתיים. ממשיכים לשחק', 'r', 5000); }
  if (E.ch && E.ch !== role) { pttUp(); lastRx = null; } E.ch = role;
  // zone
  if (me.lat && role !== 'x' && out > 0) { if (!me.outSince) { me.outSince = t; if (!quiet) { SND.bad(); } } } else me.outSince = 0;
  if (G.cfg.deadly && hunt && role === 'r' && me.outSince && t - me.outSince > 45000) me.dead = t;
  // things that just happened
  const say = (...a) => { if (!quiet && !E.back) toast(...a); };
  if (E.hunt === false && hunt) { SND.siren(); if (full.dataset.k === 'role') closeFull(); say(role === 'h' ? 'צא לצוד!' : 'ההנטרים יצאו!', role); } E.hunt = hunt;
  if (E.k != null && z.k > E.k) { SND.siren(); say('הזון נסגר! תיכנס לעיגול הבא', 'h', 5000); } E.k = z.k;
  const w = sp[0]?.id.split('-')[0]; if (E.w && w && w !== E.w) { SND.pop(); say('משימות חדשות על המפה'); } E.w = w;
  for (const id in st) if (st[id].at && !E.tags.has(id + st[id].tag)) {
    E.tags.add(id + st[id].tag); const s = st[id]; if (E.back || quiet) continue;
    if (id === me.id) { if (s.why === 'tag') caughtCard(s); else { SND.bad(); toast('יצאת מהמשחק כראנר', 'h'); } } else { SND.ping(); say(s.why === 'zone' ? `${nm(id)} נשאר מחוץ לזון` : `${nm(id)} נתפס`, 'h'); }
  }
  for (const id in st) for (const sv of st[id].saves) if (!E.tags.has('s' + id + sv)) { E.tags.add('s' + id + sv); if (E.back || quiet || st[id].freed.includes(sv)) continue; if (id === me.id) { SND.good(); toast('המגן עבד! 15 שניות לברוח', 'r', 5000); buzz([80, 40, 80, 40, 200]); } else say(`ל${nm(id)} היה מגן`, 'r'); }
  if (full.dataset.k === 'caught' && mine.role === 'r') closeFull();
  if (G.cfg.last && !E.last) { const v = Object.entries(st).filter(([, s]) => s.start === 'r'), al = v.filter(([, s]) => s.role === 'r'); if (v.length > 1 && al.length === 1) { E.last = 1; if (al[0][0] === me.id && !E.back && inv.length < 3) { inv.push({ k: 'shield', id: rid() }); SND.good(); say('נשארת אחרון. קיבלת מגן', 'r', 5000); } } }
  for (const p of all) for (const f of p.fx || []) if (!E.fx.has(f.id)) {
    E.fx.add(f.id); if (t - f.t > 8000) continue; const a = C.POWERS[f.k], foe = st[p.id]?.role !== role;
    if (f.k === 'peek') { snaps[f.id] = {}; for (const q of all) if (st[q.id]?.role === 'h' && q.lat) snaps[f.id][q.id] = { lat: q.lat, lng: q.lng }; }
    if (f.k === 'snap') { snaps[f.id] = {}; for (const q of all) if (st[q.id]?.role === 'r' && q.lat && !C.hiddenR(all, st, q, t)) { const d = C.fxOn(q, 'decoy', t)?.pos || q; snaps[f.id][q.id] = { lat: d.lat, lng: d.lng }; } }
    if (p.id === me.id || E.back) continue;
    if (foe) { if (['snap', 'heagle', 'reagle', 'peek', 'trail'].includes(f.k)) { SND.bad(); say(role === 'r' ? 'ההנטרים רואים אותך עכשיו!' : 'הראנרים רואים אותך עכשיו!', 'h'); } if (['jam', 'freeze', 'rjam', 'lock', 'silence'].includes(f.k)) { SND.bad(); if (f.k === 'lock') say('ההנטרים נעלו לכם את הפאוור-אפים', 'h'); if (f.k === 'silence') say('ההנטרים חסמו לכם את הקשר', 'h'); } }
    else if (TEAM.includes(f.k)) { SND.ping(); say(`${p.name} הפעיל ${a.n}`, role); }
  }
  for (const id in st) for (const f of st[id].freed) if (!E.tags.has('f' + id + f)) { E.tags.add('f' + id + f); if (quiet || E.back) continue; SND.good(); if (id === me.id) { inv = []; me.outSince = 0; if (task) quitTask(); closeSheet(); if (full.dataset.k === 'caught') closeFull(); save(); toast('שוחררת! אתה שוב ראנר. 15 שניות לברוח', 'r', 6000); } else toast(`${nm(id)} שוחרר וחזר לרוץ`, 'r', 5000); }
  for (const p of others()) for (const r of p.rej || []) if (!E.tags.has('r' + r)) { E.tags.add('r' + r); if (!E.back && (me.tags || []).some(g => g.id === r)) { SND.bad(); say(`${p.name} אומר שלא נגעת בו`, 'r', 6000); } }
  for (const p of others()) { const k = p.doing?.tier === 3 ? p.doing.sp : ''; if (k && E['d' + p.id] !== k && !E.back) { SND.ping(); say(`${p.name} עושה משימה קשה. הוא על המפה!`, 't3', 5000); } E['d' + p.id] = k; }
  E.back = 0;
  if (role === 'h' && C.fxOn(me, 'beeper', t)) { const n = near(foes()); if (n && n.d < 90 && !onAir().length && t - lastBeat > 160 + n.d * 14) { lastBeat = t; tone(1250, 0, .06, 'square', .2); buzz(30); } }
  // heartbeat
  if (G.cfg.pulse && hunt && role === 'r' && me.lat) { const n = near(foes()); if (n && n.d < 75 && !onAir().length && !mic && t - lastBeat > 380 + n.d * 16) { lastBeat = t; SND.heart(); } }
  if (t - lastTrail > 4000 && hunt) { lastTrail = t; for (const p of all) if (p.lat && st[p.id]) (trail[p.id] ||= []).push([t, p.lat, p.lng, st[p.id].role]); }
  if (task) taskTick();
  const o = C.outcome(G, st, t); if (o && !over) return finish(o);
  updHud(); if (pocket) updPocket();
}
function finish(o) {
  over = o || { win: 'r', at: now() }; if (host() && G.phase !== 'done') setG(g => { g.phase = 'done'; g.over = over; });
  closeAll(); task = null; me.doing = null; S = 'end'; body.dataset.s = 'end'; gpsOff(); lock?.release?.(); body.dataset.r = over.win; const won = over.stop ? null : st[me.id]?.start === over.win || (over.win === 'h' && meSt().role === 'h');
  hud.hidden = false; cam.follow = false; cam.fit = 1; over.t = Date.now(); won === false ? SND.bad() : SND.good(); push();
  const T = C.times(G), rows = ps().filter(p => st[p.id]).sort((a, b) => (st[b.id].at || 9e15) - (st[a.id].at || 9e15)), catches = id => Object.values(st).filter(s => s.by === id).length;
  hud.innerHTML = `<div class="end"><div class="win"><h1>${over.stop ? 'המשחק נעצר' : over.win === 'h' ? 'ההנטרים ניצחו' : 'הראנרים שרדו'}</h1><p>${over.stop ? 'המארח סיים את הסיבוב' : over.win === 'h' ? `תפסו את כולם אחרי ${mmss(over.at - T.h0)}` : 'הזון נסגר עד הסוף ועדיין יש מי שרץ'}. על המפה: כל המסלולים שלכם. המיקום כבר כבוי.</p></div>
  <table><tr><th>שחקן</th><th>איך זה נגמר</th><th>משימות</th><th>מרחק</th></tr>${rows.map(p => { const s = st[p.id]; return `<tr><td><i class="dot" style="--c:${COLS[p.col % 6] || COLS[0]}"></i>${esc(p.name)}</td><td>${s.start === 'h' ? `הנטר, ${catches(p.id)} תפיסות` : s.at ? `נתפס אחרי ${mmss(s.at - T.h0)}` : 'שרד'}</td><td>${(p.done || []).length}</td><td>${((p.odo || 0) / 1000).toFixed(1)} ק״מ</td></tr>`; }).join('')}</table>
  ${sim ? '<button class="btn hot big" data-a="practice">עוד סיבוב תרגול</button><button class="link" data-a="leave">למסך הראשי</button>' : host() ? '<button class="btn hot big" data-a="again">סיבוב נוסף</button>' : !fresh(P.get(G.host) || {}) ? '<button class="btn hot big" data-a="again">סיבוב נוסף</button>' : '<div class="foot wait" style="position:static;text-align:center">המארח פותח סיבוב נוסף</div><button class="link" data-a="leave">לצאת</button>'}</div>`;
}

/* ---------- hud ---------- */
// Chosen once per round, from this phone's own first location. The last spots are remembered so they don't repeat.
const radioAt = () => {
  if (!G.cfg.radio || meSt().role !== 'r' || me.radio) return null; const T = C.times(G), until = T.h0 + T.iv;
  if (me.spot?.r !== G.seed) { if (!me.lat || !(me.acc <= 60) || !sim && (me._g || 0) < playAt || now() >= until) return null; const old = store.get('spots') || [], q = C.radioSpot(G, me.id, me, old); if (!q) return null; me.spot = { r: G.seed, lat: q.lat, lng: q.lng }; if (!sim) { store.set('spots', [{ lat: q.lat, lng: q.lng }, ...old].slice(0, 3)); save(); } }
  return { ...me.spot, until };
}, hasRadio = () => G?.cfg.radio && (meSt().role === 'h' || me.radio && meSt().role === 'r');
const tch = {}, silenced = () => C.teamFx(ps(), st, 'h', 'silence', now());
const chan = () => emg ? 'a' : !hasRadio() ? '' : meSt().role === 'r' && silenced() ? '' : meSt().role; // in an emergency everyone shares one channel
const onAir = () => Object.keys(talkers).filter(k => talkers[k] > Date.now() && tch[k] === chan());
const pttText = () => { const on = onAir().map(k => P.get(k)?.name), pals = others().some(p => st[p.id]?.role === meSt().role); return L(mic && locked ? 'פתוח, נגיעה לסיום' : mic === 'on' ? 'מדבר… שחרר כדי לסיים' : mic ? 'פותח מיקרופון…' : on.length ? on.join(', ') + ' מדבר' : !links ? 'אין קליטה בלי אינטרנט' : emg ? 'דבר עם כולם: לחץ והחזק' : !chan() ? 'הקשר חסום' : ctx.role !== 'h' ? 'לחץ והחזק כדי לדבר' : pals ? 'קשר הנטרים: לחץ והחזק' : 'קשר הנטרים: אתה היחיד כרגע'); };
const pttPaint = () => { const v = pttText(), on = !!onAir().length; document.querySelectorAll('.ptt').forEach(b => { const x = b.querySelector('span'); if (x.textContent !== v) x.textContent = v; b.classList.toggle('on', !!mic); b.classList.toggle('in', !mic && on); }); document.querySelectorAll('[data-a=replay]').forEach(b => b.disabled = !!mic || !lastRx?.done); };
const PTT = `<div class="radio"><button class="ptt" data-ptt>${ic('radio')}<span></span></button><button data-a="replay" aria-label="השמע שוב">${ic('again')}</button><button data-a="quick" aria-label="הודעה שקטה">${ic('msg')}</button></div>`;
const talkers = {}; let mic = '', locked = false, downAt = 0, stopT = 0, echo = [], lastRx = null, lastMsg = 0; const bubbles = {};
function radioHud() {
  const q = radioAt(), t = ctx.t, E = seenEv, live = q && t < q.until; if (E.rad && !live && !me.radio && ctx.role === 'r') { toast('מכשיר הקשר שלך נעלם', 'h', 5000); SND.bad(); } E.rad = !!live;
  hud.classList.toggle('hasrad', !!(live || hasRadio() || emg));
  if (hasRadio() || emg) { put('rad', PTT); pttPaint(); return; }
  if (!live) return put('rad', ''); const d = me.lat ? C.dist(me, q) : null, inn = d != null && d < reach();
  put('rad', `<button class="near rad ${inn ? 'in' : ''}" data-a="radio" style="--c:#fff"><span class="tk">${ic('radio')}</span><span><b>מכשיר הקשר שלך</b><small>${esc(q.n)}, נעלם בעוד ${mmss(q.until - t)}</small></span>${inn ? '<span class="go">קח</span>' : d == null ? '' : `<span class="mt">${Math.round(d)} מ׳</span>`}</button>`);
}
function radioIn(from, d) {
  if (!allowed(from, d)) return; const i = d.i, a = d.a;
  if (!Number.isInteger(i) || i < 0 || i > V.MAXI || typeof a !== 'string' || a.length > 2400 || /[^A-Za-z0-9+/=]/.test(a)) return;
  const s = sid(d.s); if (!lastRx || lastRx.s !== s || lastRx.from !== from) lastRx = { s, from, c: d.c, parts: [] }; lastRx.parts.push([i, a, !!d.e]); if (d.e) { const x = lastRx; x.done = true; }
  hearNow(from, d.c, V.play(ac, from, s, i, a, !!d.e, SND.click)); if (i === 0) buzz(50);
}
// Each team has its own channel, and an emergency opens one for everybody.
function allowed(from, d) {
  if (S !== 'play' || !ac || !P.has(from) || !d) return false; if (d.c === 'a') return !!emg; const ch = st[from]?.role, spy = meSt().role === 'h' && C.fxOn(me, 'tap', now());
  return !emg && !!ch && ch !== 'x' && d.c === ch && (ch !== 'r' || !!P.get(from).radio) && (chan() === ch || !!spy && ch === 'r');
}
const hearNow = (from, c, ms) => { talkers[from] = Math.max(talkers[from] || 0, Date.now() + ms + 250); tch[from] = c; pttPaint(); };
function replay2() { const x = lastRx; if (!x?.done || mic || onAir().length) return; const s = rid(), p = x.parts.slice().sort((a, b) => a[0] - b[0]), o = p[0][0]; let ms = 0; for (const [i, a, e] of p) ms = V.play(ac, x.from, s, i - o, a, e, SND.click); hearNow(x.from, x.c, ms); }
// Silent messages, for when talking would give you away.
const MSG = [['h', 'ראיתי אותו פה!'], ['h', 'בוא אליי'], ['h', 'אני מקיף מהצד השני'], ['h', 'הוא ברח לי'], ['r', 'הנטר קרוב אליי!'], ['r', 'תברח משם!'], ['r', 'אני מתחבא, הכול טוב'], ['r', 'בוא ניפגש'], ['a', 'אני בסדר'], ['a', 'אני צריך עזרה'], ['a', 'מגיע עוד רגע'], ['a', 'חכו לי']];
function quickSheet() { const c = chan(); if (!c) return toast('ההנטרים חסמו את הקשר'); openSheet(`<h2>הודעה שקטה</h2><p class="dim">נשלחת בלי לדבר, ומופיעה לידך על המפה.</p><div class="who">${MSG.map((m, i) => m[0] === c ? `<button class="btn" data-a="sendq" data-v="${i}">${m[1]}</button>` : '').join('')}</div><button class="btn w" data-a="closesheet">סגור</button>`); }
function sendQuick(n) { const c = chan(); closeSheet(); if (!links) return toast('אין קליטה: מכשיר הקשר צריך אינטרנט'); if (!c || MSG[n]?.[0] !== c) return; if (Date.now() - lastMsg < 1500) return; lastMsg = Date.now(); net?.send('m', { c, n }); bubbles[me.id] = { t: Date.now(), n }; buzz(30); toast(`נשלח: ${MSG[n][1]}`, ctx.role); }
function msgIn(from, d) { if (!allowed(from, d) || !Number.isInteger(d.n) || MSG[d.n]?.[0] !== d.c) return; bubbles[from] = { t: Date.now(), n: d.n }; buzz([60, 60, 60]); if (d.c !== 'r') SND.click(); toast(`${P.get(from)?.name}: ${MSG[d.n][1]}`, d.c === 'r' ? 'r' : 'h', 6000); }
async function pttDown() {
  audio(); if (mic) { if (locked) pttUp(); return; } if (links && !chan()) return toast('ההנטרים חסמו את הקשר'); if (!links) return toast('אין קליטה: מכשיר הקשר צריך אינטרנט'); const t = onAir()[0]; if (t) return toast(`${P.get(t)?.name} מדבר עכשיו`);
  const ch = chan(), s = rid(); clearTimeout(stopT); stopT = setTimeout(pttUp, 30000); mic = s; locked = false; downAt = Date.now(); echo = []; pttPaint();
  try {
    const ok = await V.talk(ac, (i, a, e) => { if (sim) { echo.push([i, a, e]); if (e) { lastRx = { s, from: me.id, c: ch, parts: echo, done: true }; echo.forEach(x => V.play(ac, 'me', s, ...x, SND.click)); } } else net?.send('v', { s, i, a, c: ch, e: e ? 1 : 0 }); }, v => document.querySelectorAll('.ptt').forEach(b => b.style.setProperty('--lv', v.toFixed(2))));
    if (ok && mic === s) { mic = 'on'; SND.click(); buzz(30); }
  } catch { if (mic === s) pttUp(); toast('אין גישה למיקרופון. תאשר אותו בהגדרות האתר', 'h', 5000); } pttPaint();
}
const pttRelease = () => { if (!mic || locked) return; if (Date.now() - downAt < 280) { locked = true; pttPaint(); } else pttUp(); }; // a quick tap leaves the channel open, hands free
function pttUp() { if (!mic) return; mic = ''; locked = false; clearTimeout(stopT); V.hush(); pttPaint(); }
function drawHud() {
  hud.hidden = false;
  hud.innerHTML = `<div class="top"><div class="rl" id="hr"></div><div class="ct"><small id="hl"></small><b id="ht"></b></div><div class="al"><small>ראנרים חיים</small><span id="ha"></span></div><div class="bar"><i id="hb"></i></div></div><div class="ban" id="ban" data-a="sosopen" hidden></div><div class="fx" id="fx"></div>
  <button class="sosbtn" data-a="sos" aria-label="קריאת חירום">SOS</button><div class="side"><button data-a="pocket" aria-label="מצב כיס">${ic('pocket')}</button><button data-a="menu" aria-label="תפריט">${ic('menu')}</button><button data-a="fit" aria-label="כל הזון">${ic('all')}</button><button data-a="follow" id="fol" aria-label="המיקום שלי">${ic('me')}</button></div>
  <div class="bot"><small class="osm">© OpenStreetMap</small><div id="rad"></div><button class="near" id="near" data-a="near" hidden></button><div class="act" id="act"></div></div>`; hud._ = {}; updHud();
}
const put = (id, html) => { const e = $('#' + id); if (e && hud._ && hud._[id] !== html) { hud._[id] = html; e.innerHTML = html; } };
function nextLabel() { const { t, T, z, hunt } = ctx; return !hunt ? [meSt().role === 'h' ? 'ההנטרים יוצאים בעוד' : 'זמן לברוח', T.h0 - t, G.cfg.hide * 1000] : z.shrinking ? ['הזון נסגר עכשיו', z.doneAt - t, T.sd] : z.last ? ['הזון האחרון', T.end - t, T.iv] : ['הזון נסגר בעוד', z.nextAt - t, T.iv]; }
function updHud() {
  if (!$('#hr') || !ctx.T) return; const { t, role, z, free, out, hunt } = ctx, [l, ms, tot] = nextLabel(), run = Object.values(st).filter(s => s.start === 'r');
  put('hr', role === 'h' ? 'הנטר' : role === 'r' ? 'ראנר' : 'צופה'); put('hl', l); put('ht', mmss(ms)); put('ha', `${run.filter(s => s.role === 'r').length}/${run.length}`); $('#hb').style.width = clamp(ms / tot * 100, 0, 100) + '%'; $('#fol').classList.toggle('on', cam.follow);
  // banner: the single most urgent thing
  const all = ps(), ban = $('#ban'), frz = role === 'h' && C.teamFx(all, st, 'r', 'freeze', t), jam = role === 'r' ? C.teamFx(all, st, 'h', 'jam', t) : role === 'h' && C.teamFx(all, st, 'r', 'rjam', t); let b = '', c = 'ban';
  const left = f => Math.ceil((f.t + C.POWERS[f.k].dur * 1000 - t) / 1000);
  if (emg) { c += ' warn sosb'; const q = sosPos(emg); b = emg.why === 3 ? 'אזעקה! היכנס לבניין הקרוב' : `חירום: ${sosName(emg)}${me.lat ? `, ${Math.round(C.dist(me, q))} מ׳` : ''}`; }
  else if (!sim && (!me.lat || Date.now() - me._g > 45000)) b = me.ok.g === 0 ? 'המיקום חסום. תאשר אותו בהגדרות האתר' : 'מחפש GPS… תצא לשמיים פתוחים';
  else if (out > 0 && role !== 'x') { const s = (t - me.outSince) / 1000; c += ' warn'; b = `מחוץ לזון! ${Math.round(out)} מ׳ חזרה. ` + (s < 15 ? `חשיפה בעוד ${Math.ceil(15 - s)}` : G.cfg.deadly && role === 'r' && hunt ? `נתפס בעוד ${Math.ceil(45 - s)}` : 'היריבים רואים אותך'); }
  else if (frz) { c += ' warn'; b = `קפוא! אל תזוז ${left(frz)} שניות`; } else if (jam) b = `שיבוש: אין מפה עוד ${left(jam)} שניות`;
  else if (z.next && !z.shrinking && hunt && ms < 60000 && me.lat && C.dist(me, z.next) > z.next.r) { c += ' info'; b = `אתה לא בעיגול הבא. ${Math.round(C.dist(me, z.next) - z.next.r)} מ׳ אליו`; }
  ban.hidden = !b; if (b) { ban.className = c; b = L(b); if (ban.textContent !== b) ban.textContent = b; }
  const mineFx = all.flatMap(p => (p.fx || []).filter(f => st[p.id]?.role === role && (p.id === me.id || TEAM.includes(f.k)) && t >= f.t && t < f.t + C.POWERS[f.k].dur * 1000));
  const nf = near(foes()); put('fx', (!sim && !links && Date.now() - lostAt > 8000 ? `<button data-a="sync">${ic('cut')}בלי אינטרנט</button>` : '') + (role === 'r' ? ['lock', 'silence'].map(k => C.teamFx(all, st, 'h', k, t)).filter(Boolean).map(f => `<span class="badfx">${ic(C.POWERS[f.k].i)}${f.k === 'lock' ? 'נעולים' : 'קשר חסום'}<b>${left(f)}</b></span>`).join('') : '') + mineFx.map(f => { let x = ''; if (/compass/.test(f.k) && nf) { const a = C.bearing(me, nf.p) - (hdAbs ? me.hd || 0 : 0); x = ` ${Math.round(nf.d / 5) * 5} מ׳ <svg class="i" viewBox="0 0 24 24" style="transform:rotate(${Math.round(a / 6) * 6}deg)"><path fill="currentColor" d="M12 3l6 17-6-4-6 4Z"/></svg>`; } if (f.k === 'tap') { const w = Object.keys(talkers).filter(k => talkers[k] > Date.now() && st[k]?.role === 'r').map(k => esc(P.get(k)?.name)); x = w.length ? `: ${w.join(', ')} מדבר` : ', שקט בקשר'; } return `<span>${ic(C.POWERS[f.k].i)}${C.POWERS[f.k].n}${x}<b>${left(f)}</b></span>`; }).join(''));
  radioHud();
  // nearest mission
  const nb = $('#near'), n = role !== 'x' && me.lat && near(free); nb.hidden = !n;
  if (n) { const s = n.p, inn = n.d < reach(); ctx.near = inn ? s : null; nb.classList.toggle('in', !!inn); nb.style.setProperty('--c', THEX[s.tier]); put('near', `<span class="tk">${s.tier}</span><span><b>${esc(s.st.n)}</b><small>${inn ? esc(s.txt) : `משימה ברמה ${TN[s.tier]}`}</small></span>${inn ? '<span class="go">קדימה</span>' : `<span class="mt">${n.d > 999 ? (n.d / 1000).toFixed(1) + ' ק״מ' : Math.round(n.d) + ' מ׳'}</span>`}`); ctx.nearest = s; }
  put('act', role === 'x' ? '' : [0, 1, 2].map(i => { const v = inv[i], p = v && C.POWERS[v.k]; return p ? `<button class="slot f" style="--c:${THEX[p.tier]}" data-a="power" data-v="${i}">${ic(p.i)}<span>${p.n}</span></button>` : '<div class="slot" aria-hidden="true"></div>'; }).join('') + `<button class="tagb" data-a="${role === 'h' ? 'tag' : 'selfcatch'}">${role === 'h' ? 'נגעתי!' : 'נתפסתי'}</button>`);
}
const reach = () => 20 + Math.min(me.acc || 0, 15);

/* ---------- sheets and cards ---------- */
const openSheet = (h, c = '') => { sheet.hidden = false; sheet.innerHTML = `<div class="${c}" role="dialog" aria-modal="true">${h}</div>`; }, closeSheet = () => { sheet.hidden = true; sheet.innerHTML = ''; };
const openFull = (k, h, c = '') => { full.hidden = false; full.dataset.k = k; full.className = c; full.innerHTML = `<div>${h}</div>`; pocket = k === 'pocket'; }, closeFull = () => { full.hidden = true; full.dataset.k = ''; full.innerHTML = ''; pocket = false; };
const closeAll = () => { closeSheet(); closeFull(); hud.hidden = true; hud.innerHTML = ''; };
function roleCard() {
  const r = G.roles[me.id], mates = Object.keys(G.roles).filter(i => G.roles[i] === r && i !== me.id).map(i => P.get(i)?.name).filter(Boolean); body.dataset.r = r; SND.siren();
  openFull('role', `<h1>${r === 'h' ? 'הנטר' : 'ראנר'}</h1><p>${r === 'h' ? `תחכה ${SEC(G.cfg.hide)} ואז תמצא אותם. נגעת במישהו? לוחצים "נגעתי!".` : `יש לך ${SEC(G.cfg.hide)} להיעלם. אל תיתן להם לגעת בך ואל תצא מהזון.`}${mates.length ? ` איתך: ${mates.map(esc).join(', ')}.` : ''}</p><p class="safe">חוצים כביש רק במעבר חצייה ובלי לרוץ. אין תפיסות על הכביש, ולא נכנסים לחצרות, לבניינים ולאתרי בנייה.</p><button class="btn ${r === 'h' ? 'w' : ''}" data-a="closefull" style="${r === 'r' ? 'background:#14200a;color:#fff' : ''}">הבנתי</button>${host() && G.extra?.some(x => Date.now() - (P.get(x.id)?._at || 0) > 15000) ? '<button class="btn" data-a="sync" style="background:#0a2224;color:#fff">QR למי שבלי אינטרנט</button>' : ''}`);
}
function caughtCard(s) { SND.bad(); if (arOn) $('.ar-quit').click(); task = null; me.doing = null; closeSheet(); openFull('caught', `<h1>תפסו אותך</h1><p>${esc(P.get(s.by)?.name || 'הנטר')} סימן שהוא נגע בך.</p><button class="btn" data-a="accept">${G.cfg.catch === 'infect' ? 'נכון, עכשיו אני הנטר' : 'נכון, נתפסתי'}</button><button class="btn" data-a="deny" data-v="${esc(s.tag)}">לא, הוא לא נגע בי</button>`, 'caught'); }
function tagSheet() {
  const R = others().filter(p => st[p.id]?.role === 'r').map(p => [me.lat && p.lat ? C.dist(me, p) : 1e9, p]).sort((a, b) => a[0] - b[0]), un = (me.tags || []).filter(t => !t.un && now() - t.t < 180000 && st[t.target]?.tag === t.id);
  openSheet(`<h2>במי נגעת?</h2>${ctx.hunt ? '' : '<p class="dim">ההנטרים עוד לא יצאו.</p>'}<div class="who">${ctx.hunt ? R.map(([, p]) => `<button class="btn" data-a="dotag" data-v="${esc(p.id)}"><span class="av" style="--c:${COLS[p.col % 6] || COLS[0]}">${esc((p.name || '?')[0])}</span>${esc(p.name)}</button>`).join('') : ''}${un.map(t => `<button class="btn un" data-a="untag" data-v="${esc(t.id)}">טעות: לא תפסתי את ${esc(P.get(t.target)?.name || '')}</button>`).join('')}</div><button class="btn w" data-a="closesheet">לא נגעתי באף אחד</button>`);
}
function menu() {
  const late = host() ? others().filter(p => fresh(p) && !G.roles[p.id]) : [];
  openSheet(`<h2>תפריט</h2><p class="dim">${watch ? 'המיקום פעיל ונשלח רק לשחקנים בלובי. הוא נכבה בסוף הסיבוב, ביציאה או כשהמסך נכבה.' : 'המיקום כבוי.'}</p><div class="who">${others().filter(p => st[p.id]).map(p => `<div style="display:flex;align-items:center;gap:12px"><span class="av" style="--c:${COLS[p.col % 6] || COLS[0]}">${esc((p.name || '?')[0])}</span><span style="flex:1;font-weight:700">${esc(p.name)}</span><span class="dim">${st[p.id].role === 'h' ? 'הנטר' : st[p.id].role === 'r' ? 'ראנר' : 'בחוץ'}${fresh(p) ? '' : ', לא מחובר'}</span></div>`).join('')}${late.map(p => `<div class="two"><button class="btn un" data-a="late" data-v="${esc(p.id)}" data-k="r">${esc(p.name)} כראנר</button><button class="btn un" data-a="late" data-v="${esc(p.id)}" data-k="h">${esc(p.name)} כהנטר</button></div>`).join('')}</div>${host() ? '<button class="btn hot" data-a="stop">סיים את המשחק לכולם</button>' : ''}<button class="btn" style="background:#1a4649" data-a="sync">${ic('qr')}סנכרון בלי אינטרנט</button><div class="two"><button class="btn" style="background:#1a4649" data-a="lang">${ic('globe')}${isEn() ? 'עברית' : 'English'}</button><button class="btn" style="background:#1a4649" data-a="leave">צא מהמשחק</button></div><button class="btn w" data-a="closesheet">חזרה</button>`);
}
function powerSheet(i) { const v = inv[i], p = C.POWERS[v.k]; openSheet(`<div class="pw"><div class="ic">${ic(p.i)}</div><div><h2>${p.n}</h2><p class="dim">${p.dur} שניות</p></div></div><p class="tx">${p.d}.</p>${v.k === 'tap' && !ps().some(q => q.radio && st[q.id]?.role === 'r') ? '<p class="dim">לאף ראנר אין כרגע מכשיר קשר, אז אין למי להאזין.</p>' : ''}${!sim && !links && !p.local ? '<p class="dim">אין אינטרנט עכשיו, אז הוא לא יעבוד. כדאי לשמור אותו.</p>' : ''}<button class="btn big" style="background:var(--c);color:#0a2224" data-a="usepower" data-v="${i}">הפעל</button><button class="btn" style="background:#1a4649" data-a="closesheet">שמור לאחר כך</button>`); sheet.firstChild.style.setProperty('--c', THEX[p.tier]); }
function usePower(i) {
  const v = inv[i]; if (!v) return; if (meSt().role === 'r' && C.teamFx(ps(), st, 'h', 'lock', now())) { SND.bad(); return toast('הפאוור-אפים נעולים כרגע', 'h'); } const f = { id: v.id, k: v.k, t: now() }; const n = near(foes());
  if (v.k === 'tracker') { if (!n) return toast('אין אחרי מי לעקוב עכשיו'); f.target = n.p.id; }
  if (v.k === 'free') { const c = Object.entries(st).filter(([id, s]) => id !== me.id && s.start === 'r' && s.role !== 'r').sort((a, b) => b[1].at - a[1].at)[0]; if (!c) return toast('אף ראנר לא נתפס עדיין. תשמור אותו'); f.target = c[0]; }
  if (v.k === 'decoy') { const Z = ctx.z, far = G.stations.filter(s => C.dist(s, Z) < Z.r && me.lat && C.dist(s, me) > 60); const s = far[Math.floor(Math.random() * far.length)] || C.move(Z, Math.random() * 360, Z.r * .6); f.pos = { lat: s.lat, lng: s.lng }; }
  inv.splice(i, 1); me.fx.push(f); me.used++; closeSheet(); SND.good(); toast(`${C.POWERS[v.k].n} פועל`, ctx.role); push(); save(); tick();
}
function openPocket() { openFull('pocket', `<p id="pl"></p><div class="cd" id="pt"></div><p id="pz"></p><p id="pr" class="pr"></p><p style="font-size:16px;opacity:.75">המסך נעול מנגיעות. לחץ לחיצה ארוכה כדי לצאת.</p>`, 'pocket'); updPocket(); }
function updPocket() { if (!$('#pt')) return; const [l, ms] = nextLabel(); $('#pl').textContent = l; $('#pt').textContent = mmss(ms); const o = ctx.out > 0; $('#pz').textContent = o ? `מחוץ לזון! ${Math.round(ctx.out)} מ׳` : ''; const a = onAir()[0], m = Object.entries(bubbles).filter(([k, v]) => k !== me.id && Date.now() - v.t < 9000).sort((x, y) => y[1].t - x[1].t)[0], pr = L(a ? `${P.get(a)?.name} מדבר` : m ? `${P.get(m[0])?.name}: ${MSG[m[1].n][1]}` : ''); if ($('#pr').textContent !== pr) $('#pr').textContent = pr; if (full.dataset.k === 'pocket') full.className = o ? 'pocket al' : 'pocket'; }

/* ---------- missions ---------- */
function openTask(s) {
  if (inv.length >= 3) return toast('יש לך כבר 3 פאוור-אפים. תשתמש באחד קודם'); if (takenBy(s.id)) return toast('מישהו הקדים אותך');
  const k = ctx.role === 'h' ? .6 : 1, sens = s.mode !== 'do'; task = { sp: s, mode: s.mode, need: Math.max(3, Math.ceil(s.n * (s.mode === 'spin' ? 1 : k))), v: 0, at: Date.now(), last: Date.now(), m0: mot.n, sens };
  if (s.mode === 'spin') task.need = s.n; me.doing = { sp: s.id, tier: s.tier }; push(); SND.pop();
  const tip = { jump: 'תחזיק את הטלפון ביד ותקפוץ. הוא סופר לבד.', spin: 'תחזיק את הטלפון מולך ותסתובב.', still: 'כל תזוזה מאפסת את הספירה.' }[s.mode];
  openSheet(`<p class="dim">${esc(s.st.n)}, רמה ${TN[s.tier]}</p><p class="do">${esc(s.txt.replace(/^\d+/, d => s.mode === 'jump' ? task.need : d))}</p>${s.tier === 3 ? '<p class="warn3">כולם רואים אותך על המפה עד שתסיים</p>' : ''}<div class="ring"><svg viewBox="0 0 120 120"><circle cx="60" cy="60" r="52"/><circle id="tr" cx="60" cy="60" r="52" pathLength="100"/></svg><b id="tv">${task.need}</b></div>${tip ? `<p class="dim" id="tip">${tip}</p>` : ''}<div id="tb"></div><button class="btn" style="background:#1a4649" data-a="quittask">ויתור</button>`, 'task'); sheet.firstChild.style.setProperty('--c', THEX[s.tier]);
  task.motion = (e, g) => {
    const a = Math.hypot(g.x, g.y, g.z), n = Date.now(), dt = Math.min(.2, (n - task.last) / 1000); task.last = n;
    if (task.mode === 'jump') { if (a > 16.5 && !task.hi && n - (task.j || 0) > 330) { task.hi = 1; task.j = n; task.v++; SND.tick(); } if (a < 11.5) task.hi = 0; }
    else if (task.mode === 'spin') { const r = e.rotationRate; if (r && r.alpha != null && a > 4) { const w = (r.beta * g.x + r.gamma * g.y + r.alpha * g.z) / a; task.deg = (task.deg || 0) + w * dt; task.v = Math.abs(task.deg) / 360; } }
    else if (task.mode === 'still') { const l = e.acceleration, m = l && l.x != null ? Math.hypot(l.x, l.y, l.z) : Math.abs(a - 9.81), r = e.rotationRate, rr = r && r.alpha != null ? Math.hypot(r.alpha, r.beta, r.gamma) : 0; if (n - task.at > 1500 && (m > 2.6 || rr > 75)) { if (task.v > 1.5) { buzz(150); SND.bad(); } task.v = 0; } else task.v += dt; }
  };
}
function taskTick() {
  const s = task.sp, a = Date.now(); if (arOn) return; if (me.lat && C.dist(me, s) > reach() + 30) { quitTask(); return toast('התרחקת מהמשימה'); } if (takenBy(s.id) && !task.won) { quitTask(); return toast('מישהו הקדים אותך', 'h'); }
  if (task.won) return;
  if (task.mode !== 'do' && task.sens && mot.n === task.m0 && a - task.at > 2500) { task.sens = false; task.mode = 'do'; task.need = Math.min(20, task.need); task.at = a; const t = $('#tip'); if (t) t.textContent = 'אין חיישן תנועה בטלפון, אז סופרים עליך.'; }
  if (task.mode === 'do') task.v = (a - task.at) / 1000;
  const left = Math.max(0, task.need - task.v), ok = left <= 0; $('#tv').textContent = ok ? '' : Math.ceil(left); $('#tr').style.strokeDasharray = clamp(task.v / task.need, 0, 1) * 100 + ' 100';
  if (ok && task.mode !== 'do') return wonTask();
  if (ok && !task.btn) { task.btn = 1; SND.pop(); $('#tb').innerHTML = `<button class="btn big hold" data-hold="done"><i></i><span>לחץ והחזק: עשיתי</span></button>`; }
  else if (!ok && task.mode !== 'do' && a - task.at > 20000 && !task.man) { task.man = 1; $('#tb').innerHTML = `<button class="btn hold" data-hold="done"><i></i><span>הטלפון לא סופר? עשיתי</span></button>`; }
}
function quitTask() { task = null; me.doing = null; push(); closeSheet(); }
const canAR = () => G.cfg.ar && window.WebGLRenderingContext && (navigator.mediaDevices?.getUserMedia || navigator.xr);
function wonTask() {
  if (!task || task.won) return; task.won = 1; const s = task.sp, k = C.powerFor(s, ctx.role, G.cfg.chaos, !sim && !links, G.cfg.radio), p = C.POWERS[k]; task.k = k; me.doing = null; me.done.push({ sp: s.id, t: now() }); push(); SND.good();
  if (!canAR()) return grant(); import('./ar.js').catch(() => { });
  openSheet(`<h2>${p.n} מסתתר כאן</h2><p class="tx">הוא מרחף ממש לידך. תפתח מצלמה, תמצא אותו ותחזיק את העיגול עליו.</p><button class="btn big" style="background:var(--c);color:#0a2224" data-a="openar">פתח מצלמה</button><button class="btn" style="background:#1a4649" data-a="grant">לקחת בלי מצלמה</button>`, 'task'); sheet.firstChild.style.setProperty('--c', THEX[p.tier]);
}
async function openAR() {
  const s = task?.sp, p = C.POWERS[task?.k]; if (!p) return; arOn = true; const el = $('#ar'); el.hidden = false; const tip = $('#artip'), ring = $('#arp'); tip.textContent = 'תחפש סביבך'; ring.style.stroke = THEX[p.tier];
  try {
    const { catchIt } = await import('./ar.js');
    await catchIt({ root: el, tier: p.tier, icon: I[p.i], turn: (s.pdir < .5 ? -1 : 1) * (.9 + s.pdir * 1.2), onProgress(v, on) { ring.style.strokeDasharray = v * 100 + ' 100'; const t = v >= 1 ? 'תפסת!' : on ? 'תחזיק עליו' : 'תחפש סביבך'; if (tip.textContent !== t) { tip.textContent = t; if (on) buzz(30); } } });
  } catch (e) { toast(e.code === 'camera' ? 'אין גישה למצלמה, אז קיבלת אותו ככה' : 'המצלמה לא נפתחה, אז קיבלת אותו ככה'); }
  el.hidden = true; arOn = false; if (task) grant();
}
function grant() { const k = task?.k; if (!k) return; const p = C.POWERS[k]; task = null; if (meSt().role === 'x' || p.who !== 'b' && meSt().role !== p.who) return closeSheet(); inv.push({ k, id: rid() }); SND.good(); save(); powerSheet(inv.length - 1); }
const save = () => { if (!G || sim) return; const d = pub(); for (const k of ['lat', 'lng', 'acc', 'hd']) delete d[k]; store.set('me_' + code, { me: d, inv, at: Date.now() }); };

/* ---------- playing without internet ---------- */
// One phone shows a QR with the whole game state, the other scans it. Works with no network at all.
const CK = ['hunters', 'interval', 'shrinks', 'hide', 'radius', 'catch', 'pu', 'ar', 'ping', 'pulse', 'deadly', 'last', 'chaos', 'radio'];
function packQR() {
  const c = G.cfg, own = JSON.stringify(G.stations.map(s => s.id + s.lat)) === JSON.stringify(C.STATIONS.map(s => s.id + s.lat)), rel = t => t - G.t0;
  const d = [...P.values()].map(p => p.id === me.id ? me : p).filter(p => p.round === G.seed && (p.tags?.length || p.self || p.dead || p.rej?.length || p.radio || p.fx?.some(f => f.k === 'shield' || f.k === 'free'))).map(p => [p.id, (p.tags || []).map(t => [t.id, t.target, rel(t.t), t.un ? 1 : 0]), p.rej || [], (p.fx || []).filter(f => f.k === 'shield' || f.k === 'free').map(f => f.k === 'free' ? [f.id, rel(f.t), f.target] : [f.id, rel(f.t)]), p.self ? rel(p.self) : 0, p.selfBy || '', p.dead ? rel(p.dead) : 0, p.radio ? 1 : 0]);
  return JSON.stringify(['mz', code, now(), G.rev, G.host, G.phase, G.seed, G.t0, CK.map(k => c[k] === true ? 1 : c[k] === false ? 0 : c[k]), [c.center.lat, c.center.lng], Object.keys(G.roles).map(i => [i, G.roles[i], G.who?.[i]?.n || P.get(i)?.name || '', G.who?.[i]?.c ?? (P.get(i)?.col | 0)]), (G.extra || []).map(x => x.id), own ? 0 : G.stations.map(s => [s.id, s.n, s.k, +s.lat.toFixed(6), +s.lng.toFixed(6)]), d, (me.sosx || []).filter(x => x.r === G.seed).map(x => [x.id, rel(x.s), rel(x.e)])]);
}
function openQR(txt) {
  const a = JSON.parse(txt); if (a[0] !== 'mz' || !/^[A-Z0-9]{8}$/.test(a[1]) || !Number.isFinite(a[2])) throw 0; const cfg = Object.fromEntries(CK.map((k, i) => [k, a[8][i]])), roles = {}, who = {}; for (const [i, r, n, c] of a[10]) { roles[i] = r; who[i] = { n, c }; } cfg.center = { lat: a[9][0], lng: a[9][1] };
  const g = cleanG({ rev: a[3], host: a[4], phase: a[5], seed: a[6], t0: a[7], cfg, roles, who, extra: a[10].filter(x => a[11].includes(x[0])).map(([id, , name, col]) => ({ id, name, col })), stations: a[12] ? a[12].map(([id, n, k, lat, lng]) => ({ id, n, k, lat, lng })) : C.STATIONS }), t0 = g.t0;
  return { ends: (Array.isArray(a[14]) ? a[14] : []).slice(0, 20).map(x => cleanEnd({ id: x[0], r: g.seed, s: x[1] + t0, e: x[2] + t0 })), code: a[1], at: a[2], g, docs: a[13].map(x => ({ id: x[0], round: g.seed, name: who[x[0]]?.n, col: who[x[0]]?.c, tags: x[1].map(t => ({ id: t[0], target: t[1], t: t[2] + t0, un: t[3] })), rej: x[2], fx: x[3].map(f => ({ id: f[0], k: f[2] ? 'free' : 'shield', target: f[2] || '', t: f[1] + t0 })), self: x[4] ? x[4] + t0 : 0, selfBy: x[5], dead: x[6] ? x[6] + t0 : 0, radio: x[7] ? t0 : 0 })) };
}
const bigQR = t => { try { qrcode.stringToBytes = qrcode.stringToBytesFuncs['UTF-8']; const q = qrcode(0, 'L'); q.addData(t); q.make(); return q.createSvgTag({ cellSize: 4, margin: 8, scalable: true }); } catch { return ''; } };
function syncSheet() {
  if (!G || G.phase === 'lobby') return; closeFull(); openSheet(`<h2>סנכרון בלי אינטרנט</h2><p>טלפון אחד מראה את הקוד והשני סורק. ואז מתחלפים, וכל אחד יודע מי נתפס.</p><div class="bigqr" id="bq"></div><button class="btn run big" data-a="scan">סרוק טלפון אחר</button><button class="btn" style="background:#1a4649" data-a="closesheet">סגור</button>`);
  const draw = () => { const b = $('#bq'); if (!b) return clearInterval(k); b.innerHTML = bigQR(packQR()); }, k = setInterval(draw, 2500); draw();
}
let scanOff = null;
async function readQR() {
  closeSheet(); openFull('scan', `<div class="cam"><video playsinline muted autoplay></video></div><p>כוון את המצלמה לקוד בטלפון השני</p><button class="btn" data-a="stopscan">ביטול</button>`, 'scan'); const v = full.querySelector('video'); let s, stop = false, res = null; scanOff = () => { stop = true; };
  try {
    s = await navigator.mediaDevices.getUserMedia({ video: { facingMode: { ideal: 'environment' }, width: { ideal: 1280 } } }); v.srcObject = s; await v.play().catch(() => { });
    let bd = null; try { if (window.BarcodeDetector && (await BarcodeDetector.getSupportedFormats()).includes('qr_code')) bd = new BarcodeDetector({ formats: ['qr_code'] }); } catch { }
    if (!window.jsQR) await new Promise((ok, no) => { const e = document.createElement('script'); e.src = 'vendor/jsQR.js'; e.onload = ok; e.onerror = no; document.head.append(e); }); const c = document.createElement('canvas'), x = c.getContext('2d', { willReadFrequently: true });
    while (!stop && !res) { if (v.videoWidth) { if (bd) try { res = (await bd.detect(v))[0]?.rawValue || null; } catch { bd = null; } if (!res) { const k = Math.min(1, 800 / v.videoWidth); c.width = v.videoWidth * k; c.height = v.videoHeight * k; x.drawImage(v, 0, 0, c.width, c.height); const i = x.getImageData(0, 0, c.width, c.height); res = jsQR(i.data, c.width, c.height, { inversionAttempts: 'dontInvert' })?.data || null; } } await new Promise(r => setTimeout(r, 110)); }
  } catch { toast('אין גישה למצלמה', 'h'); } s?.getTracks().forEach(t => t.stop()); scanOff = null; if (full.dataset.k === 'scan') closeFull(); return res;
}
let got = null;
async function scanNow() { audio(); const t = await readQR(); if (t) gotQR(t); }
function gotQR(t) {
  let q; try { q = openQR(t); } catch { return toast(/#[A-Z0-9]{8}$/.test(t) ? 'זה הקוד של הלובי, והוא צריך אינטרנט. חכה שהמארח יתחיל ותסרוק את הקוד שלו מהתפריט' : 'זה לא קוד של המשחק', 'h', 7000); }
  if (G && code === q.code && S !== 'home' && q.g.roles[me.id]) { if (!offs.length) off = Date.now() - q.at; if (q.g.seed !== G.seed) { if (q.g.rev > G.rev) { G = q.g; seat(); hear(q.docs); route(); } return toast('עברת לסיבוב החדש'); } const n = hear(q.docs); (me.sosx ||= []).push(...q.ends); SND.good(); buzz(80); gossip(); tick(); return toast(n ? 'סונכרן. יש עדכונים חדשים' : 'סונכרן. אין שום דבר חדש', 'r'); }
  got = q; if (q.g.roles[me.id]) return joinAs(me.id); const ids = Object.keys(q.g.roles), x = new Set(q.g.extra.map(e => e.id)); ids.sort((a, b) => x.has(b) - x.has(a)); openSheet(`<h2>מי אתה?</h2><div class="who">${ids.filter(i => !x.size || x.has(i)).map(i => `<button class="btn" data-a="iam" data-v="${esc(i)}"><span class="av" style="--c:${COLS[q.g.who[i].c] || COLS[0]}">${esc((q.g.who[i].n || '?')[0])}</span>${esc(q.g.who[i].n)}</button>`).join('')}</div>`);
}
async function joinAs(id) {
  const q = got; if (!q) return; got = null; closeSheet(); P.delete(me.id); me.id = id; me.name = q.g.who[id].n; me.col = q.g.who[id].c; store.set('id', id); store.set('name', me.name); P.set(id, me); me.ok.asked = 1;
  for (const E of [window.DeviceMotionEvent, window.DeviceOrientationEvent]) try { await E?.requestPermission?.(); } catch { }
  store.set('g_' + q.code, { G: q.g, at: Date.now() }); net?.close(); enter(q.code, false, Date.now() - q.at); hear(q.docs); (me.sosx ||= []).push(...q.ends);
}

/* ---------- practice bots ---------- */
function practice() {
  if (!me.name) me.name = 'אתה'; audio(); net?.close(); net = { send() { }, close() { } }; links = 1; sim = true; code = 'תרגול'; off = 0; for (const k of [...P.keys()]) if (k !== me.id) P.delete(k);
  ['נועה', 'עידו', 'טל'].forEach((n, i) => { const s = C.STATIONS[[2, 6, 13][i]]; P.set('b' + i, { id: 'b' + i, bot: 1, name: n, col: (me.col + 1 + i) % 6, lat: s.lat, lng: s.lng, acc: 5, tags: [], fx: [], rej: [], done: [], odo: 0 }); });
  const a = C.toLL(1010, 860); for (const b of P.values()) if (b.bot) b.radio = 1; const cfg = { ...C.DEF, interval: 75, shrinks: 3, hide: 12, pu: 3, hunters: 1 }, hunter = Math.random() < .5 ? me.id : 'b0', roles = {}; for (const id of P.keys()) roles[id] = id === hunter ? 'h' : 'r';
  G = { v: 1, rev: 1, host: me.id, phase: 'play', seed: rid(), t0: now() + 500, cfg, roles, stations: C.STATIONS }; Object.assign(me, { lat: a.lat, lng: a.lng, acc: 5, _g: Date.now() }); simT = null; for (const p of P.values()) p.round = G.seed; S = 'wait'; me.round = ''; begin(); toast('תרגול: לחץ על המפה כדי ללכת לשם', '', 6000);
}
let simAt = 0;
function bots(t, z, hunt) {
  const dt = Math.min(1, (t - simAt) / 1000); simAt = t; if (dt <= 0) return; me._g = Date.now();
  if (simT) { const d = C.dist(me, simT), m = Math.min(d, 9 * dt); if (d < .5) simT = null; else { me.hd = C.bearing(me, simT); Object.assign(me, C.move(me, me.hd, m)); me.odo += m; } }
  for (const b of P.values()) {
    if (!b.bot || !st[b.id] || st[b.id].role === 'x') continue; const h = st[b.id].role === 'h'; if (h && !hunt) continue; let goal = b.go;
    const en = [...P.values()].filter(p => p.lat && st[p.id] && st[p.id].role === (h ? 'r' : 'h')).map(p => [C.dist(b, p), p]).sort((x, y) => x[0] - y[0])[0];
    if (h && en && en[0] < 110) goal = en[1]; else if (!goal || C.dist(b, goal) < 6 || C.dist(goal, z.next && !z.shrinking ? z.next : z) > (z.next || z).r || !h && en && en[0] < 60 && !b.flee) { b.flee = en && en[0] < 60; const Z = z.next || z, o = Array.from({ length: 8 }, () => C.move(Z, Math.random() * 360, Math.sqrt(Math.random()) * Z.r * .85)); if (!h && en) o.sort((x, y) => C.dist(y, en[1]) - C.dist(x, en[1])); goal = b.go = o[0]; } else if (!en || en[0] > 80) b.flee = 0;
    const m = Math.min(C.dist(b, goal), (h ? 3.1 : 2.5) * dt * 1.4); b.hd = C.bearing(b, goal); Object.assign(b, C.move(b, b.hd, m)); b.odo += m;
    if (h && en && en[0] < 5 && !(b.cool > t)) { b.cool = t + 9000; b.tags.push({ id: rid(), target: en[1].id, t }); }
  }
}

/* ---------- map drawing ---------- */
const cv = $('#map'), g = cv.getContext('2d'), cam = { x: 985, y: 780, z: 1, follow: false, home: 1 }, img = new Image(); img.src = 'c1.webp'; let W = 0, H = 0, D = 1;
const fit = () => { D = Math.min(devicePixelRatio || 1, 2); W = cv.clientWidth; H = cv.clientHeight; cv.width = W * D; cv.height = H * D; }; addEventListener('resize', () => { fit(); cam.fit = S === 'play' || S === 'end' ? 1 : 0; });
const scr = (x, y) => [(x - cam.x) * cam.z + W / 2, (y - cam.y) * cam.z + H / 2 + (cam.oy || 0)];
const pxy = p => C.toPx(p.lat, p.lng), circ = (c, x, y, r) => { c.beginPath(); c.arc(x, y, Math.max(0, r), 0, 6.2832); };
const hatch = (() => { const c = document.createElement('canvas'); c.width = c.height = 22; const x = c.getContext('2d'); x.strokeStyle = 'rgba(255,90,50,.5)'; x.lineWidth = 4; x.beginPath(); for (const o of [-22, 0, 22]) { x.moveTo(o - 3, 25); x.lineTo(o + 25, -3); } x.stroke(); return g.createPattern(c, 'repeat'); })();
const label = (t, x, y, f = 700, s = 14, c = '#fff') => { t = L(t); g.font = `${f} ${s}px Rubik,Arial`; g.textAlign = 'center'; g.textBaseline = 'middle'; g.lineWidth = 4; g.lineJoin = 'round'; g.strokeStyle = '#071a1cdd'; g.strokeText(t, x, y); g.fillStyle = c; g.fillText(t, x, y); };
function zoneDraw(z, t, next) {
  const [x, y] = scr(...pxy(z)), r = z.r / C.MPP * cam.z; g.beginPath(); g.rect(0, 0, W, H); g.arc(x, y, r, 0, 6.2832, true); g.fillStyle = 'rgba(190,30,8,.34)'; g.fill(); g.fillStyle = hatch; g.fill();
  circ(g, x, y, r); g.lineWidth = 9; g.strokeStyle = 'rgba(255,120,80,.35)'; g.stroke(); g.lineWidth = 3.5; g.strokeStyle = '#fff'; g.stroke();
  const p = t / 1400 % 1; circ(g, x, y, r + p * 26); g.lineWidth = 3 * (1 - p); g.strokeStyle = `rgba(255,255,255,${.7 * (1 - p)})`; g.stroke();
  if (next) { const [a, b] = scr(...pxy(next)); circ(g, a, b, next.r / C.MPP * cam.z); g.setLineDash([10, 9]); g.lineDashOffset = -t / 60; g.lineWidth = 3; g.strokeStyle = '#eafff5'; g.stroke(); g.setLineDash([]); }
}
function pin(x, y, col, ch, name, o = {}) {
  const r = o.r || 17; if (o.pulse) { const p = o.t / 1100 % 1; circ(g, x, y - r * 1.5, r + p * 24); g.strokeStyle = col; g.globalAlpha = 1 - p; g.lineWidth = 4; g.stroke(); g.globalAlpha = 1; }
  g.globalAlpha = o.a || 1; circ(g, x, y, 4); g.fillStyle = '#0008'; g.fill(); g.beginPath(); g.moveTo(x, y); g.lineTo(x - r * .72, y - r * 1.02); g.arc(x, y - r * 1.55, r, 2.5, .64); g.closePath(); g.fillStyle = o.ring || '#071a1c'; g.fill(); circ(g, x, y - r * 1.55, r * .8); g.fillStyle = col; g.fill();
  g.fillStyle = '#0a2224'; g.font = `800 ${r}px Rubik,Arial`; g.textAlign = 'center'; g.textBaseline = 'middle'; g.fillText(ch, x, y - r * 1.5); if (name) label(name, x, y + 12); g.globalAlpha = 1;
}
function spawnDraw(s, t, near) { const [x, y] = scr(...C.toPx(s.lat, s.lng)), c = THEX[s.tier], b = Math.sin(t / 420 + s.pr * 9) * 3, r = near ? 20 : 15; if (x < -40 || x > W + 40 || y < -40 || y > H + 60) return; const p = (t / 1800 + s.pr) % 1; g.save(); g.translate(x, y); g.scale(1, .5); circ(g, 0, 0, 8 + p * 26); g.restore(); g.strokeStyle = c; g.globalAlpha = 1 - p; g.lineWidth = 3; g.stroke(); g.globalAlpha = 1; const Y = y - 24 + b; g.beginPath(); g.moveTo(x, Y - r); g.lineTo(x + r, Y); g.lineTo(x, Y + r); g.lineTo(x - r, Y); g.closePath(); g.fillStyle = c; g.strokeStyle = '#071a1c'; g.lineWidth = 5; g.stroke(); g.fill(); g.fillStyle = '#0a2224'; g.font = `700 ${r * 1.5}px Karantina,Rubik`; g.textAlign = 'center'; g.textBaseline = 'middle'; g.fillText(s.tier, x, Y + 1); if (near || cam.z > 1.5) label(s.st.n, x, y + 12, 700, 13, c); }
function meDraw(t) { if (!me.lat) return; const [x, y] = scr(...pxy(me)), c = COLS[me.col % 6]; if (me.acc > 6) { circ(g, x, y, me.acc / C.MPP * cam.z); g.fillStyle = '#ffffff1c'; g.fill(); } if (me.hd != null) { g.save(); g.translate(x, y); g.rotate(me.hd * Math.PI / 180); const gr = g.createRadialGradient(0, 0, 8, 0, 0, 62); gr.addColorStop(0, '#ffffffcc'); gr.addColorStop(1, '#ffffff00'); g.beginPath(); g.moveTo(0, 0); g.arc(0, 0, 62, -2.05, -1.09); g.closePath(); g.fillStyle = gr; g.fill(); g.restore(); } circ(g, x, y, 15); g.fillStyle = '#fff'; g.fill(); circ(g, x, y, 11); g.fillStyle = c; g.fill(); }
const shelDraw = q => { const [x, y] = scr(...pxy(q)); g.beginPath(); g.roundRect(x - 13, y - 13, 26, 26, 8); g.fillStyle = '#2f7bff'; g.strokeStyle = '#fff'; g.lineWidth = 3; g.stroke(); g.fill(); g.save(); g.translate(x - 9, y - 9); g.scale(.75, .75); g.lineWidth = 2.6; g.strokeStyle = '#fff'; g.stroke(new Path2D(I.shield)); g.restore(); label(q.n, x, y + 24, 700, 13); };
const RP = new Path2D(I.radio), demo = [[700, 800], [930, 770], [1240, 940], [1120, 620]];
function frame(ts) {
  requestAnimationFrame(frame); if (ts - (frame.l || 0) < 32 || pocket || arOn || S === 'lobby' || S === 'wait' && !cam.home) return; frame.l = ts; if (!W || W !== cv.clientWidth || H !== cv.clientHeight) fit(); if (!W) return; const t = now();
  const land = S === 'home' || S === 'wait';
  if (land) { cam.oy = 0; cam.x = 985 + Math.sin(ts / 9000) * 60; cam.y = 800; cam.z = Math.max(.9, W / 1000); }
  else if (S === 'play' || S === 'end') {
    cam.oy = S === 'end' ? -H * .3 : -20; const z = ctx.z || C.zoneAt(G, t), r = (S === 'end' ? G.cfg.radius : z.r) / C.MPP, c = S === 'end' ? G.cfg.center : z;
    if (cam.fit) { const [a, b] = pxy(c); if (S === 'end' || cam.fit === 2 || !me.lat || C.dist(me, z) > z.r * 2.5) { cam.x = a; cam.y = b; cam.z = Math.min(W / (2.2 * r), (S === 'end' ? H * .38 : H * .58) / (2.1 * r)); cam.follow = false; } else { cam.z = clamp(W / (2.1 * r), .7, 1.7); cam.follow = true; } cam.fit = 0; }
    if (cam.follow && me.lat) { const [a, b] = pxy(me); cam.x += (a - cam.x) * .2; cam.y += (b - cam.y) * .2; }
  } else cam.oy = -H * .14;
  g.setTransform(D, 0, 0, D, 0, 0); g.fillStyle = '#0f2b2e'; g.fillRect(0, 0, W, H); const jam = S === 'play' && !emg && (ctx.role === 'r' ? C.teamFx(ps(), st, 'h', 'jam', t) : ctx.role === 'h' && C.teamFx(ps(), st, 'r', 'rjam', t));
  if (!jam && img.complete && img.width) { const [x, y] = scr(0, 0); g.imageSmoothingQuality = 'high'; g.drawImage(img, x, y, C.MAP.W * cam.z, C.MAP.H * cam.z); }
  if (land) { zoneDraw({ ...C.toLL(985, 800), r: 150 + Math.sin(ts / 2600) * 26 }, ts); demo.forEach((d, i) => { const a = ts / 2600 + i * 1.7, [x, y] = scr(d[0] + Math.cos(a) * 60, d[1] + Math.sin(a * 1.3) * 40); circ(g, x, y, 13); g.fillStyle = '#fff'; g.fill(); circ(g, x, y, 9); g.fillStyle = i ? '#f3f957' : '#ff4a26'; g.fill(); const p = (ts / 1500 + i * .3) % 1; circ(g, x, y, 13 + p * 40); g.strokeStyle = i ? '#f3f957' : '#ff4a26'; g.globalAlpha = 1 - p; g.lineWidth = 4; g.stroke(); g.globalAlpha = 1; }); return; }
  if (S === 'edit') { const c = C.toLL(cam.x, cam.y); zoneDraw({ ...c, r: G.cfg.radius }, ts); for (const s of G.stations) { const [x, y] = scr(...pxy(s)); circ(g, x, y, s.id === sel ? 14 : 9); g.fillStyle = s.id === sel ? '#fff' : '#ffc02e'; g.strokeStyle = '#071a1c'; g.lineWidth = 4; g.stroke(); g.fill(); if (cam.z > .75 || s.id === sel) label(s.n, x, y + 20, 700, 13); } for (const q of G.shel || []) shelDraw(q); meDraw(t); return; }
  if (S === 'end') return replay(ts);
  const z = C.zoneAt(G, t); if (jam) { for (let i = 0; i < 90; i++) { g.fillStyle = `rgba(160,230,210,${Math.random() * .25})`; g.fillRect(Math.random() * W, Math.random() * H, 40 + Math.random() * 160, 2 + Math.random() * 7); } label('אין אות', W / 2, H * .45, 700, 40); return; }
  zoneDraw(z, ts, z.next); for (const s of ctx.free || []) spawnDraw(s, ts, ctx.nearest === s);
  if (C.fxOn(me, 'oracle', t)) { const f = C.zones(G).at(-1), [x, y] = scr(...pxy(f)), R = f.r / C.MPP * cam.z; circ(g, x, y, R); g.fillStyle = 'rgba(95,240,184,.3)'; g.fill(); g.lineWidth = 4; g.strokeStyle = '#5ff0b8'; g.stroke(); label('הזון האחרון', x, y, 700, 15); }
  const rq = radioAt(); if (rq && t < rq.until) { const [x, y] = scr(...pxy(rq)), b = Math.sin(ts / 300) * 3, k = ts / 1000 % 1; circ(g, x, y - 26, 20 + k * 22); g.strokeStyle = '#fff'; g.globalAlpha = 1 - k; g.lineWidth = 3; g.stroke(); g.globalAlpha = 1; g.beginPath(); g.roundRect(x - 19, y - 45 + b, 38, 38, 11); g.fillStyle = '#fff'; g.strokeStyle = '#071a1c'; g.lineWidth = 5; g.stroke(); g.fill(); g.save(); g.translate(x - 15, y - 41 + b); g.scale(1.25, 1.25); g.lineWidth = 2; g.lineCap = g.lineJoin = 'round'; g.strokeStyle = '#0a2224'; g.stroke(RP); g.restore(); label('מכשיר הקשר שלך', x, y + 12, 700, 13); }
  if (ctx.role === 'h' && C.teamFx(ps(), st, 'h', 'trail', t)) { const A = ps(); for (const p of A) { if (st[p.id]?.role !== 'r' || C.hiddenR(A, st, p, t)) continue; for (const q of trail[p.id] || []) { const age = t - q[0]; if (age > 75000 || age < 12000 || q[3] !== 'r') continue; const [x, y] = scr(...C.toPx(q[1], q[2])); circ(g, x, y, 6); g.globalAlpha = 1 - age / 90000; g.fillStyle = COLS[p.col % 6] || COLS[0]; g.strokeStyle = '#071a1c'; g.lineWidth = 4; g.stroke(); g.fill(); } } g.globalAlpha = 1; }
  for (const q of G.shel || []) shelDraw(q);
  if (emg && emg.why !== 3) { const [x, y] = scr(...pxy(sosPos(emg))), k = ts / 900 % 1; if (me.lat) { const [a, b] = scr(...pxy(me)); g.beginPath(); g.moveTo(a, b); g.lineTo(x, y); g.setLineDash([12, 9]); g.lineDashOffset = -ts / 30; g.lineWidth = 5; g.strokeStyle = '#fff'; g.stroke(); g.setLineDash([]); } for (const q of [k, (k + .5) % 1]) { circ(g, x, y, 14 + q * 60); g.strokeStyle = '#ff4a26'; g.globalAlpha = 1 - q; g.lineWidth = 6; g.stroke(); } g.globalAlpha = 1; circ(g, x, y, 15); g.fillStyle = '#ff4a26'; g.strokeStyle = '#fff'; g.lineWidth = 5; g.stroke(); g.fill(); label('חירום', x, y - 34, 800, 20); }
  const all = ps(), self = all.find(p => p.id === me.id);
  for (const p of all) { if (p.id === me.id) continue; const s = emg && p.lat && fresh(p) && st[p.id] ? { lat: p.lat, lng: p.lng, why: 'team' } : C.seen(G, all, st, self, p, t, snaps); if (!s) { p._x = null; continue; } let [a, b] = pxy(s); const q = P.get(p.id); if (q._x != null && Math.hypot(a - q._x, b - q._y) < 160) { a = q._x + (a - q._x) * .18; b = q._y + (b - q._y) * .18; } q._x = a; q._y = b; const [x, y] = scr(a, b), team = s.why === 'team'; pin(x, y, COLS[p.col % 6] || COLS[0], (p.name || '?')[0], p.name + (s.why === 'snap' ? ' (היה פה)' : !fresh(p) ? ` (לפני ${Math.max(1, Math.round((Date.now() - (p._at || 0)) / 60000))} דק׳)` : ''), { ring: st[p.id].role === 'h' ? '#ff4a26' : '#f3f957', pulse: !team && s.why !== 'snap', t: ts, a: s.why === 'snap' || !fresh(p) ? .65 : 1, r: team ? 15 : 20 }); const q2 = bubbles[p.id]; if (q2 && Date.now() - q2.t < 12000) label(MSG[q2.n][1], x, y - 54, 800, 16, '#5ff0b8'); else if (talkers[p.id] > Date.now()) { const k = ts / 700 % 1; circ(g, x, y - 23, 18 + k * 20); g.strokeStyle = '#5ff0b8'; g.globalAlpha = 1 - k; g.lineWidth = 4; g.stroke(); g.globalAlpha = 1; } }
  meDraw(t);
}
function replay(ts) {
  const T = C.times(G), t0 = T.h0, t1 = Math.max(over.at, t0 + 1000), u = clamp((Date.now() - over.t - 600) / 14000 % 1.25, 0, 1), t = t0 + (t1 - t0) * u; zoneDraw(C.zoneAt(G, t), ts);
  for (const id in trail) { const p = P.get(id), a = trail[id].filter(q => q[0] <= t); if (!p || !a.length) continue; const c = COLS[p.col % 6] || COLS[0]; g.lineWidth = 4; g.lineJoin = g.lineCap = 'round'; g.strokeStyle = c; g.globalAlpha = .8; g.beginPath(); a.forEach((q, i) => { const s = scr(...C.toPx(q[1], q[2])); i ? g.lineTo(...s) : g.moveTo(...s); }); g.stroke(); g.globalAlpha = 1; const l = a.at(-1), s = st[id]; pin(...scr(...C.toPx(l[1], l[2])), c, (p.name || '?')[0], p.name, { ring: l[3] === 'h' ? '#ff4a26' : l[3] === 'x' ? '#567' : '#f3f957', r: 14 }); if (s?.at && s.at <= t) { const q = trail[id].find(q => q[0] >= s.at) || l, [x, y] = scr(...C.toPx(q[1], q[2])); g.strokeStyle = '#fff'; g.lineWidth = 5; g.beginPath(); g.moveTo(x - 8, y - 8); g.lineTo(x + 8, y + 8); g.moveTo(x + 8, y - 8); g.lineTo(x - 8, y + 8); g.stroke(); } }
  label(mmss(t - t0), W / 2, 34 + 8, 700, 30);
}
function drawPrev(c) { const x = c.getContext('2d'), go = () => { const [a, b] = pxy(G.cfg.center), r = G.cfg.radius / C.MPP, k = c.height / (2.25 * r); x.drawImage(img, c.width / 2 - a * k, c.height / 2 - b * k, C.MAP.W * k, C.MAP.H * k); circ(x, c.width / 2, c.height / 2, r * k); x.lineWidth = 6; x.strokeStyle = '#fff'; x.stroke(); for (const s of G.stations) { const [p, q] = pxy(s); circ(x, c.width / 2 + (p - a) * k, c.height / 2 + (q - b) * k, 7); x.fillStyle = '#ffc02e'; x.fill(); } }; img.complete && img.width ? go() : img.addEventListener('load', () => c.isConnected && go(), { once: true }); }
const pts = new Map(); let moved = 0, pinch = 0;
cv.addEventListener('pointerdown', e => { cv.setPointerCapture(e.pointerId); pts.set(e.pointerId, [e.clientX, e.clientY]); if (pts.size === 1) moved = 0; pinch = 0; });
cv.addEventListener('pointermove', e => { const p = pts.get(e.pointerId); if (!p) return; const dx = e.clientX - p[0], dy = e.clientY - p[1]; if (pts.size === 1) { moved += Math.hypot(dx, dy); if (moved > 8) { cam.follow = false; cam.x = clamp(cam.x - dx / cam.z, 0, C.MAP.W); cam.y = clamp(cam.y - dy / cam.z, 0, C.MAP.H); } } p[0] = e.clientX; p[1] = e.clientY; if (pts.size === 2) { moved = 99; const [a, b] = [...pts.values()], d = Math.hypot(a[0] - b[0], a[1] - b[1]); if (pinch) cam.z = clamp(cam.z * d / pinch, .25, 5); pinch = d; } });
const endP = e => { if (pts.delete(e.pointerId) && !pts.size && moved < 9 && e.type === 'pointerup') tap(e.clientX, e.clientY); pinch = 0; }; cv.addEventListener('pointerup', endP); cv.addEventListener('pointercancel', endP);
cv.addEventListener('wheel', e => { cam.z = clamp(cam.z * (e.deltaY < 0 ? 1.12 : .89), .25, 5); }, { passive: true });
function tap(x, y) { const X = (x - W / 2) / cam.z + cam.x, Y = (y - H / 2 - (cam.oy || 0)) / cam.z + cam.y; if (S === 'edit') { const q = (G.shel || []).find(q => { const [a, b] = pxy(q); return Math.hypot(a - X, b - Y) * cam.z < 24; }); if (q) return openSheet(`<h2>${esc(q.n)}</h2><button class="btn hot" data-a="delshel" data-v="${esc(q.id)}">מחק מרחב מוגן</button><button class="btn w" data-a="closesheet">סגור</button>`); const s = G.stations.map(s => [Math.hypot(...pxy(s).map((v, i) => v - [X, Y][i])) * cam.z, s]).sort((a, b) => a[0] - b[0])[0]; sel = s && s[0] < 30 ? s[1].id : null; edit(); } else if (S === 'play' && sim) simT = C.toLL(X, Y); }

/* ---------- actions ---------- */
const CODE = 'ABCDEFGHJKMNPQRSTUVWXYZ23456789', newCode = () => Array.from(crypto.getRandomValues(new Uint8Array(8)), b => CODE[b % CODE.length]).join('');
const needName = () => { if (me.name.trim()) return true; toast('תכתוב קודם שם'); $('#nm')?.focus(); return false; };
const copy = async () => { try { await navigator.clipboard.writeText(url()); toast('הקישור הועתק'); } catch { toast('הקוד: ' + code); } };
const moveSt = q => { setG(x => { x.stations = x.stations.map(s => s.id === sel ? { ...s, lat: q.lat, lng: q.lng } : s); }); store.set('stations', G.stations); sel = null; edit(); };
const A = {
  col: v => { me.col = +v; store.set('col', me.col); render(); }, create: () => { if (needName()) { store.set('name', me.name); enter(newCode(), true); } },
  join: () => { const c = ($('#cd').value || '').toUpperCase().replace(/[^A-Z0-9]/g, ''); if (!needName()) return; if (c.length !== 8) return toast('בקוד יש 8 אותיות ומספרים'); store.set('name', me.name); enter(c); },
  practice, prep, leave, lang: () => { setLang(isEn() ? 'he' : 'en'); closeSheet(); if (S === 'play') { drawHud(); } else render(); }, share: async () => { const d = { title: L('מצוד C1'), text: L(`בוא למצוד ב-C1. קוד: ${code}`), url: url() }; if (navigator.share) { try { await navigator.share(d); return; } catch (e) { if (e.name === 'AbortError') return; } } copy(); },
  force: v => setG(x => { const f = x.cfg.force ||= {}; f[v] = { undefined: 'h', h: 'r' }[f[v]]; if (!f[v]) delete f[v]; const n = Object.values(f).filter(a => a === 'h').length; if (n > x.cfg.hunters) x.cfg.hunters = n; }),
  hunt: v => setG(x => { const n = ps().filter(fresh).length; x.cfg.hunters = clamp(clamp(x.cfg.hunters, 1, Math.max(1, n - 1)) + +v, 1, Math.max(1, n - 1)); }), mode: v => setG(x => { const m = MODES[v]; Object.assign(x.cfg, { interval: m[0], shrinks: m[1], hide: m[2] }); }),
  set: (v, el) => setG(x => { x.cfg[el.dataset.k] = isNaN(v) ? v : +v; }), tog: v => setG(x => { x.cfg[v] = !x.cfg[v]; }), takehost: () => setG(x => { x.host = me.id; }),
  start: () => openSheet('<h2>לפני שיוצאים</h2><ol class="steps"><li>בדקתם עכשיו שפיקוד העורף מתיר להיות בחוץ באזור שלכם.</li><li>היישומון של פיקוד העורף פעיל ועם צליל. המשחק לא מזהה אזעקות לבד.</li><li>כל אחד יודע לאיזה בניין הוא רץ אם יש אזעקה. יש לכם בערך דקה.</li></ol><button class="btn run big" data-a="startok">הכול נבדק ומותר</button><button class="btn" style="background:#1a4649" data-a="closesheet">לא, לא משחקים היום</button>'),
  startok: () => { closeSheet(); const miss = ps().filter(p => fresh(p) && !offl(p) && p.ok?.g !== 1).map(p => p.name); if (miss.length && !start.w) { start.w = 1; setTimeout(() => start.w = 0, 6000); return toast(`אין מיקום אצל: ${miss.join(', ')}. לחיצה נוספת מתחילה בכל זאת`, 'h', 5500); } start(); },
  edit: () => { S = 'edit'; sel = null; fit(); const [a, b] = pxy(G.cfg.center); cam.x = a; cam.y = b; cam.z = innerWidth / (2.3 * G.cfg.radius / C.MPP); cam.follow = false; render(); },
  editok: () => { const c = C.toLL(cam.x, cam.y); S = 'lobby'; hud.hidden = true; hud.innerHTML = ''; setG(x => { x.cfg.center = c; }); store.set('cfg', { ...G.cfg, force: {} }); }, streset: () => { setG(x => { x.stations = C.STATIONS; x.cfg.center = C.DEF.center; x.cfg.radius = C.DEF.radius; }); store.set('stations', null); A.edit(); },
  sthere: () => { toast('בודק איפה אתה…'); navigator.geolocation?.getCurrentPosition(p => { if (sel) { moveSt({ lat: p.coords.latitude, lng: p.coords.longitude }); toast('התחנה הוזזה'); } }, () => toast('לא הצלחתי לקבל מיקום', 'h'), { enableHighAccuracy: true, maximumAge: 3000, timeout: 15000 }); }, stcenter: () => moveSt(C.toLL(cam.x, cam.y)), stdel: () => { setG(x => { x.stations = x.stations.filter(s => s.id !== sel); }); store.set('stations', G.stations); sel = null; edit(); }, stoff: () => { sel = null; edit(); },
  closefull: closeFull, closesheet: closeSheet, follow: () => { cam.follow = true; cam.z = Math.max(cam.z, 1.3); }, fit: () => { cam.fit = 2; }, pocket: openPocket, menu,
  near: () => { if (emg) return toast('המשחק עצור בגלל חירום'); if (ctx.near) openTask(ctx.near); else if (ctx.nearest) { cam.follow = false;[cam.x, cam.y] = C.toPx(ctx.nearest.lat, ctx.nearest.lng); } },
  sos: () => { if (emg) A.sosopen(); else sosSheet(); }, sospick: (v, el) => { pick[el.dataset.k] = el.dataset.k === 'why' ? +v : v; sosSheet(); }, siren, sosopen: () => { if (emg) { emg.why === 3 ? sirenCard() : sosCard(); sosTick(); } }, sosack: () => { me.ack = emg?.id || ''; push(); sosTick(); }, sosmap: () => { closeFull(); if (!emg) return; const q = pxy(sosPos(emg)), m = me.lat ? pxy(me) : q; cam.follow = false; cam.x = (q[0] + m[0]) / 2; cam.y = (q[1] + m[1]) / 2; cam.z = clamp(Math.min(W / (Math.abs(q[0] - m[0]) + 160), H * .5 / (Math.abs(q[1] - m[1]) + 160)), .4, 2); },
  replay: replay2, quick: quickSheet, sendq: v => sendQuick(+v),
  radio: () => { const q = radioAt(); if (!q) return; if (me.lat && C.dist(me, q) < reach()) { me.radio = now(); SND.good(); push(); save(); toast('מכשיר הקשר אצלך. לחץ והחזק כדי לדבר עם הראנרים', 'r', 5000); tick(); } else { cam.follow = false;[cam.x, cam.y] = pxy(q); } },
  addshel: () => openSheet('<h2>מרחב מוגן</h2><p>רק מקום שבדקתם: ממ״ד של חבר, מקלט או חדר מדרגות שבטוח פתוח.</p><input class="in" id="shn" maxlength="24" placeholder="למשל: הבניין של רועי" autocomplete="off" aria-label="שם המקום"><button class="btn run" data-a="saveshel">שמור</button><button class="btn" style="background:#1a4649" data-a="closesheet">ביטול</button>'),
  saveshel: () => { const n = $('#shn').value.trim(); if (!n) return; const q = C.toLL(cam.x, cam.y); closeSheet(); setG(x => { (x.shel ||= []).push({ id: rid(), n, lat: q.lat, lng: q.lng }); }); store.set('shel', G.shel); }, delshel: v => { closeSheet(); setG(x => { x.shel = x.shel.filter(q => q.id !== v); }); store.set('shel', G.shel); },
  addextra: () => openSheet('<h2>שחקן בלי אינטרנט</h2><p>הטלפון שלו צריך לפתוח את האתר פעם אחת עם אינטרנט, למשל דרך נקודה חמה שלך. אחרי שמתחילים הוא לוחץ "אין לי אינטרנט" וסורק QR מהמסך שלך.</p><input class="in" id="xn" maxlength="12" placeholder="איך קוראים לו?" autocomplete="off" aria-label="שם השחקן"><button class="btn run" data-a="saveextra">הוסף</button><button class="btn" style="background:#1a4649" data-a="closesheet">ביטול</button>'),
  saveextra: () => { const n = $('#xn').value.trim().slice(0, 12); if (!n) return; const used = [...P.values()].map(p => p.col), c = COLS.findIndex((_, i) => !used.includes(i)); closeSheet(); setG(x => { (x.extra ||= []).push({ id: rid(), name: n, col: Math.max(0, c) }); }); },
  rmextra: v => { P.delete(v); setG(x => { x.extra = x.extra.filter(e => e.id !== v); delete x.cfg.force?.[v]; }); }, sync: syncSheet, scan: scanNow, iam: v => joinAs(v),
  stopscan: () => scanOff?.(), tag: tagSheet, dotag: v => { if (emg) return toast('המשחק עצור בגלל חירום'); const t = { id: rid(), target: v, t: now() }; if (ctx.out > 0) return toast('אי אפשר לתפוס מחוץ לזון'); me.tags.push(t); closeSheet(); push(); save(); tick(); if (!sim && (!links || !fresh(P.get(v) || {}))) toast(`אין חיבור ביניכם: תגיד ל${P.get(v)?.name} ללחוץ "נתפסתי"`, '', 7000); },
  untag: v => { const t = me.tags.find(t => t.id === v); if (t) t.un = 1; closeSheet(); push(); save(); toast('בוטל'); }, accept: () => { closeFull(); if (G.cfg.catch === 'infect') { inv = []; SND.siren(); toast('עכשיו אתה צד אותם', 'h'); } }, deny: v => { me.rej.push(v); closeFull(); push(); save(); toast('ההנטר קיבל הודעה. תמשיך לרוץ', 'r'); },
  selfcatch: () => openSheet(`<h2>מי תפס אותך?</h2><p class="dim">רק אם הוא נגע בך ולא סימן בעצמו.</p><div class="who">${others().filter(p => st[p.id]?.role === 'h').map(p => `<button class="btn" data-a="selfok" data-v="${esc(p.id)}"><span class="av" style="--c:${COLS[p.col % 6] || COLS[0]}">${esc((p.name || '?')[0])}</span>${esc(p.name)}</button>`).join('')}</div><button class="btn w" data-a="closesheet">אף אחד, אני עדיין רץ</button>`), selfok: v => { if (emg) return toast('המשחק עצור בגלל חירום'); me.self = now(); me.selfBy = v || ''; inv = []; closeSheet(); push(); save(); tick(); },
  power: v => powerSheet(+v), usepower: v => usePower(+v), quittask: quitTask, openar: openAR, grant, late: (v, el) => { setG(x => { x.roles[v] = el.dataset.k; }); closeSheet(); },
  stop: () => { if (emg) endSOS(); finish({ win: 'r', at: now(), stop: 1 }); }, again: () => { setG(x => { x.host = me.id; x.phase = 'lobby'; x.over = null; }); S = 'lobby'; closeAll(); over = null; render(); }
};
document.addEventListener('click', e => { const b = e.target.closest('[data-a]'); if (!b || b.disabled || !A[b.dataset.a]) { if (e.target === sheet && !task) closeSheet(); return; } audio(); A[b.dataset.a](b.dataset.v, b); });
document.addEventListener('input', e => {
  const t = e.target; if (t.id === 'nm') { me.name = t.value.trim().slice(0, 12); store.set('name', me.name); } else if (t.id === 'cd') draft = t.value = t.value.toUpperCase(); else if (t.id === 'er') { G.cfg.radius = +t.value; $('#ev').textContent = t.value + ' מ׳'; cam.z = Math.min(cam.z, innerWidth / (2.1 * G.cfg.radius / C.MPP)); }
  else if (t.dataset.k) { G.cfg[t.dataset.k] = +t.value; $('#v_' + t.dataset.k).textContent = t.dataset.k === 'shrinks' ? t.value : SEC(+t.value); }
});
document.addEventListener('change', e => { if (e.target.type === 'range') { e.target.blur(); setG(() => { }); if (S === 'lobby') render(); } });
document.addEventListener('keydown', e => { if (e.key === 'Enter' && e.target.id === 'cd') A.join(); });
let holdT; const unhold = () => { clearTimeout(holdT); document.querySelector('.hold.p')?.classList.remove('p'); };
document.addEventListener('pointerdown', e => { const h = e.target.closest?.('[data-hold]'); if (h) { h.classList.add('p'); holdT = setTimeout({ done: wonTask, sos: sendSOS, sosend: endSOS, sirenend: sirenEnd }[h.dataset.hold], 720); } else if (e.target.closest?.('[data-ptt]')) pttDown(); else if (pocket) holdT = setTimeout(() => { buzz(60); closeFull(); }, 1300); });
for (const k of ['pointerup', 'pointercancel']) document.addEventListener(k, e => { unhold(); pttRelease(); }); document.addEventListener('contextmenu', e => { if (e.target.id !== 'nm' && e.target.id !== 'cd') e.preventDefault(); });
addEventListener('beforeunload', save);

setInterval(() => tick(), 250);
setInterval(() => { if (!net || sim) return; push(); if (host() && (push.n = (push.n || 0) + 1) % 3 === 0) pushG(); save(); if (S === 'lobby') { if (host() && links) { const gone = [...P.values()].filter(p => p.id !== me.id && p._at && !fresh(p)); if (gone.length) setG(x => { for (const p of gone) (x.extra ||= []).push({ id: p.id, name: p.name, col: p.col }); }); } const k = ps().filter(fresh).map(p => p.id + !!offl(p)).join() + links + (Date.now() - lostAt > 4000); if (k !== push.k) { push.k = k; render(); } } }, 1500);
setInterval(gossip, 20000);
const showSaved = () => { const o = document.querySelector('.home .osm'); if (o) { o.textContent = saveMsg; o.classList.toggle('y', saved); } }, noSave = () => { if (saved) return; saveMsg = 'לא נשמר בטלפון. בלי אינטרנט אל תסגור ואל תרענן את הדף'; import('./ar.js').catch(() => { }); showSaved(); };
if (navigator.serviceWorker) navigator.serviceWorker.register('sw.js').then(r => { const w = r.installing; w?.addEventListener('statechange', () => { if (w.state === 'redundant' && !r.active) noSave(); }); return navigator.serviceWorker.ready; }).then(() => { saved = true; saveMsg = 'המשחק שמור בטלפון ונפתח גם בלי אינטרנט'; navigator.storage?.persist?.(); showSaved(); }).catch(noSave); else noSave();
requestAnimationFrame(frame); render();
const inC = location.hash.slice(1).toUpperCase(); if (/^[A-Z0-9]{8}$/.test(inC)) { draft = inC; if (store.get('code') === inC && me.name) enter(inC); else render(); }
if (document.fonts) document.fonts.load('700 20px Karantina').catch(() => { });
if (['localhost', '127.0.0.1'].includes(location.hostname)) window.__mz = { L, V, get rx() { return lastRx; }, bubbles, get mic() { return [mic && 'on', locked]; }, get s() { return { snaps, S, G, me, st, ctx, inv, task, cam, P, over, links }; }, C, A, gotQR, packQR, bigQR, hasRadio: () => hasRadio(), talkers, inv: k => inv.push({ k, id: rid() }), set sim(v) { sim = v; } };
