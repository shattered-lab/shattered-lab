/*
 * Shattered Lab, content pack "Antiworld: Rat City".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Multirat: the boss of Rat City floor 10, the Rat King's other face. 150 HP, takes 35% less damage, can't be
 * pushed. In its arena it seals the floor when it notices the hero, then uses one skill every few turns in a
 * fixed rotation, skipping the ones it can't use: vanish (invisible for 3 turns), a magic bolt (3-6), a bow
 * shot that bounces once off a wall, a telegraphed leap onto the hero's cell (8-12), and a rat swarm (3 to 5
 * rats, at most 8 at once). Killed, it drops the Rat Dream and opens the ways on.
 * Away from its arena (summoned from the bestiary) it never starts the fight: it only bites, as in the fork.
 * Changes from the fork: the hard and Ragnarok difficulty branches are cut (stronger swarms, echoes, the
 * death swarm); the nuclear wand's full damage names our antiworld_items class.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Albino;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items.NuclearWand;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Multirat extends Mob {

	public static final int HEALTH = 150, SUMMON_CAP = 8, SKILLS = 5, REDUCTION = 35;

	//the skills in rotation order
	public static final int VANISH = 0, MAGIC = 1, BOW = 2, LEAP = 3, SUMMON = 4;

	private int actionIndex, cooldown = 2, leapTarget = -1;
	private boolean started, defeated;

	{
		spriteClass = RatCitySprites.Multirat.class;

		HP = HT = HEALTH;
		defenseSkill = 13;
		EXP = 20;
		maxLvl = 20;

		properties.add( Property.BOSS );
		properties.add( Property.IMMOVABLE );
	}

	@Override
	public int damageRoll(){
		return Random.NormalIntRange( 5, 10 );
	}

	@Override
	public int attackSkill( Char target ){
		return 18;
	}

	@Override
	public int drRoll(){
		return super.drRoll() + Random.NormalIntRange( 3, 6 );
	}

	//the fork's boss damage reduction: 35% off, at least 1
	public static int reduced( int dmg ){
		return dmg <= 0 ? dmg : Math.max( 1, Math.round( dmg * (100 - REDUCTION) / 100f ) );
	}

	@Override
	public void notice(){
		super.notice();
		startFight();
	}

	private void startFight(){
		if (!started && Dungeon.level instanceof RatCityBossLevel){
			started = true;
			BossHealthBar.assignBoss( this );
			Dungeon.level.seal();
			yell( Messages.get( this, "notice" ) );
		}
	}

	public boolean started(){
		return started;
	}

	public int nextSkill(){
		return actionIndex % SKILLS;
	}

	public int skillCooldown(){
		return cooldown;
	}

	public int leapTarget(){
		return leapTarget;
	}

	@Override
	public void damage( int dmg, Object src ){
		if (defeated) return;
		startFight();
		int before = HP;
		super.damage( src instanceof NuclearWand ? dmg : reduced( dmg ), src );
		LockedFloor lock = Dungeon.hero().buff( LockedFloor.class );
		if (lock != null) LockedFloor.addTimeToAll( Math.max( 0, before - HP ) * 1.5f );
	}

	private boolean valid( int p ){
		return Dungeon.level.insideMap( p ) && Dungeon.level.passable[p] && !Dungeon.level.pit[p] && !Dungeon.level.solid[p];
	}

	private boolean line( Char target ){
		return new Ballistica( pos, target.pos, Ballistica.MAGIC_BOLT ).collisionPos == target.pos;
	}

	private RatCitySprites.Multirat art(){
		return sprite instanceof RatCitySprites.Multirat ? (RatCitySprites.Multirat) sprite : null;
	}

	//plays the skill's frames, then applies it; false while the animation runs (it calls next() itself)
	private boolean animate( String type, int target, final Runnable effect ){
		if (art() != null && sprite.visible){
			art().special( type, target, () -> {
				effect.run();
				next();
			} );
			return false;
		}
		effect.run();
		return true;
	}

	@Override
	protected boolean act(){
		if (paralysed > 0){
			if (leapTarget >= 0) GameScene.targetedCell( leapTarget, 2f );
			return super.act();
		}
		if (leapTarget >= 0) return resolveLeap();
		if (started && Dungeon.hero().isAlive() && state == HUNTING){
			if (invisible > 0){
				spend( TICK );
				return true;
			}
			if (cooldown > 0) cooldown--;
			else if (Dungeon.hero().invisible <= 0){
				//the rotation goes on past a skill it can't use now; no random repeats
				for (int i = 0; i < SKILLS; i++){
					int action = actionIndex++ % SKILLS;
					switch (action){
						case VANISH:
							cooldown = 2;
							return animate( "vanish", pos, () -> {
								Buff.affect( this, Invisibility.class, 3f );
								spend( TICK );
							} );
						case MAGIC:
							if (line( Dungeon.hero() )){
								cooldown = 2;
								return magic( Dungeon.hero() );
							}
							break;
						case BOW: {
							RicochetPath.Shot shot = RicochetPath.find( Dungeon.level.width(), Dungeon.level.height(),
									Dungeon.level.solid, pos, Dungeon.hero().pos );
							if (shot != null){
								cooldown = 2;
								return bow( shot );
							}
							break;
						}
						case LEAP: {
							int p = Dungeon.hero().pos;
							if (valid( p ) && p != pos){
								cooldown = 2;
								return warnLeap( p );
							}
							break;
						}
						case SUMMON:
							if (minions() < SUMMON_CAP){
								cooldown = 3;
								return animate( "summon", Dungeon.hero().pos, () -> {
									summon();
									spend( TICK );
								} );
							}
							break;
					}
				}
			}
		}
		return super.act();
	}

	private boolean magic( final Char target ){
		return animate( "magic", target.pos, () -> {
			if (sprite != null && sprite.visible) MagicMissile.boltFromChar( sprite.parent, MagicMissile.MAGIC_MISSILE, sprite, target.pos, null );
			if (target.isAlive() && line( target ) && hit( this, target, true )){
				hurt( target, Random.NormalIntRange( 3, 6 ), new RatMage.MagicBolt() );
			}
			spend( TICK );
		} );
	}

	public static class Arrow extends Item {
		{
			image = ItemSpriteSheet.SPIRIT_ARROW;
		}
	}

	private boolean bow( final RicochetPath.Shot shot ){
		return animate( "bow", shot.cells[0], () -> {
			int bounce = shot.cells[shot.bounce], impact = shot.cells[shot.cells.length - 1];
			Char victim = null;
			int impactIndex = shot.cells.length - 1;
			for (int i = 0; i < shot.cells.length; i++){
				int p = shot.cells[i];
				if (Dungeon.level.solid[p]){
					impactIndex = i;
					impact = p;
					break;
				}
				Char ch = Actor.findChar( p );
				if (ch != null && ch != this){
					victim = ch;
					impactIndex = i;
					impact = p;
					break;
				}
			}
			if (sprite != null && sprite.visible && sprite.parent != null){
				final int end = impact;
				if (impactIndex <= shot.bounce){
					((MissileSprite) sprite.parent.recycle( MissileSprite.class )).reset( sprite, end, new Arrow(), () -> {} );
				} else {
					((MissileSprite) sprite.parent.recycle( MissileSprite.class )).reset( sprite, bounce, new Arrow(), () -> {
						if (sprite.parent != null){
							((MissileSprite) sprite.parent.recycle( MissileSprite.class )).reset( bounce, end, new Arrow(), () -> {} );
						}
					} );
				}
			}
			if (victim != null) attack( victim, 0.7f, 0f, 1f );
			spend( TICK );
		} );
	}

	//the leap strikes the marked cell after at least one turn of the hero (one slow action counts as one)
	public static float warningTime( float heroCooldown ){
		return Math.max( 1f, heroCooldown ) + .01f;
	}

	private boolean warnLeap( final int p ){
		leapTarget = p;
		final float delay = warningTime( Party.cooldown() );
		GameScene.targetedCell( p, delay );
		GLog.w( Messages.get( this, "leap_warn" ) );
		Party.interruptAll();
		return animate( "prepare", p, () -> spendConstant( delay ) );
	}

	private boolean resolveLeap(){
		int p = leapTarget;
		leapTarget = -1;
		synchronized (TargetedCell.cells){
			TargetedCell marker = TargetedCell.cells.get( p );
			if (marker != null) marker.time = Actor.now() - 1;
		}
		if (!valid( p )){
			spend( TICK );
			return true;
		}
		Char victim = Actor.findChar( p );
		if (victim != null && victim != this) hurt( victim, Random.NormalIntRange( 8, 12 ), this );
		//never on a living creature's cell: the nearest free neighbour instead
		if (Actor.findChar( p ) != null && Actor.findChar( p ) != this){
			int alt = -1;
			for (int d : PathFinder.NEIGHBOURS8){
				if (valid( p + d ) && Actor.findChar( p + d ) == null){
					alt = p + d;
					break;
				}
			}
			p = alt;
		}
		if (p < 0 || p == pos){
			spend( TICK );
			return true;
		}
		final int dest = p, from = pos;
		if (art() != null && (sprite.visible || Dungeon.level.heroFOV[dest])){
			art().leap( from, dest, () -> {
				move( dest, false );
				sprite.place( dest );
				art().special( "land", dest, () -> {
					spend( TICK );
					next();
				} );
			} );
			return false;
		}
		move( dest, false );
		if (sprite != null) sprite.place( dest );
		spend( TICK );
		return true;
	}

	private void hurt( Char target, int dmg, Object src ){
		target.damage( dmg, src );
		if (Party.isHero(target) && !target.isAlive()) Dungeon.fail( this );
	}

	public static boolean isMinion( Mob m ){
		return m instanceof SwarmRat || m instanceof SwarmAlbino || m instanceof SwarmMage || m instanceof SwarmArcher;
	}

	public static int minions(){
		int n = 0;
		for (Mob m : Dungeon.level.mobs) if (isMinion( m )) n++;
		return n;
	}

	private void summon(){
		ArrayList<Integer> cells = new ArrayList<>();
		for (int p = 0; p < Dungeon.level.length(); p++){
			if (valid( p ) && Dungeon.level.distance( pos, p ) <= 5 && Actor.findChar( p ) == null && Dungeon.level.getTransition( p ) == null) cells.add( p );
		}
		Random.shuffle( cells );
		int n = Math.min( Math.min( cells.size(), SUMMON_CAP - minions() ), Random.IntRange( 3, 5 ) );
		for (int i = 0; i < n; i++){
			Rat m = Random.Int( 5 ) == 0 ? new SwarmAlbino() : new SwarmRat();
			m.pos = cells.get( i );
			m.state = m.HUNTING;
			GameScene.add( m );
		}
	}

	//the swarm: no experience, no loot. The mage and archer forms come only in the fork's hard mode.
	public static class SwarmRat extends Rat {
		{
			EXP = 0;
			loot = null;
			lootChance = 0;
			properties.add( Property.BOSS_MINION );
		}
	}

	public static class SwarmAlbino extends Albino {
		{
			EXP = 0;
			loot = null;
			lootChance = 0;
			properties.add( Property.BOSS_MINION );
		}
	}

	public static class SwarmMage extends RatMage {
		{
			EXP = 0;
			loot = null;
			lootChance = 0;
			properties.add( Property.BOSS_MINION );
		}
	}

	public static class SwarmArcher extends RatArcher {
		{
			EXP = 0;
			loot = null;
			lootChance = 0;
			properties.add( Property.BOSS_MINION );
		}
	}

	@Override
	public void die( Object cause ){
		if (defeated) return;
		defeated = true;
		super.die( cause );
		if (!(Dungeon.level instanceof RatCityBossLevel)) return;
		((RatCityBossLevel) Dungeon.level).bossDefeated();
		GameScene.bossSlain();
		for (int i = Party.copies( h -> h.subClass == HeroSubClass.NONE ); i > 0; i--) Dungeon.level.drop( new RatDream(), pos ).sprite.drop();
		for (Mob m : new ArrayList<>( Dungeon.level.mobs )) if (isMinion( m )) m.die( cause );
	}

	@Override
	public void updateSpriteState(){
		super.updateSpriteState();
		if (started && !defeated) BossHealthBar.assignBoss( this );
		if (leapTarget >= 0) GameScene.targetedCell( leapTarget, Math.max( 1f, cooldown() ) );
	}

	private static final String SKILL_INDEX = "skill_index";
	private static final String SKILL_CD = "skill_cd";
	private static final String JUMP_CELL = "jump_cell";
	private static final String STARTED = "started";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( SKILL_INDEX, actionIndex );
		bundle.put( SKILL_CD, cooldown );
		bundle.put( JUMP_CELL, leapTarget );
		bundle.put( STARTED, started );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		actionIndex = bundle.getInt( SKILL_INDEX );
		cooldown = bundle.getInt( SKILL_CD );
		leapTarget = bundle.contains( JUMP_CELL ) ? bundle.getInt( JUMP_CELL ) : -1;
		started = bundle.getBoolean( STARTED );
	}
}
