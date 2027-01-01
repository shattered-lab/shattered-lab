// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), frost_shell.glsl
uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;
uniform vec4 uParams;
float frostHash(vec2 p) {
  p = fract(p * vec2(123.34, 456.21));
  p += dot(p, p + 45.32);
  return fract(p.x * p.y);
}
float frostNoise(vec2 p) {
  vec2 i = floor(p);
  vec2 f = fract(p);
  f = f * f * (3.0 - 2.0 * f);
  float a = frostHash(i);
  float b = frostHash(i + vec2(1.0, 0.0));
  float c = frostHash(i + vec2(0.0, 1.0));
  float d = frostHash(i + vec2(1.0, 1.0));
  return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}
vec4 effect(vec2 uv, vec2 xy) {

  vec2 quv = (floor(uv * uSize) + 0.5) / uSize;

  float aspect = uSize.x / max(1.0, uSize.y);
  vec2 p = (quv - 0.5) * vec2(aspect, 1.0) * 2.0;

  vec2 e = p / vec2(0.92, 0.98);
  float er = length(e);
  float ang = atan(e.y, e.x);

  float seg = 6.2831853 / 6.0;
  float aa = mod(ang + seg * 0.5, seg) - seg * 0.5;
  float hexr = 0.8660254 / cos(aa);

  float wob = (frostNoise(e * 3.4 + 3.7) - 0.5) * 0.06;
  float shape = er / hexr + wob;
  float body = 1.0 - smoothstep(0.78, 1.00, shape);

  float vertexLine = smoothstep(0.40, 0.52, abs(aa));
  vertexLine = vertexLine * smoothstep(0.10, 0.95, shape) * body;

  float rim = smoothstep(0.74, 1.0, shape) * body;
  float inner = smoothstep(0.0, 1.0, shape);

  float shine = smoothstep(0.10, 0.95, dot(e, vec2(-0.52, -0.85))) * body;

  float frost = frostNoise(e * 6.5 + 1.3);
  frost = smoothstep(0.60, 0.86, frost) * smoothstep(0.45, 0.90, shape) * body;

  float pulse = 0.97 + 0.03 * sin(uTime * 1.4);

  vec3 center = vec3(0.68, 0.93, 1.00);
  vec3 deep   = vec3(0.36, 0.72, 1.00);
  vec3 white  = vec3(0.92, 1.00, 1.00);

  vec3 col = mix(center, deep, smoothstep(0.15, 1.05, shape));
  col = mix(col, white, clamp(rim * 0.45 + vertexLine * 0.35, 0.0, 1.0));
  col += white * (shine * 0.12 + frost * 0.16);

  float alpha = body * (0.18 + 0.22 * inner * inner + rim * 0.16 + vertexLine * 0.05 + frost * 0.10);
  alpha = clamp(alpha, 0.0, 0.52);

  return vec4(col * pulse, alpha);
}