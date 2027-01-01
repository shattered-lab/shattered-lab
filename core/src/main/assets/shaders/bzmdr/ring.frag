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
vec4 effect(vec2 uv, vec2 local) {
  float tm = uTime;
  float t = clamp(uProgress, 0.0, 1.0);
  vec2 q = (local - uSize * 0.5) / max(uCell, 1.0);
  float r = length(q);
  float R = uParams.y;
  float d = r - R;
  float d2 = r - mix(uParams.x, uParams.y, 0.55);
  float line = exp(-(d * d) / 0.0225);
  float line2 = exp(-(d2 * d2) / 0.0225) * 0.55;
  float soft = exp(-(d * d) / 0.3000) * 0.35;
  float sd = r - R * (0.30 + 0.85 * t);
  float shock = exp(-(sd * sd) / 0.0225) * (1.0 - smoothstep(0.35, 1.0, t));
  float fd = (t - 0.08) / 0.12;
  float center = exp(-(r * r) / 0.4900) * exp(-fd * fd);
  float pulse = 0.85 + 0.15 * sin(tm * 6.0 + r * 2.0);
  float grain = 0.88 + 0.12 * bzHash(floor(local / 2.0));
  vec3 col = uColors.rgb * (line * 0.75 + line2 * 0.55 + shock * 0.45 + soft * 0.15)
           + uColors2.rgb * (line * 0.35 + center + shock * 0.15);
  float a = clamp((line * 0.95 + line2 * 0.65 + shock * 0.55 + soft * 0.15 + center * 0.95) * pulse, 0.0, 1.0);
  a *= smoothstep(0.0, 0.03, t) * (1.0 - smoothstep(0.40, 1.0, t)) * grain;
  return vec4(clamp(col, 0.0, 1.0), clamp(a, 0.0, 1.0));
}
