/*
 * Shattered Lab, content pack "Antiworld: Forge of Wishes".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * ForgeRules: the layout rules of the Forge with no game state (the fork's ForgeRules and ForgeSafety). A forge
 * floor is 45x45 around a furnace pit, a disk of radius 12 at its middle; the Smith of Indor's floor is 55x55 with
 * a disk of radius 15, an island of radius 4 at the middle and bridges three cells wide to the north, south, east
 * and west and on the south-east diagonal. The flood of molten metal goes by rings (the larger of the x and y
 * distances from the middle). escape() is a search of the cells the hero can reach in so many steps for one that is
 * safe from a strike; it never squeezes diagonally between two cells that can't be walked.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.forge;

import java.util.Arrays;

public final class ForgeRules {

	private ForgeRules(){}

	public static final int W = 45, C = 22, R = 12;
	public static final int BOSS_W = 55;

	public static int radius( int width ){
		return width >= BOSS_W ? 15 : R;
	}

	public enum ArenaPart { WALL, FLOOR, FURNACE }

	public static ArenaPart arenaPart(int x, int y, int width){
		if (x < 2 || y < 2 || x >= width - 2 || y >= width - 2) return ArenaPart.WALL;
		if (hole(x, y, width) && !island(x, y, width) && !bridge(x, y, width)) return ArenaPart.FURNACE;
		return ArenaPart.FLOOR;
	}

	public static boolean hole( int x, int y, int width ){
		int dx = x - width / 2, dy = y - width / 2, r = radius( width );
		return dx * dx + dy * dy <= r * r;
	}

	public static boolean island( int x, int y, int width ){
		int dx = x - width / 2, dy = y - width / 2, r = width >= BOSS_W ? 4 : 3;
		return dx * dx + dy * dy <= r * r;
	}

	public static boolean bridge( int x, int y, int width ){
		int dx = x - width / 2, dy = y - width / 2;
		return hole( x, y, width ) && (Math.abs( dx ) <= 1 || Math.abs( dy ) <= 1 || (dx > 0 && dy > 0 && Math.abs( dx - dy ) <= 1));
	}

	public static int ring( int x, int y, int width ){
		return Math.max( Math.abs( x - width / 2 ), Math.abs( y - width / 2 ) );
	}

	//the regular floors' furnace
	public static boolean hole( int x, int y ){
		int dx = x - C, dy = y - C;
		return dx * dx + dy * dy <= R * R;
	}

	//the boss's second stage: half of his health or less
	public static boolean second( int hp, int ht ){
		return 2L * hp <= ht;
	}

	public static boolean warn( int hp, int ht ){
		return 4L * hp < 3L * ht;
	}

	//a breadth-first search from start over walkable cells (not hazards), at most steps steps, for a walkable cell
	//that is neither a hazard nor struck
	public static boolean escape( int w, int h, boolean[] walkable, boolean[] hazard, boolean[] strike, int start, int steps ){
		if (start < 0 || start >= w * h) return false;
		boolean[] seen = new boolean[w * h];
		int[] queue = new int[w * h], distance = new int[w * h];
		int head = 0, tail = 0;
		queue[tail++] = start;
		seen[start] = true;
		while (head < tail){
			int p = queue[head++];
			if (!hazard[p] && !strike[p] && walkable[p]) return true;
			if (distance[p] >= steps) continue;
			for (int dy = -1; dy <= 1; dy++){
				for (int dx = -1; dx <= 1; dx++){
					if (dx == 0 && dy == 0) continue;
					int x = p % w + dx, y = p / w + dy;
					if (x < 0 || x >= w || y < 0 || y >= h) continue;
					int q = x + y * w;
					if (seen[q] || !walkable[q] || hazard[q]) continue;
					//no diagonal squeeze between two cells that can't be walked
					if (dx != 0 && dy != 0 && !walkable[p + dx] && !walkable[p + dy * w]) continue;
					seen[q] = true;
					distance[q] = distance[p] + 1;
					queue[tail++] = q;
				}
			}
		}
		return false;
	}

	public static boolean connected( int w, int h, boolean[] walkable, int start, int end ){
		if (end < 0 || end >= w * h) return false;
		boolean[] goal = new boolean[w * h];
		Arrays.fill( goal, true );
		goal[end] = false;
		return escape( w, h, walkable, new boolean[w * h], goal, start, w * h );
	}
}
