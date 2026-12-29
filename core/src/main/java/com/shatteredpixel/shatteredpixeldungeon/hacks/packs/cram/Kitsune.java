/*
 * Shattered Lab, content pack "Cram Dungeon: Oni and Kitsune".
 * Ported from Cram Dungeon by Svyyyaaat (GPLv3), a fork of Shattered Pixel Dungeon by Evan Debenham,
 * itself based on Pixel Dungeon by Watabou.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;

/**
 * What the Kitsune looks like. Before she was a class of her own she was a secret look for
 * the others; runs that were started with it keep it.
 */
public final class Kitsune {

    public static final String SPRITES = "sprites/packs/cram_yokai/kitsune.png";
    public static final String TAILS = "sprites/packs/cram_yokai/kitsune_tails.png";
    public static final int MAX_TAILS = 3;

    /** Like {@link Oni#SPLASH}. */
    public static final String SPLASH = "splashes/packs/cram_kitsune.jpg";

    /** Her picture for the ending, 24x32 like the class ones. */
    public static final String AVATAR = "sprites/packs/cram_yokai/kitsune_avatar.png";

    /** Size of a frame of hers. */
    public static final int WIDTH = 12;
    public static final int HEIGHT = 15;

    /** Each tail layer is a TAIL_W x TAIL_H cell with her 12x15 frame at (HERO_X, HERO_Y). */
    public static final int TAIL_W = 40;
    public static final int TAIL_H = 26;
    public static final int HERO_X = 20;
    public static final int HERO_Y = 7;

    // how far her body moves in each of the 21 hero frames; null hides the tails (death skulls)
    private static final int[][] FRAME_OFFSETS = {
            {0, 0}, {0, 0}, {0, 0}, {0, 0}, {0, 1}, {0, 0}, {0, 0}, {0, 1},
            null, null, null, null, null,
            {-1, 0}, {0, 0}, {1, 0}, {0, 0}, {0, 0}, {0, 0}, {0, 0}, {0, 0},
    };

    private Kitsune() {
    }

    public static boolean is(Hero hero) {
        return hero != null && hero.heroClass == HeroClass.KITSUNE;
    }

    /** How many she has: one more for the subclass, one more for the armor ability. */
    public static int tails(Hero hero) {
        return !is(hero) ? 1 : 1 + (hero.subClass != HeroSubClass.NONE ? 1 : 0) + (hero.armorAbility != null ? 1 : 0);
    }

    /** Which cell of the tail layer has that many tails. */
    public static int tailCell(int tails) {
        return Math.max(1, Math.min(tails, MAX_TAILS)) - 1;
    }

    /** Body offset for a frame of the hero sheet, or null when the tails should not show. */
    public static int[] frameOffset(int frame) {
        return frame >= 0 && frame < FRAME_OFFSETS.length ? FRAME_OFFSETS[frame] : null;
    }
}
