/*
 * Shattered Lab, content pack "Sprouted: pets".
 * Sprite classes of the pets, from Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of
 * Shattered Pixel Dungeon 0.2.4c. The PNGs are the fork's, ported as they are: the dragons, the fairies,
 * the bunny and the velocirooster whole; the spider, the steel bee and the scorpion are the one row of
 * the fork's spinner.png, bee.png and scorpio.png that the pets used, so frame numbers start at 0 here.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

public class PetSprites {

	public static final String DIR = "sprites/packs/sprouted_pets/";

	public static class SpiderSprite extends MobSprite {

		public SpiderSprite() {
			super();
			texture(DIR + "spider.png");
			TextureFilm frames = new TextureFilm(texture, 16, 16);

			idle = new Animation(10, true);
			idle.frames(frames, 0, 0, 0, 0, 0, 1, 0, 1);
			run = new Animation(15, true);
			run.frames(frames, 0, 2, 0, 3);
			attack = new Animation(12, false);
			attack.frames(frames, 0, 4, 5, 0);
			die = new Animation(12, false);
			die.frames(frames, 6, 7, 8, 9);

			play(idle);
		}

		@Override
		public int blood() {
			return 0xFFBFE5B8;
		}
	}

	public static class SteelBeeSprite extends MobSprite {

		public SteelBeeSprite() {
			super();
			texture(DIR + "steel_bee.png");
			TextureFilm frames = new TextureFilm(texture, 16, 16);

			idle = new Animation(12, true);
			idle.frames(frames, 0, 1, 1, 0, 2, 2);
			run = new Animation(15, true);
			run.frames(frames, 0, 1, 1, 0, 2, 2);
			attack = new Animation(20, false);
			attack.frames(frames, 3, 4, 5, 6);
			die = new Animation(20, false);
			die.frames(frames, 7, 8, 9, 10);

			play(idle);
		}

		@Override
		public int blood() {
			return 0xFFFFD500;
		}
	}

	public static class VelociroosterSprite extends MobSprite {

		public VelociroosterSprite() {
			super();
			texture(DIR + "velocirooster.png");
			TextureFilm frames = new TextureFilm(texture, 16, 16);

			idle = new Animation(2, true);
			idle.frames(frames, 0, 0, 1);
			run = new Animation(10, true);
			run.frames(frames, 3, 4, 5, 4);
			attack = new Animation(14, false);
			attack.frames(frames, 1, 2, 1);
			die = new Animation(10, false);
			die.frames(frames, 1, 6, 7);

			play(idle);
		}

		@Override
		public int blood() {
			return 0xFFFFEA80;
		}
	}

	public static class ScorpionSprite extends MobSprite {

		public ScorpionSprite() {
			super();
			texture(DIR + "scorpion.png");
			TextureFilm frames = new TextureFilm(texture, 18, 17);

			idle = new Animation(12, true);
			idle.frames(frames, 0, 0, 0, 0, 0, 0, 0, 0, 1, 2, 1, 2, 1, 2);
			run = new Animation(8, true);
			run.frames(frames, 5, 5, 6, 6);
			attack = new Animation(15, false);
			attack.frames(frames, 0, 3, 4);
			die = new Animation(12, false);
			die.frames(frames, 0, 7, 8, 9, 10);

			play(idle);
		}

		@Override
		public int blood() {
			return 0xFF44FF22;
		}
	}

	public static class BunnySprite extends MobSprite {

		public BunnySprite() {
			super();
			texture(DIR + "bunny.png");
			TextureFilm frames = new TextureFilm(texture, 14, 16);

			idle = new Animation(2, true);
			idle.frames(frames, 0, 1, 0, 0);
			run = new Animation(4, true);
			run.frames(frames, 0, 0, 0, 2);
			attack = new Animation(8, false);
			attack.frames(frames, 0, 2, 3, 4);
			die = new Animation(8, false);
			die.frames(frames, 5, 6, 7, 8);

			play(idle);
		}

		@Override
		public int blood() {
			return 0xFFCDCDB7;
		}
	}

	//the pets that zap from range: the attack animation ends by finishing the zap
	public abstract static class ZapSprite extends MobSprite {

		@Override
		public void onComplete(Animation anim) {
			if (anim == zap) idle();
			super.onComplete(anim);
		}

		@Override
		public int blood() {
			return 0xFFCDCDB7;
		}
	}

	//fairy.png: the fairy in frames 0-7, the sugarplum fairy in 16-23
	public static class FairySprite extends ZapSprite {

		protected int first(){
			return 0;
		}

		public FairySprite() {
			super();
			texture(DIR + "fairy.png");
			TextureFilm frames = new TextureFilm(texture, 15, 15);
			int c = first();

			idle = new Animation(2, true);
			idle.frames(frames, c, c + 2, c + 3, c);
			run = new Animation(8, true);
			run.frames(frames, c, c + 1, c + 2, c);
			attack = new Animation(8, false);
			attack.frames(frames, c, c + 3, c + 4, c + 1);
			zap = attack.clone();
			die = new Animation(8, false);
			die.frames(frames, c + 5, c + 6, c + 7, c + 7);

			play(idle);
		}

		//a lightning bolt, as the fork's fairies (and the DM-100)
		@Override
		public void zap(int cell) {
			super.zap(cell);
			Char target = Actor.findChar(cell);
			Callback done = new Callback() {
				@Override
				public void call() {
					ch.next();
				}
			};
			if (target != null && target.sprite != null) {
				parent.add(new Lightning(center(), target.sprite.destinationCenter(), done));
			} else {
				parent.add(new Lightning(ch.pos, cell, done));
			}
			Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
		}
	}

	public static class SugarplumFairySprite extends FairySprite {

		@Override
		protected int first(){
			return 16;
		}
	}

	//dragons.png: one row of 16 frames per dragon, red, blue, violet, green and shadow
	public abstract static class DragonSprite extends ZapSprite {

		protected abstract int row();

		//the bolt of the breath, a MagicMissile type; -1 for lightning
		protected abstract int bolt();

		public DragonSprite() {
			super();
			texture(DIR + "dragons.png");
			TextureFilm frames = new TextureFilm(texture, 16, 16);
			int c = row() * 16;

			idle = new Animation(2, true);
			idle.frames(frames, c, c + 1, c + 2, c + 3);
			run = new Animation(8, true);
			run.frames(frames, c + 4, c + 5, c + 6, c + 7);
			attack = new Animation(8, false);
			attack.frames(frames, c + 8, c + 9, c + 10, c + 11);
			zap = attack.clone();
			die = new Animation(8, false);
			die.frames(frames, c + 12, c + 13, c + 14, c + 15);

			play(idle);
		}

		@Override
		public void zap(int cell) {
			super.zap(cell);
			if (bolt() < 0) {
				Char target = Actor.findChar(cell);
				Callback done = new Callback() {
					@Override
					public void call() {
						ch.next();
					}
				};
				if (target != null && target.sprite != null) {
					parent.add(new Lightning(center(), target.sprite.destinationCenter(), done));
				} else {
					parent.add(new Lightning(ch.pos, cell, done));
				}
				Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
			} else {
				MagicMissile.boltFromChar(parent, bolt(), this, cell, new Callback() {
					@Override
					public void call() {
						((PET) ch).onZapComplete();
					}
				});
				Sample.INSTANCE.play(Assets.Sounds.ZAP);
			}
		}
	}

	public static class RedDragonSprite extends DragonSprite {
		@Override protected int row() { return 0; }
		@Override protected int bolt() { return MagicMissile.FIRE; }
	}

	public static class BlueDragonSprite extends DragonSprite {
		@Override protected int row() { return 1; }
		@Override protected int bolt() { return MagicMissile.FROST; }
	}

	public static class VioletDragonSprite extends DragonSprite {
		@Override protected int row() { return 2; }
		@Override protected int bolt() { return MagicMissile.POISON; }
	}

	public static class GreenDragonSprite extends DragonSprite {
		@Override protected int row() { return 3; }
		@Override protected int bolt() { return -1; }
	}

	public static class ShadowDragonSprite extends DragonSprite {
		@Override protected int row() { return 4; }
		@Override protected int bolt() { return MagicMissile.SHADOW; }
	}
}
