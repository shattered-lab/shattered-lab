/*
 * Shattered Lab, content pack "Sprouted: dew".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the upgrade eater (F plants/Flytrap). Its seed grows on a little water of upgrade eating; an item dropped
 * or thrown onto the plant is eaten by that water (goo or a seed, WaterOfUpgradeEating) and the plant
 * withers. Stepping on it does nothing. Only one grows on a floor at a time: a seed thrown while another
 * upgrade eater's water is there just lands.
 * Port notes: 4.0.2 plants wither whenever their cell is pressed, so the plant decides itself, from the item
 * lying on its cell, whether it ate. The "one per floor" check ignores the Library garden's well of upgrade
 * eating, which the fork does not have.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class Flytrap extends Plant {

	{
		image = DewSheet.PLANT_FLYTRAP;
		seedClass = Seed.class;
	}

	@Override
	public void trigger() {
		//nothing lies here: a creature stepped on it
		Heap heap = Dungeon.level.heaps.get( pos );
		if (heap == null || heap.isEmpty()) return;

		WaterOfUpgradeEating water = (WaterOfUpgradeEating) Dungeon.level.blobs.get( WaterOfUpgradeEating.class );
		if (water != null && water.eat( pos )) {
			GameScene.updateMap( pos );
			wither();
		}
	}

	@Override
	public void activate( Char ch ) {
		//all in trigger()
	}

	//true while another upgrade eater grows here: water of upgrade eating outside a well (F Flytrap.checkWater)
	public static boolean growing( Level level ) {
		return plantWater( level, level.blobs.get( WaterOfUpgradeEating.class ) );
	}

	static boolean plantWater( Level level, Blob water ) {
		if (water == null || water.volume <= 0 || water.cur == null) return false;
		for (int i = 0; i < water.cur.length && i < level.length(); i++) {
			if (water.cur[i] > 0 && level.map[i] != Terrain.WELL && level.map[i] != Terrain.EMPTY_WELL) return true;
		}
		return false;
	}

	//the plant's water, put in the scene when the level is the one played
	static <T extends Blob> void seedWater( int pos, Class<T> type, Level level ) {
		T water = Blob.seed( pos, 1, type, level );
		if (water != null && level == Dungeon.level && ShatteredPixelDungeon.scene() instanceof GameScene) {
			GameScene.add( water );
		}
	}

	public static class Seed extends Plant.Seed {

		{
			image = DewSheet.SEED_FLYTRAP;
			plantClass = Flytrap.class;
		}

		@Override
		protected void onThrow( int cell ) {
			if (growing( Dungeon.level )) {
				GLog.n( Messages.get( Flytrap.class, "one_per_floor" ) );
				Heap heap = Dungeon.level.drop( this, cell );
				if (!heap.isEmpty() && heap.sprite != null) heap.sprite.drop( cell );
			} else {
				super.onThrow( cell );
			}
		}

		@Override
		public Plant couch( int pos, Level level ) {
			seedWater( pos, WaterOfUpgradeEating.class, level );
			return super.couch( pos, level );
		}
	}
}
