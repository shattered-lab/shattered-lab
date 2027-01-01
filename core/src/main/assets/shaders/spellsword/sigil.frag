// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), demonic_will.glsl
uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;
uniform vec4 uParams;
float dwSeg(vec2 p, vec2 a, vec2 b) {
  vec2 pa = p - a;
  vec2 ba = b - a;
  float h = clamp(dot(pa, ba) / max(0.0001, dot(ba, ba)), 0.0, 1.0);
  return length(pa - ba * h);
}
vec4 dwSigil(vec2 uv) {
  vec2 p = (uv - 0.5) * 2.0;
  float r = length(p);
  if (r > 1.0) {
    return vec4(0.0);
  }

  float ang = atan(p.y, p.x) + uTime * 0.4;
  float seg = 1.0471976;
  float a = mod(ang + seg * 0.5, seg) - seg * 0.5;
  vec2 s = vec2(r * cos(a), abs(r * sin(a)));

  float d = 1e5;

  float hx = abs(r * cos(a));
  float hy = abs(r * sin(a));
  float hex = max(hx, hx * 0.5 + hy * 0.8660254);
  d = min(d, abs(hex - 0.20) - 0.020);

  d = min(d, dwSeg(s, vec2(0.0, 0.0), vec2(0.80, 0.0)) - 0.022);

  d = min(d, dwSeg(s, vec2(0.34, 0.0), vec2(0.46, 0.19)) - 0.016);
  d = min(d, dwSeg(s, vec2(0.56, 0.0), vec2(0.68, 0.16)) - 0.016);

  vec2 qa = s - vec2(0.52, 0.22);
  d = min(d, abs(abs(qa.x) + abs(qa.y) - 0.10) - 0.016);
  vec2 qb = s - vec2(0.75, 0.19);
  d = min(d, abs(abs(qb.x) + abs(qb.y) - 0.08) - 0.015);

  vec2 qe = s - vec2(0.82, 0.0);
  d = min(d, abs(abs(qe.x) + abs(qe.y) - 0.12) - 0.018);

  vec2 qc = s - vec2(0.32, 0.0);
  d = min(d, abs(abs(qc.x) + abs(qc.y) - 0.14) - 0.016);

  float body = 1.0 - smoothstep(0.006, 0.024, d);
  float glow = 1.0 - smoothstep(0.020, 0.075, d);

  float pulse = 0.85 + 0.15 * sin(uTime * 2.5);
  float alpha = (body * 0.90 + glow * 0.15) * pulse;

  vec3 white = vec3(1.00, 1.00, 1.00);
  vec3 ice = vec3(0.82, 0.95, 1.00);
  vec3 blue = vec3(0.35, 0.70, 1.00);

  float grad = smoothstep(0.0, 0.9, r);
  vec3 col = mix(ice, blue, grad);
  col = mix(col, white, body * (1.0 - grad) * 0.5);
  col += blue * glow * 0.18;

  return vec4(col, clamp(alpha, 0.0, 1.0));
}
vec4 effect(vec2 uv, vec2 xy) {
  return dwSigil(uv);
}
