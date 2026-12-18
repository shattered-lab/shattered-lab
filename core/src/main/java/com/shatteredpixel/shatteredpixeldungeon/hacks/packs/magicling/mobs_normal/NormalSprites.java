/*
 * Shattered Lab, content pack "Magic Ling: normal monsters".
 * Sprite classes of its monsters: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_normal;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Firebomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.FrostBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.AquaBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Bolas;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Tomahawk;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

public class NormalSprites {

	public static final String DIR = "sprites/packs/magicling_mobs_normal/";

	public static class FlowerSlimeSprite extends MobSprite {
		public FlowerSlimeSprite() {
			super();
			texture( DIR + "flowers_slime.png" );
			TextureFilm frames = new TextureFilm( texture, 16, 16 );
			idle = new Animation( 12, true );
			idle.frames( frames, 0, 1, 2, 3 );
			run = new Animation( 16, true );
			run.frames( frames, 4, 5 );
			attack = new Animation( 16, false );
			attack.frames( frames, 6, 7, 8 );
			die = new Animation( 12, false );
			die.frames( frames, 9, 10, 11 );
			play( idle );
		}
	}

	//a sprite that shoots a bolt of the given kind instead of attacking when the target is not adjacent
	private static class BoltSprite extends MobSprite {
		protected Animation cast;
		private final int bolt;
		private final String sound;

		BoltSprite( int bolt, String sound ) {
			super();
			this.bolt = bolt;
			this.sound = sound;
		}

		@Override
		public void attack( int cell ) {
			if (!Dungeon.level.adjacent( cell, ch.pos )) {
				MagicMissile.boltFromChar( parent, bolt, this, cell, new Callback() {
					@Override
					public void call() {
						onBoltHit();
					}
				} );
				Sample.INSTANCE.play( sound );
				turnTo( ch.pos, cell );
				play( cast );
			} else {
				super.attack( cell );
			}
		}

		protected void onBoltHit() {
			ch.onAttackComplete();
		}
	}

	public static class KatydidSprite extends BoltSprite {
		public KatydidSprite() {
			super( MagicMissile.POISON, Assets.Sounds.GAS );
			texture( DIR + "venom_flower.png" );
			TextureFilm frames = new TextureFilm( texture, 16, 16 );
			idle = new Animation( 3, true );
			idle.frames( frames, 0, 1, 2, 3 );
			run = new Animation( 9, true );
			run.frames( frames, 4, 5, 6, 7 );
			attack = new Animation( 9, false );
			attack.frames( frames, 8, 9 );
			cast = attack.clone();
			die = new Animation( 9, false );
			die.frames( frames, 10, 11 );
			play( idle );
		}

		@Override
		protected void onBoltHit() {
			((Katydid) ch).onZapComplete();
		}
	}

	public static class ClearElementalSprite extends BoltSprite {
		public ClearElementalSprite() {
			super( MagicMissile.RAINBOW, Assets.Sounds.ZAP );
			texture( DIR + "clearelemt.png" );
			TextureFilm frames = new TextureFilm( texture, 16, 16 );
			idle = new Animation( 10, true );
			idle.frames( frames, 0, 1, 2 );
			run = new Animation( 10, true );
			run.frames( frames, 0, 0, 0, 1 );
			attack = new Animation( 15, false );
			attack.frames( frames, 1, 1, 2, 2 );
			cast = attack.clone();
			die = new Animation( 10, false );
			die.frames( frames, 3, 4, 5, 6, 7, 8, 9 );
			play( idle );
		}

		@Override
		protected void onBoltHit() {
			((ClearElemental) ch).onZapComplete();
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

	public static class SlimeRedSprite extends SlimeSprite {
		public SlimeRedSprite() {
			super( "slime_red.png" );
		}
	}

	public static class SlimeOrangeSprite extends SlimeSprite {
		public SlimeOrangeSprite() {
			super( "slime_orange.png" );
		}
	}

	//casters that zap from range (the monster does the damage in onZapComplete)
	private static class ZapSprite extends MobSprite {
		private final int bolt;

		ZapSprite( int bolt ) {
			super();
			this.bolt = bolt;
		}

		@Override
		public void zap( int cell ) {
			turnTo( ch.pos, cell );
			play( zap );
			MagicMissile.boltFromChar( parent, bolt, this, cell, new Callback() {
				@Override
				public void call() {
					onBoltHit();
				}
			} );
			Sample.INSTANCE.play( Assets.Sounds.ZAP );
		}

		protected void onBoltHit() {
		}

		@Override
		public void onComplete( Animation anim ) {
			if (anim == zap) {
				idle();
			}
			super.onComplete( anim );
		}
	}

	public static class ColdRatSprite extends ZapSprite {
		public ColdRatSprite() {
			super( MagicMissile.FROST );
			texture( DIR + "coldrat.png" );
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

		@Override
		protected void onBoltHit() {
			((ColdMagicRat) ch).onZapComplete();
		}
	}

	public static class IceGolemSprite extends ZapSprite {
		private boolean died = false;

		public IceGolemSprite() {
			super( MagicMissile.ELMO );
			texture( DIR + "icegolem.png" );
			TextureFilm frames = new TextureFilm( texture, 16, 16 );
			idle = new Animation( 4, true );
			idle.frames( frames, 0, 1 );
			run = new Animation( 12, true );
			run.frames( frames, 2, 3, 4, 5 );
			attack = new Animation( 10, false );
			attack.frames( frames, 6, 7, 8 );
			zap = attack.clone();
			die = new Animation( 15, false );
			die.frames( frames, 9, 10, 11, 12, 13 );
			play( idle );
		}

		@Override
		protected void onBoltHit() {
			((IceGolem) ch).onZapComplete();
		}

		@Override
		public int blood() {
			return 0xFF80706c;
		}

		@Override
		public void onComplete( Animation anim ) {
			if (anim == die && !died) {
				died = true;
				emitter().burst( ElmoParticle.FACTORY, 4 );
			}
			super.onComplete( anim );
		}
	}

	public static class SkullShamanSprite extends MobSprite {
		public SkullShamanSprite() {
			super();
			texture( DIR + "SkullShaman.png" );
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

		@Override
		public void zap( int cell ) {
			turnTo( ch.pos, cell );
			play( zap );
			parent.add( new Lightning( ch.pos, cell, new Callback() {
				@Override
				public void call() {
					((SkullShaman) ch).onZapComplete();
				}
			} ) );
			Sample.INSTANCE.play( Assets.Sounds.LIGHTNING );
		}

		@Override
		public void onComplete( Animation anim ) {
			if (anim == zap) {
				idle();
			}
			super.onComplete( anim );
		}
	}

	public static class FireGhostSprite extends MobSprite {
		public FireGhostSprite() {
			super();
			texture( DIR + "wengi.png" );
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
			return 0xFFFF7D13;
		}
	}

	//the scorpions' sheet has the ice one on row 0 and the fire one on row 1 (14 frames of 18x17 a row)
	private static class ScorpioSprite extends MobSprite {
		private int cellToAttack;
		private final Item shot;

		ScorpioSprite( int c, Item shot, int blood ) {
			super();
			this.shot = shot;
			this.bloodColor = blood;
			texture( DIR + "ife_scriopi.png" );
			TextureFilm frames = new TextureFilm( texture, 18, 17 );
			idle = new Animation( 12, true );
			idle.frames( frames, c, c, c, c, c, c, c, c, c + 1, c + 2, c + 1, c + 2, c + 1, c + 2 );
			run = new Animation( 8, true );
			run.frames( frames, c + 5, c + 5, c + 6, c + 6 );
			attack = new Animation( 15, false );
			attack.frames( frames, c, c + 3, c + 4 );
			zap = attack.clone();
			die = new Animation( 12, false );
			die.frames( frames, c, c + 7, c + 8, c + 9, c + 10 );
			play( idle );
		}

		private final int bloodColor;

		@Override
		public int blood() {
			return bloodColor;
		}

		@Override
		public void attack( int cell ) {
			if (!Dungeon.level.adjacent( cell, ch.pos )) {
				cellToAttack = cell;
				turnTo( ch.pos, cell );
				play( zap );
			} else {
				super.attack( cell );
			}
		}

		@Override
		public void onComplete( Animation anim ) {
			if (anim == zap) {
				idle();
				((MissileSprite) parent.recycle( MissileSprite.class )).reset( this, cellToAttack, shot, new Callback() {
					@Override
					public void call() {
						ch.onAttackComplete();
					}
				} );
			}
			super.onComplete( anim );
		}
	}

	public static class IceScorpioSprite extends ScorpioSprite {
		public IceScorpioSprite() {
			super( 0, new FrostBomb(), 0xFF44FF22 );
		}
	}

	public static class FireScorpioSprite extends ScorpioSprite {
		public FireScorpioSprite() {
			super( 14, new Firebomb(), 0xFF66FF22 );
		}
	}

	//a sprite that throws an item at a distant target in place of attacking
	private static class ThrowerSprite extends MobSprite {
		private final Item thrown;

		ThrowerSprite( Item thrown ) {
			super();
			this.thrown = thrown;
		}

		protected Item thrownItem() {
			return thrown;
		}

		@Override
		public void attack( int cell ) {
			if (!Dungeon.level.adjacent( cell, ch.pos )) {
				((MissileSprite) parent.recycle( MissileSprite.class )).reset( this, cell, thrownItem(), new Callback() {
					@Override
					public void call() {
						ch.onAttackComplete();
					}
				} );
				play( attack );
				turnTo( ch.pos, cell );
			} else {
				super.attack( cell );
			}
		}
	}

	public static class MolotovHuntsmanSprite extends ThrowerSprite {
		public MolotovHuntsmanSprite() {
			super( new PotionOfLiquidFlame() );
			texture( DIR + "MolotovHuntsman.png" );
			TextureFilm frames = new TextureFilm( texture, 16, 16 );
			idle = new Animation( 2, true );
			idle.frames( frames, 0, 0, 0, 1, 0, 0, 1, 1 );
			run = new Animation( 12, true );
			run.frames( frames, 2, 3, 4, 5, 6 );
			attack = new Animation( 12, false );
			attack.frames( frames, 11, 12, 13, 14 );
			die = new Animation( 12, false );
			die.frames( frames, 7, 8, 9, 10 );
			play( idle );
		}
	}

	public static class GnollShiledSprite extends ThrowerSprite {
		public GnollShiledSprite() {
			super( new AquaBrew() );
			texture( DIR + "gnoll.png" );
			TextureFilm frames = new TextureFilm( texture, 12, 15 );
			idle = new Animation( 2, true );
			idle.frames( frames, 42, 42, 42, 43, 42, 42, 42, 42 );
			run = new Animation( 12, true );
			run.frames( frames, 46, 47, 48, 49 );
			attack = new Animation( 12, false );
			attack.frames( frames, 44, 45, 42 );
			die = new Animation( 12, false );
			die.frames( frames, 50, 51, 52 );
			play( idle );
		}
	}

	public static class BruteBotSprite extends ThrowerSprite {
		public BruteBotSprite() {
			super( new Bolas() );
			texture( DIR + "brute.png" );
			TextureFilm frames = new TextureFilm( texture, 12, 16 );
			idle = new Animation( 2, true );
			idle.frames( frames, 42, 42, 42, 43, 43, 42, 42, 42 );
			run = new Animation( 12, true );
			run.frames( frames, 45, 46, 47, 48 );
			attack = new Animation( 12, false );
			attack.frames( frames, 43, 44 );
			die = new Animation( 12, false );
			die.frames( frames, 49, 50, 51 );
			play( idle );
		}

		@Override
		protected Item thrownItem() {
			return ((BruteBot) ch).count == 2 ? new Tomahawk() : new Bolas();
		}
	}
}
