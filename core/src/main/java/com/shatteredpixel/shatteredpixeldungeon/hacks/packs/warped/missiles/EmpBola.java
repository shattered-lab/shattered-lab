/*
 * Shattered Lab, content pack "Warped: thrown weapons".
 * EmpBola: from Warped Pixel Dungeon (GabriWar, GPLv3).
 * Tier 2, single use; cripples, stuns and hurts constructs badly.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;

public class EmpBola extends MissileWeapon {

	{
		image = MissileSheet.EMP_BOLA;
		hitSound = Assets.Sounds.HIT;
		hitSoundPitch = 1f;

		bones = false;

		tier = 2;
		baseUses = 1;
		sticky = false;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		Buff.prolong(defender, Cripple.class, Cripple.DURATION);
		Buff.prolong(defender, Paralysis.class, 3f);
		if (Char.hasProp(defender, Char.Property.INORGANIC)) {
			defender.damage(defender.HT / 3, this);
		}
		return super.proc(attacker, defender, damage);
	}
}
