/*
 * Shattered Lab, content pack "Re-ARranged: Medic".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The mortar: its shell flies over walls and lands right on the chosen cell. As in the fork it needs 10
 * bullets to fire and a shot takes 6. The fork's Adventurer talent for it cannot be had by the Medic.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.buildings;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.GunSheet;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.MedicSheet;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.MedicShot;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

public class Mortar extends Artillery {

	{
		spriteClass = MortarSprite.class;

		actPriority = HERO_PRIO+1;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 5);
	}

	@Override
	protected int bulletsNeeded() {
		return 10;
	}

	@Override
	protected int bulletsUsed() {
		return 6;
	}

	@Override
	protected int minDamage() {
		return 20;
	}

	@Override
	protected int maxDamage() {
		return 100;
	}

	@Override
	protected int landing( int target ) {
		return target;
	}

	public static class MortarSprite extends MobSprite {

		private int cellToAttack;

		public MortarSprite() {
			super();

			texture( MedicSheet.MORTAR );

			TextureFilm frames = new TextureFilm( texture, 12, 15 );

			idle = new Animation( 20, true );
			idle.frames( frames, 0 );

			die = new Animation( 20, false );
			die.frames( frames, 0 );

			attack = new Animation( 10, false );
			attack.frames( frames, 0, 1, 2, 3, 0 );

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
			cellToAttack = cell;

			turnTo( ch.pos, cell );
			play( zap );

			((MissileSprite)parent.recycle( MissileSprite.class )).
					reset( this, cellToAttack, new MedicShot(GunSheet.ROCKET, 0.7f), new Callback() {
						@Override
						public void call() {
							ch.onAttackComplete();
						}
					} );
		}
	}
}
