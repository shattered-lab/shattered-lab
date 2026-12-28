// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's StoredHeapData (tcpd/actors/mobs/HolderMimic.kt): what a holder keeps inside. A pile of items with the
// kind of heap it was (a chest comes back as a chest), the monster that held them, and more such piles inside it.
// restoreAtPos lets it all out: a mimic or a statue comes back holding the items, a heap is dropped.
// A held monster that is no mimic or statue is kept whole here (its buffs too, so a champion stays one); the fork kept
// only its class and made a new one.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.mobs;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ArmoredStatue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CrystalMimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.EbonyMimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GoldenMimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.DelayedBeckon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.Exterminating;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.HoldingHeap;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs.TcBuffs;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.util.TcLevels;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

public class StoredHeapData implements Bundlable {

	public boolean isLevelGenStatue = false;
	public boolean extraMimicLoot = false;
	public Class<? extends Mob> holderClass = null;
	//the held monster itself (a bundle with it under MOB), when it is no mimic or statue
	public Bundle heldMob = null;

	public final ArrayList<StoredHeapData> childHeaps = new ArrayList<>();

	public Heap.Type heapType = null;
	public final ArrayList<Item> items = new ArrayList<>();

	public void restoreAtPos(Level level, int pos, boolean spawnPassive){
		restoreAtPos(level, pos, Collections.<Char>emptyList(), Collections.<TcBuffs.PersistHeapNesting>emptyList(), spawnPassive);
	}

	public void restoreAtPos(Level level, int pos, List<? extends Char> ignored, List<TcBuffs.PersistHeapNesting> effects,
	                         boolean spawnPassive){
		Heap here = level.heaps.get(pos);
		boolean heapConflict = (heapType != null && heapType != Heap.Type.HEAP) || (here != null && here.type != Heap.Type.HEAP);
		boolean avoidMobs = holderClass != null;

		//a chest can't go onto another heap, a monster not onto another char: the nearest free cell
		if ((holderClass == null && heapConflict) || blocking(charAt(level, pos), ignored, avoidMobs)){
			PathFinder.buildDistanceMap(pos, BArray.or(level.passable, level.avoid, null));
			ArrayList<Integer> valid = new ArrayList<>();
			int min = Integer.MAX_VALUE;
			int n = Math.min(PathFinder.distance.length, level.length());
			for (int i = 0; i < n; i++){
				int d = PathFinder.distance[i];
				if (d > min) continue;
				if (level.heaps.get(i) != null || !(level.passable[i] || level.avoid[i]) || level.pit[i]) continue;
				if (blocking(charAt(level, i), ignored, avoidMobs)) continue;
				if (d < min){
					valid.clear();
					min = d;
				}
				valid.add(i);
			}
			//no valid cell: the original one, and hope for the best (as the fork did)
			if (!valid.isEmpty()) pos = Random.element(valid);
		}

		if (holderClass != null){
			restoreHolder(level, pos, effects, spawnPassive);
		} else {
			for (StoredHeapData child : childHeaps) child.restoreAtPos(level, pos, ignored, effects, spawnPassive);
			childHeaps.clear();
			if (!items.isEmpty()){
				Heap heap;
				do {
					heap = level.drop(items.remove(0), pos);
				} while ((heap == null || heap.isEmpty()) && !items.isEmpty());

				if (heap != null){
					if (!items.isEmpty()) heap.items.addAll(items);
					items.clear();
					if (heapType != null){
						heap.type = heapType;
						if (heap.sprite != null){
							heap.sprite.link();
							heap.sprite.drop();
						}
					}
				}
			}
		}
	}

