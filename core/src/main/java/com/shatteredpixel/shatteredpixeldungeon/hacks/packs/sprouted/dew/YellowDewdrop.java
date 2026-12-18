/*
 * Shattered Lab, content pack "Sprouted: dew".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the yellow dewdrop (F items/YellowDewdrop): 2 drops in a dew vial, 2 plain dewdrops without one.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew;

public class YellowDewdrop extends ColouredDewdrop {

	{
		image = DewSheet.YELLOW_DEWDROP;
	}

	@Override
	public int vialUnits() {
		return 2;
	}

	@Override
	public int dropUnits() {
		return 2;
	}
}
