/*
 * Shattered Lab, content pack "Warped: thrown weapons".
 * Skull: from Warped Pixel Dungeon (GabriWar, GPLv3), where it came from Sprouted Pixel Dungeon (dachhack).
 * Tier 1, plain.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;

public class Skull extends MissileWeapon {

	{
		image = MissileSheet.SKULL;
		hitSound = Assets.Sounds.HIT;
		hitSoundPitch = 0.9f;

		bones = false;

		tier = 1;
		baseUses = 5;
	}
}
