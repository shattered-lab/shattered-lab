/*
 * Shattered Lab
 * The window of the "Experienced: perks" rule that opens when the hero earns a perk: pick one of three.
 * It can't be closed without choosing.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;

import java.util.ArrayList;

public class WndPerkChoice extends WndOptions {

	private final ArrayList<ExpPerks.Perk> perks;

	public WndPerkChoice(ArrayList<ExpPerks.Perk> perks){
		super(Icons.get(Icons.TALENT), Messages.get(ExpPerks.class, "choose_title"), message(perks), names(perks));
		this.perks = perks;
	}

	private static String message(ArrayList<ExpPerks.Perk> perks){
		StringBuilder sb = new StringBuilder(Messages.get(ExpPerks.class, "choose_msg"));
		for (ExpPerks.Perk p : perks) sb.append("\n\n_").append(p.title()).append(":_ ").append(p.desc());
		return sb.toString();
	}

	private static String[] names(ArrayList<ExpPerks.Perk> perks){
		String[] out = new String[perks.size()];
		for (int i = 0; i < out.length; i++) out[i] = perks.get(i).title();
		return out;
	}

	@Override
	protected void onSelect(int index){
		ExpPerks.doneChoosing();
		ExpPerks.learn(Dungeon.hero(), perks.get(index));
		//more perks may be owed after a jump of several levels
		ExpPerks.check(Dungeon.hero());
	}

	@Override
	public void onBackPressed(){
		//a perk has to be chosen
	}

	@Override
	public void destroy(){
		super.destroy();
		ExpPerks.doneChoosing();
	}
}
