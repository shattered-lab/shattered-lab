/*
 * Shattered Lab, content pack "Experienced: treasure & curiosities".
 * DM300TreasureBag: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * A boss bag: what DM-300 leaves behind (metal shards, gold and an armor).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot;

import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.MetalShard;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class DM300TreasureBag extends TreasureBag {

	{
		image = LootSheet.DM300_BAG;
	}

	@Override
	protected ArrayList<Item> items() {
		ArrayList<Item> items = new ArrayList<>();
		items.add(new MetalShard().quantity(Random.Int(2, 4)));
		items.add(new Gold(goldAmount(1000, 140, 1600, 165)));
		items.add(Generator.randomArmor());
		return items;
	}
}
