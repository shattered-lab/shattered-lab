/*
 * Shattered Lab, content pack "Warped: thrown weapons".
 * Wave: from Warped Pixel Dungeon (GabriWar, GPLv3), where it came from Sprouted Pixel Dungeon (dachhack).
 * Tier 1, plain.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;

public class Wave extends MissileWeapon {

	{
		image = MissileSheet.WAVE;
		hitSound = Assets.Sounds.HIT;
		hitSoundPitch = 1.3f;

		bones = false;

		tier = 1;
		baseUses = 5;
	}
}
