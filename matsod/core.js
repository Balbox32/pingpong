// Pure game rules: everything is derived from the shared docs and the clock,
// so every phone reaches the same answer without a server.
export const MAP = { W: 2740, H: 2010, ox: 40132527, oy: 27115432, N: 256 * 2 ** 18 };
const R = 6371008.8, rad = Math.PI / 180;
export const toPx = (lat, lng) => {
  const s = Math.sin(lat * rad);
  return [(lng + 180) / 360 * MAP.N - MAP.ox, (.5 - Math.log((1 + s) / (1 - s)) / (4 * Math.PI)) * MAP.N - MAP.oy];
};
export const toLL = (x, y) => {
  const n = Math.PI - 2 * Math.PI * (y + MAP.oy) / MAP.N;
  return { lat: Math.atan(Math.sinh(n)) / rad, lng: (x + MAP.ox) / MAP.N * 360 - 180 };
};
export const MPP = 2 * Math.PI * R * Math.cos(32.6167 * rad) / MAP.N; // metres per map pixel
export const dist = (a, b) => {
  const x = (b.lng - a.lng) * rad * Math.cos((a.lat + b.lat) / 2 * rad), y = (b.lat - a.lat) * rad;
  return Math.hypot(x, y) * R;
};
export const bearing = (a, b) => (Math.atan2((b.lng - a.lng) * Math.cos(a.lat * rad), b.lat - a.lat) / rad + 360) % 360;
export const move = (p, brg, m) => ({
  lat: p.lat + m * Math.cos(brg * rad) / R / rad,
  lng: p.lng + m * Math.sin(brg * rad) / R / rad / Math.cos(p.lat * rad)
});
export const hash = s => { let h = 2166136261; for (const c of String(s)) { h ^= c.charCodeAt(0); h = Math.imul(h, 16777619); } return h >>> 0; };
export const rng = seed => { let a = hash(seed); return () => { a = a + 0x6D2B79F5 | 0; let t = Math.imul(a ^ a >>> 15, 1 | a); t = t + Math.imul(t ^ t >>> 7, 61 | t) ^ t; return ((t ^ t >>> 14) >>> 0) / 4294967296; }; };
const pick = (r, a) => a[Math.floor(r() * a.length)];

// Positions read off OpenStreetMap and satellite imagery, in map pixels.
export const STATIONS = [
  ['pitch', 'מיני-פיץ׳', 'pitch', 672, 726],
  ['fork', 'הפיצול המערבי', 'path', 641, 772],
  ['junc', 'רחבת המיני-פיץ׳', 'plaza', 740, 747],
  ['padW', 'המתקנים הוורודים, מערב', 'pads', 849, 760],
  ['play1', 'גן השעשועים העגול', 'play', 984, 832],
  ['padM', 'המתקנים הוורודים, אמצע', 'pads', 1084, 842],
  ['round', 'הכיכר העגולה', 'plaza', 1151, 912],
  ['court', 'המגרש הכחול', 'court', 1230, 936],
  ['padE', 'המתקנים הוורודים, מזרח', 'pads', 1280, 912],
  ['skate', 'סקייטפארק', 'skate', 1305, 966],
  ['play2', 'גן השעשועים המזרחי', 'play', 1389, 974],
  ['bus1', 'תחנת אשל/דובדבן', 'bus', 490, 648],
  ['bus2', 'תחנת החורש/החמניה', 'bus', 618, 584],
  ['bus3', 'תחנת החורש/אדר', 'bus', 1076, 744],
  ['bus4', 'תחנת מורנו/החורש', 'bus', 1606, 838]
].map(([id, n, k, x, y]) => ({ id, n, k, ...toLL(x, y) }));

export const DEF = {
  hunters: 1, interval: 450, shrinks: 4, hide: 120, radius: 310, center: toLL(985, 770),
  catch: 'infect', pu: 2, ar: true, ping: false, pulse: true, deadly: false, last: true, chaos: false, radio: true
};

