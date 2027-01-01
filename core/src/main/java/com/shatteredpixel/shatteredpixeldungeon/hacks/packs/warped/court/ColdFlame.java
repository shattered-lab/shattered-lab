/*
 * Shattered Lab, content pack "Warped: the Rat King's court".
 * ColdFlame: the particle of frost fire, the game's flame in ice blue (the fork draws it with its own effect kit).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.court;

import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;

public class ColdFlame extends PixelParticle.Shrinking {

	public static final Emitter.Factory FACTORY = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((ColdFlame) emitter.recycle( ColdFlame.class )).reset( x, y );
		}

		@Override
		public boolean lightMode() {
			return true;
		}
	};

	public ColdFlame() {
		super();
		color( 0x2266EE );
		lifespan = 0.6f;
		acc.set( 0, -80 );
	}

	public void reset( float x, float y ) {
		revive();
		this.x = x;
		this.y = y;
		left = lifespan;
		size = 4;
		speed.set( 0 );
	}

	@Override
	public void update() {
		super.update();
		float p = left / lifespan;
		am = p > 0.8f ? (1 - p) * 5 : 1;
	}
}
