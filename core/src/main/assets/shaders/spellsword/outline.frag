// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), overlimit_awaken and demonic_will.glsl
// uParams: left and top of the frame in its texture, size of the texture; uRays: size of the frame, 1 for red
uniform float uTime;
uniform vec2 uSize;
uniform vec4 uParams;
uniform vec4 uRays;
uniform float uAim;

float solid(vec2 q) {
  if (q.x < 0.0 || q.y < 0.0 || q.x >= uRays.x || q.y >= uRays.y) return 0.0;
  float x = uAim > 0.5 ? uRays.x - 1.0 - q.x : q.x;
  return step(0.1, texture2D(uTex, uParams.xy + (vec2(x, q.y) + 0.5) / uParams.zw).a);
}

vec4 effect(vec2 uv, vec2 xy) {
  vec2 p = floor(uv * uSize) - 2.0;
  if (solid(p) > 0.5) return vec4(0.0);
  float dist = 99.0;
  for (int dy = -2; dy <= 2; dy++) {
    for (int dx = -2; dx <= 2; dx++) {
      vec2 d = vec2(float(dx), float(dy));
      dist = min(dist, solid(p + d) > 0.5 ? length(d) : 99.0);
    }
  }
  if (dist > 2.0) return vec4(0.0);
  float core = 1.0 - smoothstep(1.1, 1.5, dist);
  float glow = 1.0 - smoothstep(1.5, 2.1, dist);
  vec3 dark = mix(vec3(0.18, 0.96, 1.00), vec3(0.95, 0.14, 0.12), uRays.z);
  vec3 light = mix(vec3(0.82, 1.00, 1.00), vec3(1.00, 0.62, 0.48), uRays.z);
  return vec4(mix(dark, light, 0.35 * core) * (0.85 + 0.15 * sin(uTime * 4.0)), max(core, glow * 0.30));
}
