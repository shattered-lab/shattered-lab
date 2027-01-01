// Magic Ling Pixel Dungeon by LingASDJ, GPLv3; split into small programs for Shattered Lab
uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;
uniform float uCell;
uniform vec4 uParams;
uniform float uAim;
uniform vec4 uColors;
uniform vec4 uColors2;
float bzHash(vec2 p) {
  return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}
float bzRiftNoise(vec2 p) {
  vec2 i = floor(p);
  vec2 f = fract(p);
  f = f * f * (3.0 - 2.0 * f);
  float a = bzHash(i);
  float b = bzHash(i + vec2(1.0, 0.0));
  float c = bzHash(i + vec2(0.0, 1.0));
  float d = bzHash(i + vec2(1.0, 1.0));
  return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}
vec4 bzRiftTear(float along, float across, float halfLen, float seed, float t, float tm) {
  float x = clamp(along / max(halfLen, 0.001), -1.0, 1.0);
  float taper = sqrt(max(0.0, 1.0 - x * x));
  float open = sin(clamp(t, 0.0, 1.0) * 3.14159);
  if (open < 0.02) return vec4(0.0);
  float wobble = sin(along * 4.5 + seed * 5.0 + tm * 3.0) * 0.06
               + sin(along * 11.0 - seed * 3.0 - tm * 4.5) * 0.03;
  float seg = floor((x + 1.0) * 10.0);
  float jag = (bzHash(vec2(seg, seed + floor(tm * 16.0))) - 0.5) * 0.12;
  float ad = abs(across - (wobble + jag));
  float w = 0.22 * taper * (0.12 + 0.88 * open);
  float core = 1.0 - smoothstep(w * 0.45, w, ad);
  float dust = bzHash(vec2(floor(along * 9.0 + seed * 3.0), floor(across * 18.0 - tm * 6.0)));
  dust = smoothstep(0.86, 1.0, dust) * core;
  float edge = smoothstep(w * 0.45, w, ad) * (1.0 - smoothstep(w, w * 2.0 + 0.03, ad));
  float halo = (1.0 - smoothstep(0.0, 0.60, ad)) * taper * open;
  float rim = smoothstep(w * 0.92, w * 1.04, ad)
            * (1.0 - smoothstep(w * 1.04, w * 1.28, ad)) * taper * open;
  float sn = bzRiftNoise(vec2((across + seed) * 3.0, along * 1.6 + tm * 2.5));
  float streak = smoothstep(0.56, 0.9, sn);
  float side = smoothstep(w, w * 1.5 + 0.02, ad)
             * (1.0 - smoothstep(w * 3.2, w * 5.2 + 0.05, ad)) * taper * open;
  float flow = 0.6 + 0.4 * sin(along * 6.0 - tm * 9.0 + seed * 6.0);
  vec3 deep = vec3(0.015, 0.0, 0.05);
  vec3 purple = uColors.rgb;
  vec3 bright = uColors2.rgb;
  vec3 white = vec3(1.0, 0.95, 1.0);
  vec3 col = mix(deep, purple, smoothstep(w * 0.5, w * 0.95, ad));
  col += vec3(0.55, 0.35, 1.0) * dust * 0.9;
  col = mix(col, bright, edge * 0.85);
  col += white * (edge * edge * 0.55 * flow + rim * 1.1);
  col += purple * streak * side * 0.9;
  col += bright * halo * 0.22;
  float alpha = core * 0.96 + dust * 0.8 + edge * 0.72 + rim * 0.7
              + halo * 0.20 + streak * side * 0.5;
  alpha = clamp(alpha, 0.0, 1.0) * (1.0 - smoothstep(0.72, 1.0, t)) * open;
  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));
}
vec4 effect(vec2 uv, vec2 local) {
  float tm = uTime;
  float t = clamp(uProgress, 0.0, 1.0);
  vec2 p = floor(local - uSize * 0.5) / max(uCell, 1.0);
  float arm = max(uParams.x, 0.5);
  vec4 h = bzRiftTear(p.x, p.y, arm, uAim + 1.7, t, tm);
  vec4 v = bzRiftTear(p.y, p.x, arm, uAim + 4.3, t, tm);
  return vec4(clamp((h.rgb * h.a + v.rgb * v.a) / max(h.a + v.a, 0.001), 0.0, 1.0), clamp(max(h.a, v.a), 0.0, 1.0));
}
