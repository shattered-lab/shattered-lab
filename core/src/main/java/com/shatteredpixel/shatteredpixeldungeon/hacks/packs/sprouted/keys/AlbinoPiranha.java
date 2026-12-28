/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F actors/mobs/AlbinoPiranha): the blind fish of the Fishing level. A giant piranha with the numbers of the
 * fork's depth 29 (d = 29 below, whatever floor it is on): it swims only in water, dies on land, and feels
 * prey only through the water, so an enemy on dry land or in the air is not there for it, while being
 * invisible does not help in the water: the fish takes the hero's invisibility away. It drops monster meat
 * (10%) and sometimes a mushroom, more often the more albinos were killed (1 in 105 - k, k up to 100).
 * Port notes:
 * - the fork set the hero's invisible counter to 1 or 0 from each fish's turn to hide the hero on land, which
 *   broke real invisibility everywhere on the level; here the fish just ignores enemies out of the water, and
 *   only removes a potion's invisibility when it can reach the hero through the water;
 * - its movement and pathing are those of the 4.0.2 piranha (water cells only, no sight through land);
 * - the fork's Meat is Warped's monster meat, its mushrooms Warped's pantry mushrooms.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.BlueMilk;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.DeathCap;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.Earthstar;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.GoldenJelly;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.JackOLantern;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.MonsterMeat;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.PixieParasol;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.BArray;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

public class AlbinoPiranha extends Mob {

	//the fork's Dungeon.depth on its Fishing level
	public static final int D = 29;

	@SuppressWarnings("unchecked")
	private static final Class<? extends Item>[] MUSHROOMS = new Class[]{
			BlueMilk.class, DeathCap.class, Earthstar.class, JackOLantern.class, PixieParasol.class, GoldenJelly.class};

	{
		spriteClass = KeySprites.AlbinoPiranha.class;

		baseSpeed = 2f;

		EXP = 0;

		loot = MonsterMeat.class;
		lootChance = 0.1f;

		HP = HT = 10 + D * 5;
		defenseSkill = 10 + D * 2;

		SLEEPING = new Sleeping();
		WANDERING = new Wandering();
		HUNTING = new Hunting();

		state = SLEEPING;

		immunities.add( Burning.class );
		immunities.add( Paralysis.class );
		immunities.add( ToxicGas.class );
		immunities.add( Roots.class );
		immunities.add( Frost.class );
	}

	@Override
	protected boolean act() {
		if (!Dungeon.level.water[pos] || flying) {
			if (sprite != null && buff( Levitation.class ) != null) {
				sprite.emitter().burst( Speck.factory( Speck.JET ), 10 );
			}
			die( null );
			return true;
		}
		Char hero = Dungeon.hero();
		if (hero != null && hero.isAlive() && hero.buff( Invisibility.class ) != null && feels( hero )) {
			hero.buff( Invisibility.class ).detach();
			GLog.w( Messages.get( AlbinoPiranha.class, "blind" ) );
		}
		return super.act();
	}

	//a blind fish feels what is in the water with it, within its reach
	private boolean feels( Char ch ) {
		if (!Dungeon.level.water[ch.pos] || ch.flying) return false;
		if (Dungeon.level.distance( pos, ch.pos ) > viewDistance) return false;
		PathFinder.buildDistanceMap( ch.pos, Dungeon.level.water, viewDistance );
		return PathFinder.distance[pos] != Integer.MAX_VALUE;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( D, 4 + D * 2 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 20 + D * 2;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, D );
	}

	@Override
	public void die( Object cause ) {
		SproutedState s = SproutedState.peek();
		int k = s == null ? 0 : s.albinos;
		if (Random.Int( 105 - Math.min( k, 100 ) ) == 0) {
			Item mushroom = Reflection.newInstance( Random.element( MUSHROOMS ) );
			if (mushroom != null) Dungeon.level.drop( mushroom, pos ).sprite.drop();
		}
		super.die( cause );
	}

	@Override
	public float spawningWeight() {
		return 0;
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	protected boolean getCloser( int target ) {
		if (rooted) {
			return false;
		}
		int step = Dungeon.findStep( this, target, BArray.and( Dungeon.level.water, Dungeon.level.passable, null ), fieldOfView, true );
		if (step != -1) {
			move( step );
			return true;
		} else {
			return false;
		}
	}

	@Override
	protected boolean getFurther( int target ) {
		int step = Dungeon.flee( this, target, BArray.and( Dungeon.level.water, Dungeon.level.passable, null ), fieldOfView, true );
		if (step != -1) {
			move( step );
			return true;
		} else {
			return false;
		}
	}

	//an enemy counts as seen only in the water, not flying, and with a way to it through the water
	private boolean sensed( boolean enemyInFOV ) {
		if (!enemyInFOV || enemy == null) return false;
		if (!Dungeon.level.water[enemy.pos] || enemy.flying) return false;
		PathFinder.buildDistanceMap( enemy.pos, Dungeon.level.water, viewDistance );
		return PathFinder.distance[pos] != Integer.MAX_VALUE;
	}

	private class Sleeping extends Mob.Sleeping {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			return super.act( sensed( enemyInFOV ), justAlerted );
		}
	}

	private class Wandering extends Mob.Wandering {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			return super.act( sensed( enemyInFOV ), justAlerted );
		}
	}

	private class Hunting extends Mob.Hunting {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			return super.act( sensed( enemyInFOV ), justAlerted );
		}
	}
}
