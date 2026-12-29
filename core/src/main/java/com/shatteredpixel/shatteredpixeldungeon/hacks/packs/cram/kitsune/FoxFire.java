/*
 * Shattered Lab, content pack "Cram Dungeon: Oni and Kitsune".
 * Ported from Cram Dungeon by Svyyyaaat (GPLv3), a fork of Shattered Pixel Dungeon by Evan Debenham,
 * itself based on Pixel Dungeon by Watabou.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.kitsune;

import com.shatteredpixel.shatteredpixeldungeon.effects.EmoIcon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.Skin;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

/**
 * A little blue flame over the Kitsune while she looks like a monster, to tell her from the real
 * ones. It's gone as soon as she looks like something else. It shines a little, and that light is as blue as the flame.
 */
final class FoxFire extends EmoIcon {

    private static final String FLAME = "sprites/packs/cram_yokai/fox/flame.png";
    private static final int WIDTH = 5;
    private static final int HEIGHT = 7;
    private static final float FRAME_TIME = 0.12f;
    private static final String SHINE = "sprites/packs/cram_yokai/fox/shine.png";
    /** How well the shine around it can be seen. */
    private static final float HALO = 0.6f;

    private final CharSprite her;
    private final Skin skin;
    private final Image shine = new Image(SHINE);
    private float time;

    private FoxFire(CharSprite her, Skin skin) {
        super(her);
        texture(FLAME);
        show(0);
        this.her = her;
        this.skin = skin;
    }

    /** Dresses her up, with the flame. Without a skin she's herself again. */
    static void wear(CharSprite her, Skin skin) {
        her.skin(skin);
        if (skin != null) new FoxFire(her, skin);
    }

    private void show(int frame) {
        frame(texture.uvRect(frame * WIDTH, 0, (frame + 1) * WIDTH, HEIGHT));
    }

    @Override
    public void update() {
        //it's in the scene before it's finished
        if (skin == null) return;
        if (!her.wears(skin)) {
            killAndErase();
            return;
        }
        time += Game.elapsed;
        show((int) (time / FRAME_TIME) % (texture.width / WIDTH));
    }

    /** Asked right before drawing: only now everyone is where they'll be drawn. */
    @Override
    public boolean isVisible() {
        return skin != null && her.visible && skin.putOver(this, her) && super.isVisible();
    }

    @Override
    public void draw() {
        shine.camera = camera();
        shine.scale.set(scale);
        shine.x = x + (width() - shine.width()) / 2;
        //it hardly goes down, so that her face keeps its colors
        shine.y = y + (height() - shine.height()) / 2;
        //not added to what's there: in a bright place it would only get whiter, and not blue
        shine.hardlight(.14f, .52f, 1);
        shine.am = her.am * HALO;
        shine.draw();
        am = her.am;
        super.draw();
    }

    @Override
    public void destroy() {
        super.destroy();
        if (shine != null) shine.destroy();
    }
}
