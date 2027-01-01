// Magic Ling Pixel Dungeon by LingASDJ, GPLv3; split into small programs for Shattered Lab
uniform float uTime;
uniform vec2 uSize;
uniform float uCell;
vec4 effect(vec2 uv, vec2 local) {
  float tm = uTime;
  float tile = max(uCell, 1.0);
  vec2 d = abs(local - (uSize * 0.5));
  float m = max(d.x, d.y) / tile;
  float pulse = 0.5 + 0.5 * sin(tm * 4.0);
  float breath = 0.5 + 0.5 * sin(tm * 2.2 + 1.0);
  float innerFill = 1.0 - smoothstep(2.28, 2.46, m);
  float innerEdge = exp(-(m - 2.36) * (m - 2.36) / 0.010);
  float outerBand = smoothstep(2.56, 2.72, m) * (1.0 - smoothstep(5.34, 5.48, m));
  float outerEdge = exp(-(m - 5.38) * (m - 5.38) / 0.012)
                  + 0.7 * exp(-(m - 2.64) * (m - 2.64) / 0.010);
  float ang = atan(local.y - (uSize * 0.5).y, local.x - (uSize * 0.5).x);
  float ticks = step(0.58, fract(ang * 18.0 + tm * 2.2 + m * 5.0));
  float rune = outerBand * ticks * (0.45 + 0.35 * breath);
  vec3 innerCol = mix(vec3(0.50, 0.36, 0.95), vec3(0.95, 0.86, 1.0), 0.35 + 0.35 * pulse);
  vec3 outerCol = mix(vec3(0.34, 0.02, 0.28), vec3(0.88, 0.12, 0.38), 0.32 + 0.42 * breath);
  vec3 edgeCol = mix(vec3(0.82, 0.70, 1.0), vec3(1.0, 0.90, 0.96), pulse);
  float innerGlow = innerFill * (0.12 + 0.05 * pulse);
  float innerLine = innerEdge * (0.50 + 0.30 * pulse);
  float outerGlow = outerBand * (0.16 + 0.07 * breath);
  float outerLine = outerEdge * (0.50 + 0.25 * breath);
  float runeA = rune * 0.32;
  vec3 col = innerCol * (innerGlow + innerLine)
           + outerCol * (outerGlow + outerLine)
           + edgeCol * runeA;
  float alpha = innerGlow + innerLine + outerGlow + outerLine + runeA;
  if (alpha < 0.004) return vec4(0.0);
  alpha = clamp(alpha, 0.0, 0.92);
  return vec4(clamp(col / max(alpha, 0.001), 0.0, 1.0), alpha);
}
