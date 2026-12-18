// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// DROUGHT, terrain step (tcpd/hooks/level/Drought.kt): after the painter made half the usual water and grass
// (TooCruel.waterFactor, grassFactor), 80% of what is left becomes plain floor.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.level;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.utils.Random;

public final class Drought {

	private Drought(){}

	public static final float CHANCE = 0.8f;

	public static void apply(Level level){
		for (int i = 0; i < level.length(); i++){
			int terrain = level.map[i];
			boolean grass = terrain == Terrain.GRASS || terrain == Terrain.HIGH_GRASS || terrain == Terrain.FURROWED_GRASS;
			//the fork first turns grass into embers, then into floor in the next line: floor it is
			if ((grass || terrain == Terrain.WATER) && Random.Float() < CHANCE){
				level.map[i] = Terrain.EMPTY;
			}
		}
		level.buildFlagMaps();
	}
}
