// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's run modifiers ("trials") as mod rules, with the fork's modifier window, its bundled trials as
// presets and its share codes. Hero select > gear > Mod rules > the last row, "Too Cruel Trials".
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blackjack.BlackjackBranch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.ui.TcIcons;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class TooCruelTrials extends ContentPack {

	public static final String ID = "toocruel_trials";

	private static ArrayList<ModRule> rules;

	@Override
	public String id(){
		return ID;
	}

	@Override
	public Image icon(){
		return TcIcons.get(TcIcons.CHALLENGE_GOLD_OOZE);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		return new ArrayList<>();
	}

	//the Blackjack shop (branch 13)
	@Override
	public ArrayList<Branch> branches(){
		ArrayList<Branch> out = new ArrayList<>();
		out.add(new BlackjackBranch());
		return out;
	}

	//one rule per ported modifier, in fork id order; the same instances every call
	@Override
	public synchronized ArrayList<ModRule> rules(){
		if (rules == null){
			rules = new ArrayList<>();
			for (Tc t : Tc.values()) if (t.ported() && !t.vanilla()) rules.add(new TcRule(t));
		}
		return new ArrayList<>(rules);
	}

	public static TooCruelTrials pack(){
		return (TooCruelTrials) com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs.byId(ID);
	}

	public static boolean enabled(){
		return com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs.enabled(pack());
	}
}
