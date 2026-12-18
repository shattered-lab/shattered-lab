/*
 * Shattered Lab, content pack "Warped: enchantments & glyphs".
 * Surging: from Warped Pixel Dungeon (GabriWar, GPLv3), ported there from SPS-PD.
 * Successive procs build stacks that add bonus damage.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.magic.enchants;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class Surging extends Weapon.Enchantment {

	private static ItemSprite.Glowing GOLD = new ItemSprite.Glowing( 0xFFCC00 );

	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ) {
		int level = Math.max( 0, weapon.buffedLvl() );
		// lvl 0 - 25%
		// lvl 1 - 40%
		// lvl 2 - 50%
		float procChance = (level + 1f) / (level + 4f) * procChanceMultiplier( attacker );
		if (Random.Float() < procChance) {
			float powerMulti = Math.max( 1f, procChance );
			SurgeTracker surge = Buff.prolong( attacker, SurgeTracker.class, SurgeTracker.DURATION );
			int bonus = Math.round( surge.stacks * powerMulti );
			if (bonus > 0) {
				damage += bonus;
				attacker.sprite.emitter().burst( Speck.factory( Speck.UP ), 3 );
			}
			if (surge.stacks < SurgeTracker.MAX_STACKS) {
				surge.stacks++;
			}
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return GOLD;
	}

	public static class SurgeTracker extends FlavourBuff {

		public static final float DURATION = 6f;
		public static final int MAX_STACKS = 5;

		{
			type = buffType.POSITIVE;
		}

		public int stacks = 1;

		@Override
		public int icon() {
			return BuffIndicator.COMBO;
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString( stacks );
		}

		@Override
		public float iconFadePercent() {
			return Math.max( 0, (DURATION - visualcooldown()) / DURATION );
		}

		@Override
		public String desc() {
			return com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get( this, "desc", stacks, dispTurns() );
		}

		private static final String STACKS = "stacks";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( STACKS, stacks );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			stacks = bundle.getInt( STACKS );
		}
	}
}
