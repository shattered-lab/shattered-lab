// Magic Ling Pixel Dungeon by LingASDJ, GPLv3; split into small programs for Shattered Lab
uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;
uniform float uCell;
uniform vec4 uParams;
uniform vec4 uColors;
uniform vec4 uColors2;
vec4 bzFinalStrike(vec2 q, float R, float isX, float t, float tm) {
  vec2 a = q;
  if (isX > 0.5) {
    a = vec2(q.x + q.y, q.x - q.y) * 0.70710678;
  }
  float u = abs(a.x);
  float v = abs(a.y);
  float w = R * 0.11;
  float armH = exp(-(v * v) / (w * w))
             * (1.0 - smoothstep(R * 0.78, R * 1.03, u))
             * smoothstep(0.0, 0.25, u);
  float armV = exp(-(u * u) / (w * w))
             * (1.0 - smoothstep(R * 0.78, R * 1.03, v))
             * smoothstep(0.0, 0.25, v);
  float blade = max(armH, armV);
  float wc = R * 0.035;
  float coreH = exp(-(v * v) / (wc * wc)) * (1.0 - smoothstep(R * 0.72, R * 1.0, u));
  float coreV = exp(-(u * u) / (wc * wc)) * (1.0 - smoothstep(R * 0.72, R * 1.0, v));
  float bladeCore = max(coreH, coreV);
  float r = length(q);
  float ang = atan(q.y, q.x);
  float ring = exp(-((r - R * 0.85) * (r - R * 0.85)) / 0.020);
  float rune = ring * step(0.52, fract(ang * 18.0 - tm * 2.6));
  float wave = clamp(t / 0.60, 0.0, 1.0);
  float sr = R * (0.15 + 0.92 * wave);
  float shock = exp(-((r - sr) * (r - sr)) / 0.020)
              * (1.0 - smoothstep(0.55, 1.0, t));
  float fd = (t - 0.05) / 0.10;
  float flash = exp(-fd * fd);
  float center = exp(-(r * r) / 0.14) * flash;
  float fade = smoothstep(0.0, 0.04, t) * (1.0 - smoothstep(0.62, 1.0, t));
  vec3 col = uColors.rgb * (blade * 0.55 + ring * 0.25 + shock * 0.35)
           + uColors2.rgb * (blade * 0.45 + bladeCore * 0.85 + rune * 0.35
               + shock * 0.35 + center * 0.80)
           + vec3(1.0) * (bladeCore * 0.55 + center * 0.40);
  float alpha = clamp(blade * 0.85 + bladeCore * 0.75 + ring * 0.30 + rune * 0.30
      + shock * 0.45 + center * 0.80, 0.0, 1.0) * fade;
  if (alpha < 0.004) return vec4(0.0);
  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));
}
vec4 effect(vec2 uv, vec2 local) {
  float tm = uTime;
  float t = clamp(uProgress, 0.0, 1.0);
  vec2 q = (local - uSize * 0.5) / max(uCell, 1.0);
  return bzFinalStrike(q, max(uParams.x, 0.5), uParams.y, t, tm);
}
