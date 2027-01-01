#version 330

// The sky over the End: drifting nebula, layered stars, aurora,
// a shattered ringed world on the horizon and an eclipsed sun above it.

#moj_import <minecraft:fog.glsl>
#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:globals.glsl>

uniform sampler2D Sampler0;

in vec3 dir;
in vec2 texCoord0;
in vec4 vertexColor;

out vec4 fragColor;

float hash(vec3 p) {
    p = fract(p * vec3(0.1031, 0.1030, 0.0973));
    p += dot(p, p.yxz + 33.33);
    return fract((p.x + p.y) * p.z);
}

vec3 hash3(vec3 p) {
    return vec3(hash(p), hash(p + 17.13), hash(p + 41.77));
}

float noise(vec3 p) {
    vec3 i = floor(p);
    vec3 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(mix(hash(i), hash(i + vec3(1, 0, 0)), f.x), mix(hash(i + vec3(0, 1, 0)), hash(i + vec3(1, 1, 0)), f.x), f.y),
               mix(mix(hash(i + vec3(0, 0, 1)), hash(i + vec3(1, 0, 1)), f.x), mix(hash(i + vec3(0, 1, 1)), hash(i + vec3(1, 1, 1)), f.x), f.y), f.z);
}

float fbm(vec3 p) {
    float a = 0.5;
    float s = 0.0;
    for (int i = 0; i < 5; i++) {
        s += a * noise(p);
        p = p * 2.03 + vec3(7.1, 3.7, 5.3);
        a *= 0.5;
    }
    return s;
}

// one layer of stars: a point per lit cell, sized by how close the ray passes
vec3 stars(vec3 d, float scale, float density, float time) {
    vec3 p = d * scale;
    vec3 c = floor(p);
    vec3 r = hash3(c);
    if (r.x > density) return vec3(0.0);
    vec3 at = normalize(c + 0.25 + 0.5 * hash3(c + 5.5));
    float s = length(cross(d, at)) * scale;
    float size = 0.05 + 0.11 * r.y * r.y;
    float core = smoothstep(size, 0.0, s);
    float halo = 0.010 * r.y / (0.02 + s * s * 9.0) * smoothstep(0.5, 0.1, s);
    float twinkle = 0.75 + 0.25 * sin(time * (40.0 + 90.0 * r.z) + r.y * 40.0);
    vec3 tint = mix(vec3(0.62, 0.80, 1.0), vec3(1.0, 0.78, 0.92), r.z);
    tint = mix(tint, vec3(1.0, 0.93, 0.72), step(0.86, r.y));
    return tint * (core * (0.55 + 0.9 * r.y) + halo) * twinkle;
}

