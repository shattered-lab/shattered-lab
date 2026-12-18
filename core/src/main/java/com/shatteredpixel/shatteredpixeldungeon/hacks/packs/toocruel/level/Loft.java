// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// LOFT, terrain step (tcpd/hooks/level/MiscModifiers.kt, applyLoft): every wall inside the level becomes a chasm, the
// border stays wall. Boss floors and branches too, as in the fork, but not the Blacksmith's mine: its gold is in the
// walls and a chasm there drops the hero into a new mine, away from the quest.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.level;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.MiningLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;

public final class Loft {

	private Loft(){}

	public static boolean skips(Level level){
		return level instanceof MiningLevel;
	}

	public static void apply(Level level){
		if (skips(level)) return;
		int[] map = level.map;
		for (int i = 0; i < level.length(); i++){
			if ((map[i] == Terrain.WALL || map[i] == Terrain.WALL_DECO) && level.insideMap(i)){
				map[i] = Terrain.CHASM;
			} else if (!level.insideMap(i)){
				map[i] = Terrain.WALL;
			}
		}
		level.buildFlagMaps();
		level.cleanWalls();
	}
}
