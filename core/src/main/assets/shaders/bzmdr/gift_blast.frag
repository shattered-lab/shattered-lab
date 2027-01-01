// Magic Ling Pixel Dungeon by LingASDJ, GPLv3; split into small programs for Shattered Lab
uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;
uniform float uCell;
uniform vec4 uParams;

vec4 effect(vec2 uv, vec2 local) {
  float tm = uTime;
  float t = clamp(uProgress, 0.0, 1.0);
  vec2 q = (local - uSize * 0.5) / max(uCell, 1.0);
  float R = max(uParams.x, 1.0);
  float r = length(q);
  float ang = atan(q.y, q.x);
  float rn = max(abs(q.x), abs(q.y)) / R;
  float inside = 1.0 - smoothstep(0.96, 1.04, rn);
  float wave = clamp(t / 0.65, 0.0, 1.0);
  float sr = R * (0.10 + 0.92 * wave);
  float late = 1.0 - smoothstep(0.55, 1.0, t);
  float shock = exp(-((r - sr) * (r - sr)) / 0.06) * late;
  float shock2 = exp(-((r - sr * 0.62) * (r - sr * 0.62)) / 0.04) * late * 0.55;
  float fd = (t - 0.05) / 0.10;
  float core = exp(-(r * r) / 0.60) * exp(-fd * fd);
  float over = 1.0 - smoothstep(0.60, 1.0, t);
  float dark = smoothstep(0.0, 0.5, wave) * over * inside * 0.18;
  float ticks = exp(-((r - R * 0.78) * (r - R * 0.78)) / 0.04) * over * step(0.55, fract(ang * 18.0 + tm * 2.0));
  vec3 danger = mix(vec3(0.35, 0.05, 0.30), vec3(0.55, 0.12, 0.75), 0.5 + 0.5 * sin(tm * 5.0));
  float a = clamp(shock * 0.70 + shock2 * 0.45 + core * 0.75 + dark + ticks * 0.35, 0.0, 1.0);
  vec3 col = danger * a + vec3(1.0) * core * 0.20;
  float alpha = clamp(a + core * 0.15, 0.0, 1.0);
  if (alpha < 0.004) return vec4(0.0);
  return vec4(clamp(col / max(alpha, 0.001), 0.0, 1.0), alpha);
}
