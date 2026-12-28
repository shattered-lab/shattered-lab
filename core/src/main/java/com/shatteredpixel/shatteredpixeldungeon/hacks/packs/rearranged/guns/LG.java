/*
 * Shattered Lab, content pack "Re-ARranged: firearms".
 * LG: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), as Warped Pixel Dungeon (GabriWar, GPLv3) has it.
 * Laser gun: a shot is a beam 2*(tier+1) tiles long that goes through everyone in its line, and through
 * walls, burning what burns; two rounds, each costs three bullets.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PurpleParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public abstract class LG extends Gun {

	{
		max_round = 2;
		round = max_round;
		shootingAccuracy = 1.5f;
	}

	@Override
	protected int roundCost() {
		return 3;
	}

	@Override
	protected int baseBulletMax(int lvl) {
		return 3 * (tier() + 1) +
				lvl * (tier() + 1);
	}

	@Override
	public Bullet knockBullet() {
		return new LGBullet();
	}

	public class LGBullet extends Bullet {
		{
			hitSound = Assets.Sounds.BURNING;
			image = GunSheet.NO_BULLET;
		}

		//nothing visible flies: the shot lands at once and the beam is drawn here
		@Override
		public float flightSpeed() {
			return 1000f;
		}

		@Override
		protected void onThrow(int cell) {
			if (cell != curUser.pos) {
				Ballistica aim = new Ballistica(curUser.pos, cell, Ballistica.WONT_STOP);
				int maxDist = 2 * (tier() + 1);
				int end = aim.path.get(Math.min(aim.dist, maxDist));

				ArrayList<Char> chars = new ArrayList<>();
				boolean terrainAffected = false;
				for (int c : aim.subPath(1, maxDist)) {
					Char ch = Actor.findChar(c);
					if (ch != null && !com.shatteredpixel.shatteredpixeldungeon.coop.CoopRules.spared(curUser, ch)) {
						chars.add(ch);
					}
					if (Dungeon.level.flamable[c]) {
						Dungeon.level.destroy(c);
						GameScene.updateMap(c);
						terrainAffected = true;
					}
					CellEmitter.center(c).burst(PurpleParticle.BURST, 3);
				}
				if (terrainAffected) {
					Dungeon.observe();
				}

				curUser.sprite.parent.add(new Beam.DeathRay(curUser.sprite.center(), DungeonTilemap.raisedTileCenterToWorld(end)));

				for (Char ch : chars) {
					for (int i = 0; i < shotPerShoot(); i++) {
						if (!ch.isAlive()) break;
						if (curUser.shoot(ch, this) && ch.sprite != null) {
							ch.sprite.emitter().start(ShadowParticle.UP, 0.05f, 10 + buffedLvl());
						}
					}
				}
			}

			Invisibility.dispel();
			onShoot();
		}

		@Override
		public void throwSound() {
			Sample.INSTANCE.play(Assets.Sounds.RAY, 1f);
		}
	}
}
