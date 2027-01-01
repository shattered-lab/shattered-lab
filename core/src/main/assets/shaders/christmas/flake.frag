// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), ChristmasBurstShader
uniform float uTime;
uniform vec4 uParams;
#define uSeed uParams.x
#define uRot uParams.y
#define uLife uParams.z
float cbSnowflake(vec2 p) {
  float r = length(p);
  float d = min(abs(p.x), abs(p.y));
  d = min(d, abs(p.x * 0.8660254 - p.y * 0.5));
  d = min(d, abs(p.x * 0.5 + p.y * 0.8660254));
  float arm = 1.0 - smoothstep(0.0, 0.10, d);
  float core = 1.0 - smoothstep(0.0, 0.55, r);
  return arm * core;
}
vec4 cbSnow(vec2 uv) {
  vec2 p = (uv - 0.5) * 2.0;
  float c = cos(uRot), s = sin(uRot);
  p = mat2(c, -s, s, c) * p;
  float f = cbSnowflake(p * 1.6);
  vec3 col = mix(vec3(0.60, 0.80, 1.00), vec3(0.96, 0.99, 1.00), f);
  return vec4(col, clamp(f * uLife, 0.0, 1.0));
}
vec4 effect(vec2 uv, vec2 xy) {
  return cbSnow(uv);
}
