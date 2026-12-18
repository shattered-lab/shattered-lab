/*
 * Shattered Lab, content pack "Re-ARranged: Medic".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The gamma ray gun's green beam (the fork's Beam.GreenRay). The game's Beam cannot be extended from a pack,
 * so this is the same image effect with the fork's green ray picture: stretched from the shooter to the
 * target, it fades and narrows over one second.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic;

import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;

public class GreenRay extends Image {

	private static final double A = 180 / Math.PI;

	private static final float DURATION = 1f;

	private float timeLeft = DURATION;

	public GreenRay( PointF s, PointF e ) {
		super( MedicSheet.GREEN_RAY );

		origin.set( 0, height / 2 );

		x = s.x - origin.x;
		y = s.y - origin.y;

		float dx = e.x - s.x;
		float dy = e.y - s.y;
		angle = (float)(Math.atan2( dy, dx ) * A);
		scale.x = (float)Math.sqrt( dx * dx + dy * dy ) / width;

		GameScene.addBloomObject( this );
	}

	@Override
	public void update() {
		super.update();

		float p = timeLeft / DURATION;
		alpha( p );
		scale.set( scale.x, p );

		if ((timeLeft -= Game.elapsed) <= 0) {
			killAndErase();
		}
	}

	@Override
	public void draw() {
		Blending.setLightMode();
		super.draw();
		Blending.setNormalMode();
	}
}
