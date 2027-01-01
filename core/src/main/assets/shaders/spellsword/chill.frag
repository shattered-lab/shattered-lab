// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), demonic_will.glsl
uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;
uniform vec4 uParams;
vec4 dwBurst(vec2 uv) {
  vec2 p = (uv - 0.5) * 2.0;
  float r = length(p);
  if (r > 1.0) {
    return vec4(0.0);
  }

  float ringR = mix(0.06, 0.94, uProgress);
  float width = mix(0.16, 0.03, uProgress);
  float band = 1.0 - smoothstep(width * 0.3, width, abs(r - ringR));

  float ang = atan(p.y, p.x);
  float jag = abs(sin(ang * 9.0 + uTime * 3.0));
  band *= mix(0.6, 1.0, jag);

  float glow = (1.0 - smoothstep(0.0, 0.9, r)) * (1.0 - smoothstep(0.2, 0.9, uProgress)) * 0.35;
  float alpha = band * 0.85 + glow;

  vec3 col = mix(vec3(0.10, 0.14, 0.32), vec3(0.50, 0.85, 1.00), band * 0.8);
  return vec4(col, clamp(alpha, 0.0, 1.0));
}
vec4 effect(vec2 uv, vec2 xy) {
  return dwBurst(uv);
}
