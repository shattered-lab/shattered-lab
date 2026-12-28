/*
 * Shattered Lab, content pack "Magic Ling: tomb monsters".
 * NecroCavalry: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * An undead rider that never strikes normally: it charges. With its enemy in a straight line it marks the
 * cells and spends a turn gathering speed, then rides up to 3 cells along the line at 3 cells a turn. Every
 * foe next to its path takes twice its damage roll, once per charge, and is left vulnerable for 9 turns.
 * It can't be slowed below normal speed or rooted. When it first hunts it calls a crossbowman and a guard.
 * As in the fork, between charges it only rides on to where it last saw its enemy, and it wanders off when
 * it loses sight of it.
 * It drops plate armor and a spear (both identified), and a haste potion: the first one certainly, each one
 * after 3 times rarer, counted over the run (TombDrops).
 * Changes: the charge stops before an occupied cell (the fork rode onto it, two monsters in one cell) and
 * strikes from there, so an enemy right next to it is still hit; the fork's armor break buff (armor 0) is
 * the game's vulnerable (it needed a hook in the hero), and the charge marks are the game's targeted cells.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.PlateArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Spear;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;

public class NecroCavalry extends TombMob implements TombMob.Necro {

	{
		spriteClass = TombSprites.NecroCavalrySprite.class;

		HP = HT = 80;
		defenseSkill = 20;
		EXP = 11;
		maxLvl = 20;

		properties.add( Property.UNDEAD );
		immunities.add( Roots.class );

		HUNTING = new Hunting();
	}

	public static final int CHARGE_RANGE = 3;
	public static final float VULNERABLE = 9f;

	//cells still to ride; null when not charging
	private ArrayList<Integer> chargePath = null;
	private float chargeCooldown = 0f;
	//the foes this charge has hit already
	private final HashSet<Integer> struck = new HashSet<>();

	public boolean charging(){
		return chargePath != null;
	}

	@Override
	public float speed() {
		return Math.max( 1f, super.speed() );
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return false;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 20, 30 );
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 10 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 30;
	}

	private static boolean rideable( int cell ){
		return Dungeon.level.insideMap( cell ) && Dungeon.level.passable[cell] && Dungeon.level.map[cell] != Terrain.CHASM;
	}

	//marks the line toward the target and readies the charge; the ride starts on its next turn
	public void prepareCharge( int targetPos ){
		ArrayList<Integer> path = new ArrayList<>();
		Ballistica line = new Ballistica( pos, targetPos, Ballistica.MAGIC_BOLT );
		for (int i = 1; i < line.path.size() && path.size() < CHARGE_RANGE; i++){
			int cell = line.path.get( i );
			if (!rideable( cell )) break;
			path.add( cell );
		}
		chargePath = path;
		struck.clear();

		//nowhere to ride: no charge (the turn is spent all the same)
		if (path.isEmpty()){
			chargePath = null;
			return;
		}

		if (sprite != null && sprite.parent != null){
			int end = path.get( path.size() - 1 );
			if (Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[end]){
				for (int n : PathFinder.NEIGHBOURS9){
					if (Dungeon.level.insideMap( end + n )) mark( end + n, n == 0 ? 0xFF0000 : 0x660000 );
				}
			}
		}
	}

	private void mark( int cell, int color ){
		TargetedCell tc = new TargetedCell();
		tc.reset( cell, 0 );
		tc.hardlight( color );
		sprite.parent.add( tc );
	}

	//one step of the ride; false when the charge is over
	private boolean rideStep(){
		if (chargePath == null) return false;
		if (rooted || chargePath.isEmpty() || !rideable( chargePath.get( 0 ) )){
			endCharge();
			return false;
		}
		int next = chargePath.get( 0 );
		if (!Dungeon.level.adjacent( pos, next )){
			//knocked or scared off its line: the charge is lost
			endCharge();
			return false;
		}
		if (Actor.findChar( next ) != null){
			//someone in the way: strike from here
			trample();
			endCharge();
			return false;
		}
		chargePath.remove( 0 );
		move( next, false );
		trample();
		if (chargePath.isEmpty()) endCharge();
		return true;
	}

	//strikes every foe around it once per charge
	public void trample(){
		for (int n : PathFinder.NEIGHBOURS9){
			int cell = pos + n;
			if (!Dungeon.level.insideMap( cell )) continue;
			Char ch = Actor.findChar( cell );
			if (ch == null || ch == this || ch.alignment == alignment || !ch.isAlive() || struck.contains( ch.id() )) continue;
			struck.add( ch.id() );
			ch.damage( damageRoll() * 2, this );
			if (ch.isAlive()){
				Buff.affect( ch, Vulnerable.class, VULNERABLE );
			} else if (Party.isHero(ch)){
				Dungeon.fail( this );
				GLog.n( Messages.capitalize( Messages.get( Char.class, "kill", name() ) ) );
			}
		}
	}

	private void endCharge(){
		chargePath = null;
		struck.clear();
		chargeCooldown = Random.NormalFloat( 2f, 4f );
	}

	@Override
	public void rollToDropLoot() {
		if (Dungeon.hero().lvl > maxLvl + 2) return;
		Dungeon.level.drop( new PlateArmor().identify(), pos ).sprite.drop();
		Dungeon.level.drop( new Spear().identify(), pos ).sprite.drop();
		TombDrops drops = TombDrops.get();
		if (Random.Float() < Math.pow( 1 / 3f, drops.cavalryHaste )){
			Dungeon.level.drop( new PotionOfHaste(), pos ).sprite.drop();
			drops.cavalryHaste++;
		}
		super.rollToDropLoot();
	}

	private static final String PATH = "charge_path";
	private static final String COOLDOWN = "charge_cd";
	private static final String STRUCK = "struck";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( COOLDOWN, chargeCooldown );
		if (chargePath != null){
			int[] p = new int[chargePath.size()];
			for (int i = 0; i < p.length; i++) p[i] = chargePath.get( i );
			bundle.put( PATH, p );
			int[] s = new int[struck.size()];
			int i = 0;
			for (int id : struck) s[i++] = id;
			bundle.put( STRUCK, s );
		}
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		chargeCooldown = bundle.getFloat( COOLDOWN );
		chargePath = null;
		struck.clear();
		if (bundle.contains( PATH )){
			chargePath = new ArrayList<>();
			for (int c : bundle.getIntArray( PATH )) chargePath.add( c );
			if (bundle.contains( STRUCK )) for (int id : bundle.getIntArray( STRUCK )) struck.add( id );
		}
	}

	private class Hunting extends Mob.Hunting {

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			if (!legionDone){
				legionDone = true;
				callLegion( NecroArcher.class, NecroGuard.class );
			}
			if (paralysed <= 0) chargeCooldown -= TICK;
			enemySeen = enemyInFOV;

			if (chargePath != null){
				int from = pos;
				if (rideStep()){
					spend( 1f / 3f );
					return moveSprite( from, pos );
				}
				spend( TICK );
				return true;
			}

			//as in the fork: out of sight, it gives up the hunt
			if (!enemyInFOV || enemy == null || isCharmedBy( enemy )){
				state = WANDERING;
				target = Dungeon.level.randomDestination( NecroCavalry.this );
				spend( TICK );
				return true;
			}

			if (chargeCooldown <= 0 && !rooted
					&& new Ballistica( pos, enemy.pos, Ballistica.MAGIC_BOLT ).collisionPos == enemy.pos){
				prepareCharge( enemy.pos );
				spend( TICK );
				return true;
			}

			//as in the fork, it rides on toward its old target, not after the enemy
			int from = pos;
			if (target != -1 && getCloser( target )){
				spend( 1 / speed() );
				return moveSprite( from, pos );
			}
			spend( TICK );
			return true;
		}
	}
}
