/*
 * Shattered Lab, content pack "Warped: wands, rings, artifacts & bombs".
 * ClusterBomb: from Warped Pixel Dungeon (GabriWar, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.arcana;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class ClusterBomb extends Bomb {

	{
		image = ArcanaSheet.CLUSTER_BOMB;
	}

	//a primary blast, then each cell of the surrounding 5x5 has a 1 in 3 chance of a secondary one
	@Override
	public void explode(int cell) {
		super.explode(cell);

		int w = Dungeon.level.width();
		int px = cell % w;
		int py = cell / w;
		for (int dy = -2; dy <= 2; dy++) {
			for (int dx = -2; dx <= 2; dx++) {
				if (dx == 0 && dy == 0) continue;
				int nx = px + dx;
				int ny = py + dy;
				if (nx < 0 || nx >= w || ny < 0 || ny >= Dungeon.level.height()) continue;
				int c = nx + ny * w;
				if (Dungeon.level.solid[c]) continue;
				if (Random.Int(3) == 0) {
					super.explode(c);
				}
			}
		}
	}

	@Override
	public int value() {
		return 20 * quantity;
	}
}
