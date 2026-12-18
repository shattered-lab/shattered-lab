/*
 * Shattered Lab, content pack "Antiworld: Gnome Mines".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * GnomeSprites: the gnomes (rows of 16x16 frames: idle 0-1, run 2-5, attack 6-8, death 9-11, as the fork's
 * DinosaurSprite reads them), the rocker and the keykeeper (one frame each), and the optics: a prism, or a mirror
 * rock turned to its normal (a ghost mirror while it lasts only some turns), with no shadow.
 * Fork bug fixed: the optic's run and attack were its idle animation, so the optics never got a turn.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.gnomes;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

public final class GnomeSprites {

	private GnomeSprites(){}

	public static final String DIR = "sprites/packs/antiworld_gnomes/";

	private static MobSprite.Animation anim( TextureFilm f, int fps, boolean loop, Object... frames ){
		MobSprite.Animation a = new MobSprite.Animation( fps, loop );
		a.frames( f, frames );
		return a;
	}

	public static abstract class Gnome extends MobSprite {

		protected Gnome( String file, boolean still ){
			super();
			texture( DIR + file + ".png" );
			TextureFilm f = new TextureFilm( texture, 16, 16 );
			if (still){
				idle = anim( f, 3, true, 0 );
				run = anim( f, 10, true, 0 );
				attack = anim( f, 10, false, 0 );
				die = anim( f, 8, false, 0 );
			} else {
				idle = anim( f, 3, true, 0, 1 );
				run = anim( f, 10, true, 2, 3, 4, 5 );
				attack = anim( f, 10, false, 6, 7, 8 );
				die = anim( f, 8, false, 9, 10, 11 );
			}
			play( idle );
		}
	}

	public static class Scurrying extends Gnome {
		public Scurrying(){
			super( "gnome_scurrying", false );
		}
	}

	public static class Fat extends Gnome {
		public Fat(){
			super( "gnome_fat", false );
		}
	}

	public static class Tamer extends Gnome {
		public Tamer(){
			super( "gnome_tamer", false );
		}
	}

	public static class Wizard extends Gnome {
		public Wizard(){
			super( "gnome_wizard", false );
		}
	}

	public static class Rocker extends Gnome {
		public Rocker(){
			super( "gnome_rocker", true );
		}
	}

	public static class Keykeeper extends Gnome {
		public Keykeeper(){
			super( "gnome_keykeeper", true );
		}
	}

	public static class Optic extends MobSprite {

		public Optic(){
			super();
			look( "optical_prism.png", 0, 0 );
		}

		private void look( String file, int idleFrame, int dieFrame ){
			texture( DIR + file );
			TextureFilm f = new TextureFilm( texture, 16, 16 );
			idle = anim( f, 1, true, idleFrame );
			//fork bug: run and attack were the idle animation itself, so each finished idle loop ran
			//onAttackComplete and spent the optic's turn; it never acted and a ghost mirror never faded
			run = anim( f, 1, true, idleFrame );
			attack = anim( f, 1, false, idleFrame );
			die = anim( f, 1, false, dieFrame );
			play( idle );
		}

		@Override
		public void link( Char c ){
			super.link( c );
			if (c instanceof GnomeMobs.Optic && !((GnomeMobs.Optic) c).prism){
				GnomeMobs.Optic o = (GnomeMobs.Optic) c;
				look( o.ghost ? "ghost_mirror.png" : "mirror_rock.png", 3, 0 );
				origin.set( 8, 8 );
				angle = (float) o.normal;
				flipHorizontal = false;
			}
			renderShadow = false;
		}
	}
}
