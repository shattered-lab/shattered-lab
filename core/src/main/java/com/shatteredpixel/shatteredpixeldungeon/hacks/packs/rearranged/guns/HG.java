/*
 * Shattered Lab, content pack "Re-ARranged: firearms".
 * HG: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3).
 * Handgun: weak bullets, but quick shots, a one-turn reload and twice the accuracy point blank.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns;

public abstract class HG extends Gun {

	{
		max_round = 4;
		round = max_round;
		shootingSpeed = 0.5f;
		reload_time = 1f;
		adjacentShootingAccuracy = 2f;
	}

	@Override
	protected int baseBulletMax(int lvl) {
		return 2 * (tier() + 1) +
				lvl * (tier() + 1);
	}

	@Override
	public Bullet knockBullet() {
		return new HGBullet();
	}

	public class HGBullet extends Bullet {
		{
			image = GunSheet.SINGLE_BULLET;
		}
	}
}
