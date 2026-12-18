/*
 * Shattered Lab, content pack "Warped: thrown weapons".
 * CurareShuriken: from Warped Pixel Dungeon (GabriWar, GPLv3), where it came from Sprouted Pixel Dungeon (dachhack).
 * Tier 2; a hit paralyzes the target for 3 turns.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;

public class CurareShuriken extends MissileWeapon {

	public static final float DURATION = 3f;

	{
		image = MissileSheet.CURARE_SHURIKEN;
		hitSound = Assets.Sounds.HIT;
		hitSoundPitch = 1.2f;

		tier = 2;
		baseUses = 5;
	}

	@Override
	public int min(int lvl) {
		return 2 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 6 + 2 * lvl;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		Buff.prolong(defender, Paralysis.class, DURATION);
		return super.proc(attacker, defender, damage);
	}

	//tells it apart from a plain shuriken

}
