/*
 * Shattered Lab, content pack "Antiworld: monsters".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * HostileHand (PrisonRewardMobs.HostileHand, on the fork's DeadHand): a zombie's hand that crawls after
 * the hero. It gives no experience.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.utils.Random;

public class HostileHand extends Mob {

	{
		spriteClass = AntiMobSprites.HostileHand.class;
		HP = HT = 15;
		defenseSkill = 8;
		EXP = 0;
		lootChance = 0;
		alignment = Alignment.ENEMY;
		intelligentAlly = false;
		state = HUNTING;
	}

	@Override
	public int damageRoll(){
		return Random.NormalIntRange( 2, 5 );
	}

	@Override
	public int drRoll(){
		return Random.NormalIntRange( 0, 2 );
	}

	@Override
	public int attackSkill( Char target ){
		return 14;
	}

	@Override
	public boolean reset(){
		return true;
	}
}
