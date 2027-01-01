// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), snow_trail.glsl
uniform float uTime;
uniform vec4 uParams;
#define uSeed uParams.x
#define uRot uParams.y
#define uLife uParams.z
float star4(vec2 p) {
  float r = length(p);
  float cross = min(abs(p.x), abs(p.y));
  float arm = 1.0 - smoothstep(0.0, 0.10, cross);
  float core = 1.0 - smoothstep(0.0, 0.50, r);
  return max(arm * core, core * core * 0.8);
}
float snowflake(vec2 p) {
  float r = length(p);
  float d = min(abs(p.x), abs(p.y));
  d = min(d, abs(p.x * 0.8660254 - p.y * 0.5));
  d = min(d, abs(p.x * 0.5 + p.y * 0.8660254));
  float arm = 1.0 - smoothstep(0.0, 0.10, d);
  float core = 1.0 - smoothstep(0.0, 0.55, r);
  return arm * core;
}

vec4 effect(vec2 uv, vec2 xy) {
  vec2 p = (uv - 0.5) * 2.0;
  float r = length(p);

  vec3 snow    = vec3(0.94, 0.98, 1.00);
  vec3 ice     = vec3(0.60, 0.80, 1.00);
  vec3 gold    = vec3(1.00, 0.84, 0.42);
  vec3 crimson = vec3(0.80, 0.13, 0.18);
  float pick = fract(sin(uSeed * 12.9898 + 1.7) * 43758.5453);
  vec3 base = pick < 0.34 ? snow : (pick < 0.67 ? gold : crimson);
  vec3 col = mix(base, mix(ice, crimson, 0.35), smoothstep(0.55, 1.05, r));
  float twinkle = 0.55 + 0.45 * sin(uTime * 5.0 + uSeed * 6.2831);
  float starShape = star4(p * 1.5);
  col = mix(col, gold, starShape * twinkle * 0.85);
  vec2 sp = p * 1.8 + vec2(sin(uSeed * 3.0), cos(uSeed * 5.0)) * 0.4;
  float flake = snowflake(sp) * (1.0 - smoothstep(0.55, 0.95, r));
  col = mix(col, snow, flake * 0.95);
  float stripe = step(0.5, fract((p.x + p.y) * 6.0 + uSeed * 2.0));
  col = mix(col, snow, stripe * 0.35 * (1.0 - smoothstep(0.40, 0.90, r)));
  float alpha = (1.0 - smoothstep(0.0, 1.0, r)) * (0.35 + 0.65 * uLife);
  return vec4(col, clamp(alpha, 0.0, 1.0));
}
