// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;

public class IceShards extends Item {
	public static final PackSheet SHEET = PackSheet.register(58, "sprites/packs/antiworld_regions.png", 256, 16);

	{
		image = SHEET.base;
		SHEET.size(image, 16, 16);
		stackable = true;
	}

	@Override public boolean isIdentified() { return true; }
	@Override public boolean isUpgradable() { return false; }
	@Override public int value() { return 30 * quantity; }
	@Override public int energyVal() { return 3 * quantity; }
}
