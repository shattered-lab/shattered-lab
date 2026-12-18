/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Minion sprites, ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel
 * Dungeon (sprites/*Sprite.java). Textures: sprites/packs/summoning_staffs/, copied from the fork (froggit,
 * slime_minion, chicken, wizard, dm150, magic_missile, rose_wraith, imp_minion, imp_queen, soulflame); the gray
 * rat is the fourth row of the fork's rat.png. The sheep, the skeleton, the frost elemental, the gnoll hunter
 * (a gnoll trickster) and the goo use the game's own textures. The goo's sprite is in GooMinion.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GnollTricksterSprite;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.Chains;
import com.shatteredpixel.shatteredpixeldungeon.effects.Effects;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

public class MinionSprites {

	public static final String DIR = "sprites/packs/summoning_staffs/";

	public static class FroggitSprite extends MobSprite {

		public FroggitSprite(){
			super();

			texture(DIR + "froggit.png");

			TextureFilm frames = new TextureFilm(texture, 16, 16);

			idle = new Animation(10, true);
			idle.frames(frames, 0, 1, 0);

			run = new Animation(15, true);
			run.frames(frames, 2, 3, 4);

			die = new Animation(10, false);
			die.frames(frames, 5, 6, 7, 8);

			attack = new Animation(10, false);
			attack.frames(frames, 9, 10, 11);

			play(idle);
		}

		@Override
		public int blood(){
			return 0xFF808080;
		}
	}

	public static class GrayRatSprite extends MobSprite {

		public GrayRatSprite(){
			super();

			texture(DIR + "gray_rat.png");

			TextureFilm frames = new TextureFilm(texture, 16, 15);

			idle = new Animation(2, true);
			idle.frames(frames, 0, 0, 0, 1);

			run = new Animation(10, true);
			run.frames(frames, 6, 7, 8, 9, 10);

			attack = new Animation(15, false);
			attack.frames(frames, 2, 3, 4, 5, 0);

			die = new Animation(10, false);
			die.frames(frames, 11, 12, 13, 14);

			play(idle);
		}
	}

	//the fork's SheepTankSprite: the game's sheep, with an attack
	public static class SheepSprite extends MobSprite {

		public SheepSprite(){
			super();

			texture(Assets.Sprites.SHEEP);

			TextureFilm frames = new TextureFilm(texture, 16, 15);

			idle = new Animation(8, true);
			idle.frames(frames, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 2, 3, 0);

			run = idle.clone();

			attack = new Animation(10, false);
			attack.frames(frames, 1, 2, 3);

			die = new Animation(20, false);
			die.frames(frames, 0);

			play(idle);
		}
	}

	public static class SlimeSprite extends MobSprite {

		public SlimeSprite(){
			super();

			texture(DIR + "slime_minion.png");

			TextureFilm frames = new TextureFilm(texture, 14, 12);

			idle = new Animation(3, true);
			idle.frames(frames, 0, 1, 1, 0);

			run = new Animation(10, true);
			run.frames(frames, 0, 2, 3, 3, 2, 0);

			attack = new Animation(8, false);
			attack.frames(frames, 2, 3, 4, 5, 2);

			die = new Animation(10, false);
			die.frames(frames, 0, 5, 6, 7);

			play(idle);
		}
	}

	public static class ChickenSprite extends MobSprite {

		public ChickenSprite(){
			super();

			texture(DIR + "chicken.png");

			TextureFilm frames = new TextureFilm(texture, 15, 15);

			idle = new Animation(12, true);
			idle.frames(frames, 0, 1);

			run = new Animation(16, true);
			run.frames(frames, 0, 1);

			attack = new Animation(13, false);
			attack.frames(frames, 2, 3, 2, 1);

			die = new Animation(13, false);
			die.frames(frames, 4, 5, 6);

			play(idle);
		}
	}

	public static class WizardSprite extends MobSprite {

		public WizardSprite(){
			super();

			texture(DIR + "wizard.png");

			TextureFilm frames = new TextureFilm(texture, 12, 15);

			idle = new Animation(2, true);
			idle.frames(frames, 0, 0, 0, 1, 0, 0, 1, 1);

			run = new Animation(15, true);
			run.frames(frames, 0, 2, 3, 4);

			attack = new Animation(12, false);
			attack.frames(frames, 0, 5, 6);

			zap = attack.clone();

			die = new Animation(15, false);
			die.frames(frames, 0, 7, 8, 8, 9, 10);

			play(idle);
		}

		@Override
		public void zap(int cell){
			super.zap(cell);
			MagicMissile.boltFromChar(parent, MagicMissile.SHADOW, this, cell, new Callback(){
				@Override
				public void call(){
					if (ch instanceof Wizard) ((Wizard) ch).onZapComplete();
				}
			});
			Sample.INSTANCE.play(Assets.Sounds.ZAP);
		}

		@Override
		public void onComplete(Animation anim){
			if (anim == zap) idle();
			super.onComplete(anim);
		}
	}

	//the fork's DM150Sprite
	public static class RoboSprite extends MobSprite {

		public RoboSprite(){
			super();

			texture(DIR + "dm150.png");

			TextureFilm frames = new TextureFilm(texture, 22, 20);

			idle = new Animation(10, true);
			idle.frames(frames, 0, 1);

			run = new Animation(10, true);
			run.frames(frames, 2, 3);

			attack = new Animation(15, false);
			attack.frames(frames, 4, 5, 6);

			zap = attack.clone();

			die = new Animation(20, false);
			die.frames(frames, 0, 7, 0, 7, 0, 7, 0, 7, 0, 7, 0, 7, 8);

			play(idle);
		}

		@Override
		public void zap(int cell){
			super.zap(cell);
			new Item().throwSound();
			Sample.INSTANCE.play(Assets.Sounds.CHAINS);
			parent.add(new Chains(center(), DungeonTilemap.raisedTileCenterToWorld(cell), Effects.Type.CHAIN, new Callback(){
				@Override
				public void call(){
					if (ch instanceof Robo) ((Robo) ch).onZapComplete();
				}
			}));
		}

		@Override
		public void onComplete(Animation anim){
			super.onComplete(anim);
			if (anim == zap) idle();
		}

		@Override
		public int blood(){
			return 0xFFFFFF88;
		}
	}

	//the fork's GnollHunterSprite: the game's gnoll trickster throwing plain darts
	public static class GnollHunterSprite extends GnollTricksterSprite {

		private final Animation shot;

		public GnollHunterSprite(){
			super();
			shot = attack.clone();
		}

		@Override
		public void attack(int cell){
			if (!Dungeon.level.adjacent(cell, ch.pos)){
				((MissileSprite) parent.recycle(MissileSprite.class)).reset(this, cell, new Dart(), new Callback(){
					@Override
					public void call(){
						ch.onAttackComplete();
					}
				});
				play(shot);
				turnTo(ch.pos, cell);
			} else {
				super.attack(cell);
			}
		}

		@Override
		public void onComplete(Animation anim){
			if (anim == shot) idle();
			super.onComplete(anim);
		}
	}

	//the fork's MagicMissileSprite: one still frame that fades out when the sentry is gone
	public static class MagicMissileSprite extends MobSprite {

		public MagicMissileSprite(){
			super();

			texture(DIR + "magic_missile.png");

			idle = new Animation(1, true);
			idle.frames(texture.uvRect(0, 0, 15, 15));
			run = idle.clone();
			attack = idle.clone();
			zap = idle.clone();
			die = idle.clone();

			play(idle);
		}

		@Override
		public void zap(int cell){
			idle();
			flash();
			emitter().burst(MagicMissile.WhiteParticle.FACTORY, 5);
			MagicMissile.boltFromChar(parent, MagicMissile.MAGIC_MISSILE, this, cell, new Callback(){
				@Override
				public void call(){
					if (ch instanceof MagicMissileMinion) ((MagicMissileMinion) ch).onZapComplete();
				}
			});
			Sample.INSTANCE.play(Assets.Sounds.ZAP);
		}

		@Override
		public void turnTo(int from, int to){
			//a ward has no front
		}

		@Override
		public void die(){
			super.die();
			play(idle, true);
			emitter().burst(MagicMissile.WhiteParticle.FACTORY, 20);
			parent.add(new AlphaTweener(this, 0, 2f){
				@Override
				protected void onComplete(){
					MagicMissileSprite.this.killAndErase();
					parent.erase(this);
				}
			});
		}
	}

	//the fork's RoseWraithSprite
	public static class RoseWraithSprite extends MobSprite {

		public RoseWraithSprite(){
			super();

			texture(DIR + "rose_wraith.png");

			TextureFilm frames = new TextureFilm(texture, 14, 15);

			idle = new Animation(5, true);
			idle.frames(frames, 0, 1);

			run = new Animation(10, true);
			run.frames(frames, 0, 1);

			attack = new Animation(10, false);
			attack.frames(frames, 0, 2, 3);

			die = new Animation(8, false);
			die.frames(frames, 0, 4, 5, 6, 7);

			play(idle);
		}

		@Override
		public int blood(){
			return 0x88b3456c;
		}
	}

	//the fork's ImpMinionSprite
	public static class ImpMinionSprite extends MobSprite {

		public ImpMinionSprite(){
			super();

			texture(DIR + "imp_minion.png");

			TextureFilm frames = new TextureFilm(texture, 16, 16);

			idle = new Animation(8, true);
			idle.frames(frames, 0, 1, 2, 3);

			run = new Animation(12, true);
			run.frames(frames, 0, 1, 2, 3);

			attack = new Animation(15, false);
			attack.frames(frames, 7, 8, 9, 10, 11, 12, 13, 14, 15);

			die = new Animation(12, false);
			die.frames(frames, 16, 17, 18, 19, 20);

			play(idle);
		}
	}

	//the fork's ImpQueenSprite
	public static class ImpQueenSprite extends MobSprite {

		public ImpQueenSprite(){
			super();

			texture(DIR + "imp_queen.png");

			TextureFilm frames = new TextureFilm(texture, 16, 16);

			idle = new Animation(2, true);
			idle.frames(frames, 6, 6, 6, 7, 6, 6, 7, 7);

			run = new Animation(4, true);
			run.frames(frames, 7, 8);

			attack = new Animation(12, false);
			attack.frames(frames, 9, 10, 11, 12);

			zap = new Animation(8, false);
			zap.frames(frames, 13, 14, 15, 16, 17, 18, 19, 20, 9);

			die = new Animation(15, false);
			die.frames(frames, 21, 22, 23, 24, 25);

			play(idle);
		}

		@Override
		public void zap(int cell){
			turnTo(ch.pos, cell);
			play(zap);
			MagicMissile.boltFromChar(parent, MagicMissile.WARD, this, cell, new Callback(){
				@Override
				public void call(){
					if (ch instanceof ImpQueen) ((ImpQueen) ch).onZapComplete();
				}
			});
			Sample.INSTANCE.play(Assets.Sounds.ZAP);
		}

		@Override
		public void onComplete(Animation anim){
			if (anim == zap){
				idle();
				if (ch != null) CellEmitter.center(ch.pos).burst(MagicMissile.WardParticle.FACTORY, 16);
			}
			super.onComplete(anim);
		}
	}

	//the fork's SoulFlameSprite (without its cold-fire glow, which the game has no state for)
	public static class SoulFlameSprite extends MobSprite {

		public SoulFlameSprite(){
			super();

			texture(DIR + "soulflame.png");

			TextureFilm frames = new TextureFilm(texture, 12, 14);

			idle = new Animation(10, true);
			idle.frames(frames, 0, 1);

			run = new Animation(12, true);
			run.frames(frames, 0, 1, 2, 3);

			attack = new Animation(15, false);
			attack.frames(frames, 4, 5, 6);

			zap = attack.clone();

			die = new Animation(10, false);
			die.frames(frames, 7, 8, 9, 10, 11, 12, 13);

			play(idle);
		}

		@Override
		public void zap(int cell){
			turnTo(ch.pos, cell);
			play(zap);
			MagicMissile.boltFromChar(parent, MagicMissile.FROST, this, cell, new Callback(){
				@Override
				public void call(){
					if (ch instanceof SoulFlame) ((SoulFlame) ch).onZapComplete();
				}
			});
			Sample.INSTANCE.play(Assets.Sounds.GHOST);
		}

		@Override
		public void onComplete(Animation anim){
			if (anim == zap) idle();
			super.onComplete(anim);
		}

		@Override
		public int blood(){
			return 0xFF8cf6ff;
		}
	}
}
