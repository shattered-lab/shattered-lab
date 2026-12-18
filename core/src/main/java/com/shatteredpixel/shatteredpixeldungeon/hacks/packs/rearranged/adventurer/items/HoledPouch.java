/*
 * Shattered Lab, content pack "Re-ARranged: Adventurer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Holed pouch: the remains a fallen Adventurer leaves for later runs. Using it gives three random seeds.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.AdventurerSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem;

public class HoledPouch extends RemainsItem {

	{
		image = AdventurerSheet.HOLED_POUCH;
	}

	@Override
	protected void doEffect(Hero hero) {
		for (int i = 0; i < 3; i++) {
			Item result = Generator.randomUsingDefaults(Generator.Category.SEED);
			if (!result.collect()) {
				Dungeon.level.drop(result, hero.pos).sprite.drop();
			}
		}
	}
}
