/*
 * Shattered Lab, content pack "Magic Ling: weapons I".
 * LifeTreeSword: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * Tier 3. Blows charge it (40 charges); then it can raise a toxic treant ally. The fork's treant uses a fork-only sprite; here
 * it borrows the rot lasher's, tinted. Duelist ability: the sword's cleave.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_a;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RotLasherSprite;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class LifeTreeSword extends MLWeapon {

	public static final String AC_SUMMON = "SUMMON";
	private static final int MAX_CHARGE = 40;

	private int charge = 0;

	{
		image = MLSheet.LIFE_TREE;
		tier = 3;
	}

	@Override
	public String defaultAction() {
		return charge >= MAX_CHARGE && isEquipped( Dungeon.hero() ) ? AC_SUMMON : super.defaultAction();
	}

	@Override
	public boolean doUnequip( Hero hero, boolean collect, boolean single ) {
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (mob instanceof LifeTreant) mob.die( null );
		}
		return super.doUnequip( hero, collect, single );
	}

	@Override
	public String status() {
		return isEquipped( Dungeon.hero() ) ? charge + "/" + MAX_CHARGE : null;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_SUMMON );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute( hero, action );
		if (action.equals( AC_SUMMON )){
			if (charge >= MAX_CHARGE){
				GameScene.selectCell( summoner );
			} else {
				GLog.w( Messages.get( this, "no_charge" ) );
			}
		}
	}

	@Override
	public int min(int lvl) {
		return 8 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 18 + lvl * 3;
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ) {
		charge += Math.max( 1, Math.min( damage / 3, 3 ) );
		if (charge > MAX_CHARGE) charge = MAX_CHARGE;
		updateQuickslot();
		return super.proc( attacker, defender, damage );
	}

	private void summon( int pos ) {
		if (Dungeon.level.avoid[pos] || !Dungeon.level.passable[pos] || Actor.findChar( pos ) != null){
			GLog.n( Messages.get( this, "bad_pos" ) );
			return;
		}
		LifeTreant ally = new LifeTreant();
		ally.setLevel( buffedLvl() );
		ally.pos = pos;
		GameScene.add( ally );
		ally.HP = ally.HT;
		Dungeon.level.occupyCell( ally );
		CellEmitter.get( pos ).burst( Speck.factory( Speck.EVOKE ), 6 );
		charge = 0;
		updateQuickslot();
		Dungeon.hero().spendAndNext( 1f );
	}

	private final CellSelector.Listener summoner = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer target ) {
			if (target != null) summon( target );
		}

		@Override
		public String prompt() {
			return Messages.get( LifeTreeSword.class, "prompt" );
		}
	};

	@Override
	public String desc() {
		return Messages.get( this, "desc", charge, MAX_CHARGE );
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( "charge", charge );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		charge = bundle.getInt( "charge" );
	}

	public static class LifeTreant extends Mob {

		private int weaponLevel = 0;

		{
			alignment = Alignment.ALLY;
			state = WANDERING;
			spriteClass = LifeTreantSprite.class;
			immunities.add( ToxicGas.class );
			properties.add( Property.ACIDIC );
		}

		public void setLevel( int lvl ) {
			weaponLevel = lvl;
			HT = 15 + lvl * 4;
			defenseSkill = 6 + lvl;
		}

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( "weapon_level", weaponLevel );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			setLevel( bundle.getInt( "weapon_level" ) );
		}

		@Override
		public int defenseProc( Char enemy, int damage ) {
			GameScene.add( Blob.seed( pos, 20, ToxicGas.class ) );
			return super.defenseProc( enemy, damage );
		}

		@Override
		public int damageRoll() {
			return Random.NormalIntRange( 4 + weaponLevel, 9 + weaponLevel );
		}

		@Override
		public int attackSkill( Char target ) {
			return 10 + weaponLevel * 3;
		}

		@Override
		public int drRoll() {
			return Random.NormalIntRange( 1, 3 + weaponLevel / 2 );
		}

		@Override
		public void damage( int dmg, Object src ) {
			super.damage( Math.min( dmg, 1 ), src );
		}
	}

	public static class LifeTreantSprite extends RotLasherSprite {
		public LifeTreantSprite(){
			super();
			tint( 0.2f, 0.8f, 0.2f, 0.5f );
		}

		@Override
		public void resetColor() {
			super.resetColor();
			tint( 0.2f, 0.8f, 0.2f, 0.5f );
		}
	}

	@Override
	protected int baseChargeUse( Hero hero, Char target ){
		return cleaveChargeUse( hero );
	}

	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		Sword.cleaveAbility( hero, target, 1, augment.damageFactor( 2 + buffedLvl() ), this );
	}

	@Override
	public String abilityInfo() {
		return boostInfo( levelKnown ? 2 + buffedLvl() : 2 );
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return boostStat( level, 2 + level );
	}
}
