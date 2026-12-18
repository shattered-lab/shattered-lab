/*
 * Shattered Lab, content pack "Antiworld: bonus floors".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The Settling Tanks: nine rooms of the sewers, each around a tank of sludge with a bridge.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus;

public class SettlingTanksLevel extends BonusLevel {

	@Override
	protected boolean flesh(){
		return false;
	}

	@Override
	protected String id(){
		return "settling_tanks";
	}
}
