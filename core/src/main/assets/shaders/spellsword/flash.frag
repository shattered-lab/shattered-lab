// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), dimensional_rift.glsl
uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;
uniform vec4 uParams;
#define uSeed uParams.x
#define uLife uParams.y
vec4 riftFlash(vec2 uv) {
  vec2 p = (uv - 0.5) * 2.0;
  float r = length(p);
  float core = 1.0 - smoothstep(0.0, 0.35, r);
  float halo = 1.0 - smoothstep(0.0, 1.0, r);
  vec3 col = mix(vec3(0.55, 0.30, 1.0), vec3(1.0, 0.92, 1.0), core);
  float alpha = (core + halo * 0.45) * uLife;
  return vec4(col, clamp(alpha, 0.0, 1.0));
}
vec4 effect(vec2 uv, vec2 xy) {
  return riftFlash(uv);
}
