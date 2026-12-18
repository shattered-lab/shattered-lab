/* Adapted from Antiworld Pixel Dungeon by artstrnv-code (GPL-3.0-or-later). */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.rules;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ShopRoom;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Comparator;

final class ShopAnnex extends ShopRoom {

	static void addIfPossible(Level level) {
		for (Mob mob : level.mobs) if (mob instanceof Shopkeeper) return;
		boolean[] reached = AntiworldRules.reachable(level), wall = new boolean[level.length()], access = new boolean[level.length()];
		for (int c = 0; c < level.length(); c++){
			boolean clear = level.insideMap(c) && !AntiworldRules.transitionAt(level, c) && level.heaps.get(c) == null
					&& level.findMob(c) == null && level.traps.get(c) == null && level.plants.get(c) == null
					&& Flood.at(level, c) == null;
			wall[c] = clear && level.map[c] == Terrain.WALL;
			if (clear && reached[c] && level.passable[c] && !level.avoid[c] && level.map[c] == Terrain.EMPTY) {
				int neighbors = 0;
				for (int n : new int[]{c-1, c+1, c-level.width(), c+level.width()}) {
					if (level.insideMap(n) && level.passable[n] && !level.solid[n] && !level.pit[n]) neighbors++;
				}
				access[c] = neighbors >= 3;
			}
		}
		for (int size = 8; size >= 5; size--){
			int bestX = -1, bestY = -1, bestDoor = -1, bestDistance = Integer.MAX_VALUE;
			for (int y = 1; y+size < level.height(); y++) for (int x = 1; x+size < level.width(); x++){
				boolean empty = true;
				for (int yy = y; yy < y+size && empty; yy++) for (int xx = x; xx < x+size; xx++){
					if (!wall[xx+yy*level.width()]) { empty = false; break; }
				}
				if (!empty) continue;
				for (int i = 1; i < size-1; i++) for (int side = 0; side < 4; side++){
					int door, adjacent;
					if (side == 0) { door = x+i+y*level.width(); adjacent = door-level.width(); }
					else if (side == 1) { door = x+i+(y+size-1)*level.width(); adjacent = door+level.width(); }
					else if (side == 2) { door = x+(y+i)*level.width(); adjacent = door-1; }
					else { door = x+size-1+(y+i)*level.width(); adjacent = door+1; }
					if (!access[adjacent]) continue;
					int distance = level.distance(door, level.entrance());
					if (distance >= 4 && distance < bestDistance){
						bestX = x; bestY = y; bestDoor = door; bestDistance = distance;
					}
				}
			}
			if (bestDoor >= 0){
				carve(level, bestX, bestY, bestDoor, size);
				return;
			}
		}
	}

	private static void carve(Level level, int x, int y, int door, int size){
		ArrayList<Integer> cells = new ArrayList<>();
		for (int yy = y+1; yy < y+size-1; yy++) for (int xx = x+1; xx < x+size-1; xx++){
			int cell = xx+yy*level.width();
			Level.set(cell, Terrain.EMPTY_SP, level);
			cells.add(cell);
		}
		Level.set(door, Terrain.DOOR, level);
		level.cleanWalls();
		Shopkeeper merchant = new Shopkeeper();
		merchant.pos = x+size/2+(y+size/2)*level.width();
		level.mobs.add(merchant);
		cells.remove(Integer.valueOf(merchant.pos));
		cells.sort(Comparator.comparingInt(c -> level.distance(c, merchant.pos)));
		Random.pushGenerator(Dungeon.seedCurDepth() ^ 0x531FA62BL);
		try {
			ArrayList<Item> stock = generateItems();
			for (int i = 0; i < Math.min(cells.size(), stock.size()); i++){
				level.drop(stock.get(i), cells.get(i)).type = Heap.Type.FOR_SALE;
			}
		} finally { Random.popGenerator(); }
	}
}
