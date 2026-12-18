/*
 * Shattered Lab, content pack "Magic Ling: gold monsters".
 * Sprite classes of its monsters: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_gold;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingStone;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.ParalyticDart;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

public class GoldSprites {

	public static final String DIR = "sprites/packs/magicling_mobs_gold/";

	//the gnolls share one sheet of 12x15 frames, 21 to a row; each kind is a row of 21 frames (rows 2, 3 and 4)
	private static class GnollSprite extends MobSprite {
		protected Animation cast;

		GnollSprite( int c, boolean ranged ) {
			super();
			texture( DIR + "gnoll.png" );
			TextureFilm frames = new TextureFilm( texture, 12, 15 );
			idle = new Animation( 2, true );
			idle.frames( frames, c, c, c, c + 1, c, c, c + 1, c + 1 );
			run = new Animation( 12, true );
			run.frames( frames, c + 4, c + 5, c + 6, c + 7 );
			attack = new Animation( 12, false );
			attack.frames( frames, c + 2, c + 3, c );
			cast = attack.clone();
			die = new Animation( 12, false );
			die.frames( frames, c + 8, c + 9, c + 10 );
			play( idle );
		}
	}

	private static class ThrowingGnollSprite extends GnollSprite {
		private final boolean paralytic;

		ThrowingGnollSprite( int c, boolean paralytic ) {
			super( c, true );
			this.paralytic = paralytic;
		}

		@Override
		public void attack( int cell ) {
			if (!Dungeon.level.adjacent( cell, ch.pos )) {
				Callback done = new Callback() {
					@Override
					public void call() {
						ch.onAttackComplete();
					}
				};
				((MissileSprite) parent.recycle( MissileSprite.class )).reset( this, cell,
						paralytic ? new ParalyticDart() : new ThrowingStone(), done );
				play( cast );
				turnTo( ch.pos, cell );
			} else {
				super.attack( cell );
			}
		}
	}

	public static class GnollBlindSprite extends GnollSprite {
		public GnollBlindSprite() {
			super( 42, false );
		}
	}

	public static class GnollTwilightSprite extends ThrowingGnollSprite {
		public GnollTwilightSprite() {
			super( 63, true );
		}
	}

	public static class GnollThrowerSprite extends ThrowingGnollSprite {
		public GnollThrowerSprite() {
			super( 84, false );
		}
	}

	public static class MayflySprite extends MobSprite {
		public MayflySprite() {
			super();
			texture( DIR + "mayfly.png" );
			TextureFilm frames = new TextureFilm( texture, 20, 16 );
			idle = new Animation( 9, true );
			idle.frames( frames, 0, 1, 2, 3 );
			run = new Animation( 11, true );
			run.frames( frames, 4, 5, 6, 7 );
			attack = new Animation( 11, false );
			attack.frames( frames, 8, 9, 10 );
			zap = attack.clone();
			die = new Animation( 11, false );
			die.frames( frames, 11, 12, 13, 14, 15 );
			play( idle );
		}

		@Override
		public void zap( int cell ) {
			super.zap( cell );
			MagicMissile.boltFromChar( parent, MagicMissile.BLOOD_CONE, this, cell, new Callback() {
				@Override
				public void call() {
					((Mayfly) ch).onZapComplete();
				}
			} );
		}
	}

	public static class GiantWormSprite extends MobSprite {
		public GiantWormSprite() {
			super();
			texture( DIR + "giant_worm.png" );
			TextureFilm frames = new TextureFilm( texture, 18, 11 );
			idle = new Animation( 6, true );
			idle.frames( frames, 0, 1, 2 );
			run = new Animation( 9, true );
			run.frames( frames, 3, 4, 5, 6 );
			attack = new Animation( 11, false );
			attack.frames( frames, 7, 8, 9 );
			die = new Animation( 9, false );
			die.frames( frames, 10, 11, 12 );
			play( idle );
		}
	}

	private static class SlimeSprite extends MobSprite {
		SlimeSprite( String file ) {
			super();
			texture( DIR + file );
			TextureFilm frames = new TextureFilm( texture, 20, 14 );
			idle = new Animation( 2, true );
			idle.frames( frames, 0, 0, 0, 1, 0, 0, 1, 1 );
			run = new Animation( 12, true );
			run.frames( frames, 2, 3, 2, 1, 2, 2 );
			attack = new Animation( 12, false );
			attack.frames( frames, 8, 9, 10 );
			die = new Animation( 12, false );
			die.frames( frames, 5, 6, 7 );
			play( idle );
		}

		@Override
		public int blood() {
			return 0xFFcdcdb7;
		}
	}

	public static class SlimeGreenSprite extends SlimeSprite {
		public SlimeGreenSprite() {
			super( "slime_green.png" );
		}
	}

	public static class SlimeAzureSprite extends SlimeSprite {
		public SlimeAzureSprite() {
			super( "slime_azure.png" );
		}
	}

	public static class SkullSprite extends MobSprite {
		public SkullSprite() {
			super();
			texture( DIR + "skulls.png" );
			TextureFilm frames = new TextureFilm( texture, 10, 10 );
			idle = new Animation( 6, true );
			idle.frames( frames, 0, 4, 5, 4, 0, 4, 5, 4, 0, 4, 5, 4, 0, 4, 5, 4, 0, 4, 5, 4, 1, 2, 3, 1, 2, 3 );
			run = idle.clone();
			attack = new Animation( 8, false );
			attack.frames( frames, 6, 7 );
			die = new Animation( 12, false );
			die.frames( frames, 6, 7, 8, 9 );
			play( idle );
		}
	}

	public static class PrisonerSprite extends MobSprite {
		public PrisonerSprite() {
			super();
			texture( DIR + "prisoner.png" );
			TextureFilm frames = new TextureFilm( texture, 14, 15 );
			idle = new Animation( 3, true );
			idle.frames( frames, 0, 1 );
			run = new Animation( 11, true );
			run.frames( frames, 2, 3, 4, 5, 6, 7 );
			attack = new Animation( 11, false );
			attack.frames( frames, 8, 9, 10 );
			die = new Animation( 12, false );
			die.frames( frames, 11, 12, 13 );
			play( idle );
		}
	}

	public static class DrakeSprite extends MobSprite {
		private Animation hiding;

		public DrakeSprite() {
			super();
			texture( DIR + "drake.png" );
			TextureFilm frames = new TextureFilm( texture, 24, 10 );
			idle = new Animation( 5, true );
			idle.frames( frames, 0, 1, 2, 3 );
			run = new Animation( 9, true );
			run.frames( frames, 4, 5, 6, 7, 8, 9 );
			attack = new Animation( 11, false );
			attack.frames( frames, 10, 11, 12, 13 );
			die = new Animation( 9, false );
			die.frames( frames, 14, 15, 16, 17, 18, 19, 20, 21 );
			hiding = new Animation( 5, false );
			hiding.frames( frames, 22 );
			play( idle );
		}

		public void hideDrake() {
			play( hiding );
			hideSleep();
		}

		@Override
		public void showSleep() {
			if (curAnim == hiding) {
				return;
			}
			super.showSleep();
		}
	}

	//the shamans share one sheet of 12x16 frames, 18 to a row; each kind uses a row of its own
	private static class ShamanSprite extends MobSprite {
		private final int bolt;

		ShamanSprite( int c, int bolt ) {
			super();
			this.bolt = bolt;
			texture( DIR + "goblinshaman.png" );
			TextureFilm frames = new TextureFilm( texture, 12, 16 );
			idle = new Animation( 2, true );
			idle.frames( frames, c, c, c, c + 1, c, c, c + 1, c + 1 );
			run = new Animation( 12, true );
			run.frames( frames, c + 2, c + 3, c + 4, c + 5, c + 6, c + 7, c + 8 );
			attack = new Animation( 12, false );
			attack.frames( frames, c + 9, c + 10, c + 11, c + 12 );
			zap = attack.clone();
			die = new Animation( 12, false );
			die.frames( frames, c + 14, c + 15, c + 16, c + 17 );
			play( idle );
		}

		@Override
		public void attack( int cell ) {
			turnTo( ch.pos, cell );
			play( zap );
			MagicMissile.boltFromChar( parent, bolt, this, cell, new Callback() {
				@Override
				public void call() {
					ch.onAttackComplete();
				}
			} );
			Sample.INSTANCE.play( Assets.Sounds.ZAP );
		}
	}

	public static class ShamanStrengthSprite extends ShamanSprite {
		public ShamanStrengthSprite() {
			super( 0, MagicMissile.FIRE );
		}
	}

	public static class ShamanShieldSprite extends ShamanSprite {
		public ShamanShieldSprite() {
			super( 18, MagicMissile.FROST );
		}
	}

	public static class ShamanRegenSprite extends ShamanSprite {
		public ShamanRegenSprite() {
			super( 36, MagicMissile.SHAMAN_RED );
		}
	}

	public static class ShamanFakeSprite extends ShamanSprite {
		public ShamanFakeSprite() {
			super( 54, MagicMissile.SHADOW_CONE );
		}
	}

	public static class TribemanOldSprite extends MobSprite {
		public TribemanOldSprite() {
			super();
			texture( DIR + "tribesman_old.png" );
			TextureFilm frames = new TextureFilm( texture, 13, 16 );
			idle = new Animation( 2, true );
			idle.frames( frames, 0, 0, 0, 1, 0, 0, 1, 1, 12, 13, 12, 13, 12, 13 );
			run = new Animation( 12, true );
			run.frames( frames, 5, 6, 7, 8 );
			attack = new Animation( 12, false );
			attack.frames( frames, 2, 3, 4, 0 );
			die = new Animation( 12, false );
			die.frames( frames, 9, 10, 11 );
			play( idle );
		}
	}

	public static class ArtilleristSprite extends MobSprite {
		public ArtilleristSprite() {
			super();
			texture( DIR + "artillerist.png" );
			TextureFilm frames = new TextureFilm( texture, 22, 16 );
			idle = new Animation( 1, true );
			idle.frames( frames, 0, 0, 1 );
			run = new Animation( 11, true );
			run.frames( frames, 2, 3, 4, 5, 6, 7 );
			attack = new Animation( 9, false );
			attack.frames( frames, 8, 9, 10 );
			zap = attack.clone();
			die = new Animation( 11, false );
			die.frames( frames, 11, 12, 13, 14, 15, 16, 17 );
			play( idle );
		}

		@Override
		public void onComplete( Animation anim ) {
			if (anim == zap) {
				idle();
			}
			super.onComplete( anim );
		}

		@Override
		public void zap( int cell ) {
			super.zap( cell );
			((MissileSprite) parent.recycle( MissileSprite.class )).reset( this, cell, new Bomb(), new Callback() {
				@Override
				public void call() {
					((Artillerist) ch).onZapComplete( cell );
				}
			} );
		}

		public void targeting( int pos ) {
			turnTo( ch.pos, pos );
			play( idle );
		}
	}

	public static class RoyalGuardSprite extends MobSprite {
		public RoyalGuardSprite() {
			super();
			texture( DIR + "royal_guard.png" );
			TextureFilm frames = new TextureFilm( texture, 16, 16 );
			idle = new Animation( 1, true );
			idle.frames( frames, 0, 1 );
			run = new Animation( 9, true );
			run.frames( frames, 2, 3, 4, 5 );
			attack = new Animation( 9, false );
			attack.frames( frames, 6, 7, 8 );
			die = new Animation( 12, false );
			die.frames( frames, 9, 10, 11 );
			play( idle );
		}
	}

	public static class GorgonSprite extends MobSprite {
		public GorgonSprite() {
			super();
			texture( DIR + "gorgon.png" );
			TextureFilm frames = new TextureFilm( texture, 24, 24 );
			idle = new Animation( 5, true );
			idle.frames( frames, 0, 1, 2, 3, 4 );
			run = new Animation( 9, true );
			run.frames( frames, 5, 6, 7, 8, 9 );
			attack = new Animation( 9, false );
			attack.frames( frames, 10, 11, 12, 13 );
			zap = attack.clone();
			die = new Animation( 9, false );
			die.frames( frames, 14, 15, 16, 17, 18 );
			play( idle );
		}
	}

	public static class DemonLordSprite extends MobSprite {
		public DemonLordSprite() {
			super();
			texture( DIR + "demon_lord.png" );
			TextureFilm frames = new TextureFilm( texture, 22, 20 );
			idle = new Animation( 3, true );
			idle.frames( frames, 0, 1, 2, 3 );
			run = new Animation( 7, true );
			run.frames( frames, 4, 5, 6, 7, 8 );
			attack = new Animation( 9, false );
			attack.frames( frames, 9, 10, 11, 12, 13 );
			zap = attack.clone();
			die = new Animation( 11, false );
			die.frames( frames, 14, 15, 16, 17, 18, 19, 20 );
			play( idle );
		}
	}
}
