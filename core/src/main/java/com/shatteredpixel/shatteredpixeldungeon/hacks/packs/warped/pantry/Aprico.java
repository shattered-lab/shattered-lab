/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * Aprico: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Food: a modest snack, half a hungry bar.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;

public class Aprico extends Food {

	{
		image = PantrySheet.APRICO;
		energy = Hunger.HUNGRY / 2f;
		bones = false;
	}

	@Override
	public int value() {
		return 5 * quantity;
	}
}
