/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * ToastedNut: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Food: a toasted dungeon nut, always giving bark skin.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class ToastedNut extends Nut {

	{
		image = PantrySheet.TOASTED_NUT;
		energy = Hunger.STARVING - Hunger.HUNGRY;
	}

	@Override
	protected void satisfy(Hero hero) {
		super.satisfy(hero);
		GLog.p(Messages.get(this, "blessing"));
		Barkskin.conditionallyAppend(hero, Random.Int(2) == 0 ? hero.HT : hero.HT * 2, 1);
	}

	@Override
	public int value() {
		return 20 * quantity;
	}
}
