/*
 * Shattered Lab, content pack "Antiworld: Mirror".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * MirrorSprites: the sheets of the amalgamic monsters and of You, rows of 16x16 frames with the fork's
 * animation tables (its MirrorSprites). A creature struck while standing shows a short hurt frame. You has one
 * sheet per form (the six heroes) and one for the second phase; struck, it sometimes flashes its eyes or teeth.
 * The ghoul's sheet is drawn on the game's ghoul sprite, so the game's ghoul code (which makes it crumple when
 * it falls) works with it; the fork changed its Ghoul class for that.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mirror;

import com.shatteredpixel.shatteredpixeldungeon.sprites.GhoulSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Random;

public class MirrorSprites {

	public static final String DIR = "sprites/packs/antiworld_mirror/";

	static MovieClip.Animation anim( TextureFilm f, int fps, boolean loop, int... frames ){
		MovieClip.Animation a = new MovieClip.Animation( fps, loop );
		Object[] keys = new Object[frames.length];
		for (int i = 0; i < frames.length; i++) keys[i] = frames[i];
		a.frames( f, keys );
		return a;
	}

	static int[] f( int... frames ){
		return frames;
	}

	public static abstract class Amalgam extends MobSprite {

		protected Animation hurt, eyes, teeth;

		//idle, run, attack, die, hurt and cast (zap) frames
		protected void sheet( String name, int[] i, int[] r, int[] a, int[] d, int[] h, int[] c ){
			texture( DIR + name + ".png" );
			TextureFilm film = new TextureFilm( texture, 16, 16 );
			idle = anim( film, 6, true, i );
			run = anim( film, 12, true, r );
			attack = anim( film, 12, false, a );
			die = anim( film, 9, false, d );
			hurt = anim( film, 14, false, h );
			zap = anim( film, 12, false, c );
			play( idle );
		}

		@Override
		public void flash(){
			super.flash();
			if (curAnim == idle && ch != null && ch.isAlive()) play( hurt );
		}

		@Override
		public void onComplete( Animation anim ){
			if (anim != null && (anim == hurt || anim == eyes || anim == teeth)){
				idle();
				return;
			}
			super.onComplete( anim );
		}
	}

	public static class Snake extends Amalgam {
		public Snake(){
			sheet( "amalgam_snake", f( 0, 1, 2, 3 ), f( 4, 5, 6, 7 ), f( 8, 9, 10, 9, 0 ), f( 11, 12, 13, 15 ), f( 14, 0 ), f( 8, 9, 10, 9, 0 ) );
		}
	}

	public static class Thief extends Amalgam {
		public Thief(){
			sheet( "amalgam_thief", f( 0, 1 ), f( 0, 2, 3, 4 ), f( 10, 11, 12, 0 ), f( 5, 6, 7, 8, 9, 14 ), f( 13, 0 ), f( 10, 11, 12, 0 ) );
		}
	}

	public static class Warlock extends Amalgam {
		public Warlock(){
			sheet( "amalgam_warlock", f( 0, 1 ), f( 0, 2, 3, 4 ), f( 0, 5, 6 ), f( 7, 8, 9, 10, 12 ), f( 11, 0 ), f( 0, 5, 6 ) );
		}
	}

	public static class Eye extends Amalgam {

		private final Animation charging;

		public Eye(){
			sheet( "amalgam_eye", f( 0, 1, 2 ), f( 5, 6 ), f( 4, 3 ), f( 7, 8, 9, 11 ), f( 10, 0 ), f( 4, 3 ) );
			charging = anim( new TextureFilm( texture, 16, 16 ), 10, true, 3, 4 );
		}

		public void chargeArt(){
			play( charging );
		}
	}

	public static class Ghost extends Amalgam {
		public Ghost(){
			sheet( "amalgam_ghost", f( 0, 1 ), f( 0, 1 ), f( 0, 2, 3 ), f( 0, 4, 5, 6, 7, 9 ), f( 8, 0 ), f( 0, 2, 3 ) );
		}
	}

	public static class Bee extends Amalgam {
		public Bee(){
			sheet( "amalgam_bee", f( 0, 1, 2 ), f( 0, 1, 2 ), f( 3, 4, 5, 6 ), f( 7, 8, 9, 10, 12 ), f( 11, 0 ), f( 3, 4, 5, 6 ) );
		}
	}

	//the amalgamic ghoul, on the game's ghoul sprite (Ghoul casts its sprite to GhoulSprite)
	public static class Ghoul extends GhoulSprite {

		private final Animation hurt, crumple;

		public Ghoul(){
			super();
			texture( DIR + "amalgam_ghoul.png" );
			TextureFilm film = new TextureFilm( texture, 16, 16 );
			idle = anim( film, 6, true, 0, 1 );
			run = anim( film, 12, true, 2, 3, 4, 5, 6, 7 );
			attack = anim( film, 12, false, 0, 8, 9 );
			die = anim( film, 9, false, 0, 10, 11, 12, 13, 15 );
			hurt = anim( film, 14, false, 14, 0 );
			zap = anim( film, 12, false, 0, 8, 9 );
			crumple = anim( film, 12, false, 0, 10, 11, 12, 13 );
			play( idle );
		}

		@Override
		public void crumple(){
			hideEmo();
			processStateRemoval( State.PARALYSED );
			play( crumple );
		}

		@Override
		public void flash(){
			super.flash();
			if (curAnim == idle && ch != null && ch.isAlive()) play( hurt );
		}

		@Override
		public void onComplete( Animation anim ){
			if (anim != null && anim == hurt){
				idle();
				return;
			}
			super.onComplete( anim );
		}
	}

	//You: forms 0 to 5 are the warrior, mage, rogue, huntress, duelist and cleric; 6 is the second phase
	public static class You extends Amalgam {

		public static final int PHASE_2 = 6;
		public static final String[] FORMS = { "warrior", "mage", "rogue", "huntress", "duelist", "cleric" };

		private int last = -1;
		private boolean melting, hidden;

		public You(){
			form( 0 );
		}

		public void form( int f ){
			if (f == last) return;
			melting = false;
			last = f;
			if (f == PHASE_2){
				sheet( "you_phase2", f( 0, 1, 2, 3 ), f( 1, 2, 3, 0 ), f( 2, 3, 1 ), f( 8, 9 ), f( 4, 5, 0 ), f( 2, 3, 1 ) );
			} else {
				sheet( "you_" + FORMS[f], f( 0, 1 ), f( 2, 3, 4, 5, 6, 7 ), f( 13, 14, 15, 0 ), f( 8, 9, 10, 11, 12 ), f( 21, 22, 0 ), f( 16, 17, 16, 17 ) );
			}
			TextureFilm film = new TextureFilm( texture, 16, 16 );
			eyes = anim( film, 12, false, f == PHASE_2 ? 6 : 23, 0 );
			teeth = anim( film, 12, false, f == PHASE_2 ? 7 : 24, 0 );
		}

		public int form(){
			return last;
		}

		//the false death: the death frames, then gone until the second phase
		public void falseDeath(){
			melting = true;
			play( die );
		}

		public boolean hidden(){
			return hidden;
		}

		//hidden through the pause between the phases (or right away, after loading)
		public void hide(){
			hidden = true;
			visible = false;
		}

		public void reappear(){
			hidden = false;
			melting = false;
			visible = true;
			idle();
			flash();
		}

		@Override
		public void update(){
			//the scene shows every creature in the hero's sight again after each move
			if (hidden) visible = false;
			super.update();
		}

		@Override
		public void onComplete( Animation anim ){
			if (melting && anim == die){
				melting = false;
				hide();
				return;
			}
			super.onComplete( anim );
		}

		@Override
		public void flash(){
			if (curAnim == idle && ch != null && ch.isAlive() && Random.Int( 3 ) == 0){
				play( Random.Int( 2 ) == 0 ? eyes : teeth );
			} else {
				super.flash();
			}
		}
	}
}
