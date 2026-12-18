/*
 * Shattered Lab, content pack "Re-ARranged: firearms".
 * SG: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3).
 * Shotgun: five pellets a shot for one bullet, very accurate, damage falls off with distance.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;

public abstract class SG extends Gun {

	{
		max_round = 2;
		round = max_round;
		shotPerShoot = 5;
		shootingAccuracy = 1f;
		adjacentShootingAccuracy = 3f;
		spread = true;
	}

	//one bullet per round, whatever the pellets
	@Override
	protected int roundCost() {
		return 1;
	}

	@Override
	protected int baseBulletMax(int lvl) {
		return (tier() + 1) +
				Math.round(0.5f * lvl * (tier() + 1));
	}

	@Override
	public Bullet knockBullet() {
		return new SGBullet();
	}

	public class SGBullet extends Bullet {
		{
			image = GunSheet.TRIPLE_BULLET;
		}

		@Override
		protected float adjacentAccFactor(Char owner, Char target) {
			return super.adjacentAccFactor(owner, target) * 3f;
		}
	}
}
