/*
 * Shattered Lab, content pack "Cram Dungeon: Oni and Kitsune".
 * Ported from Cram Dungeon by Svyyyaaat (GPLv3), a fork of Shattered Pixel Dungeon by Evan Debenham,
 * itself based on Pixel Dungeon by Watabou.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram;

import com.watabou.gltextures.TextureCache;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.Scene;

/**
 * A picture behind a hero-sized sprite, for what doesn't fit into its frame: the
 * Kitsune's tails, the Oni's hair. Its cells are {@link Kitsune#TAIL_W} x
 * {@link Kitsune#TAIL_H}, with the hero's frame at the same place in each.
 */
public final class BackLayer {

    /** Size of a hero frame. */
    private static final int WIDTH = 12;

    private BackLayer() {
    }

    /** Which frame of the hero sheet {@code sprite} shows. */
    public static int frame(Image sprite) {
        return Math.round(sprite.frame().left * sprite.texture.width / WIDTH);
    }

    /**
     * Draws a cell of {@code layer} lined up with {@code sprite}.
     *
     * @param flipped the way the sprite is drawn right now. After a turn that isn't its
     *                flipHorizontal until the next animation frame
     */
    public static void draw(Image layer, int cell, int offX, int offY, Image sprite, boolean flipped, Camera camera) {
        place(layer, cell, offX, offY, sprite, flipped, camera);
        layer.draw();
    }

    private static void place(Image layer, int cell, int offX, int offY, Image sprite, boolean flipped, Camera camera) {
        layer.flipHorizontal = flipped;
        layer.frame(layer.texture.uvRect(cell * Kitsune.TAIL_W, 0, (cell + 1) * Kitsune.TAIL_W, Kitsune.TAIL_H));
        layer.scale.set(sprite.scale);
        if (flipped) {
            layer.x = sprite.x - (Kitsune.TAIL_W - Kitsune.HERO_X - WIDTH + offX) * sprite.scale.x;
        } else {
            layer.x = sprite.x - (Kitsune.HERO_X - offX) * sprite.scale.x;
        }
        layer.y = sprite.y - (Kitsune.HERO_Y - offY) * sprite.scale.y;
        layer.rm = sprite.rm;
        layer.gm = sprite.gm;
        layer.bm = sprite.bm;
        layer.am = sprite.am;
        layer.ra = sprite.ra;
        layer.ga = sprite.ga;
        layer.ba = sprite.ba;
        layer.aa = sprite.aa;
        layer.camera = camera;
    }

    private static Image hair, tails;
    /** Pictures and what they're drawn with only live as long as the scene. */
    private static Scene scene;

    /** Drawn right before a hero, or an image of one: what the picture of a hero has no room for. */
    public static void draw(CharSprite sprite, Hero hero, boolean flipped) {
        final Image layer = of(sprite, hero, flipped);
        if (layer == null) return;
        if (sprite.poise != null) {
            layer.x += sprite.poise.x;
            layer.y += sprite.poise.y - sprite.poise.up;
        }
        layer.draw();
    }

    /** That picture in its place, or null if there is none. */
    public static Image of(CharSprite sprite, Hero hero, boolean flipped) {
        if (hero == null || sprite.texture == null || sprite.frame() == null) return null;
        final boolean oni = Oni.is(hero), kitsune = Kitsune.is(hero);
        if (!oni && !kitsune) return null;
        if (scene != Game.scene()) {
            hair = tails = null;
            scene = Game.scene();
        }
        if (oni) {
            //not if she's disguised as someone else
            if (sprite.texture != TextureCache.get(Oni.SPRITES)) return null;
            if (hair == null) hair = new Image(Oni.HAIR);
            place(hair, frame(sprite), 0, 0, sprite, flipped, sprite.camera());
            return hair;
        } else {
            //she can't hide her tails
            final int[] off = Kitsune.frameOffset(frame(sprite));
            if (off == null) return null;
            if (tails == null) tails = new Image(Kitsune.TAILS);
            place(tails, Kitsune.tailCell(Kitsune.tails(hero)), off[0], off[1], sprite, flipped, sprite.camera());
            return tails;
        }
    }
}
