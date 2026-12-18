/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F actors/mobs/GraveProtector): the Battle level's guardian. Its blows and bolt grow with the mossy
 * skeletons killed (s): melee 8 + s/10 to 15 + s/5, bolt 10 + s/10 to 25 + s/5.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.watabou.utils.Random;

public class GraveProtector extends ProtectorMob {

	{
		HP = HT = 55;
		defenseSkill = 15;
		EXP = 10;
	}

	static int kills(){
		SproutedState s = SproutedState.peek();
		return s == null ? 0 : s.skeletons;
	}

	@Override
	public int zapDamage() {
		int s = kills();
		return Random.Int( 10 + s / 10, 25 + s / 5 );
	}

	@Override
	public int damageRoll() {
		int s = kills();
		return Random.NormalIntRange( 8 + s / 10, 15 + s / 5 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 20;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 8 );
	}
}
