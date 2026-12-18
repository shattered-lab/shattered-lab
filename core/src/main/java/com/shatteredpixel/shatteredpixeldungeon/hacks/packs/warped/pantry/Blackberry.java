/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * Blackberry: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Food: a berry that regenerates health over time, and now and then opens the mind to other creatures.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee_b.BerryRegeneration;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class Blackberry extends Food {

	{
		image = PantrySheet.BLACKBERRY;
		energy = (Hunger.STARVING - Hunger.HUNGRY) / 10f;
		bones = false;
	}

	@Override
	protected void satisfy(Hero hero) {
		super.satisfy(hero);
		if (Random.Int(10) == 1) {
			GLog.p(Messages.get(this, "trippy"));
			Buff.affect(hero, MindVision.class, MindVision.DURATION);
			Dungeon.observe();
			if (Dungeon.level.mobs.size() > 0) {
				GLog.i(Messages.get(this, "sense_others"));
			} else {
				GLog.i(Messages.get(this, "sense_alone"));
			}
			GLog.p(Messages.get(this, "energy"));
			Buff.affect(hero, BerryRegeneration.class).set(hero.HT * 2);
		} else {
			GLog.p(Messages.get(this, "energy"));
			Buff.affect(hero, BerryRegeneration.class).set(hero.HT / 2);
		}
	}

	@Override
	public int value() {
		return 20 * quantity;
	}
}
