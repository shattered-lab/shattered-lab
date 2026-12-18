/*
 * Shattered Lab, content pack "Magic Ling: items".
 * SakaMeat: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), a fork of Shattered Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class SakaMeat extends Food {

	{
		image = MLItemSheet.SAKA_MEAT;
		energy = 200f;
	}

	@Override
	public void reset() {
		super.reset();
		image = MLItemSheet.SAKA_MEAT;
	}

	@Override
	protected void satisfy(Hero hero) {
		super.satisfy(hero);
		Buff.prolong(hero, Bless.class, 50f);
		GLog.w(Messages.get(this, "oks"));
	}

	@Override
	public int value() {
		return 25 * quantity;
	}
}
