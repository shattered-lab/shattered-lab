// Magic Ling Pixel Dungeon by LingASDJ, GPLv3; split into small programs for Shattered Lab
uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;
uniform float uCell;
uniform float uAim;
uniform vec4 uColors;
uniform vec4 uColors2;
vec4 bzSlashImpact(vec2 q, float ang, float t) {
  if (length(q) > 1.45) return vec4(0.0);
  float fade = 1.0 - smoothstep(0.62, 1.0, t);
  if (fade <= 0.001) return vec4(0.0);
  float r = length(q);
  vec2 dir1 = vec2(cos(ang), sin(ang));
  float x1 = dot(q, dir1) / 1.10;
  float y1 = dot(q, vec2(-dir1.y, dir1.x)) / 0.62;
  float taper1 = clamp(1.0 - x1 * x1, 0.0, 1.0);
  float curve1 = 0.32 * taper1;
  float d1 = abs(y1 - curve1);
  float hw1 = 0.10 + 0.30 * taper1;
  float b1 = 1.0 - smoothstep(hw1 * 0.50, hw1, d1);
  float c1 = 1.0 - smoothstep(0.0, hw1 * 0.55, d1);
  float g1 = 1.0 - smoothstep(0.0, hw1 * 2.2, d1);
  float sw1 = mix(-1.25, 1.25, clamp(t * 2.4, 0.0, 1.0));
  float rv1 = 1.0 - smoothstep(sw1 - 0.18, sw1 + 0.10, x1);
  float ld1 = (x1 - sw1) / 0.07;
  float lead1 = exp(-ld1 * ld1) * rv1;
  b1 *= rv1; c1 *= rv1; g1 *= rv1;
  float ang2 = ang + 0.95;
  vec2 dir2 = vec2(cos(ang2), sin(ang2));
  float x2 = dot(q, dir2) / 0.95;
  float y2 = dot(q, vec2(-dir2.y, dir2.x)) / 0.55;
  float taper2 = clamp(1.0 - x2 * x2, 0.0, 1.0);
  float curve2 = 0.28 * taper2;
  float d2 = abs(y2 - curve2);
  float hw2 = 0.08 + 0.26 * taper2;
  float b2 = 1.0 - smoothstep(hw2 * 0.50, hw2, d2);
  float c2 = 1.0 - smoothstep(0.0, hw2 * 0.55, d2);
  float g2 = 1.0 - smoothstep(0.0, hw2 * 2.0, d2);
  float sw2 = mix(-1.25, 1.25, clamp((t - 0.20) * 2.6, 0.0, 1.0));
  float rv2 = 1.0 - smoothstep(sw2 - 0.16, sw2 + 0.10, x2);
  float ld2 = (x2 - sw2) / 0.06;
  float lead2 = exp(-ld2 * ld2) * rv2;
  b2 *= rv2; c2 *= rv2; g2 *= rv2;
  float body = max(b1, b2);
  float core = max(c1, c2);
  float glow = max(g1, g2);
  float lead = max(lead1, lead2);
  float trail = max(smoothstep(sw1 - 0.70, sw1, x1) * rv1,
                    smoothstep(sw2 - 0.60, sw2, x2) * rv2);
  float fd = (t - 0.10) / 0.10;
  float flash = exp(-fd * fd) * exp(-(r * r) / (0.70 * 0.70));
  float ringR = mix(0.22, 1.20, clamp(t * 1.7, 0.0, 1.0));
  float ring = (1.0 - smoothstep(0.0, 0.055, abs(r - ringR))) * (1.0 - smoothstep(0.50, 0.95, t));
  float angP = atan(q.y, q.x);
  float spokes = 0.5 + 0.5 * sin(angP * 9.0 + ang * 2.0);
  float rays = smoothstep(0.93, 1.0, spokes) * smoothstep(0.12, 0.32, r)
             * (1.0 - smoothstep(0.70, 1.20, r)) * (1.0 - smoothstep(0.35, 0.85, t));
  vec3 deep = vec3(0.020, 0.0, 0.060);
  vec3 purple = uColors.rgb;
  vec3 light = uColors2.rgb;
  vec3 white = vec3(1.0, 0.94, 1.0);
  vec3 col = deep;
  col = mix(col, purple, body);
  col = mix(col, light, core * 0.92);
  col += purple * (trail * 0.35 + ring * 0.85 + rays * 0.75);
  col += light * (glow * 0.22 + flash * 0.95);
  col += white * (core * core * 0.45 + lead * 1.0 + flash * 0.35);
  float a = body * 0.98 + core * 0.10 + glow * 0.32 + lead * 0.65
          + ring * 0.55 + rays * 0.55 + flash * 0.85 + trail * 0.18;
  a = clamp(a, 0.0, 1.0) * fade;
  return vec4(clamp(col, 0.0, 1.0), clamp(a, 0.0, 1.0));
}
vec4 effect(vec2 uv, vec2 local) {
  float tm = uTime;
  float t = clamp(uProgress, 0.0, 1.0);
  vec2 q = (local - uSize * 0.5) / max(uCell, 1.0);
  q = (floor(q * uCell) + 0.5) / uCell;
  return bzSlashImpact(q, uAim, t);
}
