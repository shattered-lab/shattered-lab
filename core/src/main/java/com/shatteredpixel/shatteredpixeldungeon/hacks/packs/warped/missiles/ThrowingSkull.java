/*
 * Shattered Lab, content pack "Warped: thrown weapons".
 * ThrowingSkull: from Warped Pixel Dungeon (GabriWar, GPLv3).
 * Tier 1, single use; marks the target's soul, thrown twice as fast.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SoulMark;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;

public class ThrowingSkull extends MissileWeapon {

	{
		image = MissileSheet.THROWING_SKULL;
		hitSound = Assets.Sounds.HIT;
		hitSoundPitch = 0.9f;

		bones = false;

		tier = 1;
		baseUses = 1;
		sticky = false;
		DLY = 0.5f; //2x speed
	}

	@Override
	public int defaultQuantity() {
		return 4;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		Buff.prolong(defender, SoulMark.class, SoulMark.DURATION);
		return super.proc(attacker, defender, damage);
	}
}
