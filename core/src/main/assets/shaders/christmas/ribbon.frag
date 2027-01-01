// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), ChristmasBurstShader
uniform float uTime;
uniform vec4 uParams;
#define uSeed uParams.x
#define uRot uParams.y
#define uLife uParams.z
vec4 cbRibbon(vec2 uv) {
  vec2 p = uv - 0.5;
  float c = cos(uRot), s = sin(uRot);
  p = mat2(c, -s, s, c) * p;

  float d = max(abs(p.x) - 0.28, abs(p.y) - 0.16);
  float shape = 1.0 - smoothstep(0.0, 0.03, d);
  float edge = 1.0 - smoothstep(0.0, 0.02, abs(d - 0.025));

  float stripe = step(0.5, fract((p.x + p.y) * 10.0 + uSeed * 3.0));
  vec3 red = vec3(0.80, 0.12, 0.16);
  vec3 gold = vec3(1.0, 0.84, 0.42);
  vec3 snow = vec3(0.96, 0.98, 1.0);
  vec3 col = mix(red, snow, stripe * 0.45);
  col = mix(col, gold, edge * 0.8);
  return vec4(col, clamp(shape * uLife, 0.0, 1.0));
}
vec4 effect(vec2 uv, vec2 xy) {
  return cbRibbon(uv);
}
