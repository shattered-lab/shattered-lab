/*
 * Shattered Lab, content pack "Antiworld: Barber Catacombs".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * CatacombLayout: the maze of a catacomb floor (the fork's CatacombLayout), worked out from one seed with Java's own
 * generator. A 65x65 map holds 7x7 rooms of 7x7 cells, 9 cells apart. A depth-first walk from a random room joins
 * every room by a passage two cells long; the stairs up are in the middle of the first room, the stairs down in the
 * middle of the room farthest along the walk. Then each other pair of neighbouring rooms is joined with a chance of
 * 55%, by a passage blocked by a barricade or by cracked masonry, half and half: the walk's own passages are never
 * blocked. In every room one cell in twelve off its middle cross is damp (decorated); every room but the first and
 * the last gets a trap, a second one half the time, and a spot for loot, all off the cross, so the way through a
 * room is never blocked.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.barber;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public final class CatacombLayout {

	public static final int SIZE = 65, ROOMS = 7, PITCH = 9;
	public static final int WALL = 0, FLOOR = 1, WOOD = 2, STONE = 3, DAMP = 4;

	public final int[] tiles = new int[SIZE * SIZE];
	public final List<Integer> traps = new ArrayList<>(), loot = new ArrayList<>();
	public final int entry, exit;
	private final Random random;

	public static int center( int r ){
		return 5 + (r % ROOMS) * PITCH + (5 + (r / ROOMS) * PITCH) * SIZE;
	}

	private static List<Integer> neighbours( int r ){
		List<Integer> n = new ArrayList<>();
		if (r % ROOMS > 0) n.add( r - 1 );
		if (r % ROOMS < ROOMS - 1) n.add( r + 1 );
		if (r >= ROOMS) n.add( r - ROOMS );
		if (r < ROOMS * (ROOMS - 1)) n.add( r + ROOMS );
		return n;
	}

	//the cell of the passage between two neighbouring rooms that holds its obstacle, if it has one
	public static int gap( int a, int b ){
		int p = center( a ), q = center( b );
		int step = Integer.signum( q - p ) * (Math.abs( q - p ) > SIZE ? SIZE : 1);
		return p + (PITCH / 2) * step;
	}

	private void passage( int a, int b, int obstacle ){
		int p = center( a ), q = center( b ), step = Integer.signum( q - p ) * (Math.abs( q - p ) > SIZE ? SIZE : 1);
		for (int i = 0; i <= PITCH; i++, p += step) tiles[p] = i == PITCH / 2 ? obstacle : FLOOR;
	}

	public CatacombLayout( long seed ){
		random = new Random( seed );
		int count = ROOMS * ROOMS;
		for (int r = 0; r < count; r++){
			int p = center( r );
			for (int dy = -3; dy <= 3; dy++) for (int dx = -3; dx <= 3; dx++) tiles[p + dx + dy * SIZE] = FLOOR;
		}
		boolean[] seen = new boolean[count];
		int[] distance = new int[count];
		boolean[][] tree = new boolean[count][count];
		int first = random.nextInt( count ), far = first;
		ArrayDeque<Integer> stack = new ArrayDeque<>();
		stack.push( first );
		seen[first] = true;
		while (!stack.isEmpty()){
			int a = stack.peek();
			List<Integer> n = neighbours( a );
			n.removeIf( b -> seen[b] );
			if (n.isEmpty()){
				stack.pop();
				continue;
			}
			int b = n.get( random.nextInt( n.size() ) );
			seen[b] = true;
			tree[a][b] = tree[b][a] = true;
			distance[b] = distance[a] + 1;
			if (distance[b] > distance[far]) far = b;
			passage( a, b, FLOOR );
			stack.push( b );
		}
		entry = center( first );
		exit = center( far );
		for (int a = 0; a < count; a++){
			for (int b : neighbours( a )){
				if (a < b && !tree[a][b] && random.nextInt( 100 ) < 55) passage( a, b, random.nextBoolean() ? WOOD : STONE );
			}
		}
		//keep the cross of every room clear: traps and loot are off the guaranteed path
		for (int r = 0; r < count; r++){
			int p = center( r );
			List<Integer> side = new ArrayList<>();
			for (int dy = -3; dy <= 3; dy++){
				for (int dx = -3; dx <= 3; dx++){
					if (dx != 0 && dy != 0){
						int c = p + dx + dy * SIZE;
						if (Math.abs( dx ) <= 2 && Math.abs( dy ) <= 2) side.add( c );
						if (random.nextInt( 12 ) == 0) tiles[c] = DAMP;
					}
				}
			}
			Collections.shuffle( side, random );
			if (r != first && r != far){
				traps.add( side.remove( 0 ) );
				if (random.nextBoolean()) traps.add( side.remove( 0 ) );
				loot.add( side.remove( 0 ) );
			}
		}
		Collections.shuffle( loot, random );
	}
}
