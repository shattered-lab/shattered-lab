/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Ice shards: fragments of the fork's Ice Golem, for the superfrost and the wall spell.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;

public class IceShards extends Item {

	{
		image = AntiSheet.ICE_SHARDS;
		stackable = true;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public int value(){
		return 30 * quantity;
	}

	@Override
	public int energyVal(){
		return 3 * quantity;
	}
}
