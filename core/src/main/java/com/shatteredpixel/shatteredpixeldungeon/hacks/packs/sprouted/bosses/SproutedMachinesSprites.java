/*
 * Shattered Lab. Sprites from Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later),
 * a fork of Shattered Pixel Dungeon 0.2.4c.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;

public final class SproutedMachinesSprites {

	private static final String DIR = "sprites/packs/sprouted_bosses/";

	public static class DM extends MobSprite {
		public DM(){
			texture(DIR + "sprouted_dm300.png");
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

		public void lightning(int cell, Callback callback){
			turnTo(ch.pos, cell);
			play(zap);
			parent.add(new Lightning(ch.pos, cell, () -> { if (curAnim == zap) idle(); callback.call(); }));
		}

		@Override
		public synchronized void onComplete(Animation anim){
			super.onComplete(anim);
			if (anim == die) emitter().burst(Speck.factory(Speck.WOOL), 15);
		}

		@Override public int blood(){ return 0xFFFFFF88; }
	}

	public static class Tower extends MobSprite {
		public Tower(){
			texture(DIR + "sprouted_tower.png");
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
