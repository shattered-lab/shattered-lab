// Magic Ling Pixel Dungeon by LingASDJ, GPLv3; split into small programs for Shattered Lab
uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;
uniform float uCell;
uniform vec4 uParams;
uniform float uAim;
uniform vec4 uColors;
uniform vec4 uColors2;
uniform vec4 uRayLens;
float bzHash(vec2 p) {
  return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}
vec4 bzMixRift(vec4 a, vec4 b) {
  float sum = a.a + b.a;
  if (sum < 0.001) return vec4(0.0);
  return vec4((a.rgb * a.a + b.rgb * b.a) / sum, clamp(sum, 0.0, 1.0));
}
float bzStar4(vec2 p, vec2 dir, float longA, float shortA) {
  float u = abs(dot(p, dir));
  float v = abs(dot(p, vec2(-dir.y, dir.x)));
  return exp(-sqrt(u / max(longA, 0.001)) * 1.35 - sqrt(v / max(shortA, 0.001)) * 1.35);
}
vec4 bzStarVolley(vec2 q, float len, float spread, float count, float aim, float t, float tm) {
  vec4 acc = vec4(0.0);
  float fade = smoothstep(0.0, 0.04, t) * (1.0 - smoothstep(0.72, 1.0, t));
  for (int i = 0; i < 5; i += 1) {
    float fi = float(i);
    if (fi < count) {
      float rl = len;
      if (i == 0) rl = uRayLens.x;
      if (i == 1) rl = uRayLens.y;
      if (i == 2) rl = uRayLens.z;
      if (i == 3) rl = uRayLens.w;
      if (i == 4) rl = uParams.z;
      if (rl < 0.6) rl = max(len, 0.6);
      float head = rl * smoothstep(0.0, 0.72, t);
      float a = aim - spread * 0.5 + spread * fi / max(count - 1.0, 1.0);
      vec2 dir = vec2(cos(a), sin(a));
      float along = dot(q, dir);
      float across = dot(q, vec2(-dir.y, dir.x));
      if (along > 0.05 && along < rl + 0.4) {
        float hd = along - head;
        float tailLen = rl * 0.75;
        float tail = smoothstep(-tailLen, -0.20, hd) * (1.0 - smoothstep(-0.05, 0.35, hd));
        float width = mix(0.10, 0.30, smoothstep(-tailLen, 0.0, hd));
        float beam = exp(-(across * across) / (width * width)) * tail;
        float star = bzStar4(vec2(hd, across), vec2(1.0, 0.0), 0.62, 0.34);
        float ray = exp(-(across * across) / 0.0025)
                  * smoothstep(0.05, 0.35, along)
                  * (1.0 - smoothstep(rl - 0.3, rl + 0.2, along));
        float dust = step(0.82, bzHash(vec2(floor(along * 5.0 + fi * 3.0),
                        floor(across * 12.0 + tm * 6.0 + fi))))
                   * exp(-(across * across) / (width * width * 3.0));
        float a0 = clamp((beam * 0.65 + star * 0.95 + ray * 0.30 + dust * 0.35) * fade,
                        0.0, 1.0);
        vec3 c0 = uColors.rgb * (beam * 0.55 + ray * 0.45 + dust * 0.25)
                + uColors2.rgb * (beam * 0.35 + star * 0.75 + dust * 0.45 + ray * 0.15)
                + vec3(1.0) * (star * 0.45);
        acc = bzMixRift(acc, vec4(c0, a0));
      }
    }
  }
  float rr = length(q);
  float originFade = (1.0 - smoothstep(0.35, 0.95, t)) * fade;
  float originStar = bzStar4(q, vec2(0.0, 1.0), 1.0, 0.55);
  float originCore = exp(-(rr * rr) / 0.12) * originFade;
  vec3 originCol = mix(uColors.rgb, uColors2.rgb, 0.5) * originStar
                 + vec3(1.0) * originCore;
  float originA = clamp(originStar * 0.55 * originFade + originCore * 0.90, 0.0, 1.0);
  acc = bzMixRift(acc, vec4(originCol, originA));
  return acc;
}
vec4 effect(vec2 uv, vec2 local) {
  float tm = uTime;
  float t = clamp(uProgress, 0.0, 1.0);
  vec2 q = (local - uSize * 0.5) / max(uCell, 1.0);
  return bzStarVolley(q, max(uParams.x, 0.5), uParams.y, uParams.w, uAim, t, tm);
}
