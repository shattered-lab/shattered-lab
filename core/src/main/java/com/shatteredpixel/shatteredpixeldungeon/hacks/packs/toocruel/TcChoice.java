// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The modifiers chosen for the next run, as the fork's Modifiers set (tcpd/Modifiers.kt): turning one on turns
// on what it needs and turns off what it conflicts with, turning one off turns off what needs it. Fork ids 0 to 8
// are the vanilla challenges (SPDSettings.challenges), the others the Too Cruel rules (ModRules settings).
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel;

import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.util.Base58;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class TcChoice {

	private TcChoice(){}

	//the fork's limits for a random set
	public static final int RANDOM_MIN = 1;
	public static final int RANDOM_MAX = 9;

	//a set of modifiers with the fork's rules for turning them on and off
	public static class Sel {
		public final boolean[] on = new boolean[Tc.COUNT];

		public boolean on(Tc t){
			return on[t.ordinal()];
		}

		public void enable(Tc t){
			on[t.ordinal()] = true;
			for (Tc d : t.requires()) enable(d);
			for (Tc c : t.conflicts()) disable(c);
		}

		public void disable(Tc t){
			on[t.ordinal()] = false;
			for (Tc x : Tc.values()){
				if (on[x.ordinal()] && Arrays.asList(x.requires()).contains(t)) disable(x);
			}
		}

		public void toggle(Tc t){
			if (on(t)) disable(t);
			else enable(t);
		}

		public void clear(){
			Arrays.fill(on, false);
		}

		public int count(){
			int n = 0;
			for (boolean b : on) if (b) n++;
			return n;
		}

		public int challengeMask(){
			int mask = 0;
			for (Tc t : Tc.values()) if (on(t)) mask |= t.vanillaMask;
			return mask;
		}
	}

	public static List<Tc> available(){
		ArrayList<Tc> out = new ArrayList<>();
		for (Tc t : Tc.values()) if (t.available()) out.add(t);
		return out;
	}

	public static boolean chosen(Tc t){
		if (t.vanilla()) return (SPDSettings.challenges() & t.vanillaMask) != 0;
		return t.ported() && ModRules.chosen(t.ruleId());
	}

	//the current choice of the settings
	public static Sel current(){
		Sel s = new Sel();
		for (Tc t : Tc.values()) s.on[t.ordinal()] = chosen(t);
		return s;
	}

	public static int count(){
		return current().count();
	}

	//makes the settings hold this choice (modifiers that are not ported are left out)
	public static void write(Sel s){
		int challenges = SPDSettings.challenges();
		for (Tc t : Tc.values()){
			if (!t.vanilla()) continue;
			if (s.on(t)) challenges |= t.vanillaMask;
			else challenges &= ~t.vanillaMask;
		}
		SPDSettings.challenges(challenges);
		//off first, so a rule turned on is not removed by a conflict of one still being cleared
		for (Tc t : Tc.values()){
			if (t.vanilla() || !t.ported()) continue;
			if (!s.on(t) && ModRules.chosen(t.ruleId())) ModRules.choose(t.ruleId(), false);
		}
		for (Tc t : Tc.values()){
			if (t.vanilla() || !t.ported()) continue;
			if (s.on(t) && !ModRules.chosen(t.ruleId())) ModRules.choose(t.ruleId(), true);
		}
	}

	public static void toggle(Tc t){
		if (!t.available()) return;
		Sel s = current();
		s.toggle(t);
		write(s);
	}

	public static void clear(){
		write(new Sel());
	}

	// ------------------------------------------------------------------ share code

	public static String code(){
		return Base58.encodeBits(current().on);
	}

	//takes a share code: the modifiers of this version are chosen, any others are returned (with all 96 ported, none
	//from the fork's own codes).
	//A bad code throws NumberFormatException and changes nothing.
	public static List<Tc> applyCode(String code){
		String trimmed = code.trim();
		boolean[] bits = trimmed.isEmpty() ? new boolean[Tc.COUNT] : Base58.decodeBits(trimmed, Tc.COUNT);
		return applyBits(bits);
	}

	public static List<Tc> applyBits(boolean[] bits){
		ArrayList<Tc> skipped = new ArrayList<>();
		Sel s = new Sel();
		//in the fork's list order, as its enableFrom does: of two conflicting modifiers the later one stays
		for (Tc t : Tc.DEFAULT_ORDER){
			if (!bits[t.ordinal()]) continue;
			if (t.available()) s.enable(t);
			else skipped.add(t);
		}
		write(s);
		return skipped;
	}

	// ------------------------------------------------------------------ presets

	//chooses the trial's modifiers (all ported now; any missing one would be listed by the presets window) and its hero
	public static void applyPreset(TcPresets.Preset p){
		Sel s = new Sel();
		for (Tc t : p.modifiers) if (t.available()) s.enable(t);
		write(s);
		SPDSettings.put(TcState.KEY_PRESET, p.key);
		if (p.lockedClass != null) GamesInProgress.selectedClass = p.lockedClass;
	}

	//the preset the current choice is, or null
	public static TcPresets.Preset currentPreset(){
		TcPresets.Preset p = TcPresets.byKey(SPDSettings.getString(TcState.KEY_PRESET, ""));
		if (p == null) return null;
		Sel want = new Sel();
		for (Tc t : p.modifiers) if (t.available()) want.enable(t);
		return Arrays.equals(want.on, current().on) ? p : null;
	}

	// ------------------------------------------------------------------ random set

	//Modifiers.randomModifiers of the fork, over the modifiers of this version
	public static Sel random(int amount){
		amount = Math.min(Math.max(RANDOM_MIN, amount), RANDOM_MAX);
		List<Tc> pool = available();
		Sel mods = new Sel();
		if (amount >= Tc.COUNT / 4){
			//the fork's fallback for big sets
			for (int i = 0; i < amount; i++) mods.enable(Random.element(pool));
			return mods;
		}
		int tries = 1000;
		for (int i = 0; i < tries; i++){
			mods.clear();
			while (mods.count() < amount) mods.enable(Random.element(pool));
			if (mods.count() == amount){
				//in the first half of the tries: 75% to allow no positive modifiers, 50% no silly ones
				if (i < tries / 2){
					float roll = Random.Float();
					boolean retry = false;
					for (Tc t : pool){
						if (!mods.on(t)) continue;
						if (roll < 0.5f && t.tags().contains(Tc.Tag.SILLY)) retry = true;
						if (roll < 0.75f && t.tags().contains(Tc.Tag.POSITIVE)) retry = true;
					}
					if (retry) continue;
				}
				return mods;
			}
		}
		return mods;
	}
}
