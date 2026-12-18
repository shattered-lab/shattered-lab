/*
 * Shattered Lab
 * Mod rule from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3), game mode "Bigger": regular levels are
 * bigger. Standard and special rooms are always rolled at their maximum, rooms are large when they can
 * be, and every pair of neighbouring rooms is connected (many loops). The depth structure stays 26 floors.
 * Logic in LevelSize.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;

public class BiggerDungeon extends ModRule {

	public static final String ID = "summoning_bigger";

	@Override
	public String id(){
		return ID;
	}

	@Override
	public String[] conflicts(){
		return new String[]{SmallDungeon.ID};
	}
}