// Task modes: do = honour system with a minimum time, jump/spin/still = measured by the phone.
export const TASKS = {
  pitch: [[1, 'do', 5, 'תיגע בקורה של אחד השערים'], [1, 'jump', 10, '10 קפיצות על נקודת האמצע'], [2, 'do', 12, 'רוץ משער לשער ותיגע בשניהם'], [3, 'do', 25, 'הלוך-חזור בין השערים, פעמיים']],
  play: [[1, 'do', 6, 'תרד במגלשה פעם אחת'], [2, 'do', 12, 'תעלה לראש המגלשה, תספור עד 5 ותרד'], [2, 'do', 12, 'תיגע ב-4 מתקנים שונים'], [3, 'do', 25, 'שתי ירידות במגלשה ואז 10 קפיצות'], [3, 'still', 25, 'תעמוד באמצע הגן בלי לזוז']],
  pads: [[1, 'do', 6, 'תיתלה על מתקן ל-5 שניות'], [2, 'do', 14, 'תעבור מתקן אחד מההתחלה עד הסוף'], [2, 'jump', 20, '20 קפיצות על המשטח הוורוד'], [3, 'do', 25, '10 שניות תלייה ואז 10 סקוואטים']],
  skate: [[1, 'do', 6, 'תחצה את הסקייטפארק ברגל, מצד לצד'], [2, 'do', 12, 'תיגע ב-3 אלמנטים שונים'], [3, 'do', 25, 'תקיף את כל הסקייטפארק פעמיים']],
  plaza: [[1, 'spin', 3, '3 סיבובים במקום עם הטלפון ביד'], [2, 'do', 12, 'תקיף את כל הרחבה פעם אחת בריצה'], [3, 'still', 30, 'תעמוד במרכז הרחבה בלי לזוז']],
  court: [[1, 'do', 6, 'תקפוץ על רגל אחת לאורך המגרש'], [2, 'jump', 20, '20 קפיצות באמצע המגרש'], [3, 'do', 25, 'תרוץ סביב כל הקווים של המגרש פעמיים']],
  path: [[1, 'jump', 8, '8 קפיצות במקום'], [1, 'do', 6, 'תיגע ב-3 עצים שונים'], [2, 'do', 14, '10 סקוואטים'], [3, 'still', 25, 'תהיה פסל: בלי לזוז בכלל']],
  bus: [[1, 'do', 8, 'תשב על הספסל ותספור עד 8'], [2, 'still', 15, 'תשב בתחנה בלי לזוז'], [3, 'still', 30, 'תחכה לאוטובוס: בלי לזוז בכלל']]
};

