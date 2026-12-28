/* Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Degrade;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_normal.ColdMagicRat;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public abstract class DiedClearElemet extends Mob {

	public static final Class<? extends DiedClearElemet>[] COLORS = new Class[]{
			ClearElemetalBlood.class, ClearElemetalDark.class, ClearElemetalGreen.class,
			ClearElemetalPure.class, ClearElemetalGold.class};

	@Override
	public String description() {
		String description = super.description();
		if (alignment == Alignment.ALLY){
			return description+"\n\n"+Messages.get(DiedClearElemet.class, "friend");
		} else {
			return description;
		}
	}

	private class Wandering extends Mob.Wandering {

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			if ( enemyInFOV ) {

				enemySeen = true;

				notice();
				alerted = true;
				state = HUNTING;

				target = Dungeon.hero().pos;
			} else {

				enemySeen = false;

				int oldPos = pos;

				target = Dungeon.hero().pos;

				if (getCloser( target )) {
					spend( 1 / speed() );
					return moveSprite( oldPos, pos );
				} else {
					spend( TICK );
				}
			}

			return true;
		}

	}

	private void Alt_Zap() {
		spend( 1f );

		if (hit( this, enemy, true )) {

			if (Party.isHero(enemy) && Random.Int( 2 ) == 0) {
				Buff.prolong( enemy, Blindness.class, Degrade.DURATION/5 );
				Sample.INSTANCE.play( Assets.Sounds.DEBUFF );
			}

			int dmg = Random.NormalIntRange( 10, 12 );
			enemy.damage( dmg, new ColdMagicRat.DarkBolt() );
		} else {
			enemy.sprite.showStatus( CharSprite.NEUTRAL,  enemy.defenseVerb() );
		}
	}

	@Override
	protected boolean doAttack(Char enemy){
		if (sprite!=null && (sprite.visible || enemy.sprite.visible)){
			sprite.attack(enemy.pos);
			return false;
		}
		shoot();
		return true;
	}

	private void shoot(){
		if (enemy!=null && enemy.isAlive()){
			zap();
			if (Dungeon.branch==0 && enemy.isAlive()) Alt_Zap();
		} else spend(TICK);
	}

	public void onZapComplete(){
		shoot();
		next();
	}

	@Override
	public void damage(int dmg, Object src) {

		LockedFloor lock = Dungeon.hero().buff(LockedFloor.class);
		if (lock != null){
			if (Dungeon.isChallenged(Challenges.STRONGER_BOSSES))   LockedFloor.addTimeToAll(dmg);
			else													LockedFloor.addTimeToAll(dmg*1.5f);
		}

		super.damage(dmg, src);
	}

	public int combo = 0;
	{
		spriteClass = DiedClearElementalSprites.class;
		EXP = 8;
		HP = HT = Random.NormalIntRange(20,45);
		defenseSkill = Dungeon.branch == 0 ? 12 : 2;
		maxLvl = -1;
		immunities.add(Burning.class);
		immunities.add(HalomethaneBurning.class);
		immunities.add(Frost.class);
		immunities.add(Chill.class);
		immunities.add(Vertigo.class);
		immunities.add(ToxicGas.class);
		flying =true;
		baseSpeed = Dungeon.branch == 0 ? 1.5f : 1f;

		if(Dungeon.branch == 0){
			WANDERING = new Wandering();
		}
	}

	@Override
	public int attackSkill( Char target ) {
		return Dungeon.branch == 0 ? 21 : 7;
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		if(Dungeon.level.distance(pos,enemy.pos)>3)
			return false;
		Ballistica attack = new Ballistica( pos, enemy.pos, Ballistica.PROJECTILE);
		return !Dungeon.level.adjacent(pos, enemy.pos) && attack.collisionPos == enemy.pos;
	}

	private void zap() {
		if(Dungeon.branch != 0){
			int dmg = Random.NormalIntRange( 4, 6 );
			enemy.damage( dmg, new ColdMagicRat.DarkBolt() );
		}
		spend(Dungeon.branch == 0 ? 1f : 5f);
		combo++;
		int effect = Random.Int(4)+combo;

		if (effect>=4 && enemy.isAlive() && (this instanceof ClearElemetalBlood || enemy.buff(Burning.class)==null)){
			apply(effect);
		}
	}

	@Override
	protected boolean getCloser(int target) {
		combo = 0;
		if (state == HUNTING) {
			if(Dungeon.level.distance(pos,target)>3)
				return super.getCloser( target );
			return enemySeen && getFurther( target );
		} else {
			return super.getCloser(target);
		}

	}

	@Override
	public void aggro(Char ch) {

		if (ch == null || fieldOfView == null || fieldOfView[ch.pos]) {
			super.aggro(ch);
		}
	}

	private static final String COMBO = "combo";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(COMBO, combo);
	}

	@Override
	public void die( Object cause ) {
		super.die( cause );
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
			if (mob instanceof FireDragon && ((FireDragon) mob).summonedElementals>0) {
				((FireDragon) mob).summonedElementals--;
			}
		}
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		combo = bundle.getInt( COMBO );
	}

	public static class ClearElemetalBlood extends DiedClearElemet {
		{ spriteClass = DiedClearElementalSprites.Red.class; }
		protected void apply(int effect){
			if (enemy.buff(Bleeding.class)==null) Buff.affect(enemy,Bleeding.class).set(effect);
		}
	}

	public static class ClearElemetalDark extends DiedClearElemet {
		{ spriteClass = DiedClearElementalSprites.Dark.class; }
		protected void apply(int effect){ Buff.affect(enemy,Cripple.class,3f+effect); }
	}

	public static class ClearElemetalPure extends DiedClearElemet {
		{ spriteClass = DiedClearElementalSprites.Pure.class; }
		protected void apply(int effect){ Buff.affect(enemy,Hex.class,3f+effect); }
	}

	public static class ClearElemetalGreen extends DiedClearElemet {
		{ spriteClass = DiedClearElementalSprites.Green.class; }
		protected void apply(int effect){ GameScene.add(Blob.seed(enemy.pos,45,ToxicGas.class)); }
	}

	public static class ClearElemetalGold extends DiedClearElemet {
		{ spriteClass = DiedClearElementalSprites.Gold.class; }
		protected void apply(int effect){ GameScene.add(Blob.seed(enemy.pos,15,HalomethaneFire.class)); }
	}

	protected abstract void apply(int effect);
}
