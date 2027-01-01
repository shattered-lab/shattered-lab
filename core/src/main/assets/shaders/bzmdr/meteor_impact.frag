// Magic Ling Pixel Dungeon by LingASDJ, GPLv3; split into small programs for Shattered Lab
uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;
uniform float uCell;
uniform vec4 uParams;
float bzHash(vec2 p) {
  return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}
vec4 bzMeteorImpact(vec2 q, float R, float t, float tm) {
  float r = length(q);
  float ang = atan(q.y, q.x);
  vec3 base = vec3(0.06, 0.46, 0.38);
  vec3 light = vec3(0.38, 1.0, 0.82);
  vec3 bone = vec3(1.0, 1.0, 1.0);
  float wave = clamp(t / 0.65, 0.0, 1.0);
  float sr = R * (0.12 + 0.95 * wave);
  float shock = exp(-((r - sr) * (r - sr)) / 0.020)
              * (1.0 - smoothstep(0.60, 1.0, t));
  float shock2 = exp(-((r - sr * 0.55) * (r - sr * 0.55)) / 0.016)
               * (1.0 - smoothstep(0.60, 1.0, t)) * 0.60;
  float fd = (t - 0.04) / 0.09;
  float flash = exp(-fd * fd);
  float core = exp(-(r * r) / 0.16) * flash;
  float spokes = 1.0 - smoothstep(0.0, 0.07, abs(sin(ang * 9.0 + 0.25 * sin(tm * 6.0))));
  spokes *= smoothstep(0.10, 0.28, r) * (1.0 - smoothstep(R * 0.85, R, r))
          * (1.0 - smoothstep(0.30, 0.90, t));
  float star = (exp(-(q.y * q.y) / 0.024) + exp(-(q.x * q.x) / 0.024))
             * (1.0 - smoothstep(R * 0.80, R * 1.02, max(abs(q.x), abs(q.y))))
             * smoothstep(0.02, 0.18, t) * (1.0 - smoothstep(0.38, 0.85, t));
  vec2 gp = q * 3.2;
  vec2 gi = floor(gp);
  vec2 gf = fract(gp) - 0.5;
  float eh = bzHash(gi + floor(tm * 9.0));
  float ember = (1.0 - smoothstep(0.0, 0.16, length(gf))) * step(0.80, eh);
  ember *= smoothstep(0.10, 0.30, r) * (1.0 - smoothstep(R * 0.82, R, r));
  ember *= 0.5 + 0.5 * sin(tm * 12.0 + eh * 25.0);
  float fade = smoothstep(0.0, 0.04, t) * (1.0 - smoothstep(0.68, 1.0, t));
  vec3 col = base * (shock * 0.55 + shock2 * 0.40 + spokes * 0.55 + star * 0.45
      + core * 0.30 + ember * 0.30);
  col += light * (shock * 0.55 + shock2 * 0.35 + spokes * 0.50 + star * 0.40
      + ember * 0.40 + core * 0.85);
  col += bone * (core * 0.45 + star * 0.30);
  float alpha = clamp(shock * 0.75 + shock2 * 0.50 + spokes * 0.60 + star * 0.55
      + core * 0.95 + ember * 0.40, 0.0, 1.0) * fade;
  if (alpha < 0.004) return vec4(0.0);
  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));
}
vec4 effect(vec2 uv, vec2 local) {
  float tm = uTime;
  float t = clamp(uProgress, 0.0, 1.0);
  vec2 q = (local - uSize * 0.5) / max(uCell, 1.0);
  return bzMeteorImpact(q, max(uParams.x, 0.8), t, tm);
}