// dur in seconds; who = h / r
export const POWERS = {
  hcompass: { n: 'חוש ציד', d: 'חץ ומרחק אל הראנר הכי קרוב', dur: 30, tier: 1, who: 'h', i: 'compass' },
  snap: { n: 'צילום לוויין', d: 'תמונה אחת של איפה כל הראנרים עכשיו', dur: 25, tier: 1, who: 'h', i: 'snap' },
  jam: { n: 'שיבוש', d: 'המפה של כל הראנרים נעלמת', dur: 40, tier: 2, who: 'h', i: 'jam' },
  beeper: { n: 'גלאי', d: 'מצפצף מהר יותר ככל שראנר קרוב יותר', dur: 60, tier: 1, who: 'h', i: 'wave' },
  silence: { n: 'חסימת קשר', d: 'הקשר של הראנרים מת לזמן קצר', dur: 60, tier: 1, who: 'h', i: 'mute' },
  lock: { n: 'נעילה', d: 'הראנרים לא יכולים להפעיל פאוור-אפים', dur: 50, tier: 2, who: 'h', i: 'lock' },
  trail: { n: 'עקבות', d: 'רואים איפה כל ראנר עבר בדקה האחרונה', dur: 35, tier: 2, who: 'h', i: 'steps' },
  tap: { n: 'האזנת סתר', d: 'שומעים את מכשירי הקשר של הראנרים, והם לא יודעים', dur: 75, tier: 2, who: 'h', i: 'ear' },
  tracker: { n: 'גשש', d: 'עוקב אחרי הראנר הכי קרוב', dur: 45, tier: 2, who: 'h', i: 'target' },
  heagle: { n: 'עין הנץ', d: 'כל הראנרים חיים על המפה', dur: 30, tier: 3, who: 'h', i: 'eye' },
  peek: { n: 'הצצה', d: 'תמונה אחת של איפה כל ההנטרים עכשיו', dur: 25, tier: 1, who: 'r', i: 'snap' },
  rjam: { n: 'החשכה', d: 'המפה של כל ההנטרים נעלמת', dur: 30, tier: 2, who: 'r', i: 'jam' },
  mirror: { n: 'מראה', d: 'בכל פעם שההנטרים חושפים אתכם, גם אתם רואים אותם', dur: 180, tier: 2, who: 'r', i: 'mirror' },
  smoke: { n: 'מסך עשן', d: 'אי אפשר לחשוף אף ראנר על המפה', dur: 45, tier: 3, who: 'r', i: 'smoke' },
  free: { n: 'שחרור', d: 'הראנר האחרון שנתפס חוזר להיות ראנר', dur: 5, tier: 3, who: 'r', i: 'key' },
  rcompass: { n: 'חוש סכנה', d: 'חץ ומרחק אל ההנטר הכי קרוב', dur: 45, tier: 1, who: 'r', i: 'compass' },
  ghost: { n: 'הסוואה', d: 'אי אפשר לחשוף אותך על המפה', dur: 90, tier: 2, who: 'r', i: 'ghost' },
  decoy: { n: 'פיתיון', d: 'כשחושפים אותך, הנקודה שלך במקום אחר', dur: 120, tier: 2, who: 'r', i: 'decoy' },
  reagle: { n: 'עין הנץ', d: 'כל ההנטרים חיים על המפה', dur: 30, tier: 3, who: 'r', i: 'eye' },
  shield: { n: 'מגן', d: 'התפיסה הבאה לא נחשבת, ויש לך 15 שניות לברוח', dur: 120, tier: 3, who: 'r', i: 'shield', local: 1 },
  oracle: { n: 'נבואה', d: 'רואים על המפה איפה יהיה הזון האחרון', dur: 60, tier: 1, who: 'b', i: 'star', local: 1 },
  pass: { n: 'חסינות מהזון', d: 'מותר לך להיות מחוץ לזון בלי להיחשף', dur: 75, tier: 2, who: 'b', i: 'pass', local: 1 },
  freeze: { n: 'הקפאה', d: 'כל ההנטרים חייבים לעמוד במקום', dur: 15, tier: 3, who: 'r', i: 'freeze' }
};
// A phone with no internet only gets power-ups that work on that phone alone.
export const powerFor = (sp, role, chaos, offline, radios = true) => {
  const mine = Object.keys(POWERS).filter(k => (POWERS[k].who === role || POWERS[k].who === 'b') && (radios || k !== 'tap' && k !== 'silence'));
  let all = mine.filter(k => chaos || POWERS[k].tier === sp.tier);
  if (offline) { all = all.filter(k => POWERS[k].local); if (!all.length) all = mine.filter(k => POWERS[k].local); }
  return all[Math.floor(sp.pr * all.length)];
};

