/*
 * Shattered Lab, content pack "Sprouted: dew".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the violet upgrade goo (F items/UpgradeBlobViolet): +5.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew;

public class UpgradeBlobViolet extends UpgradeGoo {

	{
		image = DewSheet.VIOLET_GOO;
	}

	@Override
	public int upgrades() {
		return 5;
	}
}
