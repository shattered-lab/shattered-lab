/* Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;

public class DragonHeart extends Item {
	{
		image = MagicLingDragon.SHEET.base+3;
		stackable = unique = true;
	}

	public boolean isUpgradable(){ return false; }
	public boolean isIdentified(){ return true; }
}
