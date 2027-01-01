// Magic Ling Pixel Dungeon by LingASDJ, GPLv3; split into small programs for Shattered Lab
uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;
float biHash(vec2 p) {
  p = fract(p * vec2(123.34, 456.21));
  p += dot(p, p + 45.32);
  return fract(p.x * p.y);
}
vec2 biNorm(vec2 local, vec2 size) {
  vec2 q = (local / max(size, vec2(1.0)) - 0.5) * 2.0;
  q *= size / max(size.x, size.y);
  return q;
}
vec4 effect(vec2 uv, vec2 local) {
  float t = clamp(uProgress, 0.0, 1.0);
  float tm = uTime;
  vec2 size = max(uSize, vec2(1.0));
  vec2 q = biNorm(local, size);
  float r = length(q);
  float ang = atan(q.y, q.x);
  float fadeIn = smoothstep(0.0, 0.13, t);
  float fadeOut = 1.0 - smoothstep(0.90, 1.0, t);
  float vis = fadeIn * fadeOut;
  float shrink = smoothstep(0.06, 0.56, t);
  float rebirth = smoothstep(0.78, 0.98, t);
  float R = mix(1.12, 0.30, shrink) + 0.60 * rebirth;
  float ringW = mix(0.050, 0.018, smoothstep(0.0, 0.62, t)) + 0.016 * rebirth;
  float dR = abs(r - R);
  float ring = 1.0 - smoothstep(0.0, ringW, dR);
  float haloD = max(0.0, dR - ringW) / 0.16;
  float halo = exp(-haloD * haloD) * 0.55;
  float R2 = R * 0.73;
  float dR2 = abs(r - R2);
  float ring2 = 1.0 - smoothstep(0.0, 0.014, dR2);
  float ticks = step(0.52, fract((ang - tm * 0.85) * 3.8197));
  ticks *= 1.0 - smoothstep(0.0, 0.10, dR2);
  float ticks2 = step(0.62, fract((ang + tm * 1.35) * 7.6394));
  ticks2 *= 1.0 - smoothstep(0.0, 0.07, abs(r - R2 * 0.55));
  float flowA = 0.5 + 0.5 * sin(ang * 7.0 + r * 11.0 - tm * 3.0);
  float flow = flowA * flowA * flowA;
  flow *= smoothstep(0.18, 0.92, r) * (1.0 - smoothstep(0.98, 1.30, r));
  float flowB = 0.5 + 0.5 * sin(ang * 13.0 - r * 7.0 + tm * 2.2);
  float flowB2 = flowB * flowB;
  flow += 0.55 * (flowB2 * flowB2)
        * smoothstep(0.10, 0.75, r) * (1.0 - smoothstep(0.80, 1.15, r));
  flow *= (0.35 + 0.65 * (1.0 - smoothstep(0.42, 0.72, t)));
  float flowW = flow * 0.70;
  float up = -q.y;
  float awaken = smoothstep(0.30, 0.62, t);
  float pillar = exp(-(q.x * q.x) / 0.035);
  pillar *= smoothstep(-0.08, 0.18, up) * (1.0 - smoothstep(0.55, 1.05, up));
  pillar *= 0.35 + 0.65 * awaken;
  float s1 = max(0.0, 0.5 + 0.5 * sin(ang * 9.0 + r * 8.0 - tm * 3.5 + up * 3.0));
  float s2 = max(0.0, 0.5 + 0.5 * sin(ang * 15.0 - r * 5.0 + tm * 2.2 - up * 4.0));
  float s2sq = s2 * s2;
  float souls = s1 * s1 * s1 + 0.6 * (s2sq * s2sq);
  souls *= smoothstep(0.10, 0.35, r) * (1.0 - smoothstep(0.55, 0.95, r));
  souls *= smoothstep(-0.02, 0.22, up) * (1.0 - smoothstep(0.50, 0.92, up));
  souls *= 0.55 + 0.45 * awaken;
  float pulseD = (t - 0.825) / 0.075;
  float pulse = exp(-pulseD * pulseD);
  float coreRadius = mix(0.30, 0.20, rebirth) + 0.06 * pulse;
  float core = 1.0 - smoothstep(0.0, coreRadius, r);
  float shockR = 0.18 + 1.15 * smoothstep(0.80, 0.98, t);
  float shock = 1.0 - smoothstep(0.0, 0.045, abs(r - shockR));
  shock *= smoothstep(0.80, 0.85, t) * (1.0 - smoothstep(0.94, 1.0, t));
  float rayC = max(0.0, cos(ang * 9.0 + tm * 0.55));
  float rayC2 = rayC * rayC;
  float rayC4 = rayC2 * rayC2;
  float rayC8 = rayC4 * rayC4;
  float rays = rayC8 * rayC4;
  rays *= smoothstep(0.06, 0.55, r) * (1.0 - smoothstep(0.65, 1.15, r));
  rays *= 0.22 + 0.55 * pulse + 0.35 * rebirth;
  vec2 gp = q * 5.5;
  vec2 gi = floor(gp);
  vec2 gf = fract(gp) - 0.5;
  float dust = 0.0;
  for (int i = 0; i < 3; i += 1) {
    vec2 off = vec2(float(i) * 1.73, float(i) * 2.31);
    vec2 gio = gi + off;
    float h = biHash(gio);
    vec2 c = gf - (vec2(biHash(gio + 5.1), biHash(gio + 9.7)) - 0.5) * 0.7;
    float tw = 0.45 + 0.55 * sin(tm * 3.1 + h * 20.0);
    float cd = length(c);
    dust += (1.0 - smoothstep(0.0, 0.085, cd)) * step(0.80, h) * tw;
  }
  dust *= (0.45 + 0.9 * pulse);
  vec3 cDeath = vec3(0.34, 0.10, 0.56);
  vec3 cBlood = vec3(0.86, 0.10, 0.17);
  vec3 cPale  = vec3(1.00, 0.93, 0.96);
  vec3 cDeep  = vec3(0.012, 0.006, 0.026);
  float warm = smoothstep(0.50, 0.82, t);
  vec3 ringCol = mix(cDeath, cBlood, warm);
  ringCol = mix(ringCol, cPale, clamp(pulse * 0.85 + rebirth * 0.35, 0.0, 1.0));
  vec3 col = cDeep;
  float haze = 0.5 + 0.5 * sin(q.x * 3.2 + tm * 0.7) * sin(q.y * 2.7 - tm * 0.9);
  col += cDeath * (0.10 + 0.08 * haze) * (0.35 + 0.65 * (1.0 - smoothstep(0.2, 0.9, r)));
  col += ringCol * (ring * 1.65 + halo * 0.95 + ring2 * 0.65
                  + ticks * 0.65 + ticks2 * 0.55);
  col += mix(cDeath, cBlood, 0.45) * flowW;
  col += mix(cDeath, cPale, 0.35) * souls * 0.90;
  col += mix(cDeath, cBlood, 0.30) * pillar * 0.55;
  float pulseR = r / 0.30;
  col += cPale * (pulse * (0.95 + 0.85 * exp(-pulseR * pulseR))
                + shock * 0.95 + dust * 0.75
                + pillar * (0.20 + 0.35 * pulse) * 0.80);
  col += mix(cBlood, cPale, 0.55) * rays;
  vec3 coreCol = mix(vec3(0.004, 0.0, 0.008), cPale, clamp(pulse * 0.9, 0.0, 1.0));
  col = mix(col, coreCol, core * (0.88 - 0.55 * pulse));
  col = clamp(col, 0.0, 1.0);
  float bright = clamp(ring + halo + ring2 + ticks * 0.8 + ticks2 * 0.7 + flowW
                     + pulse * 1.4 + shock + rays * 0.8 + dust * 0.8 + core * 0.35
                     + pillar * 0.9 + souls * 0.75, 0.0, 1.0);
  float bgAlpha = 0.90 - 0.62 * smoothstep(0.26, 0.34, t);
  float alpha = max(bgAlpha, bright);
  alpha *= vis;
  alpha = clamp(alpha, 0.0, 1.0);
  return vec4(col, alpha);
}
