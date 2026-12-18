/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * PotionOfLightning: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Potion: calls down lightning on every enemy in sight. A stand-alone potion: always known, fixed look.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;

public class PotionOfLightning extends PantryPotion {

	@Override
	protected int sprite() {
		return PantrySheet.POTION_LIGHTNING;
	}

	@Override
	public void apply(Hero hero) {
		Pantry.lightning(hero, Pantry.visibleHostiles(), this, true);
	}

	@Override
	public int value() {
		return 50 * quantity;
	}

	@Override
	public int energyVal() {
		return 10 * quantity;
	}
}
