/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * PotionOfBleeding: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Potion: makes every visible enemy bleed. A stand-alone potion: always known, fixed look.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class PotionOfBleeding extends PantryPotion {

	@Override
	protected int sprite() {
		return PantrySheet.POTION_BLEEDING;
	}

	@Override
	public void apply(Hero hero) {
		int count = 0;
		for (Mob mob : Pantry.visibleHostiles()) {
			mob.damage(1, this);
			mob.sprite.burst(mob.sprite.blood(), 20);
			Buff.affect(mob, Bleeding.class).set(hero.STR);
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
