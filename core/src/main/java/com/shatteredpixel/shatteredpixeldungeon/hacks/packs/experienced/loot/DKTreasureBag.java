/*
 * Shattered Lab, content pack "Experienced: treasure & curiosities".
 * DKTreasureBag: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * A boss bag: what the Dwarf King leaves behind (his crown, gold, an artifact and equipment).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KingsCrown;

import java.util.ArrayList;

public class DKTreasureBag extends TreasureBag {

	{
		image = LootSheet.DK_BAG;
	}

	@Override
	protected ArrayList<Item> items() {
		ArrayList<Item> items = new ArrayList<>();
		for (int i = Party.copies(h -> true); i > 0; i--) items.add(new KingsCrown());
		items.add(new Gold(goldAmount(1500, 175, 2000, 233)));
		items.add(Generator.random(Generator.Category.ARTIFACT));
		items.add(Generator.random(Generator.Category.WEAPON));
		items.add(Generator.random(Generator.Category.ARMOR));
		items.add(Generator.random(Generator.Category.RING));
		return items;
	}
}
