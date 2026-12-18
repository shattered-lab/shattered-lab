/*
 * Shattered Lab
 * A "mod rule": a gameplay change from another Pixel Dungeon mod, picked when a new run starts
 * (like a challenge) and kept for the whole run in its save. Game code asks ModRules.on(Rule.class).
 * Texts: hacks.packs.<...>.<ruleclass>.title / .desc / .credits in the owning pack's bundle, or in
 * the hacks bundle for rules without a pack.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;

public abstract class ModRule {

	//stable id, saved in runs and settings; never change it once released
	public abstract String id();

	public String title(){
		return Messages.get(this, "title");
	}

	public String desc(){
		return Messages.get(this, "desc");
	}

	public String credits(){
		return Messages.get(this, "credits");
	}

	//ids of rules that can't be on together with this one
	public String[] conflicts(){
		return new String[0];
	}

	//ids of rules this one needs: choosing it chooses them, dropping one of them drops this one, and a run
	//starts without it when one of them is missing
	public String[] requires(){
		return new String[0];
	}

	//state a rule keeps during a run: saved in the run's bundle while the rule is on. restore is also
	//called with an empty bundle when a run starts, and for saves made before the rule kept state:
	//it must then set the state to its defaults
	public void store(Bundle bundle){}

	public void restore(Bundle bundle){}
}
