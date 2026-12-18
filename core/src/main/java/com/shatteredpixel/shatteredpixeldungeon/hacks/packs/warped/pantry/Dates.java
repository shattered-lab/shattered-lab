/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * Dates: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Food: sweet dates, eaten in a single turn.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;

public class Dates extends Food {

	{
		image = PantrySheet.DATES;
		energy = Hunger.HUNGRY / 3f;
		bones = false;
	}

	@Override
	protected float eatingTime() {
		return 1;
	}

	@Override
	public int value() {
		return 6 * quantity;
	}
}
