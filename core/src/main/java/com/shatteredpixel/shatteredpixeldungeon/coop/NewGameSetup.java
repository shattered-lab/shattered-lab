/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * SPD Koop
 * Copyright (C) 2026 ceddie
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
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.scenes.HeroSelectScene;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

/**
 * What the host has chosen for a new game: difficulty, content packs, mod rules and challenges.
 * The other players see it while they choose their heroes, and get the same classes to choose from.
 */
public class NewGameSetup {

	private static final String DIFFICULTY = "d";
	private static final String PACKS      = "p";
	private static final String RULES      = "r";
	private static final String CHALLENGES = "c";
	private static final String SHOTS      = "s";
	private static final String TIMER      = "t";
	private static final String SECONDS    = "ts";

	public final BalanceParam.Difficulty difficulty;
	public final String[] packs;
	public final ArrayList<ModRule> rules = new ArrayList<>();
	public final int challenges;
	public final boolean shotsPass;
	public final TurnTimer.Mode timer;
	public final int seconds;

	public NewGameSetup( Bundle b ){
		difficulty = b.getInt( DIFFICULTY ) == 0 ? BalanceParam.Difficulty.EASY : BalanceParam.Difficulty.NORMAL;
		String[] ids = b.getStringArray( PACKS );
		packs = ids != null ? ids : new String[0];
		String[] rs = b.getStringArray( RULES );
		if (rs != null) for (String id : rs){
			ModRule r = ModRules.byId( id );
			if (r != null) rules.add( r );
		}
		challenges = b.getInt( CHALLENGES );
		shotsPass = b.getBoolean( SHOTS );
		timer = TurnTimer.Mode.values()[ Math.max( 0, Math.min( TurnTimer.Mode.values().length - 1, b.getInt( TIMER ) ) ) ];
		seconds = b.getInt( SECONDS );
	}

	//the choice made on this device
	public static Bundle offered(){
		Bundle b = new Bundle();
		b.put( DIFFICULTY, BalanceParam.offeredChoice().ordinal() );
		b.put( PACKS, Packs.chosenIds() );
		ArrayList<String> rules = new ArrayList<>();
		for (ModRule r : ModRules.offered()) if (ModRules.chosen( r.id() )) rules.add( r.id() );
		b.put( RULES, rules.toArray( new String[0] ) );
		b.put( CHALLENGES, SPDSettings.challenges() );
		b.put( SHOTS, BalanceParam.offeredShotsPass() );
		b.put( TIMER, BalanceParam.offeredTimer().ordinal() );
		b.put( SECONDS, BalanceParam.offeredSeconds() );
		return b;
	}

	//another player's device takes over the host's packs, its own switches stay as they are
	public void show(){
		Packs.share( packs );
		HeroSelectScene.setupChanged();
	}
}
