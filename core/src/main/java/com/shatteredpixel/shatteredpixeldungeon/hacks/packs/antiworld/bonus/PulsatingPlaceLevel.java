/*
 * Shattered Lab, content pack "Antiworld: bonus floors".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The Pulsating Place: twelve rooms of living flesh that contract every 12 turns.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus;

public class PulsatingPlaceLevel extends BonusLevel {

	@Override
	protected boolean flesh(){
		return true;
	}

	@Override
	protected String id(){
		return "pulsating_place";
	}
}
