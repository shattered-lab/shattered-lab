/*
 * Shattered Lab, content pack "Magic Ling: items".
 * QieCake: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), a fork of Shattered Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class QieCake extends Food {

	{
		image = MLItemSheet.QIE_CAKE;
		energy = 200f;
	}

	@Override
	public void reset() {
		super.reset();
		image = MLItemSheet.QIE_CAKE;
	}

	@Override
	protected void satisfy(Hero hero) {
		super.satisfy(hero);
		Buff.affect(hero, Barkskin.class).set(6, 20);
		Buff.affect(hero, ToxicImbue.class).set(20f);
	}

	@Override
	public int value() {
		return 30 * quantity;
	}
}
