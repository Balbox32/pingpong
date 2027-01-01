// Push-to-talk radio. 8 kHz ADPCM, cut into short chunks, so it works the same on every phone.
const RATE = 8000, N = 3200; // samples per chunk = 0.4 s
const STEP = [7, 8, 9, 10, 11, 12, 13, 14, 16, 17, 19, 21, 23, 25, 28, 31, 34, 37, 41, 45, 50, 55, 60, 66, 73, 80, 88, 97, 107, 118, 130, 143, 157, 173, 190, 209, 230, 253, 279, 307, 337, 371, 408, 449, 494, 544, 598, 658, 724, 796, 876, 963, 1060, 1166, 1282, 1411, 1552, 1707, 1878, 2066, 2272, 2499, 2749, 3024, 3327, 3660, 4026, 4428, 4871, 5358, 5894, 6484, 7132, 7845, 8630, 9493, 10442, 11487, 12635, 13899, 15289, 16818, 18500, 20350, 22385, 24623, 27086, 29794, 32767];
const IDX = [-1, -1, -1, -1, 2, 4, 6, 8], lim = (v, a, b) => v < a ? a : v > b ? b : v;
const step = (c, s) => { const st = STEP[s.i]; let d = st >> 3; if (c & 4) d += st; if (c & 2) d += st >> 1; if (c & 1) d += st >> 2; s.p = lim(s.p + (c & 8 ? -d : d), -32768, 32767); s.i = lim(s.i + IDX[c & 7], 0, 88); return s.p; };
export function encode(f, s) { // f: Float32 samples, s: {p,i} running state
  const out = new Uint8Array(3 + (f.length + 1 >> 1)); out[0] = s.p & 255; out[1] = s.p >> 8 & 255; out[2] = s.i;
  for (let k = 0; k < f.length; k++) { let d = lim(f[k], -1, 1) * 32767 - s.p, c = 0, st = STEP[s.i]; if (d < 0) { c = 8; d = -d; } if (d >= st) { c |= 4; d -= st; } if (d >= st >> 1) { c |= 2; d -= st >> 1; } if (d >= st >> 2) c |= 1; step(c, s); out[3 + (k >> 1)] |= k & 1 ? c << 4 : c; }
  return btoa(String.fromCharCode(...out));
}
export function decode(b) {
  const u = Uint8Array.from(atob(b), c => c.charCodeAt(0)), s = { p: (u[0] | u[1] << 8) << 16 >> 16, i: lim(u[2], 0, 88) }, o = new Float32Array((u.length - 3) * 2);
  for (let k = 0; k < o.length; k++) o[k] = step(k & 1 ? u[3 + (k >> 1)] >> 4 : u[3 + (k >> 1)] & 15, s) / 32768;
  return o;
}
let rec = null;
// The microphone is opened when the button is pressed and closed when it is released.
export async function talk(ac, onChunk) {
  const me = rec = { on: true }; let stream;
  try { stream = await navigator.mediaDevices.getUserMedia({ audio: { echoCancellation: true, noiseSuppression: true, autoGainControl: true } }); } catch (e) { if (rec === me) rec = null; throw e; }
  const stop = () => stream.getTracks().forEach(t => t.stop()); if (!me.on) { stop(); return false; }
  const src = ac.createMediaStreamSource(stream), lp = ac.createBiquadFilter(), sp = ac.createScriptProcessor(4096, 1, 1), mute = ac.createGain(); lp.type = 'lowpass'; lp.frequency.value = 3400; mute.gain.value = 0;
  const ratio = ac.sampleRate / RATE, st = { p: 0, i: 0 }; let buf = [], pos = 0, n = 0;
  const flush = end => { if (buf.length || end) onChunk(n++, buf.length ? encode(Float32Array.from(buf), st) : '', end); buf = []; };
  sp.onaudioprocess = e => { if (!me.on) return; const d = e.inputBuffer.getChannelData(0); for (; pos < d.length; pos += ratio) { buf.push(d[pos | 0]); if (buf.length === N) flush(false); } pos -= d.length; };
  src.connect(lp).connect(sp).connect(mute).connect(ac.destination);
  me.stop = () => { me.on = false; flush(true); sp.disconnect(); src.disconnect(); lp.disconnect(); stop(); }; return true;
}
export function hush() { const r = rec; rec = null; if (!r) return; r.on = false; r.stop?.(); }
const live = {};
export function play(ac, from, sid, i, b, end, click) {
  if (ac.state !== 'running') return 0; const key = from + sid; let L = live[key]; const t = ac.currentTime;
  if (!L) { for (const k in live) if (live[k].at < t - 20) delete live[k]; L = live[key] = { t0: t + .45 - i * .4, at: t }; click(t + .02); } L.at = t; let fin = L.t0 + i * .4;
  if (b) {
    if (fin < t + .03) { L.t0 += t + .08 - fin; fin = t + .08; }
    const d = decode(b), up = 3, a = ac.createBuffer(1, d.length * up, RATE * up), o = a.getChannelData(0); for (let k = 0; k < o.length; k++) { const q = k / up, j = q | 0, f = q - j; o[k] = d[j] * (1 - f) + (d[j + 1] ?? d[j]) * f; }
    const s = ac.createBufferSource(), hp = ac.createBiquadFilter(), g = ac.createGain(); s.buffer = a; hp.type = 'highpass'; hp.frequency.value = 320; g.gain.value = 1.9; s.connect(hp).connect(g).connect(ac.destination); s.start(fin); fin += d.length / RATE;
  }
  if (end) { click(fin + .03); delete live[key]; } return (fin - t) * 1000;
}
