/*
 * Shattered Lab, content pack "Cram Dungeon: Oni and Kitsune".
 * Ported from Cram Dungeon by Svyyyaaat (GPLv3), a fork of Shattered Pixel Dungeon by Evan Debenham,
 * itself based on Pixel Dungeon by Watabou.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.oni;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

/** Wayward: far less accurate until it lands a hit. */
public class Astray extends FlavourBuff {

    public static final float TURNS = 10f;
    public static final float ACCURACY = 0.25f;

    {
        type = buffType.NEGATIVE;
        announced = true;
    }

    @Override
    public int icon() {
        return BuffIndicator.VERTIGO;
    }

    @Override
    public void tintIcon(Image icon) {
        icon.hardlight(0.6f, 0.6f, 1f);
    }

    @Override
    public float iconFadePercent() {
        return Math.max(0, (TURNS - visualcooldown()) / TURNS);
    }

    @Override
    public String desc() {
        return Messages.get(this, target instanceof Hero ? "desc_her" : "desc", dispTurns(visualcooldown()));
    }
}
