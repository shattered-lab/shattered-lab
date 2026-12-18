// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's Second Try (tcpd/hooks/level/Loot.kt, applySecondTry): locked and crystal doors open, barricades burnt,
// wells dry, and only the floor's guaranteed items (those Level.create and the rooms add with addItemToSpawn) and
// unique items stay. Not on boss floors, floor 26 or branch levels.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.level;

import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WellWater;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;

import java.util.ArrayList;
import java.util.List;

public final class SecondTry {

	private SecondTry(){}

	public static void apply(Level level){
		if (TooCruel.isSpecial()) return;

		int barricades = 0;
		for (int i = 0; i < level.length(); i++){
			if (level.map[i] == Terrain.LOCKED_DOOR) Level.set(i, Terrain.DOOR, level);
			if (level.map[i] == Terrain.CRYSTAL_DOOR) Level.set(i, Terrain.EMPTY, level);
			if (level.map[i] == Terrain.BARRICADE){
				Level.set(i, Terrain.EMBERS, level);
				barricades++;
			}
		}

		List<Item> guaranteed = TooCruel.guaranteedOf(level);
		for (Heap h : level.heaps.valueList()){
			if (h.type == Heap.Type.FOR_SALE) continue;
			for (Item item : new ArrayList<>(h.items)){
				//only plain iron keys, not their subclasses
				if (item.getClass() == IronKey.class) h.items.remove(item);
				if (item.unique) continue;
				if (!containsSame(guaranteed, item)) h.items.remove(item);
				if (item instanceof PotionOfLiquidFlame && barricades-- > 0) h.items.remove(item);
			}
			if (h.items.isEmpty()) level.heaps.remove(h.pos);
		}

		//the fork's WellWater.fullyClear(level): the well gives nothing
		for (Blob b : level.blobs.values()){
			if (b instanceof WellWater && b.cur != null){
				for (int i = 0; i < b.cur.length; i++) if (b.cur[i] > 0) b.clear(i);
				b.volume = 0;
				b.area.setEmpty();
			}
		}
	}

	//the same instance (the fork's list contains test: items have no equals of their own)
	private static boolean containsSame(List<Item> list, Item item){
		for (Item i : list) if (i == item) return true;
		return false;
	}
}
