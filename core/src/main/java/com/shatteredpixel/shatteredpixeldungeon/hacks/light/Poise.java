/*
 * Shattered Lab: the dungeon light of Cram Dungeon, made to fit this mod.
 * Copyright (C) 2026 Svyyyaaat, Cram Dungeon (GPLv3), https://github.com/Svyyyaaat/CramDungeon
 *
 * This program is free software: you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.light;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.Game;
import com.watabou.noosa.MovieClip;
import com.watabou.utils.PointF;

/**
 * Gives a character some weight: a small hop with each step, a step into a blow, and whoever is hit gives way.
 * Only the picture moves. Where they are, how long all of it takes, and when a blow lands is up to the game.
 */
public final class Poise {

    private static final float TILE = FloorLight.SIZE;

    /** How high a hop is in pixels, and how many tiles it takes. */
    private static final float HOP = 1.6f, STRIDE = 2;
    /** How far they go into a blow in pixels, and how long it takes to step back. */
    private static final float LEAN = 3, RECOVER = .14f;
    /** The part of the drawn attack in which the arm comes down. They move just then, and are still for the rest of it. */
    private static final float SWINGS = .45f, SWUNG = .6f;
    /** How fast those who are hit are back in their place. */
    private static final float STAND = 17;

    /** Where the picture is instead, in pixels, and how high above the ground. */
    public float x, y, up;
    /** How far they went since the last frame, in pixels. */
    float movesX, movesY;

    private float lastX, lastY, walked, stands = 1;
    private float wayX, wayY, time, lands = -1, lean;
    private float pushX, pushY, speedX, speedY;

    /** Moves a picture along that is about to be drawn. */
    public void move(float[] matrix) {
        matrix[12] += x;
        matrix[13] += y;
    }

    public void lift(float[] matrix) {
        matrix[13] -= up;
    }

    static float movesX(CharSprite sprite) {
        return sprite.poise == null ? 0 : sprite.poise.movesX;
    }

    static float movesY(CharSprite sprite) {
        return sprite.poise == null ? 0 : sprite.poise.movesY;
    }

    /** Called once for each frame, returns the one the sprite has from now on: none as long as there is no light. */
    public static Poise follow(Poise poise, CharSprite sprite, Char ch, boolean walks) {
        if (DungeonLight.current() == null || !DungeonLight.current().works()) return null;
        if (poise == null) poise = new Poise();
        poise.follow(sprite, ch, walks);
        return poise;
    }

    private void follow(CharSprite sprite, Char ch, boolean walks) {
        DungeonLight light = DungeonLight.current();
        float delta = Math.min(.05f, Game.elapsed);
        step(light, sprite, ch, walks, delta);
        lean(delta);
        float e = (float) Math.exp(-STAND * delta), c = speedX + STAND * pushX, d = speedY + STAND * pushY;
        pushX = (pushX + c * delta) * e;
        pushY = (pushY + d * delta) * e;
        speedX = (speedX - STAND * c * delta) * e;
        speedY = (speedY - STAND * d * delta) * e;
        x = wayX * lean + pushX;
        y = wayY * lean + pushY;
    }

    private void step(DungeonLight light, CharSprite sprite, Char ch, boolean walks, float delta) {
        float feetX = sprite.x + sprite.width() / 2, feetY = sprite.y + sprite.height();
        float dx = feetX - lastX, dy = feetY - lastY, way = (float) Math.sqrt(dx * dx + dy * dy) / TILE;
        lastX = feetX;
        lastY = feetY;
        movesX = way < 1 ? dx : 0;
        movesY = way < 1 ? dy : 0;
        //nobody hops who flies or swims, and between two tiles there may be a frame without a step
        if (ch.flying || ch.pos < 0 || ch.pos >= Dungeon.level.water.length || Dungeon.level.water[ch.pos]) {
            stands = 1;
        } else if (walks && way < 1) {
            boolean starts = stands > .07f;
            float before = starts ? 0 : walked;
            stands = 0;
            walked = before + way;
            boolean lands = (int) (walked / STRIDE) > (int) (before / STRIDE);
            if ((starts || lands) && sprite.visible) light.grit().dust(feetX, feetY, dx, dy, starts ? 3 : 2);
            up = HOP * (float) Math.abs(Math.sin(walked / STRIDE * Math.PI));
            return;
        } else {
            stands += delta;
        }
        if (stands > .03f) up = Math.max(0, up - delta * 22);
    }

    private void lean(float delta) {
        float to = 0;
        if (lands > 0) {
            time += delta;
            float share = time / lands;
            if (share >= 1) {
                float left = 1 - (time - lands) / RECOVER;
                if (left <= 0) lands = -1;
                else to = LEAN * left * left * (3 - 2 * left);
            } else if (share > SWINGS) {
                float left = Math.max(0, 1 - (share - SWINGS) / (SWUNG - SWINGS));
                to = LEAN * (1 - left * left);
            }
        }
        lean += (to - lean) * (1 - (float) Math.exp(-delta * 120));
    }

    /** They start to strike at another cell, and that many seconds later it lands. */
    public static void strike(CharSprite sprite, int to, MovieClip.Animation blow) {
        if (sprite.poise != null && sprite.ch != null && blow != null) sprite.poise.strike(sprite.ch.pos, to, blow.delay * blow.frames.length);
    }

    private void strike(int from, int to, float seconds) {
        int width = Dungeon.level.width();
        float dx = to % width - from % width, dy = to / width - from / width, far = (float) Math.sqrt(dx * dx + dy * dy);
        if (far == 0) return;
        wayX = dx / far;
        wayY = dy / far;
        time = 0;
        lands = Math.max(.05f, seconds);
    }

    /** They are hit from there. How hard is the part of their health that is gone. */
    public static void struck(CharSprite sprite, PointF from, int damage) {
        if (sprite.poise == null || sprite.ch == null) return;
        sprite.poise.struck(sprite, from, damage / (float) Math.max(1, sprite.ch.HT), !Char.hasProp(sprite.ch, Char.Property.IMMOVABLE));
    }

    private void struck(CharSprite sprite, PointF from, float hard, boolean gives) {
        DungeonLight light = DungeonLight.current();
        PointF at = sprite.center();
        float dx = at.x - from.x, dy = at.y - from.y, far = (float) Math.sqrt(dx * dx + dy * dy);
        if (light == null || far < 1) return;
        dx /= far;
        dy /= far;
        hard = Math.min(1, hard * 3);
        if (gives) {
            float speed = (hard == 0 ? 1 : 2 + 1.5f * hard) * STAND * (float) Math.E;
            speedX = dx * speed;
            speedY = dy * speed;
        }
        light.grit().sparks(at.x - dx * sprite.width() * .3f, at.y - dy * sprite.height() * .3f, dx, dy, 3 + Math.round(6 * hard));
    }
}
