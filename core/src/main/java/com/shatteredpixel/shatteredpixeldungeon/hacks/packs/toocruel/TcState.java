// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// What a Too Cruel run keeps besides its rules (the fork's TCPDData): the trial it was started as and the
// Blackjack tokens (the fork's Currencies).
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel;

import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.watabou.utils.Bundle;

import java.util.HashSet;

public class TcState {

	//settings: the preset last applied at hero select
	public static final String KEY_PRESET = "shd_tc_preset";
	//run save
	private static final String KEY_RUN = "toocruel";
	private static final String PRESET = "preset";
	private static final String TOKENS = "blackjack_tokens";

	//key of the trial (TcPresets) the run was started as, "" for a custom set
	public static String preset = "";

	//Blackjack tokens the hero has
	public static int tokens = 0;

	//a new run: it is the chosen trial only if the rules, the challenges and the class still match it
	public static void startRun(HashSet<String> run, int challenges){
		preset = "";
		tokens = 0;
		TcPresets.Preset p = TcPresets.byKey(SPDSettings.getString(KEY_PRESET, ""));
		if (p == null) return;
		if (p.lockedClass != null && GamesInProgress.selectedClass != p.lockedClass) return;
		if ((challenges & ALL_VANILLA) != p.challengeMask()) return;
		HashSet<String> want = new HashSet<>();
		for (Tc t : p.modifiers) if (t.ported() && !t.vanilla()) want.add(t.ruleId());
		HashSet<String> have = new HashSet<>();
		for (String id : run) if (Tc.byRuleId(id) != null) have.add(id);
		if (want.equals(have)) preset = p.key;
	}

	private static final int ALL_VANILLA;
	static {
		int m = 0;
		for (Tc t : Tc.values()) m |= t.vanillaMask;
		ALL_VANILLA = m;
	}

	public static void store(Bundle bundle){
		if (preset.isEmpty() && tokens == 0) return;
		Bundle b = new Bundle();
		b.put(PRESET, preset);
		if (tokens != 0) b.put(TOKENS, tokens);
		bundle.put(KEY_RUN, b);
	}

	public static void restore(Bundle bundle){
		preset = "";
		tokens = 0;
		if (bundle.contains(KEY_RUN)){
			Bundle b = bundle.getBundle(KEY_RUN);
			preset = b.getString(PRESET);
			tokens = b.getInt(TOKENS);
		}
	}

	//the run's trial, or null
	public static TcPresets.Preset trial(){
		return TcPresets.byKey(preset);
	}
}
