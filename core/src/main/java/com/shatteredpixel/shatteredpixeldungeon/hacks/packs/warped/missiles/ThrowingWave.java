/*
 * Shattered Lab, content pack "Warped: thrown weapons".
 * ThrowingWave: from Warped Pixel Dungeon (GabriWar, GPLv3).
 * Tier 1, single use; charms and enrages the target and takes a quarter of its health.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;

public class ThrowingWave extends MissileWeapon {

	{
		image = MissileSheet.THROWING_WAVE;
		hitSound = Assets.Sounds.HIT;
		hitSoundPitch = 1.3f;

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
		Buff.affect(defender, Amok.class, 10f);
		Buff.affect(defender, Charm.class, 5f).object = attacker.id();
		defender.damage(defender.HP / 4, this);
		return super.proc(attacker, defender, damage);
	}
}
