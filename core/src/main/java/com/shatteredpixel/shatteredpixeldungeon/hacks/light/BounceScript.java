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

/**
 * The color that lit ground gives to what is next to it, as a picture that is four times smaller. Each of its points
 * is all the pixels it stands for, so that what is on the ground there leaves its color, but not its shape.
 */
public class BounceScript extends NoosaScript {

    final Uniform uLayers = uniform("uLayers"), uLight = uniform("uLight"), uPixel = uniform("uPixel");

    @Override
    protected String shader() {
        return DevelopScript.VERTEX + Shaders.PRECISION +
            "varying vec2 vUV;\n" +
            DevelopScript.LIGHT +
            "vec3 shine(vec2 at) {\n" +
            "  vec4 g = texture2D(uLayers, at * uPixel.xy);\n" +
            "  vec4 light = texture2D(uLight, at * uPixel.zw);\n" +
            "  return g.rgb * step(.5, g.a) * light.rgb * light.rgb * light.a;\n" +
            "}\n" +
            "vec3 row(vec2 at) { return shine(at) + shine(at + vec2(1, 0)) + shine(at + vec2(2, 0)) + shine(at + vec2(3, 0)); }\n" +
            "void main() {\n" +
            "  vec2 at = floor(gl_FragCoord.xy) * " + DungeonLight.GLOW + ". + .5;\n" +
            "  vec3 c = (row(at) + row(at + vec2(0, 1)) + row(at + vec2(0, 2)) + row(at + vec2(0, 3))) / 16.;\n" +
            //the square root, as there are so few steps for dark colors
            "  gl_FragColor = vec4(sqrt(c), 1.);\n" +
            "}\n";
    }
}
