/*
 * Shattered Lab. Sprites from Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later),
 * a fork of Shattered Pixel Dungeon 0.2.4c.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

public final class SproutedCourtSprites {

	private static final String DIR = "sprites/packs/sprouted_bosses/";

	public static class King extends MobSprite {
		public King(){
			texture(DIR + "sprouted_king.png");
			TextureFilm frames = new TextureFilm(texture, 16, 16);
			idle = new Animation(12, true);
			idle.frames(frames, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 2);
			run = new Animation(15, true);
			run.frames(frames, 3, 4, 5, 6, 7, 8);
			attack = new Animation(15, false);
			attack.frames(frames, 9, 10, 11);
			die = new Animation(8, false);
			die.frames(frames, 12, 13, 14, 15);
			play(idle);
		}
	}

	public static class Undead extends MobSprite {
		public Undead(){
			texture(DIR + "sprouted_undead.png");
			TextureFilm frames = new TextureFilm(texture, 12, 16);
			idle = new Animation(12, true);
			idle.frames(frames, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 2, 3);
			run = new Animation(15, true);
			run.frames(frames, 4, 5, 6, 7, 8, 9);
			attack = new Animation(15, false);
			attack.frames(frames, 14, 15, 16);
			die = new Animation(12, false);
			die.frames(frames, 10, 11, 12, 13);
			play(idle);
		}

		@Override
		public void die(){
			super.die();
			if (Dungeon.level.heroFOV[ch.pos]) emitter().burst(Speck.factory(Speck.BONE), 3);
		}

		@Override public int blood(){ return 0xFFCCCCCC; }
	}

	public static class Tomb extends MobSprite {
		public Tomb(){
			texture(DIR + "sprouted_king_tomb.png");
			TextureFilm frames = new TextureFilm(texture, 16, 16);
			idle = new Animation(10, true);
			idle.frames(frames, 0);
			run = idle.clone();
			attack = idle.clone();
			die = new Animation(10, false);
			die.frames(frames, 0);
			play(idle);
		}
	}
}
