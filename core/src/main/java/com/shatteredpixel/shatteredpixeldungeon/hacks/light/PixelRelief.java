/*
 * Shattered Lab: the dungeon light of Cram Dungeon, made to fit this mod.
 * Copyright (C) 2026 Svyyyaaat, Cram Dungeon (GPLv3), https://github.com/Svyyyaaat/CramDungeon
 *
 * This program is free software: you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.light;

import com.badlogic.gdx.graphics.Pixmap;

import java.nio.ByteBuffer;

/**
 * Gives the flat pictures of the tiles some depth: next to a dark pixel, light from the side finds an edge.
 * That's how the joints between bricks catch the light of a torch.
 */
final class PixelRelief {

    private static final int SIZE = FloorLight.SIZE;
    private static final float STRENGTH = 2.6f;

    private final int columns, tiles;
    private final float[] slopeX, slopeY;
    private final int width;
    private int[] colors; //only while it is made

    private static Pixmap lastSheet;
    private static PixelRelief last;

    /** The one for this sheet. The last one is kept, most floors look like the one before. */
    static synchronized PixelRelief of(Pixmap sheet) {
        if (lastSheet != sheet) {
            last = new PixelRelief(sheet);
            lastSheet = sheet;
        }
        return last;
    }

    static synchronized void forget() {
        lastSheet = null;
        last = null;
    }

    private PixelRelief(Pixmap sheet) {
        columns = sheet.getWidth() / SIZE;
        tiles = columns * (sheet.getHeight() / SIZE);
        slopeX = new float[tiles * SIZE * SIZE];
        slopeY = new float[tiles * SIZE * SIZE];
        width = sheet.getWidth();
        colors = new int[width * sheet.getHeight()];
        ByteBuffer pixels = sheet.getPixels();
        boolean direct = sheet.getFormat() == Pixmap.Format.RGBA8888;
        for (int i = 0; i < colors.length; i++) {
            colors[i] = !direct ? sheet.getPixel(i % width, i / width)
                    : (pixels.get(i * 4) & 0xFF) << 24 | (pixels.get(i * 4 + 1) & 0xFF) << 16 | (pixels.get(i * 4 + 2) & 0xFF) << 8 | pixels.get(i * 4 + 3) & 0xFF;
        }
        for (int tile = 0; tile < tiles; tile++) {
            for (int y = 0; y < SIZE; y++) {
                for (int x = 0; x < SIZE; x++) {
                    int at = (tile * SIZE + y) * SIZE + x;
                    slopeX[at] = STRENGTH * (light(tile, x - 1, y, x, y) - light(tile, x + 1, y, x, y));
                    slopeY[at] = STRENGTH * (light(tile, x, y - 1, x, y) - light(tile, x, y + 1, x, y));
                }
            }
        }
        colors = null;
    }

    /** How bright a pixel is. If it is empty or in another tile, it counts as the one in the middle. */
    private float light(int tile, int x, int y, int middleX, int middleY) {
        int color = x < 0 || y < 0 || x >= SIZE || y >= SIZE ? 0 : pixel(tile, x, y);
        if ((color & 0xFF) < 128) color = pixel(tile, middleX, middleY);
        if ((color & 0xFF) < 128) return 0;
        return ((color >>> 24) * .35f + (color >>> 16 & 0xFF) * .5f + (color >>> 8 & 0xFF) * .15f) / 255f;
    }

    private int pixel(int tile, int x, int y) {
        return colors[tile % columns * SIZE + x + (tile / columns * SIZE + y) * width];
    }

    float x(int tile, int x, int y) {
        return tile < 0 || tile >= tiles ? 0 : slopeX[(tile * SIZE + y) * SIZE + x];
    }

    float y(int tile, int x, int y) {
        return tile < 0 || tile >= tiles ? 0 : slopeY[(tile * SIZE + y) * SIZE + x];
    }
}
