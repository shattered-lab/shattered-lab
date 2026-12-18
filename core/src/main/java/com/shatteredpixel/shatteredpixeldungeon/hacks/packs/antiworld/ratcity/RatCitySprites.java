/*
 * Shattered Lab, content pack "Antiworld: Rat City".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * RatCitySprites: the sheets of the rat archer, the rat mage, the rat merchant and the Multirat, rows of
 * 16x16 frames in the fork's order (its RatArcherSprite, RatMageSprite, RatMerchantSprite, MultiratSprite).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity;

import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.Callback;

public class RatCitySprites {

	public static final String DIR = "sprites/packs/antiworld_ratcity/";

	private static MobSprite.Animation anim( TextureFilm f, int fps, boolean loop, Object... frames ){
		MobSprite.Animation a = new MobSprite.Animation( fps, loop );
		a.frames( f, frames );
		return a;
	}

	//an armed rat: a short hurt frame when struck while standing
	public static abstract class ArmedRat extends MobSprite {

		private final Animation hurt;

		protected ArmedRat( String file ){
			super();
			texture( DIR + file + ".png" );
			TextureFilm f = new TextureFilm( texture, 16, 16 );
			idle = anim( f, 3, true, 0, 1 );
			run = anim( f, 12, true, 2, 3, 4, 5, 6 );
			attack = anim( f, 10, false, 7, 8, 9 );
			zap = attack;
			die = anim( f, 10, false, 11, 12, 13, 14 );
			hurt = anim( f, 12, false, 10, 0 );
			play( idle );
		}

		@Override
		public void flash(){
			super.flash();
			if (curAnim == idle && ch != null && ch.isAlive()) play( hurt );
		}

		@Override
		public void onComplete( Animation anim ){
			if (anim == hurt){
				idle();
				return;
			}
			super.onComplete( anim );
		}
	}

	public static class Archer extends ArmedRat {
		public Archer(){
			super( "rat_archer" );
		}
	}

	public static class Mage extends ArmedRat {
		public Mage(){
			super( "rat_mage" );
		}
	}

	//only the merchant's poses are played; it fades away when it flees
	public static class Merchant extends MobSprite {

		public Merchant(){
			super();
			texture( DIR + "rat_merchant.png" );
			TextureFilm f = new TextureFilm( texture, 16, 16 );
			idle = anim( f, 4, true, 0, 0, 1, 2, 1 );
			run = idle.clone();
			attack = idle.clone();
			die = anim( f, 10, false, 12, 13, 14 );
			play( idle );
		}

		public void vanish(){
			if (parent == null){
				killAndErase();
				return;
			}
			parent.add( new AlphaTweener( this, 0, 0.35f ){
				@Override
				protected void onComplete(){
					Merchant.this.killAndErase();
					killAndErase();
				}
			} );
		}
	}

	//the boss: each skill has its own frames, played through special() with a callback
	public static class Multirat extends MobSprite {

		private final Animation hurt, bow, magic, prepare, air, land, summon, vanish;

		public Multirat(){
			super();
			texture( DIR + "multirat.png" );
			TextureFilm f = new TextureFilm( texture, 16, 16 );
			idle = anim( f, 3, true, 0, 1 );
			run = anim( f, 12, true, 2, 3, 4, 5, 6 );
			attack = anim( f, 10, false, 7, 8, 0 );
			die = anim( f, 10, false, 20, 21, 22 );
			bow = anim( f, 10, false, 9, 10, 0 );
			magic = anim( f, 10, false, 11, 12, 0 );
			zap = magic;
			prepare = anim( f, 8, false, 13, 13 );
			air = anim( f, 8, true, 14 );
			land = anim( f, 10, false, 15, 0 );
			summon = anim( f, 9, false, 16, 17, 0 );
			vanish = anim( f, 8, false, 18, 0 );
			hurt = anim( f, 12, false, 19, 0 );
			play( idle );
		}

		public void special( String action, int target, final Callback done ){
			turnTo( ch.pos, target );
			Animation a;
			switch (action){
				case "bow": a = bow; break;
				case "magic": a = magic; break;
				case "prepare": a = prepare; break;
				case "land": a = land; break;
				case "summon": a = summon; break;
				case "vanish": a = vanish; break;
				default: a = attack;
			}
			animCallback = () -> {
				idle();
				if (done != null) done.call();
			};
			play( a );
		}

		public void leap( int from, int to, Callback done ){
			play( air );
			jump( from, to, done );
		}

		@Override
		public void flash(){
			super.flash();
			if (curAnim == idle && ch != null && ch.isAlive()) play( hurt );
		}

		@Override
		public void onComplete( Animation anim ){
			if (anim == hurt){
				idle();
				return;
			}
			super.onComplete( anim );
		}
	}
}
