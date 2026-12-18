/*
 * Shattered Lab, content pack "Sprouted: dew".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the yellow upgrade goo (F items/UpgradeBlobYellow): +1.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew;

public class UpgradeBlobYellow extends UpgradeGoo {

	{
		image = DewSheet.YELLOW_GOO;
	}

	@Override
	public int upgrades() {
		return 1;
	}
}
