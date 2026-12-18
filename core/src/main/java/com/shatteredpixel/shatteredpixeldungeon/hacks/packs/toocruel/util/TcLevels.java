// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's Level extension functions (tcpd/ext/LevelExt.kt, tcpd/hooks/HeapHooks.kt and Mob.transformItems of
// tcpd/actors/mobs/HolderMimic.kt) as static helpers.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.util;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ArmoredStatue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blobs.ExterminationItemLock;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.HoldingHeap;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.mobs.HolderMimic;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.mobs.StoredHeapData;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.CityLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.HallsLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.PrisonLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.SewerLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Reflection;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;

public final class TcLevels {

	private TcLevels(){}

	//what a modifier makes of an item: the same item, another one, or null to take it away
	public interface ItemFn {
		Item apply(Item item);
	}

	//keys are never touched (the fork's isItemProtectedFromModifiers)
	public static boolean protectedItem(Item item){
		return item instanceof Key;
	}

	//the fork's Level.transformItems: every item of the level's heaps, of its mimics and statues, of what monsters hold
	//inside them (Holder Mimics) and of what Postpaid Loot locked away
	public static void transformItems(Level level, ItemFn fn){
		for (Heap h : level.heaps.valueList()){
			ListIterator<Item> it = h.items.listIterator();
			while (it.hasNext()){
				Item i = it.next();
				Item r = protectedItem(i) ? i : fn.apply(i);
				if (r == null) it.remove();
				else if (r != i) it.set(r);
			}
			if (h.items.isEmpty()) level.heaps.remove(h.pos);
			else if (h.sprite != null) h.sprite.link();
		}

		HashMap<Mob, Mob> replace = new HashMap<>();
		for (Mob m : level.mobs){
			Mob n = transformMob(m, fn);
			if (n != null) replace.put(m, n);
		}
		for (Map.Entry<Mob, Mob> e : replace.entrySet()){
			level.mobs.remove(e.getKey());
			level.mobs.add(e.getValue());
		}

		ExterminationItemLock lock = (ExterminationItemLock) level.blobs.get(ExterminationItemLock.class);
		if (lock != null) lock.transformItems(fn);
	}

	//the fork's Mob.transformItems: a mimic's loot, a statue's weapon and armor, what the mob holds inside. A statue
	//whose weapon (or armor) turns into something it can't hold becomes a weak mimic holding what it was carrying (and
	//what it held); the new mob is returned.
	private static Mob transformMob(Mob m, ItemFn fn){
		for (HoldingHeap h : m.buffs(HoldingHeap.class)) h.transformItems(fn);
		if (m instanceof Mimic){
			Mimic mimic = (Mimic) m;
			if (mimic.items != null){
				ListIterator<Item> it = mimic.items.listIterator();
				while (it.hasNext()){
					Item i = it.next();
					Item r = protectedItem(i) ? i : fn.apply(i);
					if (r == null) it.remove();
					else if (r != i) it.set(r);
				}
			}
			return null;
		}
		if (!(m instanceof Statue)) return null;
		Statue s = (Statue) m;
		Weapon weapon = s.weapon();
		Item newWeapon = weapon == null ? null : fn.apply(weapon);
		Armor armor = s instanceof ArmoredStatue ? ((ArmoredStatue) s).armor() : null;
		Item newArmor = armor == null ? null : fn.apply(armor);

		//the fork kept the old armor on the statue when only the armor was turned into something else (so it was
		//both dropped by the statue and handed to the Blackjack keeper): such a statue becomes a mimic too
		boolean keepsWeapon = newWeapon instanceof MeleeWeapon || (weapon == null && newWeapon == null);
		boolean keepsArmor = armor == null || newArmor instanceof Armor;
		if (keepsWeapon && keepsArmor){
			if (newWeapon != weapon) set(Statue.class, s, "weapon", newWeapon);
			if (newArmor != armor) set(ArmoredStatue.class, s, "armor", newArmor);
			return null;
		}

		HolderMimic mimic = new HolderMimic();
		mimic.setLevel(Dungeon.scalingDepth());
		for (HoldingHeap h : s.buffs(HoldingHeap.class)){
			if (!h.heap().isNothing()) Buff.affect(mimic, HoldingHeap.class).set(h.heap().copy());
		}
		StoredHeapData extra = new StoredHeapData();
		if (newWeapon != null) extra.items.add(newWeapon);
		if (newArmor != null) extra.items.add(newArmor);
		if (!extra.items.isEmpty()) Buff.affect(mimic, HoldingHeap.class).set(extra);
		mimic.pos = s.pos;
		return mimic;
	}