export const times = G => {
  const c = G.cfg, h0 = G.t0 + (G.pz || 0) + c.hide * 1000, iv = c.interval * 1000;
  return { h0, iv, sd: Math.min(60000, iv * .25), end: h0 + (c.shrinks + 1) * iv };
};
const zc = new Map();
export function zones(G) {
  const c = G.cfg, key = [G.seed, c.radius, c.shrinks, c.center.lat, c.center.lng, G.stations.length].join();
  if (zc.has(key)) return zc.get(key);
  const r = rng(G.seed + 'z'), rf = Math.max(35, c.radius * .11), n = c.shrinks;
  const ok = G.stations.filter(s => s.k !== 'bus' && dist(s, c.center) < c.radius - rf);
  const fin = ok.length ? pick(r, ok) : c.center;
  const out = [{ lat: c.center.lat, lng: c.center.lng, r: c.radius }];
  for (let k = 1; k <= n; k++) {
    const p = out[k - 1], rk = c.radius * (rf / c.radius) ** (k / n); let best = null;
    if (k === n) best = fin; else for (let i = 0; i < 200 && !best; i++) {
      const q = move(p, r() * 360, Math.sqrt(r()) * (p.r - rk));
      if (dist(q, fin) <= rk - rf) best = q;
    }
    if (!best) { const need = Math.max(0, dist(p, fin) - (rk - rf)); best = move(p, bearing(p, fin), Math.min(need, p.r - rk)); }
    out.push({ lat: best.lat, lng: best.lng, r: rk });
  }
  zc.set(key, out); return out;
}
export function zoneAt(G, now) {
  const T = times(G), Z = zones(G), n = G.cfg.shrinks;
  const k = Math.max(0, Math.min(n, Math.floor((now - T.h0) / T.iv)));
  const st = T.h0 + k * T.iv; let z = Z[k], shrinking = false;
  if (k > 0 && now < st + T.sd) {
    const p = (now - st) / T.sd, a = Z[k - 1]; shrinking = true;
    z = { lat: a.lat + (z.lat - a.lat) * p, lng: a.lng + (z.lng - a.lng) * p, r: a.r + (z.r - a.r) * p };
  }
  return { ...z, k, shrinking, next: shrinking ? Z[k] : Z[k + 1] || null, nextAt: k < n ? T.h0 + (k + 1) * T.iv : T.end, last: k >= n, doneAt: st + T.sd };
}
const sc = new Map();
export function spawns(G, now) {
  const c = G.cfg; if (!c.pu) return [];
  const T = times(G), half = T.iv / 2, w = now < T.h0 ? 0 : Math.floor((now - T.h0) / half);
  const key = G.seed + w + c.pu + G.stations.map(s => s.lat).join(); if (sc.has(key)) return sc.get(key);
  const r = rng(G.seed + 'w' + w), z = zoneAt(G, Math.max(now, T.h0 + (w + .9) * half));
  const inz = G.stations.filter(s => dist(s, z) < z.r - 4).map(s => [r(), s]).sort((a, b) => a[0] - b[0]).map(a => a[1]);
  const want = [0, 3, 5, 9][c.pu], got = [];
  for (const gap of [45, 20, 0]) for (const s of inz) if (got.length < want && !got.includes(s) && got.every(g => dist(g, s) >= gap)) got.push(s);
  const out = got.map(s => {
    const x = r(), tier = x < .42 ? 1 : x < .77 ? 2 : 3, t = pick(r, TASKS[s.k].filter(t => t[0] === tier));
    return { id: w + '-' + s.id, st: s, lat: s.lat, lng: s.lng, tier, mode: t[1], n: t[2], txt: t[3], pr: r(), pdir: r() };
  });
  sc.set(key, out); return out;
}
// Spots on the park's lawns and paths (no roads, no yards), where radios are dropped.
const PARK = '1354,952 1272,922 1392,1002 871,785 783,741 1077,897 657,876 931,785 1406,966 579,765 898,838 799,781 1129,877 620,722 1219,914 1155,924 1072,848 663,785 1317,934 821,811 675,842 615,830 1028,854 835,760 590,687 947,832 1447,963 734,785 747,734 589,806 587,877 628,767 1163,889 584,724 1034,817 685,757 1249,950 1293,963 1188,933 959,865 770,803 975,802 1324,984 1002,876 1252,892 1358,992 864,833 624,865 569,836 1116,915 699,791 641,689 1036,890 647,817 1386,933 1115,845 1429,992 1199,886 654,743 719,754 720,713 900,804'.split(' ').map(p => toLL(...p.split(',').map(Number)));
// Every runner's radio is dropped near the place where that runner started, until the zone closes for the first time.
// Runners share one shuffled list and take turns in it, so two phones never pick the same spot, even offline.
export function radioSpot(G, id, me, old = []) {
  const R = Object.keys(G.roles).filter(k => G.roles[k] === 'r').sort(), i = R.indexOf(id); if (i < 0) return null;
  const r = rng(G.seed + 'radio'), z = zones(G)[0], inz = q => dist(q, z) < z.r - 10;
  let all = PARK.filter(inz); if (all.length < 12) all = G.stations.filter(inz);
  const mine = all.map(q => [r(), q]).sort((a, b) => a[0] - b[0]).map(a => a[1]).filter((_, k) => k % R.length === i), d = q => dist(q, me);
  for (const [a, b, far] of [[50, 130, 45], [35, 170, 30], [25, 230, 15]]) { const q = mine.find(q => d(q) >= a && d(q) <= b && old.every(o => dist(o, q) > far)); if (q) return q; }
  const far = mine.filter(q => d(q) > 25).sort((a, b) => d(a) - d(b)); return far.length ? far[hash(G.seed) % Math.min(4, far.length)] : all[0] || null;
}
export const fxOn = (p, k, now) => (p?.fx || []).find(f => f.k === k && now >= f.t && now < f.t + POWERS[k].dur * 1000);
export const teamFx = (ps, st, role, k, now) => { for (const p of ps) { if (st[p.id]?.role !== role) continue; const f = fxOn(p, k, now); if (f) return { ...f, by: p }; } return null; };

