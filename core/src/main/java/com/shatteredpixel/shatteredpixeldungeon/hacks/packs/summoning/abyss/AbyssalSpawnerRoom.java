/*
 * Shattered Lab, content pack "Summoning: Abyss".
 * AbyssalSpawnerRoom: ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3),
 * based on Shattered Pixel Dungeon by Evan Debenham (levels/rooms/special/AbyssalSpawnerRoom.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.abyss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DemonSpawner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance.EntranceRoom;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Point;

public class AbyssalSpawnerRoom extends SpecialRoom {

	@Override
	public void paint(Level level) {
		Painter.fill(level, this, Terrain.WALL);
		Painter.fill(level, this, 1, Terrain.EMPTY);

		Point c = center();
		int cx = c.x;
		int cy = c.y;

		Door door = entrance();
		door.set(Door.Type.UNLOCKED);

		AbyssalSpawner spawner = new AbyssalSpawner();
		spawner.pos = cx + cy * level.width();
		level.mobs.add(spawner);

		CustomFloor vis = new CustomFloor();
		vis.setRect(left + 1, top + 1, width() - 2, height() - 2);
		level.customTiles.add(vis);
	}

	@Override
	public boolean connect(Room room) {
		if (room instanceof EntranceRoom) return false;
		return super.connect(room);
	}

	@Override
	public boolean canPlaceTrap(Point p) {
		return false;
	}

	@Override
	public boolean canPlaceWater(Point p) {
		return false;
	}

	@Override
	public boolean canPlaceGrass(Point p) {
		return false;
	}

	public static class CustomFloor extends CustomTilemap {

		{
			texture = SummoningAbyss.ENV_DIR + "abyss_special.png";
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			int cell = tileX + tileY * Dungeon.level.width();
			int[] map = Dungeon.level.map;
			int[] data = new int[tileW * tileH];
			for (int i = 0; i < data.length; i++) {
				if (i % tileW == 0) {
					cell = tileX + (tileY + i / tileW) * Dungeon.level.width();
				}

				Mob m = Dungeon.level.findMob(cell);
				if ((m instanceof AbyssalSpawner || m instanceof DemonSpawner) && i > 0 && i + 1 < data.length) {
					data[i - 1] = 5 + 4 * 8;
					data[i] = 6 + 4 * 8;
					data[i + 1] = 7 + 4 * 8;
					i++;
					cell++;
				} else if (map[cell] == Terrain.EMPTY_DECO) {
					if (Statistics.amuletObtained) {
						data[i] = 31;
					} else {
						data[i] = 27;
					}
				} else {
					data[i] = 19;
				}

				cell++;
			}
			v.map(data, tileW);
			return v;
		}
	}
}
