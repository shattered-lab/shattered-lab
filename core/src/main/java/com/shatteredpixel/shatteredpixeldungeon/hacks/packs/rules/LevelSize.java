/*
 * Shattered Lab
 * Shared helpers of the two level size rules (SmallDungeon, BiggerDungeon), called by the //SHD hooks in
 * RegularLevel. With neither rule on, every helper gives the vanilla answer.
 * Ported from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3) "Bigger" game mode: levels get the maximum
 * number of standard and special rooms, large rooms and loops between all neighbouring rooms.
 * The fork's mode also changed the number of floors per chapter; that part is NOT ported.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.Builder;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.RegularBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;

public class LevelSize {

	public static boolean bigger(){
		return ModRules.on(BiggerDungeon.ID);
	}

	public static boolean smaller(){
		return ModRules.on(SmallDungeon.ID);
	}

	//standard and special rooms are always rolled at their maximum, like on a "large" level
	public static boolean forceMax(){
		return bigger();
	}

	//number of standard rooms of the level, after the vanilla roll (and the "large" level bonus)
	public static int standards(int vanilla){
		if (smaller()) return Math.max(3, (int)Math.ceil(vanilla * 0.6f));
		return vanilla;
	}

	//loops: bigger levels connect every pair of neighbouring rooms
	public static void tune(Builder builder){
		if (bigger() && builder instanceof RegularBuilder){
			((RegularBuilder) builder).setExtraConnectionChance(1f);
		}
	}

	//the size of standard room number i of n: vanilla is "anything up to what is left"; bigger levels
	//want large rooms at least. Returns false if the room can't have that size (the caller rolls another).
	public static boolean setSizeCat(StandardRoom room, int standards, int i){
		if (bigger()){
			int max = (int)(standards * 1.25f) - i - 1;
			if (max >= 1) return room.setSizeCat(1, max);
		}
		return room.setSizeCat(standards - i);
	}
}
