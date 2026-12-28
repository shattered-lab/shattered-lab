/*
 * Shattered Lab, content pack "Antiworld: Barber Catacombs".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * BarberBoss: the Barber, the boss of depth 25 (the fork's BarberBoss), one fight with one health bar whose
 * tactics change smoothly with his health (BarberRules). He waits chained in the middle of his hall, neutral: seeing
 * the hero starts nothing, he only greets him (his first greeting depends on how many times the player has met
 * him, BarberMemory). The first blow breaks his chains: the hall seals, the boss bar shows and he hunts the hero.
 * 600 HP, 20-30 damage, accuracy 30, evasion 12 (none while chained), armor 3-8, no experience. Each turn he says
 * the lines due (BarberRules.dueLines), then: farther than 3 cells, he teleports next to the hero (to a free cell
 * within 2 of him, closer than he was), then waits 8 to 13 turns for the next teleport (fewer as he weakens); at 2
 * to 9 cells he may throw a knife along a clear line to the hero, marked two turns ahead and only if the hero can
 * still step out of it, which hits the first creature on the line for 30-40; or he may turn invisible for 2 to 4
 * turns; next to the hero he strikes, otherwise he walks to him. A knife or invisibility is followed by a pause.
 * He does not see an invisible hero. At his death he says the rest of his lines.
 * Fork bug fixed: he acts on his own and never let the game's monster logic run, so he never noted whether he saw
 * the hero and every hit on him was a surprise attack; now he notes it as every monster does.
 * Changes from the fork: away from his floor (summoned from the bestiary) his chains break at once, he never seals
 * the floor or shows the boss bar, and his meeting is not counted. The fork's endless mode scaling of his health
 * is cut.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.barber;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.forge.ForgeMobs;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.forge.IndorAttacks;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.List;

public class BarberBoss extends ForgeMobs.Forged {

	private boolean started, defeated;
	private int encounter, spoken, knifeDelay, teleportWait, specialWait;

	{
		spriteClass = BarberSprite.class;
		HP = HT = BarberRules.HP;
		low = 20;
		high = 30;
		accuracy = 30;
		defenseSkill = 12;
		EXP = 0;
		maxLvl = 30;
		state = PASSIVE;
		alignment = Alignment.NEUTRAL;
		properties.add( Property.BOSS );
		properties.add( Property.IMMOVABLE );
	}

	public boolean started(){ return started; }
	public int encounter(){ return encounter; }
	public int spoken(){ return spoken; }
	public int knifeDelay(){ return knifeDelay; }
	public int teleportWait(){ return teleportWait; }
	public int specialWait(){ return specialWait; }

	//his own floor, or null away from it
	private static BarberBossLevel arena(){
		return Dungeon.level instanceof BarberBossLevel ? (BarberBossLevel) Dungeon.level : null;
	}

	private int group(){
		return BarberRules.group( encounter );
	}

	//tapping him strikes him: he is not someone to talk to
	@Override
	public boolean heroShouldInteract(){
		return false;
	}

	//seeing the hero never starts the fight
	@Override
	public void notice(){
	}

	//summoned from the bestiary (away from his floor) he fights at once
	@Override
	public void aggro( Char ch ){
		super.aggro( ch );
		if (Party.isHero(ch) && arena() == null) start();
	}

	private void greet(){
		if (encounter > 0) return;
		encounter = arena() != null ? BarberMemory.encounter() : BarberMemory.peek();
		int g = group();
		for (int i = 1; i <= BarberRules.introCount( g ); i++) yell( Messages.get( this, "intro" + g + "_" + i ) );
	}

	private void speak( int until ){
		int g = group();
		while (spoken < Math.min( until, BarberRules.lineCount( g ) )) yell( Messages.get( this, "fight" + g + "_" + (++spoken) ) );
	}

	//the first blow breaks his chains
	private void start(){
		if (started) return;
		greet();
		started = true;
		alignment = Alignment.ENEMY;
		state = HUNTING;
		properties.remove( Property.IMMOVABLE );
		BarberBossLevel a = arena();
		if (a != null){
			a.seal();
			BossHealthBar.assignBoss( this );
		}
		if (sprite instanceof BarberSprite) ((BarberSprite) sprite).release();
	}

	@Override
	public int defenseSkill( Char enemy ){
		return started ? super.defenseSkill( enemy ) : 0;
	}

	@Override
	public int drRoll(){
		return super.drRoll() + Random.IntRange( 3, 8 );
	}

	@Override
	public void damage( int n, Object source ){
		if (defeated) return;
		if (!started) start();
		super.damage( n, source );
		if (!defeated){
			LockedFloor lock = Dungeon.hero() == null ? null : Dungeon.hero().buff( LockedFloor.class );
			if (lock != null) LockedFloor.addTimeToAll( Math.max( 0, n ) );
		}
	}

	private void warn(){
		for (int p : warning) GameScene.targetedCell( p, Math.max( 1, knifeDelay ) );
	}

	//a knife along a clear line to the hero, if he can still step out of it in time
	private boolean prepareKnife(){
		Ballistica ray = new Ballistica( pos, Dungeon.hero().pos, Ballistica.PROJECTILE );
		if (ray.collisionPos != Dungeon.hero().pos) return false;
		List<Integer> path = ray.subPath( 1, ray.dist );
		warning = new int[path.size()];
		for (int i = 0; i < warning.length; i++) warning[i] = path.get( i );
		if (warning.length == 0 || !IndorAttacks.canDodge( warning, BarberRules.KNIFE_WARNING )){
			warning = new int[0];
			return false;
		}
		knifeDelay = BarberRules.KNIFE_WARNING;
		Invisibility.dispel( this );
		warn();
		return true;
	}

	private void throwKnife(){
		if (warning.length == 0) return;
		int target = warning[warning.length - 1];
		if (sprite instanceof BarberSprite && sprite.visible) ((BarberSprite) sprite).throwKnife( target );
		BarberSprite.knife( pos, target );
		for (int p : warning){
			if (Dungeon.level.solid[p]) break;
			Char c = Actor.findChar( p );
			if (c != null && c != this){
				c.damage( Random.NormalIntRange( 30, 40 ), this );
				if (Party.isHero(c) && !c.isAlive()) Dungeon.fail( this );
				break;
			}
		}
		warning = new int[0];
		specialWait = 2;
	}

	//a teleport to a free cell within 2 of the hero, closer than he is
	private boolean approach(){
		if (rooted) return false;
		Level l = Dungeon.level;
		int hero = Dungeon.hero().pos;
		ArrayList<Integer> cells = new ArrayList<>();
		for (int p = 0; p < l.length(); p++){
			if (l.insideMap( p ) && l.passable[p] && !l.solid[p] && !l.pit[p] && Actor.findChar( p ) == null
					&& l.distance( p, hero ) <= 2 && l.distance( p, hero ) > 0 && l.distance( p, hero ) < l.distance( pos, hero ))
				cells.add( p );
		}
		if (cells.isEmpty()) return false;
		ScrollOfTeleportation.appear( this, Random.element( cells ) );
		teleportWait = BarberRules.teleportCooldown( HP, HT );
		return true;
	}

	@Override
	protected boolean act(){
		greet();
		if (!started || Dungeon.hero() == null || !Dungeon.hero().isAlive()){
			spend( TICK );
			return true;
		}
		if (paralysed > 0){
			if (warning.length > 0) warn();
			spend( TICK );
			return true;
		}
		turns++;
		speak( BarberRules.dueLines( group(), turns, HP, HT ) );
		if (teleportWait > 0) teleportWait--;
		if (specialWait > 0) specialWait--;
		if (warning.length > 0){
			if (--knifeDelay <= 0) throwKnife();
			else warn();
			spend( TICK );
			return true;
		}
		lookForHero();
		if (Dungeon.hero().invisible > 0){
			spend( TICK );
			return true;
		}
		int d = Dungeon.level.distance( pos, Dungeon.hero().pos );
		if (d > 3 && teleportWait == 0 && approach()){
			spend( TICK );
			return true;
		}
		if (specialWait == 0 && d >= 2 && d <= 9 && Random.Int( 100 ) < BarberRules.knifeChance( HP, HT ) && prepareKnife()){
			spend( TICK );
			return true;
		}
		if (specialWait == 0 && invisible == 0 && Random.Int( 100 ) < BarberRules.invisChance( HP, HT )){
			Buff.affect( this, Invisibility.class, Random.IntRange( 2, 4 ) );
			specialWait = 4;
			spend( TICK );
			return true;
		}
		if (d == 1){
			enemy = Dungeon.hero();
			Invisibility.dispel( this );
			return doAttack( enemy );
		}
		return stepToward( Dungeon.hero().pos );
	}

	@Override
	public void updateSpriteState(){
		super.updateSpriteState();
		if (started && !defeated && arena() != null) BossHealthBar.assignBoss( this );
		if (warning.length > 0) warn();
	}

	@Override
	public void die( Object cause ){
		if (defeated) return;
		greet();
		defeated = true;
		speak( BarberRules.lineCount( group() ) );
		super.die( cause );
		BarberBossLevel a = arena();
		if (a != null) a.complete();
	}

	private static final String STARTED = "barber_started", ENCOUNTER = "barber_encounter", SPOKEN = "barber_spoken",
			KNIFE = "barber_knife_delay", TELEPORT = "barber_teleport", SPECIAL = "barber_special";

	@Override
	public void storeInBundle( Bundle b ){
		super.storeInBundle( b );
		b.put( STARTED, started );
		b.put( ENCOUNTER, encounter );
		b.put( SPOKEN, spoken );
		b.put( KNIFE, knifeDelay );
		b.put( TELEPORT, teleportWait );
		b.put( SPECIAL, specialWait );
	}

	@Override
	public void restoreFromBundle( Bundle b ){
		super.restoreFromBundle( b );
		started = b.getBoolean( STARTED );
		encounter = b.getInt( ENCOUNTER );
		spoken = b.getInt( SPOKEN );
		knifeDelay = b.getInt( KNIFE );
		teleportWait = b.getInt( TELEPORT );
		specialWait = b.getInt( SPECIAL );
		if (started){
			alignment = Alignment.ENEMY;
			state = HUNTING;
			properties.remove( Property.IMMOVABLE );
		}
	}
}
