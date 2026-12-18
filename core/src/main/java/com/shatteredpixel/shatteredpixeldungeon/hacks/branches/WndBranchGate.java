/*
 * Shattered Lab
 * The window of a branch gate in the Library: what lies beyond, and "enter" or "stay".
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.branches;

import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;

public class WndBranchGate extends WndOptions {

	public final Branch branch;
	private final LevelTransition gate;

	public WndBranchGate(Branch branch, LevelTransition gate){
		super(branch.icon(), Messages.titleCase(branch.title()), branch.desc(),
				Messages.get(WndBranchGate.class, "enter"),
				Messages.get(WndBranchGate.class, "stay"));
		this.branch = branch;
		this.gate = gate;
	}

	@Override
	protected void onSelect(int index){
		if (index == 0) Branches.enter(branch, gate);
	}

	//as a tap on an option (the test stand uses it)
	public void choose(int index){
		hide();
		onSelect(index);
	}
}
