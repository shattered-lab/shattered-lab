// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;

public class CrivusFruitsFlake extends Item {

	{
		image = MagicLingBosses.SHEET.base;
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

	@Override
	public int value() {
		return quantity * 90;
	}

	@Override
	public int energyVal() {
		return quantity * 3;
	}
}
