// SPDX-License-Identifier: GPL-3.0-or-later
// Frame bindings from Antiworld Pixel Dungeon. Vanilla sprites remain untouched.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.server;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.sprites.*;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

public final class ServerSprites {
	public static final String DIR = "sprites/packs/antiworld_regions/server/";
	private ServerSprites() {}

	private static MobSprite.Animation anim(TextureFilm film, int fps, boolean repeat, int... frames) {
		Object[] indices = new Object[frames.length];
		for (int i = 0; i < frames.length; i++) indices[i] = frames[i];
		return new MobSprite.Animation(fps, repeat).frames(film, indices);
	}

	public static class Junior extends GhoulSprite {
		private final Animation ownCrumple;
		public Junior() {
			texture(DIR + "dwarf_junior.png");
			TextureFilm film = new TextureFilm(texture, 16, 16);
			idle = anim(film, 2, true, 0, 1);
			run = anim(film, 12, true, 2, 3, 4, 5);
			attack = anim(film, 12, false, 6, 7);
			ownCrumple = anim(film, 15, false, 8, 9, 10, 11);
			die = anim(film, 15, false, 8, 9, 10, 11);
			idle();
		}
		@Override public void crumple() {
			hideEmo();
			processStateRemoval(State.PARALYSED);
			play(ownCrumple);
		}
		@Override public void die() {
			if (curAnim == ownCrumple) die.frames[0] = die.frames[1] = die.frames[2] = die.frames[3];
			super.die();
		}
	}

	public static class Sysadmin extends MobSprite {
		public Sysadmin() {
			texture(DIR + "dwarf_sysadmin.png");
			TextureFilm film = new TextureFilm(texture, 16, 16);
			idle = anim(film, 2, true, 0, 1);
			run = anim(film, 15, true, 2, 3, 4, 5);
			attack = anim(film, 12, false, 6, 7);
			zap = attack.clone();
			die = anim(film, 15, false, 8, 9, 10, 11);
			idle();
		}
		@Override public void zap(int cell) {
			super.zap(cell);
			if (ch instanceof ServerMobs.Sysadmin) {
				if (parent != null) {
					parent.add(new Lightning(ch.pos, cell, ((ServerMobs.Sysadmin) ch)::onZapComplete));
					Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
				} else ((ServerMobs.Sysadmin) ch).onZapComplete();
			}
		}
		@Override public void onComplete(Animation anim) {
			if (anim == zap) idle();
			super.onComplete(anim);
		}
	}

	private abstract static class MonkBase extends MobSprite {
		private final Animation kick;
		private final float chance;
		MonkBase(boolean senior) {
			texture(DIR + "server_monk.png");
			TextureFilm film = new TextureFilm(texture, 15, 14);
			if (senior) {
				idle = anim(film, 6, true, 18, 17, 18, 19);
				run = anim(film, 15, true, 28, 29, 30, 31, 32, 33);
				attack = anim(film, 12, false, 20, 21, 20, 21);
				kick = anim(film, 10, false, 22, 23, 22);
				die = anim(film, 15, false, 18, 24, 25, 25, 26, 27);
				chance = 0.3f;
			} else {
				idle = anim(film, 6, true, 1, 0, 1, 2);
				run = anim(film, 15, true, 11, 12, 13, 14, 15, 16);
				attack = anim(film, 12, false, 3, 4, 3, 4);
				kick = anim(film, 10, false, 5, 6, 5);
				die = anim(film, 15, false, 1, 7, 8, 8, 9, 10);
				chance = 0.5f;
			}
			idle();
		}
		@Override public void attack(int cell) {
			super.attack(cell);
			if (Random.Float() < chance) play(kick);
		}
		@Override public void onComplete(Animation anim) {
			super.onComplete(anim == kick ? attack : anim);
		}
	}
	public static class Monk extends MonkBase { public Monk() { super(false); } }
	public static class Senior extends MonkBase { public Senior() { super(true); } }

	public static class Marvel extends GolemSprite {
		private final Animation off;
		public Marvel() {
			texture(DIR + "robotic_marvel.png");
			TextureFilm film = new TextureFilm(texture, 24, 24);
			idle = anim(film, 4, true, 0, 1);
			run = anim(film, 12, true, 2, 3, 4, 5);
			attack = anim(film, 10, false, 6, 7);
			zap = attack.clone();
			die = anim(film, 15, false, 10, 11, 12, 13);
			off = anim(film, 1, true, 9);
			idle();
		}
		@Override public void idle() {
			if (off != null && ch instanceof ServerMobs.Marvel && !((ServerMobs.Marvel) ch).powered()) play(off);
			else super.idle();
		}
	}

	private abstract static class Sheet extends MobSprite {
		Sheet(String name, int size, int[] idleFrames, int[] moveFrames, int[] attackFrames, int[] deathFrames) {
			texture(DIR + name + ".png");
			TextureFilm film = new TextureFilm(texture, size, size);
			idle = anim(film, 3, true, idleFrames);
			run = anim(film, 10, true, moveFrames);
			attack = anim(film, 10, false, attackFrames);
			die = anim(film, 8, false, deathFrames);
			idle();
		}
	}
	public static class Robot extends Sheet {
		public Robot() { super("junior_robot", 16, new int[]{0,1}, new int[]{2,3,4,5}, new int[]{6,7}, new int[]{10,11,12,13}); }
	}
	public static class Server extends Sheet {
		public Server() { super("dwarf_server", 32, new int[]{0,1}, new int[]{0,1}, new int[]{2,3}, new int[]{6,7,8,9}); }
	}
	public static class TeamLead extends Sheet {
		public TeamLead() { super("dwarf_teamlead", 16, new int[]{0,1}, new int[]{2,3,4,5}, new int[]{6,7}, new int[]{8,9,10,11}); }
	}
}
