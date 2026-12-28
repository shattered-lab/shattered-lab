/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F actors/mobs/ShadowYog.java): Shadow Yog-Dzewa, ten of them in its den (InfestBossLevel). HP 50 per hero
 * level, fast, hits 45 to 125; its armour grows with the number of monsters on the level. Each hit it takes
 * re-arms up to four used traps in sight as hidden summoning traps; below an eighth of its health it may vanish
 * to another spot, with spectral rats around it while the level has fewer than twice the hero's level of
 * monsters. The last one to die drops the Orb of Zot and takes the den's grey onis, spectral rats, rats and
 * evil eyes with it.
 * Port notes:
 * - the fork's trap search and its teleport could loop for ever or summon rats at no cell; both try a bounded
 *   number of times here, and rats only come where it lands;
 * - the fork's yell came at every notice; here once, as 4.0.2 bosses do;
 * - boss and demon, as Warped's port has it.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Eye;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a.GreyOni;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b.SpectralRat;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPsionicBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.SummoningTrap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class ShadowYog extends Mob {

	{
		spriteClass = BossSprites.ShadowYog.class;

		HP = HT = 50 * (Dungeon.hero() != null ? Dungeon.hero().lvl : 1);

		baseSpeed = 2f;
		defenseSkill = 32;

		EXP = 100;

		state = PASSIVE;

		properties.add( Property.BOSS );
		properties.add( Property.DEMONIC );

		immunities.add( Grim.class );
		immunities.add( Terror.class );
		immunities.add( Amok.class );
		immunities.add( Charm.class );
		immunities.add( Sleep.class );
		immunities.add( MagicalSleep.class );
		immunities.add( Burning.class );
		immunities.add( ToxicGas.class );
		immunities.add( ScrollOfPsionicBlast.class );
		immunities.add( Vertigo.class );
	}

	private boolean yelled = false;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 45, 125 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 50;
	}

	//the fork's dr(): the number of monsters on the level
	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, Dungeon.level.mobs.size() );
	}

	@Override
	public void damage( int dmg, Object src ) {

		Level level = Dungeon.level;

		//four tries at a cell in sight: a used trap there is armed again, hidden, as a summoning trap
		for (int i = 0; i < 4; i++) {
			int cell = -1;
			for (int tries = 0; tries < 100; tries++) {
				int c = Random.Int( level.length() );
				if (level.heroFOV[c] && level.passable[c]) {
					cell = c;
					break;
				}
			}
			if (cell != -1 && level.map[cell] == Terrain.INACTIVE_TRAP) {
				level.setTrap( new SummoningTrap().hide(), cell );
				Level.set( cell, Terrain.SECRET_TRAP );
				GameScene.updateMap( cell );
			}
		}

		if (HP < HT / 8 && Random.Float() < 0.5f) {
			int newPos = -1;
			for (int tries = 0; tries < 200; tries++) {
				int c = Random.Int( level.length() );
				if (level.passable[c] && !level.solid[c] && !level.pit[c] && !level.heroFOV[c]
						&& Actor.findChar( c ) == null) {
					newPos = c;
					break;
				}
			}
			if (newPos != -1) {
				if (level.heroFOV[pos]) {
					CellEmitter.get( pos ).start( Speck.factory( Speck.LIGHT ), 0.2f, 3 );
				}
				if (sprite != null) {
					ScrollOfTeleportation.appear( this, newPos );
				} else {
					pos = newPos;
				}
				GLog.n( Messages.get( ShadowYog.class, "vanishes" ) );
				if (Dungeon.hero() != null && level.mobs.size() < Dungeon.hero().lvl * 2) {
					ratsAround( newPos );
				}
			}
		}

		super.damage( dmg, src );
	}

	//the fork's SpectralRat.spawnAroundChance: each free side cell, 3 times in 4
	private static void ratsAround( int cell ) {
		for (int n : PathFinder.NEIGHBOURS4) {
			int c = cell + n;
			if (Dungeon.level.passable[c] && Actor.findChar( c ) == null && Random.Float() < 0.75f) {
				SpectralRat rat = new SpectralRat();
				rat.pos = c;
				rat.state = rat.HUNTING;
				GameScene.add( rat, 1f );
			}
		}
	}

	@Override
	public void beckon( int cell ) {
	}

	@Override
	public void notice() {
		super.notice();
		if (!yelled) {
			yelled = true;
			yell( Messages.get( this, "notice" ) );
		}
	}

	@Override
	public void die( Object cause ) {
		super.die( cause );

		for (Mob mob : Dungeon.level.mobs) {
			if (mob instanceof ShadowYog && mob.isAlive()) return;
		}

		//the last of them
		GameScene.bossSlain();
		Heap heap = Dungeon.level.drop( new OrbOfZot(), pos );
		if (heap.sprite != null) heap.sprite.drop();

		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (mob instanceof Rat || mob instanceof GreyOni || mob instanceof SpectralRat || mob instanceof Eye) {
				mob.die( cause );
			}
		}

		yell( Messages.get( this, "die" ) );
		InfestBossLevel.yogsSlain();
	}

	private static final String YELLED = "yelled";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( YELLED, yelled );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		yelled = bundle.getBoolean( YELLED );
	}
}
