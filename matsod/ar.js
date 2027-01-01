// Camera hunt: a power-up floating in the real place. WebXR (Android) pins it to the floor;
// everywhere else the camera + gyro keep it at a fixed direction while you turn.
import * as THREE from './vendor/three.module.min.js';
const TIER = [0, 0x5ff0b8, 0xffc02e, 0xff5cc0];

function build(tier, iconPath) {
  const col = new THREE.Color(TIER[tier]), g = new THREE.Group(), glow = o => new THREE.MeshBasicMaterial({ color: col, transparent: true, depthWrite: false, blending: THREE.AdditiveBlending, side: THREE.DoubleSide, ...o });
  const shell = new THREE.Mesh(new THREE.IcosahedronGeometry(.34, 0), new THREE.MeshStandardMaterial({ color: col, metalness: .25, roughness: .12, transparent: true, opacity: .42, flatShading: true, side: THREE.DoubleSide, depthWrite: false }));
  const wire = new THREE.LineSegments(new THREE.EdgesGeometry(new THREE.IcosahedronGeometry(.345, 0)), new THREE.LineBasicMaterial({ color: 0xffffff }));
  const c = document.createElement('canvas'); c.width = c.height = 256; const x = c.getContext('2d');
  x.translate(128, 128); x.scale(7.4, 7.4); x.translate(-12, -12); x.lineWidth = 2.3; x.lineCap = x.lineJoin = 'round'; x.strokeStyle = '#fff'; x.stroke(new Path2D(iconPath));
  const icon = new THREE.Sprite(new THREE.SpriteMaterial({ map: new THREE.CanvasTexture(c), transparent: true, depthTest: false })); icon.scale.setScalar(.36); icon.renderOrder = 5;
  const h = document.createElement('canvas'); h.width = h.height = 128; const y = h.getContext('2d'), gr = y.createRadialGradient(64, 64, 4, 64, 64, 64);
  gr.addColorStop(0, 'rgba(255,255,255,.95)'); gr.addColorStop(.3, 'rgba(255,255,255,.32)'); gr.addColorStop(1, 'rgba(255,255,255,0)'); y.fillStyle = gr; y.fillRect(0, 0, 128, 128);
  const halo = new THREE.Sprite(new THREE.SpriteMaterial({ map: new THREE.CanvasTexture(h), color: col, transparent: true, depthWrite: false, blending: THREE.AdditiveBlending })); halo.scale.setScalar(1.7);
  const rings = [0, 1, 2].slice(0, tier).map(i => { const m = new THREE.Mesh(new THREE.TorusGeometry(.5 + i * .1, .012, 8, 64), glow({ opacity: .9 })); m.rotation.set(1.2 + i * .7, i, 0); g.add(m); return m; });
  const beamC = document.createElement('canvas'); beamC.width = 4; beamC.height = 128; const z = beamC.getContext('2d'), lg = z.createLinearGradient(0, 0, 0, 128); lg.addColorStop(0, 'rgba(255,255,255,0)'); lg.addColorStop(1, 'rgba(255,255,255,.75)'); z.fillStyle = lg; z.fillRect(0, 0, 4, 128);
  const beam = new THREE.Mesh(new THREE.CylinderGeometry(.16, .3, 5, 32, 1, true), glow({ map: new THREE.CanvasTexture(beamC), opacity: .24 })); beam.position.y = 1.4;
  const floor = new THREE.Mesh(new THREE.RingGeometry(.36, .44, 48), glow({ opacity: .9 })); floor.rotation.x = -Math.PI / 2; floor.position.y = -1.05;
  const N = 90, pos = new Float32Array(N * 3), sp = []; for (let i = 0; i < N; i++) { const a = Math.random() * 6.28, r = .35 + Math.random() * .6; pos.set([Math.cos(a) * r, Math.random() * 2.4 - 1.1, Math.sin(a) * r], i * 3); sp.push(.15 + Math.random() * .5); }
  const pg = new THREE.BufferGeometry(); pg.setAttribute('position', new THREE.BufferAttribute(pos, 3));
  const dust = new THREE.Points(pg, new THREE.PointsMaterial({ color: col, size: .035, map: new THREE.CanvasTexture(h), transparent: true, depthWrite: false, blending: THREE.AdditiveBlending }));
  const core = new THREE.Group(); core.add(shell, wire, icon, halo); g.add(core, beam, floor, dust);
  g.tick = (t, hot) => {
    core.position.y = Math.sin(t * 1.7) * .07; shell.rotation.y = wire.rotation.y = t * (.7 + hot * 3); shell.rotation.x = wire.rotation.x = t * .35;
    rings.forEach((r, i) => { r.rotation.z = t * (1 + i * .5); r.rotation.x += .012 + hot * .05; }); floor.scale.setScalar(1 + (t * .6 % 1) * .8); floor.material.opacity = 1 - t * .6 % 1;
    const a = pg.attributes.position; for (let i = 0; i < N; i++) { let v = a.getY(i) + sp[i] * .016; if (v > 1.5) v = -1.1; a.setY(i, v); } a.needsUpdate = true;
    halo.scale.setScalar(1.5 + hot * .5 + Math.sin(t * 5) * .06); core.scale.setScalar(1 - hot * .25);
  };
  return g;
}

