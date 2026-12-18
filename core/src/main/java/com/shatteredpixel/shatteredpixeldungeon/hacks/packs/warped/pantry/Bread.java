/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * Bread: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Food: a loaf as filling as a ration and a half.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;

public class Bread extends Food {

	{
		image = PantrySheet.BREAD;
		energy = Hunger.STARVING;
	}

	@Override
	public int value() {
		return 15 * quantity;
	}
}
