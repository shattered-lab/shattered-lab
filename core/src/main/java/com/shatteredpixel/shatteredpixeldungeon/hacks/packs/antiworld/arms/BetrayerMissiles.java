/*
 * Shattered Lab, content pack "Antiworld: arms".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The betrayer's thrown weapons, tiers 6 to 1 (5 uses each):
 * - Aurelia (6): heavy; where it lands, enemies within 2 cells get Twilight;
 * - sleepy chakram (5): comes back to the thrower unless it breaks;
 * - Tengu's explosive shurikens (4): a hit sets off a bomb's explosion;
 * - criminal throwing knives (3): no damage; bleeding, poison, weakness, blindness, vulnerability, cripple;
 * - Cupid's arrow (2): no damage; charms the target for 2 turns;
 * - throwing pear (1): each throw feeds the thrower a little.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.arms;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;

public class BetrayerMissiles {

	public abstract static class Reward extends MissileWeapon {
		{
			baseUses = 5;
		}
	}

	public static class Aurelia extends Reward {

		{
			image = ArmsSheet.AURELIA;
			tier = 6;
		}

		@Override
		public int max( int lvl ){
			return 42 + 6 * lvl;
		}

		@Override
		protected void onThrow( int cell ){
			super.onThrow( cell );
			for (Char ch : Actor.chars()){
				if (ch.isAlive() && ch.alignment == Char.Alignment.ENEMY && Dungeon.level.distance( cell, ch.pos ) <= 2){
					Buff.prolong( ch, Twilight.class, Twilight.DURATION );
				}
			}
		}
	}

	public static class SleepyChakram extends Reward {

		{
			image = ArmsSheet.SLEEPY_CHAKRAM;
			tier = 5;
			sticky = false;
		}

		private void returnToHero(){
			if (durability > 0 && !spawnedForEffect && !collect()){
				Dungeon.level.drop( this, Dungeon.hero().pos ).sprite.drop();
			}
		}

		@Override
		protected void rangedHit( Char enemy, int cell ){
			decrementDurability();
			parent = null;
			returnToHero();
		}

		@Override
		protected void rangedMiss( int cell ){
			parent = null;
			returnToHero();
		}

		@Override
		protected void onThrow( int cell ){
			Char target = Actor.findChar( cell );
			if (target == null || target == curUser) rangedMiss( cell );
			else super.onThrow( cell );
		}
	}

	public static class TenguShuriken extends Reward {

		{
			image = ArmsSheet.TENGU_SHURIKEN;
			tier = 4;
			sticky = false;
		}

		@Override
		protected void rangedHit( Char enemy, int cell ){
			//the blast first, so the shuriken is not destroyed by its own explosion
			new Bomb().explode( cell );
			super.rangedHit( enemy, cell );
		}
	}

	//no damage of their own (the fork also zeroes what the hit would deal after the weapon's proc)
	public abstract static class NonDamaging extends Reward {

		@Override
		public int min( int lvl ){
			return 0;
		}

		@Override
		public int max( int lvl ){
			return 0;
		}

		@Override
		public int damageRoll( Char owner ){
			return 0;
		}

		@Override
		public int proc( Char attacker, Char defender, int damage ){
			super.proc( attacker, defender, damage );
			return 0;
		}
	}

	public static class CriminalKnives extends NonDamaging {

		{
			image = ArmsSheet.CRIMINAL_KNIVES;
			tier = 3;
		}

		@Override
		protected void rangedHit( Char enemy, int cell ){
			if (enemy.isAlive()){
				float duration = 4 + Math.max( 0, level() );
				if (!enemy.isImmune( Bleeding.class )) Buff.affect( enemy, Bleeding.class ).set( 3 + Math.max( 0, level() ) );
				if (!enemy.isImmune( Poison.class )) Buff.affect( enemy, Poison.class ).set( duration );
				Buff.prolong( enemy, Weakness.class, duration );
				Buff.prolong( enemy, Blindness.class, duration );
				Buff.prolong( enemy, Vulnerable.class, duration );
				Buff.prolong( enemy, Cripple.class, duration );
			}
			super.rangedHit( enemy, cell );
		}
	}

	public static class CupidArrow extends NonDamaging {

		{
			image = ArmsSheet.CUPID_ARROW;
			tier = 2;
		}

		@Override
		protected void rangedHit( Char enemy, int cell ){
			if (enemy.isAlive() && !enemy.isImmune( Charm.class )){
				Buff.prolong( enemy, Charm.class, 2f ).object = curUser.id();
			}
			super.rangedHit( enemy, cell );
		}
	}

	public static class ThrowingPear extends Reward {

		{
			image = ArmsSheet.THROWING_PEAR;
			tier = 1;
			sticky = false;
		}

		@Override
		protected void onThrow( int cell ){
			if (curUser != null && !spawnedForEffect) Buff.affect( curUser, Hunger.class ).satisfy( 5f + Math.max( 0, level() ) );
			Char target = Actor.findChar( cell );
			if (target == null || target == curUser) rangedMiss( cell );
			else super.onThrow( cell );
		}

		//the food is eaten even on a miss, so a miss wears the pear as well
		@Override
		protected void rangedMiss( int cell ){
			decrementDurability();
			if (durability > 0) super.rangedMiss( cell );
		}
	}
}
