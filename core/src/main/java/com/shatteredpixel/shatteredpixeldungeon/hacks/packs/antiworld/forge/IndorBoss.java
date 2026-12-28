/*
 * Shattered Lab, content pack "Antiworld: Forge of Wishes".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * IndorBoss: the Smith of Indor, the boss of depth 20 (the fork's IndorBoss), one creature through seven stages.
 * 1, the statue: 800 HP, armor 12-24, takes only 55% of the damage, and the hero can hurt him only from next to him;
 *    he stands in the middle of his furnace and every turn marks an attack two turns ahead (fire, shock or frost
 *    along a line to the hero), then rests a turn after it strikes (22 damage; fire sets on fire, frost chills).
 * 2, the molten statue (half his health or less): the furnace's pit heats into molten metal ring by ring, and one
 *    attack in three is a cloud of gas round the hero.
 * 3, the flood (his first death): he melts into the furnace and nothing can harm him while its metal floods the
 *    island and the bridges, a ring every second turn from the middle (ForgeBossLevel).
 * 4, the winged smith (the flood done): 1600 HP, armor 4-12, full damage; he flies and moves, and besides lines and
 *    areas he hammers the hero's cell and those round it (44 damage), puts up green fires that cut no way, and
 *    leaps up to four cells at the hero.
 * 5, the fallen smith (half his health or less, or his second death): he falls to the ground, stops flying, and
 *    burns out, losing 5 HP a turn.
 * 6, the rain of fire (his third death): unseen and unharmed, he rains fire (24 damage) on five cells round the
 *    hero, marked two turns ahead, eight times.
 * 7, gone: the furnace is left with a core of Indor and the floor opens. He gives no experience (as in the fork).
 * An attack is only made if the hero can still step out of its cells in time (the gas excepted).
 * Fork bug fixed: he acts on his own and never let the game's monster logic run, so he never noted whether he saw
 * the hero and every hit on him was a surprise attack; now he notes it as every monster does.
 * Changes from the fork: away from his floor (summoned from the bestiary) he fights the same way but never seals
 * the floor or changes the music, any hit hurts him, and with no furnace there his first death raises him on wings
 * at once (no heat, no flood) and his burning out ends in a real death (no rain of fire). The fork's endless
 * mode scaling of his winged health is cut (1600, as in its first cycle).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.forge;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.MagicalFireRoom;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class IndorBoss extends ForgeMobs.Forged {

	public static final int HEALTH = 800, WINGED_HEALTH = 1600;
	public static final int HAMMER = 44, GAS = 1, BLOW = 22, RAIN = 24, RAIN_TURNS = 8, BURN = 5;

	public int stage;
	private int attackType, delay, floodRadius, rainLeft, heatRadius, rest;
	private boolean started;

	{
		spriteClass = ForgeSprites.Boss.class;
		HP = HT = HEALTH;
		EXP = 40;
		maxLvl = 30;
		defenseSkill = 12;
		accuracy = 35;
		low = 28;
		high = 42;
		state = PASSIVE;
		properties.add( Property.BOSS );
		properties.add( Property.IMMOVABLE );
	}

	public boolean started(){ return started; }
	public int attackType(){ return attackType; }
	public int delay(){ return delay; }
	public int floodRadius(){ return floodRadius; }
	public int rainLeft(){ return rainLeft; }
	public int heatRadius(){ return heatRadius; }

	//his own floor, or null away from it
	private static ForgeBossLevel arena(){
		return Dungeon.level instanceof ForgeBossLevel ? (ForgeBossLevel) Dungeon.level : null;
	}

	private int radius(){
		ForgeBossLevel a = arena();
		return a != null ? a.radius() : ForgeRules.radius( ForgeRules.BOSS_W );
	}

	private int center(){
		ForgeBossLevel a = arena();
		return a != null ? a.center() : pos;
	}

	public float floodProgress(){
		return Math.max( 0f, Math.min( 1f, floodRadius / (2f * radius()) ) );
	}

	//the fight starts: on his floor the boss bar shows and the floor seals
	private void start(){
		if (started) return;
		started = true;
		stage = 1;
		ForgeBossLevel a = arena();
		if (a != null){
			a.seal();
			BossHealthBar.assignBoss( this );
		}
	}

	@Override
	public void notice(){
		super.notice();
		start();
	}

	@Override
	public int drRoll(){
		return stage <= 2 ? Random.NormalIntRange( 12, 24 ) : Random.NormalIntRange( 4, 12 );
	}

	@Override
	public boolean isInvulnerable( Class effect ){
		return stage == 3 || stage == 6 || stage == 7 || super.isInvulnerable( effect );
	}

	@Override
	public void damage( int n, Object src ){
		if (stage == 0 && n > 0) start();
		if (stage == 3 || stage >= 6) return;
		//the statue: the hero hurts him only from next to him (on his floor)
		if (stage <= 2 && Party.isHero(src) && arena() != null && Dungeon.level.distance( pos, ((Char) src).pos ) > 1) return;
		super.damage( stage <= 2 ? Math.round( n * .55f ) : n, src );
		if (stage == 1 && ForgeRules.second( HP, HT )) hot();
		if (stage == 4 && ForgeRules.second( HP, HT )) fallen();
	}

	private void hot(){
		stage = 2;
		heatRadius = 0;
		ForgeBossLevel a = arena();
		if (a != null) a.heatBand( heatRadius );
	}

	private static void clearGreenFire(){
		Blob fire = Dungeon.level.blobs.get( MagicalFireRoom.EternalFire.class );
		if (fire != null && fire.volume > 0) fire.fullyClear();
	}

	private void fallen(){
		stage = 5;
		Forge.collapse();
		clearGreenFire();
		warning = new int[0];
		GameScene.effectOverFog( new Forge.Effect( "indor_fire_core", center(), true ) );
		GameScene.flash( 0xAAFF8844 );
		if (sprite != null && sprite.parent != null) new Flare( 8, 48 ).color( 0xFFAA66, true ).show( sprite, 1.4f );
		PixelScene.shake( 5, 1f );
		ForgeBossLevel a = arena();
		if (a != null) Forge.focus( a.center() );
		if (a != null || Dungeon.level.pit[pos]){
			int p = safeGround();
			if (p >= 0){
				pos = p;
				if (sprite != null) sprite.place( pos );
			}
		}
		flying = false;
	}

	//the nearest free floor cell that is no pit and no stairs
	private int safeGround(){
		Level l = Dungeon.level;
		int best = -1, d = 999;
		for (int p = 0; p < l.length(); p++){
			if (l.insideMap( p ) && l.passable[p] && !l.pit[p] && Actor.findChar( p ) == null && l.getTransition( p ) == null){
				int n = l.distance( pos, p );
				if (n < d){
					d = n;
					best = p;
				}
			}
		}
		return best;
	}

	@Override
	public void die( Object cause ){
		if (stage <= 2){
			ForgeBossLevel a = arena();
			if (a == null){
				//no furnace here: he rises on wings at once
				winged();
				return;
			}
			if (stage == 1) hot();
			a.heat();
			stage = 3;
			Forge.melt();
			HP = 1;
			warning = new int[0];
			floodRadius = -10;
			flying = true;
			GameScene.effectOverFog( new Forge.Effect( "indor_fire_core", pos, false ) );
			PixelScene.shake( 4, 1f );
			return;
		}
		if (stage == 4){
			HP = HT / 2;
			fallen();
			return;
		}
		if (stage == 5){
			if (arena() == null){
				//no furnace here: he burns out for good
				stage = 7;
				super.die( cause );
				return;
			}
			stage = 6;
			Forge.collapse();
			HP = 1;
			warning = new int[0];
			rainLeft = RAIN_TURNS;
			clearGreenFire();
			GameScene.flash( 0x99FF6644 );
			PixelScene.shake( 6, 1f );
			return;
		}
		if (stage == 7) super.die( cause );
	}

	private void winged(){
		stage = 4;
		Forge.emerge();
		HP = HT = WINGED_HEALTH;
		properties.remove( Property.IMMOVABLE );
		flying = true;
		ForgeBossLevel a = arena();
		if (a != null){
			pos = a.center();
			if (sprite != null) sprite.place( pos );
			BossHealthBar.assignBoss( this );
			Forge.focus( a.center() );
		}
		GameScene.effectOverFog( new Forge.Effect( "indor_boss_winged", center(), false, 1.5f ) );
		GameScene.flash( 0x66FFCC88 );
	}

	@Override
	protected boolean act(){
		ForgeBossLevel a = arena();
		if (!started){
			if (Dungeon.hero() != null && Dungeon.level.distance( pos, Dungeon.hero().pos ) <= radius() + 2) start();
			else {
				spend( TICK );
				return true;
			}
		}
		lookForHero();
		if (stage == 2 && a != null && heatRadius < a.radius()) a.heatBand( ++heatRadius );

		//the flood: a ring every second turn; the first warning gives the hero a head start
		if (stage == 3){
			if (a == null){
				winged();
				spend( TICK );
				return true;
			}
			int next = floodRadius + 1;
			int band = Math.floorDiv( next, 2 );
			//a ring the hero could not leave in time waits (and stays marked)
			if (band >= 0 && band > Math.floorDiv( floodRadius, 2 ) && !a.canFlood( band )){
				a.warnFlood( band );
				spend( TICK );
				return true;
			}
			floodRadius = next;
			if (band >= 0 && a.flood( band )) winged();
			else if (band >= -1) a.warnFlood( band + 1 );
			spend( TICK );
			return true;
		}

		//the rain of fire
		if (stage == 6){
			if (warning.length > 0 && --delay > 0){
				IndorAttacks.warn( warning, delay );
				spend( TICK );
				return true;
			}
			if (warning.length > 0){
				IndorAttacks.strike( this, warning, IndorAttacks.RAIN, RAIN );
				warning = new int[0];
			}
			if (--rainLeft <= 0){
				stage = 7;
				destroy();
				if (sprite != null) sprite.killAndErase();
				if (a != null) a.complete();
				return true;
			}
			ArrayList<Integer> cells = new ArrayList<>();
			Level l = Dungeon.level;
			for (int p = 0; p < l.length(); p++){
				if (l.insideMap( p ) && l.passable[p] && !l.pit[p] && l.distance( p, Dungeon.hero().pos ) <= 4) cells.add( p );
			}
			Random.shuffle( cells );
			warning = new int[Math.min( 5, cells.size() )];
			for (int i = 0; i < warning.length; i++) warning[i] = cells.get( i );
			if (!IndorAttacks.canDodge( warning, 2 )) warning = new int[0];
			delay = 2;
			IndorAttacks.warn( warning, 2 );
			spend( TICK );
			return true;
		}

		if (paralysed > 0){
			spend( TICK );
			return true;
		}

		//burning out
		if (stage == 5){
			HP = Math.max( 1, HP - BURN );
			if (HP <= 1){
				die( this );
				spend( TICK );
				return true;
			}
		}

		//a marked attack: it strikes when its delay runs out, then he rests a turn
		if (warning.length > 0){
			if (--delay <= 0){
				IndorAttacks.strike( this, warning, attackType, attackType == IndorAttacks.HAMMER ? HAMMER : attackType == IndorAttacks.GAS ? GAS : BLOW );
				warning = new int[0];
				rest = 1;
			} else {
				IndorAttacks.warn( warning, delay );
			}
			spend( TICK );
			return true;
		}
		if (rest > 0){
			rest--;
			spend( TICK );
			return true;
		}

		turns++;
		if (Dungeon.hero().isAlive()){
			int target = Dungeon.hero().pos;
			int choice = Random.Int( 6 );
			if (stage <= 2){
				attackType = stage == 2 && choice < 2 ? IndorAttacks.GAS : Random.Int( 3 );
				warning = attackType == IndorAttacks.GAS ? IndorAttacks.area( target, 2 ) : IndorAttacks.line( pos, target );
			} else if (stage == 4 && choice == 0){
				Blob fire = Dungeon.level.blobs.get( MagicalFireRoom.EternalFire.class );
				if (fire != null && fire.volume > 0) fire.fullyClear();
				else IndorAttacks.placeFire();
				spend( TICK );
				return true;
			} else if (choice <= 2){
				attackType = IndorAttacks.HAMMER;
				warning = IndorAttacks.area( target, 1 );
			} else if (stage == 5 && choice == 3){
				attackType = IndorAttacks.GAS;
				warning = IndorAttacks.area( target, 2 );
			} else if (stage == 5 && choice == 4){
				attackType = Random.Int( 3 );
				warning = IndorAttacks.line( pos, target );
			} else {
				//next to the hero: a hammer blow, wound up for two turns
				if (Dungeon.level.adjacent( pos, target )){
					attackType = IndorAttacks.HAMMER;
					warning = IndorAttacks.area( target, 1 );
					delay = 2;
					if (IndorAttacks.canDodge( warning, delay )){
						if (warning.length > 0) Forge.windup();
						IndorAttacks.warn( warning, delay );
					} else {
						warning = new int[0];
					}
					spend( TICK );
					return true;
				}
				//winged: a leap of up to four cells at the hero
				if (stage == 4 && choice == 5 && !rooted){
					int[] path = IndorAttacks.line( pos, target );
					int n = Math.min( 4, path.length - 1 );
					while (n >= 0){
						int p = path[n--];
						if (p != target && Actor.findChar( p ) == null && !Dungeon.level.solid[p]){
							int old = pos;
							move( p );
							spend( TICK );
							return moveSprite( old, pos );
						}
					}
				}
				return stepToward( target );
			}
			if (warning.length > 0){
				delay = 2;
				if (attackType != IndorAttacks.GAS && !IndorAttacks.canDodge( warning, delay )){
					warning = new int[0];
				} else {
					Forge.windup();
					IndorAttacks.warn( warning, delay );
				}
			}
		}
		spend( TICK );
		return true;
	}

	@Override
	public void updateSpriteState(){
		super.updateSpriteState();
		ForgeBossLevel a = arena();
		if (started && stage < 7 && a != null) BossHealthBar.assignBoss( this );
		if (warning.length > 0) IndorAttacks.warn( warning, Math.max( 1, delay ) );
		if (stage == 3 && floodRadius >= -2 && a != null) a.warnFlood( Math.floorDiv( floodRadius, 2 ) + 1 );
	}

	private static final String STAGE = "indor_stage", STARTED = "indor_started", TYPE = "indor_type", DELAY = "indor_delay",
			FLOOD = "indor_flood", RAIN_LEFT = "indor_rain", HEAT = "indor_heat", REST = "indor_rest";

	@Override
	public void storeInBundle( Bundle b ){
		super.storeInBundle( b );
		b.put( STAGE, stage );
		b.put( STARTED, started );
		b.put( TYPE, attackType );
		b.put( DELAY, delay );
		b.put( FLOOD, floodRadius );
		b.put( RAIN_LEFT, rainLeft );
		b.put( HEAT, heatRadius );
		b.put( REST, rest );
	}

	@Override
	public void restoreFromBundle( Bundle b ){
		super.restoreFromBundle( b );
		stage = b.getInt( STAGE );
		started = b.getBoolean( STARTED );
		attackType = b.getInt( TYPE );
		delay = b.getInt( DELAY );
		floodRadius = b.getInt( FLOOD );
		rainLeft = b.getInt( RAIN_LEFT );
		heatRadius = b.getInt( HEAT );
		rest = b.getInt( REST );
		if (stage >= 4) properties.remove( Property.IMMOVABLE );
		flying = stage == 3 || stage == 4;
	}
}
