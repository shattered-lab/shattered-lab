/*
 * Shattered Lab, content pack "Cram Dungeon: Oni and Kitsune".
 * Ported from Cram Dungeon by Svyyyaaat (GPLv3), a fork of Shattered Pixel Dungeon by Evan Debenham,
 * itself based on Pixel Dungeon by Watabou.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.kitsune;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.CramSheet;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/**
 * What the Kitsune throws. Picking them up takes no time, and as a monster every turn of
 * hers costs something.
 */
public class OfferingCoin extends MissileWeapon {

    {
        image = CramSheet.OFFERING_COIN;
        hitSound = Assets.Sounds.HIT;
        hitSoundPitch = 1.4f;

        bones = false;

        tier = 1;
        baseUses = 12;
        sticky = false;
    }

    @Override
    public float pickupDelay() {
        return 0; //picked up instantly
    }

    @Override
    public int max(int lvl) {
        return  4 * tier +                      //4 base, down from 5
                (tier == 1 ? 2*lvl : tier*lvl); //scaling unchanged
    }
}