void main() {
    vec3 d = normalize(dir);
    float time = GameTime * 1200.0 * 0.05;
    float h = d.y;

    vec3 sky = mix(vec3(0.030, 0.018, 0.070), vec3(0.008, 0.010, 0.035), smoothstep(-0.2, 0.9, h));

    // ---- nebula: two warped clouds lying along one great tilted band
    vec3 band = normalize(vec3(0.35, 0.62, 0.70));
    float across = dot(d, band);
    float belt = exp(-across * across * 5.5);
    vec3 q = d * 2.6 + vec3(0.0, 0.0, time * 0.05);
    float w = fbm(q);
    float n1 = fbm(q * 1.4 + w * 1.9 + 3.0);
    float n2 = fbm(q * 2.1 - w * 1.6 + 11.0);
    float cloud = smoothstep(0.34, 0.80, n1) * (0.25 + 0.95 * belt);
    float dust = smoothstep(0.42, 0.70, n2);
    vec3 warm = mix(vec3(0.42, 0.10, 0.55), vec3(0.98, 0.30, 0.55), smoothstep(0.45, 0.75, n1));
    vec3 cold = mix(vec3(0.05, 0.22, 0.52), vec3(0.20, 0.78, 0.85), smoothstep(0.40, 0.72, n2));
    vec3 neb = mix(cold, warm, smoothstep(0.35, 0.65, w + 0.22 * sin(across * 4.0)));
    sky += neb * cloud * 0.62 * (1.0 - 0.72 * dust * belt);
    sky += vec3(1.0, 0.72, 0.50) * pow(cloud, 3.0) * 0.38 * belt;

    // ---- stars, thicker along the band
    vec3 st = stars(d, 42.0, 0.10, time) + stars(d.zxy, 78.0, 0.13 + 0.10 * belt, time) * 0.75 + stars(d.yzx, 140.0, 0.16 + 0.22 * belt, time) * 0.5;
    float cover = 0.0;

    // ---- aurora curtains
    float az = atan(d.z, d.x);
    float ribbon = 0.0;
    vec3 aur = vec3(0.0);
    for (int i = 0; i < 2; i++) {
        float fi = float(i);
        float base = 0.30 + 0.20 * fi + 0.07 * sin(az * (2.0 + fi) + time * 0.5 + fi * 2.0) + 0.05 * (noise(vec3(cos(az) * 3.0, sin(az) * 3.0, time * 0.25 + fi * 7.0)) - 0.5);
        float up = h - base;
        float rays = 0.55 + 0.45 * noise(vec3(cos(az) * 26.0, sin(az) * 26.0, time * 0.9 + fi * 3.0));
        float c = smoothstep(-0.012, 0.02, up) * exp(-max(up, 0.0) * (7.5 - fi * 2.0)) * rays * smoothstep(0.25, 0.7, noise(vec3(cos(az) * 1.3, sin(az) * 1.3, time * 0.12 + fi * 9.0)));
        aur += c * mix(vec3(0.10, 0.95, 0.72), vec3(0.62, 0.30, 1.0), clamp(up * 4.0 + 0.35 * fi, 0.0, 1.0));
    }
    sky += aur * 0.42;

    // ---- the shattered world
    vec3 pc = normalize(vec3(0.82, 0.30, -0.49));
    vec3 pu = normalize(cross(vec3(0.0, 1.0, 0.0), pc));
    vec3 pv = cross(pc, pu);
    float front = dot(d, pc);
    vec3 light = normalize(vec3(-0.75, 0.55, 0.38));
    if (front > 0.0) {
        vec2 p = vec2(dot(d, pu), dot(d, pv)) / front;
        float R = 0.30;
        float r2 = dot(p, p);
        // ring plane, tilted
        float tilt = 0.28;
        vec2 rp = mat2(cos(0.42), -sin(0.42), sin(0.42), cos(0.42)) * p;
        vec2 e = vec2(rp.x, rp.y / tilt);
        float er = length(e) / R;
        float grain = noise(vec3(er * 46.0, 3.0, 1.0)) * 0.6 + noise(vec3(er * 130.0, 9.0, 1.0)) * 0.4;
        float ring = smoothstep(1.34, 1.40, er) * smoothstep(2.35, 2.22, er) * (0.28 + 0.72 * grain) * (1.0 - 0.85 * smoothstep(0.03, 0.0, abs(er - 1.83)));
        float chunks = smoothstep(0.60, 0.9, noise(vec3(e / R * 9.0, 4.0)));
        ring *= 0.72 + 0.6 * chunks;
        bool behind = rp.y > 0.0;
        vec3 ringCol = mix(vec3(0.95, 0.66, 0.48), vec3(0.58, 0.72, 1.0), smoothstep(1.4, 2.3, er)) * ring * 0.85;
        if (r2 < R * R) {
            float z = sqrt(R * R - r2);
            vec3 nrm = normalize(vec3(p, z));
            vec3 l = normalize(vec3(dot(light, pu), dot(light, pv), -dot(light, pc) + 0.35));
            float lat = rp.y / R + 0.05 * (fbm(vec3(rp / R * 3.0, 2.0)) - 0.5) * 2.0;
            float bands = fbm(vec3(rp.x / R * 1.2, lat * 7.5, 1.7));
            vec3 surf = mix(vec3(0.22, 0.09, 0.34), vec3(0.86, 0.42, 0.52), bands);
            surf = mix(surf, vec3(1.0, 0.82, 0.62), smoothstep(0.56, 0.74, bands) * 0.7);
            float diff = clamp(dot(nrm, l), 0.0, 1.0);
            // the crack where it broke, still glowing
            float crack = abs(rp.x / R - 0.34 - 0.16 * (fbm(vec3(rp / R * 5.0, 8.0)) - 0.5) * 2.0 - rp.y / R * 0.28);
            float open = smoothstep(0.085, 0.05, crack + 0.05 * smoothstep(0.2, -0.8, rp.y / R));
            vec3 col = surf * (0.045 + 1.05 * diff);
            float rim = pow(1.0 - nrm.z, 3.0);
            col += vec3(0.45, 0.55, 1.0) * rim * (0.16 + 0.9 * diff);
            col = mix(col, vec3(0.012, 0.006, 0.03), open);
            col += vec3(1.0, 0.45, 0.16) * smoothstep(0.17, 0.05, crack) * (1.0 - open) * 0.75;
            col += vec3(1.0, 0.72, 0.35) * open * smoothstep(0.03, 0.0, crack) * 0.65;
            float edge = smoothstep(R * R, R * R * 0.985, r2);
            sky = mix(sky, col, edge);
            cover = edge;
            if (!behind) { sky = sky * (1.0 - ring * 0.55) + ringCol; }
        } else {
            sky += ringCol;
            cover = clamp(ring, 0.0, 1.0) * 0.8;
            sky += vec3(0.35, 0.28, 0.75) * exp(-(sqrt(r2) - R) * 15.0) * 0.26;
            // fragments drifting out of the break
            vec2 g = rp / R;
            for (int i = 0; i < 7; i++) {
                float fi = float(i);
                vec3 rr = hash3(vec3(fi, 2.0, 9.0));
                vec2 at = vec2(0.50 + 0.22 * fi * 0.8 + 0.05 * sin(time * 0.3 + fi), 0.95 + 0.20 * fi + 0.4 * (rr.y - 0.5));
                vec2 o = g - at;
                float s = 0.050 + 0.062 * rr.x;
                float shape = max(abs(o.x + o.y * 0.4 * (rr.z - 0.5)), abs(o.y)) + abs(o.x) * 0.45 * rr.y;
                float m = smoothstep(s, s * 0.82, shape);
                sky = mix(sky, mix(vec3(0.16, 0.07, 0.24), vec3(0.92, 0.55, 0.52), clamp(0.5 - o.x / s * 0.5 + o.y / s * 0.3, 0.0, 1.0)), m);
                cover = max(cover, m);
            }
        }
    }
    sky += st * (1.0 - cover);

    // ---- the eclipse
    vec3 ec = normalize(vec3(-0.62, 0.66, 0.42));
    float a = acos(clamp(dot(d, ec), -1.0, 1.0));
    float S = 0.105;
    if (a < 0.9) {
        vec3 eu = normalize(cross(vec3(0.0, 1.0, 0.0), ec));
        vec3 ev = cross(ec, eu);
        float ang = atan(dot(d, ev), dot(d, eu));
        float flare = 0.55 + 0.75 * noise(vec3(cos(ang) * 4.0, sin(ang) * 4.0, time * 0.35)) + 0.35 * noise(vec3(cos(ang) * 13.0, sin(ang) * 13.0, time * 0.8));
        float out1 = max(a - S, 0.0);
        vec3 corona = vec3(1.0, 0.62, 0.30) * exp(-out1 * 26.0 / flare) * 1.25 + vec3(0.80, 0.26, 0.38) * exp(-out1 * 7.5 / flare) * 0.40;
        corona += vec3(1.0, 0.93, 0.80) * exp(-out1 * 130.0) * 1.1;
        float disk = smoothstep(S + 0.002, S - 0.002, a);
        sky = mix(sky + corona, vec3(0.004, 0.002, 0.010), disk);
        // one bead of light on the rim
        float bead = exp(-length(vec2(a - S, (ang - 2.1) * S)) * 95.0);
        sky += vec3(1.0, 0.96, 0.9) * bead * 1.6;
    }

    // ---- melt into the biome's fog near and below the horizon
    vec3 fog = FogColor.rgb;
    float haze = smoothstep(0.24, -0.06, h);
    sky = mix(sky, fog * 1.15, haze * 0.86);
    sky += (hash(vec3(gl_FragCoord.xy, 1.0)) - 0.5) / 200.0;
    fragColor = vec4(max(sky, 0.0), 1.0);
}
