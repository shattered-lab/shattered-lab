/*
 * Shattered Lab: the dungeon light of Cram Dungeon, made to fit this mod.
 * Copyright (C) 2026 Svyyyaaat, Cram Dungeon (GPLv3), https://github.com/Svyyyaaat/CramDungeon
 *
 * This program is free software: you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.light;

import com.watabou.noosa.NoosaScript;

/** Puts one picture on another as it is, for {@link Turning}. */
public class TurnScript extends NoosaScript {

    @Override
    protected String shader() {
        return DevelopScript.VERTEX + Shaders.PRECISION +
            "varying vec2 vUV;\n" +
            "uniform sampler2D uTex;\n" +
            "void main() { gl_FragColor = texture2D(uTex, vUV); }\n";
    }
}
