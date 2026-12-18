/*
 * Shattered Lab, Antiworld tainted heroes (packs antiworld_tainted_*).
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 *
 * The fork's CrownVisual: a 16x16 picture that flies from one cell to another in 0.28 s, spinning or not.
 * Only a visual; the ability does the work.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.crown;

import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;

public class CrownVisual extends Image {

	private static final float TIME = 0.28f;

	private final PointF from, to;
	private final boolean spin;
	private float elapsed;

	public CrownVisual(int start, int end, String asset, boolean spin){
		super(asset);
		this.spin = spin;
		from = DungeonTilemap.tileCenterToWorld(start);
		to = DungeonTilemap.tileCenterToWorld(end);
		origin.set(8, 8);
		x = from.x - 8;
		y = from.y - 8;
	}

	@Override
	public void update(){
		super.update();
		elapsed += Game.elapsed;
		float t = Math.min(1, elapsed / TIME);
		x = from.x + (to.x - from.x) * t - 8;
		y = from.y + (to.y - from.y) * t - 8;
		if (spin) angle = t * 360;
		if (t >= 1) killAndErase();
	}
}
