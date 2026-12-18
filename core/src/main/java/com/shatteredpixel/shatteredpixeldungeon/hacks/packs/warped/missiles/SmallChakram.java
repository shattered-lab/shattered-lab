/*
 * Shattered Lab, content pack "Warped: thrown weapons".
 * SmallChakram: from Warped Pixel Dungeon (GabriWar, GPLv3).
 * Tier 3, plain.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;

public class SmallChakram extends MissileWeapon {

	{
		image = MissileSheet.SMALL_CHAKRAM;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1.1f;

		tier = 3;
	}
}
