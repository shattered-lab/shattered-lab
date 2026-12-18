/*
 * Shattered Lab, content pack "Warped: armor, magic & bags".
 * FoodPouch: from Warped Pixel Dungeon (GabriWar, GPLv3). A bag for food.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.armory;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;

public class FoodPouch extends Bag {

	{
		image = ArmorySheet.FOOD_POUCH;
	}

	@Override
	public boolean canHold( Item item ){
		if (item instanceof Food){
			return super.canHold( item );
		}
		return false;
	}

	@Override
	public int capacity(){
		return 48;
	}

	@Override
	public int value(){
		return 50;
	}
}
