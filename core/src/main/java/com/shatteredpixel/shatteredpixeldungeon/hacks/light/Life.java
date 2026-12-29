/*
 * Shattered Lab: the dungeon light of Cram Dungeon, made to fit this mod.
 * Copyright (C) 2026 Svyyyaaat, Cram Dungeon (GPLv3), https://github.com/Svyyyaaat/CramDungeon
 *
 * This program is free software: you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.light;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Quad;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.NoosaScript;
import com.watabou.utils.RectF;

import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;

/**
 * Small things that move by themselves: chains on the walls of the prison, and pages that sail down in the city.
 * What only is a few pixels of light is in {@link Air}. Nothing of it can be taken, or is in anyone's way.
 */
final class Life {

    private static final int SIZE = FloorLight.SIZE, MOST = 320;

    private final DungeonLight light;
    private final RegionLight region;
    private final View view;
    private final SmartTexture sheet = TextureCache.get(Assets.Environment.LAMPS);
    private final ArrayList<Chain> chains = new ArrayList<>();

    private final FloatBuffer quads = Quad.createSet(MOST);
    private final float[] corners = new float[16];
    private int count;

    Life(DungeonLight light, RegionLight region, View view) {
        this.light = light;
        this.region = region;
        this.view = view;
    }

    // --- chains

    /** How many pixels a chain is long, how fast it swings, how soon it is quiet again, and how far it can swing. */
    private static final int LONG = 11;
    private static final float SWINGS = 5.2f, QUIET = .8f, MOSTLY = 3.4f;

    private static final class Chain {
        final int cell, x, y, look;
        final float phase;
        float swing, speed;

        Chain(int cell, int x, int y, int look, float phase) {
            this.cell = cell;
            this.x = x;
            this.y = y;
            this.look = look;
            this.phase = phase;
        }
    }

    /** A wall one can't find a door in by looking for chains: a hidden one counts as a wall. */
    private boolean wall(int cell) {
        Level level = light.level();
        return level.map[cell] == Terrain.WALL || level.map[cell] == Terrain.SECRET_DOOR;
    }

    private boolean covered(int cell) {
        Level level = light.level();
        int x = cell % level.width(), y = cell / level.width();
        for (CustomTilemap custom : level.customTiles) {
            if (x >= custom.tileX && y >= custom.tileY && x < custom.tileX + custom.tileW && y < custom.tileY + custom.tileH) return true;
        }
        return false;
    }

    /** Looks for places on the walls where there is no torch. */
    void hang(List<FloorLight.Lamp> torches) {
        chains.clear();
        if (region.life != RegionLight.CHAINS) return;
        Level level = light.level();
        int width = level.width(), seed = (int) Dungeon.seedCurDepth();
        for (int cell = width; cell < level.length() - width; cell++) {
            float chance = Air.hash(seed + cell * 7);
            if (chance > .19f || !wall(cell) || covered(cell)) continue;
            int below = level.map[cell + width];
            if (below == Terrain.WALL_DECO || wall(cell + width) || (Terrain.flags[below] & Terrain.PASSABLE) == 0 || below == Terrain.DOOR || below == Terrain.OPEN_DOOR) continue;
            boolean free = true;
            for (FloorLight.Lamp torch : torches) free &= Math.abs(torch.x - cell % width - .5f) > 1.2f || Math.abs(torch.z - cell / width - 1.3f) > .7f;
            if (!free) continue;
            int x = cell % width * SIZE, y = cell / width * SIZE + 4;
            float phase = Air.hash(seed + cell * 13) * 6.28f;
            if (chance < .07f) {
                //two of them, for both hands
                chains.add(new Chain(cell, x + 2, y, 0, phase));
                chains.add(new Chain(cell, x + 9, y, 0, phase + 1));
            } else {
                chains.add(new Chain(cell, x + 3 + (int) (chance * 100) % 6, y, chance < .13f ? 0 : 1, phase));
            }
        }
    }

    /** They swing a little all the time, and more if someone runs past. */
    void swing(Group characters, float time, float delta) {
        if (chains.isEmpty()) return;
        delta = Math.min(.05f, delta);
        for (Gizmo g : LitGroup.members(characters)) {
            if (!(g instanceof CharSprite) || !g.exists || !g.isVisible()) continue;
            CharSprite sprite = (CharSprite) g;
            float dx = Poise.movesX(sprite), dy = Poise.movesY(sprite);
            if (dx == 0 && dy == 0) continue;
            float x = DungeonLight.feetX(sprite) * SIZE, y = DungeonLight.feetZ(sprite) * SIZE;
            for (Chain chain : chains) {
                if (Math.abs(chain.x + 2 - x) < 13 && y > chain.y && y < chain.y + 34) chain.speed += dx * 1.5f + (dx == 0 ? Math.abs(dy) * (chain.phase > 3 ? .7f : -.7f) : 0);
            }
        }
        for (Chain chain : chains) {
            if (!view.shows(chain.x - 8, chain.y - 8, chain.x + 16, chain.y + 24)) continue;
            float idle = .62f * (float) Math.sin(time * 1.15f + chain.phase);
            chain.speed += ((idle - chain.swing) * SWINGS * SWINGS - 2 * QUIET * chain.speed) * delta;
            chain.swing = Math.max(-MOSTLY, Math.min(MOSTLY, chain.swing + chain.speed * delta));
        }
    }

