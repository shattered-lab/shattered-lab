/*
 * Shattered Lab, content pack "Warped: monsters I".
 * BrokenRobot: from Warped Pixel Dungeon (GabriWar, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PurpleParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Vampiric;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

//A malfunctioning machine: a slow piercing beam, and now and then it blows itself up
public class BrokenRobot extends Mob {

	{
		spriteClass = MobsASprites.BrokenRobotSprite.class;

		HP = HT = 75 + (Dungeon.depth * Random.NormalIntRange( 1, 2 ));
		defenseSkill = 20;
		viewDistance = 4;

		EXP = 13;
		maxLvl = 20;

		loot = ScrollOfRecharging.class;
		lootChance = 0.5f;

		state = HUNTING;

		properties.add( Property.INORGANIC );

		immunities.add( Terror.class );
		immunities.add( ToxicGas.class );
		resistances.add( Grim.class );
		resistances.add( Vampiric.class );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 10, 20 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 20;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 5 );
	}

	@Override
	public float attackDelay() {
		return 3f;
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return new Ballistica( pos, enemy.pos, Ballistica.STOP_SOLID ).path.contains( enemy.pos );
	}

	private Ballistica ray;

	@Override
	protected boolean doAttack( Char enemy ) {
		spend( attackDelay() );
		ray = new Ballistica( pos, enemy.pos, Ballistica.STOP_SOLID );

		boolean rayVisible = false;
		for (int cell : ray.path) {
			if (Dungeon.level.heroFOV[cell]) {
				rayVisible = true;
				break;
			}
		}
		if (rayVisible && sprite != null) {
			//damage is dealt once the sprite's attack animation lands
			sprite.attack( ray.collisionPos );
			return false;
		} else {
			fireRay();
			return true;
		}
	}

	//a piercing beam: hits everything along the ray
	private void fireRay() {
		if (ray == null) return;
		for (int i = 1; i < ray.path.size(); i++) {
			int cell = ray.path.get( i );
			Char ch = Actor.findChar( cell );
			if (ch == null || ch == this) continue;
			if (hit( this, ch, true )) {
				ch.damage( Random.NormalIntRange( 10, 12 ), this );
				if (Dungeon.level.heroFOV[cell]) {
					ch.sprite.flash();
					CellEmitter.center( cell ).burst( PurpleParticle.BURST, Random.IntRange( 1, 2 ) );
				}
				if (Party.isHero(ch) && !ch.isAlive()) {
					Dungeon.fail( this );
				}
			} else if (ch.sprite != null) {
				ch.sprite.showStatus( CharSprite.NEUTRAL, ch.defenseVerb() );
			}
		}
		ray = null;
	}

	@Override
	public void onAttackComplete() {
		fireRay();
		Invisibility.dispel( this );
		next();
	}

	@Override
	protected boolean act() {
		if (enemySeen && Random.Int( 50 ) == 0) {
			GLog.n( Messages.get( this, "malfunction" ) );
			explode( pos );
			if (!isAlive()) return true;
		}
		return super.act();
	}

	public void explode( int cell ) {
		SpatialSound.play( Assets.Sounds.BLAST, cell );
		if (Dungeon.level.heroFOV[cell]) {
			CellEmitter.center( cell ).burst( BlastParticle.FACTORY, 30 );
		}

		boolean terrainAffected = false;
		for (int n : PathFinder.NEIGHBOURS9) {
			int c = cell + n;
			if (c < 0 || c >= Dungeon.level.length()) continue;
			if (Dungeon.level.heroFOV[c]) {
				CellEmitter.get( c ).burst( SmokeParticle.FACTORY, 4 );
			}
			if (Dungeon.level.flamable[c]) {
				Dungeon.level.destroy( c );
				GameScene.updateMap( c );
				terrainAffected = true;
			}
			Heap heap = Dungeon.level.heaps.get( c );
			if (heap != null) heap.explode();

			Char ch = Actor.findChar( c );
			if (ch != null) {
				int minDamage = c == cell ? Dungeon.depth + 5 : 1;
				int maxDamage = 10 + Dungeon.depth * 2;
				int dmg = Random.NormalIntRange( minDamage, maxDamage ) - ch.drRoll();
				if (dmg > 0) ch.damage( dmg, this );
				if (Party.isHero(ch) && !ch.isAlive()) Dungeon.fail( this );
			}
		}
		if (terrainAffected) Dungeon.observe();
	}
}
