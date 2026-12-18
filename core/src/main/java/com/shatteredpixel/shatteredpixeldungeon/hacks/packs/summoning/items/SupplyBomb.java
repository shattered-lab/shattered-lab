/*
 * Shattered Lab, content pack "Summoning: items".
 * SupplyBomb: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Bomb: after the fuse it becomes a supply station, a cloud that slowly heals and feeds the hero standing in it. The fork's one was a bomb lying 50 turns on the floor; here the cloud lasts 40 turns.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;

public class SupplyBomb extends Bomb {

	{
		image = SummonSheet.SUPPLY_BOMB;
	}

	@Override
	public boolean explodesDestructively() {
		return false;
	}

	@Override
	public void explode(int cell) {
		super.explode(cell);

		PathFinder.buildDistanceMap(cell, BArray.not(Dungeon.level.solid, null), 2);
		for (int i = 0; i < PathFinder.distance.length; i++) {
			if (PathFinder.distance[i] < Integer.MAX_VALUE) {
				GameScene.add(Blob.seed(i, SupplyCloud.LIFETIME, SupplyCloud.class));
			}
		}
		Sample.INSTANCE.play(Assets.Sounds.DRINK);
	}

	@Override
	public int value() {
		//prices of ingredients
		return quantity * (35 + 50);
	}
}
