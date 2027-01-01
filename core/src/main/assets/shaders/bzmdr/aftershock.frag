// Magic Ling Pixel Dungeon by LingASDJ, GPLv3; split into small programs for Shattered Lab
uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;
uniform float uCell;
uniform vec4 uParams;
uniform vec4 uColors;
uniform vec4 uColors2;
vec4 bzMixRift(vec4 a, vec4 b) {
  float sum = a.a + b.a;
  if (sum < 0.001) return vec4(0.0);
  return vec4((a.rgb * a.a + b.rgb * b.a) / sum, clamp(sum, 0.0, 1.0));
}
vec4 bzAftershock(vec2 q, float R, float t, float tm) {
  float r = length(q);
  float ang = atan(q.y, q.x);
  float rn = max(abs(q.x), abs(q.y)) / max(R, 0.001);
  vec4 acc = vec4(0.0);
  for (int i = 0; i < 3; i += 1) {
    float fi = float(i);
    float tt = clamp((t - fi * 0.13) / 0.56, 0.0, 1.0);
    if (t > fi * 0.13 && tt < 1.0) {
      float rad = mix(0.50, 1.10, tt);
      float edge = exp(-((rn - rad) * (rn - rad)) / 0.020)
                  * (1.0 - smoothstep(0.55, 1.0, tt));
      float ticks = edge * step(0.52, fract(ang * (14.0 + fi * 5.0) + tm * 2.4 + fi * 0.7));
      float fd = (tt - 0.07) / 0.12;
      float flash = exp(-fd * fd);
      float core = exp(-(r * r) / (0.20 + fi * 0.04)) * flash;
      float armW = 0.045 + 0.015 * fi;
      float cross = (exp(-(q.y * q.y) / (armW * armW)) + exp(-(q.x * q.x) / (armW * armW)))
                  * (1.0 - smoothstep(R * 0.75, R * 1.05, max(abs(q.x), abs(q.y))))
                  * (1.0 - smoothstep(0.35, 0.9, tt));
      float a0 = clamp((edge * 0.85 + ticks * 0.40 + cross * 0.45 + core * 0.85)
                  * (1.0 - smoothstep(0.6, 1.0, tt)), 0.0, 1.0);
      vec3 c0 = uColors.rgb * (edge * 0.60 + ticks * 0.35 + cross * 0.30)
              + uColors2.rgb * (edge * 0.35 + ticks * 0.45 + cross * 0.55 + core * 0.85)
              + vec3(1.0) * (core * 0.35);
      acc = bzMixRift(acc, vec4(c0, a0));
    }
  }
  return acc;
}
vec4 effect(vec2 uv, vec2 local) {
  float tm = uTime;
  float t = clamp(uProgress, 0.0, 1.0);
  vec2 q = (local - uSize * 0.5) / max(uCell, 1.0);
  return bzAftershock(q, max(uParams.x, 0.5), t, tm);
}
