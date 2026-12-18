/*
 * Shattered Lab, content pack "Warped: enchantments & glyphs".
 * Parasitic: from Warped Pixel Dungeon (GabriWar, GPLv3), ported there from SPS-PD.
 * Plants a seed that saps the target and feeds its adjacent allies.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.magic.enchants;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class Parasitic extends Weapon.Enchantment {

	private static ItemSprite.Glowing OLIVE = new ItemSprite.Glowing( 0x88CC44 );

	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ) {
		int level = Math.max( 0, weapon.buffedLvl() );
		// lvl 0 - 11%
		// lvl 1 - 20%
		// lvl 2 - 27%
		float procChance = (level + 1f) / (level + 9f) * procChanceMultiplier( attacker );
		if (Random.Float() < procChance) {
			float powerMulti = Math.max( 1f, procChance );
			int seedDmg = Random.NormalIntRange( 1, 2 + Dungeon.scalingDepth() / 6 );
			seedDmg = Math.max( 1, Math.round( seedDmg * powerMulti ) );
			Buff.affect( defender, ParasiticSeed.class ).set( ParasiticSeed.DURATION, seedDmg );
			if (defender.sprite != null) defender.sprite.emitter().burst( LeafParticle.GENERAL, 5 );
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return OLIVE;
	}

	public static class ParasiticSeed extends Buff {

		public static final float DURATION = 5f;

		{
			type = buffType.NEGATIVE;
			announced = true;
		}

		private float left;
		private int dmg;

		public void set( float duration, int dmg ) {
			left = Math.max( left, duration );
			this.dmg = Math.max( this.dmg, dmg );
		}

		@Override
		public boolean act() {
			if (target.isAlive()) {
				target.damage( dmg, this );
				//the seed feeds the target's enemies around it
				for (int i : PathFinder.NEIGHBOURS8) {
					Char ch = Actor.findChar( target.pos + i );
					if (ch != null && ch.isAlive()
							&& ch.alignment != target.alignment
							&& ch.HP < ch.HT) {
						int heal = Math.min( dmg, ch.HT - ch.HP );
						ch.HP += heal;
						ch.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( heal ), FloatingText.HEALING );
					}
				}
				spend( TICK );
				left -= TICK;
				if (left <= 0) {
					detach();
				}
			} else {
				detach();
			}
			return true;
		}

		@Override
		public int icon() {
			return BuffIndicator.HERB_HEALING;
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", dmg, dispTurns( left ) );
		}

		private static final String LEFT = "left";
		private static final String DMG = "dmg";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( LEFT, left );
			bundle.put( DMG, dmg );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			left = bundle.getFloat( LEFT );
			dmg = bundle.getInt( DMG );
		}
	}
}
