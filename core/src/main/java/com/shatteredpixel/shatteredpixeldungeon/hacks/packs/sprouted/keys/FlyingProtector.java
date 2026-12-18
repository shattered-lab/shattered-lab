/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F actors/mobs/FlyingProtector.java): the guardian of the Chasm, the only monster there. A protector with the
 * numbers of the fork's depth 33 (HP 147, defence 37, accuracy 42, armour 0 to 33, melee 20 to 30), a bolt of 25
 * to 39, no loot and no shout.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.watabou.utils.Random;

public class FlyingProtector extends ProtectorMob {

	//the fork's depth of the Chasm, which its numbers use
	public static final int DEPTH = 33;

	{
		spriteClass = KeySprites.FlyingProtector.class;

		HP = HT = 15 + DEPTH * 4;
		defenseSkill = 4 + DEPTH;
		EXP = 18;

		lootChance = 0;
	}

	@Override
	public int zapDamage() {
		return Random.Int( 25, 40 );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 20, 30 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 9 + DEPTH;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, DEPTH );
	}

	@Override
	protected boolean shouts() {
		return false;
	}
}
