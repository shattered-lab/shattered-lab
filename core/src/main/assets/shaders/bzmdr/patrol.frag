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
vec4 bzPatrolWarp(vec2 q, float appear, float R, float t, float tm) {
  float r = length(q);
  float ang = atan(q.y, q.x);
  vec3 base = uColors.rgb;
  vec3 light = uColors2.rgb;
  vec3 bone = vec3(0.95, 0.90, 1.0);
  float k = mix(1.0 - t, t, step(0.5, appear));
  float rr = R * (0.12 + 0.88 * k);
  float d = abs(r - rr);
  float ring = exp(-(d * d) / 0.025);
  float innerD = abs(r - rr * 0.55);
  float ring2 = exp(-(innerD * innerD) / 0.020) * 0.55;
  float slit = exp(-(q.x * q.x) / 0.012) * (1.0 - smoothstep(R * 0.75, R, abs(q.y)));
  float ringRune = exp(-((r - R * 0.58) * (r - R * 0.58)) / 0.008)
                 * step(0.55, fract(ang * 12.0 + tm * 3.0));
  float bars = 0.0;
  float slice = floor(q.y * 6.0 + tm * 12.0);
  float bar = step(0.78, bzHash(vec2(slice, floor(tm * 20.0))));
  bars = bar * exp(-(q.x * q.x) / 0.09) * (1.0 - smoothstep(R * 0.80, R, abs(q.y)));
  float fd = (t - 0.06) / 0.10;
  float flash = exp(-fd * fd);
  float core = exp(-(r * r) / 0.14) * flash;
  vec2 gp = q * 3.0;
  vec2 gi = floor(gp);
  vec2 gf = fract(gp) - 0.5;
  float eh = bzHash(gi + floor(tm * 7.0));
  float ember = (1.0 - smoothstep(0.0, 0.16, length(gf))) * step(0.84, eh);
  ember *= smoothstep(0.12, 0.30, r) * (1.0 - smoothstep(R * 0.80, R, r));
  ember *= 0.5 + 0.5 * sin(tm * 11.0 + eh * 25.0);
  float fade = smoothstep(0.0, 0.05, t) * (1.0 - smoothstep(0.64, 1.0, t));
  vec3 col = base * (ring * 0.55 + ring2 * 0.45 + slit * 0.65 + ringRune * 0.45
      + bars * 0.35 + core * 0.30);
  col += light * (ring * 0.45 + slit * 0.55 + ringRune * 0.35 + bars * 0.25
      + ember * 0.35 + core * 0.85);
  col += bone * (core * 0.30 + slit * 0.15);
  float alpha = clamp(ring * 0.75 + ring2 * 0.50 + slit * 0.65 + ringRune * 0.40
      + bars * 0.30 + core * 0.90 + ember * 0.40, 0.0, 1.0);
  alpha *= fade;
  if (alpha < 0.004) return vec4(0.0);
  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));
}
vec4 effect(vec2 uv, vec2 local) {
  float tm = uTime;
  float t = clamp(uProgress, 0.0, 1.0);
  vec2 q = (local - uSize * 0.5) / max(uCell, 1.0);
  return bzPatrolWarp(q, uParams.y, max(uParams.x, 1.0), t, tm);
}
