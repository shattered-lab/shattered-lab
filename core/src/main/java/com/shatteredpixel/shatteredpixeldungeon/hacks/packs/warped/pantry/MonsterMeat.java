/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * MonsterMeat: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Food: raw monster meat, a small chance of poison.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class MonsterMeat extends Food {

	{
		image = PantrySheet.MONSTER_MEAT;
		energy = Hunger.HUNGRY / 5f;
		bones = false;
	}

	@Override
	protected void satisfy(Hero hero) {
		super.satisfy(hero);
		if (Random.Int(15) == 0) {
			GLog.w(Messages.get(this, "not_well"));
			Buff.affect(hero, Poison.class).set(hero.HT / 5f);
		}
	}

	@Override
	public int value() {
		return 20 * quantity;
	}
}