    /** They are part of the wall, and get their light with it. */
    Gizmo onWalls() {
        return new Gizmo() {
            @Override
            public void draw() {
                if (chains.isEmpty() || !light.extras()) return;
                for (int shadow = 1; shadow >= 0; shadow--) {
                    begin();
                    for (Chain chain : chains) {
                        if (!wall(chain.cell) || !view.shows(chain.x - 8, chain.y - 8, chain.x + 16, chain.y + 24)) continue;
                        for (int row = 0; row < LONG; row++) {
                            int x = chain.x + shadow + Math.round(chain.swing * row / (LONG - 1f));
                            add(chain.look * 8, SIZE + row, 5, 1, x, chain.y + row + shadow);
                        }
                    }
                    show(camera(), shadow == 1 ? 0 : 1, shadow == 1 ? .4f : 1);
                }
            }
        };
    }

    // --- pages

    /** One for a square of so many tiles, now and then. How long one sails and lies there in seconds, and from how high it comes in pixels. */
    private static final int APART = 5;
    private static final float SAILS = 5.2f, LIES = 1.8f, HIGH = 46;

    private float time;

    /** Those that are there now: where they come down, how far they have come and how long they lie there, 0 to 1, which way they sail, and how well they are seen. */
    private static final int PAGES = 48, EACH = 6;
    private final float[] pages = new float[PAGES * EACH];
    private int sailing;

    /** Where they are is up to the time alone. */
    private void findPages() {
        sailing = 0;
        int size = APART * SIZE, seed = (int) Dungeon.seedCurDepth();
        for (int cellY = Math.max(0, view.y / size); cellY * size < view.y + view.height + HIGH; cellY++) {
            for (int cellX = Math.max(0, view.x / size); cellX * size < view.x + view.width; cellX++) {
                int one = seed + (cellX * 57 + cellY * 131) * 17;
                float each = 15 + 11 * Air.hash(one), all = time / each + Air.hash(one + 1);
                int turn = (int) all;
                float age = (all - turn) * each;
                if (age > SAILS + LIES || sailing == PAGES) continue;
                float x = (cellX + Air.hash(one + turn * 7 + 2)) * size, y = (cellY + Air.hash(one + turn * 11 + 3)) * size;
                if (light.ground(x, y) != DungeonLight.FLOOR || light.ground(x + 5, y) != DungeonLight.FLOOR) continue;
                float seen = light.inSight(x, y);
                if (seen <= 0) continue;
                int at = sailing++ * EACH;
                pages[at] = x;
                pages[at + 1] = y;
                pages[at + 2] = Math.min(1, age / SAILS);
                pages[at + 3] = Math.max(0, age - SAILS) / LIES;
                pages[at + 4] = Air.hash(one + turn * 5 + 4);
                pages[at + 5] = seen;
            }
        }
    }

    /** Those that lie there, and the shadows of the others. */
    Gizmo onGround() {
        return new Gizmo() {
            @Override
            public void draw() {
                if (region.life != RegionLight.PAGES || !light.extras()) return;
                findPages();
                begin();
                for (int i = 0; i < sailing * EACH; i += EACH) {
                    float sails = pages[i + 2];
                    if (sails < 1 && sails > .25f) add(33, SIZE + 1, 4, 1, Math.round(pages[i] + sway(sails, pages[i + 4])) + 1, (int) pages[i + 1]);
                }
                show(camera(), 0, .3f);
                for (int part = 0; part < 2; part++) {
                    begin();
                    for (int i = 0; i < sailing * EACH; i += EACH) {
                        float lies = pages[i + 3];
                        if (lies > 0 && lies > .8f == (part == 1)) add(16, SIZE, 6, 5, Math.round(pages[i]), (int) pages[i + 1] - 4);
                    }
                    show(camera(), 1, part == 1 ? .5f : 1);
                }
            }
        };
    }

    private static float sway(float sails, float turn) {
        return (float) Math.sin(sails * Math.PI * 5) * (turn < .5f ? 9 : -9) * (1 - sails * .35f);
    }

    private final RectF whole = new RectF(0, 0, 1, 1);

    /** Those that are still in the air. */
    void draw() {
        if (region.life != RegionLight.PAGES || !light.extras()) return;
        light.sprites();
        for (int i = 0; i < sailing * EACH; i += EACH) {
            float x = pages[i], y = pages[i + 1], sails = pages[i + 2], turn = pages[i + 4];
            if (sails >= 1) continue;
            float tilt = (float) Math.cos(sails * Math.PI * 5) * (turn < .5f ? 1 : -1);
            //it is flat where it turns around, and sinks faster in between
            float up = HIGH * (1 - sails) + 2.5f * (float) Math.cos(sails * Math.PI * 10) * (1 - sails);
            int look = Math.abs(tilt) < .38f ? 32 : tilt > 0 ? 24 : 40;
            light.stand(x / SIZE, y / SIZE);
            begin();
            add(look, SIZE, 6, look == 32 ? 2 : 4, Math.round(x + sway(sails, turn)), Math.round(y - up) - 4);
            NoosaScript.get().picture(sheet, whole, false);
            show(Camera.main, 1, Math.min(1, sails * 8) * pages[i + 5]);
        }
        light.done();
    }

    void time(float time) {
        this.time = time;
    }

    // --- drawing

    private void begin() {
        count = 0;
        ((Buffer) quads).position(0);
    }

    private void add(int left, int top, int width, int height, int x, int y) {
        if (count == MOST) return;
        Quad.fill(corners, x, x + width, y, y + height, left / (float) sheet.width, (left + width) / (float) sheet.width,
                top / (float) sheet.height, (top + height) / (float) sheet.height);
        quads.put(corners);
        count++;
    }

    private void show(Camera camera, float bright, float alpha) {
        ((Buffer) quads).position(0);
        if (count == 0 || alpha <= 0) return;
        NoosaScript script = NoosaScript.get();
        sheet.bind();
        script.camera(camera);
        script.uModel.valueM4(DungeonLight.IDENTITY);
        script.lighting(bright, bright, bright, alpha, 0, 0, 0, 0);
        script.drawQuadSet(quads, count);
    }
}
