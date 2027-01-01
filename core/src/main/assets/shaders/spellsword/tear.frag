// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), dimensional_rift.glsl
uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;
uniform vec4 uParams;
#define uSeed uParams.x
#define uLife uParams.y
float riftHash(vec2 p) {
  p = fract(p * vec2(123.34, 456.21));
  p += dot(p, p + 45.32);
  return fract(p.x * p.y);
}
float riftNoise(vec2 p) {
  vec2 i = floor(p);
  vec2 f = fract(p);
  f = f * f * (3.0 - 2.0 * f);
  float a = riftHash(i);
  float b = riftHash(i + vec2(1.0, 0.0));
  float c = riftHash(i + vec2(0.0, 1.0));
  float d = riftHash(i + vec2(1.0, 1.0));
  return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}
vec4 riftTear(vec2 uv) {

  vec2 quv = (floor(uv * uSize) + 0.5) / uSize;
  vec2 p = quv - 0.5;
  float y = p.y * 2.0;
  float x = p.x * 2.0;

  float wobble = sin(y * 4.5 + uSeed * 5.0 + uTime * 3.0) * 0.10
               + sin(y * 11.0 - uSeed * 3.0 - uTime * 4.5) * 0.045;
  float seg = floor((y + 1.0) * 10.0);
  float jag = (riftHash(vec2(seg, uSeed + floor(uTime * 16.0))) - 0.5) * 0.15;
  float ad = abs(x - (wobble + jag));

  float taper = pow(max(0.0, 1.0 - y * y), 0.65);
  float open = sin(clamp(uProgress, 0.0, 1.0) * 3.14159);
  float w = 0.27 * taper * (0.12 + 0.88 * open);

  float core = 1.0 - smoothstep(w * 0.45, w, ad);
  float dust = riftHash(vec2(floor(x * 12.0 + uSeed * 3.0),
                             floor(y * 24.0 - uTime * 6.0)));
  dust = smoothstep(0.86, 1.0, dust) * core;

  float edge = smoothstep(w * 0.45, w, ad)
             * (1.0 - smoothstep(w, w * 2.0 + 0.03, ad));
  float halo = (1.0 - smoothstep(0.0, 0.95, ad)) * taper * open;

  float rim = smoothstep(w * 0.92, w * 1.04, ad)
            * (1.0 - smoothstep(w * 1.04, w * 1.28, ad)) * taper * open;

  float sn = riftNoise(vec2((x + uSeed) * 3.0, y * 8.0 + uTime * 2.5));
  float streak = smoothstep(0.56, 0.9, sn);
  float side = smoothstep(w, w * 1.5 + 0.02, ad)
             * (1.0 - smoothstep(w * 3.2, w * 5.2 + 0.05, ad));
  side *= taper * open;

  float flow = 0.6 + 0.4 * sin(y * 9.0 - uTime * 9.0 + uSeed * 6.0);

  vec3 deep   = vec3(0.015, 0.0, 0.05);
  vec3 purple = vec3(0.38, 0.14, 0.92);
  vec3 bright = vec3(0.80, 0.52, 1.0);
  vec3 white  = vec3(1.0, 0.95, 1.0);

  vec3 col = mix(deep, purple, smoothstep(w * 0.5, w * 0.95, ad));
  col += vec3(0.55, 0.35, 1.0) * dust * 0.9;
  col = mix(col, bright, edge * 0.85);
  col += white * (edge * edge * 0.55 * flow + rim * 1.1);
  col += purple * streak * side * 0.9;
  col += bright * halo * 0.22;

  float alpha = core * 0.96 + dust * 0.8 + edge * 0.72 + rim * 0.7
              + halo * 0.20 + streak * side * 0.5;
  alpha = clamp(alpha, 0.0, 1.0) * uLife;
  return vec4(col, alpha);
}
vec4 effect(vec2 uv, vec2 xy) {
  return riftTear(uv);
}
