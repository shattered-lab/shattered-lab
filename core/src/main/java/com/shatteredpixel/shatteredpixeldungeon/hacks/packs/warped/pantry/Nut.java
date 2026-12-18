/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * Nut: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Food: a dungeon nut, sometimes giving a little bark skin.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class Nut extends Food {

	{
		image = PantrySheet.NUT;
		energy = (Hunger.STARVING - Hunger.HUNGRY) / 2f;
		bones = false;
	}

	@Override
	protected void satisfy(Hero hero) {
		super.satisfy(hero);
		if (Random.Int(10) == 0) {
			GLog.p(Messages.get(this, "blessing"));
			Barkskin.conditionallyAppend(hero, hero.HT / 4, 1);
		}
	}

	@Override
	public int value() {
		return 20 * quantity;
	}
}
