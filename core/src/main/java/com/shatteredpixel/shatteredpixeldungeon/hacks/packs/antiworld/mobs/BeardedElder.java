/*
 * Shattered Lab, content pack "Antiworld: monsters".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * BeardedElder (HardMobs.BeardedElder): an old dwarf who never fights. He wanders, and when he sees the
 * hero he calls every monster of the floor to the hero's cell, then again 8 turns later.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class BeardedElder extends HardMob {

	public static final int COOLDOWN = 8;

	private int alarmCooldown;

	{
		spriteClass = AntiMobSprites.BeardedElder.class;
		stats( 55, 4, 9, 18, 12, 3, 9, 24 );
	}

	@Override
	protected boolean act(){
		if (alarmCooldown > 0) alarmCooldown--;
		if (paralysed == 0 && alarmCooldown == 0 && seesHero()){
			summonAlarm( Dungeon.hero().pos );
			alarmCooldown = COOLDOWN;
			spend( TICK );
			return true;
		}
		return wander();
	}

	public static void summonAlarm( int target ){
		for (Mob m : new ArrayList<>( Dungeon.level.mobs )) m.beckon( target );
	}

	public int alarmCooldown(){
		return alarmCooldown;
	}

	private static final String ALARM_CD = "alarm_cd";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( ALARM_CD, alarmCooldown );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		alarmCooldown = bundle.getInt( ALARM_CD );
	}
}
