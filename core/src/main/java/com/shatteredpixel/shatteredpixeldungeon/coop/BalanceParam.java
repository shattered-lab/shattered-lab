/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.coop;

import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.Locale;

/**
 * Every balance value with its range and the value for two heroes. A game keeps its values in the save (E55). Both difficulties have the
 * same values, they only differ in saving.
 * docs/balancing.md describes what they do.
 */
public enum BalanceParam {

	//Enemies
	MOB_STRENGTH( Group.ENEMIES, 50, 300, 100, Unit.PERCENT ),
	MOB_COUNT( Group.ENEMIES, 50, 300, 100, Unit.PERCENT ),

	//Items
	UPGRADE_MULT( Group.ITEMS, 100, 400, 150, Unit.PERCENT ),
	ITEM_MULT( Group.ITEMS, 100, 400, 150, Unit.PERCENT ),
	FOOD_MULT( Group.ITEMS, 100, 400, 200, Unit.PERCENT ),

	//Downed and revive
	REVIVE_TURNS( Group.REVIVE, 1, 8, 1, Unit.PLAIN ),
	REVIVE_COOLDOWN( Group.REVIVE, 0, 100, 25, Unit.PLAIN ),
	INVOLUNTARY_REVIVE_HP( Group.REVIVE, 5, 50, 10, Unit.PERCENT ),
	EXHAUSTED_DURATION( Group.REVIVE, 10, 150, 50, Unit.PLAIN ),
	EXHAUSTED_DAMAGE( Group.REVIVE, 30, 100, 75, Unit.PERCENT ),
	EXHAUSTED_ACCURACY( Group.REVIVE, 30, 100, 80, Unit.PERCENT ),

	//Moving together
	STAIRS_DISTANCE( Group.TEAM, 1, 6, 2, Unit.PLAIN ),
	PARTNER_DETOUR( Group.TEAM, 0, 8, 2, Unit.PLAIN ),
	PARTNER_DETOUR_NEAR( Group.TEAM, 0, 16, 8, Unit.PLAIN ),
	PARTNER_WAITS( Group.TEAM, 0, 5, 2, Unit.PLAIN ),
	GIVE_TIME( Group.TEAM, 1, 5, 1, Unit.PLAIN ),
	//1: shots and spells fly past the partners on the way to their target
	SHOTS_PASS( Group.TEAM, 0, 1, 0, Unit.PLAIN ),
	//TurnTimer.Mode, and its seconds
	TURN_TIMER( Group.TEAM, 0, 3, 0, Unit.PLAIN ),
	TURN_SECONDS( Group.TEAM, 1, 30, 3, Unit.PLAIN );

	public enum Group { ENEMIES, ITEMS, REVIVE, TEAM }
	public enum Unit { PLAIN, PERCENT }

	//an easy game can be saved by hand, a normal one can't
	public enum Difficulty { EASY, NORMAL }

	public final Group group;
	public final int min, max;
	public final int normal;
	public final Unit unit;

	//the value of the running game
	private int value;

	BalanceParam( Group group, int min, int max, int normal, Unit unit ){
		this.group = group;
		this.min = min;
		this.max = max;
		this.normal = normal;
		this.unit = unit;
		value = normal;
	}

	public int get(){
		return value;
	}

	//the host changes a running game
	public void set( int value ){
		this.value = Math.max( min, Math.min( max, value ) );
	}

	//a percent value as a factor
	public float factor(){
		return value / 100f;
	}

	public String key(){
		return name().toLowerCase( Locale.ENGLISH );
	}

	//marks games saved with the revive rule of 1 turn / 10 % HP
	private static final String REVIVE_RULE = "coop_bal_revive_rule";

	public static void restoreLegacy( int strength, int count ){
		MOB_STRENGTH.value = Math.max( MOB_STRENGTH.min, Math.min( MOB_STRENGTH.max, strength ) );
		MOB_COUNT.value = Math.max( MOB_COUNT.min, Math.min( MOB_COUNT.max, count ) );
	}

