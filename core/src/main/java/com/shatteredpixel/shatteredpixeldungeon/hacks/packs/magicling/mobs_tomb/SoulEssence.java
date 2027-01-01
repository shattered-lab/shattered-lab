/*
 * Shattered Lab, content pack "Magic Ling: tomb monsters".
 * SoulEssence: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3). Soul thieves leave it; the alchemy pot turns it
 * into a soul calling crystal.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;

public class SoulEssence extends Item {

	{
		image = TombSheet.SOUL_ESSENCE;
		stackable = true;
	}

	@Override
	public boolean isUpgradable(){ return false; }

	@Override
	public boolean isIdentified(){ return true; }

	@Override
	public int value(){ return 20 * quantity; }
}