	private static void set(Class<?> c, Object o, String name, Object value){
		try {
			Field f = c.getDeclaredField(name);
			f.setAccessible(true);
			f.set(o, value);
		} catch (Exception e){
			throw new RuntimeException(e);
		}
	}

	//the fork's Level.defaultNItems: 3/4/5 items 60%/30%/10% of the time, 2 more on large floors
	public static int defaultNItems(Level level){
		int n = 3 + Random.chances(new float[]{6, 3, 1});
		if (level.feeling == Level.Feeling.LARGE) n += 2;
		return n;
	}

	//the fork's Level.getPassableOrAvoidButNotPit: cells a walker can cross, also through what it would avoid
	public static boolean[] passableOrAvoidNotPit(Level level){
		boolean[] out = BArray.not(level.pit, null);
		BArray.and(level.avoid, out, out);
		BArray.or(level.passable, out, out);
		return out;
	}

	//the fork's Level.furrowCell: an item put into high grass leaves it trampled
	public static void furrowCell(Level level, int cell){
		if (level.map[cell] == Terrain.HIGH_GRASS || level.map[cell] == Terrain.FURROWED_GRASS){
			level.map[cell] = Terrain.GRASS;
			level.losBlocking[cell] = false;
		}
	}

	//the fork's RegularLevel.placeItemPos: a random drop cell of a standard room (RegularLevel.randomDropCell),
	//trampled; -1 if there is none. Other levels: a random passable cell without an item.
	public static int placeItemPos(Level level){
		int cell = -1;
		if (level instanceof RegularLevel){
			try {
				Method m = RegularLevel.class.getDeclaredMethod("randomDropCell");
				m.setAccessible(true);
				cell = (Integer) m.invoke(level);
			} catch (Exception e){
				throw new RuntimeException(e);
			}
		}
		if (cell < 0){
			for (int tries = 0; tries < 100 && cell < 0; tries++){
				int c = Random.Int(level.length());
				if (level.passable[c] && !level.solid[c] && level.heaps.get(c) == null && transitionAt(level, c) == null) cell = c;
			}
		}
		if (cell >= 0) furrowCell(level, cell);
		return cell;
	}

	//distances from a cell over passableOrAvoidNotPit (a copy of PathFinder.distance)
	//the transition at a cell of this level: Level.getTransition(int) looks the cell up on Dungeon.level, which is
	//another level (or none) while this one is being made
	public static LevelTransition transitionAt(Level level, int cell){
		com.watabou.utils.Point p = level.cellToPoint(cell);
		for (LevelTransition t : level.transitions) if (t.inside(p)) return t;
		return null;
	}

	public static int[] distances(Level level, int from, boolean[] traversable){
		PathFinder.buildDistanceMap(from, traversable);
		return PathFinder.distance.clone();
	}

	//the fork's Level.strongDestroy: the cell turns to embers, and so do the doors next to it (any door, one after
	//the other), then the game's own destroy (plants, flammable floor)
	public static void strongDestroy(Level level, int cell){
		if (!level.insideMap(cell)) return;
		Level.set(cell, Terrain.EMBERS, level);
		for (int o : PathFinder.NEIGHBOURS4){
			int n = cell + o;
			int terrain = level.map[n];
			if (terrain == Terrain.DOOR || terrain == Terrain.OPEN_DOOR || terrain == Terrain.CRYSTAL_DOOR
					|| terrain == Terrain.LOCKED_DOOR){
				strongDestroy(level, n);
			}
		}
		level.destroy(cell);
	}

	//the fork's Level.destroyWall: walls, statues, secret and crystal doors, region decorations and bookshelves are
	//destroyed (strongDestroy); other cells are left as they are
	public static void destroyWall(Level level, int cell){
		int t = level.map[cell];
		if (t == Terrain.WALL || t == Terrain.WALL_DECO || t == Terrain.STATUE || t == Terrain.STATUE_SP
				|| t == Terrain.SECRET_DOOR || t == Terrain.CRYSTAL_DOOR || t == Terrain.REGION_DECO
				|| t == Terrain.REGION_DECO_ALT || t == Terrain.BOOKSHELF){
			strongDestroy(level, cell);
		}
	}

	private static boolean[] insideLevel;
	private static int insideWidth = -1;

