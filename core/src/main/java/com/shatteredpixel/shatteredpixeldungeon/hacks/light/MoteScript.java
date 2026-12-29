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
import com.watabou.noosa.NoosaScript;

/** Many small squares of light at once. Each has its strength and which of the colors it has in place of a picture. */
public class MoteScript extends NoosaScript {

    final Uniform uFirst = uniform("uFirst"), uSecond = uniform("uSecond"), uThird = uniform("uThird");

    @Override
    protected String shader() {
        return
            "uniform mat4 uCamera;\n" +
            "uniform vec3 uFirst, uSecond, uThird;\n" +
            "attribute vec4 aXYZW;\n" +
            "attribute vec2 aUV;\n" +
            "varying vec3 vColor;\n" +
            "void main() { gl_Position = uCamera * vec4(aXYZW.xy, 0, 1); vColor = (aUV.y > 1.5 ? uThird : mix(uFirst, uSecond, aUV.y)) * aUV.x; }\n" +
            "//\n" +
            "#ifdef GL_ES\n" +
            "  precision mediump float;\n" +
            "#endif\n" +
            "varying vec3 vColor;\n" +
            "void main() { gl_FragColor = vec4(vColor, 1.); }\n";
    }
}
