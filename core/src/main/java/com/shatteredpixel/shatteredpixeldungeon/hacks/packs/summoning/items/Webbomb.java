/*
 * Shattered Lab, content pack "Summoning: items".
 * Webbomb: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Bomb: bursts into a big web, no direct damage. Fuse of the fork's was instant; ours uses the regular fuse.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.WebParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;

public class Webbomb extends Bomb {

	{
		image = SummonSheet.WEB_BOMB;
	}

	@Override
	public boolean explodesDestructively() {
		return false;
	}

	@Override
	public void explode(int cell) {
		super.explode(cell);

		PathFinder.buildDistanceMap(cell, BArray.not(Dungeon.level.solid, null), 3);
		for (int i = 0; i < PathFinder.distance.length; i++) {
			if (PathFinder.distance[i] < Integer.MAX_VALUE) {
				GameScene.add(Blob.seed(i, Dungeon.level.pit[i] ? 5 : 30, Web.class));
				CellEmitter.get(i).burst(WebParticle.FACTORY, 3);
			}
		}
		Sample.INSTANCE.play(Assets.Sounds.PUFF);
	}

	@Override
	public int value() {
		//prices of ingredients
		return quantity * (35 + 40);
	}
}
