/*
 * Shattered Lab, content pack "Sprouted: loose items".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the sprites of Mr Destructo and Mr Destructo 2.0 (F sprites/MrDestructoSprite, MrDestructo2dot0Sprite:
 * frames 16x18, the death ray drawn when the attack frames end), the seeking bombs (F SeekingBombSprite:
 * both bombs use its first row, as in the fork) and the rat boss (F RatBossSprite, frames 16x15).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;

public class ItemSprites {

	public static class MrDestructo extends MobSprite {

		private int zapPos;

		public MrDestructo() {
			this( ItemSheet.MR_DESTRUCTO );
		}

		protected MrDestructo( String sheet ) {
			super();

			texture( sheet );

			TextureFilm frames = new TextureFilm( texture, 16, 18 );

			idle = new Animation( 2, true );
			idle.frames( frames, 1, 2, 3, 4 );

			run = new Animation( 12, true );
			run.frames( frames, 2, 3, 4 );

			attack = new Animation( 8, false );
			attack.frames( frames, 1, 5 );

			zap = attack.clone();

			die = new Animation( 8, false );
			die.frames( frames, 1, 0, 6 );

			play( idle );
		}

		@Override
		public void zap( int pos ) {
			zapPos = pos;
			super.zap( pos );
		}

		@Override
		public void onComplete( Animation anim ) {
			super.onComplete( anim );

			if (anim == zap) {
				idle();
				Char target = Actor.findChar( zapPos );
				if (target != null && target.sprite != null) {
					parent.add( new Beam.DeathRay( center(), target.sprite.center() ) );
				} else {
					parent.add( new Beam.DeathRay( center(), DungeonTilemap.raisedTileCenterToWorld( zapPos ) ) );
				}
				Sample.INSTANCE.play( Assets.Sounds.RAY );
				if (ch instanceof com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items.MrDestructo) {
					((com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items.MrDestructo) ch).deathRay();
				}
				ch.next();
			}
		}
	}

	public static class MrDestructo2 extends MrDestructo {
		public MrDestructo2() {
			super( ItemSheet.MR_DESTRUCTO2 );
		}
	}

	public static class SeekingBomb extends MobSprite {

		public SeekingBomb() {
			super();

			texture( ItemSheet.SEEKING_BOMB_MOB );

			TextureFilm frames = new TextureFilm( texture, 16, 16 );

			idle = new Animation( 5, true );
			idle.frames( frames, 0, 0, 0, 0 );

			run = new Animation( 15, true );
			run.frames( frames, 1, 2, 3, 4 );

			attack = new Animation( 12, false );
			attack.frames( frames, 1, 2, 3 );

			die = new Animation( 12, false );
			die.frames( frames, 4, 4, 4, 4 );

			play( idle );
		}

		@Override
		public int blood() {
			return 0xFFFFEA80;
		}
	}

	public static class RatBoss extends MobSprite {

		public RatBoss() {
			super();

			texture( ItemSheet.RAT_BOSS );

			TextureFilm frames = new TextureFilm( texture, 16, 15 );

			idle = new Animation( 2, true );
			idle.frames( frames, 0, 0, 0, 1 );

			run = new Animation( 10, true );
			run.frames( frames, 6, 7, 8, 9, 10 );

			attack = new Animation( 15, false );
			attack.frames( frames, 2, 3, 4, 5, 0 );

			die = new Animation( 10, false );
			die.frames( frames, 11, 12, 13, 14 );

			play( idle );
		}
	}
}