	private static final String SAVING = "coop_saving";
	private static boolean saving = false;

	public static boolean savingAllowed(){
		return saving;
	}

	//the difficulty of the running game
	public static Difficulty difficulty(){
		return saving ? Difficulty.EASY : Difficulty.NORMAL;
	}

	//what players choose for the next new game
	public static void offer( Difficulty difficulty ){
		SPDSettings.put( SAVING, difficulty == Difficulty.EASY );
	}

	public static Difficulty offeredChoice(){
		return SPDSettings.getBoolean( SAVING, false ) ? Difficulty.EASY : Difficulty.NORMAL;
	}

	private static final String OFFERED_SHOTS = "coop_shots_pass";

	public static void offerShotsPass( boolean value ){
		SPDSettings.put( OFFERED_SHOTS, value );
	}

	public static boolean offeredShotsPass(){
		return SPDSettings.getBoolean( OFFERED_SHOTS, false );
	}

	private static final String OFFERED_TIMER = "coop_turn_timer", OFFERED_SECONDS = "coop_turn_seconds";

	public static void offerTimer( TurnTimer.Mode mode, int seconds ){
		SPDSettings.put( OFFERED_TIMER, mode.ordinal() );
		SPDSettings.put( OFFERED_SECONDS, seconds );
	}

	public static TurnTimer.Mode offeredTimer(){
		return TurnTimer.Mode.values()[ SPDSettings.getInt( OFFERED_TIMER, 0, TURN_TIMER.min, TURN_TIMER.max ) ];
	}

	public static int offeredSeconds(){
		return SPDSettings.getInt( OFFERED_SECONDS, TURN_SECONDS.normal, TURN_SECONDS.min, TURN_SECONDS.max );
	}

	//a new coop game. More heroes share a floor: it has more and stronger enemies, and more to find
	public static void useOffered( int heroes ){
		useNormal();
		int more = Math.max( 0, heroes - 2 );
		MOB_STRENGTH.value += 25 * more;
		MOB_COUNT.value += 25 * more;
		UPGRADE_MULT.value += 50 * more;
		ITEM_MULT.value += 50 * more;
		FOOD_MULT.value += 100 * more;
		SHOTS_PASS.value = offeredShotsPass() ? 1 : 0;
		TURN_TIMER.value = offeredTimer().ordinal();
		TURN_SECONDS.value = offeredSeconds();
		saving = offeredChoice() == Difficulty.EASY;
	}

	public static void useNormal(){
		for (BalanceParam p : values()) p.value = p.normal;
		saving = false;
	}

	//a range out of two values which can be set independently: "at most" never goes below "at least"
	public static int roll( BalanceParam lowest, BalanceParam highest ){
		return Random.NormalIntRange( lowest.get(), Math.max( lowest.get(), highest.get() ) );
	}

	public static void storeInBundle( Bundle bundle ){
		for (BalanceParam p : values()) bundle.put( "coop_bal_" + p.key(), p.value );
		bundle.put( REVIVE_RULE, 2 );
		bundle.put( SAVING, saving );
	}

	//games from before this table know only some values, the others are the normal ones
	public static void restoreFromBundle( Bundle bundle ){
		for (BalanceParam p : values()){
			String key = "coop_bal_" + p.key();
			int stored = bundle.contains( key ) ? bundle.getInt( key ) : p.normal;
			//older games have whole multiples of the items (2 instead of 200 %) and keep what they had
			if (p.group == Group.ITEMS && stored < 10) stored *= 100;
			p.value = Math.max( p.min, Math.min( p.max, stored ) );
		}
		//older games get the new revive rule
		if (!bundle.contains( REVIVE_RULE )){
			REVIVE_TURNS.value = REVIVE_TURNS.normal;
		}
		//older easy games are known by their three times as many items, they can still be saved
		saving = bundle.contains( SAVING ) ? bundle.getBoolean( SAVING ) : ITEM_MULT.value == 300 && FOOD_MULT.value == 300;
	}
}
