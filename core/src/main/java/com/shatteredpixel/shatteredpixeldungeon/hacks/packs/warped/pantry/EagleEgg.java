/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * EagleEgg: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Food: a big egg. The fork's eagle nest guards are not ported, it is plain food here.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;

public class EagleEgg extends Food {

	{
		image = PantrySheet.EAGLE_EGG;
		energy = Hunger.HUNGRY / 2f;
		bones = false;
	}

	@Override
	public int value() {
		return 12 * quantity;
	}
}