	private void restoreHolder(Level level, int pos, List<TcBuffs.PersistHeapNesting> effects, boolean spawnPassive){
		Class<? extends Mob> cl = holderClass;
		int wepIdx = indexOf(MeleeWeapon.class);
		int armorIdx = indexOf(Armor.class);
		//a weak statue without a weapon becomes a weak mimic
		if (cl == HolderStatue.class && wepIdx < 0){
			cl = HolderMimic.class;
		} else {
			//an armored statue without armor becomes a statue, a statue without a weapon a mimic
			if (ArmoredStatue.class.isAssignableFrom(cl) && armorIdx < 0) cl = Statue.class;
			if (Statue.class.isAssignableFrom(cl) && wepIdx < 0) cl = Mimic.class;
		}

		Mob mob;
		if (cl == HolderMimic.class){
			HolderMimic m = new HolderMimic();
			m.setLevel(Dungeon.scalingDepth());
			mob = m;
		} else if (cl == Mimic.class || cl == GoldenMimic.class || cl == CrystalMimic.class || cl == EbonyMimic.class){
			mob = Mimic.spawnAt(pos, cl, false);
		} else if (Mimic.class.isAssignableFrom(cl)){
			//the mimics of other mods keep their kind (the game's spawnAt knows only its own)
			Mimic m = (Mimic) Reflection.newInstance(cl);
			if (m == null){
				m = Mimic.spawnAt(pos, Mimic.class, false);
			} else {
				m.items = new ArrayList<>();
				m.setLevel(Dungeon.scalingDepth());
			}
			mob = m;
		} else if (Statue.class.isAssignableFrom(cl)){
			Statue s = (Statue) Reflection.newInstance(cl);
			Item wep = items.remove(wepIdx);
			set(Statue.class, s, "weapon", wep);
			if (s instanceof ArmoredStatue){
				if (armorIdx > wepIdx) armorIdx--;
				set(ArmoredStatue.class, s, "armor", items.remove(armorIdx));
			}
			s.levelGenStatue = isLevelGenStatue;
			mob = s;
		} else {
			Mob m = null;
			if (heldMob != null && heldMob.contains(MOB)){
				Bundlable b = heldMob.get(MOB);
				if (b instanceof Mob){
					m = (Mob) b;
					//it was boxed while the level was made and never joined a floor: a load marks it as added
					//before, which would skip what a monster gets when it first joins (the Ascension's strength,
					//the run's modifiers)
					set(Mob.class, m, "firstAdded", true);
				}
			}
			if (m == null) m = Reflection.newInstance(cl);
			mob = m;
		}

		for (StoredHeapData child : childHeaps) Buff.append(mob, HoldingHeap.class).set(child);
		childHeaps.clear();
		HoldingHeap holder = Buff.append(mob, HoldingHeap.class).set(withoutHolder().copy());
		if (mob instanceof Mimic && (heapType == null || heapType == Heap.Type.HEAP)){
			Mimic m = (Mimic) mob;
			if (m.items == null) m.items = new ArrayList<>();
			//its own prize: kept with Treasure Chest Party Quest, else none
			if (extraMimicLoot) holder.heap().items.addAll(m.items);
			m.items.clear();
		}
		mob.pos = pos;
		for (TcBuffs.PersistHeapNesting e : effects) e.applyNestingEffect(mob);

		if (!spawnPassive) mob.state = mob.HUNTING;

		if (level == Dungeon.level){
			GameScene.add(mob);
		} else {
			level.mobs.add(mob);
		}
	}

