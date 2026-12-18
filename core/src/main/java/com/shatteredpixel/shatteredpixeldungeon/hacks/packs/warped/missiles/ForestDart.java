/*
 * Shattered Lab, content pack "Warped: thrown weapons".
 * ForestDart: from Warped Pixel Dungeon (GabriWar, GPLv3), where it came from Sprouted Pixel Dungeon (dachhack).
 * Tier 2; bites much harder into living things. All forest darts share one set, so they stack like darts.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.watabou.utils.Random;

public class ForestDart extends MissileWeapon {

	{
		image = MissileSheet.FOREST_DART;
		hitSound = Assets.Sounds.HIT;
		hitSoundPitch = 1.1f;

		bones = false;

		tier = 2;
		baseUses = 5;

		//all forest darts share a set ID, so separate finds stack (as the vanilla darts do)
		setID = 0L;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		//the undead and the inorganic take a smaller bonus than living things
		if (Char.hasProp(defender, Char.Property.INORGANIC)
				|| Char.hasProp(defender, Char.Property.UNDEAD)) {
			damage += Random.IntRange(damage, damage * 2);
		} else {
			damage += Random.IntRange(damage * 2, damage * 5);
		}
		return super.proc(attacker, defender, damage);
	}


}
