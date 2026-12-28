/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * SPD Koop
 * Copyright (C) 2026 ceddie
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package com.shatteredpixel.shatteredpixeldungeon.coop.net;

import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.journal.DocumentPage;
import com.shatteredpixel.shatteredpixeldungeon.items.journal.Guidebook;
import com.shatteredpixel.shatteredpixeldungeon.levels.PrisonBossLevel;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.StateTree;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.TreeMap;

/**
 * Online client: every state of the host contains the whole floor, but from one step to the next hardly anything of it
 * changes. Items on the floor, plants, traps and decorations whose data is the same as in the last state are kept
 * instead of being created again, which took most of the time and made the picture stop for a moment.
 *
 * Only used on the render thread.
 */
public class StateReuse {

	//the parts of a level which nothing but the host changes, names as in Level
	private static final String[] PARTS = { "heaps", "plants", "traps", "customTiles", "customTerrain", "customWalls" };
	private static final String LEVEL = "level";

	private static class Kept {
		final Bundlable object;
		final boolean seen;

		Kept( Bundlable object ){
			this.object = object;
			seen = object instanceof Heap && ((Heap) object).seen;
		}
	}

	private static HashMap<String, HashMap<StateTree.Node, Kept>> last = new HashMap<>();
	private static final HashMap<String, Collection<Bundlable>> ready = new HashMap<>();

	/** Takes the parts out of the data of a level and gets their objects ready for {@link #collection}. */
	public static StateTree.Node prepare( StateTree.Node levelTree ){
		ready.clear();
		StateTree.Node level = levelTree instanceof StateTree.Obj ? ((StateTree.Obj) levelTree).get(LEVEL) : null;
		if (!(level instanceof StateTree.Obj)) return levelTree;

		TreeMap<String, StateTree.Node> rest = ((StateTree.Obj) level).toMap();
		HashMap<String, HashMap<StateTree.Node, Kept>> now = new HashMap<>();
		for (String part : PARTS){
			if (!(rest.get(part) instanceof StateTree.Arr)) continue;
			StateTree.Arr all = (StateTree.Arr) rest.get(part);
			HashMap<StateTree.Node, Kept> before = last.get(part), kept = new HashMap<>();
			ArrayList<Bundlable> objects = new ArrayList<>();
			for (int i = 0; i < all.size(); i++){
				StateTree.Node node = all.get(i);
				Kept k = before != null ? before.remove(node) : null;
				if (k == null){
					Bundlable b = Bundle.fromTree(node).instantiate();
					if (b == null) continue;
					k = new Kept(b);
				} else if (k.object instanceof Heap){
					((Heap) k.object).seen = k.seen;
				}
				objects.add(k.object);
				if (keeps(k.object)) kept.put(node, k);
			}
			ready.put(part, objects);
			now.put(part, kept);
			rest.put(part, new StateTree.Arr(new StateTree.Node[0]));
		}
		last = now;

		TreeMap<String, StateTree.Node> result = ((StateTree.Obj) levelTree).toMap();
		result.put(LEVEL, StateTree.Obj.of(rest));
		return StateTree.Obj.of(result);
	}

	//pages which were found meanwhile disappear when a heap is loaded, see Heap.restoreFromBundle()
	private static boolean keeps( Bundlable b ){
		if (b instanceof Heap){
			if (((Heap) b).isEmpty()) return false;
			for (Item i : ((Heap) b).items) if (i instanceof DocumentPage || i instanceof Guidebook) return false;
		}
		//the fading traps of the prison boss look at other parts of the floor
		return b.getClass().getEnclosingClass() != PrisonBossLevel.class;
	}

	/** The objects of a part of the level which is being loaded, for Level.restoreFromBundle(). */
	public static Collection<Bundlable> collection( Bundle bundle, String part ){
		Collection<Bundlable> objects = ready.remove(part);
		return objects != null ? objects : bundle.getCollection(part);
	}

	/** After loading a level, also a failed one: nothing is left for another one. */
	public static void done(){
		ready.clear();
	}

	public static void forget(){
		ready.clear();
		last = new HashMap<>();
	}
}
