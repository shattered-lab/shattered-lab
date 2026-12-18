/*
 * Shattered Lab, content pack "Re-ARranged: Adventurer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Sprites of the Engineer's buildings (the fork's BarricadeSprite, WatchTowerSprite, CannonSprite,
 * MachineGunSprite and MortarSprite). Buildings never show alert, sleep or lost marks. The shells and
 * bullets they fire are the firearms pack's sprites (GunSheet).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.engineer;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.AdventurerSheet;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.GunSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

public class BuildingSprites {

	//a building: one still frame, no emotes
	public static abstract class Still extends MobSprite {

		protected TextureFilm still(String texture, int w, int h){
			texture( texture );
			TextureFilm frames = new TextureFilm( this.texture, w, h );
			idle = new Animation( 20, true );
			idle.frames( frames, 0 );
			die = new Animation( 20, false );
			die.frames( frames, 0 );
			return frames;
		}

		@Override
		public void showAlert() {
			//do nothing
		}

		@Override
		public void showSleep() {
			//do nothing
		}

		@Override
		public void showLost() {
			//do nothing
		}

		@Override
		public void onComplete(Animation anim) {
			if (anim == zap) {
				idle();
			} else {
				super.onComplete(anim);
			}
		}
	}

	public static class BarricadeSprite extends Still {
		public BarricadeSprite() {
			super();
			still( AdventurerSheet.BARRICADE, 11, 10 );
			play( idle );
		}

		@Override
		public void turnTo(int from, int to) {
			//do nothing
		}
	}

	public static class WatchTowerSprite extends Still {
		public WatchTowerSprite() {
			super();
			still( AdventurerSheet.WATCHTOWER, 9, 11 );
			play( idle );
		}

		@Override
		public void turnTo(int from, int to) {
			//do nothing
		}
	}

	public static class CannonSprite extends Still {
		public CannonSprite() {
			super();
			TextureFilm frames = still( AdventurerSheet.CANNON, 16, 11 );
			attack = new Animation( 10, false );
			attack.frames( frames, 1, 2, 3, 5, 4, 5, 4, 5, 4, 5, 0 );
			zap = attack.clone();
			play( idle );
		}

		//fires a shell at the first thing on the way to cell
		@Override
		public void zap( int cell ) {
			final Ballistica aim = new Ballistica(ch.pos, cell, Ballistica.PROJECTILE);
			turnTo( ch.pos, cell );
			play( zap );
			((MissileSprite)parent.recycle( MissileSprite.class )).
					reset( this, aim.collisionPos, new CannonShot(), new Callback() {
						@Override
						public void call() {
							ch.onAttackComplete();
						}
					} );
		}
	}

	public static class MachineGunSprite extends Still {
		public MachineGunSprite() {
			super();
			TextureFilm frames = still( AdventurerSheet.MACHINEGUN, 16, 11 );
			attack = new Animation( 15, false );
			attack.frames( frames, 1, 2, 3, 4, 3, 4, 0 );
			zap = attack.clone();
			play( idle );
		}

		@Override
		public void attack( int cell ) {
			zap(cell);
			CellEmitter.get(ch.pos).burst(SmokeParticle.FACTORY, 2);
			CellEmitter.center(ch.pos).burst(BlastParticle.FACTORY, 2);
			Sample.INSTANCE.play( Assets.Sounds.HIT_CRUSH, 1, Random.Float(0.33f, 0.66f) );
			((MissileSprite)parent.recycle( MissileSprite.class )).
					reset( this, cell, new MachineGunBullet(), new Callback() {
						@Override
						public void call() {
							ch.onAttackComplete();
						}
					} );
		}
	}

	public static class MortarSprite extends Still {
		public MortarSprite() {
			super();
			TextureFilm frames = still( AdventurerSheet.MORTAR, 12, 15 );
			attack = new Animation( 10, false );
			attack.frames( frames, 0, 1, 2, 3, 0 );
			zap = attack.clone();
			play( idle );
		}

		//drops a bomb right on cell, over anything in the way
		@Override
		public void zap( int cell ) {
			turnTo( ch.pos, cell );
			play( zap );
			((MissileSprite)parent.recycle( MissileSprite.class )).
					reset( this, cell, new MineShot(), new Callback() {
						@Override
						public void call() {
							ch.onAttackComplete();
						}
					} );
		}
	}

	//what flies through the air
	public static class CannonShot extends Item {
		{
			image = GunSheet.GRENADE_RED;
		}
	}

	public static class MachineGunBullet extends Item {
		{
			image = GunSheet.SINGLE_BULLET;
		}
	}

	public static class MineShot extends Item {
		{
			image = GunSheet.ROCKET;
		}
	}
}
