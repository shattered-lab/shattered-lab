/*
 * Shattered Lab, content pack "Experienced: treasure & curiosities".
 * GooTreasureBag: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * A boss bag: what Goo leaves behind (its blobs and gold). The fork's extras for later cycles and the creative gloves are not ported.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot;

import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.GooBlob;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class GooTreasureBag extends TreasureBag {

	{
		image = LootSheet.GOO_BAG;
	}

	@Override
	protected ArrayList<Item> items() {
		ArrayList<Item> items = new ArrayList<>();
		items.add(new GooBlob().quantity(Random.Int(2, 4)));
		items.add(new Gold(goldAmount(400, 60, 850, 85)));
		return items;
	}
}
