/*
 * Shattered Lab, content pack "Re-ARranged: firearms".
 * FT: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), as Warped Pixel Dungeon (GabriWar, GPLv3) has it.
 * Flamethrower: a shot is a 30-degree cone of fire, tier+1 tiles long, that hits every enemy in it and
 * sets the cells alight; two rounds, each costs two bullets.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public abstract class FT extends Gun {

	{
		max_round = 2;
		round = max_round;
		shootingAccuracy = 1.5f;
	}

	@Override
	protected int roundCost() {
		return 2;
	}

	@Override
	protected int baseBulletMax(int lvl) {
		return 3 * (tier() + 1) +
				lvl * (tier() + 1);
	}

	@Override
	public Bullet knockBullet() {
		return new FTBullet();
	}

	public class FTBullet extends Bullet {
		{
			hitSound = Assets.Sounds.BURNING;
			image = GunSheet.NO_BULLET;
		}

		//nothing visible flies: the shot lands at once and the flames are drawn here
		@Override
		public float flightSpeed() {
			return 1000f;
		}

		@Override
		protected void onThrow(int cell) {
			if (cell != curUser.pos) {
				Ballistica aim = new Ballistica(curUser.pos, cell, Ballistica.WONT_STOP);
				int dist = Math.min(aim.dist, tier() + 1);
				ConeAOE cone = new ConeAOE(aim, dist, 30,
						Ballistica.STOP_TARGET | Ballistica.STOP_SOLID | Ballistica.IGNORE_SOFT_SOLID);
				//flames to the tip of each ray rather than to every cell
				for (Ballistica ray : cone.outerRays) {
					((MagicMissile) curUser.sprite.parent.recycle(MagicMissile.class)).reset(
							MagicMissile.FIRE_CONE, curUser.sprite, ray.path.get(ray.dist), null);
				}

				ArrayList<Char> chars = new ArrayList<>();
				for (int c : cone.cells) {
					if (com.shatteredpixel.shatteredpixeldungeon.coop.CoopRules.spared(curUser, Actor.findChar(c))) continue;
					if (Dungeon.level.map[c] == Terrain.DOOR) {
						Level.set(c, Terrain.OPEN_DOOR);
						GameScene.updateMap(c);
					}
					//cells next to the shooter catch fire only if they burn anyway
					if (!(Dungeon.level.adjacent(curUser.pos, c) && !Dungeon.level.flamable[c])) {
						GameScene.add(Blob.seed(c, 2, Fire.class));
					}
					Char ch = Actor.findChar(c);
					if (ch != null && ch.alignment != curUser.alignment) {
						chars.add(ch);
					}
				}

				for (Char ch : chars) {
					for (int i = 0; i < shotPerShoot(); i++) {
						if (!ch.isAlive()) break;
						curUser.shoot(ch, this);
					}
				}

				//a last flame at 2/3 of the way, for the timing of the effect
				MagicMissile.boltFromChar(curUser.sprite.parent, MagicMissile.FIRE_CONE, curUser.sprite,
						cone.coreRay.path.get(dist * 2 / 3), null);
			}

			Invisibility.dispel();
			onShoot();
		}

		@Override
		public void throwSound() {
			Sample.INSTANCE.play(Assets.Sounds.BURNING, 1f);
		}
	}
}
