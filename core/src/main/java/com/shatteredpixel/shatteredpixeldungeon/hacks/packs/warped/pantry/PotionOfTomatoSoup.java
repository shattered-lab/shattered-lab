/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * PotionOfTomatoSoup: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Potion: fills the stomach by as much as your strength. A stand-alone potion: always known, fixed look.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class PotionOfTomatoSoup extends PantryPotion {

	@Override
	protected int sprite() {
		return PantrySheet.POTION_TOMATO_SOUP;
	}

	@Override
	public void apply(Hero hero) {
		Buff.affect(hero, Hunger.class).satisfy(hero.STR());
		GLog.i(Messages.get(this, "msg"));
	}

	@Override
	public int value() {
		return 10 * quantity;
	}

	@Override
	public int energyVal() {
		return 2 * quantity;
	}
}
