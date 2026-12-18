/*
 * Shattered Lab
 * Mod rule: items of the enabled content packs drop in the dungeon, mixed into regular loot, and
 * their enchantments, glyphs and curses join the pools of random rolls.
 * Each regular drop of a category can be swapped for a pack item of that category; with weight 1 a
 * pack item is about as common as one regular item of the category, and at most half the drops of a
 * category are swapped.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;

public class PackLoot extends ModRule {

	public static final String ID = "pack_loot";

	public static final float MAX_SHARE = 0.5f;

	//while above 0, no pack item replaces a regular one: the transmutations of Too Cruel Trials (Unstable Accessories,
	//Pandemonium) stay within the game's own pools
	public static int suppressed = 0;

	@Override
	public String id(){
		return ID;
	}

	//a pack item to drop instead of a regular one of this category, or null to keep the regular drop.
	//tier: the armor tier for ARMOR, 0 otherwise. Called by Generator (//SHD hooks).
	public static Item roll(Generator.Category cat, int tier){
		if (suppressed > 0 || !ModRules.on(ID)) return null;

		ArrayList<ContentPack.Loot> pool = new ArrayList<>();
		float total = 0;
		for (ContentPack p : Packs.active()){
			for (ContentPack.Loot l : p.loot()){
				if (l.category != cat || l.weight <= 0 || !l.dropsAt(Dungeon.depth)) continue;
				//artifacts are unique in a run, like the game's own
				if (cat == Generator.Category.ARTIFACT && unique.contains(l.item.getName())) continue;
				//callers cast the drop to the category's class (e.g. MeleeWeapon for WEP_T3)
				if (cat.superClass != null && !cat.superClass.isAssignableFrom(l.item)) continue;
				if (cat == Generator.Category.ARMOR && l.tier != 0 && l.tier != tier) continue;
				pool.add(l);
				total += l.weight;
			}
		}
		if (pool.isEmpty()) return null;

		//regular items: one per class of the category (armor: one per tier)
		float regular = cat == Generator.Category.ARMOR ? 1 : Math.max(1, cat.classes.length);
		float share = Math.min(MAX_SHARE, total / (total + regular));
		//the fused vessel (Antiworld) raises the whole pack share, as in its fork
		share = Math.min(1f, share * com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items.AntiworldItems.packLootFactor());
		if (Random.Float() >= share) return null;

		float r = Random.Float(total);
		for (ContentPack.Loot l : pool){
			r -= l.weight;
			if (r <= 0 || l == pool.get(pool.size() - 1)){
				Item item = Reflection.newInstance(l.item);
				if (item != null && cat == Generator.Category.ARTIFACT) unique.add(l.item.getName());
				return item == null ? null : item.random();
			}
		}
		return null;
	}

	//pack artifacts already generated in this run (saved with the run by ModRules)
	private static final HashSet<String> unique = new HashSet<>();
	private static final String UNIQUE = "shd_pack_unique";

	public static synchronized void reset(){
		unique.clear();
	}

	@Override
	public void store(Bundle bundle){
		bundle.put(UNIQUE, unique.toArray(new String[0]));
	}

	@Override
	public void restore(Bundle bundle){
		unique.clear();
		if (bundle.contains(UNIQUE)) unique.addAll(Arrays.asList(bundle.getStringArray(UNIQUE)));
	}

	//floor items: a pack item of no category instead of a regular random item, or null.
	//Called by Generator.random() (//SHD hook), which places most items of a level.
	public static final float MAX_FREE_SHARE = 0.12f;

	public static Item rollFree(){
		if (suppressed > 0 || !ModRules.on(ID)) return null;

		ArrayList<ContentPack.Loot> pool = new ArrayList<>();
		float total = 0;
		for (ContentPack p : Packs.active()){
			for (ContentPack.Loot l : p.loot()){
				if (l.category != null || l.weight <= 0 || !l.dropsAt(Dungeon.depth)) continue;
				pool.add(l);
				total += l.weight;
			}
		}
		if (pool.isEmpty()) return null;

		//one kind of potion: the potion category's share of floor items, split between its kinds
		float allCats = 0;
		for (Generator.Category c : Generator.Category.values()) allCats += c.firstProb;
		float onePotion = Generator.Category.POTION.firstProb / Math.max(1, Generator.Category.POTION.classes.length);
		float share = Math.min(MAX_FREE_SHARE, total * onePotion / allCats);
		share = Math.min(1f, share * com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items.AntiworldItems.packLootFactor());
		if (Random.Float() >= share) return null;

		float r = Random.Float(total);
		for (ContentPack.Loot l : pool){
			r -= l.weight;
			if (r <= 0 || l == pool.get(pool.size() - 1)){
				Item item = Reflection.newInstance(l.item);
				return item == null ? null : item.random();
			}
		}
		return null;
	}

	//pack enchantments (kind Weapon.Enchantment.class) or glyphs (Armor.Glyph.class) of a rarity, added to
	//the regular pool of random rolls. Called by Weapon and Armor (//SHD hooks).
	public static ArrayList<Class<?>> magic(Class<?> kind, int rarity){
		ArrayList<Class<?>> out = new ArrayList<>();
		if (!ModRules.on(ID)) return out;
		for (ContentPack p : Packs.active()){
			for (ContentPack.Magic m : p.magic()){
				if (m.rarity == rarity && kind.isAssignableFrom(m.magic)) out.add(m.magic);
			}
		}
		return out;
	}
}
