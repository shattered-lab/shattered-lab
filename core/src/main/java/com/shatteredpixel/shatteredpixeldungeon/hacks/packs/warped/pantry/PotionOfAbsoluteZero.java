/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * PotionOfAbsoluteZero: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Potion: freezes every enemy on the level solid. A stand-alone potion: always known, fixed look.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class PotionOfAbsoluteZero extends PantryPotion {

	@Override
	protected int sprite() {
		return PantrySheet.POTION_ABSOLUTE_ZERO;
	}

	@Override
	public void apply(Hero hero) {
		int count = 0;
		for (Mob mob : Pantry.hostiles()) {
			Buff.prolong(mob, Frost.class, Frost.DURATION * Random.Float(1f, 1.5f));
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
