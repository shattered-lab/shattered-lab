// Magic Ling Pixel Dungeon by LingASDJ, GPLv3; split into small programs for Shattered Lab
uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;
uniform float uCell;
uniform vec4 uColors;
uniform vec4 uColors2;
uniform vec4 uRays;
uniform vec4 uRayLens;
vec4 bzQiSlash(vec2 q, float ang, float len, float t) {
  if (len < 0.4) return vec4(0.0);
  vec2 dir = vec2(cos(ang), sin(ang));
  float s = dot(q, dir);
  float v = dot(q, vec2(-dir.y, dir.x));
  if (s < 0.05 || s > len + 0.5) return vec4(0.0);
  float arcHalf = 0.72;
  float vn = v / arcHalf;
  if (abs(vn) > 1.0) return vec4(0.0);
  float bow = 0.55;
  float sBend = s - bow * (1.0 - vn * vn);
  float head = len * smoothstep(0.0, 0.72, t);
  float trail = min(2.8, len);
  float d = sBend - head;
  float trailMask = smoothstep(-trail, -trail + 0.45, d) * (1.0 - smoothstep(-0.10, 0.12, d));
  float dist = abs(fract(d + 0.5) - 0.5);
  float lateral = 1.0 - smoothstep(0.70, 1.0, abs(vn));
  float along = smoothstep(0.06, 0.30, s) * trailMask;
  float w = 0.17 * (0.45 + 0.55 * lateral);
  float body = 1.0 - smoothstep(w * 0.55, w, dist);
  float core = 1.0 - smoothstep(0.0, w * 0.55, dist);
  float glow = 1.0 - smoothstep(0.0, w * 2.6, dist);
  body *= lateral * along; core *= lateral * along; glow *= lateral * along;
  float fade = smoothstep(0.0, 0.05, t) * (1.0 - smoothstep(0.72, 1.0, t));
  vec3 cDark = uColors.rgb * 0.52;
  vec3 cMid = uColors.rgb;
  vec3 cLight = mix(uColors2.rgb, vec3(1.0), 0.10);
  vec3 col = mix(cDark, cMid, body);
  col = mix(col, cLight, core * 0.85);
  col *= 0.86 + 0.14 * (0.5 + 0.5 * sin(s * 9.0 - t * 18.0));
  float alpha = max(body, glow * 0.38) * fade;
  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));
}
vec4 effect(vec2 uv, vec2 local) {
  float tm = uTime;
  float t = clamp(uProgress, 0.0, 1.0);
  vec2 q = (local - uSize * 0.5) / max(uCell, 1.0);
  vec2 p = (floor(q * uCell) + 0.5) / uCell;
  vec4 a = bzQiSlash(p, uRays.x, uRayLens.x, t);
  vec4 b = bzQiSlash(p, uRays.y, uRayLens.y, t);
  vec4 c = bzQiSlash(p, uRays.z, uRayLens.z, t);
  float sum = a.a + b.a + c.a;
  return vec4(clamp((a.rgb * a.a + b.rgb * b.a + c.rgb * c.a) / max(sum, 0.001), 0.0, 1.0), clamp(max(a.a, max(b.a, c.a)), 0.0, 1.0));
}
