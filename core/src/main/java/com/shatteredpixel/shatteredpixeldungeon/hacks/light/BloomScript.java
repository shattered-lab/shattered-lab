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

/** The soft light around everything that shines, added to the finished picture. */
public class BloomScript extends NoosaScript {

    final Uniform uStrength = uniform("uStrength");

    @Override
    protected String shader() {
        return
            "uniform mat4 uCamera;\n" +
            "attribute vec4 aXYZW;\n" +
            "attribute vec2 aUV;\n" +
            "varying vec2 vUV;\n" +
            "void main() { gl_Position = uCamera * vec4(aXYZW.xy, 0, 1); vUV = aUV; }\n" +
            "//\n" +
            Shaders.PRECISION +
            "varying vec2 vUV;\n" +
            "uniform sampler2D uTex;\n" +
            "uniform float uStrength;\n" +
            Shaders.CAPPED +
            "void main() {\n" +
            "  vec3 c = texture2D(uTex, vUV).rgb;\n" +
            "  gl_FragColor = vec4(capped(c * c * uStrength, .08), 1.);\n" +
            "}\n";
    }
}
