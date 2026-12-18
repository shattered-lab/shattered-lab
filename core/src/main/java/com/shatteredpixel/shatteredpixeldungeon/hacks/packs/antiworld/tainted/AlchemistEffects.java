/*
 * Shattered Lab, Antiworld tainted heroes (packs antiworld_tainted_*).
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 *
 * Debuffs of the fork's AlchemistEffects (the tainted mage's alchemist), here for the heretic's beggar, whose
 * hits can give them; the tainted mage adds the rest of the class when it is ported. Their texts are in the
 * bundle of antiworld_heretic.
 *  - burning cold: a timed debuff with a ticker that hurts 3 + depth/5 every turn while it lasts, apart from
 *    burning and chill, so their cures don't end it;
 *  - dying: a timed debuff; each step its target takes hurts it for 3 + depth/5. The fork hooks Char.move;
 *    here a ticker sees the target's cell change each turn.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tainted;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

public class AlchemistEffects {

	public static int tickDamage(){
		return 3 + Dungeon.scalingDepth() / 5;
	}

	public static class BurningCold extends FlavourBuff {
		{
			type = buffType.NEGATIVE;
			announced = true;
		}

		@Override
		public int icon(){
			return BuffIndicator.FROST;
		}
	}

	public static class ColdTicker extends Buff {
		{
			type = buffType.NEGATIVE;
		}

		@Override
		public boolean act(){
			if (target.buff(BurningCold.class) == null){
				detach();
				return true;
			}
			target.damage(tickDamage(), this);
			spend(TICK);
			return true;
		}
	}

	public static class Dying extends FlavourBuff {
		{
			type = buffType.NEGATIVE;
			announced = true;
		}

		@Override
		public int icon(){
			return BuffIndicator.CORRUPT;
		}

		@Override
		public boolean attachTo(Char target){
			if (!super.attachTo(target)) return false;
			Buff.affect(target, DyingTicker.class).cell = target.pos;
			return true;
		}
	}

	//dying's damage when its target has moved
	public static class DyingTicker extends Buff {
		int cell = -1;

		{
			type = buffType.NEGATIVE;
			actPriority = BUFF_PRIO - 1;
		}

		@Override
		public boolean act(){
			if (target.buff(Dying.class) == null){
				detach();
				return true;
			}
			if (cell >= 0 && target.pos != cell && target.isAlive()) target.damage(tickDamage(), this);
			cell = target.pos;
			spend(TICK);
			return true;
		}

		@Override
		public void storeInBundle(Bundle bundle){
			super.storeInBundle(bundle);
			bundle.put("cell", cell);
		}

		@Override
		public void restoreFromBundle(Bundle bundle){
			super.restoreFromBundle(bundle);
			cell = bundle.getInt("cell");
		}
	}
}
