/*
 * Shattered Lab: whose eyes and lamps the dungeon light follows, up to four heroes in coop.
 * Part of the dungeon light, see DungeonLight.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.light;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;

/** The heroes on this floor: the one this device shows comes first, all others that can be seen after it. */
final class Eyes {

    static final int MOST = Party.MAX_HEROES;

    /** For each: x, height and z of the lamp in tiles, and how far it shines. 0 if there is none. */
    final float[] lamps = new float[MOST * 4];
    private final float[] x = new float[MOST], y = new float[MOST];
    private int count;

    /** Returns false if there is nobody to look from. */
    boolean follow(Level level) {
        count = 0;
        Hero viewer = Party.viewer();
        if (viewer == null) viewer = Party.first();
        if (viewer == null) return false;
        add(viewer, level);
        for (int i = 0; i < Party.size() && count < MOST; i++) {
            Hero hero = Party.get(i);
            if (hero == null || hero == viewer || !hero.isAlive() || hero.sprite == null || !hero.sprite.visible) continue;
            add(hero, level);
        }
        for (int i = count; i < MOST; i++) lamps[i * 4 + 3] = 0;
        return true;
    }

    private void add(Hero hero, Level level) {
        int at = count++;
        x[at] = hero.pos % level.width() + .5f;
        y[at] = hero.pos / level.width() + .5f;
        CharSprite sprite = hero.sprite;
        lamps[at * 4] = sprite == null ? x[at] : DungeonLight.feetX(sprite);
        lamps[at * 4 + 1] = .85f;
        lamps[at * 4 + 2] = (sprite == null ? y[at] + .4f : DungeonLight.feetZ(sprite)) + .3f;
        lamps[at * 4 + 3] = Math.max(1.8f, Math.min(5.2f, hero.viewDistance * .65f));
    }

    /** How far the nearest of them is, in tiles. */
    float far(float atX, float atY) {
        float best = Float.MAX_VALUE;
        for (int i = 0; i < count; i++) {
            float dx = atX - x[i], dy = atY - y[i];
            best = Math.min(best, dx * dx + dy * dy);
        }
        return count == 0 ? 0 : (float) Math.sqrt(best);
    }

    /** How much of their light gets to a place on the ground, 0 to 1.5, see ComposeScript. */
    float lamp(float atX, float atZ) {
        float most = 0;
        for (int i = 0; i < count; i++) {
            float dx = lamps[i * 4] - atX, dz = lamps[i * 4 + 2] - atZ, far = (float) Math.sqrt(dx * dx + .85f * .85f + dz * dz);
            float lamp = Math.max(0, 1 - far / lamps[i * 4 + 3]);
            most = Math.max(most, lamp * lamp * (3 - 2 * lamp) * (.85f / far + .35f) / 1.35f * 1.5f);
        }
        return most;
    }
}
