/*
 * Shattered Lab, content pack "Warped: thrown weapons".
 * MindArrow: from Warped Pixel Dungeon (GabriWar, GPLv3).
 * Tier 2, single use; extra psychic damage and dread, thrown twice as fast.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;

public class MindArrow extends MissileWeapon {

	{
		image = MissileSheet.MIND_ARROW;
		hitSound = Assets.Sounds.HIT;
		hitSoundPitch = 1.3f;

		bones = false;

		tier = 2;
		baseUses = 1;
		sticky = false;
		DLY = 0.5f; //2x speed
	}

	@Override
	public int defaultQuantity() {
		return 2;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		//bonus psychic damage that ignores armor, scaling with the hero's level
		if (Dungeon.hero() != null) {
			defender.damage(Dungeon.hero().lvl, this);
		}
		if (defender.isAlive()) {
			Buff.affect(defender, Dread.class).object = attacker.id();
		}
		return super.proc(attacker, defender, damage);
	}
}
