// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), ChristmasBurstShader
uniform float uTime;
uniform vec4 uParams;
#define uSeed uParams.x
#define uRot uParams.y
#define uLife uParams.z
vec4 cbFlash(vec2 uv) {
  vec2 p = (uv - 0.5) * 2.0;
  float r = length(p);
  float core = 1.0 - smoothstep(0.0, 0.35, r);
  float glow = 1.0 - smoothstep(0.0, 1.0, r);
  vec3 gold = vec3(1.0, 0.86, 0.42);
  vec3 white = vec3(1.0, 0.98, 0.90);
  vec3 col = mix(gold, white, core);
  float a = (core + glow * 0.45) * uLife;
  return vec4(col, clamp(a, 0.0, 1.0));
}
vec4 effect(vec2 uv, vec2 xy) {
  return cbFlash(uv);
}
