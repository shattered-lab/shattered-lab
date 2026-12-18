/*
 * Shattered Lab, content pack "Experienced: treasure & curiosities".
 * TenguTreasureBag: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * A boss bag: what Tengu leaves behind (his mask, gold and upgraded shurikens).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot;

import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.TengusMask;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Shuriken;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class TenguTreasureBag extends TreasureBag {

	{
		image = LootSheet.TENGU_BAG;
	}

	@Override
	protected ArrayList<Item> items() {
		ArrayList<Item> items = new ArrayList<>();
		items.add(new TengusMask());
		items.add(new Gold(goldAmount(625, 96, 1100, 130)));
		items.add(new Shuriken().upgrade(1).quantity(Random.Int(2, 10)));
		return items;
	}
}
