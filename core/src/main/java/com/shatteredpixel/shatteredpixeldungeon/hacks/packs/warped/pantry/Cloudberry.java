/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * Cloudberry: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Food: a light berry that hastens you, may lift you off the ground and sometimes regenerates health.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee_b.BerryRegeneration;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class Cloudberry extends Food {

	private static final float LEVITATION_DURATION = 10f;

	{
		image = PantrySheet.CLOUDBERRY;
		energy = (Hunger.STARVING - Hunger.HUNGRY) / 10f;
		bones = false;
	}

	@Override
	protected void satisfy(Hero hero) {
		super.satisfy(hero);
		int roll = Random.Int(10);
		Buff.affect(hero, Haste.class, Haste.DURATION);
		GLog.p(Messages.get(this, "haste"));
		if (roll >= 6) {
			Buff.affect(hero, Levitation.class, roll == 9 ? LEVITATION_DURATION * 2 : LEVITATION_DURATION);
			GLog.p(Messages.get(this, "float"));
		}
		if (roll == 9) {
			GLog.p(Messages.get(this, "energy"));
			Buff.affect(hero, BerryRegeneration.class).set(hero.HT);
		}
	}

	@Override
	public int value() {
		return 20 * quantity;
	}
}
