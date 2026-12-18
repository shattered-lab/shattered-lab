/*
 * Shattered Lab, content pack "Antiworld: monsters".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * SleepingGuard (HardMobs.SleepingGuard): a strong prison guard who sleeps through everything, blows
 * included. Only an alarm trap or a scroll of rage wakes him.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRage;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.AlarmTrap;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class SleepingGuard extends HardMob {

	private boolean awake;

	{
		spriteClass = AntiMobSprites.SleepingGuard.class;
		stats( 70, 12, 20, 18, 10, 5, 6, 14 );
		state = SLEEPING;
	}

	public void wake( int cell ){
		awake = true;
		state = WANDERING;
		super.beckon( cell );
	}

	public boolean awake(){
		return awake;
	}

	@Override
	protected boolean act(){
		if (!awake){
			state = SLEEPING;
			spend( TICK );
			return true;
		}
		return super.act();
	}

	@Override
	public void beckon( int cell ){
		if (awake) super.beckon( cell );
		else if (alarmed()) wake( cell );
	}

	//The fork wakes the guard from two hooks, in AlarmTrap and ScrollOfRage. Both call beckon() on every
	//monster of the level, so the guard checks which of them is calling instead of adding lines there.
	private static boolean alarmed(){
		String trap = AlarmTrap.class.getName(), rage = ScrollOfRage.class.getName();
		for (StackTraceElement e : new Throwable().getStackTrace()){
			if (trap.equals( e.getClassName() ) || rage.equals( e.getClassName() )) return true;
		}
		return false;
	}

	@Override
	public void aggro( Char ch ){
		if (awake) super.aggro( ch );
	}

	@Override
	public void damage( int dmg, Object src ){
		super.damage( dmg, src );
		if (!awake && isAlive()) state = SLEEPING;
	}

	@Override
	public void rollToDropLoot(){
		if (Random.Float() < .65f){
			drop( Generator.random( Random.Int( 2 ) == 0 ? Generator.Category.POTION : Generator.Category.SCROLL ) );
		}
	}

	private static final String AWAKE = "awake";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( AWAKE, awake );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		awake = bundle.getBoolean( AWAKE );
		if (!awake) state = SLEEPING;
	}
}
