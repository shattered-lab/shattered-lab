/*
 * Shattered Lab, content pack "Experienced: treasure & curiosities".
 * EnergyBottle: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * A bottle of raw energy: worth a lot of alchemical energy.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;

public class EnergyBottle extends Item {

	{
		image = LootSheet.ENERGITE;
		stackable = true;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public int value() {
		return 160 * quantity;
	}

	@Override
	public int energyVal() {
		return 125 * quantity;
	}
}
