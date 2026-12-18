/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F actors/mobs/FishProtector): the Fishing level's guardian, bolt 25 to 59. It also resists invisibility,
 * as in the fork.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.watabou.utils.Random;

public class FishProtector extends ProtectorMob {

	{
		HP = HT = 75;
		defenseSkill = 25;
		EXP = 15;

		resistances.add( Invisibility.class );
	}

	@Override
	public int zapDamage() {
		return Random.Int( 25, 60 );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 12, 20 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 25;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 15 );
	}
}
