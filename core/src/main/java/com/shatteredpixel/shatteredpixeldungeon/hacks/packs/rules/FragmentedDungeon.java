/*
 * Shattered Lab
 * Mod rule from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), challenge "Fragmented" (simplified). On the last
 * two floors of each region from depth 8 (floors 8, 9, 13, 14, 18, 19, 23, 24) monsters of the next region
 * invade: a third of the floor's monster rotation (rounded up) is replaced by monsters from the rotation of
 * the next region. The fork's extra monsters and its final boss changes are not ported.
 * Order in MobSpawner.getMobRotation: this runs before the pack monsters rule, so pack monsters are never
 * replaced by invaders. No random numbers are drawn while the rule is off.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobSpawner;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class FragmentedDungeon extends ModRule {

	public static final String ID = "magicling_fragmented";

	public static final int FIRST_DEPTH = 8;

	@Override
	public String id(){
		return ID;
	}

	@Override
	public String[] conflicts(){
		return new String[0];
	}

	//the last two floors of a region (depth % 5 is 3 or 4), from depth 8
	public static boolean invaded(int depth){
		return depth >= FIRST_DEPTH && (depth % 5 == 3 || depth % 5 == 4);
	}

	//the first floor of the next region
	public static int nextRegion(int depth){
		return Math.min(26, (depth / 5 + 1) * 5 + 1);
	}

	//called by MobSpawner.getMobRotation (//SHD hook) before pack monsters are mixed in and the rotation is shuffled
	public static void mix(int depth, ArrayList<Class<? extends Mob>> rotation){
		if (!ModRules.on(ID) || !invaded(depth) || rotation.isEmpty()) return;
		ArrayList<Class<? extends Mob>> next = MobSpawner.getMobRotation(nextRegion(depth));
		if (next.isEmpty()) return;
		int n = (rotation.size() + 2) / 3;
		for (int i = 0; i < n; i++){
			rotation.set(Random.Int(rotation.size()), Random.element(next));
		}
	}
}
