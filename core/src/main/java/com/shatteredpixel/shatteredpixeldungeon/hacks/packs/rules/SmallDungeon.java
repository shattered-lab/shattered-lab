/*
 * Shattered Lab
 * Mod rule inspired by Summoning Pixel Dungeon (TrashboxBobylev, GPLv3), game mode "Small": regular levels
 * are smaller, with about 60% of the standard rooms (at least 3). The fork's mode shortened the whole
 * dungeon instead; here the 26 floors stay, only the size of each level changes. Logic in LevelSize.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;

public class SmallDungeon extends ModRule {

	public static final String ID = "summoning_small";

	@Override
	public String id(){
		return ID;
	}

	@Override
	public String[] conflicts(){
		return new String[]{BiggerDungeon.ID};
	}
}
