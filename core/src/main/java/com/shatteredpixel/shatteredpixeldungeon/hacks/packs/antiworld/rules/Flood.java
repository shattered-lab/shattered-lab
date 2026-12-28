/* Adapted from Antiworld Pixel Dungeon by artstrnv-code (GPL-3.0-or-later). */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.rules;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus.SealedBubble;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;

public final class Flood {

	public static final int CAPACITY = 40;
	public static final int COLUMN_RANGE = 12;

	private Flood(){}

	public static boolean active(Level level){
		return level != null && !(level instanceof LibraryLevel) && ModRules.on(AntiworldRules.FLOODED);
	}

	public static boolean walkable(Level level, int cell){
		int tile = level.map[cell];
		return level.insideMap(cell) && !level.pit[cell] && (level.passable[cell] || tile == Terrain.DOOR
				|| tile == Terrain.LOCKED_DOOR || tile == Terrain.SECRET_DOOR || tile == Terrain.CRYSTAL_DOOR);
	}

	public static AirTile at(Level level, int cell){
		for (CustomTilemap tile : level.customTiles){
			if (tile instanceof AirTile && tile.tileX + tile.tileY * level.width() == cell) return (AirTile) tile;
		}
		return null;
	}

	public static boolean breathable(Level level, int cell){
		AirTile tile = at(level, cell);
		return tile != null && tile.column;
	}

	public static void occupy(Level level, Char ch){
		if (!Party.isHero(ch) || !ch.isAlive() || !active(level)) return;
		Oxygen air = Buff.affect(ch, Oxygen.class);
		AirTile tile = at(level, ch.pos);
		if (tile != null) {
			air.change(tile.column ? CAPACITY : 10);
			if (!tile.column) tile.remove(level);
		}
	}

	public static int suffocation(int consecutive){
		return (int) Math.min(100000, Math.round(Math.pow(3, Math.max(0, consecutive-1) * .5)));
	}

	private static boolean safe(Level level, int cell){
		return walkable(level, cell) && level.passable[cell] && !level.solid[cell] && !level.avoid[cell]
				&& level.traps.get(cell) == null && level.plants.get(cell) == null && level.heaps.get(cell) == null
				&& level.findMob(cell) == null && !AntiworldRules.transitionAt(level, cell);
	}

	private static void place(Level level, int cell, boolean column){
		AirTile tile = new AirTile(column);
		tile.pos(cell, level);
		level.customTiles.add(tile);
	}

	public static int[] distances(Level level, Iterable<Integer> columns){
		int[] dist = new int[level.length()];
		Arrays.fill(dist, Integer.MAX_VALUE);
		ArrayDeque<Integer> queue = new ArrayDeque<>();
		for (int cell : columns) { dist[cell] = 0; queue.add(cell); }
		while (!queue.isEmpty()){
			int cell = queue.removeFirst(), width = level.width();
			for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++){
				int x = cell % width + dx, y = cell / width + dy;
				if (x < 0 || y < 0 || x >= width || y >= level.height()) continue;
				int next = x + y * width;
				if (dist[next] <= dist[cell]+1 || !walkable(level, next)) continue;
				dist[next] = dist[cell]+1;
				queue.add(next);
			}
		}
		return dist;
	}

	public static ArrayList<Integer> columns(Level level){
		ArrayList<Integer> result = new ArrayList<>();
		for (CustomTilemap tile : level.customTiles){
			if (tile instanceof AirTile && ((AirTile) tile).column) result.add(tile.tileX+tile.tileY*level.width());
		}
		return result;
	}

	public static void generate(Level level){
		if (!active(level)) return;
		ArrayList<Integer> free = new ArrayList<>(), columns = new ArrayList<>();
		for (int c = 0; c < level.length(); c++) if (safe(level, c)) free.add(c);
		if (free.isEmpty()) return;
		int entry = level.entrance();
		if (entry >= 0 && entry < level.length() && walkable(level, entry)) {
			int first = free.stream().min(java.util.Comparator.comparingInt(c -> level.distance(entry, c))).get();
			columns.add(first);
		}
		while (true){
			int[] dist = distances(level, columns);
			int next = -1;
			for (int c : free) if (dist[c] > COLUMN_RANGE && (next < 0 || dist[c] > dist[next])) next = c;
			if (next < 0) {
				for (int cell = 0; cell < dist.length && next < 0; cell++){
					if (dist[cell] <= COLUMN_RANGE || !level.passable[cell] || !walkable(level, cell)) continue;
					int[] fromCell = distances(level, java.util.Collections.singletonList(cell));
					for (int candidate : free)
						if (fromCell[candidate] <= COLUMN_RANGE && (next < 0 || fromCell[candidate] < fromCell[next])) next = candidate;
				}
			}
			if (next < 0) break;
			columns.add(next);
		}
		for (int c : columns) { place(level, c, true); free.remove(Integer.valueOf(c)); }
		// Adjacent streams form the fork's air columns while keeping the route coverage above.
		for (int c : columns) {
			for (int n : new int[]{c-1, c+1, c-level.width(), c+level.width()}) {
				if (level.distance(c, n) == 1 && free.remove(Integer.valueOf(n))) {
					place(level, n, true);
					break;
				}
			}
		}
		if (free.isEmpty()) return;
		Random.pushGenerator(Dungeon.seedCurDepth() ^ 0x44af25L);
		try {
			Random.shuffle(free);
			int small = Math.min(free.size()-1, Math.max(4, free.size()/28));
			for (int i = 0; i < small; i++) place(level, free.get(i), false);
			level.drop(new SealedBubble(), free.get(small));
		} finally { Random.popGenerator(); }
	}

	public static class AirTile extends CustomTilemap {
		private boolean column;
		public AirTile(){ this(false); }
		public AirTile(boolean column){ this.column = column; configure(); }
		private void configure(){
			texture = column ? "sprites/packs/antiworld_rules/apd_air_column.png"
					: "sprites/packs/antiworld_rules/apd_small_bubble.png";
		}
		@Override public Tilemap create() {
			Tilemap tile = super.create();
			tile.map(new int[]{0}, 1);
			return tile;
		}
		public void animate(){
			if (vis != null && vis.alive && active(Dungeon.level)) {
				int frame = (int)(Game.realTime / 200 % (column ? 6 : 4));
				if (frame != lastFrame) {
					lastFrame = frame;
					vis.map(new int[]{frame}, 1);
				}
			}
		}
		private int lastFrame;
		public void remove(Level level){
			level.customTiles.remove(this);
			if (vis != null) vis.killAndErase();
		}
		@Override public void storeInBundle(Bundle bundle) { super.storeInBundle(bundle); bundle.put("column", column); }
		@Override public void restoreFromBundle(Bundle bundle) { super.restoreFromBundle(bundle); column = bundle.getBoolean("column"); configure(); }
	}

	public static void animate(Level level){
		if (!active(level)) return;
		for (CustomTilemap tile : level.customTiles.toArray(new CustomTilemap[0])){
			if (tile instanceof AirTile) ((AirTile) tile).animate();
		}
	}
}
