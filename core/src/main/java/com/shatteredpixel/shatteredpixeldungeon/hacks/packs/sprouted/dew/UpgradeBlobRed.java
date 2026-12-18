/*
 * Shattered Lab, content pack "Sprouted: dew".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the red upgrade goo (F items/UpgradeBlobRed): +3.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew;

public class UpgradeBlobRed extends UpgradeGoo {

	{
		image = DewSheet.RED_GOO;
	}

	@Override
	public int upgrades() {
		return 3;
	}
}
