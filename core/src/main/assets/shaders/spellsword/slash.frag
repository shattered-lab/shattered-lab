// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), sword_fx.glsl
uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;
uniform vec4 uParams;
vec2 swordPixel(vec2 uv) {
  return (floor(uv * uSize) + 0.5) / uSize;
}
vec4 swordSlash(vec2 uv) {
  vec2 q = swordPixel(uv);
  vec2 p = (q - 0.5) * 2.0;
  float x = p.x;
  float y = p.y;

  float curve = 0.30 * (1.0 - x * x);
  float d = abs(y - curve);
  float taper = clamp(1.0 - x * x, 0.0, 1.0);
  float halfW = 0.08 + 0.24 * taper;

  float body = 1.0 - smoothstep(halfW * 0.55, halfW, d);
  float glow = 1.0 - smoothstep(0.0, halfW * 2.8, d);
  float core = 1.0 - smoothstep(0.0, halfW * 0.8, d);

  float sweep = mix(-1.2, 1.2, clamp(min(1.0, uProgress * 2.0) * 1.8, 0.0, 1.0));
  float reveal = 1.0 - smoothstep(sweep - 0.15, sweep + 0.15, x);
  body *= reveal;
  glow *= reveal;

  vec3 violet = vec3(0.40, 0.14, 0.95);
  vec3 blue = vec3(0.16, 0.42, 1.00);
  vec3 white = vec3(0.95, 0.93, 1.00);
  vec3 col = mix(violet, blue, 0.5 + 0.5 * x);
  col = mix(col, white, core * 0.65);
  col *= 0.85 + 0.15 * (0.5 + 0.5 * sin(x * 14.0));

  float alpha = max(body, glow * 0.50);
  return vec4(col, clamp(alpha, 0.0, 1.0));
}
vec4 effect(vec2 uv, vec2 xy) {
  vec4 c = swordSlash(uv);
  c.a *= 1.0 - smoothstep(0.55, 1.0, uProgress);
  return c;
}
