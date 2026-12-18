/*
 * Shattered Lab, content pack "Sprouted: dew".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the dewcatcher (F plants/Dewcatcher; named DewcatcherPlant here, apart from the game's own dewcatcher of the
 * wand of regrowth). Shaking it (stepping on it, or anything landing on it) sheds coloured dew on each of the
 * 8 cells around it that can be walked: violet 1 in 10, else red 1 in 5, else yellow 1 in 3. It withers only
 * half the time.
 * Port note: 4.0.2 plants wither before they act, so this one sheds its dew first and then withers or not.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class DewcatcherPlant extends Plant {

	{
		image = DewSheet.PLANT_DEWCATCHER;
		seedClass = Seed.class;
	}

	@Override
	public void trigger() {
		explodeDew( Dungeon.level, pos );
		if (Random.Int( 2 ) == 0) {
			super.trigger();
		}
	}

	@Override
	public void activate( Char ch ) {
		//the dew is shed in trigger()
	}

	//F Dewcatcher.explodeDew
	public static void explodeDew( Level level, int cell ) {
		for (int n : PathFinder.NEIGHBOURS8) {
			int c = cell + n;
			if (c >= 0 && c < level.length() && level.passable[c]) {
				Item dew = shed();
				if (dew != null) {
					Heap heap = level.drop( dew, c );
					if (heap.sprite != null) heap.sprite.drop();
				}
			}
		}
	}

	//the dew of one cell: violet 1 in 10, else red 1 in 5, else yellow 1 in 3, else none
	public static Item shed() {
		if (Random.Int( 10 ) == 1) {
			return new VioletDewdrop();
		} else if (Random.Int( 5 ) == 1) {
			return new RedDewdrop();
		} else if (Random.Int( 3 ) == 1) {
			return new YellowDewdrop();
		}
		return null;
	}

	public static class Seed extends Plant.Seed {

		{
			image = DewSheet.SEED_DEWCATCHER;
			plantClass = DewcatcherPlant.class;
		}
	}
}
