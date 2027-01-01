/*
 * Shattered Lab, content pack "Warped: the Rat King's court".
 * ThreadRipper: a rat merged with a ripper demon, from Warped Pixel Dungeon (GabriWar, GPLv3), which took it from Rat King Adventure (Trashbox Bobylev, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.court;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class ThreadRipper extends Mob {

	{
		spriteClass = ThreadRipperSprite.class;

		HP = HT = (int) (8 * modifier());
		defenseSkill = (int) (5 * modifier());
		viewDistance = Light.DISTANCE;

		EXP = (int) (3 * modifier()); //for corrupting
		maxLvl = -1;

		HUNTING = new Hunting();

		//the fork rolls the item when the monster is made; createLoot does it when the item falls
		loot = Generator.Category.STONE;
		lootChance = 1f;

		properties.add( Property.DEMONIC );
		properties.add( Property.UNDEAD );
		if (Dungeon.isChallenged( Challenges.NO_HERBALISM )) {
			immunities.add( GodSlayerFire.class );
		}
	}

	private int lastEnemyPos = -1;
	private int leapPos = -1;
	private float leapCooldown = 0;

	public static double modifier() {
		return Math.max( 1, Dungeon.scalingDepth() / 5d );
	}

	@Override
	public Item createLoot() {
		return Generator.random();
	}

	@Override
	public float spawningWeight() {
		return 0;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( (int) modifier(), (int) (4 * modifier()) );
	}

	@Override
	public int attackSkill( Char target ) {
		return (int) (8 * modifier());
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 1, 3 );
	}

	@Override
	public void damage( int dmg, Object src ) {
		super.damage( dmg, src );

		//a wounded one calls another out of the dark. With Swarm Intelligence every monster counts against the
		//limit, as in the fork; without it the fork has no limit at all, here the threadrippers count themselves
		int count = 0;
		boolean swarm = Dungeon.isChallenged( Challenges.SWARM_INTELLIGENCE );
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (mob.alignment == alignment && (swarm || mob instanceof ThreadRipper)) count++;
		}
		if (count >= modifier()) return;

		Hero hero = Party.nearestOrFirst( pos );
		if (hero == null || !hero.isAlive()) return;
		ThreadRipper next = new ThreadRipper();
		next.pos = Dungeon.level.randomRespawnCell( next );
		if (next.pos == -1) return;
		PathFinder.buildDistanceMap( hero.pos, BArray.or( Dungeon.level.passable, Dungeon.level.avoid, null ) );
		if (PathFinder.distance[next.pos] < 12) return;
		next.state = next.WANDERING;
		GameScene.add( next );
		if (Statistics.amuletObtained) next.beckon( hero.pos );
		if (!next.buffs( ChampionEnemy.class ).isEmpty()) GLog.w( Messages.get( ChampionEnemy.class, "warn" ) );
	}

	@Override
	protected boolean act() {
		AiState lastState = state;
		boolean result = super.act();
		if (paralysed <= 0) leapCooldown--;

		//if state changed from wandering to hunting, we haven't acted yet, don't update.
		if (!(lastState == WANDERING && state == HUNTING)) {
			Char seen = enemy != null ? enemy : Party.nearestOrFirst( pos );
			if (seen != null) lastEnemyPos = seen.pos;
		}
		return result;
	}

	@Override
	protected void spend( float time ) {
		super.spend( time / (Dungeon.isChallenged( Challenges.STRONGER_BOSSES ) ? 2 : 1) );
	}

	@Override
	public void move( int step, boolean travelling ) {
		super.move( step, travelling );
		if (Dungeon.level.flamable[step] && Dungeon.isChallenged( Challenges.NO_HERBALISM )) {
			GameScene.add( Blob.seed( step, 2, GodSlayerFire.class ) );
		}
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		if (Random.Int( 3 ) == 0 && Dungeon.isChallenged( Challenges.NO_SCROLLS )) {
			Buff.affect( enemy, PowerfulDegrade.class, 7f );
		}
		if (Random.Int( 2 ) == 0 && Dungeon.isChallenged( Challenges.NO_ARMOR )) {
			Buff.affect( enemy, Vulnerable.class, 10f );
		}
		return super.attackProc( enemy, damage );
	}

	private void bite( Char victim ) {
		Buff.affect( victim, Bleeding.class ).set( 0.75f * damageRoll() );
		if (Dungeon.isChallenged( Challenges.NO_FOOD ) && victim instanceof Hero && victim.buff( Hunger.class ) != null) {
			victim.buff( Hunger.class ).affectHunger( -100 );
		}
		if (Dungeon.isChallenged( Challenges.NO_HEALING )) {
			int heal = Math.min( damageRoll(), HT - HP );
			if (heal > 0 && isAlive()) {
				HP += heal;
				sprite.emitter().start( Speck.factory( Speck.HEALING ), 0.4f, 1 );
				sprite.showStatus( CharSprite.POSITIVE, Integer.toString( heal ) );
			}
		}
		victim.sprite.flash();
		Sample.INSTANCE.play( Assets.Sounds.HIT );
	}

	private static final String LAST_ENEMY_POS = "last_enemy_pos";
	private static final String LEAP_POS = "leap_pos";
	private static final String LEAP_CD = "leap_cd";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LAST_ENEMY_POS, lastEnemyPos );
		bundle.put( LEAP_POS, leapPos );
		bundle.put( LEAP_CD, leapCooldown );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		lastEnemyPos = bundle.getInt( LAST_ENEMY_POS );
		leapPos = bundle.getInt( LEAP_POS );
		leapCooldown = bundle.getFloat( LEAP_CD );
	}

	public class Hunting extends Mob.Hunting {

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {

			if (leapPos != -1) return leap();

			enemySeen = enemyInFOV;
			if (enemyInFOV && !isCharmedBy( enemy ) && canAttack( enemy )) {
				return doAttack( enemy );
			}

			if (enemyInFOV) {
				target = enemy.pos;
			} else if (enemy == null) {
				state = WANDERING;
				target = Dungeon.level.randomDestination( ThreadRipper.this );
				return true;
			}

			if (leapCooldown <= 0 && enemyInFOV && !rooted
					&& Dungeon.level.distance( pos, enemy.pos ) >= 3 - (Dungeon.isChallenged( Challenges.DARKNESS ) ? 4 : 0)) {

				//leads a moving target by a cell
				int targetPos = enemy.pos;
				if (lastEnemyPos != enemy.pos) {
					int closest = 0;
					for (int i = 1; i < PathFinder.CIRCLE8.length; i++) {
						if (Dungeon.level.trueDistance( lastEnemyPos, enemy.pos + PathFinder.CIRCLE8[i] )
								< Dungeon.level.trueDistance( lastEnemyPos, enemy.pos + PathFinder.CIRCLE8[closest] )) {
							closest = i;
						}
					}
					targetPos = enemy.pos + PathFinder.CIRCLE8[(closest+4) % 8];
				}

				Ballistica b = new Ballistica( pos, targetPos, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID );
				//try aiming directly at the target if aiming near it doesn't work
				if (b.collisionPos != targetPos && targetPos != enemy.pos) {
					targetPos = enemy.pos;
					b = new Ballistica( pos, targetPos, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID );
				}
				if (b.collisionPos == targetPos) {
					leapPos = targetPos;
					//don't want to overly punish players with slow move or attack speed
					spend( GameMath.gate( TICK, enemy.cooldown(), 3*TICK ) );
					if (Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[leapPos]) {
						GLog.w( Messages.get( ThreadRipper.this, "leap" ) );
						TargetedCell mark = new TargetedCell();
						mark.reset( leapPos, Actor.now() + 1.5f );
						mark.hardlight( 0xFF0000 );
						sprite.parent.addToBack( mark );
						((ThreadRipperSprite) sprite).leapPrep( leapPos );
						Party.interruptAll();
					}
					return true;
				}
			}

			int oldPos = pos;
			if (target != -1 && getCloser( target )) {
				spend( 1 / speed() );
				return moveSprite( oldPos, pos );
			}
			spend( TICK );
			if (!enemyInFOV) {
				sprite.showLost();
				state = WANDERING;
				target = Dungeon.level.randomDestination( ThreadRipper.this );
			}
			return true;
		}

		private boolean leap() {
			leapCooldown = Random.NormalIntRange( 2, 4 );
			Ballistica b = new Ballistica( pos, leapPos, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID );

			//check if leap pos is not obstructed by terrain
			if (rooted || b.collisionPos != leapPos) {
				leapPos = -1;
				return true;
			}

			final Char victim = Actor.findChar( leapPos );
			final int endPos;

			//ensure there is somewhere to land after leaping
			if (victim != null) {
				int bounce = -1;
				for (int i : PathFinder.NEIGHBOURS8) {
					if ((bounce == -1 || Dungeon.level.trueDistance( pos, leapPos+i ) < Dungeon.level.trueDistance( pos, bounce ))
							&& Actor.findChar( leapPos+i ) == null && Dungeon.level.passable[leapPos+i]) {
						bounce = leapPos+i;
					}
				}
				if (bounce == -1) {
					leapPos = -1;
					return true;
				}
				endPos = bounce;
			} else {
				endPos = leapPos;
			}

			sprite.visible = Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[leapPos] || Dungeon.level.heroFOV[endPos];
			sprite.jump( pos, leapPos, () -> {
				if (victim != null && alignment != victim.alignment) bite( victim );
				if (endPos != leapPos) {
					Actor.addDelayed( new Pushing( ThreadRipper.this, leapPos, endPos ), -1 );
				}
				pos = endPos;
				leapPos = -1;
				sprite.idle();
				Dungeon.level.occupyCell( ThreadRipper.this );
				next();
			} );
			return false;
		}
	}
}