	//the fork's Level.insideLevel: every cell but the outer border (Level.insideMap as an array)
	public static boolean[] insideLevel(Level level){
		if (insideLevel == null || insideLevel.length != level.length() || insideWidth != level.width()){
			boolean[] a = new boolean[level.length()];
			for (int i = 0; i < a.length; i++) a[i] = level.insideMap(i);
			insideLevel = a;
			insideWidth = level.width();
		}
		return insideLevel;
	}

	// ------------------------------------------------------------------ traps (batch 5)

	//the fork's Level.placeRevealedTrapAndChangeTerrain: a shown trap on the cell (it replaces a trap there)
	public static void placeRevealedTrap(Level level, int pos, Trap trap){
		Trap t = level.setTrap(trap, pos);
		int old = level.map[pos];
		Level.set(pos, Terrain.TRAP, level);
		t.reveal();
		GameScene.updateMap(pos);
		if (level == Dungeon.level && level.heroFOV[pos]){
			GameScene.discoverTile(pos, old);
			ScrollOfMagicMapping.discover(pos);
		}
	}

	//the fork's Level.randomTrap: a trap of the level's own kinds. The fork computed those of a regular level and threw
	//them away, so every level got the traps of its region's table; other levels (bosses, branches) take that table.
	public static Class<? extends Trap> randomTrap(Level level){
		Class<?>[] classes = null;
		float[] chances = null;
		if (level instanceof RegularLevel){
			classes = (Class<?>[]) call(level, "trapClasses");
			chances = (float[]) call(level, "trapChances");
		}
		if (classes == null || chances == null || classes.length == 0 || classes.length != chances.length){
			Object[] table = regionTable(Dungeon.depth);
			classes = (Class<?>[]) table[0];
			chances = (float[]) table[1];
		}
		int i = Random.chances(chances);
		if (i < 0) i = 0;
		@SuppressWarnings("unchecked")
		Class<? extends Trap> c = (Class<? extends Trap>) classes[i];
		return c;
	}

	private static final HashMap<Class<?>, Object[]> TABLES = new HashMap<>();

	//the trap table of the region of a depth, read from a level of that region (the sewers as on floor 2, the fork's
	//choice); deeper than the halls: the sewers, as in the fork
	private static Object[] regionTable(int depth){
		Class<? extends RegularLevel> c;
		if (depth >= 6 && depth <= 10) c = PrisonLevel.class;
		else if (depth >= 11 && depth <= 15) c = CavesLevel.class;
		else if (depth >= 16 && depth <= 20) c = CityLevel.class;
		else if (depth >= 21 && depth <= 26) c = HallsLevel.class;
		else c = SewerLevel.class;
		Object[] t = TABLES.get(c);
		if (t == null){
			int d = Dungeon.depth;
			if (c == SewerLevel.class) Dungeon.depth = 2;
			try {
				RegularLevel l = Reflection.newInstance(c);
				t = new Object[]{call(l, "trapClasses"), call(l, "trapChances")};
			} finally {
				Dungeon.depth = d;
			}
			TABLES.put(c, t);
		}
		return t;
	}

	private static Object call(Object o, String name){
		for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()){
			try {
				Method m = c.getDeclaredMethod(name);
				m.setAccessible(true);
				return m.invoke(o);
			} catch (NoSuchMethodException ignored){
			} catch (Exception e){
				throw new RuntimeException(e);
			}
		}
		return null;
	}

	//the fork's Level.placeDuplicatorTraps: two shown traps of this kind on random free floor cells
	public static void placeDuplicatorTraps(Level level, Class<? extends Trap> trap){
		if (trap.isAnonymousClass()) return;
		List<Integer> cells = randomDuplicatorTrapCells(level);
		Random.shuffle(cells);
		int nTraps = 2;
		for (int i = 0; i < Math.min(nTraps, cells.size()); i++){
			placeRevealedTrap(level, cells.get(i), Reflection.newInstance(trap));
		}
	}

	public static ArrayList<Integer> randomDuplicatorTrapCells(Level level){
		ArrayList<Integer> cells = new ArrayList<>();
		for (int i = 0; i < level.length(); i++){
			switch (level.map[i]){
				case Terrain.EMPTY: case Terrain.GRASS: case Terrain.HIGH_GRASS: case Terrain.EMBERS:
				case Terrain.EMPTY_DECO: case Terrain.EMPTY_SP: case Terrain.INACTIVE_TRAP: case Terrain.WATER:
					cells.add(i);
					break;
				default:
					break;
			}
		}
		return cells;
	}
}
