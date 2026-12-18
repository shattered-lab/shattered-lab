/*
 * Shattered Lab, content pack "Summoning: Abyss".
 * BoomRoom: ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3),
 * based on Shattered Pixel Dungeon by Evan Debenham (levels/rooms/standard/BoomRoom.java).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.abyss;

import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.ArcaneBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.ShrapnelBomb;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Maze;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ExplosiveTrap;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

public class BoomRoom extends StandardRoom {

	@Override
	public int minWidth() {
		return 28;
	}

	@Override
	public int minHeight() {
		return 28;
	}

	@Override
	public int maxWidth() {
		return 28;
	}

	@Override
	public int maxHeight() {
		return 28;
	}

	@Override
	public int mobSpawnWeight() {
		return 0;
	}

	@Override
	public boolean canMerge(Level l, Room other, Point p, int mergeTerrain) {
		return false;
	}

	@Override
	public void paint(Level level) {
		Painter.fill(level, this, Terrain.WALL);
		Painter.fill(level, this, 1, Terrain.EMBERS);

		Maze.allowDiagonals = false;
		boolean[][] maze = Maze.generate(this);
		boolean[] passable = new boolean[width() * height()];

		Painter.fill(level, this, 1, Terrain.EMPTY);
		for (int x = 0; x < maze.length; x++) {
			for (int y = 0; y < maze[0].length; y++) {
				if (maze[x][y] == Maze.FILLED) {
					Painter.fill(level, x + left, y + top, 1, 1, Terrain.WALL_DECO);
				}
				passable[x + width() * y] = maze[x][y] == Maze.EMPTY;
			}
		}

		for (Door door : connected.values()) {
			door.set(Door.Type.REGULAR);
		}

		PathFinder.setMapSize(width(), height());
		if (!connected.isEmpty()) {
			Point entrance = connected.values().iterator().next();
			int entrancePos = (entrance.x - left) + width() * (entrance.y - top);
			PathFinder.buildDistanceMap(entrancePos, passable);
		}

		for (int i = 0; i < 20; i++) {
			int dropPos;
			int tries = 200;
			do {
				dropPos = level.pointToCell(random());
				tries--;
			} while (tries > 0 && (level.map[dropPos] != Terrain.EMPTY || level.heaps.get(dropPos) != null));
			if (level.map[dropPos] != Terrain.EMPTY || level.heaps.get(dropPos) != null) continue;
			Item prize = Random.Int(8) == 0 ? new ArcaneBomb() : new ShrapnelBomb();
			level.drop(prize, dropPos).type = Heap.Type.HEAP;
			level.map[dropPos] = Terrain.TRAP;
			level.setTrap(new ExplosiveTrap().reveal(), dropPos);
		}

		PathFinder.setMapSize(level.width(), level.height());
	}
}
