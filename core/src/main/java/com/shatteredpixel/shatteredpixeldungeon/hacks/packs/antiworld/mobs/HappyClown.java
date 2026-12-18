/*
 * Shattered Lab, content pack "Antiworld: monsters".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * HappyClown (PrisonRewardMobs.HappyClown): teleports away every third turn while hunting, and drops 99
 * scrolls of teleportation.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class HappyClown extends Mob {

	public static final int PERIOD = 3;
	public static final int SCROLLS = 99;

	private int clock;

	{
		spriteClass = AntiMobSprites.HappyClown.class;
		HP = HT = 34;
		EXP = 5;
		maxLvl = 25;
		defenseSkill = 9;
		state = HUNTING;
		lootChance = 0;
	}

	@Override
	public int damageRoll(){
		return Random.NormalIntRange( 4, 9 );
	}

	@Override
	public int attackSkill( Char target ){
		return 15;
	}

	@Override
	protected boolean act(){
		if (state == HUNTING && ++clock >= PERIOD && paralysed == 0 && buff( Roots.class ) == null){
			clock = 0;
			if (ScrollOfTeleportation.teleportChar( this )){
				spend( TICK );
				return true;
			}
		}
		return super.act();
	}

	@Override
	public void rollToDropLoot(){
		CrabGnoll.dropReward( this, new ScrollOfTeleportation().quantity( SCROLLS ) );
		super.rollToDropLoot();
	}

	private static final String CLOCK = "clown_clock";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( CLOCK, clock );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		clock = bundle.getInt( CLOCK );
	}
}
