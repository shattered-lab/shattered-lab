/*
 * Shattered Lab, content pack "Re-ARranged: firearms".
 * AR: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3).
 * Assault rifle: 4 rounds, one strong bullet per shot.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns;

public abstract class AR extends Gun {

	{
		max_round = 4;
		round = max_round;
	}

	@Override
	protected int baseBulletMax(int lvl) {
		return 4 * (tier() + 1) +
				lvl * (tier() + 1);
	}

	@Override
	public Bullet knockBullet() {
		return new ARBullet();
	}

	public class ARBullet extends Bullet {
		{
			image = GunSheet.SINGLE_BULLET;
		}
	}
}
