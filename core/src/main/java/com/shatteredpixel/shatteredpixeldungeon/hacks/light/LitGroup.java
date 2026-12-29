/*
 * Shattered Lab: the dungeon light of Cram Dungeon, made to fit this mod.
 * Copyright (C) 2026 Svyyyaaat, Cram Dungeon (GPLv3), https://github.com/Svyyyaaat/CramDungeon
 *
 * This program is free software: you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.light;

import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.ShieldHalo;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GhostSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Visual;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Characters or items, each in the light where they stand. Without a light it is like any other group,
 * but the light can still look at what is in it. */
public class LitGroup extends Group {

    private final DungeonLight light;

    public LitGroup(DungeonLight light) {
        this.light = light;
    }

    static List<Gizmo> members(Group group) {
        return group instanceof LitGroup && group.length > 0 ? ((LitGroup) group).copy() : Collections.<Gizmo>emptyList();
    }

    private final ArrayList<Gizmo> copy = new ArrayList<>();

    private synchronized List<Gizmo> copy() {
        copy.clear();
        for (Gizmo g : members) if (g != null) copy.add(g);
        return copy;
    }

    //the same as the world layers of the game scene have: callbacks in here are not about the hero on this device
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
            return;
        }
        boolean lit = false;
        for (int i = 0; i < length; i++) {
            Gizmo g = members.get(i);
            if (g == null || !g.exists || !g.isVisible()) continue;
            boolean stands = g instanceof CharSprite || g instanceof ItemSprite;
            if (stands != lit) {
                if (stands) light.sprites();
                else light.done();
                lit = stands;
            }
            if (stands && !light.standsAt((Visual) g)) lit = stands = false;
            g.draw();
        }
        if (lit) light.done();
    }

    /** How much light the rays around champions give, and shields. They are there all the time, unlike a spell. */
    private static final float FAINT = .16f;

    /** With less light, and less color in it. */
    private static void drawFaintly(Visual visual) {
        float rm = visual.rm, gm = visual.gm, bm = visual.bm, ra = visual.ra, ga = visual.ga, ba = visual.ba;
        float grey = (rm + gm + bm) / 3, plus = (ra + ga + ba) / 3;
        visual.rm = (rm * .65f + grey * .35f) * FAINT;
        visual.gm = (gm * .65f + grey * .35f) * FAINT;
        visual.bm = (bm * .65f + grey * .35f) * FAINT;
        visual.ra = (ra * .65f + plus * .35f) * FAINT;
        visual.ga = (ga * .65f + plus * .35f) * FAINT;
        visual.ba = (ba * .65f + plus * .35f) * FAINT;
        visual.draw();
        visual.rm = rm;
        visual.gm = gm;
        visual.bm = bm;
        visual.ra = ra;
        visual.ga = ga;
        visual.ba = ba;
    }

    /** Spells fly among the characters, and a few of those shine themselves. */
    synchronized void drawShining() {
        for (int i = 0; i < length; i++) {
            Gizmo g = members.get(i);
            if (g == null || !g.exists || !g.isVisible()) continue;
            if (g instanceof Flare || g instanceof ShieldHalo) drawFaintly((Visual) g);
            else if (g instanceof GhostSprite || !(g instanceof CharSprite || g instanceof ItemSprite)) g.draw();
        }
    }
}
