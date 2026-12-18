/*
 * Shattered Lab, content pack "Warped: Frozen Caves".
 * IceKey: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon by Evan Debenham),
 * which took it from Remixed Dungeon (NYRDS). The ice guardian core drops it; the caged kobold on the
 * branch's first floor trades its reward for it. A plain quest item here, not a journal key.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.frozen;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;

public class IceKey extends Item {

	{
		image = FrozenSheet.ICE_KEY;
		unique = true;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}
}
