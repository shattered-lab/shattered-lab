/*
 * Shattered Lab, content pack "Experienced: treasure & curiosities".
 * GambleBag: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Opens into 0-14 random items.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot;

import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class GambleBag extends TreasureBag {

	{
		image = LootSheet.GAMBLE_BAG;
	}

	@Override
	protected ArrayList<Item> items() {
		ArrayList<Item> items = new ArrayList<>();
		int amount = Random.Int(0, 15);
		for (int i = 0; i < amount; i++) items.add(Generator.random());
		return items;
	}

	@Override
	public int value() {
		return 175 * quantity;
	}
}
