// Magic Ling Pixel Dungeon by LingASDJ, GPLv3; split into small programs for Shattered Lab
uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;
uniform float uCell;
uniform vec4 uParams;
uniform vec4 uColors;
uniform vec4 uColors2;
vec4 bzDoomsday(vec2 q, float hx, float hy, float t, float tm) {
  hx = max(hx, 0.5);
  hy = max(hy, 0.5);
  float nx = q.x / hx;
  float ny = q.y / hy;
  float rn = max(abs(nx), abs(ny));
  float inside = 1.0 - smoothstep(0.94, 1.01, rn);
  float r = length(q);
  float ang = atan(q.y, q.x);
  float R = min(hx, hy);
  float er = r / max(R * 0.58, 0.001);
  float blackSun = (1.0 - smoothstep(0.32, 0.62, er)) * inside;
  float eclipse = exp(-((er - 1.0) * (er - 1.0)) / 0.045) * inside;
  float coronaA = 0.5 + 0.5 * sin(ang * 9.0 + tm * 4.0);
  float corona = coronaA * coronaA * coronaA
               * exp(-((er - 1.18) * (er - 1.18)) / 0.22) * inside;
  float pillars = 0.0;
  for (int i = 0; i < 3; i += 1) {
    float fi = float(i);
    float xoff = (fi - 1.0) * hx * 0.58;
    float w = hx * (0.085 + 0.025 * fi);
    float fall = fract(t * 0.75 + fi * 0.23);
    float beam = exp(-((q.x - xoff) * (q.x - xoff)) / (w * w))
               * smoothstep(-hy, -hy * 0.35, q.y)
               * (1.0 - smoothstep(hy * 0.15, hy * 0.75, q.y));
    pillars += beam * (0.55 + 0.45 * fall);
  }
  pillars *= inside;
  float wave = clamp(t / 0.65, 0.0, 1.0);
  float sr = 0.12 + 0.95 * wave;
  float rr = length(vec2(nx, ny));
  float shock = exp(-((rr - sr) * (rr - sr)) / 0.025)
              * (1.0 - smoothstep(0.55, 1.0, t)) * 0.55;
  float crack = 1.0 - smoothstep(0.0, 0.075,
      abs(sin(ang * 8.0 + 0.35 * sin(ang * 17.0 + tm * 2.5))));
  crack *= smoothstep(0.18, 0.42, r) * (1.0 - smoothstep(R * 0.75, R * 1.05, r))
         * (1.0 - smoothstep(0.38, 0.92, t)) * inside;
  float fd = (t - 0.05) / 0.10;
  float flash = exp(-fd * fd);
  float core = exp(-(r * r) / (0.40 * R * R)) * flash;
  float fade = smoothstep(0.0, 0.05, t) * (1.0 - smoothstep(0.68, 1.0, t));
  vec3 deep = vec3(0.015, 0.0, 0.05);
  vec3 col = deep * blackSun * 0.90
           + uColors.rgb * (blackSun * 0.25 + eclipse * 0.65 + corona * 0.80
               + pillars * 0.55 + shock * 0.35 + crack * 0.35)
           + uColors2.rgb * (eclipse * 0.45 + corona * 0.55 + pillars * 0.65
               + shock * 0.40 + crack * 0.30 + core * 0.85);
  float alpha = clamp(blackSun * 0.85 + eclipse * 0.75 + corona * 0.60
      + pillars * 0.65 + shock * 0.45 + crack * 0.45 + core * 0.85,
      0.0, 1.0) * fade * inside;
  if (alpha < 0.004) return vec4(0.0);
  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));
}
vec4 effect(vec2 uv, vec2 local) {
  float tm = uTime;
  float t = clamp(uProgress, 0.0, 1.0);
  vec2 q = (local - uSize * 0.5) / max(uCell, 1.0);
  return bzDoomsday(q, uParams.x, uParams.y, t, tm);
}
