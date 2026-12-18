/*
 * Shattered Lab, content pack "Experienced: treasure & curiosities".
 * BurntBag: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Opens into 0-6 items, half of them chargrilled meat.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot;

import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.ChargrilledMeat;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class BurntBag extends TreasureBag {

	{
		image = LootSheet.BURNT_BAG;
	}

	@Override
	protected ArrayList<Item> items() {
		ArrayList<Item> items = new ArrayList<>();
		int amount = Random.Int(0, 7);
		for (int i = 0; i < amount; i++) {
			if (Random.Int(2) == 0) items.add(new ChargrilledMeat());
			else items.add(Generator.random());
		}
		return items;
	}

	@Override
	public int value() {
		return 30 * quantity;
	}
}
