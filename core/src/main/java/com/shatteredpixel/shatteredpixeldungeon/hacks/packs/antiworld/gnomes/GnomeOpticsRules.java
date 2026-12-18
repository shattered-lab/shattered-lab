/*
 * Shattered Lab, content pack "Antiworld: Gnome Mines".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * GnomeOpticsRules: the optics of the Gnome Wizard's floor, with no game state (the fork's GnomeOpticsRules).
 * Angles are in degrees, clockwise from east. A beam walks the grid cell by cell (DDA, not the game's eight
 * directions); a mirror reflects it about its normal (a disintegration beam bends only half as far), a prism
 * splits it in two (15 degrees to each side, 45 for a disintegration beam), a wall stops it, and a light beam
 * stops at the first creature it meets while a disintegration beam goes through. Hits after a bounce are
 * indirect. Loops are cut by a budget and by never tracing the same cell and angle twice.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.gnomes;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class GnomeOpticsRules {

	private GnomeOpticsRules(){}

	public static final int NONE = 0, MIRROR = 1, PRISM = 2;

	public static double angle( int from, int to, int w ){
		return Math.toDegrees( Math.atan2( to / w - from / w, to % w - from % w ) );
	}

	public static double norm( double a ){
		return ((a % 360) + 360) % 360;
	}

	//the normal on the side the beam comes from, then the beam leaves mirrored about it
	public static double reflect( double incoming, double normal, boolean disintegrate ){
		double n = norm( normal ), back = norm( incoming + 180 ), delta = ((back - n + 540) % 360) - 180;
		if (Math.abs( delta ) > 90){
			n = norm( n + 180 );
			delta = ((back - n + 540) % 360) - 180;
		}
		return norm( n - delta / (disintegrate ? 2 : 1) );
	}

	//the normal that sends a beam coming in at incoming out at outgoing (it halves the angle between them)
	public static double aimNormal( double incoming, double outgoing ){
		double back = norm( incoming + 180 );
		double delta = ((norm( outgoing ) - back + 540) % 360) - 180;
		return norm( back + delta / 2 );
	}

	public static double[] split( double a, boolean disintegrate ){
		double half = disintegrate ? 45 : 15;
		return new double[]{ norm( a - half ), norm( a + half ) };
	}

	//the wizard's second phase: 40% of his health or less
	public static boolean phaseTwo( int hp, int ht ){
		return (long) hp * 5 <= (long) ht * 2;
	}

	public static final class Segment {
		public final int from, to;

		Segment( int f, int t ){
			from = f;
			to = t;
		}
	}

	public static final class Trace {
		public final List<Segment> segments = new ArrayList<>();
		public final Set<Integer> hits = new LinkedHashSet<>();
		public final Set<Integer> indirectHits = new LinkedHashSet<>();
		public final Set<Integer> cells = new LinkedHashSet<>();
	}

	private static final class Ray {
		final int cell;
		final double angle;
		final int bounces;

		Ray( int c, double a, int n ){
			cell = c;
			angle = a;
			bounces = n;
		}
	}

	public static Trace trace( int w, int h, int origin, double angle, boolean dis, boolean[] solid, int[] optics, double[] normals, boolean[] occupied ){
		Trace out = new Trace();
		ArrayDeque<Ray> pending = new ArrayDeque<>();
		pending.add( new Ray( origin, angle, 0 ) );
		Set<String> visited = new HashSet<>();
		int budget = Math.min( 12000, w * h * 12 );
		while (!pending.isEmpty() && budget > 0){
			Ray ray = pending.removeFirst();
			String key = ray.cell + ":" + Math.round( norm( ray.angle ) * 100 );
			if (!visited.add( key )) continue;
			double rad = Math.toRadians( ray.angle ), dx = Math.cos( rad ), dy = Math.sin( rad );
			int sx = dx > 1e-9 ? 1 : dx < -1e-9 ? -1 : 0, sy = dy > 1e-9 ? 1 : dy < -1e-9 ? -1 : 0;
			double tx = sx == 0 ? Double.POSITIVE_INFINITY : .5 / Math.abs( dx ), ty = sy == 0 ? Double.POSITIVE_INFINITY : .5 / Math.abs( dy );
			double ix = sx == 0 ? Double.POSITIVE_INFINITY : 1 / Math.abs( dx ), iy = sy == 0 ? Double.POSITIVE_INFINITY : 1 / Math.abs( dy );
			int x = ray.cell % w, y = ray.cell / w, last = ray.cell;
			while (budget-- > 0){
				if (Math.abs( tx - ty ) < 1e-8){
					x += sx;
					y += sy;
					tx += ix;
					ty += iy;
				} else if (tx < ty){
					x += sx;
					tx += ix;
				} else {
					y += sy;
					ty += iy;
				}
				if (x < 0 || y < 0 || x >= w || y >= h) break;
				int p = x + y * w;
				out.cells.add( p );
				last = p;
				if (optics[p] != NONE){
					if (optics[p] == MIRROR){
						pending.add( new Ray( p, reflect( ray.angle, normals[p], dis ), ray.bounces + 1 ) );
					} else {
						for (double a : split( ray.angle, dis )) pending.add( new Ray( p, a, ray.bounces + 1 ) );
					}
					break;
				}
				if (solid[p]) break;
				if (occupied[p]){
					out.hits.add( p );
					if (ray.bounces > 0) out.indirectHits.add( p );
					if (!dis) break;
				}
			}
			if (last != ray.cell) out.segments.add( new Segment( ray.cell, last ) );
		}
		return out;
	}

	//8-way walk over free cells from start to end
	public static boolean connected( int w, int h, boolean[] blocked, int start, int end ){
		if (start < 0 || end < 0 || start >= blocked.length || end >= blocked.length || blocked[start] || blocked[end]) return false;
		boolean[] seen = new boolean[blocked.length];
		ArrayDeque<Integer> q = new ArrayDeque<>();
		q.add( start );
		seen[start] = true;
		while (!q.isEmpty()){
			int p = q.removeFirst();
			if (p == end) return true;
			for (int dy = -1; dy <= 1; dy++){
				for (int dx = -1; dx <= 1; dx++){
					if (dx == 0 && dy == 0) continue;
					int x = p % w + dx, y = p / w + dy;
					if (x < 0 || x >= w || y < 0 || y >= h) continue;
					int n = x + y * w;
					if (!blocked[n] && !seen[n]){
						seen[n] = true;
						q.add( n );
					}
				}
			}
		}
		return false;
	}
}
