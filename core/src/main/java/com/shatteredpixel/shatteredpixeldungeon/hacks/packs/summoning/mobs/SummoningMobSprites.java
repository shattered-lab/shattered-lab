/*
 * Shattered Lab, content pack "Summoning: monsters".
 * Sprite classes of its monsters: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

public class SummoningMobSprites {

	public static final String DIR = "sprites/packs/summoning_mobs/";

	public static class DogSprite extends MobSprite {
		public DogSprite() {
			super();
			texture( DIR + "doggy.png" );
			TextureFilm frames = new TextureFilm( texture, 16, 15 );
			idle = new Animation( 2, true );
			idle.frames( frames, 0, 0, 0, 1 );
			run = new Animation( 10, true );
			run.frames( frames, 6, 7, 8, 9, 10 );
			attack = new Animation( 18, false );
			attack.frames( frames, 2, 3, 4, 5, 0 );
			die = new Animation( 10, false );
			die.frames( frames, 11, 12, 13, 14 );
			play( idle );
		}
	}

	public static class ExplodingTNTSprite extends MobSprite {
		public ExplodingTNTSprite() {
			super();
			texture( DIR + "explodingmouse.png" );
			TextureFilm frames = new TextureFilm( texture, 16, 15 );
			idle = new Animation( 2, true );
			idle.frames( frames, 0, 0, 0, 1 );
			run = new Animation( 10, true );
			run.frames( frames, 6, 7, 8, 9, 10 );
			attack = new Animation( 15, false );
			attack.frames( frames, 2, 3, 4, 5, 0 );
			zap = attack.clone();
			die = new Animation( 10, false );
			die.frames( frames, 11, 12, 13, 14 );
			play( idle );
		}

		//throws the bomb to the cell
		@Override
		public void zap( int cell ) {
			turnTo( ch.pos, cell );
			play( zap );
			((MissileSprite) parent.recycle( MissileSprite.class )).reset( this, cell, new RatBomb(), new Callback() {
				@Override
				public void call() {
					((ExplodingTNT) ch).onThrowComplete();
				}
			} );
		}

		@Override
		public void onComplete( Animation anim ) {
			if (anim == zap) {
				idle();
			}
			super.onComplete( anim );
		}
	}

	public static class DwarfGuardSprite extends MobSprite {
		public DwarfGuardSprite() {
			super();
			texture( DIR + "guardian_dwarf.png" );
			TextureFilm frames = new TextureFilm( texture, 12, 16 );
			idle = new Animation( 2, true );
			idle.frames( frames, 0, 0, 0, 1, 0, 0, 1, 1 );
			run = new Animation( 17, true );
			run.frames( frames, 2, 3, 4, 5, 6, 7 );
			attack = new Animation( 15, false );
			attack.frames( frames, 8, 9, 10 );
			die = new Animation( 8, false );
			die.frames( frames, 11, 12, 13, 14 );
			play( idle );
		}

		@Override
		public void play( Animation anim ) {
			if (anim == die) {
				emitter().burst( ShadowParticle.UP, 4 );
			}
			super.play( anim );
		}
	}

	public static class WardingWraithSprite extends MobSprite {
		public WardingWraithSprite() {
			super();
			texture( DIR + "attunement_spirit.png" );
			TextureFilm frames = new TextureFilm( texture, 12, 14 );
			idle = new Animation( 8, true );
			idle.frames( frames, 0, 0, 0, 0, 0, 0, 0, 1, 2 );
			run = new Animation( 12, true );
			run.frames( frames, 0, 3 );
			attack = new Animation( 12, false );
			attack.frames( frames, 4, 5, 6 );
			zap = attack.clone();
			die = new Animation( 15, false );
			die.frames( frames, 7, 8, 9, 10, 11, 12, 13, 12 );
			play( idle );
		}

		@Override
		public void zap( int cell ) {
			turnTo( ch.pos, cell );
			play( zap );
			MagicMissile.boltFromChar( parent, MagicMissile.BEACON, this, cell, new Callback() {
				@Override
				public void call() {
					((WardingWraith) ch).onZapComplete();
				}
			} );
			Sample.INSTANCE.play( Assets.Sounds.ZAP );
		}

		@Override
		public void onComplete( Animation anim ) {
			if (anim == zap) {
				idle();
			}
			super.onComplete( anim );
		}

		@Override
		public int blood() {
			return 0xFFFFFFFF;
		}
	}
}
