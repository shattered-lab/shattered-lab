/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the sprites of the lair monsters, frames as in the fork's SkeletonKingSprite, SkeletonHand1Sprite and
 * SkeletonHand2Sprite (one sheet: the fork has no picture of its own for the second hand), CrabKingSprite,
 * ShellSprite, ThiefKingSprite, BanditKingSprite, ShadowYogSprite and OrbOfZotSprite (its attack draws a death
 * ray to the cell it aims at, as the fork's does).
 * Port notes: the fork's Crab King and Thief King popped from cell to cell; here they move like any monster,
 * as 4.0.2 waits for a moving sprite. Their ranged attack throws the fork's wave and a dart, as in the fork.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;

public class BossSprites {

	public static class SkeletonKing extends MobSprite {

		public SkeletonKing() {
			super();

			texture( BossSheet.SKELETON_KING );
			TextureFilm frames = new TextureFilm( texture, 16, 16 );

			idle = new Animation( 5, true );
			idle.frames( frames, 0, 1, 2 );

			run = new Animation( 6, true );
			run.frames( frames, 3, 4 );

			attack = new Animation( 5, false );
			attack.frames( frames, 5, 6, 7 );

			die = new Animation( 5, false );
			die.frames( frames, 8, 9, 10, 11, 12, 13 );

			play( idle );
		}
	}

	//the burning hand; the rooting hand is the same picture without the flames
	public static class SkeletonHand extends MobSprite {

		public SkeletonHand() {
			super();

			texture( BossSheet.SKELETON_HAND );
			TextureFilm frames = new TextureFilm( texture, 16, 16 );

			idle = new Animation( 2, true );
			idle.frames( frames, 0, 1 );

			run = new Animation( 4, true );
			run.frames( frames, 0, 1 );

			attack = new Animation( 5, false );
			attack.frames( frames, 2, 3, 4, 5 );

			die = new Animation( 5, false );
			die.frames( frames, 6, 7, 8, 9 );

			play( idle );
		}

		protected boolean burning() {
			return true;
		}

		@Override
		public void link( Char ch ) {
			super.link( ch );
			if (burning()) add( State.BURNING );
		}

		@Override
		public void die() {
			super.die();
			remove( State.BURNING );
		}
	}

	public static class SkeletonHandRoots extends SkeletonHand {
		@Override
		protected boolean burning() {
			return false;
		}
	}

	//a thrower: past melee range the attack throws a picture at the cell and lands when it arrives
	public static abstract class Thrower extends MobSprite {

		protected Animation cast;

		protected abstract Item missile();

		@Override
		public void attack( int cell ) {
			if (!Dungeon.level.adjacent( cell, ch.pos )) {
				((MissileSprite) parent.recycle( MissileSprite.class )).reset( ch.pos, cell, missile(), new Callback() {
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
			if (anim == cast) {
				idle();
			} else {
				super.onComplete( anim );
			}
		}
	}

	public static class CrabKing extends Thrower {

		public CrabKing() {
			super();

			texture( BossSheet.CRAB_KING );
			TextureFilm frames = new TextureFilm( texture, 16, 16 );

			idle = new Animation( 2, true );
			idle.frames( frames, 0, 1, 2, 3, 10, 11, 12 );

			run = new Animation( 15, true );
			run.frames( frames, 4, 5, 6, 10, 11, 12 );

			attack = new Animation( 15, false );
			attack.frames( frames, 7, 8, 9 );

			cast = attack.clone();

			die = new Animation( 8, false );
			die.frames( frames, 8, 9, 10, 10, 10, 10, 10, 10 );

			play( idle );
		}

		@Override
		protected Item missile() {
			return new Wave();
		}
	}

	//the picture of the Crab King's thrown wave
	public static class Wave extends Item {
		{
			image = BossSheet.WAVE;
		}
	}

	public static class Shell extends MobSprite {

		public Shell() {
			super();

			texture( BossSheet.SHELL );
			TextureFilm frames = new TextureFilm( texture, 16, 16 );

			idle = new Animation( 10, true );
			idle.frames( frames, 0, 0, 0, 0, 0, 0, 0, 0, 0 );

			run = idle.clone();
			die = idle.clone();
			attack = idle.clone();
			zap = attack.clone();

			idle();
		}
	}

	public static class ThiefKing extends Thrower {

		public ThiefKing() {
			super();

			texture( BossSheet.THIEF_KING );
			TextureFilm frames = new TextureFilm( texture, 16, 16 );

			idle = new Animation( 2, true );
			idle.frames( frames, 0, 0, 0, 0 );

			run = new Animation( 15, true );
			run.frames( frames, 1, 2, 3, 4, 5 );

			attack = new Animation( 15, false );
			attack.frames( frames, 6, 7, 8 );

			cast = new Animation( 15, false );
			cast.frames( frames, 9, 10 );

			die = new Animation( 8, false );
			die.frames( frames, 11, 12, 13, 14 );

			play( idle );
		}

		@Override
		protected Item missile() {
			return new Dart();
		}

		@Override
		public void link( Char ch ) {
			super.link( ch );
			add( State.LEVITATING );
		}

		@Override
		public void die() {
			super.die();
			remove( State.LEVITATING );
		}
	}

	public static class BanditKing extends MobSprite {

		public BanditKing() {
			super();

			texture( BossSheet.BANDIT_KING );
			TextureFilm film = new TextureFilm( texture, 12, 13 );

			idle = new Animation( 1, true );
			idle.frames( film, 0, 0, 0, 1, 0, 0, 0, 0, 1 );

			run = new Animation( 15, true );
			run.frames( film, 0, 0, 2, 3, 3, 4 );

			die = new Animation( 10, false );
			die.frames( film, 1, 1, 5, 5, 5 );

			attack = new Animation( 12, false );
			attack.frames( film, 10, 11, 12, 0 );

			idle();
		}

		@Override
		public void link( Char ch ) {
			super.link( ch );
			add( State.LEVITATING );
		}

		@Override
		public void die() {
			super.die();
			remove( State.LEVITATING );
		}
	}

	public static class ShadowYog extends MobSprite {

		public ShadowYog() {
			super();

			texture( BossSheet.SHADOW_YOG );
			TextureFilm frames = new TextureFilm( texture, 20, 19 );

			idle = new Animation( 10, true );
			idle.frames( frames, 0, 1, 2, 2, 1, 0, 3, 4, 4, 3, 0, 5, 6, 6, 5 );

			run = new Animation( 12, true );
			run.frames( frames, 0 );

			attack = new Animation( 12, false );
			attack.frames( frames, 0 );

			zap = attack.clone();

			die = new Animation( 10, false );
			die.frames( frames, 0, 7, 8, 9 );

			play( idle );
		}

		@Override
		public void die() {
			super.die();
			Splash.at( center(), blood(), 12 );
		}
	}

	public static class OrbOfZot extends MobSprite {

		private int attackPos;

		public OrbOfZot() {
			super();

			texture( BossSheet.ORB_OF_ZOT_MOB );
			TextureFilm frames = new TextureFilm( texture, 16, 18 );

			idle = new Animation( 2, true );
			idle.frames( frames, 1, 2, 3, 4 );

			run = new Animation( 12, true );
			run.frames( frames, 2, 3, 4 );

			attack = new Animation( 8, false );
			attack.frames( frames, 1, 5 );

			die = new Animation( 8, false );
			die.frames( frames, 1, 0, 6 );

			play( idle );
		}

		@Override
		public void attack( int cell ) {
			attackPos = cell;
			super.attack( cell );
		}

		@Override
		public void onComplete( Animation anim ) {
			if (anim == attack && ch != null
					&& (Dungeon.level.heroFOV[ch.pos] || Dungeon.level.heroFOV[attackPos])) {
				parent.add( new Beam.DeathRay( center(), DungeonTilemap.raisedTileCenterToWorld( attackPos ) ) );
			}
			super.onComplete( anim );
		}
	}
}
