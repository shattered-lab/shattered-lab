/*
 * Shattered Lab, content pack "Experienced: treasure & curiosities".
 * IdealBag: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Opens into up to 70 random items (the fork's 140 are cut in half); sometimes with a rare find.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot;

import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfElements;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class IdealBag extends TreasureBag {

	{
		image = LootSheet.IDEAL_BAG;
	}

	@Override
	protected ArrayList<Item> items() {
		ArrayList<Item> items = new ArrayList<>();
		int amount = Random.Int(0, 15) * 5;
		for (int i = 0; i < amount; i++) {
			if (Random.Float() <= 0.045f) {
				switch (Random.Int(9)) {
					case 0: case 1:
						items.add(new Plutonium()); break;
					case 2: case 3:
						items.add(new OsmiridiumPlate()); break;
					case 4: case 5:
						items.add(new BrokenEnderiumBlade()); break;
					case 6: case 7:
						items.add(new EnergyBottle()); break;
					default:
						items.add(new RingOfElements().identify()); break;
				}
			} else {
				//mostly stackable things, so the bag's contents fit the pack
				while (true) {
					Item loot = Generator.random();
					if (loot.stackable || Random.Int(2) != 0) {
						items.add(loot);
						break;
					}
				}
			}
		}
		return items;
	}
}
