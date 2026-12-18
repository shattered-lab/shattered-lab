/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Buffs of the pack's items (the fork's Alpha71.DoubleDamage and Alpha71.Power). Their effect is in
 * AntiworldItems.heroAttack (a hook in Hero.attackProc).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

public class AntiBuffs {

	//sake and the shard of weapons: the hero's attack damage is doubled
	public static class DoubleDamage extends FlavourBuff {

		{
			type = buffType.POSITIVE;
			announced = true;
		}

		@Override
		public int icon(){
			return BuffIndicator.FURY;
		}

		@Override
		public String desc(){
			return com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(this, "desc", dispTurns());
		}
	}

	//the shard of power: every hit of the hero procs a random enchantment
	public static class Power extends FlavourBuff {

		{
			type = buffType.POSITIVE;
			announced = true;
		}

		@Override
		public int icon(){
			return BuffIndicator.WEAPON;
		}

		@Override
		public String desc(){
			return com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(this, "desc", dispTurns());
		}
	}
}
