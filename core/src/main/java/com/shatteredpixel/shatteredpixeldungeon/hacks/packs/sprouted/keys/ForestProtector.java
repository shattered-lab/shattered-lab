/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F actors/mobs/ForestProtector): the Field's guardian. Its bolt grows with the gnoll archers killed (k):
 * 5 + k/10 to 10 + k/5.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.watabou.utils.Random;

public class ForestProtector extends ProtectorMob {

	{
		HP = HT = 35;
		defenseSkill = 10;
		EXP = 5;
	}

	static int kills(){
		SproutedState s = SproutedState.peek();
		return s == null ? 0 : s.archers;
	}

	@Override
	public int zapDamage() {
		int k = kills();
		return Random.Int( 5 + k / 10, 10 + k / 5 );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 5, 10 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 16;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 5 );
	}
}
