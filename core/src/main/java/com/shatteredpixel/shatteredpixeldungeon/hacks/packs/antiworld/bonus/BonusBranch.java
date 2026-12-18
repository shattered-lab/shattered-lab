/*
 * Shattered Lab, content pack "Antiworld: bonus floors".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * BonusBranch: the two bonus floors as one-floor branches, at the fork's depths: the Settling Tanks (branch 15,
 * depth 6) and the Pulsating Place (branch 16, depth 21). They have no gate of their own: the Antiworld door
 * of the Library leads to them, and they lead back to it. The game's floor-to-floor teleports would land in
 * the main dungeon, so they are off here; the Lab's own travel works.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus;

import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.noosa.Image;

public abstract class BonusBranch extends Branch {

	protected abstract Level level();

	@Override
	public Level newLevel( int depth ){
		return depth == entryDepth() ? level() : null;
	}

	@Override
	public boolean libraryGate(){
		return false;
	}

	@Override
	public boolean noTeleport(){
		return true;
	}

	@Override
	public int signColor(){
		return AntiworldDoor.COLOR;
	}

	public static class Tanks extends BonusBranch {

		public static final int ID = 15, DEPTH = 6;

		@Override
		public int id(){
			return ID;
		}

		@Override
		public int entryDepth(){
			return DEPTH;
		}

		@Override
		protected Level level(){
			return new SettlingTanksLevel();
		}

		@Override
		public Image icon(){
			return new Image( BonusMobSprite.DIR + "drowned_rat.png", 0, 0, 16, 16 );
		}
	}

	public static class Pulsating extends BonusBranch {

		public static final int ID = 16, DEPTH = 21;

		@Override
		public int id(){
			return ID;
		}

		@Override
		public int entryDepth(){
			return DEPTH;
		}

		@Override
		protected Level level(){
			return new PulsatingPlaceLevel();
		}

		@Override
		public Image icon(){
			return new Image( BonusMobSprite.DIR + "leukocyte.png", 0, 0, 16, 16 );
		}
	}
}
