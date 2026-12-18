/*
 * Shattered Lab. Sprouted Pixel Dungeon frames by Pavel Provotorov, from dachhack's fork.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles.Skull;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;

public class ZotSprites {
	public static class Frames extends MobSprite {
		protected Frames(String path) {
			texture(path);
			TextureFilm frames = new TextureFilm(texture, 18, 18);
			idle = new Animation(2, true);
			idle.frames(frames, 0, 0, 0, 1, 0);
			run = new Animation(8, true);
			run.frames(frames, 0, 1, 2);
			attack = new Animation(8, false);
			attack.frames(frames, 0, 2, 2);
			zap = new Animation(8, false);
			zap.frames(frames, 2, 3, 4);
			die = new Animation(8, false);
			die.frames(frames, 0, 5, 6, 7, 8, 9, 8);
			play(idle);
		}
	}

	public static class Boss extends Frames {
		public Boss() { super(BossSheet.ZOT); }
		@Override
		public void attack(int cell) {
			if (!Dungeon.level.adjacent(ch.pos, cell)) {
				zap(cell, () -> {
					idle();
					if (parent == null) ch.onAttackComplete();
					else ((MissileSprite) parent.recycle(MissileSprite.class))
							.reset(ch.pos, cell, new Skull(), ch::onAttackComplete);
				});
			} else super.attack(cell);
		}
	}

	public static class Phase extends Frames {
		public Phase() { super(BossSheet.ZOT_PHASE); }
		@Override
		public void zap(int cell, Callback callback) {
			Char attacker = ch;
			Level level = Dungeon.level;
			Game.runOnRenderThread(() -> {
				if (attacker == null || Dungeon.level != level || ch != attacker || !attacker.isAlive()
						|| Actor.findById(attacker.id()) != attacker || parent == null) {
					// The phase applies damage before calling zap. This callback only releases the actor.
					if (callback != null) callback.call();
					else if (attacker != null) attacker.next();
					return;
				}
				parent.add(new Lightning(attacker.pos, cell, null));
				super.zap(cell, () -> {
					idle();
					if (callback != null) callback.call();
				});
			});
		}
	}
}
