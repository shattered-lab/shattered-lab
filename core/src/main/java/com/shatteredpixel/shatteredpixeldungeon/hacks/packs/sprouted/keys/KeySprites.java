/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the sprites of the key levels' monsters, frames as in the fork's ForestProtectorSprite (shared by the four
 * protectors; the Chasm's FlyingProtectorSprite and SentinelSprite have the same frames), AlbinoPiranhaSprite
 * and GoldThiefSprite. The protector's zap draws a lightning bolt, as DM100Sprite does in 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

public class KeySprites {

	public static class Protector extends MobSprite {

		public Protector() {
			this( KeySheet.DEW_PROTECTOR );
		}

		//the Chasm's flying protector and sentinel have the same frames on their own sheets
		protected Protector( String sheet ) {
			super();

			texture( sheet );

			TextureFilm frames = new TextureFilm( texture, 12, 15 );

			idle = new Animation( 2, true );
			idle.frames( frames, 0, 0, 0, 0, 0, 1, 1 );

			run = new Animation( 15, true );
			run.frames( frames, 2, 3, 4, 5, 6, 7 );

			attack = new Animation( 12, false );
			attack.frames( frames, 8, 9, 10 );

			zap = attack.clone();

			die = new Animation( 5, false );
			die.frames( frames, 11, 12, 13, 14, 15, 15 );

			play( idle );
		}

		@Override
		public void zap( int cell ) {
			Char enemy = Actor.findChar( cell );
			Callback next = new Callback() {
				@Override
				public void call() {
					ch.next();
				}
			};
			if (enemy != null && enemy.sprite != null) {
				parent.add( new Lightning( center(), enemy.sprite.destinationCenter(), next ) );
			} else {
				parent.add( new Lightning( center(), cell, next ) );
			}
			Sample.INSTANCE.play( Assets.Sounds.LIGHTNING );

			super.zap( ch.pos );
			turnTo( ch.pos, cell );
		}

		@Override
		public int blood() {
			return 0xFFcdcdb7;
		}
	}

	//the fork's FlyingProtectorSprite
	public static class FlyingProtector extends Protector {

		public FlyingProtector() {
			super( KeySheet.FLYING_PROTECTOR );
		}
	}

	//the fork's SentinelSprite: the protector's frames, no bolt
	public static class Sentinel extends Protector {

		public Sentinel() {
			super( KeySheet.SENTINEL );
		}
	}

	public static class AlbinoPiranha extends MobSprite {

		public AlbinoPiranha() {
			super();

			renderShadow = false;
			perspectiveRaise = 0.2f;

			texture( KeySheet.ALBINO_PIRANHA );

			TextureFilm frames = new TextureFilm( texture, 12, 16 );

			idle = new Animation( 8, true );
			idle.frames( frames, 0, 1, 2, 1 );

			run = new Animation( 20, true );
			run.frames( frames, 0, 1, 2, 1 );

			attack = new Animation( 20, false );
			attack.frames( frames, 3, 4, 5, 6, 7, 8, 9, 10, 11 );

			die = new Animation( 4, false );
			die.frames( frames, 12, 13, 14 );

			play( idle );
		}

		@Override
		public void link( Char ch ) {
			super.link( ch );
			renderShadow = false;
		}

		@Override
		public void onComplete( Animation anim ) {
			super.onComplete( anim );
			if (anim == attack) {
				GameScene.ripple( ch.pos );
			}
		}
	}

	public static class GoldThief extends MobSprite {

		public GoldThief() {
			super();

			texture( KeySheet.GOLD_THIEF );
			TextureFilm film = new TextureFilm( texture, 12, 13 );

			idle = new Animation( 1, true );
			idle.frames( film, 0, 0, 0, 1, 0, 0, 0, 0, 1 );

			run = new Animation( 15, true );
			run.frames( film, 0, 0, 2, 3, 3, 4 );

			die = new Animation( 10, false );
			die.frames( film, 5, 6, 7, 8, 9 );

			attack = new Animation( 12, false );
			attack.frames( film, 10, 11, 12, 0 );

			idle();
		}
	}
}
