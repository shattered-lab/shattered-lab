/*
 * Shattered Lab, content pack "Magic Ling: rare monsters".
 * Sprite classes of its monsters: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), rewritten for 4.0.2.
 * Frame sizes and animations are the fork's.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_rare;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.ParalyticDart;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

public class RareSprites {

	public static final String DIR = "sprites/packs/magicling_mobs_rare/";

	public static class GiantFlowerSlimeSprite extends MobSprite {
		public GiantFlowerSlimeSprite() {
			super();
			texture( DIR + "flowers_slime_giant.png" );
			TextureFilm frames = new TextureFilm( texture, 20, 20 );
			idle = new Animation( 7, true );
			idle.frames( frames, 0, 1, 2, 3, 4 );
			run = new Animation( 9, true );
			run.frames( frames, 5, 6, 7, 8 );
			attack = new Animation( 11, false );
			attack.frames( frames, 9, 10, 11, 12 );
			die = new Animation( 11, false );
			die.frames( frames, 13, 14, 15, 16, 17 );
			play( idle );
		}
	}

	public static class NewBornCrabSprite extends MobSprite {
		public NewBornCrabSprite() {
			super();
			texture( DIR + "crab_newborn.png" );
			TextureFilm frames = new TextureFilm( texture, 16, 16 );
			idle = new Animation( 4, true );
			idle.frames( frames, 0, 1, 2, 3 );
			run = new Animation( 11, true );
			run.frames( frames, 4, 5, 6, 7 );
			attack = new Animation( 11, false );
			attack.frames( frames, 8, 9, 10, 11 );
			die = new Animation( 11, false );
			die.frames( frames, 12, 13, 14, 15 );
			play( idle );
		}

		@Override
		public int blood() {
			return 0xFFFFEA80;
		}
	}

	//spits a bolt when the target is not adjacent; the monster attacks when the bolt lands
	public static class SalamanderSprite extends MobSprite {
		private Animation cast;

		public SalamanderSprite() {
			super();
			texture( DIR + "bluedragon.png" );
			TextureFilm frames = new TextureFilm( texture, 16, 16 );
			idle = new Animation( 2, true );
			idle.frames( frames, 0, 1 );
			run = new Animation( 12, true );
			run.frames( frames, 2, 3, 4 );
			attack = new Animation( 12, false );
			attack.frames( frames, 5, 6 );
			cast = attack.clone();
			die = new Animation( 12, false );
			die.frames( frames, 7, 8, 9 );
			play( idle );
		}

		@Override
		public void attack( int cell ) {
			if (!Dungeon.level.adjacent( cell, ch.pos )) {
				MagicMissile.boltFromChar( parent, MagicMissile.SHAMAN_BLUE, this, cell, new Callback() {
					@Override
					public void call() {
						((Salamander) ch).onZapComplete();
					}
				} );
				Sample.INSTANCE.play( Assets.Sounds.ZAP );
				turnTo( ch.pos, cell );
				play( cast );
			} else {
				super.attack( cell );
			}
		}
	}

	//throws a dart when the target is not adjacent
	public static class GuardCaptainSprite extends MobSprite {
		private Animation cast;

		public GuardCaptainSprite() {
			super();
			texture( DIR + "guard_captain.png" );
			TextureFilm frames = new TextureFilm( texture, 18, 16 );
			idle = new Animation( 1, true );
			idle.frames( frames, 0, 0, 0, 1 );
			run = new Animation( 11, true );
			run.frames( frames, 2, 3, 4, 5, 6, 7 );
			attack = new Animation( 11, false );
			attack.frames( frames, 8, 9, 10, 11, 0 );
			die = new Animation( 11, false );
			die.frames( frames, 12, 13, 14, 15 );
			cast = attack.clone();
			play( idle );
		}

		@Override
		public void attack( int cell ) {
			if (!Dungeon.level.adjacent( cell, ch.pos )) {
				((MissileSprite) parent.recycle( MissileSprite.class )).reset( this, cell, new ParalyticDart(), new Callback() {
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

	public static class DM111Sprite extends MobSprite {
		public DM111Sprite() {
			super();
			texture( DIR + "dm111.png" );
			TextureFilm frames = new TextureFilm( texture, 16, 14 );
			idle = new Animation( 1, true );
			idle.frames( frames, 0, 1 );
			run = new Animation( 9, true );
			run.frames( frames, 6, 7, 8, 9 );
			attack = new Animation( 11, false );
			attack.frames( frames, 2, 3, 4, 5 );
			zap = new Animation( 8, false );
			zap.frames( frames, 4, 5, 1 );
			die = new Animation( 11, false );
			die.frames( frames, 10, 11, 12, 13 );
			play( idle );
		}

		@Override
		public void zap( int pos ) {
			Char enemy = Actor.findChar( pos );
			//lightning from the eye, not the sprite's center
			PointF origin = center();
			if (flipHorizontal) {
				origin.y -= 6 * scale.y;
				origin.x -= 1 * scale.x;
			} else {
				origin.y -= 8 * scale.y;
				origin.x += 1 * scale.x;
			}
			Callback done = new Callback() {
				@Override
				public void call() {
					ch.next();
				}
			};
			if (enemy != null) {
				parent.add( new Lightning( origin, enemy.sprite.destinationCenter(), done ) );
			} else {
				parent.add( new Lightning( origin, pos, done ) );
			}
			Sample.INSTANCE.play( Assets.Sounds.LIGHTNING );
			super.zap( ch.pos );
			flash();
		}

		@Override
		public void die() {
			emitter().burst( Speck.factory( Speck.WOOL ), 5 );
			super.die();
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
			return 0xFFFFFF88;
		}
	}

	public static class GlacialRatSprite extends MobSprite {
		public GlacialRatSprite() {
			super();
			texture( DIR + "rat_ice.png" );
			TextureFilm frames = new TextureFilm( texture, 16, 16 );
			idle = new Animation( 1, true );
			idle.frames( frames, 0, 0, 1 );
			run = new Animation( 9, true );
			run.frames( frames, 6, 7, 8, 9, 10 );
			attack = new Animation( 11, false );
			attack.frames( frames, 2, 3, 4, 5 );
			die = new Animation( 11, false );
			die.frames( frames, 11, 12, 13, 14 );
			play( idle );
		}

		@Override
		public int blood() {
			return 0xFF88CCFF;
		}
	}

	public static class BloodSwarmSprite extends MobSprite {
		public BloodSwarmSprite() {
			super();
			texture( DIR + "blood_swarm.png" );
			TextureFilm frames = new TextureFilm( texture, 16, 16 );
			idle = new Animation( 11, true );
			idle.frames( frames, 0, 1, 2, 3, 4, 5, 6, 7 );
			run = new Animation( 11, true );
			run.frames( frames, 8, 9, 10, 11, 12, 13 );
			attack = new Animation( 11, false );
			attack.frames( frames, 14, 15, 16, 17 );
			die = new Animation( 11, false );
			die.frames( frames, 18, 19, 20, 21, 22, 23 );
			play( idle );
		}

		@Override
		public int blood() {
			return 0xFFBB2222;
		}
	}

	//shoots a fire bolt; the monster does the damage when it lands
	public static class RedSwarmSprite extends MobSprite {
		public RedSwarmSprite() {
			super();
			texture( DIR + "red_swarm.png" );
			TextureFilm frames = new TextureFilm( texture, 16, 16 );
			idle = new Animation( 15, true );
			idle.frames( frames, 0, 1, 2, 3, 4, 5 );
			run = new Animation( 15, true );
			run.frames( frames, 0, 1, 2, 3, 4, 5 );
			attack = new Animation( 20, false );
			attack.frames( frames, 6, 7, 8, 9 );
			die = new Animation( 15, false );
			die.frames( frames, 10, 11, 12, 13, 14 );
			zap = attack.clone();
			play( idle );
		}

		@Override
		public void zap( int cell ) {
			turnTo( ch.pos, cell );
			play( zap );
			MagicMissile.boltFromChar( parent, MagicMissile.FIRE, this, cell, new Callback() {
				@Override
				public void call() {
					((RedSwarm) ch).onZapComplete();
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
			return 0xFF8BA077;
		}
	}

	public static class GhoulMoundSprite extends MobSprite {
		public GhoulMoundSprite() {
			super();
			texture( DIR + "ghoul_hill.png" );
			TextureFilm frames = new TextureFilm( texture, 22, 20 );
			idle = new Animation( 7, true );
			idle.frames( frames, 0, 1, 2, 3, 4 );
			run = new Animation( 9, true );
			run.frames( frames, 5, 6, 7, 8 );
			attack = new Animation( 11, false );
			attack.frames( frames, 9, 10, 11, 12 );
			die = new Animation( 11, false );
			die.frames( frames, 13, 14, 15, 16, 17 );
			play( idle );
		}
	}

	//shoots a shadow bolt; the monster does the damage when it lands
	public static class WarlockChiefSprite extends MobSprite {
		public WarlockChiefSprite() {
			super();
			texture( DIR + "warlock_chief.png" );
			TextureFilm frames = new TextureFilm( texture, 12, 15 );
			idle = new Animation( 1, true );
			idle.frames( frames, 0, 0, 1 );
			run = new Animation( 11, true );
			run.frames( frames, 2, 3, 4, 5, 6 );
			attack = new Animation( 11, false );
			attack.frames( frames, 7, 8 );
			zap = attack.clone();
			die = new Animation( 11, false );
			die.frames( frames, 9, 10, 11, 12 );
			play( idle );
		}

		@Override
		public void zap( int cell ) {
			super.zap( cell );
			MagicMissile.boltFromChar( parent, MagicMissile.SHADOW, this, cell, new Callback() {
				@Override
				public void call() {
					((WarlockHead) ch).onZapComplete();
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
	}

	//the evil eye's sprite with the fork's art: charges, then fires the death gaze when the zap ends
	public static class DeadEyeSprite extends MobSprite {
		private int zapPos;
		private Animation charging;
		private Emitter chargeParticles;

		public DeadEyeSprite() {
			super();
			texture( DIR + "eye_doom.png" );
			TextureFilm frames = new TextureFilm( texture, 16, 18 );
			idle = new Animation( 9, true );
			idle.frames( frames, 0, 1, 2, 3 );
			charging = new Animation( 12, true );
			charging.frames( frames, 4, 5 );
			run = new Animation( 11, true );
			run.frames( frames, 6, 7, 8, 9 );
			attack = new Animation( 11, false );
			attack.frames( frames, 4, 5 );
			zap = attack.clone();
			die = new Animation( 11, false );
			die.frames( frames, 10, 11, 12 );
			play( idle );
		}

		@Override
		public void link( Char ch ) {
			super.link( ch );
			chargeParticles = centerEmitter();
			chargeParticles.autoKill = false;
			chargeParticles.pour( MagicMissile.MagicParticle.ATTRACTING, 0.05f );
			chargeParticles.on = false;
			if (((DeadEye) ch).beamCharged) play( charging );
		}

		@Override
		public void update() {
			super.update();
			if (chargeParticles != null) {
				chargeParticles.pos( center() );
				chargeParticles.visible = visible;
			}
		}

		@Override
		public void die() {
			super.die();
			if (chargeParticles != null) {
				chargeParticles.on = false;
			}
		}

		@Override
		public void kill() {
			super.kill();
			if (chargeParticles != null) {
				chargeParticles.killAndErase();
			}
		}

		public void charge( int pos ) {
			turnTo( ch.pos, pos );
			play( charging );
			if (visible) Sample.INSTANCE.play( Assets.Sounds.CHARGEUP );
		}

		@Override
		public void play( Animation anim ) {
			if (chargeParticles != null) chargeParticles.on = anim == charging;
			super.play( anim );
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
				if (Actor.findChar( zapPos ) != null) {
					parent.add( new Beam.DeathRay( center(), Actor.findChar( zapPos ).sprite.center() ) );
				} else {
					parent.add( new Beam.DeathRay( center(), DungeonTilemap.raisedTileCenterToWorld( zapPos ) ) );
				}
				Sample.INSTANCE.play( Assets.Sounds.RAY );
				((DeadEye) ch).deathGaze();
				ch.next();
			} else if (anim == die) {
				if (chargeParticles != null) chargeParticles.killAndErase();
			}
		}
	}
}
