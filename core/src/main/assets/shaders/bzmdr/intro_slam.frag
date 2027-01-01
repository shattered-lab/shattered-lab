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
vec4 bzIntroSlam(vec2 q, float R, float t, float tm) {
  float r = length(q);
  float ax = abs(q.x);
  float ay = abs(q.y);
  float sq = max(ax, ay);
  float ang = atan(q.y, q.x);
  vec3 base = uColors.rgb;
  vec3 light = uColors2.rgb;
  vec3 bone = vec3(0.96, 0.90, 1.0);
  float edgeD = abs(sq - R);
  float edge = exp(-(edgeD * edgeD) / 0.012);
  float edgeSoft = exp(-(edgeD * edgeD) / 0.12);
  float edgeTick = step(0.48, fract(ang * 13.0 + tm * 2.4));
  float edgeRune = edge * edgeTick;
  float ringR = R * 0.66;
  float ringD = abs(r - ringR);
  float ring = exp(-(ringD * ringD) / 0.010);
  float ringTick = step(0.52, fract(ang * 20.0 - tm * 3.0));
  float rune = ring * ringTick;
  float wave = clamp(t / 0.62, 0.0, 1.0);
  float shockR = R * (0.08 + 0.92 * wave);
  float shock = exp(-((r - shockR) * (r - shockR)) / 0.035)
               * (1.0 - smoothstep(0.62, 1.0, t));
  float sqShock = exp(-((sq - shockR) * (sq - shockR)) / 0.040)
                * (1.0 - smoothstep(0.62, 1.0, t));
  float fd = (t - 0.05) / 0.11;
  float flash = exp(-fd * fd);
  float core = exp(-(r * r) / 0.22) * flash;
  float crossArm = (exp(-(q.y * q.y) / 0.018) + exp(-(q.x * q.x) / 0.018))
      * (1.0 - smoothstep(R * 0.86, R * 1.02, sq))
      * smoothstep(0.02, 0.30, t) * (1.0 - smoothstep(0.48, 0.92, t));
  float crackLine = 1.0 - smoothstep(0.0, 0.055,
      abs(sin(ang * 7.0 + 0.35 * sin(ang * 15.0 + tm * 3.0))));
  float cracks = crackLine
      * smoothstep(0.15, 0.45, r) * (1.0 - smoothstep(R * 0.86, R, r))
      * (1.0 - smoothstep(0.35, 0.95, t));
  vec2 gp = q * 3.2;
  vec2 gi = floor(gp);
  vec2 gf = fract(gp) - 0.5;
  float eh = bzHash(gi + vec2(floor(tm * 7.0), floor(tm * 4.0)));
  float ember = (1.0 - smoothstep(0.0, 0.16, length(gf))) * step(0.80, eh);
  ember *= smoothstep(0.15, 0.40, r) * (1.0 - smoothstep(R * 0.80, R, sq));
  ember *= 0.5 + 0.5 * sin(tm * 11.0 + eh * 25.0);
  float pillar = exp(-(q.x * q.x) / 0.030)
      * smoothstep(-R, -R * 0.25, q.y)
      * (1.0 - smoothstep(-0.05, 0.30, q.y));
  pillar *= (1.0 - smoothstep(0.55, 0.95, t));
  float fade = smoothstep(0.0, 0.04, t) * (1.0 - smoothstep(0.64, 1.0, t));
  vec3 col = base * (edge * 0.65 + edgeSoft * 0.18 + rune * 0.55
      + ring * 0.50 + shock * 0.55 + sqShock * 0.45 + crossArm * 0.45
      + cracks * 0.42 + ember * 0.30 + pillar * 0.35 + core * 0.35);
  col += light * (edgeRune * 0.65 + rune * 0.40 + shock * 0.55
      + sqShock * 0.45 + cracks * 0.30 + ember * 0.45 + core * 0.85);
  col += bone * (core * 0.45 + crossArm * 0.35 + shock * 0.18);
  float alpha = clamp(edge * 0.85 + edgeSoft * 0.22 + edgeRune * 0.55
      + rune * 0.45 + ring * 0.40 + shock * 0.70 + sqShock * 0.55
      + core * 0.95 + crossArm * 0.55 + cracks * 0.45 + ember * 0.45
      + pillar * 0.30, 0.0, 1.0);
  alpha *= fade;
  if (alpha < 0.004) return vec4(0.0);
  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));
}
vec4 effect(vec2 uv, vec2 local) {
  float tm = uTime;
  float t = clamp(uProgress, 0.0, 1.0);
  vec2 q = (local - uSize * 0.5) / max(uCell, 1.0);
  return bzIntroSlam(q, max(uParams.x, 2.0), t, tm);
}
