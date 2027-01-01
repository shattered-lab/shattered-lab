// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), ChristmasBurstShader
uniform float uTime;
uniform vec4 uParams;
#define uSeed uParams.x
#define uRot uParams.y
#define uLife uParams.z
float cbStar4(vec2 p) {
  float r = length(p);
  float cross = min(abs(p.x), abs(p.y));
  float arm = 1.0 - smoothstep(0.0, 0.10, cross);
  float core = 1.0 - smoothstep(0.0, 0.50, r);
  return max(arm * core, core * core * 0.8);
}
vec4 cbBell(vec2 uv) {
  vec2 p = (uv - 0.5) * 2.0;
  float r = length(p);
  float star = cbStar4(p * 1.5);
  float glow = 1.0 - smoothstep(0.0, 1.0, r);
  float tw = 0.60 + 0.40 * sin(uTime * 6.0 + uSeed * 6.2831);
  vec3 col = mix(vec3(1.0, 0.86, 0.45), vec3(1.0, 0.98, 0.85), star);
  float a = (star + glow * 0.35) * tw * uLife;
  return vec4(col, clamp(a, 0.0, 1.0));
}
vec4 effect(vec2 uv, vec2 xy) {
  return cbBell(uv);
}
