/*
 * Shattered Lab, content pack "Magic Ling: items".
 * RiceCake: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), a fork of Shattered Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class RiceCake extends Food {

	{
		image = MLItemSheet.RICE_CAKE;
		energy = 240f;
	}

	@Override
	public void reset() {
		super.reset();
		image = MLItemSheet.RICE_CAKE;
	}

	@Override
	protected void satisfy(Hero hero) {
		super.satisfy(hero);
		Buff.affect(hero, ArcaneArmor.class).set(20, 10);
	}

	@Override
	public int value() {
		return 30 * quantity;
	}
}
