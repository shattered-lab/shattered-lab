/*
 * Shattered Lab, content pack "Magic Ling: tomb monsters".
 * Sprite classes of its monsters: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), rewritten for 4.0.2.
 * Frame sizes and animations are the fork's.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.MovieClip.Animation;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Callback;

public class TombSprites {

	public static final String DIR = "sprites/packs/magicling_mobs_tomb/";

	private static int[] frames( int from, int to ){
		int[] out = new int[to - from + 1];
		for (int i = 0; i < out.length; i++) out[i] = from + i;
		return out;
	}

	//a frame held for a while, as the fork's long idle loops do
	private static int[] hold( int frame, int times, int... then ){
		int[] out = new int[times + then.length];
		for (int i = 0; i < times; i++) out[i] = frame;
		System.arraycopy( then, 0, out, times, then.length );
		return out;
	}

	private static int[] join( int[]... parts ){
		int n = 0;
		for (int[] p : parts) n += p.length;
		int[] out = new int[n];
		int i = 0;
		for (int[] p : parts){
			System.arraycopy( p, 0, out, i, p.length );
			i += p.length;
		}
		return out;
	}

	private static Animation anim( TextureFilm film, int fps, boolean loop, int... f ){
		Animation a = new Animation( fps, loop );
		a.frames( film, toObjects( f ) );
		return a;
	}

	private static Object[] toObjects( int[] f ){
		Object[] out = new Object[f.length];
		for (int i = 0; i < f.length; i++) out[i] = f[i];
		return out;
	}

	public static class GraveRatSprite extends MobSprite {
		public GraveRatSprite() {
			super();
			texture( DIR + "rat_graveyard.png" );
			TextureFilm film = new TextureFilm( texture, 16, 16 );
			idle = anim( film, 10, true, hold( 0, 20, 1, 2, 3, 4, 5, 6 ) );
			run = anim( film, 10, true, frames( 7, 11 ) );
			attack = anim( film, 16, false, frames( 12, 15 ) );
			die = anim( film, 14, false, frames( 16, 19 ) );
			play( idle );
		}
	}

	public static class WormSprite extends MobSprite {
		public WormSprite() {
			super();
			texture( DIR + "tomb_worm.png" );
			TextureFilm film = new TextureFilm( texture, 24, 16 );
			idle = anim( film, 5, true, frames( 0, 6 ) );
			run = anim( film, 10, true, frames( 7, 12 ) );
			attack = anim( film, 16, false, frames( 13, 16 ) );
			die = anim( film, 14, false, frames( 17, 21 ) );
			play( idle );
		}
	}

	public static class MummySprite extends MobSprite {
		public MummySprite() {
			super();
			texture( DIR + "cadaver.png" );
			TextureFilm film = new TextureFilm( texture, 21, 21 );
			idle = anim( film, 3, true, frames( 0, 9 ) );
			run = anim( film, 12, true, frames( 10, 20 ) );
			attack = anim( film, 16, false, frames( 21, 24 ) );
			die = anim( film, 12, false, frames( 25, 29 ) );
			play( idle );
		}
	}

	public static class WispSprite extends MobSprite {
		public WispSprite() {
			super();
			texture( DIR + "wisp.png" );
			TextureFilm film = new TextureFilm( texture, 16, 16 );
			idle = anim( film, 5, true, frames( 0, 7 ) );
			run = anim( film, 10, true, frames( 8, 13 ) );
			attack = anim( film, 20, false, frames( 14, 18 ) );
			die = anim( film, 14, false, frames( 19, 24 ) );
			play( idle );
		}

		@Override
		public int blood() {
			return 0xFF44DDEE;
		}
	}

	//the acolyte's wisps: the same, darker and red
	public static class WispDeadSprite extends WispSprite {
		public WispDeadSprite() {
			super();
			brightness( 0.75f );
			tint( 1, 0.4f, 0.4f, 0.4f );
		}

		@Override
		public void resetColor() {
			super.resetColor();
			brightness( 0.75f );
			tint( 1, 0.4f, 0.4f, 0.4f );
		}
	}

	public static class ThiefSoulSprite extends MobSprite {
		public ThiefSoulSprite() {
			super();
			texture( DIR + "tomb_robber.png" );
			TextureFilm film = new TextureFilm( texture, 17, 15 );
			idle = anim( film, 10, true, join( hold( 0, 9, 1 ), hold( 2, 9, 3 ) ) );
			run = anim( film, 14, true, frames( 4, 9 ) );
			attack = anim( film, 14, false, frames( 10, 12 ) );
			die = anim( film, 14, false, frames( 13, 16 ) );
			play( idle );
		}
	}

	public static class NecroScoutSprite extends MobSprite {
		public NecroScoutSprite() {
			super();
			texture( DIR + "necro_scout.png" );
			TextureFilm film = new TextureFilm( texture, 22, 19 );
			idle = anim( film, 10, true, join( hold( 0, 10, 1 ), hold( 2, 11, 3 ) ) );
			run = anim( film, 14, true, frames( 4, 12 ) );
			attack = anim( film, 16, false, frames( 13, 16 ) );
			die = anim( film, 14, false, frames( 17, 21 ) );
			play( idle );
		}
	}

	public static class NecroPioneerSprite extends MobSprite {
		public NecroPioneerSprite() {
			super();
			texture( DIR + "nec_striker.png" );
			TextureFilm film = new TextureFilm( texture, 30, 20 );
			idle = anim( film, 12, true, frames( 0, 9 ) );
			run = anim( film, 12, true, frames( 10, 16 ) );
			attack = anim( film, 20, false, frames( 17, 21 ) );
			zap = anim( film, 20, false, frames( 22, 26 ) );
			die = anim( film, 12, false, frames( 28, 31 ) );
			play( idle );
		}

		@Override
		public void onComplete( Animation anim ) {
			super.onComplete( anim );
			if (anim == zap) idle();
		}
	}

	public static class NecroGuardSprite extends MobSprite {
		public NecroGuardSprite() {
			super();
			texture( DIR + "necro_soldier.png" );
			TextureFilm film = new TextureFilm( texture, 25, 21 );
			idle = anim( film, 5, true, frames( 0, 5 ) );
			run = anim( film, 14, true, frames( 6, 13 ) );
			attack = anim( film, 16, false, frames( 14, 17 ) );
			die = anim( film, 14, false, frames( 18, 21 ) );
			play( idle );
		}
	}

	//shoots crossbow bolts (shown as darts) at anything not next to it
	public static class NecroArcherSprite extends MobSprite {
		private Animation cast;

		public NecroArcherSprite() {
			super();
			texture( DIR + "necro_arbalester.png" );
			TextureFilm film = new TextureFilm( texture, 23, 17 );
			idle = anim( film, 9, true, hold( 0, 15, 1, 2, 3, 4 ) );
			attack = anim( film, 20, false, 5, 6, 7, 8, 0 );
			run = anim( film, 12, true, frames( 9, 16 ) );
			die = anim( film, 12, false, frames( 17, 21 ) );
			cast = attack.clone();
			play( idle );
		}

		@Override
		public void attack( int cell ) {
			if (!Dungeon.level.adjacent( cell, ch.pos )) {
				((MissileSprite)parent.recycle( MissileSprite.class )).reset( this, cell, new Dart(), new Callback() {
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

		//an extra bolt of a volley; it only shows, the archer resolves the hit itself
		public void volley( int cell ) {
			if (parent == null) return;
			((MissileSprite)parent.recycle( MissileSprite.class )).reset( this, cell, new Dart(), null );
		}
	}

	//a caster that channels a summoning on a cell (as the game's necromancer does)
	public abstract static class SummonerSprite extends MobSprite {

		protected Animation charging;
		private Emitter summoningFx;

		protected abstract boolean summoning();
		protected abstract int summoningPos();
		protected abstract int fxSpeck();
		protected abstract int doneSpeck();
		protected abstract String doneSound();

		@Override
		public void link( Char ch ) {
			super.link( ch );
			if (summoning()) zap( summoningPos() );
		}

		@Override
		public void update() {
			super.update();
			if (summoningFx != null && ch != null && summoningPos() != -1){
				summoningFx.visible = Dungeon.level.heroFOV[summoningPos()];
			}
		}

		@Override
		public void die() {
			super.die();
			cancelSummoning();
		}

		@Override
		public void kill() {
			super.kill();
			cancelSummoning();
		}

		public void cancelSummoning(){
			if (summoningFx != null){
				summoningFx.on = false;
				summoningFx = null;
			}
		}

		public void finishSummoning(){
			if (summoningFx != null) {
				if (summoningFx.visible) {
					Sample.INSTANCE.play( doneSound() );
					summoningFx.burst( Speck.factory( doneSpeck() ), 5 );
				} else {
					summoningFx.on = false;
				}
				summoningFx = null;
			}
			idle();
		}

		@Override
		public void zap( int cell ) {
			super.zap( cell );
			if (ch != null && summoning()){
				if (summoningFx != null) summoningFx.on = false;
				summoningFx = CellEmitter.get( summoningPos() );
				summoningFx.pour( Speck.factory( fxSpeck() ), 0.2f );
				summoningFx.visible = Dungeon.level.heroFOV[summoningPos()];
				if (visible || summoningFx.visible) Sample.INSTANCE.play( Assets.Sounds.CHARGEUP, 1f, 0.8f );
			}
		}

		@Override
		public void onComplete( Animation anim ) {
			super.onComplete( anim );
			if (anim == zap){
				if (ch != null && summoning()) play( charging );
				else idle();
			}
		}
	}

	public static class NecroAcolyteSprite extends SummonerSprite {
		public NecroAcolyteSprite() {
			super();
			texture( DIR + "nec_acolyte.png" );
			TextureFilm film = new TextureFilm( texture, 18, 17 );
			idle = anim( film, 14, true, join( hold( 0, 28, 1 ), hold( 2, 14, 3, 4 ) ) );
			run = anim( film, 14, true, frames( 5, 12 ) );
			zap = anim( film, 20, false, frames( 13, 17 ) );
			charging = anim( film, 14, true, frames( 13, 17 ) );
			die = anim( film, 14, false, frames( 18, 23 ) );
			attack = zap.clone();
			idle();
		}

		@Override protected boolean summoning(){ return ((NecroAcolyte)ch).summoning; }
		@Override protected int summoningPos(){ return ((NecroAcolyte)ch).summoningPos; }
		@Override protected int fxSpeck(){ return Speck.BLUE_LIGHT; }
		@Override protected int doneSpeck(){ return Speck.BLUE_LIGHT; }
		@Override protected String doneSound(){ return Assets.Sounds.BURNING; }
	}

	public static class HighNecromancerSprite extends SummonerSprite {
		public HighNecromancerSprite() {
			super();
			texture( DIR + "nec_tomb.png" );
			TextureFilm film = new TextureFilm( texture, 23, 23 );
			idle = anim( film, 5, true, frames( 0, 5 ) );
			run = anim( film, 14, true, frames( 6, 13 ) );
			attack = anim( film, 20, false, frames( 19, 23 ) );
			zap = anim( film, 20, false, frames( 14, 18 ) );
			charging = anim( film, 20, true, frames( 14, 18 ) );
			die = anim( film, 14, false, frames( 24, 28 ) );
			idle();
		}

		@Override protected boolean summoning(){ return ((HighNecromancer)ch).summoning; }
		@Override protected int summoningPos(){ return ((HighNecromancer)ch).summoningPos; }
		@Override protected int fxSpeck(){ return Speck.BLUE_LIGHT; }
		@Override protected int doneSpeck(){ return Speck.RATTLE; }
		@Override protected String doneSound(){ return Assets.Sounds.BONES; }
	}

	public static class NecroWarlockSprite extends MobSprite {
		public NecroWarlockSprite() {
			super();
			texture( DIR + "necro_warlock.png" );
			TextureFilm film = new TextureFilm( texture, 30, 20 );
			idle = anim( film, 5, true, frames( 0, 3 ) );
			run = anim( film, 14, true, frames( 4, 11 ) );
			attack = anim( film, 16, false, frames( 12, 15 ) );
			die = anim( film, 14, false, frames( 16, 19 ) );
			play( idle );
		}
	}

	public static class NecroCavalrySprite extends MobSprite {
		public NecroCavalrySprite() {
			super();
			texture( DIR + "necro_cavalry.png" );
			TextureFilm film = new TextureFilm( texture, 47, 30 );
			idle = anim( film, 5, true, frames( 0, 5 ) );
			run = anim( film, 14, true, frames( 6, 12 ) );
			attack = anim( film, 14, false, frames( 13, 16 ) );
			die = anim( film, 18, false, frames( 18, 23 ) );
			play( idle );
		}

		@Override
		public int blood() {
			return 0xFFcccccc;
		}
	}

	//its shriek flies as a shadow bolt; the hit is resolved by the monster
	public static class AggregatusSprite extends MobSprite {
		public AggregatusSprite() {
			super();
			texture( DIR + "aggregatus_of_grudge.png" );
			TextureFilm film = new TextureFilm( texture, 34, 30 );
			idle = anim( film, 10, true, frames( 0, 7 ) );
			run = anim( film, 10, true, frames( 8, 14 ) );
			attack = anim( film, 16, false, frames( 15, 18 ) );
			zap = attack.clone();
			die = anim( film, 14, false, frames( 19, 23 ) );
			play( idle );
		}

		@Override
		public void zap( int cell ) {
			turnTo( ch.pos, cell );
			play( zap );
			MagicMissile.boltFromChar( parent, MagicMissile.SHADOW, this, cell, new Callback() {
				@Override
				public void call() {
					((Aggregatus)ch).onZapComplete();
				}
			} );
			Sample.INSTANCE.play( Assets.Sounds.CHALLENGE, 1f, 0.7f );
		}

		@Override
		public void onComplete( Animation anim ) {
			if (anim == zap) {
				idle();
				return;
			}
			super.onComplete( anim );
		}

		@Override
		public int blood() {
			return 0xFF3AA0FF;
		}
	}

	public static class SkeletonDemonSprite extends MobSprite {
		public SkeletonDemonSprite() {
			super();
			texture( DIR + "bone_beast.png" );
			TextureFilm film = new TextureFilm( texture, 33, 24 );
			idle = anim( film, 5, true, frames( 0, 5 ) );
			run = anim( film, 14, true, frames( 6, 11 ) );
			attack = anim( film, 16, false, frames( 12, 15 ) );
			die = anim( film, 14, false, frames( 16, 20 ) );
			play( idle );
		}

		@Override
		public int blood() {
			return 0xFFcccccc;
		}
	}

	public static class SmallSkeletonDemonSprite extends MobSprite {
		public SmallSkeletonDemonSprite() {
			super();
			texture( DIR + "shard.png" );
			TextureFilm film = new TextureFilm( texture, 16, 16 );
			idle = anim( film, 12, true, frames( 0, 14 ) );
			run = anim( film, 12, true, frames( 15, 20 ) );
			attack = anim( film, 16, false, frames( 21, 24 ) );
			die = anim( film, 24, false, frames( 25, 29 ) );
			play( idle );
		}

		@Override
		public int blood() {
			return 0xFFcccccc;
		}
	}
}
