/*
 * Shattered Lab, content pack "Sprouted: loose items".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F actors/mobs/MrDestructo.java): the turret Mr Destructo, set up by throwing an active Mr Destructo. It
 * never moves. It picks a random enemy it can see and fires a death ray at it twice a turn: the ray hits every
 * creature in its line up to a wall, the hero too, for depth to depth + 12 damage, and each creature hit costs
 * the turret 5 to 10 HP. It says "Scanning..." while the hero stands near and it has no target, and drops an
 * inactive Mr Destructo when it is destroyed (the well of transmutation recharges that).
 * Port notes: neutral, as the fork's not-hostile monster: monsters do not hunt it, and tapping it attacks it as
 * in the fork. The ray is 4.0.2's death ray line (Ballistica.STOP_SOLID), as the evil eye's. Warped Pixel
 * Dungeon's port was the API template.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PurpleParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Vampiric;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class MrDestructo extends Mob {

	protected static final float SPAWN_DELAY = 0.1f;

	{
		spriteClass = ItemSprites.MrDestructo.class;

		alignment = Alignment.NEUTRAL;
		HP = HT = 100;
		defenseSkill = 3;
		EXP = 0;

		properties.add( Property.IMMOVABLE );

		immunities.add( Terror.class );
		immunities.add( ToxicGas.class );
		resistances.add( Grim.class );
		resistances.add( Vampiric.class );

		//it only scans for targets and fires: no wandering
		HUNTING = WANDERING = new Scanning();
		state = HUNTING;
	}

	//the fork's numbers, which Mr Destructo 2.0 raises
	protected int drMax() { return 5; }
	protected int accuracy() { return 20; }
	protected int rayMin() { return Dungeon.depth; }
	protected int rayMax() { return Dungeon.depth + 12; }
	protected Item inactive() { return new InactiveMrDestructo(); }

	public static MrDestructo spawnAt( int pos ) {
		return spawn( new MrDestructo(), pos );
	}

	protected static <T extends MrDestructo> T spawn( T m, int pos ) {
		m.pos = pos;
		m.state = m.HUNTING;
		GameScene.add( m, SPAWN_DELAY );
		return m;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, drMax() );
	}

	@Override
	public int attackSkill( Char target ) {
		return accuracy() + Dungeon.depth;
	}

	@Override
	public float attackDelay() {
		return 0.5f;
	}

	@Override
	protected boolean act() {
		//F act: the scan message while the hero is within 2 cells and there is no target yet
		if (enemy == null && Dungeon.hero() != null && Dungeon.hero().isAlive() && Dungeon.hero().pos != pos
				&& Dungeon.level.distance( pos, Dungeon.hero().pos ) <= 2) {
			yell( Messages.get( MrDestructo.class, "scanning" ) );
		}
		return super.act();
	}

	//F chooseEnemy: keeps its target while it lives, else a random monster it can see
	@Override
	protected Char chooseEnemy() {
		if (enemy == null || !enemy.isAlive()) {
			ArrayList<Mob> enemies = new ArrayList<>();
			for (Mob mob : Dungeon.level.mobs) {
				if (mob.alignment == Alignment.ENEMY && fieldOfView != null && fieldOfView[mob.pos]) {
					enemies.add( mob );
				}
			}
			enemy = enemies.isEmpty() ? null : Random.element( enemies );
		}
		return enemy;
	}

	private Ballistica beam;

	@Override
	protected boolean canAttack( Char enemy ) {
		Ballistica aim = new Ballistica( pos, enemy.pos, Ballistica.STOP_SOLID );
		return aim.subPath( 1, aim.dist ).contains( enemy.pos );
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		spend( attackDelay() );

		beam = new Ballistica( pos, enemy.pos, Ballistica.STOP_SOLID );
		boolean rayVisible = false;
		for (int c : beam.subPath( 0, beam.dist )) {
			if (Dungeon.level.heroFOV[c]) {
				rayVisible = true;
				break;
			}
		}

		if (rayVisible && sprite != null) {
			sprite.zap( beam.collisionPos );
			return false;
		} else {
			deathRay();
			return true;
		}
	}

	//F attack: every creature on the line, the hero too
	public void deathRay() {
		if (beam == null) return;
		Ballistica ray = beam;
		beam = null;

		for (int c : ray.subPath( 1, ray.dist )) {
			Char ch = Actor.findChar( c );
			if (ch == null || ch == this) continue;

			if (hit( this, ch, true )) {
				ch.damage( Random.NormalIntRange( rayMin(), rayMax() ), this );
				yell( Messages.get( this, "zap" ) );
				damage( Random.NormalIntRange( 5, 10 ), this );

				if (Dungeon.level.heroFOV[c] && ch.sprite != null) {
					ch.sprite.flash();
					CellEmitter.center( c ).burst( PurpleParticle.BURST, Random.IntRange( 1, 2 ) );
				}

				if (!ch.isAlive() && Party.isHero(ch)) {
					Dungeon.fail( this );
					GLog.n( Messages.get( this, "deathray_kill" ) );
				}
			} else if (ch.sprite != null) {
				ch.sprite.showStatus( CharSprite.NEUTRAL, ch.defenseVerb() );
			}
		}
	}

	//F Hero.handle: a monster that is no NPC is attacked when tapped
	@Override
	public boolean heroShouldInteract() {
		return false;
	}

	@Override
	public void beckon( int cell ) {
	}

	@Override
	public float spawningWeight() {
		return 0;
	}

	@Override
	public void die( Object cause ) {
		yell( Messages.get( MrDestructo.class, "shutdown" ) );
		Dungeon.level.drop( inactive(), pos ).sprite.drop();
		super.die( cause );
	}

	//fires at targets in sight and never walks
	private class Scanning implements AiState {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			enemySeen = enemyInFOV;
			if (enemy != null && enemyInFOV && canAttack( enemy )) {
				return doAttack( enemy );
			}
			spend( TICK );
			return true;
		}
	}
}
