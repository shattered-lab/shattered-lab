/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * PotionOfButterbread: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Potion: fills the stomach completely. A stand-alone potion: always known, fixed look.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class PotionOfButterbread extends PantryPotion {

	@Override
	protected int sprite() {
		return PantrySheet.POTION_BUTTERBREAD;
	}

	@Override
	public void apply(Hero hero) {
		Buff.affect(hero, Hunger.class).satisfy(1000);
		GLog.p(Messages.get(this, "yummy"));
	}

	@Override
	public int value() {
		return 40 * quantity;
	}

	@Override
	public int energyVal() {
		return 8 * quantity;
	}
}
