/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F actors/mobs/VaultProtector): the gold vault's guardian, bolt 30 to 69.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.watabou.utils.Random;

public class VaultProtector extends ProtectorMob {

	{
		HP = HT = 35;
		defenseSkill = 10;
		EXP = 5;
	}

	@Override
	public int zapDamage() {
		return Random.Int( 30, 70 );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 20, 40 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 35;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 20 );
	}
}
