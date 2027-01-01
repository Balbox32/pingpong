// Lobby transport: encrypted messages over several public MQTT brokers at once.
// Any one of them being up is enough. Nothing is stored on them.
const te = new TextEncoder(), td = new TextDecoder();
const BROKERS = ['wss://broker.emqx.io:8084/mqtt', 'wss://broker.hivemq.com:8884/mqtt', 'wss://test.mosquitto.org:8081/mqtt', 'wss://public:public@public.cloud.shiftr.io/mqtt'];
const str = s => { const b = te.encode(s); return [b.length >> 8, b.length & 255, ...b]; };
const len = n => { const o = []; do { let b = n % 128; n = n / 128 | 0; if (n) b |= 128; o.push(b); } while (n); return o; };
const pkt = (t, body) => { const l = len(body.length), u = new Uint8Array(1 + l.length + body.length); u[0] = t; u.set(l, 1); u.set(body, 1 + l.length); return u; };

class Mqtt {
  constructor(addr, topic, onData, onState) { const m = addr.match(/^(wss?:\/\/)(?:([^:@/]+):([^@/]+)@)?(.+)$/); Object.assign(this, { url: m[1] + m[4], user: m[2], pass: m[3], topic, onData, onState, up: false, wait: 800 }); this.open(); }
  open() {
    if (this.dead) return; clearTimeout(this.rt);
    let ws; try { ws = new WebSocket(this.url, 'mqtt'); } catch { return this.retry(); }
    this.ws = ws; ws.binaryType = 'arraybuffer'; this.buf = new Uint8Array(0); this.pong = Date.now();
    const kill = setTimeout(() => { if (!this.up && this.ws === ws) ws.close(); }, 9000);
    ws.onopen = () => ws.send(pkt(0x10, [...str('MQTT'), 4, this.user ? 0xC2 : 2, 0, 40, ...str('mz' + crypto.randomUUID().slice(0, 18)), ...(this.user ? [...str(this.user), ...str(this.pass)] : [])]));
    ws.onmessage = e => { if (this.ws === ws) this.read(new Uint8Array(e.data)); };
    ws.onclose = ws.onerror = () => { clearTimeout(kill); if (this.ws !== ws) return; this.ws = null; clearInterval(this.pi); if (this.up) { this.up = false; this.onState(); } this.retry(); };
  }
  retry() { if (this.dead) return; clearTimeout(this.rt); this.rt = setTimeout(() => this.open(), this.wait); this.wait = Math.min(8000, this.wait * 1.7); }
  read(d) {
    const b = new Uint8Array(this.buf.length + d.length); b.set(this.buf); b.set(d, this.buf.length); let i = 0;
    while (i + 2 <= b.length) {
      let n = 0, m = 1, j = i + 1, x; do { if (j >= b.length) { this.buf = b.slice(i); return; } x = b[j++]; n += (x & 127) * m; m *= 128; } while (x & 128);
      if (j + n > b.length) break;
      const h = b[i], t = h >> 4, p = b.subarray(j, j + n); i = j + n;
      if (t === 2) { if (p[1]) { this.ws.close(); return; } this.ws.send(pkt(0x82, [0, 1, ...str(this.topic), 0])); }
      else if (t === 9) { this.up = true; this.wait = 800; this.onState(); this.pi = setInterval(() => { if (Date.now() - this.pong > 45000) return this.ws?.close(); try { this.ws.send(new Uint8Array([0xC0, 0])); } catch { } }, 15000); }
      else if (t === 13) this.pong = Date.now();
      else if (t === 3) { this.pong = Date.now(); const tl = p[0] << 8 | p[1], q = h >> 1 & 3; this.onData(p.slice(2 + tl + (q ? 2 : 0))); }
    }
    this.buf = b.slice(i);
  }
  send(u) { if (!this.up || this.ws?.readyState !== 1) return; const t = str(this.topic), b = new Uint8Array(t.length + u.length); b.set(t); b.set(u, t.length); this.ws.send(pkt(0x30, b)); }
  close() { this.dead = true; clearTimeout(this.rt); clearInterval(this.pi); try { this.ws?.close(); } catch { } }
}
export class Net {
  constructor(code, id, onMsg, onState) { Object.assign(this, { code, id, onMsg, onState, seq: 0, boot: Date.now(), last: {}, cs: [] }); }
  async start() {
    const base = await crypto.subtle.importKey('raw', te.encode('matsod:' + this.code), 'PBKDF2', false, ['deriveBits']);
    const bits = new Uint8Array(await crypto.subtle.deriveBits({ name: 'PBKDF2', hash: 'SHA-256', salt: te.encode('c1-afula-v1'), iterations: 120000 }, base, 384));
    this.key = await crypto.subtle.importKey('raw', bits.slice(0, 32), 'AES-GCM', false, ['encrypt', 'decrypt']);
    const topic = 'mzd/' + [...bits.slice(32)].map(b => b.toString(16).padStart(2, '0')).join('');
    let list = BROKERS; try { const o = localStorage.mz_brokers; if (o) list = JSON.parse(o); } catch { }
    if (this.dead) return;
    this.cs = list.map(u => new Mqtt(u, topic, d => this.recv(d), () => this.onState(this.up)));
    this.wake = () => { if (document.visibilityState !== 'visible') return; for (const c of this.cs) if (!c.up) { c.wait = 800; if (!c.ws) c.open(); } };
    addEventListener('online', this.wake); document.addEventListener('visibilitychange', this.wake);
  }
  get up() { return this.cs.filter(c => c.up).length; }
  async send(k, d) {
    if (!this.key) return; const q = ++this.seq, iv = crypto.getRandomValues(new Uint8Array(12));
    const c = new Uint8Array(await crypto.subtle.encrypt({ name: 'AES-GCM', iv }, this.key, te.encode(JSON.stringify({ f: this.id, b: this.boot, q, ts: Date.now(), k, d }))));
    const u = new Uint8Array(12 + c.length); u.set(iv); u.set(c, 12); for (const m of this.cs) m.send(u);
  }
  async recv(u) {
    const at = Date.now(); let m;
    try { m = JSON.parse(td.decode(await crypto.subtle.decrypt({ name: 'AES-GCM', iv: u.slice(0, 12) }, this.key, u.slice(12)))); } catch { return; }
    if (m.f === this.id) return;
    if (m.k === 'v') { const id = m.f + m.b + '.' + m.q; this.vs ||= new Set(); if (this.vs.has(id)) return; this.vs.add(id); if (this.vs.size > 400) this.vs = new Set([...this.vs].slice(-150)); return this.onMsg(m, at); }
    const key = m.f + m.k, l = this.last[key]; // newest wins per sender and kind; copies from other brokers are dropped
    if (l && (m.b < l.b || m.b === l.b && m.q <= l.q)) return; this.last[key] = { b: m.b, q: m.q };
    this.onMsg(m, at);
  }
  close() { this.dead = true; for (const c of this.cs) c.close(); removeEventListener('online', this.wake); document.removeEventListener('visibilitychange', this.wake); }
}
