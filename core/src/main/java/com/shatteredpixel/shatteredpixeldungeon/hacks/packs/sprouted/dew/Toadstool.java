/*
 * Shattered Lab, content pack "Sprouted: dew".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the toadstool mushroom (F items/Mushroom; named Toadstool here, apart from the edible mushrooms of the warped
 * pantry). The tinkerers take it for an upgrade of the dew vial. With the rule "Dew Draw" one lies on floor 1.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;

public class Toadstool extends Item {

	{
		image = DewSheet.TOADSTOOL;

		unique = true;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}
}
