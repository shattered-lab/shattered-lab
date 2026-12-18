/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * PotionOfTime: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Potion: freezes time for a number of turns that grows with your strength. A stand-alone potion: always known, fixed look.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class PotionOfTime extends PantryPotion {

	@Override
	protected int sprite() {
		return PantrySheet.POTION_TIME;
	}

	@Override
	public void apply(Hero hero) {
		new PantryHourglass().freeze(hero, hero.STR());
		GLog.i(Messages.get(this, "msg"));
	}

	@Override
	public int value() {
		return 30 * quantity;
	}

	@Override
	public int energyVal() {
		return 6 * quantity;
	}
}