	private int indexOf(Class<?> c){
		for (int i = 0; i < items.size(); i++) if (c.isInstance(items.get(i))) return i;
		return -1;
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

	//the hero counts only on his own level (the fork also matched his cell on a level being made)
	private static Char charAt(Level level, int pos){
		if (level == Dungeon.level && Party.heroAt(pos) != null) return Party.heroAt(pos);
		return level.findMob(pos);
	}

	private static boolean blocking(Char c, List<? extends Char> ignored, boolean avoidMobs){
		return c != null && !ignored.contains(c)
				&& (avoidMobs || c.properties().contains(Char.Property.IMMOVABLE) || c instanceof NPC);
	}

	//merges this into another one; this one is empty afterwards
	public void mergeInto(StoredHeapData into){
		if (isPlainContainer() && into.isPlainContainer() && heapType == into.heapType){
			into.items.addAll(items);
		} else {
			into.childHeaps.add(copy());
		}
		clear();
	}

	public boolean isNothing(){
		return holderClass == null && heapType == null && items.isEmpty() && childHeaps.isEmpty();
	}

	//no holder, nothing inside, and a kind of heap that opens freely
	public boolean isPlainContainer(){
		return holderClass == null && childHeaps.isEmpty()
				&& (heapType == null || heapType == Heap.Type.HEAP || heapType == Heap.Type.CHEST || heapType == Heap.Type.SKELETON);
	}

	public StoredHeapData withoutHolder(){
		if (holderClass == null) return this;
		StoredHeapData data = new StoredHeapData();
		data.heapType = heapType;
		data.items.addAll(items);
		return data;
	}

	//items turn into what fn gives, or go away when it gives null; keys stay as they are
	public void transformItems(TcLevels.ItemFn fn){
		ListIterator<Item> it = items.listIterator();
		while (it.hasNext()){
			Item i = it.next();
			Item r = TcLevels.protectedItem(i) ? i : fn.apply(i);
			if (r == null) it.remove();
			else if (r != i) it.set(r);
		}
		for (StoredHeapData child : childHeaps) child.transformItems(fn);
	}

	public StoredHeapData copy(){
		Bundle b = new Bundle();
		storeInBundle(b);
		StoredHeapData d = new StoredHeapData();
		d.restoreFromBundle(b);
		return d;
	}

	public interface ItemTest {
		boolean test(Item item);
	}

	public void filterInPlace(ItemTest keep){
		for (Iterator<Item> it = items.iterator(); it.hasNext(); ) if (!keep.test(it.next())) it.remove();
		for (StoredHeapData h : childHeaps) h.filterInPlace(keep);
		for (Iterator<StoredHeapData> it = childHeaps.iterator(); it.hasNext(); ) if (it.next().isEmpty()) it.remove();
	}

	public void flatten(){
		ArrayList<StoredHeapData> heaps = new ArrayList<>(childHeaps);
		childHeaps.clear();
		for (StoredHeapData h : heaps) h.mergeInto(this);
	}

	public boolean isEmpty(){
		if (!items.isEmpty()) return false;
		for (StoredHeapData h : childHeaps) if (!h.isEmpty()) return false;
		return true;
	}

	//takes out the items that pass the test and gives them back as a heap of their own (this one may be empty then)
	public StoredHeapData separateItems(final ItemTest test){
		StoredHeapData copied = copy();
		copied.filterInPlace(test);
		filterInPlace(i -> !test.test(i));
		return copied;
	}

	public void clear(){
		items.clear();
		childHeaps.clear();
		holderClass = null;
		heldMob = null;
		heapType = null;
	}

	public static final String HEAP_TYPE = "heap_type";
	public static final String IS_LEVEL_GEN_STATUE = "is_level_gen_statue";
	public static final String EXTRA_MIMIC_LOOT = "extra_mimic_loot";
	public static final String HOLDER_CLASS = "holder_class";
	public static final String CHILD_HEAPS = "child_heaps";
	public static final String ITEMS = "items";
	public static final String HELD_MOB = "held_mob";
	public static final String MOB = "mob";

	@SuppressWarnings("unchecked")
	@Override
	public void restoreFromBundle(Bundle bundle){
		heapType = bundle.contains(HEAP_TYPE) ? bundle.getEnum(HEAP_TYPE, Heap.Type.class) : null;
		isLevelGenStatue = bundle.getBoolean(IS_LEVEL_GEN_STATUE);
		extraMimicLoot = bundle.getBoolean(EXTRA_MIMIC_LOOT);
		holderClass = null;
		if (bundle.contains(HOLDER_CLASS)){
			Class<?> cl = bundle.getClass(HOLDER_CLASS);
			if (cl != null && Mob.class.isAssignableFrom(cl)) holderClass = (Class<? extends Mob>) cl;
		}
		heldMob = bundle.contains(HELD_MOB) ? bundle.getBundle(HELD_MOB) : null;
		childHeaps.clear();
		if (bundle.contains(CHILD_HEAPS)){
			for (Bundlable b : bundle.getCollection(CHILD_HEAPS)) if (b instanceof StoredHeapData) childHeaps.add((StoredHeapData) b);
		}
		items.clear();
		if (bundle.contains(ITEMS)){
			for (Bundlable b : bundle.getCollection(ITEMS)) if (b instanceof Item) items.add((Item) b);
		}
	}

	@Override
	public void storeInBundle(Bundle bundle){
		if (heapType != null) bundle.put(HEAP_TYPE, heapType);
		bundle.put(IS_LEVEL_GEN_STATUE, isLevelGenStatue);
		bundle.put(EXTRA_MIMIC_LOOT, extraMimicLoot);
		if (holderClass != null) bundle.put(HOLDER_CLASS, holderClass);
		if (heldMob != null) bundle.put(HELD_MOB, heldMob);
		if (!childHeaps.isEmpty()) bundle.put(CHILD_HEAPS, childHeaps);
		bundle.put(ITEMS, items);
	}

	// ------------------------------------------------------------------ making one

	public static StoredHeapData fromHeap(Heap heap){
		StoredHeapData d = new StoredHeapData();
		d.items.addAll(heap.items);
		d.heapType = heap.type;
		return d;
	}

	//the fork's transformHeapIntoMimic: a heap of the level becomes a mimic (a statue if it has a melee weapon) holding
	//it, waiting where the heap was. Weak holders without Treasure Chest Party Quest; with it the mimic's own prize too.
	public static void transformHeapIntoMimic(Level level, Heap heap, boolean extraLoot, boolean weakHolders){
		StoredHeapData data = fromHeap(heap);
		Class<? extends Mob> cl;
		switch (data.heapType){
			case LOCKED_CHEST:
				cl = GoldenMimic.class;
				break;
			case CRYSTAL_CHEST:
				cl = CrystalMimic.class;
				break;
			default:
				int weaponIdx = data.indexOf(MeleeWeapon.class);
				int armorIdx = data.indexOf(Armor.class);
				if (weaponIdx >= 0){
					//the weapon (and the armor) go last: the statue takes them
					data.items.add(data.items.remove(weaponIdx));
					if (armorIdx > weaponIdx) armorIdx--;
					if (weakHolders){
						cl = HolderStatue.class;
					} else if (armorIdx >= 0){
						data.items.add(data.items.remove(armorIdx));
						cl = ArmoredStatue.class;
					} else {
						cl = Statue.class;
					}
				} else if (weakHolders){
					cl = HolderMimic.class;
				} else {
					cl = Mimic.class;
				}
		}
		StoredHeapData holder = new StoredHeapData();
		holder.holderClass = cl;
		//the statue's weapon (and armor) go to the holder itself: the fork left them in the heap inside, where the
		//statue never found them, so every weapon pile became a mimic
		if (Statue.class.isAssignableFrom(cl)){
			holder.items.add(data.items.remove(data.indexOf(MeleeWeapon.class)));
			if (ArmoredStatue.class.isAssignableFrom(cl)) holder.items.add(data.items.remove(data.indexOf(Armor.class)));
		}
		if (!data.items.isEmpty()) holder.childHeaps.add(data);
		holder.extraMimicLoot = extraLoot;
		holder.restoreAtPos(level, heap.pos, true);
	}

	public static StoredHeapData fromMob(Mob mob){
		if (mob instanceof Mimic) return fromMimic((Mimic) mob);
		if (mob instanceof Statue) return fromStatue((Statue) mob);
		StoredHeapData d = fromMobRaw(mob);
		//what the fork handed to the new holder (Extermination, the waiting of In Your Face) stays with the holder
		for (Buff b : mob.buffs().toArray(new Buff[0])){
			if (b instanceof Exterminating || b instanceof DelayedBeckon) mob.remove(b);
		}
		d.heldMob = new Bundle();
		d.heldMob.put(MOB, mob);
		return d;
	}

	public static StoredHeapData fromMimic(Mimic mimic){
		StoredHeapData d = fromMobRaw(mimic);
		if (mimic.items != null) d.items.addAll(mimic.items);
		return d;
	}

	public static StoredHeapData fromStatue(Statue statue){
		StoredHeapData d = fromMobRaw(statue);
		//a statue of the level stays one (its journal mark); the fork forgot it
		d.isLevelGenStatue = statue.levelGenStatue;
		if (statue.weapon() != null) d.items.add(statue.weapon());
		if (statue instanceof ArmoredStatue && ((ArmoredStatue) statue).armor() != null) d.items.add(((ArmoredStatue) statue).armor());
		return d;
	}

	//the mob's class, and what it held (its held heaps go into this one and leave it)
	private static StoredHeapData fromMobRaw(Mob mob){
		StoredHeapData d = new StoredHeapData();
		d.holderClass = mob.getClass();
		for (HoldingHeap h : mob.buffs(HoldingHeap.class)){
			h.heap().mergeInto(d);
			mob.remove(h);
		}
		return d;
	}
}
