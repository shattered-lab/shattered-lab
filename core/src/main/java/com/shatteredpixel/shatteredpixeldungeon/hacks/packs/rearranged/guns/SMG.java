/*
 * Shattered Lab, content pack "Re-ARranged: firearms".
 * SMG: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3).
 * Submachine gun: three bullets a shot, accurate, best up close.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns;

public abstract class SMG extends Gun {

	{
		max_round = 4;
		round = max_round;
		shotPerShoot = 3;
		shootingAccuracy = 1.2f;
		adjacentShootingAccuracy = 1.5f;
	}

	@Override
	protected int baseBulletMax(int lvl) {
		return 2 * (tier() + 1) +
				Math.round(0.5f * lvl * (tier() + 1));
	}

	@Override
	public Bullet knockBullet() {
		return new SMGBullet();
	}

	public class SMGBullet extends Bullet {
		{
			image = GunSheet.TRIPLE_BULLET;
		}
	}
}
