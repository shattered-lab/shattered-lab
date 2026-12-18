/*
 * Shattered Lab, content pack "Re-ARranged: firearms".
 * RL: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3).
 * Rocket launcher: two rockets that burst like grenades and hit harder; a round costs three bullets.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns;

public abstract class RL extends Gun {

	{
		max_round = 2;
		round = max_round;
		explode = true;
	}

	@Override
	protected int roundCost() {
		return 3;
	}

	@Override
	protected int baseBulletMax(int lvl) {
		return 6 * (tier() + 2) +
				lvl * (tier() + 2);
	}

	@Override
	public Bullet knockBullet() {
		return new RLBullet();
	}

	public class RLBullet extends Bullet {
		{
			image = GunSheet.ROCKET;
		}
	}
}
