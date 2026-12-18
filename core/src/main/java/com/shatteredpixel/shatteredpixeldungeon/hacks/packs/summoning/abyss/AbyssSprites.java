/*
 * Shattered Lab, content pack "Summoning: Abyss".
 * AbyssSprites: mob sprites ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3),
 * based on Shattered Pixel Dungeon by Evan Debenham.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.abyss;

import com.badlogic.gdx.graphics.Color;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SpawnerSprite;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

public class AbyssSprites {

	private static final String DIR = SummoningAbyss.SPRITE_DIR;

	public static class SpectreRatSprite extends MobSprite {

		public SpectreRatSprite() {
			super();

			texture(DIR + "rat_abyss.png");

			TextureFilm frames = new TextureFilm(texture, 16, 15);

			idle = new Animation(4, true);
			idle.frames(frames, 62, 62, 62, 62, 61, 61, 60, 60, 60, 60, 61, 61, 61);

			run = new Animation(10, true);
			run.frames(frames, 59, 60, 61, 62, 61, 60, 59);

			attack = new Animation(20, false);
			attack.frames(frames, 50, 51, 52, 53, 48);

			zap = attack.clone();

			die = new Animation(10, false);
			die.frames(frames, 59, 60, 61, 62);

			hardlight(0x8f8f8f);

			play(idle);
		}

		@Override
		public void zap(int cell) {
			turnTo(ch.pos, cell);
			play(zap);

			MagicMissile.boltFromChar(parent,
					MagicMissile.SHADOW,
					this,
					cell,
					new Callback() {
						@Override
						public void call() {
							((SpectreRat) ch).onZapComplete();
						}
					});
			Sample.INSTANCE.play(Assets.Sounds.ZAP);
		}

		@Override
		public void onComplete(Animation anim) {
			if (anim == zap) {
				idle();
			}
			super.onComplete(anim);
		}
	}

	public static class DarkestElfSprite extends MobSprite {

		private Animation charging;

		public DarkestElfSprite() {
			super();

			texture(Assets.Sprites.NECRO);
			TextureFilm film = new TextureFilm(texture, 16, 16);

			idle = new Animation(4, true);
			idle.frames(film, 0, 0, 0, 1, 0, 0, 0, 0, 1);

			run = new Animation(16, true);
			run.frames(film, 0, 0, 0, 2, 3, 4);

			zap = new Animation(20, false);
			zap.frames(film, 5, 6, 7, 8);

			charging = new Animation(10, true);
			charging.frames(film, 7, 8);

			die = new Animation(10, false);
			die.frames(film, 9, 10, 11, 12);

			hardlight(0x8f8f8f);

			attack = zap.clone();

			idle();
		}

		public void charge() {
			play(charging);
		}

		@Override
		public void zap(int cell) {
			super.zap(cell);
			if (visible && ch instanceof DarkestElf && ((DarkestElf) ch).summoning) {
				Sample.INSTANCE.play(Assets.Sounds.CHARGEUP, 3f, 0.8f);
			}
		}

		@Override
		public void onComplete(Animation anim) {
			super.onComplete(anim);
			if (anim == zap) {
				if (ch instanceof DarkestElf) {
					if (((DarkestElf) ch).summoning) {
						charge();
					} else {
						((DarkestElf) ch).onZapComplete();
						idle();
					}
				} else {
					idle();
				}
			}
		}
	}

	public static class GhostChickenSprite extends MobSprite {

		public GhostChickenSprite() {
			super();

			texture("sprites/packs/summoning_staffs/chicken.png");

			TextureFilm frames = new TextureFilm(texture, 15, 15);

			idle = new Animation(20, true);
			idle.frames(frames, 0, 1);

			run = new Animation(32, true);
			run.frames(frames, 0, 1);

			attack = new Animation(26, false);
			attack.frames(frames, 2, 3, 2, 1);

			die = new Animation(20, false);
			die.frames(frames, 4, 5, 6);

			play(idle);
			alpha(0.25f);
		}

		@Override
		public void link(Char ch) {
			super.link(ch);
			alpha(0.25f);
		}
	}

	public static class PhantomSprite extends MobSprite {

		private Emitter cloud;

		public PhantomSprite() {
			super();

			texture(Assets.Sprites.DM200);

			TextureFilm frames = new TextureFilm(texture, 21, 18);

			idle = new Animation(10, true);
			idle.frames(frames, 0);

			run = new Animation(110, true);
			run.frames(frames, 0, 0);

			attack = new Animation(15, false);
			attack.frames(frames, 0, 0, 0);

			zap = new Animation(15, false);
			zap.frames(frames, 0, 0, 0);

			die = new Animation(8, false);
			die.frames(frames, 0, 0, 0);

			play(idle);
			alpha(0f);
		}

		@Override
		public void resetColor() {
			super.resetColor();
			alpha(0f);
		}

		@Override
		public void zap(int cell) {
			turnTo(ch.pos, cell);
			play(zap);

			MagicMissile.boltFromChar(parent,
					MagicMissile.WARD,
					this,
					cell,
					new Callback() {
						@Override
						public void call() {
							((Phantom) ch).onZapComplete();
						}
					});
			Sample.INSTANCE.play(Assets.Sounds.ATK_CROSSBOW);
		}

		@Override
		public void place(int cell) {
			if (parent != null) parent.bringToFront(this);
			super.place(cell);
		}

		@Override
		public void die() {
			emitter().burst(Speck.factory(Speck.WOOL), 8);
			super.die();
			if (cloud != null) {
				cloud.on = false;
			}
		}

		@Override
		public void update() {
			super.update();
			if (cloud != null) {
				cloud.visible = visible;
			}
		}

		@Override
		public void onComplete(Animation anim) {
			if (anim == zap) {
				idle();
			}
			super.onComplete(anim);
		}

		@Override
		public void link(Char ch) {
			super.link(ch);
			alpha(0f);
			if (cloud == null) {
				cloud = emitter();
				cloud.pour(Speck.factory(Speck.DUST), 3f);
			}
		}
	}

	public static class BlinkingManSprite extends MobSprite {

		public BlinkingManSprite() {
			super();

			texture(Assets.Sprites.TENGU);

			TextureFilm frames = new TextureFilm(texture, 14, 16);

			idle = new Animation(10, true);
			idle.frames(frames, 0, 0, 0, 1);

			run = new Animation(30, false);
			run.frames(frames, 2, 3, 4, 5, 0);

			attack = new Animation(30, false);
			attack.frames(frames, 6, 7, 7, 0);

			zap = attack.clone();

			die = new Animation(12, false);
			die.frames(frames, 8, 9, 10, 10, 10, 10, 10, 10);

			hardlight(0x8f8f8f);

			play(run.clone());
		}

		@Override
		public void idle() {
			isMoving = false;
			super.idle();
		}

		@Override
		public void move(int from, int to) {
			place(to);

			play(run);
			turnTo(from, to);

			isMoving = true;

			if (Dungeon.level.water[to]) {
				GameScene.ripple(to);
			}
		}

		@Override
		public void attack(int cell) {
			if (!Dungeon.level.adjacent(cell, ch.pos)) {
				((MissileSprite) parent.recycle(MissileSprite.class))
						.reset(this, cell, new TenguJavelin(), new Callback() {
							@Override
							public void call() {
								ch.onAttackComplete();
							}
						});

				play(zap);
				turnTo(ch.pos, cell);
			} else {
				super.attack(cell);
			}
		}

		@Override
		public void onComplete(Animation anim) {
			if (anim == run) {
				synchronized (this) {
					isMoving = false;
					idle();
					notifyAll();
				}
			} else {
				super.onComplete(anim);
			}
		}

		public static class TenguJavelin extends Item {
			{
				image = ItemSpriteSheet.SPIRIT_ARROW;
			}
		}
	}

	public static class TrappetSprite extends MobSprite {

		public TrappetSprite() {
			super();

			texture(DIR + "trappet.png");

			TextureFilm film = new TextureFilm(texture, 12, 15);

			idle = new Animation(1, true);
			idle.frames(film, 0, 0, 0, 1, 0, 0, 1, 1);

			run = new Animation(20, true);
			run.frames(film, 2, 3, 4, 5, 6, 7);

			die = new Animation(20, false);
			die.frames(film, 8, 9, 10, 11, 12, 11);

			attack = new Animation(15, false);
			attack.frames(film, 13, 14, 15, 0);

			zap = attack.clone();

			play(idle);
		}

		@Override
		public void zap(int cell) {
			turnTo(ch.pos, cell);
			play(zap);

			MagicMissile.boltFromChar(parent,
					MagicMissile.ELMO,
					this,
					cell,
					new Callback() {
						@Override
						public void call() {
							((Trappet) ch).onZapComplete();
						}
					});
			Sample.INSTANCE.play(Assets.Sounds.ATK_SPIRITBOW);
		}

		@Override
		public void onComplete(Animation anim) {
			if (anim == zap) {
				idle();
			}
			super.onComplete(anim);
		}
	}

	public static class AbyssalSprite extends MobSprite {

		private Emitter cloud;

		public AbyssalSprite() {
			super();

			texture(Assets.Sprites.WRAITH);

			TextureFilm frames = new TextureFilm(texture, 14, 15);

			idle = new Animation(10, true);
			idle.frames(frames, 0, 1);

			run = new Animation(20, true);
			run.frames(frames, 0, 1);

			attack = new Animation(20, false);
			attack.frames(frames, 0, 2, 3);

			die = new Animation(16, false);
			die.frames(frames, 0, 4, 5, 6, 7);

			play(idle);
		}

		@Override
		public int blood() {
			return 0x88000000;
		}

		@Override
		public void link(Char ch) {
			super.link(ch);

			if (cloud == null) {
				cloud = emitter();
				cloud.pour(Speck.factory(Speck.SMOKE), 0.1f);
			}
		}

		@Override
		public void update() {
			super.update();

			if (cloud != null) {
				cloud.visible = visible;
			}
		}

		@Override
		public void kill() {
			super.kill();

			if (cloud != null) {
				cloud.on = false;
			}
		}
	}

	public static class DragonSprite extends MobSprite {

		private Emitter particles;

		public DragonSprite() {
			super();

			texture(DIR + "dragon.png");

			TextureFilm frames = new TextureFilm(texture, 16, 16);

			idle = new Animation(10, true);
			idle.frames(frames, 0, 1);

			run = new Animation(20, true);
			run.frames(frames, 0, 2, 3);

			attack = new Animation(17, false);
			attack.frames(frames, 4, 5, 6, 7, 0);

			zap = attack.clone();

			die = new Animation(15, false);
			die.frames(frames, 8, 9, 10, 11);

			play(idle);
		}

		@Override
		public void zap(int cell) {
			turnTo(ch.pos, cell);
			play(zap);

			MagicMissile.boltFromChar(parent,
					MagicMissile.SHADOW,
					this,
					cell,
					new Callback() {
						@Override
						public void call() {
							((Dragon) ch).onZapComplete();
						}
					});
			Sample.INSTANCE.play(Assets.Sounds.ZAP);
		}

		@Override
		public void link(Char ch) {
			super.link(ch);

			if (particles == null) {
				particles = createEmitter();
			}
		}

		@Override
		public void update() {
			super.update();

			if (particles != null) {
				particles.visible = visible;
			}
		}

		@Override
		public void kill() {
			super.kill();
			if (particles != null) {
				particles.killAndErase();
			}
		}

		@Override
		public void onComplete(Animation anim) {
			if (anim == zap) {
				idle();
			}
			super.onComplete(anim);
		}

		protected Emitter createEmitter() {
			Emitter emitter = emitter();
			emitter.pour(MagicMissile.ForceParticle.FACTORY, 0.04f);
			return emitter;
		}

		@Override
		public int blood() {
			return 0xFFFFFFFF;
		}

		@Override
		public void die() {
			emitter().burst(MagicMissile.ForceParticle.FACTORY, 12);
			if (particles != null) {
				particles.on = false;
			}
			super.die();
		}
	}

	public static class SmallDragonSprite extends DragonSprite {

		public SmallDragonSprite() {
			super();
			scale.x = 0.5f;
			scale.y = 0.5f;
		}
	}

	public static class LostSpiritSprite extends MobSprite {

		private float phase;
		private boolean glowUp;
		private final Color tempColor = new Color();
		private Emitter spirit;

		public LostSpiritSprite() {
			super();

			texture("sprites/packs/summoning_mobs/attunement_spirit.png");

			TextureFilm frames = new TextureFilm(texture, 12, 14);

			idle = new Animation(10, true);
			idle.frames(frames, 0, 0, 0, 0, 0, 0, 0, 1, 2);

			run = new Animation(16, true);
			run.frames(frames, 0, 3);

			attack = new Animation(12, false);
			attack.frames(frames, 4, 5, 6);

			zap = attack.clone();

			die = new Animation(15, false);
			die.frames(frames, 7, 8, 9, 10, 11, 12, 13, 12);

			play(idle);
		}

		@Override
		public void zap(int cell) {
			turnTo(ch.pos, cell);
			play(zap);

			MagicMissile.boltFromChar(parent,
					MagicMissile.RAINBOW,
					this,
					cell,
					new Callback() {
						@Override
						public void call() {
							((LostSpirit) ch).onZapComplete();
						}
					});
			Sample.INSTANCE.play(Assets.Sounds.ZAP);
		}

		@Override
		public void onComplete(Animation anim) {
			if (anim == zap) {
				idle();
			}
			super.onComplete(anim);
		}

		@Override
		public int blood() {
			return 0xFFFFFFFF;
		}

		@Override
		public void link(Char ch) {
			super.link(ch);
			if (spirit == null) {
				spirit = emitter();
				spirit.pour(MagicMissile.ForceParticle.FACTORY, 0.06f);
			}
		}

		@Override
		public void die() {
			super.die();
			if (spirit != null) {
				spirit.on = false;
				spirit = null;
			}
		}

		@Override
		public void kill() {
			super.kill();
			if (spirit != null) {
				spirit.on = false;
				spirit = null;
			}
		}

		@Override
		public void update() {
			super.update();
			if (spirit != null) {
				spirit.visible = visible;
			}
			float period = 0.66f;
			if (visible) {
				if (glowUp && (phase += Game.elapsed) > period) {
					glowUp = false;
					phase = period;
				} else if (!glowUp && (phase -= Game.elapsed) < 0) {
					glowUp = true;
					phase = 0;
				}

				float value = phase / period * 0.9f;
				tempColor.fromHsv(Random.Float(360), Random.Float(0.15f, 0.5f), 0.9f);

				rm = gm = bm = 1 - value;
				ra = tempColor.r * value;
				ga = tempColor.g * value;
				ba = tempColor.b * value;
			}
		}
	}

	public static class AbyssalSpawnerSprite extends SpawnerSprite {

		public AbyssalSpawnerSprite() {
			super();
			hardlight(0x8f8f8f);
		}

		@Override
		public void die() {
			Splash.at(center(), Random.Int(0x000000, 0xFFFFFF), 100);
			killAndErase();
		}
	}
}
