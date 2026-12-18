/*
 * Shattered Lab, content pack "Magic Ling: items".
 * CrivusFruitsFood: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), a fork of Shattered Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class CrivusFruitsFood extends Food {

	{
		image = MLItemSheet.CRIVUS;
		energy = 0f;
	}

	@Override
	public void reset() {
		super.reset();
		image = MLItemSheet.CRIVUS;
	}

	//a fruit more than a meal: a little food, a blessing and a burst of adrenaline
	@Override
	protected void satisfy(Hero hero) {
		Buff.affect(hero, Hunger.class).satisfy(50f);
		Buff.prolong(hero, Bless.class, 20f);
		Buff.affect(hero, Adrenaline.class, 10f);
		GLog.p(Messages.get(this, "eat_msg2"));
	}

	@Override
	public int value() {
		return 30 * quantity;
	}
}
