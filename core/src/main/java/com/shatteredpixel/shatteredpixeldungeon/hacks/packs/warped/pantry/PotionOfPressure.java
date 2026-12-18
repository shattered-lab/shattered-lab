/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * PotionOfPressure: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Potion: crushes every enemy on the level that is not a boss, for damage equal to your strength. A stand-alone potion: always known, fixed look.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class PotionOfPressure extends PantryPotion {

	@Override
	protected int sprite() {
		return PantrySheet.POTION_PRESSURE;
	}

	@Override
	public void apply(Hero hero) {
		int count = 0;
		for (Mob mob : Pantry.hostiles()) {
			if (Pantry.boss(mob)) continue;
			mob.damage(hero.STR(), this);
			count++;
		}
		GLog.i(Messages.get(this, count > 0 ? "mobs_effected" : "no_targets", count));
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
