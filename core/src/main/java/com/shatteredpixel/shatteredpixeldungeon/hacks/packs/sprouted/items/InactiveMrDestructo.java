/*
 * Shattered Lab, content pack "Sprouted: loose items".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/InactiveMrDestructo.java): what is left of a destroyed Mr Destructo. The well of transmutation
 * recharges it into an active one (F WaterOfTransmutation.rechargeDestructo; ItemHooks.transmute).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;

public class InactiveMrDestructo extends Item {

	{
		image = ItemSheet.INACTIVE_MR_DESTRUCTO;
		stackable = true;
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
