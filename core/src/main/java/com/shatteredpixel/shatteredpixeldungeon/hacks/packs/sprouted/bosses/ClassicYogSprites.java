/*
 * Sprouted Pixel Dungeon's Yog and fist/larva sprites by dachhack, GPL-3.0-or-later.
 * Source sheets kept byte-for-byte; animation frame order and timings follow the fork.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;

public final class ClassicYogSprites {
	private ClassicYogSprites() {}

	public static final String DIR = "sprites/packs/sprouted_bosses/classic_yog/";
	public static final String[] SHEETS = {"yog.png", "rotting_fist.png", "burning_fist.png",
			"infecting_fist.png", "pinning_fist.png", "larva.png"};

	public static class Body extends MobSprite {
		public Body() {
			texture(DIR + SHEETS[0]);
			TextureFilm frames = new TextureFilm(texture, 20, 19);
			idle = new Animation(10, true);
			idle.frames(frames, 0, 1, 2, 2, 1, 0, 3, 4, 4, 3, 0, 5, 6, 6, 5);
			run = new Animation(12, true);
			run.frames(frames, 0);
			attack = new Animation(12, false);
			attack.frames(frames, 0);
			die = new Animation(10, false);
			die.frames(frames, 0, 7, 8, 9);
			idle();
		}
		@Override
		public void die() {
			super.die();
			if (parent != null) Splash.at(center(), blood(), 12);
		}
	}

	private abstract static class Fist extends MobSprite {
		private final int missile;
		private int target;
		private Callback completion;

		Fist(int sheet, int missile) {
			this.missile = missile;
			texture(DIR + SHEETS[sheet]);
			TextureFilm frames = new TextureFilm(texture, 24, 17);
			idle = new Animation(2, true);
			idle.frames(frames, 0, 0, 1);
			run = new Animation(3, true);
			run.frames(frames, 0, 1);
			die = new Animation(10, false);
			die.frames(frames, 0, 2, 3, 4);
			attack = new Animation(missile < 0 ? 2 : 8, false);
			if (missile < 0) attack.frames(frames, 0);
			else attack.frames(frames, 0, 5, 6);
			idle();
		}

		@Override
		public void attack(int cell, Callback callback) {
			Char attacker = ch;
			if (attacker == null) {
				if (callback != null) callback.call();
				return;
			}
			Level level = Dungeon.level;
			Callback finish = () -> {
				if (Dungeon.level == level && attacker.isAlive() && Actor.findById(attacker.id()) == attacker) {
					if (callback != null) callback.call();
					else attacker.onAttackComplete();
				} else {
					attacker.next();
				}
			};
			// Adding a group child from the actor thread while holding this sprite
			// inverts Group.update's group-then-sprite locking order.
			Game.runOnRenderThread(() -> {
				if (Dungeon.level != level || ch != attacker || !attacker.isAlive()
						|| Actor.findById(attacker.id()) != attacker || parent == null) {
					finish.call();
					return;
				}
				if (missile < 0) {
					jump(attacker.pos, attacker.pos, 8f, 0.5f, () -> PixelScene.shake(4, 0.2f));
					super.attack(cell, () -> {
						idle();
						finish.call();
					});
				} else {
					target = cell;
					completion = finish;
					super.attack(cell, null);
				}
			});
		}

		@Override
		public void onComplete(Animation anim) {
			if (missile >= 0 && anim == attack && completion != null) {
				Callback callback = completion;
				completion = null;
				idle();
				if (parent == null) callback.call();
				else MagicMissile.boltFromChar(parent, missile, this, target, callback);
			} else {
				super.onComplete(anim);
			}
		}
	}

	public static class Rotting extends Fist {
		public Rotting() { super(1, -1); }
	}
	public static class Burning extends Fist {
		public Burning() { super(2, MagicMissile.SHADOW); }
	}
	public static class Infecting extends Fist {
		public Infecting() { super(3, -1); }
	}
	public static class Pinning extends Fist {
		public Pinning() { super(4, MagicMissile.FORCE); }
	}
	public static class Larva extends MobSprite {
		public Larva() {
			texture(DIR + SHEETS[5]);
			TextureFilm frames = new TextureFilm(texture, 12, 8);
			idle = new Animation(5, true);
			idle.frames(frames, 4, 4, 4, 4, 4, 5, 5);
			run = new Animation(12, true);
			run.frames(frames, 0, 1, 2, 3);
			attack = new Animation(15, false);
			attack.frames(frames, 6, 5, 7);
			die = new Animation(10, false);
			die.frames(frames, 8);
			idle();
		}
		@Override
		public int blood() { return 0xBBCC66; }
		@Override
		public void die() {
			super.die();
			if (parent != null) Splash.at(center(), blood(), 10);
		}
	}
}
