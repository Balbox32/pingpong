// Push-to-talk radio. 12 kHz ADPCM, cut into short chunks, so it works the same on every phone.
const RATE = 12000, N = 2880, DUR = N / RATE; // 0.24 s per chunk
export const MAXI = 140;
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
// The microphone is opened when the button is pressed and closed right after it is released.
export async function talk(ac, onChunk, onLevel) {
  const me = rec = { on: true }; let stream;
  try { stream = await navigator.mediaDevices.getUserMedia({ audio: { echoCancellation: true, noiseSuppression: true, autoGainControl: true } }); } catch (e) { if (rec === me) rec = null; throw e; }
  const stop = () => stream.getTracks().forEach(t => t.stop()); if (!me.on) { stop(); return false; }
  const src = ac.createMediaStreamSource(stream), sp = ac.createScriptProcessor(2048, 1, 1), mute = ac.createGain(); mute.gain.value = 0;
  const f = (type, hz) => { const b = ac.createBiquadFilter(); b.type = type; b.frequency.value = hz; return b; }, chain = [src, f('highpass', 140), f('lowpass', 5000), f('lowpass', 5200)]; // cut wind rumble and anything the rate can't carry
  const ratio = ac.sampleRate / RATE, st = { p: 0, i: 0 }; let buf = [], pos = 0, n = 0, gain = 1.5;
  const flush = end => { if (buf.length || end) onChunk(n++, buf.length ? encode(Float32Array.from(buf), st) : '', end); buf = []; };
  sp.onaudioprocess = e => {
    if (!me.on) return; const d = e.inputBuffer.getChannelData(0); let q = 0, pk = 0; for (let k = 0; k < d.length; k++) { q += d[k] * d[k]; pk = Math.max(pk, Math.abs(d[k])); }
    const rms = Math.sqrt(q / d.length); if (rms > .006) gain += (lim(.16 / rms, .7, 6) - gain) * .18; if (pk * gain > .97) gain = .97 / pk; // whispering and shouting come out about as loud
    onLevel?.(Math.min(1, rms * gain * 4)); for (; pos < d.length; pos += ratio) { const j = pos | 0, x = pos - j; buf.push((d[j] * (1 - x) + (d[j + 1] ?? d[j]) * x) * gain); if (buf.length === N) flush(false); } pos -= d.length;
  };
  chain.reduce((a, b) => a.connect(b)).connect(sp).connect(mute).connect(ac.destination);
  me.stop = () => { me.on = false; flush(true); sp.disconnect(); chain.forEach(c => c.disconnect()); stop(); }; return true;
}
// A short tail keeps the last word from being cut off.
export function hush() { const r = rec; rec = null; if (!r) return; if (r.stop) setTimeout(r.stop, 220); else r.on = false; }
let out = null; const speaker = ac => { if (out?.ac === ac) return out.n; const hp = ac.createBiquadFilter(), c = ac.createDynamicsCompressor(), g = ac.createGain(); hp.type = 'highpass'; hp.frequency.value = 260; c.threshold.value = -26; c.ratio.value = 9; c.attack.value = .004; c.release.value = .16; g.gain.value = 2.3; hp.connect(c).connect(g).connect(ac.destination); out = { ac, n: hp }; return hp; };
const live = {};
export function play(ac, from, sid, i, b, end, click) {
  if (ac.state !== 'running') return 0; const key = from + sid, t = ac.currentTime; let L = live[key];
  if (!L) { for (const k in live) if (live[k].at < t - 40) delete live[k]; L = live[key] = { t0: t + .3 - i * DUR, at: t }; click(t + .02); } L.at = t; let fin = L.t0 + i * DUR;
  if (b) {
    if (fin < t + .02) { L.t0 += t + .14 - fin; fin = t + .14; } // the network fell behind: wait a little more from now on
    const d = decode(b), up = 2, a = ac.createBuffer(1, d.length * up, RATE * up), o = a.getChannelData(0); for (let k = 0; k < o.length; k++) { const j = k >> 1; o[k] = k & 1 ? (d[j] + (d[j + 1] ?? d[j])) / 2 : d[j]; }
    const s = ac.createBufferSource(); s.buffer = a; s.connect(speaker(ac)); s.start(fin); fin += d.length / RATE;
  }
  if (end) { click(fin + .03); delete live[key]; } return (fin - t) * 1000;
}
