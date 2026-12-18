/*
 * Shattered Lab, content pack "Antiworld: arms".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The six weapons of the sleeping vampire, tiers 6 to 1, each with its own Duelist ability:
 * - twilight sword (tier 6): hits cast Twilight for 5 turns; Vampirism strikes for double damage and heals
 *   half the health it took;
 * - infernal dagger (tier 5): gains 1% energy a turn while equipped; at 100% it can seed a 3x3 cloud of
 *   infernal fire; its ability adds 31%;
 * - dead hands (tier 4): hits on enemies summon a dead hand 15% of the time, three at most on a floor; the
 *   ability throws one to a free cell;
 * - golden credo (tier 3): while held, works as a +0 ring of wealth; its ability makes that +2 for 20 turns;
 * - donkey jaw (tier 2): damage grows with depth; its ability (2 charges) leaps from enemy to enemy in the
 *   target's room, the target last;
 * - battle stone (tier 1): from +15 its damage doubles and a scroll of upgrade gives two levels; its ability
 *   (3 charges) upgrades it.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.arms;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.UpgradeLimit;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Inferno;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.List;

public class VampireWeapons {

	public abstract static class RewardWeapon extends MeleeWeapon {

		protected void finish( Hero h ){
			float delay = h.isAlive() ? h.attackDelay() : 1f;
			afterAbilityUsed( h );
			if (h.isAlive()) h.spendAndNext( delay );
		}

		protected void invalid(){
			GLog.w( Messages.get( VampireWeapons.class, "invalid_target" ) );
		}
	}

	public static class TwilightSword extends RewardWeapon {

		public static final float VAMPIRISM_DAMAGE = 2f, VAMPIRISM_HEAL = .5f;

		{
			image = ArmsSheet.TWILIGHT_SWORD;
			tier = 6;
		}

		@Override
		public int proc( Char attacker, Char defender, int damage ){
			if (defender.isAlive() && defender.alignment != attacker.alignment) Buff.prolong( defender, Twilight.class, Twilight.DURATION );
			return super.proc( attacker, defender, damage );
		}

		@Override
		public String targetingPrompt(){
			return Messages.get( this, "prompt" );
		}

		@Override
		protected void duelistAbility( final Hero h, Integer p ){
			final Char c = VampireGear.enemy( h, p );
			if (c == null || !Dungeon.level.adjacent( h.pos, c.pos )){
				invalid();
				return;
			}
			beforeAbilityUsed( h, c );
			h.busy();
			h.sprite.attack( c.pos, new Callback(){
				@Override
				public void call(){
					int old = c.HP;
					if (c.isAlive() && h.isAlive()) h.attack( c, VAMPIRISM_DAMAGE, 0, Char.INFINITE_ACCURACY );
					int healed = Math.round( Math.max( 0, old - Math.max( 0, c.HP ) ) * VAMPIRISM_HEAL );
					if (h.isAlive()){
						h.HP = Math.min( h.HT, h.HP + healed );
						if (!c.isAlive()) onAbilityKill( h, c );
						Invisibility.dispel( h );
					}
					finish( h );
				}
			} );
		}
	}

	public static class InfernalDagger extends RewardWeapon {

		public static final String AC_INFERNO = "INFERNO";
		public static final int ABILITY_CHARGE = 31;

		private float energy;

		{
			image = ArmsSheet.INFERNAL_DAGGER;
			tier = 5;
		}

		public float energy(){
			return energy;
		}

		public void addEnergy( float amount ){
			energy = Math.max( 0, Math.min( 100, energy + amount ) );
			updateQuickslot();
		}

		@Override
		public String status(){
			return (int) energy + "%";
		}

		@Override
		public ArrayList<String> actions( Hero h ){
			ArrayList<String> a = super.actions( h );
			if (isEquipped( h ) && energy >= 100) a.add( AC_INFERNO );
			return a;
		}

		@Override
		public String actionName( String a, Hero h ){
			return AC_INFERNO.equals( a ) ? Messages.get( this, "inferno_action" ) : super.actionName( a, h );
		}

		@Override
		public void execute( final Hero h, String a ){
			if (!AC_INFERNO.equals( a )){
				super.execute( h, a );
				return;
			}
			if (!isEquipped( h ) || energy < 100) return;
			GameScene.selectCell( new CellSelector.Listener(){
				@Override
				public void onSelect( Integer p ){
					if (p == null) return;
					Level l = Dungeon.level;
					if (!isEquipped( h ) || energy < 100 || !VampireGear.visibleCell( p ) || l.solid[p]
							|| p % l.width() < 2 || p % l.width() >= l.width() - 2 || p / l.width() < 2 || p / l.width() >= l.height() - 2){
						invalid();
						return;
					}
					energy = 0;
					for (int dy = -1; dy <= 1; dy++){
						for (int dx = -1; dx <= 1; dx++){
							int c = p + dx + dy * l.width();
							if (!l.solid[c]) GameScene.add( Blob.seed( c, 18, Inferno.class ) );
						}
					}
					updateQuickslot();
					h.spendAndNext( 1f );
				}

				@Override
				public String prompt(){
					return Messages.get( InfernalDagger.class, "inferno_prompt" );
				}
			} );
		}

		@Override
		protected void duelistAbility( Hero h, Integer p ){
			if (energy >= 100) return;
			beforeAbilityUsed( h, null );
			addEnergy( ABILITY_CHARGE );
			finish( h );
		}

		private static final String ENERGY = "infernal_energy";

		@Override
		public void storeInBundle( Bundle b ){
			super.storeInBundle( b );
			b.put( ENERGY, energy );
		}

		@Override
		public void restoreFromBundle( Bundle b ){
			super.restoreFromBundle( b );
			energy = Math.max( 0, Math.min( 100, b.getFloat( ENERGY ) ) );
		}

		//Hero.spendConstant: 1% a turn for each held infernal dagger
		static void charge( Hero h, float turns ){
			if (turns <= 0 || h.belongings == null) return;
			if (h.belongings.weapon() instanceof InfernalDagger) ((InfernalDagger) h.belongings.weapon()).addEnergy( turns );
			if (h.belongings.secondWep() instanceof InfernalDagger && h.belongings.secondWep() != h.belongings.weapon()){
				((InfernalDagger) h.belongings.secondWep()).addEnergy( turns );
			}
		}
	}

	public static class DeadHands extends RewardWeapon {

		{
			image = ArmsSheet.DEAD_HANDS;
			tier = 4;
		}

		@Override
		public int proc( Char a, Char d, int damage ){
			if (a instanceof Hero && d.alignment == Char.Alignment.ENEMY && Random.Float() < VampireGear.HAND_CHANCE){
				int p = VampireGear.adjacentFree( d.pos );
				if (p >= 0) VampireGear.summon( p );
			}
			return super.proc( a, d, damage );
		}

		@Override
		public String targetingPrompt(){
			return Messages.get( this, "prompt" );
		}

		@Override
		public boolean useTargeting(){
			return false;
		}

		@Override
		protected void duelistAbility( final Hero h, final Integer p ){
			if (p == null || !VampireGear.freeCell( p ) || VampireGear.hands() >= VampireGear.HAND_LIMIT){
				invalid();
				return;
			}
			beforeAbilityUsed( h, null );
			h.busy();
			h.sprite.zap( p );
			Item visual = new Item();
			visual.image = ArmsSheet.HAND_PROJECTILE;
			((MissileSprite) h.sprite.parent.recycle( MissileSprite.class )).reset( h.sprite, p, visual, new Callback(){
				@Override
				public void call(){
					if (h.isAlive()) VampireGear.summon( p );
					finish( h );
				}
			} );
		}
	}

	public static class GoldenCredo extends RewardWeapon {

		public static final float WEALTH_DURATION = 20f;

		{
			image = ArmsSheet.GOLDEN_CREDO;
			tier = 3;
		}

		@Override
		public void activate( Char ch ){
			super.activate( ch );
			if (ch instanceof Hero && ch.buff( CredoWealth.class ) == null){
				new CredoWealth( new RingOfWealth() ).attachTo( ch );
			}
		}

		@Override
		protected void duelistAbility( Hero h, Integer p ){
			beforeAbilityUsed( h, null );
			Buff.prolong( h, CredoBoost.class, WEALTH_DURATION );
			finish( h );
		}

		//the wealth a held credo gives: as a +0 ring (1), or a +2 ring (3) with the golden vow
		public static int wealth( Char c ){
			if (!(c instanceof Hero) || !AntiworldArms.on()) return 0;
			Hero h = (Hero) c;
			if (h.belongings == null || c.buff( MagicImmune.class ) != null) return 0;
			if (!(h.belongings.weapon() instanceof GoldenCredo) && !(h.belongings.secondWep() instanceof GoldenCredo)) return 0;
			return c.buff( CredoBoost.class ) != null ? 3 : 1;
		}

		//the ring of wealth reads its buffs (Ring.getBonus, RingOfWealth.tryForBonusDrop): the credo joins them
		//as one more. An inner class like the rings' own buffs, so it is not saved; activate() adds it again.
		public class CredoWealth extends RingOfWealth.Wealth {

			public CredoWealth( RingOfWealth ring ){
				ring.super();
			}

			@Override
			public boolean act(){
				if (wealth( target ) == 0 && !held( target )){
					detach();
					return true;
				}
				spend( TICK );
				return true;
			}

			@Override
			public int level(){
				return wealth( target );
			}

			@Override
			public int buffedLvl(){
				return wealth( target );
			}
		}

		private static boolean held( Char c ){
			if (!(c instanceof Hero) || ((Hero) c).belongings == null) return false;
			Hero h = (Hero) c;
			return h.belongings.weapon() instanceof GoldenCredo || h.belongings.secondWep() instanceof GoldenCredo;
		}
	}

	public static class CredoBoost extends FlavourBuff {

		{
			type = buffType.POSITIVE;
		}

		@Override
		public int icon(){
			return BuffIndicator.TIME;
		}

		@Override
		public float iconFadePercent(){
			return Math.max( 0, (GoldenCredo.WEALTH_DURATION - visualcooldown()) / GoldenCredo.WEALTH_DURATION );
		}

		@Override
		public String desc(){
			return Messages.get( this, "desc", dispTurns() );
		}
	}

	public static class DonkeyJaw extends RewardWeapon {

		{
			image = ArmsSheet.DONKEY_JAW;
			tier = 2;
		}

		private static int bonus(){
			return Math.max( 0, Dungeon.depth - 1 );
		}

		@Override
		public int min( int lvl ){
			return super.min( lvl ) + bonus() / 2;
		}

		@Override
		public int max( int lvl ){
			return super.max( lvl ) + bonus();
		}

		@Override
		public String targetingPrompt(){
			return Messages.get( this, "prompt" );
		}

		@Override
		protected int baseChargeUse( Hero h, Char target ){
			return 2;
		}

		@Override
		protected void duelistAbility( Hero h, Integer p ){
			Char last = VampireGear.enemy( h, p );
			if (last == null || VampireGear.landing( h, last ) < 0){
				invalid();
				return;
			}
			List<Char> targets = VampireGear.roomTargets( h, last );
			beforeAbilityUsed( h, last );
			h.busy();
			nextJump( h, targets, 0, Dungeon.level );
		}

		private void nextJump( final Hero h, final List<Char> targets, int start, final Level level ){
			if (!h.isAlive() || Dungeon.level != level){
				afterAbilityUsed( h );
				return;
			}
			for (int i = start; i < targets.size(); i++){
				final Char c = targets.get( i );
				if (!c.isAlive() || c.alignment != Char.Alignment.ENEMY) continue;
				final int dest = VampireGear.landing( h, c );
				if (dest < 0) continue;
				final int next = i + 1;
				if (dest == h.pos){
					strike( h, c, targets, next, level );
					return;
				}
				h.sprite.jump( h.pos, dest, new Callback(){
					@Override
					public void call(){
						if (h.isAlive() && Dungeon.level == level && VampireGear.freeCell( dest )){
							h.move( dest, false );
							h.sprite.place( h.pos );
							Dungeon.observe();
							GameScene.updateFog();
							strike( h, c, targets, next, level );
						} else {
							nextJump( h, targets, next, level );
						}
					}
				} );
				return;
			}
			finish( h );
		}

		private void strike( final Hero h, final Char c, final List<Char> targets, final int next, final Level level ){
			if (!h.isAlive() || Dungeon.level != level || !c.isAlive() || !h.canAttack( c )){
				nextJump( h, targets, next, level );
				return;
			}
			h.sprite.attack( c.pos, new Callback(){
				@Override
				public void call(){
					if (h.isAlive() && c.isAlive() && Dungeon.level == level){
						h.attack( c, 1f, 0, Char.INFINITE_ACCURACY );
						if (!c.isAlive()) onAbilityKill( h, c );
						Invisibility.dispel( h );
					}
					nextJump( h, targets, next, level );
				}
			} );
		}
	}

	public static class BattleStone extends RewardWeapon {

		{
			image = ArmsSheet.BATTLE_STONE;
			tier = 1;
		}

		private static int multiplier( int trueLevel ){
			return trueLevel >= 15 ? 2 : 1;
		}

		@Override
		public int min( int lvl ){
			return super.min( lvl ) * multiplier( trueLevel() );
		}

		@Override
		public int max( int lvl ){
			return super.max( lvl ) * multiplier( trueLevel() );
		}

		@Override
		protected int baseChargeUse( Hero h, Char target ){
			return 3;
		}

		@Override
		protected void duelistAbility( Hero h, Integer p ){
			if (!UpgradeLimit.allows(this)) {
				GLog.w(Messages.get(UpgradeLimit.class, "at_limit"));
				return;
			}
			beforeAbilityUsed( h, null );
			upgrade();
			finish( h );
		}
	}
}
