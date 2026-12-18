/* Warped Pixel Dungeon by GabriWar (GPLv3), from Overgrown Pixel Dungeon by Anon. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WaterOfAwareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WaterOfHealth;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WellWater;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class Waterweed extends Plant {
	{
		image = 129;
		seedClass = Seed.class;
	}

	@Override
	public void activate(Char ch){
		int center = ch == null ? pos : ch.pos;
		for (int delta : PathFinder.NEIGHBOURS8){
			int cell = center + delta;
			if (!Dungeon.level.insideMap(cell)) continue;
			int tile = Dungeon.level.map[cell];
			if (tile == Terrain.EMPTY || tile == Terrain.GRASS){
				Level.set(cell, Terrain.WATER);
			} else if (tile == Terrain.EMPTY_WELL){
				Class<? extends WellWater> type = Random.oneOf(WaterOfAwareness.class, WaterOfHealth.class, WaterOfTransmutation.class);
				GameScene.add(Blob.seed(cell, 1, type));
				Level.set(cell, Terrain.WELL);
			} else continue;
			GameScene.updateMap(cell);
		}
	}

	public static class Seed extends Plant.Seed {
		{
			image = PantrySheet.SEED_WATERWEED;
			plantClass = Waterweed.class;
		}

		@Override
		public int value(){ return 30 * quantity; }
	}
}
