// Magic Ling Pixel Dungeon by LingASDJ, GPLv3; split into small programs for Shattered Lab
uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;
uniform vec4 uParams;
vec4 bzLastGiftClock(vec2 local, vec2 size, float turns, float tm) {
  vec2 c = local - size * 0.5;
  float r = length(c);
  float R = min(size.x, size.y) * 0.40;
  float ang = atan(c.y, c.x);
  float ring = exp(-((r - R) * (r - R)) / (R * R * 0.0018));
  float inner = exp(-((r - R * 0.86) * (r - R * 0.86)) / (R * R * 0.0012)) * 0.50;
  float dots = 0.0;
  for (int i = 0; i < 5; i += 1) {
    float fi = float(i);
    float a = -1.5707963 + fi * 1.25663706;
    vec2 dp = vec2(cos(a), sin(a)) * R * 0.72;
    float d = length(c - dp);
    float lit = (fi < turns - 0.5) ? 1.0 : 0.20;
    dots += exp(-(d * d) / (R * R * 0.0030)) * lit;
  }
  float handA = -1.5707963 + turns * 1.25663706;
  vec2 hd = vec2(cos(handA), sin(handA));
  float along = dot(c, hd);
  float across = abs(dot(c, vec2(-hd.y, hd.x)));
  float hand = exp(-(across * across) / (R * R * 0.0006))
             * smoothstep(R * 0.05, R * 0.25, along)
             * (1.0 - smoothstep(R * 0.55, R * 0.62, along));
  float handA2 = -1.5707963 + turns * 0.6283185;
  vec2 hd2 = vec2(cos(handA2), sin(handA2));
  float along2 = dot(c, hd2);
  float across2 = abs(dot(c, vec2(-hd2.y, hd2.x)));
  float hand2 = exp(-(across2 * across2) / (R * R * 0.0007))
              * smoothstep(R * 0.04, R * 0.20, along2)
              * (1.0 - smoothstep(R * 0.34, R * 0.40, along2));
  float face = (1.0 - smoothstep(R * 0.90, R, r)) * 0.16;
  float rune = ring * step(0.55, fract(ang * 20.0 + tm * 0.6)) * 0.35;
  vec3 mapDark = vec3(0.050, 0.030, 0.100);
  vec3 mapPurple = vec3(0.30, 0.19, 0.46);
  vec3 mapLight = vec3(0.58, 0.43, 0.82);
  vec3 col = mapDark * face
           + mapPurple * (ring * 0.55 + inner * 0.30 + rune * 0.30
               + hand * 0.45 + hand2 * 0.32)
           + mapLight * (dots * 0.55);
  float alpha = clamp(face * 0.55 + ring * 0.30 + inner * 0.18 + rune * 0.18
      + dots * 0.38 + hand * 0.22 + hand2 * 0.16, 0.0, 1.0) * 0.62;
  if (alpha < 0.004) return vec4(0.0);
  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));
}
vec4 effect(vec2 uv, vec2 local) {
  float tm = uTime;
  float t = clamp(uProgress, 0.0, 1.0);
  return bzLastGiftClock(local, uSize, uParams.x, tm);
}
