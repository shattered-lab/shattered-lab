/*
 * Shattered Lab, content pack "Warped: monsters II".
 * Monster sprites ported from Warped Pixel Dungeon (GabriWar, GPLv3). The spider family
 * came to Warped from Remixed Pixel Dungeon, the slimes, spider bot and zombie from Unleashed.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class BSprites {

	public static final String DIR = "sprites/packs/warped_mobs_b/";

	//a sprite built from a sheet of w x h frames
	public static class Basic extends MobSprite {

		public Basic( String sheet, int w, int h, int idleFps, int[] idleF, int runFps, int[] runF,
		              int attackFps, int[] attackF, int dieFps, int[] dieF ) {
			super();
			texture( DIR + sheet + ".png" );
			TextureFilm frames = new TextureFilm( texture, w, h );

			idle = new Animation( idleFps, true );
			idle.frames( frames, boxed( idleF ) );
			run = new Animation( runFps, true );
			run.frames( frames, boxed( runF ) );
			attack = new Animation( attackFps, false );
			attack.frames( frames, boxed( attackF ) );
			zap = attack.clone();
			die = new Animation( dieFps, false );
			die.frames( frames, boxed( dieF ) );

			play( idle );
		}

		private static Object[] boxed( int[] f ) {
			Object[] o = new Object[f.length];
			for (int i = 0; i < f.length; i++) o[i] = f[i];
			return o;
		}
	}

	public static class MagicEye extends Basic {

		private int zapPos;

		public MagicEye() {
			super( "magiceye", 16, 18, 8, new int[]{0, 1, 2}, 12, new int[]{5, 6},
					8, new int[]{4, 3}, 8, new int[]{7, 8, 9} );
		}

		@Override
		public void zap( int cell ) {
			zapPos = cell;
			super.zap( cell );
		}

		@Override
		public void onComplete( Animation anim ) {
			super.onComplete( anim );
			if (anim == zap) {
				idle();
				if (parent != null) {
					parent.add( new Beam.DeathRay( center(), DungeonTilemap.raisedTileCenterToWorld( zapPos ) ) );
				}
				Sample.INSTANCE.play( Assets.Sounds.RAY );
				ch.next();
			}
		}
	}

	public static class MossySkeleton extends Basic {

		public MossySkeleton() {
			super( "mossyskeleton", 12, 15, 12, new int[]{0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 2, 3},
					15, new int[]{4, 5, 6, 7, 8, 9}, 15, new int[]{14, 15, 16}, 12, new int[]{10, 11, 12, 13} );
		}

		@Override
		public void die() {
			super.die();
			if (ch != null && com.shatteredpixel.shatteredpixeldungeon.Dungeon.level.heroFOV[ch.pos]) {
				emitter().burst( Speck.factory( Speck.BONE ), 6 );
			}
		}

		@Override
		public int blood() {
			return 0xFFcccccc;
		}
	}

	public static class RuinSkeleton extends Basic {

		public RuinSkeleton() {
			this( 0 );
		}

		public RuinSkeleton( int tint ) {
			super( "skeleton_v" + Math.floorMod( tint, 6 ), 12, 15, 12,
					new int[]{0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 2, 3},
					15, new int[]{4, 5, 6, 7, 8, 9}, 15, new int[]{14, 15, 16}, 12, new int[]{10, 11, 12, 13} );
		}

		@Override
		public void die() {
			super.die();
			if (ch != null && com.shatteredpixel.shatteredpixeldungeon.Dungeon.level.heroFOV[ch.pos]) {
				emitter().burst( Speck.factory( Speck.BONE ), 6 );
			}
		}

		@Override
		public int blood() {
			return 0xFFcccccc;
		}
	}

	public static class WildCrab extends Basic {

		public WildCrab() {
			this( 0 );
		}

		public WildCrab( int tint ) {
			super( "crab_v" + Math.floorMod( tint, 6 ), 16, 16, 5, new int[]{0, 1, 0, 2},
					15, new int[]{3, 4, 5, 6}, 12, new int[]{7, 8, 9}, 12, new int[]{10, 11, 12, 13} );
		}

		@Override
		public int blood() {
			return 0xFFFFEA80;
		}
	}

	public static class Mummy extends Basic {

		public Mummy() {
			super( "mummy", 12, 16, 4, new int[]{0, 1}, 8, new int[]{2, 3, 4, 5, 6},
					10, new int[]{7, 8, 9, 8}, 8, new int[]{1, 10, 11, 12} );
		}

		@Override
		public int blood() {
			return 0xC8B888;
		}
	}

	public static class Zombie extends Basic {

		public Zombie() {
			super( "zombie", 12, 16, 5, new int[]{0, 1}, 10, new int[]{2, 3, 4, 5, 6},
					10, new int[]{7, 8, 9, 8}, 8, new int[]{1, 10, 11, 12} );
		}

		@Override
		public int blood() {
			return 0x99FF99;
		}
	}

	public static class Oni extends Basic {

		private Animation kick;

		public Oni() {
			super( "oni", 15, 14, 6, new int[]{1, 0, 1, 2}, 15, new int[]{11, 12, 13, 14, 15, 16},
					12, new int[]{3, 4, 3, 4}, 15, new int[]{1, 7, 8, 8, 9, 10} );
			TextureFilm frames = new TextureFilm( texture, 15, 14 );
			kick = new Animation( 10, false );
			kick.frames( frames, 5, 6, 5 );
		}

		@Override
		public void attack( int cell ) {
			super.attack( cell );
			if (Random.Float() < 0.5f) play( kick );
		}

		@Override
		public void onComplete( Animation anim ) {
			super.onComplete( anim == kick ? attack : anim );
		}
	}

	public static class PitcherPlant extends Basic {

		private Emitter cloud;

		public PitcherPlant() {
			super( "pitcherplant", 16, 15, 2, new int[]{0, 0, 0, 1}, 10, new int[]{6, 7, 8, 9, 10},
					15, new int[]{2, 3, 4, 5, 0}, 10, new int[]{11, 12, 13, 14} );
		}

		@Override
		public void link( Char ch ) {
			super.link( ch );
			if (cloud == null) {
				cloud = emitter();
				cloud.pour( Speck.factory( Speck.TOXIC ), 0.7f );
			}
		}

		@Override
		public void update() {
			super.update();
			if (cloud != null) cloud.visible = visible;
		}

		@Override
		public void kill() {
			super.kill();
			if (cloud != null) cloud.on = false;
		}
	}

	public static class PoisonGoo extends Basic {

		public PoisonGoo() {
			super( "poisongoo", 20, 14, 10, new int[]{2, 1, 0, 0, 1}, 15, new int[]{3, 2, 1, 2},
					10, new int[]{8, 9, 10}, 10, new int[]{5, 6, 7} );
		}

		@Override
		public int blood() {
			return 0xFF000000;
		}
	}

	public static class RedWraith extends Basic {

		public RedWraith() {
			super( "redwraith", 14, 15, 5, new int[]{0, 1}, 10, new int[]{0, 1},
					10, new int[]{0, 2, 3}, 8, new int[]{0, 4, 5, 6, 7} );
		}

		@Override
		public int blood() {
			return 0x88000000;
		}
	}

	public static class ShellCrab extends Basic {

		public ShellCrab() {
			super( "shellcrab", 16, 16, 2, new int[]{0, 0, 0, 1, 0, 0, 1, 1}, 12, new int[]{2, 3, 4, 5, 6},
					12, new int[]{6, 7, 8, 9}, 12, new int[]{10, 11, 12, 13} );
		}

		@Override
		public void zap( int cell ) {
			Char enemy = Actor.findChar( cell );
			PointF origin = center();
			Callback next = new Callback() {
				@Override
				public void call() {
					ch.next();
				}
			};
			if (enemy != null && enemy.sprite != null) {
				parent.add( new Lightning( origin, enemy.sprite.destinationCenter(), next ) );
			} else {
				parent.add( new Lightning( origin, cell, next ) );
			}
			Sample.INSTANCE.play( Assets.Sounds.LIGHTNING );
			super.zap( ch.pos );
			flash();
		}

		@Override
		public void onComplete( Animation anim ) {
			if (anim == zap) idle();
			super.onComplete( anim );
		}

		@Override
		public int blood() {
			return 0xFFFFEA80;
		}
	}

	public static class SlimeBrown extends Basic {

		public SlimeBrown() {
			super( "ul_slime", 20, 14, 10, new int[]{24, 23, 22, 22, 23}, 10, new int[]{25, 27, 23, 24},
					10, new int[]{30, 29, 26, 29, 32}, 10, new int[]{27, 28, 29} );
		}
	}

	public static class SlimeRed extends Basic {

		public SlimeRed() {
			super( "ul_slime", 20, 14, 10, new int[]{13, 12, 21, 11, 12}, 10, new int[]{14, 13, 12, 13},
					10, new int[]{19, 20, 15, 20, 21}, 10, new int[]{16, 17, 18} );
		}
	}

	public static class SpectralRat extends Basic {

		public SpectralRat() {
			super( "spectralrat", 16, 15, 2, new int[]{0, 0, 0, 1}, 10, new int[]{6, 7, 8, 9, 10},
					15, new int[]{2, 3, 4, 5, 0}, 10, new int[]{11, 12, 13, 14} );
		}

		@Override
		public void zap( int cell ) {
			turnTo( ch.pos, cell );
			play( zap );
			MagicMissile.boltFromChar( parent, MagicMissile.SHADOW, this, cell, new Callback() {
				@Override
				public void call() {
					((com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b.SpectralRat) ch).onZapComplete();
				}
			} );
			Sample.INSTANCE.play( Assets.Sounds.ZAP );
		}

		@Override
		public void onComplete( Animation anim ) {
			if (anim == zap) idle();
			super.onComplete( anim );
		}
	}

	public static class SpiderBot extends Basic {

		public SpiderBot() {
			super( "spiderbot", 16, 16, 10, new int[]{0, 0, 0, 0, 0, 1, 0, 1}, 15, new int[]{0, 2, 0, 3},
					12, new int[]{0, 4, 5, 0}, 12, new int[]{6, 7, 8, 9} );
		}

		@Override
		public int blood() {
			return 0xFFCCCCCC;
		}
	}

	public static class SpiderEgg extends Basic {

		public SpiderEgg() {
			super( "rm_spider_egg", 16, 16, 2, new int[]{0, 1, 2, 3}, 12, new int[]{0},
					10, new int[]{0}, 10, new int[]{0, 4, 5, 6, 7} );
		}
	}

	public static class SpiderServant extends Basic {

		public SpiderServant() {
			super( "rm_spider_servant", 16, 16, 2, new int[]{0, 1, 2}, 12, new int[]{3, 4, 5, 6},
					10, new int[]{0, 7, 8, 9}, 10, new int[]{0, 10, 11, 12, 13} );
		}
	}

	public static class SpiderMind extends Basic {

		public SpiderMind() {
			super( "rm_spider_mind", 16, 16, 2, new int[]{0, 1, 2}, 12, new int[]{3, 4, 5, 6},
					10, new int[]{0, 7, 8, 9, 10}, 10, new int[]{0, 11, 12, 13, 14} );
		}
	}

	public static class SpiderExploding extends Basic {

		public SpiderExploding() {
			super( "rm_spider_exploding", 16, 16, 2, new int[]{0, 1, 2}, 12, new int[]{3, 4, 5, 6},
					10, new int[]{0}, 10, new int[]{0, 7, 8, 9, 10} );
		}
	}

	public static class Yeti extends Basic {

		public Yeti() {
			super( "yeti", 16, 16, 4, new int[]{0, 1}, 12, new int[]{0, 4, 0, 4},
					10, new int[]{0, 2, 3, 2}, 15, new int[]{5, 6, 7, 8} );
		}
	}
}
