// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// One fork modifier as a mod rule. Requirements and conflicts follow the fork's modifier list (Tc); the rules of
// other mods that rewrite the same thing conflict too.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

import java.util.ArrayList;

public class TcRule extends ModRule {

	//rules of other packs that can't be on together with a modifier (they rewrite the same thing); the other rule
	//names the modifier in its own conflicts too
	private static final String[][] OTHER_CONFLICTS = {
			{"BOSS_RUSH", "magicling_boss_rush"},
			{"PRISON_EXPRESS", "magicling_boss_rush"},
			{"BOSS_RUSH", "exp_endless_cycles"},
			{"CRUMBLED_STAIRS", "exp_endless_cycles"},
			{"UNINSPIRED_TO_LEARN", "summoning_no_exp"},
			{"SIMPLIFIED_PROGRESSION", "summoning_no_exp"},
			{"SIMPLIFIED_PROGRESSION", "exp_grinding"},
	};

	//the rules of other packs a modifier can't be on together with (either side names the other)
	public static java.util.List<ModRule> otherConflicts(Tc t){
		ArrayList<ModRule> out = new ArrayList<>();
		for (ModRule r : ModRules.all()){
			if (r instanceof TcRule) continue;
			boolean c = java.util.Arrays.asList(r.conflicts()).contains(t.ruleId());
			for (String[] o : OTHER_CONFLICTS) if (o[0].equals(t.name()) && o[1].equals(r.id())) c = true;
			if (c) out.add(r);
		}
		return out;
	}

	//the title of another pack's rule with its pack: "Boss Rush (MagicLing: Bosses)"
	public static String otherTitle(ModRule r){
		for (com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack p : com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs.all()){
			for (ModRule x : p.rules()){
				if (x.id().equals(r.id())) return Messages.get(TcRule.class, "other_rule", r.title(), p.title());
			}
		}
		return r.title();
	}

	public final Tc tc;

	public TcRule(Tc tc){
		this.tc = tc;
	}

	@Override
	public String id(){
		return tc.ruleId();
	}

	@Override
	public String title(){
		return tc.title();
	}

	@Override
	public String desc(){
		return tc.desc();
	}

	@Override
	public String credits(){
		return Messages.get(Tc.class, "credits");
	}

	//vanilla challenges a modifier needs (Colosseum) are not rules: the Too Cruel window ticks them
	@Override
	public String[] requires(){
		ArrayList<String> out = new ArrayList<>();
		for (Tc t : tc.requires()) if (!t.vanilla()) out.add(t.ruleId());
		return out.toArray(new String[0]);
	}

	@Override
	public String[] conflicts(){
		ArrayList<String> out = new ArrayList<>();
		//only modifiers that are rules (all of them now)
		for (Tc t : tc.conflicts()) if (t.ported() && !t.vanilla()) out.add(t.ruleId());
		for (String[] c : OTHER_CONFLICTS) if (c[0].equals(tc.name())) out.add(c[1]);
		return out.toArray(new String[0]);
	}
}
