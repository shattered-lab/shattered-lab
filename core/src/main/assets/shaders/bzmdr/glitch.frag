// Magic Ling Pixel Dungeon by LingASDJ, GPLv3; split into small programs for Shattered Lab
uniform float uTime;
uniform vec2 uSize;
uniform vec4 uParams;
float glHash(vec2 p) {
  return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}
vec4 glSample(vec2 uv) {
  if (uv.x < 0.0 || uv.x > 1.0 || uv.y < 0.0 || uv.y > 1.0) return vec4(0.0);
  return texture2D(uTex, uv);
}
vec4 effect(vec2 uv, vec2 local) {
  float tm = uTime;
  float g = clamp(uParams.x, 0.0, 1.0);
  float cut = clamp(uParams.y, 0.0, 1.0);
  float rows = max(4.0, uSize.y / 12.0);
  float row = floor(uv.y * rows);
  float frame = floor(tm * 16.0);
  vec2 rowFrame = vec2(row, frame);
  float rnd = glHash(rowFrame);
  float sliceOn = step(1.0 - 0.55 * g, rnd);
  float sliceShift = (glHash(rowFrame + vec2(17.0, 0.0)) - 0.5) * 0.10 * g * sliceOn;
  vec2 n = normalize(vec2(0.62, 0.78));
  float cv = dot(uv - 0.5, n);
  float side = (cv > 0.0) ? 1.0 : -1.0;
  float sep = smoothstep(0.12, 0.70, cut) * 0.30;
  float sepSide = side * sep;
  vec2 baseUv = uv + vec2(sliceShift + n.x * sepSide, n.y * sepSide);
  float split = 0.003 + 0.014 * g + 0.010 * smoothstep(0.0, 0.3, cut);
  vec2 splitVec = vec2(split, 0.0);
  vec4 c = glSample(baseUv);
  float rr = glSample(baseUv + splitVec).r;
  float gg = c.g;
  float bb = glSample(baseUv - splitVec).b;
  vec3 rgb = vec3(rr, gg, bb);
  float scan = 0.82 + 0.18 * sin(local.y * 1.5 + tm * 38.0);
  float grain = 0.88 + 0.12 * glHash(floor(local / 2.0) + floor(tm * 20.0));
  rgb *= scan * grain;
  float lineW = 0.010 + 0.014 * (1.0 - smoothstep(0.0, 0.35, cut));
  float slash = exp(-(cv * cv) / (lineW * lineW))
              * smoothstep(0.0, 0.18, cut)
              * (1.0 - smoothstep(0.70, 1.0, cut));
  rgb += vec3(0.88, 0.74, 1.0) * slash * 1.6;
  float bandFrame = floor(tm * 12.0);
  float bandPos = glHash(vec2(bandFrame, 9.0));
  float bandD = (uv.y - bandPos) / 0.06;
  float band = step(0.92, glHash(vec2(bandFrame, 3.0)))
             * exp(-bandD * bandD) * 0.35 * g;
  rgb += vec3(0.7, 0.55, 1.0) * band;
  float alpha = c.a * scan;
  alpha = max(alpha, slash);
  alpha *= 1.0 - smoothstep(0.62, 1.0, cut);
  alpha *= clamp(uParams.z, 0.0, 1.0);
  return vec4(clamp(rgb, 0.0, 1.0), clamp(alpha, 0.0, 1.0));
}
