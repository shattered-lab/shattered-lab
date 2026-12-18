/*
 * Shattered Lab, content pack "Antiworld: heretic".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The heretic's spell buffs (the fork's HereticAPI.Charms, BloodyLight and CursedLuck).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.heretic;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

public class HereticBuffs {

	//cursed charms: equipped cursed items count more levels (HereticClass.levelBonus)
	public static class Charms extends FlavourBuff {
		{
			type = buffType.POSITIVE;
		}

		@Override
		public int icon(){
			return BuffIndicator.UPGRADE;
		}
	}

	//bloody light: +2 damage on the heretic's attacks
	public static class BloodyLight extends FlavourBuff {
		{
			type = buffType.POSITIVE;
		}

		@Override
		public int icon(){
			return BuffIndicator.WEAPON;
		}
	}

	//cursed luck: 20 turns of better loot (HereticClass.lootFactor); 1 damage to the heretic every 3 turns
	public static class CursedLuck extends Buff {

		public static final int TURNS = 20;

		private int left = TURNS, ticks = 0;

		{
			type = buffType.POSITIVE;
		}

		@Override
		public int icon(){
			return BuffIndicator.HEX;
		}

		public void reset(){
			left = TURNS;
			ticks = 0;
		}

		public int left(){
			return left;
		}

		@Override
		public boolean act(){
			if (!target.isAlive() || left <= 0){
				detach();
				return true;
			}
			left--;
			if (++ticks % 3 == 0) target.damage(1, this);
			spend(TICK);
			if (left <= 0) detach();
			return true;
		}

		@Override
		public void storeInBundle(Bundle bundle){
			super.storeInBundle(bundle);
			bundle.put("left", left);
			bundle.put("ticks", ticks);
		}

		@Override
		public void restoreFromBundle(Bundle bundle){
			super.restoreFromBundle(bundle);
			left = bundle.getInt("left");
			ticks = bundle.getInt("ticks");
		}
	}
}
