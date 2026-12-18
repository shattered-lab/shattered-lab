/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * PotionOfDeath: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Potion: destroys every visible enemy that is not a boss. A stand-alone potion: always known, fixed look.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class PotionOfDeath extends PantryPotion {

	@Override
	protected int sprite() {
		return PantrySheet.POTION_DEATH;
	}

	@Override
	public void apply(Hero hero) {
		int count = 0;
		for (Mob mob : Pantry.visibleHostiles()) {
			if (Pantry.boss(mob)) continue;
			mob.die(hero);
			count++;
		}
		GLog.i(Messages.get(this, count > 0 ? "mobs_effected" : "no_targets", count));
	}

	@Override
	public int value() {
		return 80 * quantity;
	}

	@Override
	public int energyVal() {
		return 16 * quantity;
	}
}
