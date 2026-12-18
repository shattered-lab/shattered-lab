/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * Peanut: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Food: a light snack.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;

public class Peanut extends Food {

	{
		image = PantrySheet.PEANUT;
		energy = Hunger.HUNGRY / 2f;
		bones = false;
	}

	@Override
	public int value() {
		return 5 * quantity;
	}
}
