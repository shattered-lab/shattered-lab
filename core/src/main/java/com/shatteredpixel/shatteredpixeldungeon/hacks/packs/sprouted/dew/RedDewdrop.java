/*
 * Shattered Lab, content pack "Sprouted: dew".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the red dewdrop (F items/RedDewdrop): 5 drops in a dew vial, 5 plain dewdrops without one.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew;

public class RedDewdrop extends ColouredDewdrop {

	{
		image = DewSheet.RED_DEWDROP;
	}

	@Override
	public int vialUnits() {
		return 5;
	}

	@Override
	public int dropUnits() {
		return 5;
	}
}
