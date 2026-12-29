/*
 * Shattered Lab: the dungeon light of Cram Dungeon, made to fit this mod.
 * Copyright (C) 2026 Svyyyaaat, Cram Dungeon (GPLv3), https://github.com/Svyyyaaat/CramDungeon
 *
 * This program is free software: you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.light;

import com.watabou.glwrap.Uniform;
import com.watabou.utils.RectF;

/** What stands at the water, upside down in it. */
public class MirrorScript extends CanvasScript {

    private final Uniform uTime = uniform("uTime"), uNoise = uniform("uNoise"), uFrame = uniform("uFrame"), uFade = uniform("uFade");
    private static float time;

    static void time(float now) {
        time = now;
    }

    @Override
    protected void prepare() {
        uTime.value1f(time);
        uNoise.value1i(3);
        uTex.value1i(0);
    }

    /** The part of the picture that is mirrored, the line it is mirrored at, and how strong it is there. */
    void mirror(RectF frame, float line, float strength, float pixel) {
        uFrame.value4f(Math.min(frame.left, frame.right), Math.max(frame.left, frame.right), pixel, 0);
        uFade.value2f(line, strength);
    }

    @Override
    protected String shader() {
        return VERTEX + Shaders.PRECISION +
            "varying vec2 vUV;\n" +
            "varying vec2 vMap;\n" +
            "uniform sampler2D uTex, uNoise;\n" +
            "uniform vec4 uColorM;\n" +
            "uniform vec4 uColorA;\n" +
            "uniform vec4 uFrame;\n" +
            "uniform vec2 uFade;\n" +
            "uniform float uTime;\n" +
            "void main() {\n" +
            "  vec2 p = floor(vMap);\n" +
            "  float down = p.y - uFade.x;\n" +
            "  float wave = texture2D(uNoise, vec2(uTime * .5, p.y * 1.5 - uTime * 1.2) / 64.).r - .5;\n" +
            "  float x = vUV.x + floor(wave * (1.5 + down * .22) + .5) * uFrame.z;\n" +
            "  if (x < uFrame.x || x > uFrame.y) discard;\n" +
            "  vec4 c = texture2D(uTex, vec2(x, vUV.y)) * uColorM + uColorA;\n" +
            "  gl_FragColor = vec4(c.rgb, c.a * uFade.y * clamp(1. - down / 26., 0., 1.));\n" +
            "}\n";
    }
}
