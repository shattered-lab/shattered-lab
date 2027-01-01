// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), sword_fx.glsl
uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;
uniform vec4 uParams;
vec2 swordPixel(vec2 uv) {
  return (floor(uv * uSize) + 0.5) / uSize;
}
vec4 swordMoon(vec2 uv) {
  vec2 q = swordPixel(uv);
  vec2 p = (q - 0.5) * 2.0;
  float outer = length(p) - 0.88;
  float inner = 0.80 - length(p + vec2(0.30, 0.0));
  float sd = max(outer, inner);
  float body = 1.0 - smoothstep(-0.03, 0.015, sd);
  float glow = 1.0 - smoothstep(0.0, 0.32, sd);

  float innerDist = length(p + vec2(0.30, 0.0)) - 0.80;
  float core = 1.0 - smoothstep(0.0, 0.16, innerDist);
  vec3 cyan = vec3(0.22, 0.76, 1.00);
  vec3 light = vec3(0.92, 0.99, 1.00);
  vec3 col = mix(cyan, light, core);
  col *= 0.90 + 0.10 * sin(uTime * 18.0 + p.y * 4.0);

  float alpha = max(body, glow * 0.30);
  return vec4(col, clamp(alpha, 0.0, 1.0));
}
vec4 effect(vec2 uv, vec2 xy) {
  return swordMoon(uv);
}
