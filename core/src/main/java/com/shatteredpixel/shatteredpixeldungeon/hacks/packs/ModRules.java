/*
 * Shattered Lab
 * Registry of mod rules, the rules chosen for the next run (settings) and the rules of the current
 * run (saved with it, like challenges). Register a new rule in ALL below.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs;

import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.BiggerDungeon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.BigBackpack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.EndlessCycles;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.ExpGrinding;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.FloorFeelings;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.FragmentedDungeon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.FreeTalentPoint;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.ExpPerks;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.PotionHysteria;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.MutatedCreatures;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.NoExperience;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.NoLevelCap;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.PackLoot;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.PackMobs;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.SmallDungeon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.SubclassBonuses;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

public class ModRules {

	//rules that don't belong to a pack; rules of packs come from ContentPack.rules()
	private static final List<ModRule> BUILT_IN = Arrays.asList(
			new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.NormalGame(),
			new PackLoot(),
			new PackMobs(),
			new NoLevelCap(),
			new SmallDungeon(),
			new BiggerDungeon(),
			new NoExperience(),
			new SubclassBonuses(),
			new MutatedCreatures(),
			new ExpGrinding(),
			new BigBackpack(),
			new PotionHysteria(),
			new ExpPerks(),
			new EndlessCycles(),
			new FloorFeelings(),
			new FragmentedDungeon(),
			new FreeTalentPoint()
	);

	private static List<ModRule> ALL;

	private static final String KEY_NEXT = "shd_rules";       //settings: chosen for the next run
	private static final String KEY_RUN  = "shd_mod_rules";   //run save

	private static final HashSet<String> run = new HashSet<>();

	//every rule, of enabled packs or not (a run can hold rules of a pack switched off later)
	public static synchronized List<ModRule> all(){
		if (ALL == null){
			ArrayList<ModRule> all = new ArrayList<>(BUILT_IN);
			for (ContentPack p : Packs.all()) all.addAll(p.rules());
			ALL = all;
		}
		return ALL;
	}

	//rules offered for a new run: built-in ones and those of enabled packs
	public static ArrayList<ModRule> offered(){
		ArrayList<ModRule> out = new ArrayList<>(BUILT_IN);
		for (ContentPack p : Packs.active()) out.addAll(p.rules());
		return out;
	}

	public static ModRule byId(String id){
		for (ModRule r : all()) if (r.id().equals(id)) return r;
		return null;
	}

	// ---------------------------------------------------------- the current run

	public static synchronized boolean on(String id){
		return run.contains(id);
	}

	public static boolean on(Class<? extends ModRule> cls){
		for (ModRule r : all()) if (r.getClass() == cls) return on(r.id());
		return false;
	}

	public static synchronized ArrayList<String> active(){
		return new ArrayList<>(run);
	}

	//a new run starts (Dungeon.init): take the rules chosen in the settings
	public static synchronized void startRun(){
		run.clear();
		for (ModRule r : all()) r.restore(new Bundle());
		ArrayList<ModRule> offered = offered();
		for (String id : chosen()){
			for (ModRule r : offered) if (r.id().equals(id)) run.add(id);
		}
		dropUnmet(run);
		if (on(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.AltBosses.ID)) com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.AltBosses.startRun();
		if (on(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush.ID)) com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush.startRun();
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel.refresh();
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TcState.startRun(run, com.shatteredpixel.shatteredpixeldungeon.Dungeon.challenges);
	}

	//rules whose required rules are not all there are dropped, until none is left
	private static void dropUnmet(HashSet<String> set){
		boolean changed = true;
		while (changed){
			changed = false;
			for (String id : new ArrayList<>(set)){
				ModRule r = byId(id);
				if (r == null) continue;
				for (String need : r.requires()){
					if (!set.contains(need)){
						set.remove(id);
						changed = true;
						break;
					}
				}
			}
		}
	}

	public static synchronized void store(Bundle bundle){
		bundle.put(KEY_RUN, run.toArray(new String[0]));
		for (ModRule r : all()) if (run.contains(r.id())) r.store(bundle);
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TcState.store(bundle);
	}

	public static synchronized void restore(Bundle bundle){
		run.clear();
		if (bundle.contains(KEY_RUN)){
			for (String id : bundle.getStringArray(KEY_RUN)) if (byId(id) != null) run.add(id);
		}
		for (ModRule r : all()) r.restore(bundle);
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel.refresh();
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TcState.restore(bundle);
	}

	// ---------------------------------------------------------- chosen for the next run

	public static HashSet<String> chosen(){
		HashSet<String> out = new HashSet<>();
		String s = SPDSettings.getString(KEY_NEXT, "");
		for (String id : s.split(",")) if (!id.trim().isEmpty()) out.add(id.trim());
		return out;
	}

	public static boolean chosen(String id){
		return chosen().contains(id);
	}

	//turning a rule on turns on the rules it requires and turns off the rules it conflicts with (both
	//ways); turning a rule off turns off the rules that require it
	public static void choose(String id, boolean value){
		HashSet<String> set = chosen();
		if (value){
			enable(set, id, new HashSet<String>());
		} else {
			disable(set, id);
		}
		SPDSettings.put(KEY_NEXT, String.join(",", set));
	}

	private static void enable(HashSet<String> set, String id, HashSet<String> seen){
		if (!seen.add(id)) return;
		set.add(id);
		ModRule r = byId(id);
		if (r != null){
			for (String need : r.requires()) enable(set, need, seen);
			for (String c : r.conflicts()) disable(set, c);
		}
		for (ModRule other : all()){
			if (Arrays.asList(other.conflicts()).contains(id)) disable(set, other.id());
		}
	}

	private static void disable(HashSet<String> set, String id){
		if (!set.remove(id)) return;
		for (ModRule other : all()){
			if (set.contains(other.id()) && Arrays.asList(other.requires()).contains(id)) disable(set, other.id());
		}
	}

	//rules that will be on in the next run
	public static int chosenCount(){
		int n = 0;
		HashSet<String> chosen = chosen();
		for (ModRule r : offered()) if (chosen.contains(r.id())) n++;
		return n;
	}
}
