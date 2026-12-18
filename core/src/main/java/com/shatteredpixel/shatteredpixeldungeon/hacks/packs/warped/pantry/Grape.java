/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * Grape: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Food: a plump grape, about a hungry bar.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;

public class Grape extends Food {

	{
		image = PantrySheet.GRAPE;
		energy = Hunger.HUNGRY;
		bones = false;
	}

	@Override
	public int value() {
		return 10 * quantity;
	}
}
