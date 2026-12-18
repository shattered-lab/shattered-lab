/*
 * Shattered Lab, content pack "Re-ARranged: firearms".
 * GL: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3).
 * Grenade launcher: two grenades that burst over the 3x3 around where they land.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns;

public abstract class GL extends Gun {

	{
		max_round = 2;
		round = max_round;
		explode = true;
	}

	@Override
	protected int baseBulletMax(int lvl) {
		return 6 * (tier() + 1) +
				lvl * (tier() + 1);
	}

	@Override
	public Bullet knockBullet() {
		return new GLBullet();
	}

	public class GLBullet extends Bullet {
		{
			image = GunSheet.GRENADE_RED;
		}

		//a grenade is lobbed, slower than a bullet
		@Override
		public float flightSpeed() {
			return 1.2f;
		}
	}
}
