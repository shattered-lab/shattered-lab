/*
 * Shattered Lab, content pack "Magic Ling: rare monsters".
 * GuardCapital: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_rare;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Guard;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

//rare variant of the prison guard ("guard captain"): no chain, he fights from range instead. His ranged hits
//knock the target back up to 3 cells (then 20 turns to recover). While other guards are near, he holds his
//ground and strikes at anyone in his line of fire, adjacent or not, leaving the close work to his men.
public class GuardCapital extends Mob {

	public static final int KNOCKBACK = 3;
	public static final int KNOCKBACK_COOLDOWN = 20;

	{
		spriteClass = RareSprites.GuardCaptainSprite.class;

		HP = HT = 50;
		defenseSkill = 12;

		EXP = 7;
		maxLvl = 14;

		loot = Random.Float() > 0.5f ? Generator.Category.WEAPON : Generator.Category.ARMOR;
		lootChance = 1f;
	}

	private int knockbackCooldown = 0;

	@Override
	protected boolean act() {
		if (knockbackCooldown > 0) {
			knockbackCooldown--;
		}
		return super.act();
	}

	//any guard within his sight range
	public boolean guardsNearby() {
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (mob instanceof Guard && Dungeon.level.distance( mob.pos, pos ) <= viewDistance) {
				return true;
			}
		}
		return false;
	}

	@Override
	protected boolean getCloser( int target ) {
		if (state == HUNTING) {
			if (guardsNearby()) {
				return false;
			}
			return enemySeen && getFurther( target );
		} else {
			return super.getCloser( target );
		}
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		boolean inLine = new Ballistica( pos, enemy.pos, Ballistica.PROJECTILE ).collisionPos == enemy.pos;
		if (guardsNearby()) {
			return inLine;
		}
		return !Dungeon.level.adjacent( pos, enemy.pos ) && (super.canAttack( enemy ) || inLine);
	}

	@Override
	public int damageRoll() {
		if (enemy != null && Dungeon.level.distance( pos, enemy.pos ) > 1) {
			return Random.NormalIntRange( 6, 12 );
		}
		return Random.NormalIntRange( 6, 16 );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		if (!Dungeon.level.adjacent( pos, enemy.pos ) && knockbackCooldown <= 0) {
			int direction = enemy.pos - pos;
			Ballistica trajectory = new Ballistica( enemy.pos, enemy.pos + direction, Ballistica.PROJECTILE );
			int distance = knockbackDistance( trajectory );
			if (distance > 0) {
				WandOfBlastWave.throwChar( enemy, trajectory, distance, false, true, this );
				knockbackCooldown = KNOCKBACK_COOLDOWN;
			}
		}
		return super.attackProc( enemy, damage );
	}

	//how far the target can fly: never into a chasm, though it may fly over one to safe ground
	private int knockbackDistance( Ballistica trajectory ) {
		int actual = 0;
		boolean overChasm = false;
		for (int i = 1; i <= Math.min( KNOCKBACK, trajectory.dist ); i++) {
			int cell = trajectory.path.get( i );
			if (Dungeon.level.map[cell] == Terrain.CHASM) {
				overChasm = true;
				continue;
			}
			if (!Dungeon.level.passable[cell]) {
				break;
			}
			if (overChasm) {
				if (safeLanding( cell )) {
					actual = i;
					break;
				}
			} else {
				actual = i;
			}
		}
		return actual;
	}

	private boolean safeLanding( int cell ) {
		for (int n : PathFinder.NEIGHBOURS8) {
			if (Dungeon.level.map[cell + n] == Terrain.CHASM) {
				return false;
			}
		}
		return true;
	}

	@Override
	public int attackSkill( Char target ) {
		return 12;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 7 );
	}

	private static final String KNOCKBACK_CD = "knockback_cooldown";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( KNOCKBACK_CD, knockbackCooldown );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		knockbackCooldown = bundle.getInt( KNOCKBACK_CD );
	}
}
