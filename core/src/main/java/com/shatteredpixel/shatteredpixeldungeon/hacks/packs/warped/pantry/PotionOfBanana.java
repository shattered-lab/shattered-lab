/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * PotionOfBanana: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Potion: grants experience in proportion to the depth. A stand-alone potion: always known, fixed look.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class PotionOfBanana extends PantryPotion {

	@Override
	protected int sprite() {
		return PantrySheet.POTION_BANANA;
	}

	@Override
	public void apply(Hero hero) {
		hero.earnExp(Dungeon.depth * 10, PotionOfBanana.class);
		GLog.p(Messages.get(this, "msg"));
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
