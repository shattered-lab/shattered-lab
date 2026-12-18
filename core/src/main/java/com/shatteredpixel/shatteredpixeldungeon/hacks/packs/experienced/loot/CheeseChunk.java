/*
 * Shattered Lab, content pack "Experienced: treasure & curiosities".
 * CheeseChunk: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Food: a smaller cheese, with fewer effects and the same loot-pulling. The fork's recipe (cheese and a torch) is not ported.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class CheeseChunk extends Food {

	{
		image = LootSheet.CHEESE_CHUNK;
		energy = Hunger.STARVING * 2f;
	}

	@Override
	protected void satisfy(Hero hero) {
		super.satisfy(hero);
		Buff.affect(hero, WellFed.class).reset();
		Buff.affect(hero, Haste.class, Haste.DURATION * 0.25f);
		Buff.affect(hero, Bless.class, Bless.DURATION * 0.25f);
		Buff.affect(hero, AdrenalineSurge.class).reset(2, 100);
		Buff.affect(hero, Adrenaline.class, Adrenaline.DURATION * 0.25f);
		grabLoot(hero, this);
	}

	//takes every plain pile of items on the level into the backpack (the rest stays where it is)
	static void grabLoot(Hero hero, Item source) {
		for (Heap h : Dungeon.level.heaps.valueList().toArray(new Heap[0])) {
			if (h.type != Heap.Type.HEAP) continue;
			Item item = h.peek();
			if (item != null && item.collect(hero.belongings.backpack)) {
				h.pickUp();
				GLog.i(Messages.capitalize(Messages.get(Hero.class, "you_now_have", item.name())));
			} else {
				GLog.w(Messages.get(CheeseChunk.class, "cant_grab"));
				h.sprite.drop();
			}
		}
	}

	@Override
	public int value() {
		return 20 * quantity;
	}
}
