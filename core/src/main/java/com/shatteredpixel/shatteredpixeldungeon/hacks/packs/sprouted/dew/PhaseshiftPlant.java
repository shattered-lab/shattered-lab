/*
 * Shattered Lab, content pack "Sprouted: dew".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the phase pitcher (F plants/Phaseshift). Its seed grows on a little water of transmutation; an item dropped
 * or thrown onto the plant is transmuted by that water and the plant withers. Stepping on it does nothing. It
 * only grows on a floor with no active water of transmutation: a seed thrown there just lands.
 * Port notes: the water is Warped's well of transmutation (warped_pantry WaterOfTransmutation; its own
 * subclass here, so the plant can use it). 4.0.2 plants wither whenever their cell is pressed, so the plant
 * decides itself, from the item lying on its cell, whether it transmuted something.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.WaterOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class PhaseshiftPlant extends Plant {

	{
		image = DewSheet.PLANT_PHASESHIFT;
		seedClass = Seed.class;
	}

	@Override
	public void trigger() {
		Heap heap = Dungeon.level.heaps.get( pos );
		if (heap == null || heap.isEmpty()) return;

		Water water = (Water) Dungeon.level.blobs.get( Water.class );
		if (water != null && water.eat( pos )) {
			GameScene.updateMap( pos );
			wither();
		}
	}

	@Override
	public void activate( Char ch ) {
		//all in trigger()
	}

	//true while water of transmutation is active on this floor: a well, or another phase pitcher's
	//(F Phaseshift.checkWater)
	public static boolean blocked( Level level ) {
		Blob well = level.blobs.get( WaterOfTransmutation.class );
		Blob pitcher = level.blobs.get( Water.class );
		return (well != null && well.volume > 0) || (pitcher != null && pitcher.volume > 0);
	}

	//the water of transmutation a phase pitcher grows on
	public static class Water extends WaterOfTransmutation {

		public boolean eat( int cell ) {
			return volume > 0 && cur != null && cur[cell] > 0 && affect( cell );
		}
	}

	public static class Seed extends Plant.Seed {

		{
			image = DewSheet.SEED_PHASESHIFT;
			plantClass = PhaseshiftPlant.class;
		}

		@Override
		protected void onThrow( int cell ) {
			if (blocked( Dungeon.level )) {
				GLog.n( Messages.get( PhaseshiftPlant.class, "no_wells" ) );
				Heap heap = Dungeon.level.drop( this, cell );
				if (!heap.isEmpty() && heap.sprite != null) heap.sprite.drop( cell );
			} else {
				super.onThrow( cell );
			}
		}

		@Override
		public Plant couch( int pos, Level level ) {
			Flytrap.seedWater( pos, Water.class, level );
			return super.couch( pos, level );
		}
	}
}
