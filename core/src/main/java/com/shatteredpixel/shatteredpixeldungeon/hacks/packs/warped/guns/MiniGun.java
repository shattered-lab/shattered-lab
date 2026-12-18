/*
 * Shattered Lab, content pack "Warped: SPS guns".
 * MiniGun: from Warped Pixel Dungeon (GabriWar, GPLv3), ported there from SPS-PD (hmdzl001).
 * A rotary gun: for every monster next to the target, a shot sprays one more bullet at the target, or at
 * that monster once the target is down. Differences from Warped: the extra bullets are shots of the gun
 * (in Warped they were blows of the gun, which deal no damage), and they cost no extra turn.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.guns;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

public class MiniGun extends SpsGun {

	{
		image = WarpedGunSheet.MINI_GUN;
		max_round = 3;
	}

	//SPS stats: 5-10, +3/+5 per upgrade
	@Override
	public int bulletMin(int lvl) {
		return 5 + 3 * lvl + sharpshooting();
	}

	@Override
	protected int baseBulletMax(int lvl) {
		return 10 + 5 * lvl;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		knockBack(attacker, defender);
		return super.proc(attacker, defender, damage);
	}

	@Override
	public Bullet knockBullet() {
		return new MiniGunShot();
	}

	public class MiniGunShot extends VulnerableShot {

		{
			image = WarpedGunSheet.MINI_GUN_AMMO;
		}

		@Override
		protected void onThrow(int cell) {
			Char main = Actor.findChar(cell);
			ArrayList<Char> around = new ArrayList<>();
			for (int n : PathFinder.NEIGHBOURS8) {
				Char ch = Actor.findChar(cell + n);
				if (ch instanceof Mob && ch.alignment != curUser.alignment) {
					around.add(ch);
				}
			}

			super.onThrow(cell);

			for (Char ch : around) {
				Char target = main != null && main != curUser && main.isAlive() ? main : ch;
				if (!target.isAlive()) continue;
				if (curUser.sprite != null && curUser.sprite.parent != null) {
					((MissileSprite) curUser.sprite.parent.recycle(MissileSprite.class)).reset(
							curUser.sprite, target.pos, knockBullet(), null);
				}
				curUser.shoot(target, this);
			}
		}
	}
}
