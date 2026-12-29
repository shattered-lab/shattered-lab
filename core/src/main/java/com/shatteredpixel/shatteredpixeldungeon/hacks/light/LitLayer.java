/*
 * Shattered Lab: the dungeon light of Cram Dungeon, made to fit this mod.
 * Copyright (C) 2026 Svyyyaaat, Cram Dungeon (GPLv3), https://github.com/Svyyyaaat/CramDungeon
 *
 * This program is free software: you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.light;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.watabou.noosa.Group;

/** Tiles that get light before they are shown. Without a {@link DungeonLight} it is a group like any other. */
public class LitLayer extends Group {

    private final DungeonLight light;
    private final boolean raised;

    /** @param raised whether this is what is drawn above the characters, and not the ground below them */
    public LitLayer(DungeonLight light, boolean raised) {
        this.light = light;
        this.raised = raised;
    }

    //see LitGroup
    @Override
    public synchronized void update() {
        Party.beginWorldUpdate();
        try {
            super.update();
        } finally {
            Party.endWorldUpdate();
        }
    }

    @Override
    public synchronized void draw() {
        if (light == null || !light.ready()) {
            super.draw();
        } else {
            light.show(raised);
        }
    }

    /** Draws the tiles themselves. */
    void drawAll() {
        super.draw();
    }
}
