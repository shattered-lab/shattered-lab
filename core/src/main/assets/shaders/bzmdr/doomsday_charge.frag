// Magic Ling Pixel Dungeon by LingASDJ, GPLv3; split into small programs for Shattered Lab
uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;
uniform float uCell;
uniform vec4 uParams;
uniform vec4 uColors;
uniform vec4 uColors2;
vec4 bzDoomsdayCharge(vec2 q, float R, float t, float tm) {
  float r = length(q);
  float ang = atan(q.y, q.x);
  float ringR = R * 0.72;
  float ring = exp(-((r - ringR) * (r - ringR)) / 0.015);
  float rune = ring * step(0.55, fract(ang * 16.0 + tm * 3.0));
  float pillar = exp(-(q.x * q.x) / 0.05)
      * smoothstep(-R, -R * 0.20, q.y)
      * (1.0 - smoothstep(-0.05, 0.35, q.y));
  float stream = max(0.0, 0.5 + 0.5 * sin(ang * 8.0 + r * 5.0 + tm * 4.0));
  stream = stream * stream * stream
      * smoothstep(0.10, 0.25, r) * (1.0 - smoothstep(R * 0.60, R * 0.95, r));
  float core = exp(-(r * r) / 0.10) * (0.5 + 0.5 * sin(tm * 8.0));
  float fade = smoothstep(0.0, 0.08, t) * (1.0 - smoothstep(0.85, 1.0, t));
  vec3 col = uColors.rgb * (ring * 0.50 + stream * 0.60 + pillar * 0.40 + core * 0.30)
      + uColors2.rgb * (rune * 0.50 + stream * 0.35 + pillar * 0.35 + core * 0.80);
  float alpha = clamp(ring * 0.55 + rune * 0.45 + stream * 0.55 + pillar * 0.40
      + core * 0.80, 0.0, 1.0) * fade;
  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));
}
vec4 effect(vec2 uv, vec2 local) {
  float tm = uTime;
  float t = clamp(uProgress, 0.0, 1.0);
  vec2 q = (local - uSize * 0.5) / max(uCell, 1.0);
  return bzDoomsdayCharge(q, max(uParams.x, 0.8), t, tm);
}