// Who is what right now. Later reading of the same docs always gives the same result.
export function status(G, ps, now) {
  const out = {}, by = {}; for (const p of ps) by[p.id] = p;
  for (const id in G.roles) out[id] = { role: G.roles[id], start: G.roles[id], at: 0, by: null, saves: [], freed: [] };
  const ev = [];
  for (const p of ps) {
    for (const t of p.tags || []) if (!t.un) ev.push({ ...t, from: p.id });
    for (const f of p.fx || []) if (f.k === 'free' && f.target) ev.push({ id: f.id, target: f.target, t: f.t, free: 1 });
    if (p.self) ev.push({ id: 's' + p.id, target: p.id, t: p.self, from: null, by: p.selfBy || null, why: 'self' });
    if (p.dead) ev.push({ id: 'd' + p.id, target: p.id, t: p.dead, from: null, why: 'zone' });
  }
  ev.sort((a, b) => a.t - b.t || (a.id < b.id ? -1 : 1));
  for (const e of ev) {
    const s = out[e.target], p = by[e.target];
    if (e.free) { if (s && s.start === 'r' && s.role !== 'r' && e.t <= now) { s.role = 'r'; s.at = 0; s.by = null; s.tag = s.why = ''; s.freed.push(e.t); s.saves.push(e.t); } continue; }
    if (!s || s.role !== 'r' || e.t > now || (p?.rej || []).includes(e.id)) continue;
    if (e.from) {
      if (s.saves.some(v => e.t - v < 15000)) continue;
      const f = (p?.fx || []).find(f => f.k === 'shield' && e.t >= f.t && e.t < f.t + POWERS.shield.dur * 1000 && !s.used?.includes(f.id));
      if (f) { (s.used ||= []).push(f.id); s.saves.push(e.t); continue; }
    }
    s.at = e.t; s.by = e.from || e.by || null; s.tag = e.id; s.why = e.why || 'tag'; s.role = G.cfg.catch === 'infect' ? 'h' : 'x';
  }
  return out;
}
export function outcome(G, st, now) {
  const T = times(G), v = Object.values(st), run = v.filter(s => s.start === 'r');
  if (run.length && run.every(s => s.role !== 'r')) { const at = Math.max(...run.map(s => s.at)) + 8000; if (now >= at) return { win: 'h', at }; return null; }
  return now >= T.end ? { win: 'r', at: T.end } : null;
}
export const outside = (p, z) => p && p.lat ? Math.max(0, dist(p, z) - z.r - Math.min(p.acc || 0, 12)) : 0;

export const hiddenR = (ps, st, p, now) => !!(fxOn(p, 'ghost', now) || teamFx(ps, st, 'r', 'smoke', now));
// What a viewer may see of a target: null, or {lat,lng,why}
export function seen(G, ps, st, me, p, now, snaps) {
  const a = st[me.id]?.role, b = st[p.id]?.role; if (!p.lat || !b || b === 'x') return null;
  const at = (why, q = p) => ({ lat: q.lat, lng: q.lng, why });
  if (a === 'x' || a === b) return at('team');
  if (p.doing?.tier === 3) return at('task');
  if (p.outSince && now - p.outSince > 15000) return at('zone');
  if (b === 'r') {
    if (hiddenR(ps, st, p, now)) return null;
    const d = fxOn(p, 'decoy', now), q = d?.pos || p, T = times(G), z = zoneAt(G, now);
    if (teamFx(ps, st, 'h', 'heagle', now)) return at('eagle', q);
    const tr = teamFx(ps, st, 'h', 'tracker', now); if (tr?.target === p.id) return at('tracker', q);
    if (G.cfg.ping && z.k > 0 && now - (T.h0 + z.k * T.iv) < 10000) return at('ping', q);
    const sn = teamFx(ps, st, 'h', 'snap', now), s = sn && snaps?.[sn.id]?.[p.id]; if (s) return at('snap', s);
  } else {
    if (teamFx(ps, st, 'r', 'reagle', now)) return at('eagle');
    if (teamFx(ps, st, 'r', 'mirror', now) && ['heagle', 'snap', 'tracker', 'trail'].some(k => teamFx(ps, st, 'h', k, now))) return at('mirror');
    const sn = teamFx(ps, st, 'r', 'peek', now), s = sn && snaps?.[sn.id]?.[p.id]; if (s) return at('snap', s);
  }
  return null;
}
