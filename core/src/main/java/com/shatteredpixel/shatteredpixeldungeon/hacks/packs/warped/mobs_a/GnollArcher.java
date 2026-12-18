/*
 * Shattered Lab, content pack "Warped: monsters I".
 * GnollArcher: from Warped Pixel Dungeon (GabriWar, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

//A ranged gnoll. Warped's key drops and kill counter belong to its overworld and are left out.
public class GnollArcher extends Mob {

	{
		spriteClass = MobsASprites.GnollArcherSprite.class;

		HP = HT = 20;
		defenseSkill = 5;

		EXP = 8;
		maxLvl = 10;

		state = WANDERING;

		loot = Gold.class;
		lootChance = 0.25f;
	}

	@Override
	public int attackSkill( Char target ) {
		return 26;
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return !touching( enemy )
				&& new Ballistica( pos, enemy.pos, Ballistica.STOP_SOLID ).collisionPos == enemy.pos;
	}

	private boolean touching( Char enemy ) {
		return Dungeon.level.adjacent( pos, enemy.pos );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 1, 8 );
	}

	//how far the archer will walk to find somewhere it can shoot from
	private static final int SEEK = 6;

	//It wants a cell it can shoot from, not the hero's own cell, so it never paces back and forth
	@Override
	protected boolean getCloser( int target ) {
		if (enemy == null || !enemy.isAlive() || !enemySeen || fieldOfView == null || !fieldOfView[enemy.pos]) {
			return super.getCloser( target );
		}
		int spot = firingSpot();
		if (spot == pos) {
			return false;
		}
		if (spot != -1) {
			return super.getCloser( spot );
		}
		return touching( enemy ) && getFurther( enemy.pos );
	}

	private int firingSpot() {
		PathFinder.buildDistanceMap( pos, Dungeon.level.passable, SEEK );
		int best = -1;
		int bestDist = Integer.MAX_VALUE;
		for (int cell = 0; cell < PathFinder.distance.length; cell++) {
			int dist = PathFinder.distance[cell];
			if (dist == Integer.MAX_VALUE || dist >= bestDist) continue;
			if (cell != pos && Actor.findChar( cell ) != null) continue;
			if (Dungeon.level.adjacent( cell, enemy.pos )) continue;
			if (new Ballistica( cell, enemy.pos, Ballistica.STOP_SOLID ).collisionPos != enemy.pos) continue;
			best = cell;
			bestDist = dist;
		}
		return best;
	}
}
