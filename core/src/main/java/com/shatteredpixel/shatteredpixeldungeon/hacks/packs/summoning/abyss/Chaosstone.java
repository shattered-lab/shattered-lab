/*
 * Shattered Lab, content pack "Summoning: Abyss".
 * Chaosstone: ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3),
 * based on Shattered Pixel Dungeon by Evan Debenham (items/quest/Chaosstone.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.abyss;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;

public class Chaosstone extends Item {

	{
		image = AbyssSheet.CHAOSSTONE;
		stackable = true;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return new ItemSprite.Glowing(0x00FF88, 0.6f); //the fork glows rainbow (its engine has a rainbow Glowing); ours has none, so one colour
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
		return quantity * 1000;
	}
}
