/*
 * Shattered Lab, content pack "Warped: thrown weapons".
 * HugeShuriken: from Warped Pixel Dungeon (GabriWar, GPLv3).
 * Tier 5, plain.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;

public class HugeShuriken extends MissileWeapon {

	{
		image = MissileSheet.HUGE_SHURIKEN;
		hitSound = Assets.Sounds.HIT_STAB;
		hitSoundPitch = 0.8f;

		tier = 5;
	}
}
