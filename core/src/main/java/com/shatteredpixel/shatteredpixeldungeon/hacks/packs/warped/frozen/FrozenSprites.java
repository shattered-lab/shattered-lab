/*
 * Shattered Lab, content pack "Warped: Frozen Caves".
 * Sprite classes of its creatures, from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel
 * Dungeon by Evan Debenham). Art: the demon lord and the wolves from Unleashed Pixel Dungeon (FthrNature),
 * the ice guardians and the caged kobold from Remixed Dungeon (NYRDS).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.frozen;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.particles.Emitter;

import java.util.ArrayList;
import java.util.Collection;

public class FrozenSprites {

	public static final String DIR = "sprites/packs/warped_frozen/";

	public static class BrownWolfSprite extends MobSprite {

		public BrownWolfSprite() {
			super();
			texture(DIR + "wolf_brown.png");
			TextureFilm frames = new TextureFilm(texture, 16, 16);

			idle = new Animation(2, true);
			idle.frames(frames, 0, 1, 2, 1);
			run = new Animation(10, true);
			run.frames(frames, 4, 5, 6);
			attack = new Animation(14, false);
			attack.frames(frames, 1, 3, 1);
			die = new Animation(10, false);
			die.frames(frames, 1, 7, 8);

			play(idle);
		}
	}

	//the brown wolf's frames in a grey pelt with icy eyes
	public static class GrayWolfSprite extends BrownWolfSprite {

		public GrayWolfSprite() {
			super();
			texture(DIR + "wolf_gray.png");
			play(idle, true);
		}
	}

	public static class IceGuardianSprite extends MobSprite {

		public IceGuardianSprite() {
			super();
			texture(DIR + "ice_guardian.png");
			TextureFilm frames = new TextureFilm(texture, 22, 20);

			idle = new Animation(4, true);
			idle.frames(frames, 0, 1, 2, 3);
			run = new Animation(6, true);
			run.frames(frames, 15, 16, 17, 18, 19, 20);
			attack = new Animation(10, false);
			attack.frames(frames, 4, 5, 6, 7);
			die = new Animation(6, false);
			die.frames(frames, 8, 9, 10, 11, 12, 13, 14);

			play(idle);
		}
	}

	//the guardians' frames, glowing pale blue and shedding snow: the heart of the fight
	public static class IceGuardianCoreSprite extends IceGuardianSprite {

		private Emitter frost;

		@Override
		public void link(Char ch) {
			super.link(ch);
			resetColor();
			frost = emitter();
			frost.pour(SnowParticle.FACTORY, 0.12f);
		}

		@Override
		public void resetColor() {
			super.resetColor();
			tint(0x7FE8FF, 0.45f);
		}

		@Override
		public void update() {
			super.update();
			if (frost != null) frost.visible = visible;
		}

		@Override
		public void die() {
			super.die();
			if (frost != null) frost.on = false;
		}
	}

	public static class CagedKoboldSprite extends MobSprite {

		public CagedKoboldSprite() {
			super();
			texture(DIR + "caged_kobold.png");
			TextureFilm frames = new TextureFilm(texture, 16, 16);

			idle = new Animation(2, true);
			idle.frames(frames, 0, 1, 2, 3);
			//it never moves or fights, but each slot must be its own animation
			run = idle.clone();
			attack = idle.clone();
			//the cage opening must finish, or the sprite never fades out
			die = new Animation(8, false);
			die.frames(frames, 0, 1, 2, 3);

			play(idle);
		}
	}

	public static class DemonLordSprite extends MobSprite {

		private Animation inhale;
		private Animation breath;

		private ArrayList<Emitter> warnings = new ArrayList<>();

		public DemonLordSprite() {
			super();
			texture(DIR + "ice_demon_lord.png");
			TextureFilm frames = new TextureFilm(texture, 20, 20);

			idle = new Animation(3, true);
			idle.frames(frames, 0, 0, 0, 1);
			run = new Animation(10, true);
			run.frames(frames, 2, 3, 4, 5);
			attack = new Animation(14, false);
			attack.frames(frames, 6, 7, 8);
			inhale = new Animation(6, true);
			inhale.frames(frames, 9, 10);
			breath = new Animation(12, false);
			breath.frames(frames, 11, 11, 11, 11);
			die = new Animation(8, false);
			die.frames(frames, 12, 13, 14);

			play(idle);
		}

		//frost gathers over every cell the coming breath will cover, each one marked until it lands
		public void inhale(Collection<Integer> cells, int turns) {
			play(inhale);
			for (int cell : cells) {
				GameScene.targetedCell(cell, turns);
				Emitter e = CellEmitter.get(cell);
				e.pour(SnowParticle.FACTORY, 0.06f);
				warnings.add(e);
			}
			SpatialSound.play(Assets.Sounds.CHARGEUP, ch, 1f, 0.8f);
		}

		//each turn of the charge: the marks stay up and the frost thickens
		public void holdBreath(Collection<Integer> cells, int turns) {
			if (curAnim != inhale) play(inhale);
			for (int cell : cells) {
				GameScene.targetedCell(cell, turns);
				CellEmitter.get(cell).burst(SnowParticle.FACTORY, 2);
			}
			SpatialSound.play(Assets.Sounds.CHARGEUP, ch, 0.8f, 0.8f + 0.15f * (3 - turns));
		}

		//the release: every marked tile erupts in ice shards, snow and light
		public void breathe(Collection<Integer> cells) {
			play(breath);
			for (int cell : cells) {
				CellEmitter.center(cell).burst(SnowParticle.FACTORY, 24);
				CellEmitter.get(cell).burst(Speck.factory(Speck.LIGHT), 4);
				CellEmitter.center(cell).burst(Speck.factory(Speck.ROCK), 3);
				Splash.at(cell, 0xCFF2FF, 10);
			}
		}

		private void clearWarnings() {
			if (warnings == null) return; //null while the superclass constructor runs
			for (Emitter e : warnings) e.on = false;
			warnings.clear();
		}

		@Override
		public void play(Animation anim) {
			if (anim != inhale) clearWarnings();
			super.play(anim);
		}

		@Override
		public void onComplete(Animation anim) {
			super.onComplete(anim);
			if (anim == breath) idle();
		}

		@Override
		public int blood() {
			return 0xFF8FD8FF;
		}
	}
}
