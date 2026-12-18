// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The mimic modifiers, enemy step (tcpd/hooks/level/Mimics.kt):
// - Fake Dungeon (MIMICS): every chest becomes a weak mimic holding it; Fort Knox (MIMICS_ALL) every heap, a weapon
//   pile a squishy statue. Treasure Chest Party Quest (MIMICS_GRIND) makes them full mimics with their own prize.
// - Jack-in-the-box: every monster of the floor waits inside a weak mimic (the mimics wake as In Your Face's do).
// - Boxed: the edge cells of each room (not the entrance or corridors) hold weak mimics with a new monster inside,
//   unharmable until seen.
// - Recursive Hierarchy: each mimic may sit inside smaller mimics, one more with each 5 floors.
// Monsters are taken in the order of their cells (the fork took them in the game's set order, which differs from run
// to run). Jack-in-the-box and Recursive Hierarchy leave NPCs, bosses and minibosses alone (the fork boxed the Sad
// Ghost and would nest a miniboss mimic of another mod).
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.level;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.Tc;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.DelayedBeckon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.Exterminating;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.HoldingHeap;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.InvulnerableUntilSeen;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.RecursiveResizing;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.Resizing;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.mobs.HolderMimic;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.mobs.StoredHeapData;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.connection.ConnectionRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance.EntranceRoom;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class Mimics {

	private Mimics(){}

	//the step a nested mimic grows by
	public static final float RECURSIVE_STEP = 1.1f;

	//the monsters of a level, by cell
	public static List<Mob> byCell(Level level){
		ArrayList<Mob> out = new ArrayList<>(level.mobs);
		Collections.sort(out, new Comparator<Mob>(){
			@Override
			public int compare(Mob a, Mob b){
				return Integer.compare(a.pos, b.pos);
			}
		});
		return out;
	}

	// ------------------------------------------------------------------ Fake Dungeon, Fort Knox, Treasure Chest Party Quest

	//a heap the mimic modifiers turn into a holder: chests (every heap with Fort Knox)
	public static boolean encaseHeap(Level level, Heap h, boolean allItems, boolean grind){
		if (h.type == Heap.Type.CHEST || allItems){
			StoredHeapData.transformHeapIntoMimic(level, h, grind, !grind);
			return true;
		}
		return false;
	}

	public static void mimics(Level level){
		boolean all = TooCruel.on(Tc.MIMICS_ALL);
		boolean grind = TooCruel.on(Tc.MIMICS_GRIND);
		for (Heap h : level.heaps.valueList()){
			if (encaseHeap(level, h, all, grind)) level.heaps.remove(h.pos);
		}
	}

	// ------------------------------------------------------------------ Jack-in-the-box

	private static boolean boxable(Mob mob){
		return !(mob instanceof Mimic) && !(mob instanceof NPC) && !Char.hasProp(mob, Char.Property.BOSS)
				&& !Char.hasProp(mob, Char.Property.MINIBOSS) && !Char.hasProp(mob, Char.Property.IMMOVABLE);
	}

	public static void jackInTheBox(Level level){
		for (Mob mob : byCell(level)){
			if (!boxable(mob)) continue;
			HolderMimic box = new HolderMimic();
			box.setLevel(Dungeon.scalingDepth());
			box.pos = mob.pos;
			//first, so the held monster's bundle leaves them out
			transferHoldingBuffs(mob, box);
			Buff.affect(box, HoldingHeap.class).set(StoredHeapData.fromMob(mob));
			level.mobs.remove(mob);
			level.mobs.add(box);
		}
	}

	// ------------------------------------------------------------------ Boxed

	private static boolean door(Level level, int cell){
		int t = level.map[cell];
		return t == Terrain.DOOR || t == Terrain.OPEN_DOOR || t == Terrain.LOCKED_DOOR || t == Terrain.SECRET_DOOR
				|| t == Terrain.CRYSTAL_DOOR;
	}

	public static void boxed(Level level){
		if (TooCruel.isSpecial() || !(level instanceof RegularLevel)) return;
		int w = level.width();
		for (Room room : ((RegularLevel) level).rooms()){
			if (room instanceof EntranceRoom || room instanceof ConnectionRoom) continue;
			for (int x = room.left; x <= room.right; x++){
				cells:
				for (int y = room.top; y <= room.bottom; y++){
					//the two outer rings only
					if (x > room.left + 1 && x < room.right - 1 && y > room.top + 1 && y < room.bottom - 1) continue;

					int i = x + y * w;
					if (i < 0 || i >= level.length() || !level.insideMap(i)) continue;
					if (level.solid[i] || level.pit[i] || !(level.passable[i] || level.avoid[i])) continue;
					boolean nearSolid = false;
					for (int j = 0; j < PathFinder.CIRCLE8.length; j++){
						int cell = i + PathFinder.CIRCLE8[j];
						if (level.solid[cell]) nearSolid = true;
						//not in front of a door
						if (j % 2 == 1 && door(level, cell)) continue cells;
					}
					if (!nearSolid) continue;
					if (level.findMob(i) != null) continue;

					Mob mob = level.createMob();
					HolderMimic box = new HolderMimic();
					Buff.affect(box, HoldingHeap.class).set(StoredHeapData.fromMob(mob));
					Buff.affect(box, InvulnerableUntilSeen.class);
					box.setLevel(Dungeon.scalingDepth());
					box.pos = i;
					level.mobs.add(box);
				}
			}
		}
	}

	// ------------------------------------------------------------------ Recursive Hierarchy

	public static void recursiveHierarchy(Level level){
		int maxRecursion = Dungeon.scalingDepth() / 5;
		for (Mob mob : byCell(level)){
			if (!(mob instanceof Mimic) || Char.hasProp(mob, Char.Property.BOSS) || Char.hasProp(mob, Char.Property.MINIBOSS)) continue;
			Mob outer = mob;
			int wraps = 0;
			//the fork counted a last failed try as a wrap, so a fully nested mimic was a step too small
			while (Random.Float() < 0.5f && wraps < maxRecursion){
				wraps++;
				StoredHeapData held = StoredHeapData.fromMob(outer);
				HolderMimic box = new HolderMimic();
				box.setLevel(Dungeon.scalingDepth());
				box.pos = mob.pos;
				Buff.affect(box, HoldingHeap.class).set(held);
				outer = box;
			}
			if (outer != mob){
				level.mobs.remove(mob);
				level.mobs.add(outer);
				transferHoldingBuffs(mob, outer);
				Resizing r = Buff.affect(outer, Resizing.class);
				r.multiply(1f / (float) Math.pow(RECURSIVE_STEP, wraps - 1));
				if (TooCruel.on(Tc.CROWD_DIVERSITY)) r.multiplyRandom();
				Buff.affect(outer, RecursiveResizing.class).set(RECURSIVE_STEP);
			}
		}
	}

	//how many mimics are nested in this one (0 for a mimic holding no mimic)
	public static int nesting(Mob mob){
		int max = 0;
		for (HoldingHeap h : mob.buffs(HoldingHeap.class)) max = Math.max(max, nesting(h.heap()));
		return max;
	}

	private static int nesting(StoredHeapData d){
		int max = 0;
		for (StoredHeapData c : d.childHeaps) max = Math.max(max, nesting(c));
		if (d.holderClass != null && Mimic.class.isAssignableFrom(d.holderClass)) max += 1;
		return max;
	}

	//what the fork handed from a boxed monster to its box: Extermination's mark, the waiting of In Your Face
	public static void transferHoldingBuffs(Mob from, Mob to){
		if (from.buff(Exterminating.class) != null) Buff.affect(to, Exterminating.class);
		DelayedBeckon d = from.buff(DelayedBeckon.class);
		if (d != null) Buff.affect(to, DelayedBeckon.class).start(d.ticker());
	}
}
