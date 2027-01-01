// Magic Ling Pixel Dungeon by LingASDJ, GPLv3; split into small programs for Shattered Lab
uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;
uniform vec4 uParams;
float bzHash(vec2 p) {
  return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}
vec4 bzMeteorFall(vec2 local, vec2 size, vec2 target, float t, float tm) {
  vec2 start = vec2(0.0, 0.0);
  vec2 d = target - start;
  float L = max(length(d), 1.0);
  vec2 dir = d / L;
  vec2 perp = vec2(-dir.y, dir.x);
  vec2 rel = local - start;
  float along = dot(rel, dir);
  float vRaw = dot(rel, perp);
  float headPos = L * clamp(t, 0.0, 1.0);
  float tailLen = min(L * 0.46, 150.0);
  float dHead = along - headPos;
  float v = abs(vRaw);
  float trail = smoothstep(-tailLen, -tailLen * 0.28, dHead)
              * (1.0 - smoothstep(-0.3, 0.5, dHead));
  float width = mix(1.2, 6.5, smoothstep(-tailLen, 0.0, dHead));
  float body = exp(-(v * v) / (width * width)) * trail;
  float flame = exp(-(v * v) / (width * width * 0.40)) * trail;
  float glow = exp(-(v * v) / (width * width * 9.0)) * trail;
  vec2 hv = local - (start + dir * headPos);
  float hd = length(hv);
  float hang = atan(hv.y, hv.x);
  float rockR = 8.0 * (0.86 + 0.10 * sin(hang * 3.0)
               + 0.04 * sin(hang * 7.0));
  float rock = 1.0 - smoothstep(rockR * 0.82, rockR, hd);
  float rockEdge = smoothstep(rockR * 0.68, rockR * 0.95, hd)
                 * (1.0 - smoothstep(rockR * 0.95, rockR * 1.10, hd));
  float crack = 1.0 - smoothstep(0.0, 0.10,
               abs(sin(hv.x * 1.5 + hv.y * 0.7)));
  crack *= rock * smoothstep(rockR * 0.15, rockR * 0.60, hd);
  float halo = exp(-(hd * hd) / 70.0);
  float hotCore = exp(-(hd * hd) / 9.0);
  float fragments = 0.0;
  for (int i = 0; i < 3; i += 1) {
    float fi = float(i);
    float pos = headPos - tailLen * (0.22 + 0.18 * fi);
    float lat = (fi - 1.0) * 3.0;
    vec2 fp = start + dir * pos + perp * lat;
    float fd = length(local - fp);
    float fr = 1.8 + 0.7 * fi;
    float chunk = 1.0 - smoothstep(fr * 0.55, fr, fd);
    float edge = smoothstep(fr * 0.55, fr * 0.95, fd)
               * (1.0 - smoothstep(fr * 0.95, fr * 1.15, fd));
    fragments += chunk * (0.55 - 0.10 * fi) + edge * 0.35;
  }
  vec2 gp = local * 0.14;
  vec2 gi = floor(gp);
  vec2 gf = fract(gp) - 0.5;
  float sh = bzHash(gi + floor(tm * 22.0));
  float sparks = (1.0 - smoothstep(0.0, 0.24, length(gf))) * step(0.80, sh);
  sparks *= exp(-(v * v) / (width * width * 4.0)) * trail;
  float startFlash = exp(-(dot(rel, rel)) / 180.0) * (1.0 - smoothstep(0.0, 0.22, t));
  vec2 gv = local - target;
  float targetGlow = exp(-(dot(gv, gv)) / 120.0) * smoothstep(0.72, 1.0, t) * 0.40;
  float fade = smoothstep(0.0, 0.04, t) * (1.0 - smoothstep(0.90, 1.0, t));
  vec3 rockDark = vec3(0.025, 0.10, 0.085);
  vec3 base = vec3(0.06, 0.46, 0.38);
  vec3 light = vec3(0.36, 1.0, 0.80);
  vec3 bone = vec3(1.0, 1.0, 1.0);
  vec3 hot = vec3(0.72, 1.0, 0.90);
  vec3 col = rockDark * rock
      + base * (body * 0.70 + glow * 0.35 + halo * 0.30
      + fragments * 0.20 + targetGlow * 0.50);
  col += light * (flame * 0.65 + body * 0.35 + halo * 0.45 + rockEdge * 0.75
      + crack * 0.70 + fragments * 0.45 + sparks * 0.55 + startFlash * 0.45);
  col += bone * (hotCore * 0.85 + crack * 0.45 + rockEdge * 0.40 + flame * 0.15
      + fragments * 0.30);
  col += hot * (flame * 0.22 + hotCore * 0.20 + crack * 0.25);
  float alpha = clamp(rock * 0.95 + body * 0.70 + flame * 0.35 + glow * 0.25
      + halo * 0.45 + hotCore * 0.85 + crack * 0.55 + rockEdge * 0.55
      + fragments * 0.55 + sparks * 0.50 + startFlash * 0.35 + targetGlow * 0.25,
      0.0, 1.0) * fade;
  if (alpha < 0.004) return vec4(0.0);
  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));
}
vec4 effect(vec2 uv, vec2 local) {
  float tm = uTime;
  float t = clamp(uProgress, 0.0, 1.0);
  return bzMeteorFall(local, uSize, uParams.xy, t, tm);
}
