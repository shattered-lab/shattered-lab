/*
 * Shattered Lab: the dungeon light of Cram Dungeon, made to fit this mod.
 * Copyright (C) 2026 Svyyyaaat, Cram Dungeon (GPLv3), https://github.com/Svyyyaaat/CramDungeon
 *
 * This program is free software: you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.light;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.GLVersion;
import com.badlogic.gdx.utils.BufferUtils;
import com.watabou.glwrap.Texture;

import java.nio.IntBuffer;

/**
 * A picture that is drawn anew for each frame. It grows with what has to fit in. It is made without the
 * framebuffers of libGDX: those are brought back by libGDX itself when the phone loses them, and get in the
 * way of the ones the post effects have.
 */
final class Target {

    private static final int STEP = 64;

    private final int filter;
    private int texture, frame, width, height;
    private GLVersion context;

    /** The framebuffer that is the screen, or whatever the frame is drawn into. It isn't always 0 (iOS). */
    private static int screen;
    private static GLVersion screenContext;
    private static final IntBuffer number = BufferUtils.newIntBuffer(16);

    Target(boolean smooth) {
        filter = smooth ? GL20.GL_LINEAR : GL20.GL_NEAREST;
    }

    /** Has to be called before the first {@link #start} of a frame. */
    static void begin() {
        if (screenContext == Gdx.graphics.getGLVersion()) return;
        screenContext = Gdx.graphics.getGLVersion();
        number.clear();
        Gdx.gl.glGetIntegerv(GL20.GL_FRAMEBUFFER_BINDING, number);
        screen = number.get(0);
    }

    /** From here on everything is drawn into this picture. It is empty at first. */
    void start(int width, int height) {
        //the phone may have thrown everything away while the game was in the background
        if (!isThere()) forget();
        if (texture == 0 || this.width < width || this.height < height) {
            int w = Math.max(this.width, (width + STEP - 1) / STEP * STEP), h = Math.max(this.height, (height + STEP - 1) / STEP * STEP);
            dispose();
            create(w, h);
        } else {
            Gdx.gl.glBindFramebuffer(GL20.GL_FRAMEBUFFER, frame);
        }
        Gdx.gl.glViewport(0, 0, width, height);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    }

    private void create(int width, int height) {
        context = Gdx.graphics.getGLVersion();
        texture = Gdx.gl.glGenTexture();
        frame = Gdx.gl.glGenFramebuffer();
        this.width = width;
        this.height = height;
        Gdx.gl.glBindTexture(GL20.GL_TEXTURE_2D, texture);
        Gdx.gl.glTexImage2D(GL20.GL_TEXTURE_2D, 0, GL20.GL_RGBA, width, height, 0, GL20.GL_RGBA, GL20.GL_UNSIGNED_BYTE, null);
        Gdx.gl.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_MIN_FILTER, filter);
        Gdx.gl.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_MAG_FILTER, filter);
        Gdx.gl.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_WRAP_S, GL20.GL_CLAMP_TO_EDGE);
        Gdx.gl.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_WRAP_T, GL20.GL_CLAMP_TO_EDGE);
        Texture.clear();
        Gdx.gl.glBindFramebuffer(GL20.GL_FRAMEBUFFER, frame);
        Gdx.gl.glFramebufferTexture2D(GL20.GL_FRAMEBUFFER, GL20.GL_COLOR_ATTACHMENT0, GL20.GL_TEXTURE_2D, texture, 0);
        check();
    }

    /** Some drivers can't draw into every picture. */
    static void check() {
        int status = Gdx.gl.glCheckFramebufferStatus(GL20.GL_FRAMEBUFFER);
        if (status != GL20.GL_FRAMEBUFFER_COMPLETE) throw new IllegalStateException("Dungeon light: framebuffer " + status);
    }

    /** From here on everything is drawn to the screen again. */
    static void stop() {
        Gdx.gl.glBindFramebuffer(GL20.GL_FRAMEBUFFER, screen);
        Gdx.gl.glViewport(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
    }

    /** Whether what was drawn last is still there. */
    boolean isThere() {
        return texture != 0 && context == Gdx.graphics.getGLVersion();
    }

    int width() {
        return width;
    }

    int height() {
        return height;
    }

    /** The caller has to tell {@link Texture} about it, which only knows what it bound itself. */
    void bind(int unit) {
        Gdx.gl.glActiveTexture(GL20.GL_TEXTURE0 + unit);
        Gdx.gl.glBindTexture(GL20.GL_TEXTURE_2D, texture);
    }

    void dispose() {
        if (isThere()) {
            Gdx.gl.glDeleteFramebuffer(frame);
            Gdx.gl.glDeleteTexture(texture);
        }
        forget();
    }

    private void forget() {
        texture = frame = width = height = 0;
        context = null;
    }
}
