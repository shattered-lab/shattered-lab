/*
 * Shattered Lab, content pack "Re-ARranged: Medic".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The cannon: a sturdy gun the hero fires for 6 bullets; its shell flies to the first thing in its way.
 * The fork's Adventurer talent that makes it cheaper and stronger cannot be had by the Medic and is left out.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.buildings;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.GunSheet;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.MedicSheet;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.MedicShot;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

public class Cannon extends Artillery {

	{
		spriteClass = CannonSprite.class;

		actPriority = HERO_PRIO-1;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(10, 30);
	}

	@Override
	protected int bulletsNeeded() {
		return 6;
	}

	@Override
	protected int bulletsUsed() {
		return 6;
	}

	@Override
	protected int minDamage() {
		return 40;
	}

	@Override
	protected int maxDamage() {
		return 100;
	}

	@Override
	protected int landing( int target ) {
		return new Ballistica(pos, target, Ballistica.PROJECTILE).collisionPos;
	}

	public static class CannonSprite extends MobSprite {

		private int cellToAttack;

		public CannonSprite() {
			super();

			texture( MedicSheet.CANNON );

			TextureFilm frames = new TextureFilm( texture, 16, 11 );

			idle = new Animation( 20, true );
			idle.frames( frames, 0 );

			die = new Animation( 20, false );
			die.frames( frames, 0 );

			attack = new Animation( 10, false );
			attack.frames( frames, 1, 2, 3, 5, 4, 5, 4, 5, 4, 5, 0 );

			zap = attack.clone();

			play( idle );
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
		public void zap( int cell ) {
			cellToAttack = new Ballistica(ch.pos, cell, Ballistica.PROJECTILE).collisionPos;

			turnTo( ch.pos, cell );
			play( zap );

			((MissileSprite)parent.recycle( MissileSprite.class )).
					reset( this, cellToAttack, new MedicShot(GunSheet.GRENADE_RED, 3f), new Callback() {
						@Override
						public void call() {
							ch.onAttackComplete();
						}
					} );
		}
	}
}
