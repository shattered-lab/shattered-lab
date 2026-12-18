/*
 * Shattered Lab, content pack "Summoning: Abyss".
 * CalamityTrap: ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3),
 * based on Shattered Pixel Dungeon by Evan Debenham (levels/traps/CalamityTrap.java).
 * Reuses FiringSnapper.FireKeeper from experienced_fishing.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.abyss;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.fishing.FiringSnapper;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;

public class CalamityTrap extends Trap {

	{
		color = ORANGE;
		shape = WAVES;
	}

	@Override
	public void activate() {
		PathFinder.buildDistanceMap(pos, BArray.not(Dungeon.level.solid, null), 3);
		for (int i = 0; i < PathFinder.distance.length; i++) {
			if (PathFinder.distance[i] < Integer.MAX_VALUE) {
				if (Dungeon.level.pit[i] || Dungeon.level.water[i]) {
					GameScene.add(Blob.seed(i, 4, FiringSnapper.FireKeeper.class));
				} else {
					GameScene.add(Blob.seed(i, 20, FiringSnapper.FireKeeper.class));
				}
				CellEmitter.get(i).burst(FlameParticle.FACTORY, 18);
			}
		}
		Sample.INSTANCE.play(Assets.Sounds.BURNING);
	}
}
