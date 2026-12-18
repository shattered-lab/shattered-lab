/*
 * Shattered Lab
 * Mod rule: monsters of the enabled content packs spawn in the dungeon. Each pack monster whose
 * floors include the current one may take the place of a regular monster in the floor's spawn
 * rotation, so the number of monsters stays the same. A pack's rare variants (a Spawn with a parent)
 * may take the places of their parent instead. All packs together fill at most a share of a rotation
 * (cap()), so the floors keep their own monsters with every pack on.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class PackMobs extends ModRule {

	public static final String ID = "pack_mobs";

	//the share of a rotation's places that pack monsters of all packs together may take (rounded, at least one,
	//but never every place). The game's rotations hold 2 to 8 monsters, so this is 1 place of 2-4, 2 of 5-7
	//and 3 of 8: at least two of three monsters of a floor stay the region's own.
	public static final float MAX_SHARE = 1/3f;

	@Override
	public String id(){
		return ID;
	}

	//how many places of a rotation of this size pack monsters may take
	public static int cap(int size){
		return Math.min(size - 1, Math.max(1, Math.round(size * MAX_SHARE)));
	}

	//called by MobSpawner.getMobRotation (//SHD hook) before the rotation is shuffled.
	//Draws no random number with the rule off, without pack spawns for this floor, or for a variant whose
	//parent is not in the rotation.
	public static void mix(int depth, ArrayList<Class<? extends Mob>> rotation){
		boolean regular = ModRules.on(ID);
		boolean antiworldHard = ModRules.on(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.rules.AntiworldRules.HARD);
		if ((!regular && !antiworldHard) || rotation.isEmpty()) return;

		ArrayList<ContentPack.Spawn> plain = new ArrayList<>();
		ArrayList<ContentPack.Spawn> variants = new ArrayList<>();
		for (ContentPack p : Packs.active()){
			if (!regular && !p.id().equals(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mobs.AntiworldMobs.ID)) continue;
			for (ContentPack.Spawn s : p.spawns()){
				if (depth < s.minDepth || depth > s.maxDepth) continue;
				(s.parent == null ? plain : variants).add(s);
			}
		}
		if (plain.isEmpty() && variants.isEmpty()) return;

		int cap = cap(rotation.size());
		//places already taken by pack monsters, in the order they were taken
		ArrayList<Integer> taken = new ArrayList<>();

		//1. plain spawns: each one that rolls its chance takes a regular place. Past the cap, a new one swaps
		//with a taken place with chance cap/hits (reservoir sampling), so every pack keeps a fair share.
		int hits = 0;
		for (ContentPack.Spawn s : plain){
			if (Random.Float() >= s.chance) continue;
			hits++;
			if (taken.size() < cap){
				int k = Random.Int(rotation.size() - taken.size());
				for (int i = 0; i < rotation.size(); i++){
					if (taken.contains(i)) continue;
					if (k-- == 0){
						rotation.set(i, s.mob);
						taken.add(i);
						break;
					}
				}
			} else {
				int j = Random.Int(hits);
				if (j < taken.size()) rotation.set(taken.get(j), s.mob);
			}
		}

		//2. rare variants: each place of the parent may become the variant. The parent can be a pack monster
		//that step 1 put in; a place a pack monster already took does not count again against the cap.
		for (ContentPack.Spawn s : variants){
			for (int i = 0; i < rotation.size(); i++){
				if (rotation.get(i) != s.parent) continue;
				boolean packPlace = taken.contains(i);
				if (!packPlace && taken.size() >= cap) continue;
				if (Random.Float() < s.chance){
					rotation.set(i, s.mob);
					if (!packPlace) taken.add(i);
				}
			}
		}
	}
}
