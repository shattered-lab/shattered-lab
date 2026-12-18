/*
 * Shattered Lab, content pack "Magic Ling: items".
 * RedCrab: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), a fork of Shattered Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class RedCrab extends Food {

	{
		image = MLItemSheet.RED_CRAB;
		energy = Hunger.HUNGRY;
	}

	@Override
	public void reset() {
		super.reset();
		image = MLItemSheet.RED_CRAB;
	}

	@Override
	public int value() {
		return 90 * quantity;
	}
}
