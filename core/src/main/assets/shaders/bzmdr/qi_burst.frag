// Magic Ling Pixel Dungeon by LingASDJ, GPLv3; split into small programs for Shattered Lab
uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;
uniform float uCell;
uniform vec4 uParams;
uniform vec4 uColors;
uniform vec4 uColors2;
float bzHash(vec2 p) {
  return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}
vec4 bzQiBurst(vec2 q, float hx, float hy, float t, float tm) {
  hx = max(hx, 1.0);
  hy = max(hy, 1.0);
  vec2 n = q / vec2(hx, hy);
  float rn = max(abs(n.x), abs(n.y));
  float ang = atan(q.y, q.x);
  float r = length(q);
  vec3 base = uColors.rgb;
  vec3 light = uColors2.rgb;
  vec3 bone = vec3(0.95, 0.90, 1.0);
  float inside = 1.0 - smoothstep(0.96, 1.04, rn);
  float edgeD = rn - 1.0;
  float edge = exp(-(edgeD * edgeD) / 0.006);
  float edgeSoft = exp(-(edgeD * edgeD) / 0.06) * 0.35;
  float ticks = edge * step(0.55, fract(ang * 14.0 - tm * 2.6));
  float d1 = abs(n.x - n.y);
  float d2 = abs(n.x + n.y);
  float blade = max(exp(-(d1 * d1) / 0.005), exp(-(d2 * d2) / 0.005)) * inside;
  float crossBand = (exp(-(n.x * n.x) / 0.020) + exp(-(n.y * n.y) / 0.020)) * inside * 0.55;
  float wave = clamp(t / 0.62, 0.0, 1.0);
  float longPos = mix(n.y, n.x, step(hy, hx));
  float sweepPos = mix(-0.95, 0.95, wave);
  float sweep = exp(-((longPos - sweepPos) * (longPos - sweepPos)) / 0.035) * inside;
  float sr = 0.18 + 0.88 * wave;
  float rectShock = exp(-((rn - sr) * (rn - sr)) / 0.022)
                  * (1.0 - smoothstep(0.62, 1.0, t));
  float maxHalf = max(hx, hy);
  float circleShock = exp(-((r - maxHalf * sr) * (r - maxHalf * sr)) / 0.025)
                    * (1.0 - smoothstep(0.62, 1.0, t)) * 0.55;
  float fd = (t - 0.05) / 0.11;
  float flash = exp(-fd * fd);
  float core = exp(-(r * r) / 0.35) * flash * inside;
  vec2 gp = q * 3.0;
  vec2 gi = floor(gp);
  vec2 gf = fract(gp) - 0.5;
  float eh = bzHash(gi + floor(tm * 7.0));
  float ember = (1.0 - smoothstep(0.0, 0.16, length(gf))) * step(0.82, eh);
  ember *= smoothstep(0.12, 0.30, r) * inside;
  ember *= 0.5 + 0.5 * sin(tm * 11.0 + eh * 25.0);
  float slashFade = smoothstep(0.0, 0.06, t) * (1.0 - smoothstep(0.38, 0.78, t));
  float fade = smoothstep(0.0, 0.05, t) * (1.0 - smoothstep(0.64, 1.0, t));
  vec3 col = base * (edge * 0.60 + edgeSoft * 0.35 + blade * 0.75 * slashFade
      + crossBand * 0.55 * slashFade + sweep * 0.55 + rectShock * 0.55
      + circleShock * 0.35 + core * 0.25);
  col += light * (edge * 0.25 + ticks * 0.50 + blade * 0.65 * slashFade
      + crossBand * 0.40 * slashFade + sweep * 0.45 + rectShock * 0.50
      + circleShock * 0.30 + ember * 0.35 + core * 0.85);
  col += bone * (blade * 0.22 * slashFade + core * 0.35);
  float alpha = clamp(edge * 0.85 + edgeSoft * 0.35 + ticks * 0.50
      + blade * 0.85 * slashFade + crossBand * 0.50 * slashFade + sweep * 0.55
      + rectShock * 0.70 + circleShock * 0.35 + core * 0.90 + ember * 0.40,
      0.0, 1.0);
  alpha *= fade;
  if (alpha < 0.004) return vec4(0.0);
  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));
}
vec4 effect(vec2 uv, vec2 local) {
  float tm = uTime;
  float t = clamp(uProgress, 0.0, 1.0);
  vec2 q = (local - uSize * 0.5) / max(uCell, 1.0);
  return bzQiBurst(q, uParams.x, uParams.y, t, tm);
}
