/*
 * Shattered Lab, content pack "Antiworld: robots".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * RobotNavigation: the last places a robot's owner was seen at, for finding the way after him. It knows nothing else
 * of the floor.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.robots;

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.utils.PathFinder;
import java.util.Arrays;

final class RobotNavigation {

	private static final int CAPACITY = 32;

	private final int[] trail = new int[CAPACITY];
	private int size;

	//common doors stop sight and shots, but open for who walks in
	static boolean canEnter(int tile, boolean solid, boolean passable, boolean avoid, boolean pit, boolean flying){
		if (solid && tile != Terrain.DOOR) return false;
		if (pit && !flying) return false;
		return passable || (flying && avoid);
	}

	//once per turn of a running robot
	void remember(int owner){
		if (owner < 0 || (size > 0 && trail[size - 1] == owner)) return;
		if (size == CAPACITY) discard(1);
		trail[size++] = owner;
	}

	int[] snapshot(){
		return Arrays.copyOf(trail, size);
	}

	void restore(int[] saved){
		size = 0;
		if (saved == null) return;
		for (int i = Math.max(0, saved.length - CAPACITY); i < saved.length; i++) remember(saved[i]);
	}

	private void discard(int count){
		size -= count;
		System.arraycopy(trail, count, trail, 0, size);
	}

	//the next step to an owner out of sight, or -1: to the newest place of his that can be reached, such as a door that
	//closed behind him. The mask has only cells that are seen and free
	int approach(int from, int owner, int width, boolean[] visible, int[] tiles){
		PathFinder.buildDistanceMap(from, visible);
		for (int i = size - 1; i >= 0; i--){
			int cell = trail[i];
			if (cell == from){
				discard(i + 1);
				break;
			}
			if (cell < visible.length && visible[cell] && PathFinder.distance[cell] != Integer.MAX_VALUE){
				//never back to older places
				discard(i);
				return PathFinder.getStep(from, cell, visible);
			}
		}

		//no place known yet: the reachable cell nearest to him, or a door not much farther
		int best = from, closest = distance(from, owner, width), door = -1, doorCost = Integer.MAX_VALUE;
		for (int cell = 0; cell < visible.length; cell++){
			if (!visible[cell] || PathFinder.distance[cell] == Integer.MAX_VALUE || cell == from) continue;
			int left = distance(cell, owner, width), cost = PathFinder.distance[cell];
			if (left < closest || (left == closest && cost < PathFinder.distance[best])){
				best = cell;
				closest = left;
			}
			if (tiles[cell] == Terrain.DOOR && cost + left < doorCost){
				door = cell;
				doorCost = cost + left;
			}
		}
		if (door >= 0 && (best == from || distance(door, owner, width) <= closest)) best = door;
		return best == from ? -1 : PathFinder.getStep(from, best, visible);
	}

	private static int distance(int a, int b, int width){
		return Math.max(Math.abs(a % width - b % width), Math.abs(a / width - b / width));
	}
}
