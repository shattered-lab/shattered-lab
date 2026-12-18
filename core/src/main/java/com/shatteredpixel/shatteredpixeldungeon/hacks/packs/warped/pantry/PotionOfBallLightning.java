/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * PotionOfBallLightning: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Potion: chains lightning through every enemy on the level. A stand-alone potion: always known, fixed look.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class PotionOfBallLightning extends PantryPotion {

	@Override
	protected int sprite() {
		return PantrySheet.POTION_BALL_LIGHTNING;
	}

	@Override
	public void apply(Hero hero) {
		int count = Pantry.lightning(hero, Pantry.hostiles(), this, true);
		GLog.i(Messages.get(this, count > 0 ? "mobs_effected" : "no_targets", count));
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
