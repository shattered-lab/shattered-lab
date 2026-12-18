// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.shadow;

import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DemonSpawner;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.DemonSpawnerRoom;
import com.watabou.utils.Point;

/** The native Halls spawner painter, with Antiworld's portal and floor tile atlas. */
public class ShadowSpawnerRoom extends DemonSpawnerRoom {

	@Override
	public void paint(Level level){
		Painter.fill(level, this, Terrain.WALL);
		Painter.fill(level, this, 1, Terrain.EMPTY);
		Point c = center();
		entrance().set(Door.Type.UNLOCKED);
		DemonSpawner spawner = new ShadowMobs.Spawner();
		spawner.pos = level.pointToCell(c);
		Statistics.spawnersAlive++;
		spawner.spawnRecorded = true;
		level.mobs.add(spawner);

		CustomFloor vis = new ShadowFloor();
		vis.setRect(left + 1, top + 1, width() - 2, height() - 2);
		level.customTiles.add(vis);
	}

	public static class ShadowFloor extends CustomFloor {
		{ texture = ShadowZoneLevel.DIR + "shadow_special.png"; }
	}
}
