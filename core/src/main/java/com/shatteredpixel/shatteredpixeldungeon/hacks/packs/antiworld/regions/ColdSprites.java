// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

public final class ColdSprites {
	public static final String DIR = "sprites/packs/antiworld_regions/";

	public static class Golem extends MobSprite {
		private Boolean mobile;
		public Golem() { texture(DIR + "ice_golem.png"); setMobile(false); }
		@Override public void linkVisuals(Char ch) {
			super.linkVisuals(ch);
			if (ch instanceof IceGolem) setMobile(((IceGolem) ch).mobilePhase());
		}
		void setMobile(boolean value) {
			if (mobile != null && mobile == value) return;
			mobile = value;
			int f = value ? 6 : 0;
			TextureFilm frames = new TextureFilm(texture, 16, 16);
			idle = new Animation(3, true).frames(frames, f);
			run = new Animation(10, true).frames(frames, f, f + 1, f, f + 2);
			attack = new Animation(12, false).frames(frames, f, f + 3, f);
			die = new Animation(10, false).frames(frames, f, f + 4, f + 5);
			play(idle);
		}
	}

	public static class Frames extends MobSprite {
		protected TextureFilm frames;
		protected Frames(String name) { texture(DIR + name + ".png"); frames = new TextureFilm(texture, 16, 16); }
		protected Animation frames(int fps, boolean loop, Integer... count) {
			return new Animation(fps, loop).frames(frames, (Object[]) count);
		}
		protected void common() { idle = frames(3, true, 0); run = frames(8, true, 0,1,0,2); attack = frames(12,false,0,3,0); die = frames(10,false,0,4,5); play(idle); }
	}
	public static class Gnoll extends Frames { public Gnoll() { super("stiff_gnoll"); common(); } }
	public static class Slime extends Frames { public Slime() { super("frozen_slime"); common(); } }
	public static class Skeleton extends Frames {
		public Skeleton() { super("chained_skeleton_npc"); idle=frames(2,true,0,0,0,1); run=idle.clone(); attack=frames(4,false,0,2,0); die=frames(8,false,3,4,5,6); play(idle); }
	}
	public static class Rat extends Frames {
		public Rat() { super("frozen_rat"); idle=frames(2,true,0,0,0,1); run=frames(6,true,6,7,8,9,10); attack=frames(12,false,2,3,4,5,0); die=frames(10,false,11,12,13,14); play(idle); }
	}
	public static class Trickster extends Frames {
		public Trickster() { super("petrified_trickster"); idle=frames(2,true,0,0,1,0); run=idle.clone(); attack=frames(10,false,7,3,0); die=frames(10,false,4,5,6); play(idle); }
	}
	public static class Crab extends Frames {
		public Crab() { super("steel_crab"); idle=frames(5,true,0,1,0,2); run=frames(10,true,3,4,5,6); attack=frames(5,false,0,1,0,2); die=frames(12,false,10,11,12,13); play(idle); }
	}
}
