// Magic Ling Pixel Dungeon by LingASDJ, GPLv3; split into small programs for Shattered Lab
uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;
uniform float uCell;
uniform vec4 uParams;
uniform vec4 uColors;
uniform vec4 uColors2;
vec4 bzFinalJudgment(vec2 q, float R, float t, float tm) {
  float fall = smoothstep(0.0, 0.34, t);
  float y = q.y - mix(-R * 0.95, 0.0, fall);
  float bx = abs(q.x);
  float r = length(q);
  float ang = atan(q.y, q.x);
  float fade = smoothstep(0.0, 0.05, t) * (1.0 - smoothstep(0.68, 1.0, t));
  float bladeHalf = R * 0.15 * (1.0 - smoothstep(R * 0.20, R * 0.92, y));
  float bladeMask = smoothstep(-R * 0.95, -R * 0.72, y)
                  * (1.0 - smoothstep(R * 0.82, R * 1.0, y));
  float blade = (1.0 - smoothstep(bladeHalf * 0.70, bladeHalf, bx)) * bladeMask;
  float bladeCore = (1.0 - smoothstep(bladeHalf * 0.10, bladeHalf * 0.45, bx)) * bladeMask;
  float gy = y + R * 0.55;
  float guardW = R * 0.62;
  float guard = (1.0 - smoothstep(R * 0.045, R * 0.10, abs(gy)))
              * (1.0 - smoothstep(guardW * 0.72, guardW, bx));
  float hilt = (1.0 - smoothstep(R * 0.045, R * 0.075, bx))
             * smoothstep(-R * 1.05, -R * 0.90, y)
             * (1.0 - smoothstep(-R * 0.62, -R * 0.50, y));
  float aura = (1.0 - smoothstep(0.0, R * 0.38, bx)) * bladeMask * 0.35;
  float rn = max(abs(q.x), abs(q.y)) / max(R, 0.001);
  float edge = exp(-((rn - 1.0) * (rn - 1.0)) / 0.014);
  float ticks = edge * step(0.55, fract(ang * 16.0 - tm * 2.8));
  float ringR = R * 0.82;
  float ring = exp(-((r - ringR) * (r - ringR)) / 0.025);
  float rune = ring * step(0.50, fract(ang * 20.0 + tm * 2.4));
  float wave = clamp(t / 0.65, 0.0, 1.0);
  float sr = R * (0.12 + 0.94 * wave);
  float shock = exp(-((r - sr) * (r - sr)) / 0.030)
              * (1.0 - smoothstep(0.58, 1.0, t)) * 0.60;
  float fd = (t - 0.05) / 0.10;
  float flash = exp(-fd * fd);
  float core = exp(-(r * r) / 0.28) * flash;
  vec3 deep = vec3(0.015, 0.0, 0.05);
  vec3 col = deep * blade * 0.85
           + uColors.rgb * (blade * 0.35 + aura * 0.45 + guard * 0.55 + hilt * 0.45
               + edge * 0.35 + ring * 0.30 + shock * 0.35 + rune * 0.25)
           + uColors2.rgb * (bladeCore * 0.95 + guard * 0.35 + hilt * 0.30
               + ticks * 0.45 + rune * 0.40 + shock * 0.35 + core * 0.85)
           + vec3(1.0) * (bladeCore * 0.45 + core * 0.40);
  float alpha = clamp(blade * 0.95 + aura * 0.40 + guard * 0.75 + hilt * 0.65
      + edge * 0.55 + ticks * 0.35 + ring * 0.30 + rune * 0.35 + shock * 0.50
      + core * 0.85, 0.0, 1.0) * fade;
  if (alpha < 0.004) return vec4(0.0);
  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));
}
vec4 effect(vec2 uv, vec2 local) {
  float tm = uTime;
  float t = clamp(uProgress, 0.0, 1.0);
  vec2 q = (local - uSize * 0.5) / max(uCell, 1.0);
  return bzFinalJudgment(q, max(uParams.x, 0.5), t, tm);
}
