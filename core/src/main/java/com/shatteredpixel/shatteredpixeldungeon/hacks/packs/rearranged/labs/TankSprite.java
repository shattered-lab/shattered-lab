// From Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged and Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.labs;

import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.GunSheet;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;

public class TankSprite extends MobSprite {

	int cellToAttack;

	public TankSprite() {
		super();

		texture( RearrangedLabs.DIR + "tank.png" );

		TextureFilm frames = new TextureFilm( texture, 25, 15 );

		idle = new Animation( 10, true );
		idle.frames( frames, 0, 1 );

		run = new Animation( 10, true );
		run.frames( frames, 2, 3 );

		attack = new Animation( 30, false );
		attack.frames( frames, 4, 5, 6, 5, 6 );

		zap = new Animation( 15, false );
		zap.frames( frames, 7, 8, 8, 9, 9, 8, 8, 0, 0 );

		die = new Animation( 40, false );
		die.frames( frames, 10, 10, 11, 11, 11, 12, 12, 12, 12, 13, 13, 13, 13, 14, 14, 14, 15, 15, 16, 16 );

		play( idle );
	}

	public void zap( int cell ) {

		cellToAttack = cell;

		turnTo( ch.pos , cell );
		play( zap );

		CellEmitter.get(ch.pos).burst(SmokeParticle.FACTORY, 2);
		CellEmitter.center(ch.pos).burst(BlastParticle.FACTORY, 4);
		((MissileSprite)parent.recycle( MissileSprite.class )).
				reset( this, cellToAttack, new TankShot(), new Callback() {

					@Override
					public void call() {
						ch.onAttackComplete();
					}
				} );
	}

	@Override
	public void die() {
		emitter().burst( Speck.factory( Speck.WOOL ), 8 );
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

	public class TankShot extends Item {
		{
			image = GunSheet.ROCKET;
		}
	}
}
