// Magic Ling Pixel Dungeon by LingASDJ, GPLv3; split into small programs for Shattered Lab
uniform float uTime;
uniform vec2 uSize;
uniform vec4 uParams;
uniform vec4 uColors;
uniform vec4 uColors2;
float p2Hash(vec2 p) {
  return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}
vec4 effect(vec2 uv, vec2 local) {
  float tm = uTime;
  float e = clamp(uParams.x, 0.0, 1.0);
  float d = clamp(uParams.y, 0.0, 1.0);
  float sh = clamp(uParams.z, 0.0, 1.0);
  vec2 p = (local - uSize * 0.5) / max(min(uSize.x, uSize.y), 1.0);
  float r = length(p);
  float ang = atan(p.y, p.x);
  float up = -p.y;
  float r2 = r * r;
  vec3 base = uColors.rgb;
  vec3 light = uColors2.rgb;
  vec3 accent = vec3(0.83, 0.36, 1.0);
  float s1 = max(0.0, 0.5 + 0.5 * sin(ang * 9.0 + r * 13.0 + tm * 4.0));
  float s2 = max(0.0, 0.5 + 0.5 * sin(ang * 15.0 - r * 8.0 - tm * 3.0));
  float s3 = max(0.0, 0.5 + 0.5 * sin(ang * 23.0 + r * 17.0 + tm * 5.0));
  float s2sq = s2 * s2;
  float streams = s1 * s1 * s1 + 0.6 * (s2sq * s2sq) + 0.35 * s3 * s3 * s3;
  streams *= smoothstep(0.10, 0.22, r) * (1.0 - smoothstep(0.38, 0.68, r));
  float rings = 0.0;
  for (int i = 0; i < 3; i += 1) {
    float fi = float(i);
    float ph = fract(tm * 0.55 + fi * 0.33);
    float R = mix(0.62, 0.07, ph);
    float w = 0.010 + 0.008 * (1.0 - ph);
    rings += (1.0 - smoothstep(0.0, w, abs(r - R))) * (1.0 - ph) * (1.0 - fi * 0.2);
  }
  float runeR1 = 0.36 + 0.02 * sin(tm * 1.7);
  float runeBand1 = 1.0 - smoothstep(0.0, 0.011 + 0.004 * sin(tm * 3.0), abs(r - runeR1));
  float runeTick1 = step(0.50, fract(ang * 18.0 + tm * 0.8));
  float rune1 = runeBand1 * runeTick1;
  float runeR2 = 0.46 + 0.015 * sin(tm * 1.2 + 1.0);
  float runeBand2 = 1.0 - smoothstep(0.0, 0.008, abs(r - runeR2));
  float runeTick2 = step(0.62, fract(ang * 30.0 - tm * 1.2));
  float rune2 = runeBand2 * runeTick2;
  float wAng = ang + 0.35 * sin(r * 6.0 - tm * 2.0);
  float w1 = max(0.0, 0.5 + 0.5 * sin(wAng * 8.0 + r * 4.0 - tm * 5.0));
  float w2 = max(0.0, 0.5 + 0.5 * sin(wAng * 13.0 - r * 3.0 + tm * 4.0));
  float w2sq = w2 * w2;
  float soulsUp = w1 * w1 * w1 + 0.6 * (w2sq * w2sq);
  soulsUp *= smoothstep(-0.55, -0.15, p.y) * (1.0 - smoothstep(0.15, 0.45, p.y));
  soulsUp *= smoothstep(0.14, 0.28, r) * (1.0 - smoothstep(0.62, 0.86, r));
  float ghostD = r - 0.30;
  float ghost = exp(-(ghostD * ghostD) / 0.030)
              * (0.5 + 0.5 * sin(ang * 11.0 - tm * 6.0));
  vec2 gp = p * 22.0;
  vec2 gi = floor(gp);
  vec2 gf = fract(gp) - 0.5;
  float eh = p2Hash(gi + floor(tm * 8.0));
  float ember = (1.0 - smoothstep(0.0, 0.16, length(gf))) * step(0.86, eh);
  ember *= smoothstep(0.12, 0.30, r) * (1.0 - smoothstep(0.56, 0.86, r));
  ember *= 0.5 + 0.5 * sin(tm * 9.0 + eh * 30.0);
  float beamW = 0.055;
  float beam = exp(-(p.x * p.x) / (beamW * beamW));
  beam *= smoothstep(-0.45, 0.15, up) * (1.0 - smoothstep(0.25, 0.80, up));
  float coreGlow = exp(-r2 / 0.012);
  float core = coreGlow * smoothstep(0.04, 0.13, r);
  float eA = clamp((streams * 0.55 + rings * 0.55 + rune1 * 0.65 + rune2 * 0.45
                    + soulsUp * 0.50 + ghost * 0.28 + ember * 0.45
                    + beam * 0.22 + core * 0.70) * e, 0.0, 0.85);
  eA *= 0.78 + 0.22 * sin(tm * 7.0);
  vec3 bone = vec3(0.95, 0.88, 1.0);
  vec3 eCol = mix(base, light, clamp(streams * 0.45 + rings * 0.3 + rune1 * 0.55
                    + soulsUp * 0.35 + core * 0.8 + ember * 0.5, 0.0, 1.0));
  eCol = mix(eCol, bone, clamp(rune2 * 0.35 + ember * 0.45 + ghost * 0.3, 0.0, 1.0));
  eCol = mix(eCol, accent, clamp(core * 0.25 + rune1 * 0.15, 0.0, 1.0));
  float wave = sin(p.y * 38.0 + sin(p.x * 8.0 + tm * 5.0) * 2.0 + tm * 11.0);
  float rip = sin(r * 48.0 - tm * 14.0);
  float slice = floor((p.y + 0.5) * 26.0);
  float shf = p2Hash(vec2(slice, floor(tm * 18.0)));
  float glitch = step(0.82, shf);
  float dA = d * clamp(0.035 + 0.085 * abs(wave) + 0.055 * glitch
                    + 0.075 * smoothstep(0.86, 1.0, rip), 0.0, 0.34);
  vec3 dCol = mix(base, light, 0.55 + 0.45 * rip);
  float sA = 0.0;
  vec3 sCol = light;
  if (sh > 0.001 && sh < 1.0) {
    float R = mix(0.05, 1.25, sh);
    float w = mix(0.050, 0.016, sh);
    float ring1 = (1.0 - smoothstep(0.0, w, abs(r - R))) * (1.0 - sh);
    float ring2 = (1.0 - smoothstep(0.0, w * 0.7, abs(r - R * 0.72))) * (1.0 - sh) * 0.55;
    float blast = coreGlow * (1.0 - smoothstep(0.0, 0.25, sh)) * 0.8;
    float crackSeed = p2Hash(vec2(floor(ang * 12.0), 5.0));
    float crack = step(0.55, crackSeed)
                * smoothstep(0.10, 0.24, r) * (1.0 - smoothstep(R * 0.90, R * 1.02, r))
                * (1.0 - smoothstep(0.45, 0.95, sh));
    crack *= 0.6 + 0.4 * sin(ang * 40.0 + tm * 8.0);
    sA = clamp(ring1 + ring2 + blast + crack * 0.65, 0.0, 1.0);
    sCol = mix(light, vec3(1.0, 0.95, 1.0),
            clamp(ring1 * 0.6 + blast * 0.5 + crack * 0.5, 0.0, 1.0));
  }
  vec3 col = eCol * eA + dCol * dA + sCol * sA;
  float alpha = eA + dA + sA;
  if (alpha <= 0.001) return vec4(0.0);
  col /= max(alpha, 0.001);
  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));
}
