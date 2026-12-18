/* Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon;

import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;

public class HalomethaneFlameParticle extends PixelParticle.Shrinking {

	public static final Emitter.Factory FACTORY = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((HalomethaneFlameParticle)emitter.recycle( HalomethaneFlameParticle.class )).reset( x, y );
		}
		@Override
		public boolean lightMode() {
			return true;
		};
	};

	public HalomethaneFlameParticle() {
		super();

			color(0x00DFFF);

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
