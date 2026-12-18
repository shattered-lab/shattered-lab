/*
 * Shattered Lab, content pack "Summoning: Abyss".
 * AbyssFlameTrap: ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3),
 * based on Shattered Pixel Dungeon by Evan Debenham (levels/traps/AbyssFlameTrap.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.abyss;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;

public class AbyssFlameTrap extends Trap {

	{
		color = WHITE;
		shape = DIAMOND;
	}

	@Override
	public void activate() {
		for (int i : PathFinder.NEIGHBOURS9) {
			int cell = pos + i;
			if (Dungeon.level.insideMap(cell) && !Dungeon.level.solid[cell]) {
				GameScene.add(Blob.seed(cell, 6, YogWall.class));
			}
		}
		Sample.INSTANCE.play(Assets.Sounds.BURNING);
	}
}
