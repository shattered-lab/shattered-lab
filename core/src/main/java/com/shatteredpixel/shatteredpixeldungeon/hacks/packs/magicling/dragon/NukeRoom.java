/* Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Firebomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.ShrapnelBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.IncendiaryDart;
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

public class NukeRoom extends StandardRoom {

	@Override
	public int minWidth() {
		return 18;
	}

	@Override
	public int minHeight() {
		return 18;
	}

	@Override
	public int maxWidth() {
		return 18;
	}

	@Override
	public int maxHeight() {
		return 18;
	}

	@Override
	public boolean canMerge(Level l, Room other, Point p, int mergeTerrain) {
		return false;
	}

	@Override
	public void paint(Level level) {

		Painter.fill(level, this, Terrain.WALL);
		Painter.fill(level, this, 1, Terrain.EMBERS);

		boolean previous = Maze.allowDiagonals;
		Maze.allowDiagonals = false;
		boolean[][] maze = Maze.generate(this);
		Maze.allowDiagonals = previous;
		boolean[] passable = new boolean[width()*height()];

		Painter.fill(level, this, 1, Terrain.EMPTY);
		Painter.fill(level, this, 2, Terrain.HIGH_GRASS);
		for (int x = 0; x < maze.length; x++) {
			for (int y = 0; y < maze[0].length; y++) {
				if (maze[x][y] == Maze.FILLED) {
					Painter.fill(level, x + left, y + top, 1, 1, Terrain.WALL_DECO);
				}
				passable[x + width()*y] = maze[x][y] == Maze.EMPTY;
			}
		}

		PathFinder.setMapSize(width(), height());
		Point entrance = connected.values().iterator().next();
		int entrancePos = (entrance.x - left) + width()*(entrance.y - top);

		PathFinder.buildDistanceMap( entrancePos, passable );

		java.util.ArrayList<Integer> cells = new java.util.ArrayList<>();
		for (int x=left+1; x<right; x++) for (int y=top+1; y<bottom; y++){
			int cell = x+y*level.width();
			if (level.map[cell]==Terrain.HIGH_GRASS && level.heaps.get(cell)==null) cells.add(cell);
		}
		Random.shuffle(cells);
		for (int i=0; i<44 && i<cells.size(); i++){
			int cell = cells.get(i);
			if (i<15){
				level.drop(Random.Int(8)>=4 ? new ShrapnelBomb() : new Firebomb(),cell);
				level.map[cell] = Terrain.TRAP;
				level.setTrap(new ExplosiveTrap(),cell);
			} else if (i<24) level.drop(new IncendiaryDart(),cell);
			else Painter.set(level,cell,Terrain.DOOR);
		}

		int bestDist = 0;
		Point bestDistP = new Point();
		for (int i = 0; i < PathFinder.distance.length; i++){
			if (PathFinder.distance[i] != Integer.MAX_VALUE
					&& PathFinder.distance[i] > bestDist){
				bestDist = PathFinder.distance[i];
				bestDistP.x = (i % width()) + left;
				bestDistP.y = (i / width()) + top;
			}
		}

		Item prize;

		do {
			if (Random.Int(2) == 0) {
				prize = Generator.randomWeapon((Dungeon.depth / 5) + 1, true);
			} else {
				prize = Generator.randomArmor((Dungeon.depth / 5) + 1);
			}
		} while (prize.cursed || Challenges.isItemBlocked(prize));
		prize.cursedKnown = true;

		if (Random.Int(3) == 0){
			prize.upgrade();
		}

		level.drop(prize, level.pointToCell(bestDistP)).type = Heap.Type.CHEST;

		PathFinder.setMapSize(level.width(), level.height());
	}
}
