/*
 * Shattered Lab, content pack "Warped: monsters I".
 * Sprite classes of its monsters: from Warped Pixel Dungeon (GabriWar, GPLv3), whose art came partly
 * from Unleashed Pixel Dungeon and Remixed Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Shuriken;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

public class MobsASprites {

	public static final String DIR = "sprites/packs/warped_mobs_a/";

	public static class BrownBatSprite extends MobSprite {
		public BrownBatSprite() {
			super();
			texture( DIR + "brown_bat.png" );
			TextureFilm frames = new TextureFilm( texture, 15, 15 );
			idle = new Animation( 8, true );
			idle.frames( frames, 0, 1 );
			run = new Animation( 12, true );
			run.frames( frames, 0, 1 );
			attack = new Animation( 12, false );
			attack.frames( frames, 2, 3, 0, 1 );
			die = new Animation( 12, false );
			die.frames( frames, 4, 5, 6 );
			play( idle );
		}
	}

	public static class GreyRatSprite extends MobSprite {
		public GreyRatSprite() {
			super();
			texture( DIR + "grey_rat.png" );
			TextureFilm frames = new TextureFilm( texture, 16, 15 );
			idle = new Animation( 2, true );
			idle.frames( frames, 0, 0, 0, 1 );
			run = new Animation( 10, true );
			run.frames( frames, 6, 7, 8, 9, 10 );
			attack = new Animation( 15, false );
			attack.frames( frames, 2, 3, 4, 5 );
			die = new Animation( 10, false );
			die.frames( frames, 11, 12, 13, 14 );
			play( idle );
		}
	}

	public static class GnollArcherSprite extends MobSprite {
		private Animation cast;

		public GnollArcherSprite() {
			super();
			texture( DIR + "gnoll_archer.png" );
			TextureFilm frames = new TextureFilm( texture, 12, 15 );
			idle = new Animation( 2, true );
			idle.frames( frames, 0, 0, 0, 1, 0, 0, 1, 1 );
			run = new Animation( 12, true );
			run.frames( frames, 4, 5, 6, 7 );
			attack = new Animation( 12, false );
			attack.frames( frames, 2, 3, 0 );
			cast = attack.clone();
			die = new Animation( 12, false );
			die.frames( frames, 8, 9, 10 );
			play( idle );
		}

		@Override
		public void attack( int cell ) {
			if (!Dungeon.level.adjacent( cell, ch.pos )) {
				((MissileSprite) parent.recycle( MissileSprite.class )).reset( this, cell, new Dart(), new Callback() {
					@Override
					public void call() {
						ch.onAttackComplete();
					}
				} );
				play( cast );
				turnTo( ch.pos, cell );
			} else {
				super.attack( cell );
			}
		}
	}

	public static class FossilSkeletonSprite extends MobSprite {
		public FossilSkeletonSprite() {
			super();
			texture( DIR + "fossil_skeleton.png" );
			TextureFilm frames = new TextureFilm( texture, 12, 15 );
			idle = new Animation( 12, true );
			idle.frames( frames, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 2, 3 );
			run = new Animation( 15, true );
			run.frames( frames, 4, 5, 6, 7, 8, 9 );
			attack = new Animation( 15, false );
			attack.frames( frames, 14, 15, 16 );
			die = new Animation( 12, false );
			die.frames( frames, 10, 11, 12, 13 );
			play( idle );
		}

		@Override
		public void die() {
			super.die();
			if (Dungeon.level.heroFOV[ch.pos]) {
				emitter().burst( Speck.factory( Speck.BONE ), 6 );
			}
		}

		@Override
		public int blood() {
			return 0xFFcccccc;
		}
	}

	public static class AssassinSprite extends MobSprite {
		private Animation cast;

		public AssassinSprite() {
			super();
			texture( DIR + "assassin.png" );
			TextureFilm frames = new TextureFilm( texture, 14, 16 );
			idle = new Animation( 2, true );
			idle.frames( frames, 0, 0, 0, 1 );
			run = new Animation( 15, false );
			run.frames( frames, 2, 3, 4, 5, 0 );
			attack = new Animation( 15, false );
			attack.frames( frames, 6, 7, 7, 0 );
			cast = attack.clone();
			die = new Animation( 8, false );
			die.frames( frames, 8, 9, 10, 10 );
			play( run.clone() );
		}

		@Override
		public void attack( int cell ) {
			if (!Dungeon.level.adjacent( cell, ch.pos )) {
				((MissileSprite) parent.recycle( MissileSprite.class )).reset( ch.pos, cell, new Shuriken(), new Callback() {
					@Override
					public void call() {
						ch.onAttackComplete();
					}
				} );
				play( cast );
				turnTo( ch.pos, cell );
			} else {
				super.attack( cell );
			}
		}

		@Override
		public void onComplete( Animation anim ) {
			if (anim == run) {
				isMoving = false;
				idle();
			} else {
				super.onComplete( anim );
			}
		}
	}

	public static class BrokenRobotSprite extends MobSprite {
		private int attackPos;

		public BrokenRobotSprite() {
			super();
			texture( DIR + "broken_robot.png" );
			TextureFilm frames = new TextureFilm( texture, 16, 18 );
			idle = new Animation( 2, true );
			idle.frames( frames, 0, 1, 0, 1 );
			run = new Animation( 12, true );
			run.frames( frames, 2, 3, 4, 5, 6, 7 );
			attack = new Animation( 8, false );
			attack.frames( frames, 8, 9 );
			die = new Animation( 8, false );
			die.frames( frames, 10, 11, 12, 13 );
			play( idle );
		}

		@Override
		public void attack( int cell ) {
			attackPos = cell;
			turnTo( ch.pos, cell );
			super.attack( cell );
		}

		@Override
		public void onComplete( Animation anim ) {
			if (anim == attack && parent != null && ch != null
					&& (Dungeon.level.heroFOV[ch.pos] || Dungeon.level.heroFOV[attackPos])) {
				parent.add( new Beam.DeathRay( center(), com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap.raisedTileCenterToWorld( attackPos ) ) );
			}
			super.onComplete( anim );
		}
	}

	public static class ClayGolemSprite extends MobSprite {
		public ClayGolemSprite() {
			super();
			texture( DIR + "clay_golem.png" );
			TextureFilm frames = new TextureFilm( texture, 16, 16 );
			idle = new Animation( 4, true );
			idle.frames( frames, 0, 1 );
			run = new Animation( 12, true );
			run.frames( frames, 2, 3, 4, 3 );
			attack = new Animation( 10, false );
			attack.frames( frames, 9, 10, 9 );
			die = new Animation( 15, false );
			die.frames( frames, 5, 6, 7, 8 );
			play( idle );
		}

		@Override
		public int blood() {
			return 0xFF9A5E34;
		}

		@Override
		public void onComplete( Animation anim ) {
			if (anim == die) {
				emitter().burst( Speck.factory( Speck.ROCK ), 5 );
			}
			super.onComplete( anim );
		}
	}

	public static class ChaosMageSprite extends MobSprite {
		public ChaosMageSprite() {
			super();
			texture( DIR + "chaos_mage.png" );
			TextureFilm frames = new TextureFilm( texture, 12, 14 );
			idle = new Animation( 8, true );
			idle.frames( frames, 0, 0, 0, 1, 0, 0, 1, 1 );
			run = new Animation( 12, true );
			run.frames( frames, 2, 3, 4, 5, 6, 7 );
			attack = new Animation( 12, false );
			attack.frames( frames, 8, 9, 10 );
			die = new Animation( 12, false );
			die.frames( frames, 11, 12, 13, 14 );
			play( idle );
		}

		@Override
		public void onComplete( Animation anim ) {
			if (anim == die) {
				emitter().burst( ElmoParticle.FACTORY, 4 );
			}
			super.onComplete( anim );
		}
	}

	public static class LostSoulSprite extends MobSprite {
		public LostSoulSprite() {
			super();
			texture( DIR + "lost_soul.png" );
			TextureFilm frames = new TextureFilm( texture, 12, 16 );
			idle = new Animation( 8, true );
			idle.frames( frames, 0, 1, 2, 3 );
			run = new Animation( 12, true );
			run.frames( frames, 0, 1, 2, 3 );
			attack = new Animation( 12, false );
			attack.frames( frames, 0, 4, 5, 6 );
			die = new Animation( 10, false );
			die.frames( frames, 8, 9, 10, 11 );
			play( idle );
		}

		@Override
		public void die() {
			super.die();
			if (Dungeon.level.heroFOV[ch.pos]) {
				emitter().burst( Speck.factory( Speck.BONE ), 6 );
			}
		}

		@Override
		public int blood() {
			return 0xFFcccccc;
		}
	}

	public static class DemonGooSprite extends MobSprite {
		public DemonGooSprite() {
			super();
			texture( DIR + "demon_goo.png" );
			TextureFilm frames = new TextureFilm( texture, 20, 14 );
			idle = new Animation( 10, true );
			idle.frames( frames, 2, 1, 0, 0, 1 );
			run = new Animation( 15, true );
			run.frames( frames, 3, 2, 1, 2 );
			attack = new Animation( 10, false );
			attack.frames( frames, 8, 9, 10 );
			die = new Animation( 10, false );
			die.frames( frames, 5, 6, 7 );
			play( idle );
		}

		@Override
		public int blood() {
			return 0xFF000000;
		}
	}

	public static class DwarfLichSprite extends MobSprite {
		public DwarfLichSprite() {
			super();
			texture( DIR + "dwarf_lich.png" );
			TextureFilm frames = new TextureFilm( texture, 12, 16 );
			idle = new Animation( 12, true );
			idle.frames( frames, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 2, 3 );
			run = new Animation( 15, true );
			run.frames( frames, 4, 5, 6, 7, 8, 9 );
			attack = new Animation( 15, false );
			attack.frames( frames, 14, 15, 16 );
			die = new Animation( 12, false );
			die.frames( frames, 10, 11, 12, 13 );
			play( idle );
		}

		@Override
		public int blood() {
			return 0xFF44FF22;
		}

		@Override
		public void attack( int cell ) {
			if (!Dungeon.level.adjacent( cell, ch.pos )) {
				turnTo( ch.pos, cell );
				PixelScene.shake( 3, 0.7f );
				if (Dungeon.level.heroFOV[cell]) {
					CellEmitter.center( cell ).start( Speck.factory( Speck.RATTLE ), 0.1f, 3 );
					CellEmitter.center( cell ).start( Speck.factory( Speck.ROCK ), 0.07f, 10 );
					SpatialSound.play( Assets.Sounds.BONES, cell );
				}
				play( attack );
			} else {
				super.attack( cell );
			}
		}
	}

	public static class BlueWraithSprite extends MobSprite {
		public BlueWraithSprite() {
			super();
			texture( DIR + "blue_wraith.png" );
			TextureFilm frames = new TextureFilm( texture, 14, 15 );
			idle = new Animation( 5, true );
			idle.frames( frames, 0, 1 );
			run = new Animation( 10, true );
			run.frames( frames, 0, 1 );
			attack = new Animation( 10, false );
			attack.frames( frames, 0, 2, 3 );
			die = new Animation( 8, false );
			die.frames( frames, 0, 4, 5, 6, 7 );
			play( idle );
		}

		@Override
		public int blood() {
			return 0x88000000;
		}
	}

	public static class GreyOniSprite extends MobSprite {
		private Animation kick;

		public GreyOniSprite() {
			super();
			texture( DIR + "grey_oni.png" );
			TextureFilm frames = new TextureFilm( texture, 15, 14 );
			idle = new Animation( 6, true );
			idle.frames( frames, 1, 0, 1, 2 );
			run = new Animation( 15, true );
			run.frames( frames, 11, 12, 13, 14, 15, 16 );
			attack = new Animation( 12, false );
			attack.frames( frames, 3, 4, 3, 4 );
			kick = new Animation( 10, false );
			kick.frames( frames, 5, 6, 5 );
			die = new Animation( 15, false );
			die.frames( frames, 1, 7, 8, 8, 9, 10 );
			play( idle );
		}

		@Override
		public void attack( int cell ) {
			super.attack( cell );
			if (Random.Float() < 0.5f) {
				play( kick );
			}
		}

		@Override
		public void onComplete( Animation anim ) {
			super.onComplete( anim == kick ? attack : anim );
		}
	}

	public static class ColdSpiritSprite extends MobSprite {
		public ColdSpiritSprite() {
			super();
			texture( DIR + "cold_spirit.png" );
			TextureFilm frames = new TextureFilm( texture, 16, 16 );
			idle = new Animation( 6, true );
			idle.frames( frames, 0, 1, 2 );
			run = new Animation( 8, true );
			run.frames( frames, 0, 1, 2 );
			attack = new Animation( 6, false );
			attack.frames( frames, 3, 2, 1 );
			die = new Animation( 10, false );
			die.frames( frames, 4, 5, 6, 7, 8, 9 );
			play( idle );
		}
	}

	public static class IceDemonSprite extends MobSprite {
		public IceDemonSprite() {
			super();
			texture( DIR + "ice_demon.png" );
			TextureFilm frames = new TextureFilm( texture, 16, 16 );
			idle = new Animation( 2, true );
			idle.frames( frames, 0, 1 );
			run = new Animation( 10, true );
			run.frames( frames, 2, 3, 4, 3 );
			attack = new Animation( 14, false );
			attack.frames( frames, 5, 6, 5 );
			die = new Animation( 10, false );
			die.frames( frames, 7, 8 );
			play( idle );
		}
	}

	public static class KoboldIcemancerSprite extends MobSprite {
		private Animation zap;

		public KoboldIcemancerSprite() {
			super();
			texture( DIR + "kobold_icemancer.png" );
			TextureFilm frames = new TextureFilm( texture, 12, 15 );
			idle = new Animation( 2, true );
			idle.frames( frames, 0, 0, 0, 1, 0, 0, 1, 1 );
			run = new Animation( 12, true );
			run.frames( frames, 4, 5, 6, 7 );
			attack = new Animation( 12, false );
			attack.frames( frames, 2, 3, 0 );
			zap = attack.clone();
			die = new Animation( 12, false );
			die.frames( frames, 8, 9, 10 );
			play( idle );
		}

		public void zap( int cell ) {
			turnTo( ch.pos, cell );
			play( zap );
			MagicMissile.boltFromChar( parent, MagicMissile.FROST, this, cell, new Callback() {
				@Override
				public void call() {
					((KoboldIcemancer) ch).onZapComplete();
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

	public static class LarvaSprite extends MobSprite {
		public LarvaSprite() {
			super();
			texture( DIR + "larva.png" );
			TextureFilm frames = new TextureFilm( texture, 12, 8 );
			idle = new Animation( 5, true );
			idle.frames( frames, 4, 4, 4, 4, 4, 5, 5 );
			run = new Animation( 12, true );
			run.frames( frames, 0, 1, 2, 3 );
			attack = new Animation( 15, false );
			attack.frames( frames, 6, 5, 7 );
			die = new Animation( 10, false );
			die.frames( frames, 8 );
			play( idle );
		}

		@Override
		public int blood() {
			return 0xFFbbcc66;
		}

		@Override
		public void die() {
			Splash.at( center(), blood(), 10 );
			super.die();
		}
	}
}
