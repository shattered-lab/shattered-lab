/*
 * Shattered Lab, content pack "Sprouted: loose items".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F actors/mobs/npcs/SeekingClusterBombNPC.java): a released seeking cluster bomb. As the seeking bomb, but its
 * blast is a bomb's blast on each of the 24 cells of the 5x5 square around it, each with a chance of 1 in 3
 * (none on its own cell). It looks like the seeking bomb, as in the fork.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.watabou.utils.Random;

public class SeekingClusterBombNPC extends SeekingBombNPC {

	public static SeekingClusterBombNPC spawnAt( int pos ) {
		return spawn( new SeekingClusterBombNPC(), pos );
	}

	//F attackProc and die: each cell of NEIGHBOURS8DIST2 blows up with a chance of 1 in 3 (cells off the map skipped)
	@Override
	protected void blast() {
		int w = Dungeon.level.width();
		int px = pos % w, py = pos / w;
		Bomb bomb = new Bomb();
		for (int dy = -2; dy <= 2; dy++) {
			for (int dx = -2; dx <= 2; dx++) {
				if (dx == 0 && dy == 0) continue;
				int x = px + dx, y = py + dy;
				if (x < 0 || y < 0 || x >= w || y >= Dungeon.level.height()) continue;
				if (Random.Int( 3 ) == 0) {
					bomb.explode( x + y * w );
				}
			}
		}
	}
}
