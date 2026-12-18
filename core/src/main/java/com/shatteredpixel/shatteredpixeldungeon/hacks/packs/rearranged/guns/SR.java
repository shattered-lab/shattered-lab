/*
 * Shattered Lab, content pack "Re-ARranged: firearms".
 * SR: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3).
 * Sniper rifle: two very strong rounds, twice the accuracy, a three-turn reload, poor point blank.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns;

public abstract class SR extends Gun {

	{
		max_round = 2;
		round = max_round;
		reload_time = 3f;
		shootingAccuracy = 2f;
		adjacentShootingAccuracy = 0.3f;
	}

	@Override
	protected int baseBulletMax(int lvl) {
		return 4 * (tier() + 2) +
				lvl * (tier() + 2);
	}

	@Override
	public Bullet knockBullet() {
		return new SRBullet();
	}

	public class SRBullet extends Bullet {
		{
			image = GunSheet.SNIPER_BULLET;
		}
	}
}
