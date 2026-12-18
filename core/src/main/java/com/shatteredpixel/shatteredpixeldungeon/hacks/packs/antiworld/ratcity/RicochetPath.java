/*
 * Shattered Lab, content pack "Antiworld: Rat City".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * RicochetPath: the Multirat's bow shot, a straight line with one mirror bounce off a wall, on the level's
 * grid. Pure geometry, no game state: the shortest path from the shooter to the target that reflects once
 * off a wall face and crosses no other solid cell, at most 30 cells long.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity;

import java.util.ArrayList;

public final class RicochetPath {

	private RicochetPath(){}

	public static final int MAX_LENGTH = 30;

	public static final class Shot {
		//the cells the arrow passes, from the one next to the shooter to the target; it turns at cells[bounce]
		public final int[] cells;
		public final int bounce;

		Shot( int[] cells, int bounce ){
			this.cells = cells;
			this.bounce = bounce;
		}
	}

	//mirror planes along both axes: the target is mirrored behind a wall face, a Bresenham line is drawn to the
	//mirrored point and folded back at the face, which must be solid where the line meets it
	public static Shot find( int w, int h, boolean[] solid, int from, int target ){
		if (w < 2 || h < 2 || solid.length != w * h || from < 0 || target < 0
				|| from >= solid.length || target >= solid.length || from == target) return null;
		int sx = from % w, sy = from / w, tx = target % w, ty = target / w;
		Shot best = null;
		for (int axis = 0; axis < 2; axis++){
			int size = axis == 0 ? w : h, s = axis == 0 ? sx : sy, t = axis == 0 ? tx : ty;
			for (int plane = 1; plane < size; plane++){
				if ((s < plane) != (t < plane)) continue;
				int mirrored = 2 * plane - 1 - t;
				int ex = axis == 0 ? mirrored : tx, ey = axis == 1 ? mirrored : ty;
				int x = sx, y = sy, dx = Math.abs( ex - x ), dy = -Math.abs( ey - y ), ix = x < ex ? 1 : -1, iy = y < ey ? 1 : -1, err = dx + dy;
				ArrayList<Integer> path = new ArrayList<>();
				int bounce = -1;
				boolean valid = true;
				while (x != ex || y != ey){
					int e = 2 * err;
					if (e >= dy){ err += dy; x += ix; }
					if (e <= dx){ err += dx; y += iy; }
					int coord = axis == 0 ? x : y;
					boolean reflected = (coord < plane) != (s < plane);
					int rx = axis == 0 && reflected ? 2 * plane - 1 - x : x, ry = axis == 1 && reflected ? 2 * plane - 1 - y : y;
					if (rx < 0 || ry < 0 || rx >= w || ry >= h){ valid = false; break; }
					if (reflected && bounce < 0){
						int wx = axis == 0 ? x : rx, wy = axis == 1 ? y : ry;
						if (wx < 0 || wy < 0 || wx >= w || wy >= h || !solid[wx + wy * w]){ valid = false; break; }
						if (path.isEmpty()){ valid = false; break; }
						bounce = path.size() - 1;
					}
					int p = rx + ry * w;
					if (solid[p]){ valid = false; break; }
					//the folded line repeats the last cell where it crosses the wall face
					if (path.isEmpty() || path.get( path.size() - 1 ) != p) path.add( p );
					if (path.size() > MAX_LENGTH){ valid = false; break; }
				}
				if (valid && bounce >= 0 && bounce < path.size() - 1 && !path.isEmpty() && path.get( path.size() - 1 ) == target){
					int[] cells = new int[path.size()];
					for (int i = 0; i < cells.length; i++) cells[i] = path.get( i );
					if (best == null || cells.length < best.cells.length) best = new Shot( cells, bounce );
				}
			}
		}
		return best;
	}
}
