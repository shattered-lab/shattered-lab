// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.dinosaur;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.IceShards;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;

public class RedLightBulb extends Item {
	{ image = IceShards.SHEET.base + 2; IceShards.SHEET.size(image, 16, 16); stackable = true; }
	@Override public boolean isIdentified() { return true; }
	@Override public boolean isUpgradable() { return false; }
	@Override public int value() { return quantity * 50; }
	@Override public int energyVal() { return quantity * 3; }
}
