// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), sword_fx.glsl
uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;
uniform vec4 uParams;
vec4 swordBurst(vec2 uv) {
  vec2 p = (uv - 0.5) * 2.0;
  float r = length(p);
  if (r > 1.0) {
    return vec4(0.0);
  }

  float ringR = mix(0.08, 0.96, uProgress);
  float width = mix(0.20, 0.035, uProgress);
  float band = 1.0 - smoothstep(width * 0.35, width, abs(r - ringR));
  float ang = atan(p.y, p.x);
  float jag = 0.65 + 0.35 * abs(sin(ang * 7.0 + uTime * 2.5));
  band *= jag;

  float glow = (1.0 - smoothstep(0.0, 0.95, r))
      * (1.0 - smoothstep(0.25, 0.95, uProgress)) * 0.55;
  float core = 1.0 - smoothstep(0.0, width, abs(r - ringR));

  vec3 deep = vec3(0.35, 0.00, 0.02);
  vec3 red = vec3(0.90, 0.06, 0.10);
  vec3 bright = vec3(1.00, 0.55, 0.35);
  vec3 col = mix(deep, red, band);
  col = mix(col, bright, core * core * 0.6);

  float alpha = clamp(band * 0.9 + glow, 0.0, 1.0);
  return vec4(col, alpha);
}
vec4 effect(vec2 uv, vec2 xy) {
  vec4 c = swordBurst(uv);
  c.a *= 1.0 - smoothstep(0.7, 1.0, uProgress);
  return c;
}
