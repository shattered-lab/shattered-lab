/*
 * Shattered Lab, content pack "Magic Ling: items".
 * LightFood: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), a fork of Shattered Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class LightFood extends Food {

	{
		image = MLItemSheet.LIGHT_FOOD;
		energy = Hunger.STARVING;
	}

	@Override
	public void reset() {
		super.reset();
		image = MLItemSheet.LIGHT_FOOD;
	}

	@Override
	protected void satisfy(Hero hero) {
		float food = energy;
		if (Dungeon.isChallenged(Challenges.NO_FOOD)) food /= 3f;
		Buff.affect(hero, Healing.class).setHeal((int) (0.8f * hero.HT + 14), 0.25f, 0);
		Buff.affect(hero, Hunger.class).satisfy(food);
	}

	@Override
	public int value() {
		return 40 * quantity;
	}
}
