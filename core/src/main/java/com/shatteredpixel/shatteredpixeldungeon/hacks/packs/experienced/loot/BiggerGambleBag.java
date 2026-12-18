/*
 * Shattered Lab, content pack "Experienced: treasure & curiosities".
 * BiggerGambleBag: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Opens into up to 29 random items (the best of three rolls); stackables may come with one extra.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot;

import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class BiggerGambleBag extends TreasureBag {

	{
		image = LootSheet.BIGGER_GAMBLE_BAG;
	}

	@Override
	protected ArrayList<Item> items() {
		ArrayList<Item> items = new ArrayList<>();
		int amount = Math.max(Math.max(Random.Int(0, 30), Random.Int(0, 30)), Random.Int(0, 30));
		for (int i = 0; i < amount; i++) items.add(Generator.random());
		for (Item item : items) {
			if (item.stackable && Random.Float() < 0.33f) item.quantity(item.quantity() + 1);
		}
		return items;
	}

	@Override
	public int value() {
		return 375 * quantity;
	}
}
