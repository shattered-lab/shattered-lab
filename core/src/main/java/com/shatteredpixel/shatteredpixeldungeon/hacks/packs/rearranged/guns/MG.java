/*
 * Shattered Lab, content pack "Re-ARranged: firearms".
 * MG: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3).
 * Machine gun: three heavy bullets a shot, inaccurate, and hard to aim point blank.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns;

public abstract class MG extends Gun {

	{
		max_round = 4;
		round = max_round;
		shotPerShoot = 3;
		shootingAccuracy = 0.9f;
		adjacentShootingAccuracy = 0.3f;
	}

	@Override
	protected int baseBulletMax(int lvl) {
		return 2 * (tier() + 2) +
				Math.round(0.5f * lvl * (tier() + 2));
	}

	@Override
	public Bullet knockBullet() {
		return new MGBullet();
	}

	public class MGBullet extends Bullet {
		{
			image = GunSheet.TRIPLE_BULLET;
		}
	}
}
