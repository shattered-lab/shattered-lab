/*
 * Shattered Lab, content pack "Experienced: treasure & curiosities".
 * BrokenEnderiumBlade: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * A shard of an ancient blade: only good for selling.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;

public class BrokenEnderiumBlade extends Item {

	{
		image = LootSheet.ENDERIUM;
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
		return 600 * quantity;
	}
}
