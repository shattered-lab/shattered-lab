/*
 * Shattered Lab, content pack "Sprouted: dew".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the violet dewdrop (F items/VioletDewdrop): 50 drops in a dew vial, 2 plain dewdrops without one (the
 * fork heals as much as a yellow drop there, a slip kept as it is). Dew protectors drop it.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew;

public class VioletDewdrop extends ColouredDewdrop {

	{
		image = DewSheet.VIOLET_DEWDROP;
	}

	@Override
	public int vialUnits() {
		return 50;
	}

	@Override
	public int dropUnits() {
		return 2;
	}
}
