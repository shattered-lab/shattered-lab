/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F actors/mobs/OrbOfZotMob.java): the Orb of Zot come to life, an ally turret. It never moves; it picks a
 * monster it sees and fires a death ray at it four times a turn along a line that stops only at walls. The
 * ray hits every creature on the line, the hero too, for 100 to 300, and each hit costs the orb 10 to 20 of
 * its 500 HP. It says "Scanning..." while the hero is near and it has no target. Broken, it leaves the Orb of
 * Zot behind.
 * Port note: the fork's move() did nothing; here it is immovable and never tries to walk.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PurpleParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Vampiric;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class OrbOfZotMob extends Mob {

	private static final float SPAWN_DELAY = 0.1f;

	{
		spriteClass = BossSprites.OrbOfZot.class;

		alignment = Alignment.ALLY;
		state = HUNTING;

		HP = HT = 500;
		defenseSkill = 35;

		properties.add( Property.IMMOVABLE );

		resistances.add( Grim.class );
		resistances.add( Vampiric.class );
		immunities.add( Terror.class );
		immunities.add( ToxicGas.class );
	}

	private Ballistica beam;

	public static OrbOfZotMob spawnAt( int pos ) {
		OrbOfZotMob orb = new OrbOfZotMob();
		orb.pos = pos;
		orb.state = orb.HUNTING;
		GameScene.add( orb, SPAWN_DELAY );
		return orb;
	}

	@Override
	protected boolean act() {
		Char hero = Dungeon.hero();
		if (hero != null && hero.isAlive() && enemy == null && Dungeon.level.distance( pos, hero.pos ) <= 2) {
			yell( Messages.get( this, "scanning" ) );
		}
		return super.act();
	}

	//a monster it sees, kept until it dies
	@Override
	protected Char chooseEnemy() {
		if (enemy == null || !enemy.isAlive() || !Dungeon.level.mobs.contains( enemy )) {
			ArrayList<Mob> enemies = new ArrayList<>();
			for (Mob mob : Dungeon.level.mobs) {
				if (mob.alignment == Alignment.ENEMY && mob.isAlive() && fieldOfView != null && fieldOfView[mob.pos]) {
					enemies.add( mob );
				}
			}
			enemy = enemies.isEmpty() ? null : Random.element( enemies );
		}
		return enemy;
	}

	@Override
	protected boolean getCloser( int target ) {
		return false;
	}

	@Override
	protected boolean getFurther( int target ) {
		return false;
	}

	//the ray reaches its target along a line that only walls stop
	@Override
	protected boolean canAttack( Char enemy ) {
		Ballistica b = new Ballistica( pos, enemy.pos, Ballistica.STOP_SOLID );
		for (int c : b.subPath( 1, b.dist )) {
			if (c == enemy.pos) return true;
		}
		return false;
	}

	@Override
	public int attackSkill( Char target ) {
		return 70 + Dungeon.depth;
	}

	@Override
	public float attackDelay() {
		return 0.25f;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 55 );
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		beam = new Ballistica( pos, enemy.pos, Ballistica.STOP_SOLID );

		boolean visible = false;
		for (int c : beam.subPath( 0, beam.dist )) {
			if (Dungeon.level.heroFOV[c]) {
				visible = true;
				break;
			}
		}

		if (visible && sprite != null) {
			sprite.attack( beam.collisionPos );
			return false;
		}
		ray();
		spend( attackDelay() );
		return true;
	}

	@Override
	public void onAttackComplete() {
		ray();
		spend( attackDelay() );
		next();
	}

	//every creature on the line is hit, the hero too
	public void ray() {
		if (beam == null) return;
		for (int c : beam.subPath( 1, beam.dist )) {
			if (!isAlive()) break;
			Char ch = Actor.findChar( c );
			if (ch == null || ch == this) continue;

			if (hit( this, ch, true )) {
				ch.damage( Random.NormalIntRange( 100, 300 ), this );
				yell( Messages.get( this, "zot" ) );
				damage( Random.NormalIntRange( 10, 20 ), this );

				if (Dungeon.level.heroFOV[c] && ch.sprite != null) {
					ch.sprite.flash();
					CellEmitter.center( c ).burst( PurpleParticle.BURST, Random.IntRange( 1, 2 ) );
				}

				if (Party.isHero(ch) && !ch.isAlive()) {
					Dungeon.fail( this );
					GLog.n( Messages.get( this, "ray_kill" ) );
				}
			} else if (ch.sprite != null) {
				ch.sprite.showStatus( CharSprite.NEUTRAL, ch.defenseVerb() );
			}
		}
		beam = null;
	}

	@Override
	public void beckon( int cell ) {
	}

	@Override
	public void die( Object cause ) {
		yell( Messages.get( this, "die" ) );
		Heap heap = Dungeon.level.drop( new OrbOfZot(), pos );
		if (heap.sprite != null) heap.sprite.drop();
		super.die( cause );
	}
}
