/*
 * Shattered Lab, content pack "Antiworld: heretic".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The fork's HereticRules: the heretic's numbers, independent of the dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.heretic;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public final class HereticRules {

	private HereticRules(){}

	//cursed charms: level bonus for an item with this many curses and the talent's points
	public static int charm(int curses, int talent){
		return talent * (curses >= 10 ? 5 : curses >= 8 ? 4 : curses >= 4 ? 3 : curses >= 2 ? 2 : curses >= 1 ? 1 : 0);
	}

	//curse types the item has none of yet, or the whole pool once every type is there; no cap on the count
	public static <T> List<T> curseCandidates(T[] pool, Collection<T> existing){
		List<T> available = new ArrayList<>(Arrays.asList(pool));
		available.removeAll(existing);
		return available.isEmpty() ? new ArrayList<>(Arrays.asList(pool)) : available;
	}

	//forever big: the beggar's stomach is 2/3/4 times as big
	public static float stomachFactor(int rank){
		return 1 + Math.max(0, Math.min(3, rank));
	}

	//devouring poisons the beggar for 30/20/15 turns
	public static int devourPoison(int rank){
		return rank <= 0 ? 0 : rank == 1 ? 30 : rank == 2 ? 20 : 15;
	}

	//enchanted: chance of a second blessing with a curse
	public static float enchantChance(int rank){
		return Math.max(0, Math.min(3, rank)) * .1f;
	}

	//permanent charms: the charm bonus without (passive) and with (active) the spell
	public static int charms(int base, int rank, boolean active){
		int p = Math.max(0, Math.min(4, rank));
		float[] passive = {0, 1, 1.25f, 1.5f, 2};
		float[] cast = {1, 1.5f, 2, 2.5f, 3};
		return Math.round(base * (active ? cast[p] : passive[p]));
	}

	//blood for blood: chance of a good effect when hurt, 3/5/7%
	public static float bloodChance(int talent){
		return talent <= 0 ? 0 : (1 + 2 * talent) / 100f;
	}

	//the cookbook's charge cap: 4, +1 every 5 levels, at most 10
	public static int capacity(int level){
		return Math.min(10, 4 + Math.max(0, level - 1) / 5);
	}

	//cursed luck: loot chance factor from cursed items carried and (blight +2) the victim's debuffs
	public static float loot(int cursed, int debuffs, int talent){
		return 1 + .05f * cursed + (talent >= 2 ? .10f * debuffs : 0);
	}
}
