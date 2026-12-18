// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's ExterminationIndicator (tcpd/effects/ExterminationIndicator.kt): a target mark that circles a monster
// Extermination wants dead.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.effects;

import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class ExterminationIndicator extends Image {

	private static final float TAU = 2 * (float) Math.PI;

	private final CharSprite target;

	private float tMove = Random.Float(TAU);
	private float tScale = Random.Float(TAU);
	private final int xFactor;
	private final int yFactor;
	private final float tDirection;
	private final float angular;

	public ExterminationIndicator(CharSprite target){
		super();
		this.target = target;
		copy(Icons.get(Icons.TARGET));
		originToCenter();

		xFactor = Random.Int(1, 7);
		int n;
		do {
			n = Random.Int(1, 7);
		} while (n == xFactor);
		yFactor = n;
		tDirection = Math.signum(Random.Float(-1f, 1f));
		float a = Random.Float(-0.5f, 0.5f);
		angular = a + Math.signum(a) * 0.75f;
	}

	@Override
	public void update(){
		super.update();

		angle += Game.elapsed * 180f * angular;
		tMove += Game.elapsed * tDirection;
		tScale += Game.elapsed * (float) Math.sqrt(2) * tDirection;
		tMove %= TAU;
		tScale %= TAU;

		scale.set((float) Math.cos(tScale) / 8 + 0.375f);

		visible = target.visible;
		if (visible){
			PointF p = target.center();
			point(p.x + (float) Math.cos(xFactor * tMove) * (target.width() - width()) / 2,
					p.y + (float) Math.sin(yFactor * tMove) * (target.height() - height()) / 2);
		}
	}

	private void point(float x, float y){
		this.x = x - (width / 2f);
		this.y = y - (height / 2f);
	}
}