export async function catchIt({ root, tier, icon, turn, onProgress, onTick }) {
  // resolves 'got' | 'quit'; throws with .code 'camera' | 'webgl' so the caller can fall back
  const view = root.querySelector('.ar-view'), video = root.querySelector('video'), arrow = root.querySelector('.ar-arrow');
  let renderer; try { renderer = new THREE.WebGLRenderer({ antialias: true, alpha: true }); } catch { throw Object.assign(new Error('webgl'), { code: 'webgl' }); }
  renderer.setPixelRatio(Math.min(devicePixelRatio, 2)); renderer.setClearColor(0, 0); view.append(renderer.domElement);
  const scene = new THREE.Scene(), cam = new THREE.PerspectiveCamera(62, 1, .01, 50); scene.add(new THREE.HemisphereLight(0xffffff, 0x335555, 2.4)); const dl = new THREE.DirectionalLight(0xffffff, 3); dl.position.set(2, 4, 1); scene.add(dl);
  const orb = build(tier, icon); orb.visible = false; scene.add(orb);
  const size = () => { if (renderer.xr.isPresenting) return; const w = view.clientWidth || innerWidth, h = view.clientHeight || innerHeight; renderer.setSize(w, h); cam.aspect = w / h; cam.updateProjectionMatrix(); }; size(); addEventListener('resize', size);
  let stream, session, offs = [], done; const result = new Promise(r => done = r);
  const clean = () => { renderer.setAnimationLoop(null); offs.forEach(f => f()); removeEventListener('resize', size); stream?.getTracks().forEach(t => t.stop()); video.srcObject = null; if (session) session.end().catch(() => { }); renderer.dispose(); renderer.domElement.remove(); root.classList.remove('xr'); };

  let xr = false; try { xr = await navigator.xr?.isSessionSupported('immersive-ar'); } catch { }
  if (xr) try {
    session = await navigator.xr.requestSession('immersive-ar', { requiredFeatures: ['local-floor', 'dom-overlay'], domOverlay: { root } });
    renderer.xr.enabled = true; renderer.xr.setReferenceSpaceType('local-floor'); await renderer.xr.setSession(session); root.classList.add('xr');
    session.addEventListener('end', () => { session = null; done('quit'); });
  } catch { session = null; renderer.xr.enabled = false; }
  const q = new THREE.Quaternion(); let fresh = false;
  if (!session) {
    try { stream = await navigator.mediaDevices.getUserMedia({ video: { facingMode: { ideal: 'environment' }, width: { ideal: 1280 } }, audio: false }); video.srcObject = stream; await video.play(); }
    catch (e) { clean(); throw Object.assign(new Error('camera'), { code: 'camera' }); }
    const e = new THREE.Euler(), q0 = new THREE.Quaternion(), q1 = new THREE.Quaternion(-Math.SQRT1_2, 0, 0, Math.SQRT1_2), zz = new THREE.Vector3(0, 0, 1), d = Math.PI / 180;
    const ori = v => { if (v.beta == null) return; e.set(v.beta * d, v.alpha * d, -v.gamma * d, 'YXZ'); q.setFromEuler(e).multiply(q1).multiply(q0.setFromAxisAngle(zz, -(screen.orientation?.angle || 0) * d)); fresh = true; };
    addEventListener('deviceorientation', ori); offs.push(() => removeEventListener('deviceorientation', ori));
    let yaw = 0, pit = 0, last; const dn = v => last = [v.clientX, v.clientY], mv = v => { if (!last || fresh) return; yaw += (v.clientX - last[0]) * .005; pit = Math.max(-1, Math.min(1, pit + (v.clientY - last[1]) * .005)); last = [v.clientX, v.clientY]; q.setFromEuler(e.set(pit, yaw, 0, 'YXZ')); }, up = () => last = null;
    view.addEventListener('pointerdown', dn); view.addEventListener('pointermove', mv); view.addEventListener('pointerup', up); offs.push(() => { view.removeEventListener('pointerdown', dn); view.removeEventListener('pointermove', mv); view.removeEventListener('pointerup', up); });
  }
  const quit = root.querySelector('.ar-quit'), qf = () => done('quit'); quit.addEventListener('click', qf); offs.push(() => quit.removeEventListener('click', qf));
  const t0 = performance.now(); let placed = false, hold = 0, prev = t0, got = 0; const f = new THREE.Vector3(), to = new THREE.Vector3(), cp = new THREE.Vector3(), lo = new THREE.Vector3();
  renderer.setAnimationLoop(now => {
    now = performance.now(); const dt = Math.min(.1, (now - prev) / 1000), t = (now - t0) / 1000; prev = now;
    if (!session && !renderer.xr.isPresenting) { cam.quaternion.slerp(q, .55); cam.updateMatrixWorld(); }
    const c = renderer.xr.isPresenting ? renderer.xr.getCamera() : cam; c.getWorldDirection(f); cp.setFromMatrixPosition(c.matrixWorld);
    if (!placed && t > (session ? .8 : .5)) {
      const yaw = Math.atan2(f.x, f.z) + turn, r = session ? 2.4 : 2.7;
      orb.position.set(cp.x + Math.sin(yaw) * r, session ? Math.max(1.1, cp.y - .35) : -.12, cp.z + Math.cos(yaw) * r); orb.visible = placed = true;
    }
    if (placed) {
      to.copy(orb.position).sub(cp); const ang = f.angleTo(to.normalize()) * 57.3, on = ang < 10;
      if (!got) { hold = Math.max(0, Math.min(1, hold + (on ? dt / 1.5 : -dt))); onProgress(hold, on); if (on) onTick?.(hold); if (hold >= 1) got = now; }
      lo.copy(orb.position); c.worldToLocal(lo); const vis = ang < 24; arrow.style.opacity = vis ? 0 : 1; arrow.style.transform = `rotate(${Math.atan2(lo.x, Math.abs(lo.z) < .01 ? 0 : lo.y * .6) * 57.3}deg)`;
      orb.tick(t, hold);
      if (got) { const k = Math.min(1, (now - got) / 600); orb.scale.setScalar(1 + k * k * 2.5); orb.position.lerp(cp, k * .12); if (k >= 1) done('got'); }
    }
    renderer.render(scene, cam);
  });
  const res = await result; clean(); return res;
}
