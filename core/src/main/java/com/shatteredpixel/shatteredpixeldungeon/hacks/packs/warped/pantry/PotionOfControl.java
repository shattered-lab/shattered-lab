/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * PotionOfControl: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Potion: corrupts every enemy on the level, bosses excepted, turning them into allies. A stand-alone potion: always known, fixed look.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class PotionOfControl extends PantryPotion {

	@Override
	protected int sprite() {
		return PantrySheet.POTION_CONTROL;
	}

	@Override
	public void apply(Hero hero) {
		int count = 0;
		for (Mob mob : Pantry.hostiles()) {
			if (Pantry.boss(mob) || mob.isImmune(Corruption.class)) continue;
			Corruption.corruptionHeal(mob);
			AllyBuff.affectAndLoot(mob, hero, Corruption.class);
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
