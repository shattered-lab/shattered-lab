// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// OVER_THE_EDGE, terrain step (tcpd/hooks/level/OverTheEdge.kt): much of the open floor (empty, decorated, embers,
// grass, water) crumbles into chasm, in batches, as long as the stairs, doors, items, traps, plants, NPCs and the
// cells next to them stay reachable from the entrance. Not on boss floors, floor 26 or branches.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.level;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blobs.ExterminationItemLock;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.util.TcLevels;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GatewayTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrimTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;

public final class OverTheEdge {

	private OverTheEdge(){}

	//levels where a stair could not be reached from the entrance, so nothing crumbled (the fork reported these)
	public static int canceled = 0;

	public static void apply(Level level){
		if (TooCruel.isSpecial()) return;
		LevelTransition entranceT = level.getTransition(LevelTransition.Type.REGULAR_ENTRANCE);
		if (entranceT == null) return;
		level.buildFlagMaps();
		//cells that need not be reachable but can't crumble either
		LinkedHashSet<Integer> noVoid = new LinkedHashSet<>();
		LinkedHashSet<Integer> voidCells = new LinkedHashSet<>();

		int entrance = entranceT.cell();
		boolean[] technicallyPassable = TcLevels.passableOrAvoidNotPit(level);

		int w = level.width();
		for (int i = w; i < level.length() - w; i++){
			if (canBeVoid(level, i)) voidCells.add(i);
			int t = level.map[i];
			if (t == Terrain.DOOR || t == Terrain.LOCKED_DOOR || t == Terrain.OPEN_DOOR || t == Terrain.SECRET_DOOR
					|| t == Terrain.CRYSTAL_DOOR || t == Terrain.BARRICADE || t == Terrain.BOOKSHELF
					|| t == Terrain.ALCHEMY || t == Terrain.PEDESTAL || t == Terrain.WELL){
				noVoid.add(i);
				technicallyPassable[i] = true;
				for (int o : PathFinder.NEIGHBOURS4){
					if (level.passable[i + o]) noVoid.add(i + o);
				}
			}
		}
		for (int p : level.plants.keyArray()) noVoid.add(p);
		for (Mob mob : level.mobs){
			//NPCs can't be walked through, but the cells next to them matter
			if (mob instanceof NPC){
				voidCells.remove(mob.pos);
				technicallyPassable[mob.pos] = false;
				noVoid.remove(mob.pos);
				for (int o : PathFinder.NEIGHBOURS4){
					if (technicallyPassable[mob.pos + o]) noVoid.add(mob.pos + o);
				}
			} else {
				noVoid.add(mob.pos);
			}
		}
		for (int h : level.heaps.keyArray()) noVoid.add(h);
		//items locked by Postpaid Loot (made later in the pipeline, so only there if a later step runs this again)
		ExterminationItemLock lock = (ExterminationItemLock) level.blobs.get(ExterminationItemLock.class);
		if (lock != null) noVoid.addAll(lock.lockedItems().keySet());

		for (int k : level.traps.keyArray()){
			Trap trap = level.traps.get(k);
			noVoid.add(k);
			technicallyPassable[k] = true;
			if (trap instanceof GatewayTrap || trap instanceof GrimTrap){
				for (int o : PathFinder.NEIGHBOURS4){
					if (technicallyPassable[k + o]) noVoid.add(k + o);
				}
			}
		}

		if (level.customTiles != null){
			for (CustomTilemap tile : level.customTiles){
				for (int x = tile.tileX; x < tile.tileX + tile.tileW; x++){
					for (int y = tile.tileY; y < tile.tileY + tile.tileH; y++){
						noVoid.add(x + y * w);
					}
				}
			}
		}

		Integer[] randomDestinations = voidCells.toArray(new Integer[0]);
		Random.shuffle(randomDestinations);
		for (int i = 0; i < randomDestinations.length / 10; i++){
			noVoid.add(randomDestinations[i]);
		}

		//cells that must stay reachable: the no-void cells reachable now, the stairs and the cells next to them
		HashSet<Integer> important = new HashSet<>(noVoid);
		PathFinder.buildDistanceMap(entrance, technicallyPassable);
		for (Iterator<Integer> it = important.iterator(); it.hasNext(); ){
			if (PathFinder.distance[it.next()] == Integer.MAX_VALUE) it.remove();
		}
		for (LevelTransition t : level.transitions){
			int cell = t.cell();
			if (PathFinder.distance[cell] == Integer.MAX_VALUE){
				canceled++;
				DeviceCompat.log("TooCruel", "Transition cell is unreachable, Over The Edge application canceled: " + cell + ", " + t.type);
				return;
			}
			important.add(cell);
			for (int o : PathFinder.NEIGHBOURS4){
				if (technicallyPassable[cell + o]) important.add(cell + o);
			}
		}

		voidCells.removeAll(important);
		voidCells.removeAll(noVoid);
		HashSet<Integer> picked = new HashSet<>();

		int maxTries = 100;
		int tries = 0;
		boolean[] tempPassable = technicallyPassable.clone();
		LinkedHashSet<Integer> toDelete = new LinkedHashSet<>();

		while (!voidCells.isEmpty() && tries < maxTries){
			ArrayList<Integer> cells = new ArrayList<>(voidCells);
			int batch = tries > maxTries / 2 ? 1 : Math.max(cells.size() / 10, 1);

			picked.clear();
			for (int i = 0; i < batch; i++){
				int idx = Random.Int(cells.size());
				if (picked.add(idx)) tempPassable[cells.get(idx)] = false;
			}

			PathFinder.buildDistanceMap(entrance, tempPassable);

			boolean anyBlocked = false;
			for (int cell : important){
				if (PathFinder.distance[cell] == Integer.MAX_VALUE){
					anyBlocked = true;
					break;
				}
			}
			if (anyBlocked){
				System.arraycopy(technicallyPassable, 0, tempPassable, 0, tempPassable.length);
				tries++;
			} else {
				System.arraycopy(tempPassable, 0, technicallyPassable, 0, tempPassable.length);
				ArrayList<Integer> idxs = new ArrayList<>(picked);
				Collections.sort(idxs, Collections.reverseOrder());
				for (int idx : idxs){
					int cell = cells.get(idx);
					voidCells.remove(cell);
					toDelete.add(cell);
				}
				tries = 0;
			}
		}

		for (int i : toDelete){
			if (Random.Float() < 0.8f && level.heaps.get(i) == null && level.insideMap(i)){
				level.map[i] = Terrain.CHASM;
			}
		}

		level.buildFlagMaps();
	}

	private static boolean canBeVoid(Level level, int cell){
		if (!level.insideMap(cell)) return false;
		int t = level.map[cell];
		return t == Terrain.EMPTY || t == Terrain.EMPTY_SP || t == Terrain.EMPTY_DECO || t == Terrain.EMBERS
				|| t == Terrain.GRASS || t == Terrain.HIGH_GRASS || t == Terrain.FURROWED_GRASS || t == Terrain.WATER;
	}
}
