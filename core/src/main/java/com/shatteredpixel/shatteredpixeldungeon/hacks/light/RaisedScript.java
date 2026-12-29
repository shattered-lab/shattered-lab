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

/** Puts the light on what is drawn above the characters: walls, and the tips of high grass. */
public class RaisedScript extends NoosaScript {

    final Uniform uLayers = uniform("uLayers"), uLight = uniform("uLight"), uPixel = uniform("uPixel"), uOffset = uniform("uOffset"),
            uShade = uniform("uShade"), uBright = uniform("uBright"), uPast = uniform("uPast"),
            uKinds = uniform("uKinds"), uNoise = uniform("uNoise"), uView = uniform("uView"), uSize = uniform("uSize"), uTime = uniform("uTime"), uGold = uniform("uGold");

    @Override
    protected String shader() {
        return DevelopScript.VERTEX + Shaders.PRECISION +
            "varying vec2 vUV;\n" +
            "uniform float uOffset;\n" + //where these layers begin in the picture
            "uniform sampler2D uKinds, uNoise;\n" +
            "uniform vec4 uView;\n" +
            "uniform vec2 uSize;\n" +
            "uniform float uTime;\n" +
            DevelopScript.LIGHT + DevelopScript.GOLD + Shaders.TONE + Shaders.PAST +
            "void main() {\n" +
            "  vec2 at = floor(vUV) + .5;\n" +
            "  vec4 g = texture2D(uLayers, (at + vec2(0, uOffset)) * uPixel.xy);\n" +
            "  if (g.a < .01) { gl_FragColor = vec4(0); return; }\n" +
            "  float now = texture2D(uLight, at * uPixel.zw).a;\n" +
            "  vec3 own = g.rgb / g.a;\n" +
            "  gl_FragColor = vec4(past(tone(own * lightAt(at) + gold(own, floor(at + uView.xy), now)), now), g.a);\n" +
            "}\n";
    }
}
