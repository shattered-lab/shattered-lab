// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), dimensional_rift.glsl
uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;
uniform vec4 uParams;
#define uSeed uParams.x
#define uLife uParams.y
#define uMode (uParams.z + 1.0)
vec4 riftRing(vec2 uv, vec3 tint) {
  vec2 quv = (floor(uv * uSize) + 0.5) / uSize;
  vec2 p = (quv - 0.5) * 2.0;
  float r = length(p);
  float ang = atan(p.y, p.x);

  float ringR = mix(0.10, 0.92, uProgress);
  float width = mix(0.15, 0.03, uProgress);
  float d = abs(r - ringR);
  float band = 1.0 - smoothstep(width * 0.3, width, d);

  float outer = (1.0 - smoothstep(width, width * 3.5 + 0.06, d))
              * (1.0 - band) * 0.55;

  float spokes = 0.5 + 0.5 * sin(ang * 9.0 + uTime * 7.0 + uSeed * 3.0);
  float arc = smoothstep(0.55, 0.95, spokes) * band;

  float innerR = ringR * 0.62;
  float inner = (1.0 - smoothstep(0.012, 0.03, abs(r - innerR)))
              * (1.0 - smoothstep(0.3, 0.8, uProgress));

  float glow = (1.0 - smoothstep(0.0, 0.95, r))
             * (1.0 - smoothstep(0.35, 0.85, uProgress)) * 0.35;

  float alpha = band * 0.9 + outer * 0.5 + arc * 0.5 + inner * 0.35 + glow * 0.5;
  vec3 col = mix(tint, vec3(1.0),
                 clamp(band * 0.7 + arc * 0.5 + inner * 0.45, 0.0, 1.0));
  col += tint * outer * 0.25;

  if (uMode > 1.5 && uMode < 2.5) {
    float spiral = 0.5 + 0.5 * sin(ang * 5.0 - r * 20.0 + uTime * 8.0);
    float line = smoothstep(0.75, 0.95, spiral)
               * smoothstep(0.15, 0.4, r) * (1.0 - smoothstep(0.7, 0.95, r));
    alpha += line * 0.4;
    col = mix(col, vec3(0.85, 1.0, 1.0), line * 0.5);
  }

  if (uMode > 2.5 && uMode < 3.5) {
    float rays = abs(sin(ang * 12.0 + uSeed * 2.0));
    float line = smoothstep(0.88, 1.0, rays)
               * smoothstep(0.15, 0.35, r) * (1.0 - smoothstep(0.65, 0.95, r));
    alpha += line * 0.45;
    col = mix(col, vec3(1.0, 0.95, 0.75), line * 0.5);
  }

  alpha *= uLife;
  return vec4(col, clamp(alpha, 0.0, 1.0));
}
vec4 effect(vec2 uv, vec2 xy) {
  vec3 tint = uParams.z < 0.5 ? vec3(0.62, 0.36, 1.0) : uParams.z < 1.5 ? vec3(0.30, 0.82, 1.0) : vec3(1.0, 0.78, 0.28);
  return riftRing(uv, tint);
}
